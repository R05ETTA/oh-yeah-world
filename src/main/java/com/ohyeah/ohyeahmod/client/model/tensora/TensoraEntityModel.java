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

    @Override
    public void setupAnim(
            TensoraEntity entity,
            float limbAngle,
            float limbDistance,
            float ageInTicks,
            float netHeadYaw,
            float headPitch
    ) {
        boolean eggModel = this.form == TensoraForm.EGG;
        String expression = normalizeExpression(entity.getExpression(), eggModel);
        List<TensoraAnimationController.Play> plays = this.plays;
        plays.clear();
        String override = entity.getAnimation();
        boolean forced = override != null && !override.isBlank()
                && !"auto".equalsIgnoreCase(override)
                && this.rig.clips().containsKey(override);
        float walk = Mth.clamp(limbDistance * 3.0F, 0.0F, 1.0F);

        String oneShot = entity.getOneShotAnimation();
        TensoraRuntimeModel.ClipData oneShotClip = oneShot == null || oneShot.isEmpty()
                ? null
                : this.rig.clips().get(oneShot);
        float elapsedOneShotTicks = ageInTicks - entity.getOneShotStartTick();
        boolean activeOneShot = oneShotClip != null && oneShotClip.duration() > 0.0F
                && elapsedOneShotTicks >= 0.0F
                && elapsedOneShotTicks < oneShotClip.duration() * 20.0F;
        boolean exclusiveOneShot = activeOneShot && isExclusiveOneShot(oneShot);

        if (!exclusiveOneShot) {
            if (eggModel) {
                boolean luanluan = entity.getForm() == TensoraForm.LUANLUAN;
                if (entity.isSitting()) {
                    plays.add(new TensoraAnimationController.Play("sit", 1.0F, ageInTicks / 20.0F));
                } else if (forced && !isEggIdleVariant(override)) {
                    plays.add(new TensoraAnimationController.Play(override, 1.0F, ageInTicks / 20.0F));
                } else {
                    String idleClip = eggIdleVariant(override);
                    if (luanluan) {
                        float roll = luanluanMoveWeight(entity, walk);
                        if (roll < 1.0F) {
                            plays.add(new TensoraAnimationController.Play(idleClip, 1.0F - roll, ageInTicks / 20.0F));
                        }
                        if (roll > 0.0F) {
                            plays.add(new TensoraAnimationController.Play("rock", roll, ageInTicks / 20.0F));
                        }
                    } else {
                        String moveClip = eggMoveClip(idleClip);
                        if (walk < 1.0F) {
                            plays.add(new TensoraAnimationController.Play(idleClip, 1.0F - walk, ageInTicks / 20.0F));
                        }
                        if (walk > 0.0F) {
                            plays.add(new TensoraAnimationController.Play(moveClip, walk, ageInTicks / 20.0F));
                        }
                    }
                }
            } else if (forced) {
                plays.add(new TensoraAnimationController.Play(override, 1.0F, ageInTicks / 20.0F));
            } else if (entity.isSitting()) {
                plays.add(new TensoraAnimationController.Play("sit", 1.0F, ageInTicks / 20.0F));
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
        }

        if (activeOneShot) {
            float weight = 1.0F;
            if (!exclusiveOneShot) {
                float durationTicks = oneShotClip.duration() * 20.0F;
                float fadeIn = 2.0F;
                float fadeOut = 3.0F;
                if (elapsedOneShotTicks < fadeIn) {
                    weight = elapsedOneShotTicks / fadeIn;
                } else if (elapsedOneShotTicks > durationTicks - fadeOut) {
                    weight = (durationTicks - elapsedOneShotTicks) / fadeOut;
                }
            }
            plays.add(new TensoraAnimationController.Play(
                    oneShot,
                    Mth.clamp(weight, 0.0F, 1.0F),
                    elapsedOneShotTicks / 20.0F
            ));
        }

        if (eggModel && supportsBlink(expression)) {
            addBlinkPlay(plays, entity, ageInTicks);
        }

        TensoraAnimationController.apply(this.root, this.bones, this.allParts, this.rig, plays);
        this.configureAppearance(entity, expression, eggModel);
    }

    /** 这些动作在播放时替换基础姿态，而不是叠加在基础动作上。 */
    private static boolean isExclusiveOneShot(String animation) {
        return "sit_down".equals(animation)
                || "stand_up".equals(animation)
                || "hurt_sit".equals(animation)
                || "soothe_sit".equals(animation);
    }

    private static boolean isEggIdleVariant(String animation) {
        return "idle_bm".equals(animation) || "idle_bn".equals(animation) || "idle_bo".equals(animation);
    }

    private static String eggIdleVariant(String animation) {
        return switch (animation == null ? "" : animation) {
            case "idle_bn" -> "idle_bn";
            case "idle_bo" -> "idle_bo";
            default -> "idle_bm";
        };
    }

    private static String eggMoveClip(String idleClip) {
        return switch (idleClip) {
            case "idle_bn" -> "move_bn";
            case "idle_bo" -> "move_bo";
            default -> "move_bm";
        };
    }

    private static float luanluanMoveWeight(TensoraEntity entity, float walk) {
        double horizontalSpeed = Math.hypot(entity.getDeltaMovement().x, entity.getDeltaMovement().z);
        return Math.max(walk, Mth.clamp((float) (horizontalSpeed / 0.30D), 0.0F, 1.0F));
    }

    /** 眨眼节奏：单次眨眼、双次眨眼与长时间眨眼循环按实体错开的相位轮流出现。 */
    private static void addBlinkPlay(List<TensoraAnimationController.Play> plays, TensoraEntity entity, float ageInTicks) {
        double blinkTime = (ageInTicks + entity.getId() * 17.0F) / 20.0D;
        double cycle = blinkTime % 12.0D;
        if (cycle < 0.0D) {
            cycle += 12.0D;
        }
        if (cycle < 0.25D) {
            plays.add(new TensoraAnimationController.Play("blink_once", 1.0F, (float) cycle));
        } else if (cycle >= 3.0D && cycle < 3.55D) {
            plays.add(new TensoraAnimationController.Play("blink_pair", 1.0F, (float) (cycle - 3.0D)));
        } else {
            plays.add(new TensoraAnimationController.Play("blink_idle", 1.0F, (float) blinkTime));
        }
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
        // 相机方向由 TensoraMeshRenderer 内部按当前 pose（含 root 变换）统一转到局部空间，
        // 这里保持世界空间原值，避免二次逆变换导致朝向筛选与法线采样错位。
        this.meshRenderer.render(
                poseStack,
                consumer,
                packedLight,
                packedOverlay,
                color,
                this.lodLevel,
                this.cameraDirX,
                this.cameraDirY,
                this.cameraDirZ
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
