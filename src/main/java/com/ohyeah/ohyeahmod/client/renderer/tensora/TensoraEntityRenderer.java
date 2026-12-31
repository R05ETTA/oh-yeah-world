package com.ohyeah.ohyeahmod.client.renderer.tensora;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ohyeah.ohyeahmod.OhYeah;
import com.ohyeah.ohyeahmod.client.model.tensora.TensoraEntityModel;
import com.ohyeah.ohyeahmod.client.model.tensora.TensoraLod;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraEntity;
import com.ohyeah.ohyeahmod.entity.tensora.TensoraForm;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/** 独立 Tensora 预览实体渲染器。 */
public final class TensoraEntityRenderer extends EntityRenderer<TensoraEntity> {
    private static final ResourceLocation TENSORA_TEXTURE = texture("tensora_e2.png");
    private static final ResourceLocation KING_TEXTURE = texture("king_e2.png");
    private static final ResourceLocation EGG_TEXTURE = texture("egg.png");
    private static final ResourceLocation AMBER_TEXTURE = texture("amber.png");

    /** 每个形态各自持有渲染器与模型，避免在 render 过程中替换继承的 model 字段。 */
    private final FormRenderer tensoraRenderer;
    private final FormRenderer kingRenderer;
    private final FormRenderer eggRenderer;
    private final Map<TensoraEntity, TensoraLod.Level> lodLevels = new WeakHashMap<>();

    public TensoraEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.55F;
        this.tensoraRenderer = new FormRenderer(
                context,
                new TensoraEntityModel(context.bakeLayer(TensoraEntityModel.TENSORA_LAYER), TensoraForm.TENSORA),
                0.55F,
                TENSORA_TEXTURE
        );
        this.kingRenderer = new FormRenderer(
                context,
                new TensoraEntityModel(context.bakeLayer(TensoraEntityModel.KING_LAYER), TensoraForm.KING),
                0.55F,
                KING_TEXTURE
        );
        this.eggRenderer = new FormRenderer(
                context,
                new TensoraEntityModel(context.bakeLayer(TensoraEntityModel.EGG_LAYER), TensoraForm.EGG),
                0.55F,
                EGG_TEXTURE
        );
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(
                OhYeah.MODID,
                "tensora/runtime/rc2/textures/entities/" + name
        );
    }

    @Override
    public ResourceLocation getTextureLocation(TensoraEntity entity) {
        return switch (entity.getForm()) {
            case KING -> KING_TEXTURE;
            case EGG, LUANLUAN -> EGG_TEXTURE;
            case TENSORA -> TENSORA_TEXTURE;
        };
    }

    @Override
    public void render(
            TensoraEntity entity,
            float entityYaw,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight
    ) {
        TensoraForm form = entity.getForm();
        var mainCamera = Minecraft.getInstance().gameRenderer.getMainCamera();
        Vec3 camera = mainCamera.getPosition();
        Vector3f cameraRight = new Vector3f(mainCamera.getLeftVector()).negate();
        Vector3f cameraUp = new Vector3f(mainCamera.getUpVector());
        double dx = camera.x - entity.getX();
        double dy = camera.y - (entity.getY() + entity.getBbHeight() * 0.5);
        double dz = camera.z - entity.getZ();
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        float inv = (float) (1.0 / Math.max(0.001, distance));
        float dirX = (float) (dx * inv);
        float dirY = (float) (dy * inv);
        float dirZ = (float) (dz * inv);
        float scale = scaleOf(form);
        float effective = effectiveDistance(distance, scale);
        TensoraLod.Level level = this.resolveLevel(entity, effective);

        FormRenderer renderer = switch (form) {
            case KING -> this.kingRenderer;
            case EGG, LUANLUAN -> this.eggRenderer;
            case TENSORA -> this.tensoraRenderer;
        };
        TensoraEntityModel model = renderer.getModel();
        model.setRenderContext(
                level, dirX, dirY, dirZ,
                cameraRight.x, cameraRight.y, cameraRight.z,
                cameraUp.x, cameraUp.y, cameraUp.z
        );

        if (form == TensoraForm.LUANLUAN) {
            poseStack.pushPose();
            poseStack.translate(0.0F, entity.getBbHeight() * 0.5F, 0.0F);
            poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(entity.getRollAngle()));
            poseStack.translate(0.0F, -entity.getBbHeight() * 0.5F, 0.0F);
            // 第一遍：卵内幼崽核心（幼年贴图）
            model.setShellMode(false);
            renderer.setShellPass(false);
            renderer.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
            // 第二遍：半透明外壳
            model.setShellMode(true);
            renderer.setShellPass(true);
            renderer.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
            renderer.setShellPass(false);
            model.setShellMode(false);
            poseStack.popPose();
            return;
        }

        model.setShellMode(false);
        renderer.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
    }

    /**
     * 渲染缩放按各形态碰撞箱高度反推（模型自然高度：成年/大王 1.351 格、欧耶蛋 1.012 格、活卵外壳 1.325 格），
     * 使模型头顶与碰撞箱顶部对齐。
     */
    private static float scaleOf(TensoraForm form) {
        return switch (form) {
            case KING -> 1.628F;
            case EGG -> 0.692F;
            case LUANLUAN -> 0.3774F;
            case TENSORA -> 1.185F;
        };
    }

    private static float effectiveDistance(double distance, float entityScale) {
        int fov = Minecraft.getInstance().options.fov().get();
        float zoom = fov >= 70
                ? 1.0F
                : (float) (Math.tan(Math.toRadians(fov / 2.0)) / Math.tan(Math.toRadians(35.0)));
        return (float) (distance * zoom / Math.max(0.01F, entityScale));
    }

    private TensoraLod.Level resolveLevel(TensoraEntity entity, float effective) {
        if (entity.getForm() == TensoraForm.EGG || entity.getForm() == TensoraForm.LUANLUAN) {
            // 卵内核心与幼年按 4、8 分级，不读成年二进制表
            TensoraLod.Level level = effective >= 8.0F
                    ? TensoraLod.Level.FAR
                    : effective >= 4.0F ? TensoraLod.Level.MID : TensoraLod.Level.NEAR;
            this.lodLevels.put(entity, level);
            return level;
        }
        TensoraLod.Level previous = this.lodLevels.get(entity);
        TensoraLod.Level level;
        if (previous == null) {
            // 初次选择按 8、16 分级
            level = effective < 8.0F ? TensoraLod.Level.NEAR
                    : effective < 16.0F ? TensoraLod.Level.MID
                    : TensoraLod.Level.FAR;
        } else {
            level = switch (previous) {
                case NEAR -> effective >= 8.5F ? TensoraLod.Level.MID : TensoraLod.Level.NEAR;
                case MID -> effective < 7.5F ? TensoraLod.Level.NEAR
                        : effective >= 17.0F ? TensoraLod.Level.FAR : TensoraLod.Level.MID;
                case FAR -> effective < 15.0F ? TensoraLod.Level.MID : TensoraLod.Level.FAR;
            };
        }
        this.lodLevels.put(entity, level);
        return level;
    }

    /** 固定形态的渲染委托：模型与继承字段一一对应，渲染期间无需切换字段。 */
    private static final class FormRenderer extends MobRenderer<TensoraEntity, TensoraEntityModel> {
        private final ResourceLocation texture;
        private boolean shellPass;

        private FormRenderer(
                EntityRendererProvider.Context context,
                TensoraEntityModel model,
                float shadowRadius,
                ResourceLocation texture
        ) {
            super(context, model, shadowRadius);
            this.texture = texture;
            this.addLayer(new TensoraCarriedItemLayer(this));
        }

        private void setShellPass(boolean shellPass) {
            this.shellPass = shellPass;
        }

        @Override
        public ResourceLocation getTextureLocation(TensoraEntity entity) {
            if (entity.getForm() == TensoraForm.LUANLUAN) {
                return this.shellPass ? AMBER_TEXTURE : EGG_TEXTURE;
            }
            return this.texture;
        }

        @Override
        protected RenderType getRenderType(TensoraEntity entity, boolean visible, boolean translucent, boolean showBody) {
            if (entity.getForm() == TensoraForm.LUANLUAN) {
                return this.shellPass
                        ? RenderType.entityTranslucent(AMBER_TEXTURE)
                        : RenderType.entityCutoutNoCull(EGG_TEXTURE);
            }
            return super.getRenderType(entity, visible, translucent, showBody);
        }

        @Override
        protected void renderNameTag(
                TensoraEntity entity,
                Component displayName,
                PoseStack poseStack,
                MultiBufferSource bufferSource,
                int packedLight,
                float partialTick
        ) {
            if (this.shellPass) {
                return;
            }
            super.renderNameTag(entity, displayName, poseStack, bufferSource, packedLight, partialTick);
        }

        @Override
        protected void scale(TensoraEntity entity, PoseStack poseStack, float partialTick) {
            float scale = scaleOf(entity.getForm());
            poseStack.scale(scale, scale, scale);
        }
    }
}
