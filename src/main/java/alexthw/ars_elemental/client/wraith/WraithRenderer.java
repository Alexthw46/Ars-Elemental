package alexthw.ars_elemental.client.wraith;

import alexthw.ars_elemental.common.entity.WraithEntity;
import alexthw.ars_elemental.common.entity.familiars.WraithFamiliar;
import com.hollingsworth.arsnouveau.client.particle.GlowParticleData;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

import java.util.Optional;

public class WraithRenderer<M extends LivingEntity & GeoEntity> extends GeoEntityRenderer<M> {


    public WraithRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, new WraithModel<>());
    }

    @Override
    public void renderFinal(PoseStack poseStack, M animatable, BakedGeoModel model, MultiBufferSource bufferSource, @Nullable VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay, int colour) {
        super.renderFinal(poseStack, animatable, model, bufferSource, buffer, partialTick, packedLight, packedOverlay, colour);

        Optional<GeoBone> lantern = model.getBone("lantern");
        if (lantern.isEmpty()) return;
        String variant = switch (animatable) {
            case WraithEntity w -> w.getColor();
            case WraithFamiliar w -> w.getColor();
            default -> "green";
        };
        int offset = switch (variant) {
            case "blue" -> 1;
            case "red" -> 2;
            case "purple" -> 3;
            default -> 0;
        };
        if (animatable.tickCount % 4 != offset) return;
        ParticleColor color = switch (variant) {
            case "red" -> new ParticleColor(255, 50, 20);
            case "purple" -> new ParticleColor(255, 50, 255);
            case "blue" -> new ParticleColor(20, 50, 255);
            default -> new ParticleColor(50, 255, 20);
        };
        var pos = lantern.get().getWorldPosition();
        animatable.level().addParticle(GlowParticleData.createData(color, false, 0.20f, 0.7f, 55),
                pos.x() + ParticleUtil.inRange(-0.1, 0.1), pos.y() - 0.25, pos.z() + ParticleUtil.inRange(-0.1, 0.1),
                ParticleUtil.inRange(-0.01, 0.01), 0.01, ParticleUtil.inRange(-0.01, 0.01));
        ParticleColor sideColor = switch (variant) {
            case "red" -> new ParticleColor(255, 100, 40);
            case "purple" -> new ParticleColor(255, 100, 255);
            case "blue" -> new ParticleColor(40, 100, 255);
            default -> new ParticleColor(100, 255, 40);
        };
        animatable.level().addParticle(GlowParticleData.createData(sideColor, false, 0.1f, 0.7f, 35),
                pos.x() + ParticleUtil.inRange(-0.1, 0.1), pos.y() - 0.25, pos.z() + ParticleUtil.inRange(-0.1, 0.1),
                ParticleUtil.inRange(-0.01, 0.01), 0.01, ParticleUtil.inRange(-0.01, 0.01));

    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull M animatable) {
        return animatable instanceof WraithEntity f ? f.getTexture() : super.getTextureLocation(animatable);
    }

    @Override
    public RenderType getRenderType(M animatable, ResourceLocation texture, @org.jetbrains.annotations.Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }

}

