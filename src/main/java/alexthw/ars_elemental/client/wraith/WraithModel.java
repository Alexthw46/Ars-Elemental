package alexthw.ars_elemental.client.wraith;

import alexthw.ars_elemental.common.entity.WraithEntity;
import alexthw.ars_elemental.common.entity.familiars.WraithFamiliar;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

import static alexthw.ars_elemental.ArsElemental.prefix;

public class WraithModel<M extends LivingEntity & GeoEntity> extends GeoModel<M> {

    public static final ResourceLocation MODEL = prefix("geo/wraith.geo.json");
    public static final ResourceLocation DEF_TEXTURE = prefix("textures/entity/wraith_green.png");
    public static final ResourceLocation ANIMATIONS = prefix("animations/wraith.animations.json");

    @Override
    public ResourceLocation getModelResource(M object) {
        return MODEL;
    }

    @Override
    public ResourceLocation getTextureResource(M object) {
        return DEF_TEXTURE;
    }

    /**
     * This resource location needs to point to a JSON file of your animation file,
     * i.e. "geckolib:animations/frog_animation.json"
     *
     * @param animatable ignore
     * @return the animation file location
     */
    @Override
    public ResourceLocation getAnimationResource(M animatable) {
        return ANIMATIONS;
    }

    @Override
    public void setCustomAnimations(M entity, long uniqueID, AnimationState<M> customPredicate) {
        super.setCustomAnimations(entity, uniqueID, customPredicate);
        if (customPredicate == null) return;
        GeoBone head = this.getAnimationProcessor().getBone("bone");
        EntityModelData extraData = (EntityModelData) customPredicate.getExtraData().get(DataTickets.ENTITY_MODEL_DATA);
        head.setRotX(extraData.headPitch() * ((float) Math.PI / 330F));
        head.setRotY(extraData.netHeadYaw() * ((float) Math.PI / 330F));

        if (entity instanceof WraithEntity w) {
            this.getBone("skull").ifPresent(geoBone -> geoBone.setHidden(w.isTamed()));
            this.getBone("totem").ifPresent(geoBone -> geoBone.setHidden(true));
        } else if (entity instanceof WraithFamiliar w) {
            this.getBone("skull").ifPresent(geoBone -> geoBone.setHidden(true));
            this.getBone("totem").ifPresent(geoBone -> geoBone.setHidden(!w.hasTotem()));
        }
    }
}
