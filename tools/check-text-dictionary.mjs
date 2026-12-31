#!/usr/bin/env node
/**
 * 文本数据字典校验脚本
 * 用法：node tools/check-text-dictionary.mjs
 *
 * 校验项：
 * 1. zh_cn 与 en_us 的 key 集合一致
 * 2. 字典（docs/TEXT_DICTIONARY.md）覆盖全部语言 key，无遗漏、多余或重复
 * 3. 中英文值非空；字典译文与 ModLangProvider 保持一致
 * 4. 代码与 sounds.json 中引用的文本 key 均已登记到字典
 */
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const ROOT = path.resolve(path.dirname(fileURLToPath(import.meta.url)), "..");
const MOD_ID = "ohyeah";

const LANG_PROVIDER = path.join(ROOT, "src/main/java/com/ohyeah/ohyeahmod/data/ModLangProvider.java");
const VOICE_LINES = path.join(ROOT, "src/main/java/com/ohyeah/ohyeahmod/data/TensoraVoiceLines.java");
const MOD_ITEMS = path.join(ROOT, "src/main/java/com/ohyeah/ohyeahmod/registry/ModItems.java");
const MOD_ENTITY_TYPES = path.join(ROOT, "src/main/java/com/ohyeah/ohyeahmod/registry/ModEntityTypes.java");
const MOD_ADVANCEMENT_IDS = path.join(ROOT, "src/main/java/com/ohyeah/ohyeahmod/advancement/ModAdvancementIds.java");
const JAVA_SRC = path.join(ROOT, "src/main/java");
const LANG_DIR = path.join(ROOT, "src/generated/resources/assets", MOD_ID, "lang");
const SOUNDS_JSON = path.join(ROOT, "src/generated/resources/assets", MOD_ID, "sounds.json");
const DICTIONARY = path.join(ROOT, "docs/TEXT_DICTIONARY.md");

const VOICE_KEY_PREFIX = "voice.ohyeah.";
const KEY_PATTERN = /^(?:(?:advancements|entity|item|itemGroup|message|subtitles|voice)\.ohyeah\..+|key\.(?:ohyeah|categories\.ohyeah)(?:\.|$))/;
const DOC_COLUMNS = 6;
const STATUSES = new Set(["已翻译"]);

const errors = [];
const warnings = [];
const fail = (message) => errors.push(message);

function readText(file) {
    return fs.readFileSync(file, "utf8").replace(/^\uFEFF/, "");
}

function decodeJavaString(raw) {
    return raw.replace(/\\(u[0-9a-fA-F]{4}|.)/g, (_, escape) => {
        if (escape.startsWith("u")) {
            return String.fromCharCode(parseInt(escape.slice(1), 16));
        }
        switch (escape) {
            case "n":
                return "\n";
            case "t":
                return "\t";
            case "r":
                return "\r";
            case "b":
                return "\b";
            case "f":
                return "\f";
            case "\"":
                return "\"";
            case "'":
                return "'";
            case "\\":
                return "\\";
            default:
                return escape;
        }
    });
}

function isTextKey(value) {
    return KEY_PATTERN.test(value);
}

function parseRegistryIds(file, token) {
    const source = readText(file);
    const result = new Map();
    const pattern = new RegExp(String.raw`(\w+)\s*=\s*${token}\.register\(\s*"((?:[^"\\]|\\.)*)"`, "g");
    for (const match of source.matchAll(pattern)) {
        result.set(match[1], decodeJavaString(match[2]));
    }
    return result;
}

function parseTranslations(block, registries) {
    const entries = new Map();

    for (const match of block.matchAll(/\badd\(\s*"((?:[^"\\]|\\.)*)"\s*,\s*"((?:[^"\\]|\\.)*)"\s*\)/g)) {
        entries.set(decodeJavaString(match[1]), decodeJavaString(match[2]));
    }

    for (const match of block.matchAll(/\baddItem\(\s*ModItems\.(\w+)\s*,\s*"((?:[^"\\]|\\.)*)"\s*\)/g)) {
        const id = registries.items.get(match[1]);
        if (!id) {
            fail(`ModLangProvider 引用了未在 ModItems 注册的常量 ModItems.${match[1]}`);
            continue;
        }
        entries.set(`item.${MOD_ID}.${id}`, decodeJavaString(match[2]));
    }

    for (const match of block.matchAll(/\baddEntityType\(\s*ModEntityTypes\.(\w+)\s*,\s*"((?:[^"\\]|\\.)*)"\s*\)/g)) {
        const id = registries.entities.get(match[1]);
        if (!id) {
            fail(`ModLangProvider 引用了未在 ModEntityTypes 注册的常量 ModEntityTypes.${match[1]}`);
            continue;
        }
        entries.set(`entity.${MOD_ID}.${id}`, decodeJavaString(match[2]));
    }

    for (const match of block.matchAll(/\baddAdvancement\(\s*"((?:[^"\\]|\\.)*)"\s*,\s*"((?:[^"\\]|\\.)*)"\s*,\s*"((?:[^"\\]|\\.)*)"\s*\)/g)) {
        const id = decodeJavaString(match[1]);
        entries.set(`advancements.${MOD_ID}.${id}.title`, decodeJavaString(match[2]));
        entries.set(`advancements.${MOD_ID}.${id}.description`, decodeJavaString(match[3]));
    }

    return entries;
}

function parseLangProvider(registries) {
    const source = readText(LANG_PROVIDER);
    const enStart = source.indexOf("class English");
    const zhStart = source.indexOf("class Chinese");
    if (enStart < 0 || zhStart < 0 || zhStart < enStart) {
        throw new Error("无法在 ModLangProvider.java 中定位 English / Chinese 内部类");
    }
    return {
        en: parseTranslations(source.slice(enStart, zhStart), registries),
        zh: parseTranslations(source.slice(zhStart), registries),
    };
}

function parseVoiceLines() {
    const source = readText(VOICE_LINES);
    const result = { zh: new Map(), en: new Map() };
    for (const [locale, target] of [["ZH", result.zh], ["EN", result.en]]) {
        const marker = `${locale} = Map.ofEntries(`;
        const start = source.indexOf(marker);
        if (start < 0) {
            fail(`TensoraVoiceLines.java 中找不到 ${locale} 台词表`);
            continue;
        }
        const end = source.indexOf("\n    );", start);
        if (end < 0) {
            fail(`TensoraVoiceLines.java 的 ${locale} 台词表缺少结束括号`);
            continue;
        }
        const block = source.slice(start + marker.length, end);
        for (const match of block.matchAll(/Map\.entry\(\s*"((?:[^"\\]|\\.)*)"\s*,\s*"((?:[^"\\]|\\.)*)"\s*\)/g)) {
            const key = decodeJavaString(match[1]);
            if (target.has(key)) {
                fail(`TensoraVoiceLines.${locale} 重复定义语音: ${key}`);
                continue;
            }
            target.set(key, decodeJavaString(match[2]));
        }
    }
    for (const key of result.zh.keys()) {
        if (!result.en.has(key)) {
            fail(`TensoraVoiceLines: ZH 存在而 EN 缺少语音台词: ${key}`);
        }
    }
    for (const key of result.en.keys()) {
        if (!result.zh.has(key)) {
            fail(`TensoraVoiceLines: EN 存在而 ZH 缺少语音台词: ${key}`);
        }
    }
    return result;
}

function loadGeneratedLocale(locale) {
    const file = path.join(LANG_DIR, `${locale}.json`);
    if (!fs.existsSync(file)) {
        return null;
    }
    return new Map(Object.entries(JSON.parse(readText(file))));
}

function checkKeyAlignment(zhEntries, enEntries, label) {
    for (const key of zhEntries.keys()) {
        if (!enEntries.has(key)) {
            fail(`${label}: zh_cn 存在而 en_us 缺少 key: ${key}`);
        }
    }
    for (const key of enEntries.keys()) {
        if (!zhEntries.has(key)) {
            fail(`${label}: en_us 存在而 zh_cn 缺少 key: ${key}`);
        }
    }
}

function expectedCategory(key) {
    if (key.startsWith("advancements.")) return "advancement";
    if (key.startsWith("entity.")) return "entity";
    if (key.startsWith("item.")) return "item";
    if (key.startsWith("itemGroup.")) return "itemGroup";
    if (key.startsWith("key.")) return "key";
    if (key.startsWith("message.")) return "message";
    if (key.startsWith("subtitles.")) return "subtitle";
    if (key.startsWith("voice.")) return "voice";
    return "unknown";
}

function parseDictionary() {
    const source = readText(DICTIONARY);
    const entries = new Map();
    const lines = source.split(/\r?\n/);

    lines.forEach((rawLine, index) => {
        const line = rawLine.trim();
        if (!line.startsWith("|") || !line.endsWith("|")) {
            return;
        }
        const cells = line.slice(1, -1).split("|").map((cell) => cell.trim());
        const key = cells[0].replace(/^`|`$/g, "");
        if (!isTextKey(key)) {
            return;
        }
        if (cells.length !== DOC_COLUMNS) {
            fail(`字典第 ${index + 1} 行应有 ${DOC_COLUMNS} 列（Key | 类别 | 中文 | English | 用途/来源 | 状态），实际 ${cells.length} 列`);
            return;
        }
        if (entries.has(key)) {
            const firstLine = entries.get(key).line;
            fail(`字典第 ${index + 1} 行重复登记 key: ${key}（首次出现在第 ${firstLine} 行）`);
            return;
        }
        const [, category, zh, en, sourceRef, status] = cells;
        entries.set(key, { category, zh, en, source: sourceRef, status, line: index + 1 });
    });

    return entries;
}

function walkJavaFiles(dir) {
    const files = [];
    for (const entry of fs.readdirSync(dir, { withFileTypes: true })) {
        const full = path.join(dir, entry.name);
        if (entry.isDirectory()) {
            files.push(...walkJavaFiles(full));
        } else if (entry.name.endsWith(".java")) {
            files.push(full);
        }
    }
    return files;
}

function collectReferences() {
    const references = new Map();
    const addReference = (key, sourceLabel) => {
        if (!references.has(key)) {
            references.set(key, new Set());
        }
        references.get(key).add(sourceLabel);
    };
    const relativePath = (file) => path.relative(ROOT, file).replaceAll("\\", "/");

    // Java 源码中的字面量 key（ModLangProvider 是定义处，不作为引用来源）
    for (const file of walkJavaFiles(JAVA_SRC)) {
        if (path.basename(file) === "ModLangProvider.java") {
            continue;
        }
        const source = readText(file);
        for (const match of source.matchAll(/"((?:[^"\\\n]|\\.)*)"/g)) {
            const value = decodeJavaString(match[1]);
            if (isTextKey(value)) {
                addReference(value, relativePath(file));
            }
        }
    }

    // 进度 ID -> advancements.ohyeah.<id>.title / .description
    const advancementSource = readText(MOD_ADVANCEMENT_IDS);
    for (const match of advancementSource.matchAll(/public static final String \w+\s*=\s*"((?:[^"\\]|\\.)*)"/g)) {
        const id = decodeJavaString(match[1]);
        addReference(`advancements.${MOD_ID}.${id}.title`, relativePath(MOD_ADVANCEMENT_IDS));
        addReference(`advancements.${MOD_ID}.${id}.description`, relativePath(MOD_ADVANCEMENT_IDS));
    }

    // sounds.json 中引用的字幕 key
    if (fs.existsSync(SOUNDS_JSON)) {
        const definitions = JSON.parse(readText(SOUNDS_JSON));
        for (const definition of Object.values(definitions)) {
            if (definition && typeof definition.subtitle === "string") {
                addReference(definition.subtitle, relativePath(SOUNDS_JSON));
            }
        }
    }

    return references;
}

// ---------- 校验流程 ----------

const registries = {
    items: parseRegistryIds(MOD_ITEMS, "ITEMS"),
    entities: parseRegistryIds(MOD_ENTITY_TYPES, "ENTITY_TYPES"),
};
const provider = parseLangProvider(registries);
const voiceLines = parseVoiceLines();
for (const [key, value] of voiceLines.zh) {
    provider.zh.set(VOICE_KEY_PREFIX + key, value);
}
for (const [key, value] of voiceLines.en) {
    provider.en.set(VOICE_KEY_PREFIX + key, value);
}

// 1. 中英文 key 对齐
checkKeyAlignment(provider.zh, provider.en, "ModLangProvider");

// 2. 译文非空
for (const [label, entries] of [["zh_cn", provider.zh], ["en_us", provider.en]]) {
    for (const [key, value] of entries) {
        if (!value.trim()) {
            fail(`${label} 译文为空: ${key}`);
        }
    }
}

// 3. 生成的 lang JSON 与 ModLangProvider 同步
const generatedEn = loadGeneratedLocale("en_us");
const generatedZh = loadGeneratedLocale("zh_cn");
if (generatedEn && generatedZh) {
    checkKeyAlignment(generatedZh, generatedEn, "生成的 lang JSON");
    const pairs = [
        { label: "en_us.json", code: "en_us", providerEntries: provider.en, generated: generatedEn },
        { label: "zh_cn.json", code: "zh_cn", providerEntries: provider.zh, generated: generatedZh },
    ];
    for (const { label, code, providerEntries, generated } of pairs) {
        for (const [key, value] of providerEntries) {
            if (!generated.has(key)) {
                fail(`${label}: 生成物缺少 key: ${key}`);
                continue;
            }
            if (generated.get(key) !== value) {
                fail(`${label}: 生成物与 ModLangProvider 不一致: ${key}\n    生成物: ${generated.get(key)}\n    源:     ${value}`);
            }
        }
        for (const key of generated.keys()) {
            if (!providerEntries.has(key)) {
                fail(`${label}: 生成物多出 key: ${key}`);
            }
        }
        for (const [key, value] of generated) {
            if (typeof value !== "string" || !value.trim()) {
                fail(`${code} 生成物译文为空: ${key}`);
            }
        }
    }
} else {
    warnings.push("未找到生成的 lang JSON，跳过与 ModLangProvider 的生成物同步校验（可先执行 ./gradlew runData）");
}

// 4. 字典覆盖与内容一致
const dictionary = parseDictionary();

for (const [key, row] of dictionary) {
    if (!provider.zh.has(key) || !provider.en.has(key)) {
        fail(`字典第 ${row.line} 行登记了语言源中不存在的 key: ${key}`);
        continue;
    }
    if (!STATUSES.has(row.status)) {
        fail(`字典第 ${row.line} 行状态无效: ${row.status}（允许：${[...STATUSES].join(" / ")}）`);
    }
    if (!row.zh.trim()) {
        fail(`字典第 ${row.line} 行中文为空: ${key}`);
    }
    if (!row.en.trim()) {
        fail(`字典第 ${row.line} 行 English 为空: ${key}`);
    }
    const category = expectedCategory(key);
    if (row.category !== category) {
        fail(`字典第 ${row.line} 行类别应为 ${category}，实际为 ${row.category}: ${key}`);
    }
    if (row.zh !== provider.zh.get(key)) {
        fail(`字典第 ${row.line} 行中文与 ModLangProvider 不一致: ${key}\n    字典: ${row.zh}\n    源:   ${provider.zh.get(key)}`);
    }
    if (row.en !== provider.en.get(key)) {
        fail(`字典第 ${row.line} 行 English 与 ModLangProvider 不一致: ${key}\n    字典: ${row.en}\n    源:   ${provider.en.get(key)}`);
    }
}

for (const key of provider.zh.keys()) {
    if (!dictionary.has(key)) {
        fail(`字典缺少 key: ${key}`);
    }
}

// 5. sounds.json 中每个声音事件都应有专属语音台词
if (fs.existsSync(SOUNDS_JSON)) {
    const definitions = JSON.parse(readText(SOUNDS_JSON));
    for (const eventId of Object.keys(definitions)) {
        const key = `${VOICE_KEY_PREFIX}${eventId}`;
        if (!dictionary.has(key)) {
            fail(`sounds.json 声音事件缺少语音台词 key: ${key}`);
        }
    }
}

// 6. 代码/资源引用均已登记
const references = collectReferences();
for (const [key, sources] of [...references.entries()].sort(([a], [b]) => a.localeCompare(b))) {
    const sourceList = [...sources].join(", ");
    if (!dictionary.has(key)) {
        fail(`代码/资源引用未登记到字典: ${key}（来源：${sourceList}）`);
    }
    if (!provider.zh.has(key)) {
        fail(`代码/资源引用未在 ModLangProvider 定义: ${key}（来源：${sourceList}）`);
    }
}

// ---------- 输出结果 ----------

if (errors.length > 0) {
    console.error(`文本数据字典校验失败，共 ${errors.length} 项问题：`);
    for (const error of errors) {
        console.error(`  - ${error}`);
    }
    for (const warning of warnings) {
        console.warn(`  ! ${warning}`);
    }
    process.exit(1);
}

const categoryCounts = new Map();
for (const row of dictionary.values()) {
    categoryCounts.set(row.category, (categoryCounts.get(row.category) ?? 0) + 1);
}

console.log("文本数据字典校验通过");
console.log(`  - 语言 key：${provider.zh.size} 个（zh_cn / en_us 对齐，译文非空）`);
console.log(`  - 字典条目：${dictionary.size} 个（覆盖全部 key，译文与 ModLangProvider 一致）`);
console.log(`  - 分类统计：${[...categoryCounts].map(([category, count]) => `${category}=${count}`).join("，")}`);
console.log(`  - 代码/资源引用：${references.size} 个 key 均已登记`);
if (generatedEn && generatedZh) {
    console.log("  - 生成的 lang JSON 与 ModLangProvider 同步");
}
for (const warning of warnings) {
    console.warn(`  ! ${warning}`);
}
