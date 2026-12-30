package com.ohyeah.ohyeahmod.client.model.tensora;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraForm;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 独立 Tensora 模型：阶段骨架、表情、姿态、动画混合、LOD 与嘴部挂点。 */
public final class TensoraEntityModel extends HierarchicalModel<TensoraEntity> {
    public static final ModelLayerLocation TENSORA_LAYER = layer("tensora");
    public static final ModelLayerLocation KING_LAYER = layer("tensora_king");
    public static final ModelLayerLocation EGG_LAYER = layer("tensora_egg");

    private static final String[] TENSORA_EXPRESSIONS = {
            "expr_smile", "expr_joy", "expr_cry", "anger_common", "expr_annoyed",
            "expr_angry", "sad_common", "expr_pout", "expr_near_cry"
    };
    private static final String[] EGG_EXPRESSIONS = {
            "expr_cd_default", "expr_ck_joy", "expr_cm_pout",
            "expr_cn_near_cry", "expr_co_tears", "expr_cf_cry"
    };

    private final ModelPart root;
    private final TensoraForm form;
    private final TensoraRuntimeModel.RigData rig;
    private final Map<String, ModelPart> bones;
    private final List<ModelPart> allParts;
    private final List<TensoraAnimationController.Play> plays = new ArrayList<>(6);
    private final Matrix4f scratchMatrix = new Matrix4f();
    private final Vector3f scratchDir = new Vector3f();
    private final TensoraMeshRenderer meshRenderer;

    private TensoraLod.Level lodLevel = TensoraLod.Level.NEAR;
    private float cameraDirX;
    private float cameraDirY;
    private float cameraDirZ;
    private float cameraRightX;
    private float cameraRightY;
    private float cameraRightZ;
    private float cameraUpX;
    private float cameraUpY;
    private float cameraUpZ;
    private boolean shellMode;

    public TensoraEntityModel(ModelPart bakedRoot, TensoraForm form) {
        this.root = bakedRoot.getChild("root");
        this.form = form;
        boolean egg = form == TensoraForm.EGG;
        this.rig = egg
                ? TensoraRuntimeModel.loadEgg()
                : TensoraRuntimeModel.loadTensora();
        this.bones = TensoraAnimationController.indexBones(this.root, this.rig);
        List<ModelPart> resetParts = new ArrayList<>(this.bones.size() + 1);
        resetParts.add(this.root);
        resetParts.addAll(this.bones.values());
        this.allParts = List.copyOf(resetParts);
        this.meshRenderer = new TensoraMeshRenderer(
                this.root,
                this.rig,
                this.bones,
                form == TensoraForm.KING,
                TensoraRuntimeModel.layerTextureWidth(this.rig),
                TensoraRuntimeModel.layerTextureHeight(this.rig, egg),
                egg
        );
    }

    private static ModelLayerLocation layer(String path) {
        return new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(OhYeah.MODID, path), "main");
    }

    public TensoraForm getForm() {
        return this.form;
    }

    public void setRenderContext(
            TensoraLod.Level level,
            float dirX, float dirY, float dirZ,
            float rightX, float rightY, float rightZ,
            float upX, float upY, float upZ
    ) {
        this.lodLevel = level;
        this.cameraDirX = dirX;
        this.cameraDirY = dirY;
        this.cameraDirZ = dirZ;
        this.cameraRightX = rightX;
        this.cameraRightY = rightY;
        this.cameraRightZ = rightZ;
        this.cameraUpX = upX;
        this.cameraUpY = upY;
        this.cameraUpZ = upZ;
    }

    /** 栾栾形态的透明外壳通道：置 true 时只绘制外壳网格。 */
    public void setShellMode(boolean shellMode) {
        this.shellMode = shellMode;
    }

    /** 供外部挂件使用的骨骼访问，例如 mouth_hold。 */
    public ModelPart getPart(String name) {
        return this.bones.get(name);
    }

    public ModelPart mouthHold() {
        return this.bones.get("mouth_hold");
    }

    public float clipDurationTicks(String clip) {
        TensoraRuntimeModel.ClipData data = this.rig.clips().get(clip);
        return data == null ? 0.0F : data.duration() * 20.0F;
    }

    public boolean hasClip(String clip) {
        return this.rig.clips().containsKey(clip);
    }

    @Override
    public void setupAnim(
            TensoraEntity entity,
            float limbAngle,
            float limbDistance,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        boolean egg = this.form == TensoraForm.EGG;
        String expression = normalizeExpression(entity.getExpression(), egg);
        List<TensoraAnimationController.Play> plays = this.plays;
        plays.clear();
        String override = entity.getAnimation();
        boolean forced = override != null && !override.isBlank()
                && !"auto".equalsIgnoreCase(override)
                && this.rig.clips().containsKey(override);
        float walk = Mth.clamp(limbDistance * 3.0F, 0.0F, 1.0F);

        if (forced) {
            plays.add(new TensoraAnimationController.Play(override, 1.0F, ageInTicks / 20.0F));
        } else if (entity.isSitting()) {
            plays.add(new TensoraAnimationController.Play("sit", 1.0F, ageInTicks / 20.0F));
        } else if (egg) {
            if (walk < 1.0F) {
                plays.add(new TensoraAnimationController.Play("idle_bm", 1.0F - walk, ageInTicks / 20.0F));
            }
            if (walk > 0.0F) {
                plays.add(new TensoraAnimationController.Play("move_bm", walk, ageInTicks / 20.0F));
            }
        } else if (entity.hasCarriedObject()) {
            plays.add(new TensoraAnimationController.Play("carry", 1.0F, ageInTicks / 20.0F));
        } else {
            if (walk < 1.0F) {
                plays.add(new TensoraAnimationController.Play("idle", 1.0F - walk, ageInTicks / 20.0F));
            }
            if (walk > 0.0F) {
                plays.add(new TensoraAnimationController.Play("walk", walk, ageInTicks / 20.0F));
            }
        }

        String oneShot = entity.getOneShotAnimation();
        if (oneShot != null && !oneShot.isEmpty()) {
            TensoraRuntimeModel.ClipData clip = this.rig.clips().get(oneShot);
            if (clip != null && clip.duration() > 0.0F) {
                float elapsedTicks = ageInTicks - entity.getOneShotStartTick();
                float durationTicks = clip.duration() * 20.0F;
                if (elapsedTicks >= 0.0F && elapsedTicks < durationTicks) {
                    float fadeIn = 2.0F;
                    float fadeOut = 3.0F;
                    float weight = 1.0F;
                    if (elapsedTicks < fadeIn) {
                        weight = elapsedTicks / fadeIn;
                    } else if (elapsedTicks > durationTicks - fadeOut) {
                        weight = (durationTicks - elapsedTicks) / fadeOut;
                    }
                    plays.add(new TensoraAnimationController.Play(
                            oneShot,
                            Mth.clamp(weight, 0.0F, 1.0F),
                            elapsedTicks / 20.0F
                    ));
                }
            }
        }

        if (egg && supportsBlink(expression)) {
            plays.add(new TensoraAnimationController.Play(
                    "blink_idle",
                    1.0F,
                    (ageInTicks + entity.getId() * 17.0F) / 20.0F
            ));
        }

        TensoraAnimationController.apply(this.root, this.bones, this.allParts, this.rig, plays);
        this.configureAppearance(entity, expression, egg);
    }

    @Override
    public void renderToBuffer(
            PoseStack poseStack,
            VertexConsumer consumer,
            int packedLight,
            int packedOverlay,
            int color
    ) {
        if (this.shellMode) {
            TensoraLuanluanShellMesh.get().render(
                    poseStack,
                    consumer,
                    packedLight,
                    this.lodLevel == TensoraLod.Level.FAR,
                    this.cameraDirX,
                    this.cameraDirY,
                    this.cameraDirZ,
                    this.cameraRightX,
                    this.cameraRightY,
                    this.cameraRightZ,
                    this.cameraUpX,
                    this.cameraUpY,
                    this.cameraUpZ
            );
            return;
        }
        this.scratchMatrix.set(poseStack.last().pose()).invert();
        this.scratchDir.set(this.cameraDirX, this.cameraDirY, this.cameraDirZ);
        this.scratchMatrix.transformDirection(this.scratchDir);
        this.meshRenderer.render(
                poseStack,
                consumer,
                packedLight,
                packedOverlay,
                color,
                this.lodLevel,
                this.scratchDir.x(),
                this.scratchDir.y(),
                this.scratchDir.z()
        );
    }

    public static String normalizeExpression(String raw, boolean egg) {
        String value = raw == null ? "" : raw.toLowerCase(Locale.ROOT);
        if (egg) {
            return switch (value) {
                case "joy", "ck" -> "joy";
                case "pout", "cm" -> "pout";
                case "near_cry", "cn" -> "near_cry";
                case "tears", "co" -> "tears";
                case "cry", "cf" -> "cry";
                default -> "default";
            };
        }
        return switch (value) {
            case "joy" -> "joy";
            case "cry" -> "cry";
            case "annoyed" -> "annoyed";
            case "angry" -> "angry";
            case "pout" -> "pout";
            case "near_cry" -> "near_cry";
            default -> "smile";
        };
    }

    public static boolean supportsBlink(String normalizedExpression) {
        return !"joy".equals(normalizedExpression) && !"cry".equals(normalizedExpression);
    }

    private void configureAppearance(TensoraEntity entity, String expression, boolean egg) {
        boolean hideLeft = entity.isLeftFootHidden();
        boolean hideRight = entity.isRightFootHidden();
        boolean noFeet = entity.hasNoFeet();

        if (egg) {
            for (String group : EGG_EXPRESSIONS) {
                this.setVisible(group, false);
            }
            switch (expression) {
                case "joy" -> this.setVisible("expr_ck_joy", true);
                case "pout" -> this.setVisible("expr_cm_pout", true);
                case "near_cry" -> this.setVisible("expr_cn_near_cry", true);
                case "tears" -> {
                    this.setVisible("expr_cn_near_cry", true);
                    this.setVisible("expr_co_tears", true);
                }
                case "cry" -> this.setVisible("expr_cf_cry", true);
                default -> this.setVisible("expr_cd_default", true);
            }
            this.setVisible("pad_l", !noFeet && !hideLeft);
            this.setVisible("pad_r", !noFeet && !hideRight);
            return;
        }

        for (String group : TENSORA_EXPRESSIONS) {
            this.setVisible(group, false);
        }
        switch (expression) {
            case "joy" -> this.setVisible("expr_joy", true);
            case "cry" -> this.setVisible("expr_cry", true);
            case "annoyed" -> {
                this.setVisible("anger_common", true);
                this.setVisible("expr_annoyed", true);
            }
            case "angry" -> {
                this.setVisible("anger_common", true);
                this.setVisible("expr_angry", true);
            }
            case "pout" -> {
                this.setVisible("sad_common", true);
                this.setVisible("expr_pout", true);
            }
            case "near_cry" -> {
                this.setVisible("sad_common", true);
                this.setVisible("expr_near_cry", true);
            }
            default -> this.setVisible("expr_smile", true);
        }
        this.setVisible("cat_ears", entity.hasCatEars());
        this.setVisible("scarf", entity.hasScarf());
        this.setVisible("foot", !noFeet && (!hideLeft || !hideRight));
        this.setVisible("left_foot", !noFeet && !hideLeft);
        this.setVisible("right_foot", !noFeet && !hideRight);
        this.setVisible("ends_free_left", !entity.hasScarf());
        this.setVisible("ends_free_right", !entity.hasScarf());
        this.setVisible("lock_draped", entity.hasScarf());
    }

    private void setVisible(String name, boolean visible) {
        ModelPart part = this.bones.get(name);
        if (part != null) {
            part.visible = visible;
        }
    }

    @Override
    public ModelPart root() {
        return this.root;
    }
}
