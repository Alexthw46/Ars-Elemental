package alexthw.ars_elemental.common.entity.familiars;

import alexthw.ars_elemental.common.entity.WraithEntity;
import alexthw.ars_elemental.registry.ModEntities;
import com.hollingsworth.arsnouveau.api.event.SpellModifierEvent;
import com.hollingsworth.arsnouveau.api.spell.SpellSchools;
import com.hollingsworth.arsnouveau.common.entity.familiar.FamiliarEntity;
import com.hollingsworth.arsnouveau.common.entity.familiar.FlyingFamiliarEntity;
import com.hollingsworth.arsnouveau.common.entity.familiar.ISpellCastListener;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.jetbrains.annotations.NotNull;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

import java.util.Arrays;
import java.util.List;

import static alexthw.ars_elemental.ArsElemental.prefix;
import static com.hollingsworth.arsnouveau.common.event.FamiliarEvents.getFamiliars;

public class WraithFamiliar extends FlyingFamiliarEntity implements ISpellCastListener {

    public static final EntityDataAccessor<Boolean> TOTEM = SynchedEntityData.defineId(WraithFamiliar.class, EntityDataSerializers.BOOLEAN);

    public WraithFamiliar(EntityType<? extends PathfinderMob> p_i48575_1_, Level p_i48575_2_) {
        super(p_i48575_1_, p_i48575_2_);
    }

    public WraithFamiliar(Level p_i48575_2_) {
        super(ModEntities.WRAITH_FAMILIAR.get(), p_i48575_2_);
    }

    public static void totemEvent(final LivingDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof Player player))
            return;

        List<FamiliarEntity> wraiths = getFamiliars((familiarEntity -> familiarEntity instanceof WraithFamiliar fam && fam.getOwner() != null && fam.getOwner().equals(event.getEntity()) && fam.hasTotem()));
        if (!wraiths.isEmpty()) {
            ((WraithFamiliar) wraiths.getFirst()).useTotem(entity);
            event.setCanceled(true);
        }
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new WaterAvoidingRandomFlyingGoal(this, 1.0D));
    }

    @Override
    protected @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
        if (!player.level.isClientSide && player.equals(getOwner())) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.is(Items.TOTEM_OF_UNDYING)) {
                if (!player.hasInfiniteMaterials()) {
                    stack.shrink(1);
                }
                setTotem(true);
                return InteractionResult.SUCCESS;
            }
            if (player.getMainHandItem().is(Tags.Items.DYES)) {
                DyeColor color = DyeColor.getColor(stack);
                if (color == null || this.entityData.get(COLOR).equals(color.getName()) || Arrays.stream(WraithEntity.Variants.values()).noneMatch(v -> v.toString().equals(color.getName()))) {
                    return InteractionResult.SUCCESS;
                }
                setColor(color);
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    public boolean hasTotem() {
        return entityData.get(TOTEM);
    }

    public void setTotem(boolean totem) {
        entityData.set(TOTEM, totem);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder pBuilder) {
        super.defineSynchedData(pBuilder);
        pBuilder.define(TOTEM, false);
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("hasTotem", hasTotem());
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        setTotem(tag.getBoolean("hasTotem"));
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>(this, "idle", 0, this::idle));
    }

    private PlayState idle(AnimationState<WraithFamiliar> event) {
        event.setAndContinue(RawAnimation.begin().thenLoop("idle"));
        return PlayState.CONTINUE;
    }

    @Override
    public void onModifier(SpellModifierEvent event) {
        // if the mermaid is alive and the owner is the player who cast the spell, and the spell is a water spell, increase the damage of the spell by 2
        if (this.isAlive() && this.getOwner() != null && this.getOwner().equals(event.caster) && SpellSchools.NECROMANCY.isPartOfSchool(event.spellPart)) {
            event.builder.addDamageModifier(2.0D);
        }
    }

    private void useTotem(LivingEntity entity) {
        // TRIGGERED
        entity.setHealth(1.0F);
        entity.removeAllEffects();
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
        entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
        entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 800, 0));
        entity.level.broadcastEntityEvent(entity, (byte) 35);
        setTotem(false);
    }

    public @NotNull ResourceLocation getTexture() {
        return prefix("textures/entity/wraith_" + (getColor().isEmpty() ? WraithEntity.Variants.GREEN.toString() : getColor()) + ".png");
    }

}
