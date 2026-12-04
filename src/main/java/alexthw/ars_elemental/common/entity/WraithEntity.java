package alexthw.ars_elemental.common.entity;

import alexthw.ars_elemental.common.blocks.wraith_block.DisenchantingAltarTile;
import alexthw.ars_elemental.common.entity.ai.DisenchantAltarGoal;
import alexthw.ars_elemental.common.entity.ai.ProjCastingGoal;
import alexthw.ars_elemental.registry.ModEntities;
import alexthw.ars_elemental.registry.ModItems;
import com.hollingsworth.arsnouveau.api.entity.IDispellable;
import com.hollingsworth.arsnouveau.api.item.IWandable;
import com.hollingsworth.arsnouveau.api.spell.EntitySpellResolver;
import com.hollingsworth.arsnouveau.api.spell.Spell;
import com.hollingsworth.arsnouveau.api.spell.SpellContext;
import com.hollingsworth.arsnouveau.api.spell.wrapped_caster.LivingCaster;
import com.hollingsworth.arsnouveau.api.util.NBTUtil;
import com.hollingsworth.arsnouveau.api.util.SummonUtil;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.client.particle.GlowParticleData;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.common.block.tile.IAnimationListener;
import com.hollingsworth.arsnouveau.common.entity.AbstractFlyingCreature;
import com.hollingsworth.arsnouveau.common.entity.goal.whirlisprig.FollowMobGoalBackoff;
import com.hollingsworth.arsnouveau.common.entity.goal.whirlisprig.FollowPlayerGoal;
import com.hollingsworth.arsnouveau.common.items.data.ICharmSerializable;
import com.hollingsworth.arsnouveau.common.items.data.PersistentFamiliarData;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.FlyingMoveControl;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomFlyingGoal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import static alexthw.ars_elemental.ArsElemental.prefix;

public class WraithEntity extends AbstractFlyingCreature implements GeoEntity, RangedAttackMob, IWandable, IDispellable, ICharmSerializable, IAnimationListener {

    public static final EntityDataAccessor<Boolean> TAMED = SynchedEntityData.defineId(WraithEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Boolean> CHANNELING = SynchedEntityData.defineId(WraithEntity.class, EntityDataSerializers.BOOLEAN);
    public static final EntityDataAccessor<Optional<BlockPos>> HOME = SynchedEntityData.defineId(WraithEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
    public static final EntityDataAccessor<String> COLOR = SynchedEntityData.defineId(WraithEntity.class, EntityDataSerializers.STRING);

    public static final RawAnimation attack = RawAnimation.begin().thenPlay("ring");
    public static final RawAnimation idle = RawAnimation.begin().thenLoop("idle");
    final AnimatableInstanceCache factory = GeckoLibUtil.createInstanceCache(this);
    int castCooldown = 0;
    AnimationController<WraithEntity> actionController;
    Spell spell = Spell.fromBinaryBase64("H4sIAAAAAAAA/+1VTY/TMBD9Lz6HVd2lC+TKVuJSsdpyQyiauNPW4NiW7Wxbqvx3xvlom1AQXaq9QA6xPR6/mXlvnOyZN6VesHRfJcyhkBZZ+pmB8xkqLFAHUOlK7ew6E+Ak6MyuQYHesqR20qZ8QihblzV29uFhOqWDKbKVA2/Zl4RZcEEKhZ9kgUpqirrvAXZhyLxUIN10uUQR4rIwQRodZ9YZOwPbJB92MfUehjaEWx1jfbTxpO+OIlnR/xS4dc4awP0x0zMBcJOtlNlQ0b7MH36JKYwy7hTrfWeg13gySdgqjgnLWcrfjs4WIyjzQCTGgoLU4V56yBWSdMGVWNFznoMuxbgvwId5q/dB+ONELgaHc1Qqc+iNhtAwKYNYs3R082ZS1Q3jjXrCSyCXZpt54RAJ5xTwtgYMDqT6vdQ9tMIsUNU8UialE131x/bz30qljvqcwaCY2pMwqMUu7vXX/G5cJc8Rs1GzHq+nZs3PxS29QO1lqIs7TDl1mYOFLH1kn4+ah79+N+L8jo+JMAsb3fb8/OHD9HHKBkR4i1iLvJtJPW8WoxvC3c1ge7refh84kOHUY4D78jeQ80a0OObteJFoS1D+D++g0Y/1rZF69ZxvWl46H67SAZOXaoBJvwNeHUw9p3+sCeaR3f8/tSv81M7sExFfiVipsPbQUEQPKkj8TYrVD8bPxfctCQAA");
    private boolean setBehaviors;

    public WraithEntity(EntityType<? extends AbstractFlyingCreature> type, Level worldIn) {
        super(type, worldIn);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        addGoalsAfterConstructor();
    }

    public WraithEntity(Level world, boolean tamed) {
        super(ModEntities.WRAITH_ENTITY.get(), world);
        this.moveControl = new FlyingMoveControl(this, 10, true);
        this.entityData.set(TAMED, tamed);
        addGoalsAfterConstructor();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20.0D).add(Attributes.FLYING_SPEED, 0.3F).add(Attributes.MOVEMENT_SPEED, 0.2F);
    }

    /**
     * Static predicate for determining whether a monster can spawn at the provided location, incorporating a check of the current light level at the location.
     */
    public static boolean checkMonsterSpawnRules(
            EntityType<? extends PathfinderMob> type, ServerLevelAccessor level, MobSpawnType spawnType, BlockPos pos, RandomSource random
    ) {
        return (MobSpawnType.ignoresLightRequirements(spawnType) || Monster.isDarkEnoughToSpawn(level, pos, random))
                && checkMobSpawnRules(type, level, spawnType, pos, random);
    }

    // Client-side inside WraithEntity#tick() when channeling a target altarPos
    public static void spawnChannelingParticles(Level level, WraithEntity wraith, BlockPos altarPos) {
        if (!level.isClientSide) return;

        float progressRatio = 0.0F;
        if (level.getBlockEntity(altarPos) instanceof DisenchantingAltarTile altar) {
            progressRatio = Mth.clamp(
                    (float) altar.getWorkProgress() / (float) DisenchantingAltarTile.WORK_THRESHOLD,
                    0.0F,
                    1.0F
            );
        }

        double time = ClientInfo.ticksInGame + wraith.getId() * 13.0D;
        double speed = 0.10D + (progressRatio * 0.14D); // Accelerates subtly as progress nears 100%
        double angle = time * speed;

        // 1. Tight wisp orbit around the Wraith's lantern/upper body
        Vec3 wraithAnchor = wraith.position().add(0.0D, .15D, 0.0D);
        double orbitRadius = 0.55D;
        double ox = wraithAnchor.x + Math.cos(angle) * orbitRadius;
        double oy = wraithAnchor.y + Math.sin(time * 0.18D) * 0.12D;
        double oz = wraithAnchor.z + Math.sin(angle) * orbitRadius;

        level.addParticle(
                GlowParticleData.createData(new ParticleColor(120, 220, 155)),
                ox, oy, oz,
                0.0D, 0.01D, 0.0D
        );

        // 2. Soul mote rising from the altar toward the Wraith every few client ticks
        if (ClientInfo.ticksInGame % 3 == 0) {
            Vec3 start = Vec3.atCenterOf(altarPos).add(
                    Math.cos(angle * 1.5D) * 0.35D,
                    0.65D,
                    Math.sin(angle * 1.5D) * 0.35D
            );
            Vec3 dir = wraithAnchor.subtract(start).normalize().scale(0.08D);

            level.addParticle(
                    GlowParticleData.createData(new ParticleColor(175, 110, 255)),
                    start.x, start.y, start.z,
                    dir.x, dir.y, dir.z
            );
            level.addParticle(ParticleTypes.ENCHANT, start.x, start.y, start.z,
                    dir.x, dir.y, dir.z
            );
        }
    }

    private static PlayState attackPredicate(AnimationState<WraithEntity> event) {

        if (event.getAnimatable().isChanneling()) {
            return event.setAndContinue(RawAnimation.begin().thenLoop("ring"));
        }

        if (event.isCurrentAnimation(attack) && event.getAnimatable().attackAnim < 240) {
            event.getAnimatable().attackAnim++;
            return PlayState.CONTINUE;
        }

        // Defaults to flapping animation if in the air and not attacking
        return PlayState.STOP;
    }

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level world) {
        FlyingPathNavigation flyingpathnavigator = new FlyingPathNavigation(this, world);
        flyingpathnavigator.setCanOpenDoors(false);
        flyingpathnavigator.setCanFloat(true);
        flyingpathnavigator.setCanPassDoors(true);
        return flyingpathnavigator;
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return !isTamed();
    }

    public List<WrappedGoal> getGoals() {
        return this.entityData.get(TAMED) ? getTamedGoals() : getUntamedGoals();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        builder.define(TAMED, false);
        builder.define(CHANNELING, false);
        builder.define(HOME, Optional.empty());
        builder.define(COLOR, Variants.GREEN.toString());
    }

    public boolean isTamed() {
        return this.entityData.get(TAMED);
    }

    public void setTamed(boolean tamed) {
        this.entityData.set(TAMED, tamed);
    }

    public boolean isChanneling() {
        return this.entityData.get(CHANNELING);
    }

    public void setChanneling(boolean channeling) {
        this.entityData.set(CHANNELING, channeling);
    }

    @Override
    public boolean hurt(@NotNull DamageSource pSource, float pAmount) {
        return isTamed() && SummonUtil.canSummonTakeDamage(pSource) && super.hurt(pSource, pAmount) || !isTamed() && super.hurt(pSource, pAmount);
    }

    protected void addGoalsAfterConstructor() {
        if (this.level.isClientSide())
            return;

        for (WrappedGoal goal : getGoals()) {
            this.goalSelector.addGoal(goal.getPriority(), goal.getGoal());
        }
    }

    public List<WrappedGoal> getTamedGoals() {
        List<WrappedGoal> list = new ArrayList<>();
        list.add(new WrappedGoal(3, new RandomLookAroundGoal(this)));
        list.add(new WrappedGoal(2, new FloatGoal(this)));
        list.add(new WrappedGoal(1, new DisenchantAltarGoal(this)));
        return list;
    }

    public List<WrappedGoal> getUntamedGoals() {
        List<WrappedGoal> list = new ArrayList<>();
        list.add(new WrappedGoal(5, new FollowMobGoalBackoff(this, 1.0D, 6.0F, 9.0F, 0.25f)));
        list.add(new WrappedGoal(5, new FollowPlayerGoal(this, 1.0D, 6.0F, 9.0F)));
        list.add(new WrappedGoal(2, new RandomLookAroundGoal(this)));
        list.add(new WrappedGoal(2, new WaterAvoidingRandomFlyingGoal(this, 1.0D)));
        list.add(new WrappedGoal(0, new FloatGoal(this)));
        list.add(new WrappedGoal(3, new ProjCastingGoal<>(this, 1.1d, 48f, () -> castCooldown <= 0, 0, 10)));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this));

        return list;
    }

    @Override
    public void tick() {
        super.tick();
        SummonUtil.healOverTime(this);

        if (!level().isClientSide && castCooldown > 0)
            castCooldown--;

        if (level().isClientSide && isTamed() && isChanneling() && getHome() != null) {
            spawnChannelingParticles(this.level, this, getHome());
            if (castCooldown > 100) castCooldown = 0;
        }
    }

    @Override
    public @NotNull EntityType<?> getType() {
        return ModEntities.WRAITH_ENTITY.get();
    }

    @Override
    public boolean onDispel(@NotNull LivingEntity caster) {
        if (this.isRemoved())
            return false;
        if (!isTamed()) {
            if (getHealth() >= getMaxHealth() * 0.25F) {
                return false;
            }
            // drop shards
            level().addFreshEntity(new ItemEntity(level(), getX(), getY(), getZ(), new ItemStack(ModItems.WRAITH_SHARDS.get())));
            ParticleUtil.spawnPoof((ServerLevel) level(), blockPosition());
            this.remove(RemovalReason.DISCARDED);
            return true;
        }
        if (!level().isClientSide && isTamed()) {
            ItemStack stack = new ItemStack(ModItems.WRAITH_CHARM.get());
            stack.set(DataComponentRegistry.PERSISTENT_FAMILIAR_DATA, new PersistentFamiliarData().setColor(getColor()).setName(getCustomName()));
            level().addFreshEntity(new ItemEntity(level(), getX(), getY(), getZ(), stack));
            ParticleUtil.spawnPoof((ServerLevel) level(), blockPosition());
            this.remove(RemovalReason.DISCARDED);
        }
        return this.isTamed();
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar data) {
        data.add(new AnimationController<>(this, "idle", 0, this::idle));
        actionController = new AnimationController<>(this, "action_controller", 5, WraithEntity::attackPredicate);
        data.add(actionController);
    }

    private PlayState idle(AnimationState<WraithEntity> event) {
        return event.setAndContinue(idle);
    }

    @Override
    public void startAnimation(int arg) {
        if (arg == 0 && actionController != null) {
            actionController.forceAnimationReset();
            actionController.setAnimation(attack);
            attackAnim = 0;
        }
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return factory;
    }

    @Override
    public void performRangedAttack(@NotNull LivingEntity target, float velocity) {
        EntitySpellResolver resolver = new EntitySpellResolver(new SpellContext(level(), spell, this, new LivingCaster(this)));
        resolver.onCast(ItemStack.EMPTY, level());
        this.castCooldown = 80;
    }

    @Override
    public boolean isAlliedTo(@NotNull Entity entity) {
        return super.isAlliedTo(entity) || entity instanceof WraithEntity;
    }

    public @Nullable BlockPos getHome() {
        return this.entityData.get(HOME).orElse(null);
    }

    public void setHome(BlockPos pos) {
        if (pos == null) return;
        this.entityData.set(HOME, Optional.of(pos));
    }

    @Override
    public void addAdditionalSaveData(@NotNull CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        NBTUtil.storeBlockPos(compound, "altarPos", getHome());
        compound.putBoolean("tamed", isTamed());
        compound.putString("color", entityData.get(COLOR));
    }

    @Override
    public void readAdditionalSaveData(@NotNull CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        setTamed(compound.getBoolean("tamed"));
        if (!setBehaviors) {
            tryResetGoals();
            setBehaviors = true;
        }
        if (isTamed())
            setHome(NBTUtil.getNullablePos(compound, "altarPos"));
        setColor(compound.getString("color"));

    }

    // A workaround for goals not registering correctly for a dynamic variable on reload as read() is called after constructor.
    public void tryResetGoals() {
        this.goalSelector.availableGoals = new LinkedHashSet<>();
        this.addGoalsAfterConstructor();
    }

    @Override
    public void fromCharmData(PersistentFamiliarData data) {
        setColor(data.color());
        setCustomName(data.name());
    }

    @Override
    protected @NotNull InteractionResult mobInteract(Player player, @NotNull InteractionHand hand) {
        if (!player.level.isClientSide && isTamed()) {
            ItemStack stack = player.getItemInHand(hand);
            if (player.getMainHandItem().is(Tags.Items.DYES)) {
                DyeColor color = DyeColor.getColor(stack);
                if (color == null || this.entityData.get(COLOR).equals(color.getName()) || Arrays.stream(WraithEntity.Variants.values()).noneMatch(v -> v.toString().equals(color.getName()))) {
                    return InteractionResult.SUCCESS;
                }
                setColor(color.getName());
                return InteractionResult.SUCCESS;
            }
        }
        return super.mobInteract(player, hand);
    }

    public String getColor() {
        return this.entityData.get(COLOR);
    }

    public void setColor(String color) {
        this.entityData.set(COLOR, color);
    }

    public @NotNull ResourceLocation getTexture() {
        return prefix("textures/entity/wraith_" + (getColor().isEmpty() ? Variants.GREEN.toString() : getColor()) + ".png");
    }

    public enum Variants {
        RED,
        GREEN,
        BLUE,
        PURPLE;

        @Override
        public String toString() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

}
