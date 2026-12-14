package uz.wzf.visual.cosmetics;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Matrix4f;
import uz.wzf.visual.config.WzfConfig;

public class WzfCosmeticLayer extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    private static final Identifier CROWN_TEX = Identifier.of("wzf_visual", "textures/cosmetics/crown.png");
    private static final Identifier SANTA_TEX = Identifier.of("wzf_visual", "textures/cosmetics/santa_hat.png");
    private static final Identifier DRAGON_WINGS_TEX = Identifier.of("wzf_visual", "textures/cosmetics/dragon_wings.png");
    private static final Identifier FROST_WINGS_TEX = Identifier.of("wzf_visual", "textures/cosmetics/frost_wings.png");
    private static final Identifier GHOST_PET_TEX = Identifier.of("wzf_visual", "textures/cosmetics/ghost_pet.png");
    private static final Identifier WOLF_PET_TEX = Identifier.of("wzf_visual", "textures/cosmetics/snow_wolf.png");

    public WzfCosmeticLayer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> context) {
        super(context);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertices, int light,
                       PlayerEntityRenderState state, float limbAngle, float limbDistance) {
        WzfConfig cfg = WzfConfig.get();

        // 1. Shlyapa / Oltin Toj (2-rasmdagi toj yoki qishki qalpoq)
        if (!"none".equals(cfg.hat)) {
            Identifier tex = "santa".equals(cfg.hat) ? SANTA_TEX : CROWN_TEX;
            matrices.push();
            getContextModel().head.rotate(matrices);
            matrices.translate(0.0f, -0.62f, 0.0f);
            float scale = "crown".equals(cfg.hat) ? 0.56f : 0.62f;
            renderCrossedAndLayered(matrices, vertices, tex, light, scale);
            matrices.pop();
        }

        // 2. Elytrasiz Qanotlar (Olovli Qanot / Muzli Qanot)
        if (!"none".equals(cfg.wings)) {
            Identifier wingTex = "frost_wings".equals(cfg.wings) ? FROST_WINGS_TEX : DRAGON_WINGS_TEX;
            float flap = MathHelper.sin(state.age * 0.14f * cfg.wingFlapSpeed) * 16.0f + 22.0f;
            float s = 0.95f * cfg.wingScale;

            matrices.push();
            getContextModel().body.rotate(matrices);
            matrices.translate(0.0f, 0.06f, 0.16f);

            // Chap qanot
            matrices.push();
            matrices.translate(-0.08f, 0.0f, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(flap));
            drawTexturedQuad(matrices, vertices, wingTex, light, -s, -0.15f, 0.0f, s, 0.0f, 1.0f, 0.0f, 1.0f);
            matrices.pop();

            // O'ng qanot (ko'zguda)
            matrices.push();
            matrices.translate(0.08f, 0.0f, 0.0f);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-flap));
            drawTexturedQuad(matrices, vertices, wingTex, light, 0.0f, -0.15f, s, s, 1.0f, 0.0f, 0.0f, 1.0f);
            matrices.pop();

            matrices.pop();
        }

        // 3. Yelkada suzuvchi Pet (2-rasmdagi oq arvoh yoki qor bo'risi)
        if (!"none".equals(cfg.pet)) {
            Identifier petTex = "snow_wolf".equals(cfg.pet) ? WOLF_PET_TEX : GHOST_PET_TEX;
            float bob = MathHelper.sin(state.age * 0.12f) * 0.07f;
            matrices.push();
            getContextModel().body.rotate(matrices);
            matrices.translate(-0.56f, -0.34f + bob, -0.05f);
            renderCrossedAndLayered(matrices, vertices, petTex, light, 0.42f);
            matrices.pop();
        }
    }

    private void renderCrossedAndLayered(MatrixStack matrices, VertexConsumerProvider vertices,
                                         Identifier tex, int light, float size) {
        float h = size * 0.5f;
        matrices.push();
        drawTexturedQuad(matrices, vertices, tex, light, -h, -h, h, size, 0f, 1f, 0f, 1f);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0f));
        drawTexturedQuad(matrices, vertices, tex, light, -h, -h, h, size, 0f, 1f, 0f, 1f);
        matrices.pop();
    }

    private void drawTexturedQuad(MatrixStack matrices, VertexConsumerProvider vertices, Identifier tex, int light,
                                  float x0, float y0, float x1, float height,
                                  float u0, float u1, float v0, float v1) {
        VertexConsumer vc = vertices.getBuffer(RenderLayer.getEntityTranslucent(tex));
        Matrix4f mat = matrices.peek().getPositionMatrix();
        float y1 = y0 + height;
        vc.vertex(mat, x0, y0, 0f).color(255, 255, 255, 255).texture(u0, v0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 0f, 1f);
        vc.vertex(mat, x1, y0, 0f).color(255, 255, 255, 255).texture(u1, v0).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 0f, 1f);
        vc.vertex(mat, x1, y1, 0f).color(255, 255, 255, 255).texture(u1, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 0f, 1f);
        vc.vertex(mat, x0, y1, 0f).color(255, 255, 255, 255).texture(u0, v1).overlay(OverlayTexture.DEFAULT_UV).light(light).normal(0f, 0f, 1f);
    }
}
