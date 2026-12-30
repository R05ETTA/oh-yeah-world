package com.ohyeah.ohyeahmod.entity.tensora;

import java.util.Locale;

/** 独立 Tensora 模型系统的四个阶段名称。 */
public enum TensoraForm {
    LUANLUAN("luanluan"),
    EGG("egg"),
    TENSORA("tensora"),
    KING("king");

    private final String id;

    TensoraForm(String id) {
        this.id = id;
    }

    public String id() {
        return this.id;
    }

    public TensoraForm next() {
        TensoraForm[] forms = values();
        return forms[(this.ordinal() + 1) % forms.length];
    }

    public static TensoraForm fromId(String id) {
        String normalized = id == null ? "" : id.toLowerCase(Locale.ROOT);
        for (TensoraForm form : values()) {
            if (form.id.equals(normalized)) {
                return form;
            }
        }
        return TENSORA;
    }
}
