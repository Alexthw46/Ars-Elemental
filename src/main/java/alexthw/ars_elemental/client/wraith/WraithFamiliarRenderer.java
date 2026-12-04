package alexthw.ars_elemental.client.wraith;

import alexthw.ars_elemental.common.entity.familiars.WraithFamiliar;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class WraithFamiliarRenderer<M extends WraithFamiliar> extends WraithRenderer<M> {


    public WraithFamiliarRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(@NotNull M animatable) {
        return animatable instanceof WraithFamiliar f ? f.getTexture() : super.getTextureLocation(animatable);
    }


}

