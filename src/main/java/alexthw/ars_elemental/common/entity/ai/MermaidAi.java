package alexthw.ars_elemental.common.entity.ai;

import alexthw.ars_elemental.common.entity.MermaidEntity;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.*;
import net.minecraft.world.entity.ai.behavior.declarative.BehaviorBuilder;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.schedule.Activity;
import net.minecraft.world.level.Level;

import java.util.Optional;

public class MermaidAi {
    private static final float SPEED_MULTIPLIER_ON_LAND = 0.5F;
    private static final float SPEED_MULTIPLIER_WHEN_IDLING_IN_WATER = 0.75F;
    private static final float SPEED_MULTIPLIER_WHEN_CHASING_IN_WATER = 0.8F;

    public static Brain<MermaidEntity> makeBrain(Brain<MermaidEntity> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initFightActivity(brain);

        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }

    private static void initCoreActivity(Brain<MermaidEntity> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.of(
                new LookAtTargetSink(45, 90),
                new MoveToTargetSink()
        ));
    }

    private static void initIdleActivity(Brain<MermaidEntity> brain) {
        brain.addActivity(Activity.IDLE, ImmutableList.of(
                Pair.of(0, SetEntityLookTargetSometimes.create(EntityType.PLAYER, 6.0F, UniformInt.of(30, 60))),
                Pair.of(1, new MermaidChannelBehavior()),
                Pair.of(2, new GoHomeBehavior()),
                Pair.of(3, new MermaidJumpBehavior(10)),
                Pair.of(4, TryFindWater.create(6, SPEED_MULTIPLIER_ON_LAND)),
                Pair.of(5, new GateBehavior<>(
                        ImmutableMap.of(MemoryModuleType.WALK_TARGET, MemoryStatus.VALUE_ABSENT),
                        ImmutableSet.of(),
                        GateBehavior.OrderPolicy.ORDERED,
                        GateBehavior.RunningPolicy.TRY_ALL,
                        ImmutableList.of(
                                Pair.of(RandomStroll.swim(SPEED_MULTIPLIER_WHEN_IDLING_IN_WATER), 2),
                                Pair.of(RandomStroll.stroll(SPEED_MULTIPLIER_ON_LAND, true), 2),
                                Pair.of(SetWalkTargetFromLookTarget.create(
                                        MermaidAi::canSetWalkTargetFromLookTarget,
                                        MermaidAi::getSpeedModifier,
                                        3
                                ), 3),
                                Pair.of(BehaviorBuilder.triggerIf(Entity::isInWaterOrBubble), 5),
                                Pair.of(BehaviorBuilder.triggerIf(Entity::onGround), 5)
                        )
                ))
        ));
    }

    private static void initFightActivity(Brain<MermaidEntity> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(
                Activity.FIGHT,
                0,
                ImmutableList.of(
                        StopAttackingIfTargetInvalid.create(),
                        new CastSpellAtTargetBehavior(
                                MermaidEntity::castSpell,
                                40,
                                4.0,
                                7.0,
                                12.0,
                                SPEED_MULTIPLIER_WHEN_CHASING_IN_WATER
                        )
                ),
                MemoryModuleType.ATTACK_TARGET
        );
    }

    private static boolean canSetWalkTargetFromLookTarget(LivingEntity entity) {
        Level level = entity.level();
        Optional<PositionTracker> optional = entity.getBrain().getMemory(MemoryModuleType.LOOK_TARGET);
        if (optional.isPresent()) {
            BlockPos blockPos = optional.get().currentBlockPosition();
            return level.isWaterAt(blockPos) == entity.isInWaterOrBubble();
        }
        return false;
    }

    public static void updateActivity(MermaidEntity mermaid) {
        Brain<MermaidEntity> brain = mermaid.getBrain();
        Activity previous = brain.getActiveNonCoreActivity().orElse(null);

        brain.setActiveActivityToFirstValid(ImmutableList.of(Activity.FIGHT, Activity.IDLE));

        if (previous == Activity.FIGHT && brain.getActiveNonCoreActivity().orElse(null) != Activity.FIGHT) {
            brain.setMemoryWithExpiry(MemoryModuleType.HAS_HUNTING_COOLDOWN, true, 1200L);
        }
    }

    private static float getSpeedModifierChasing(LivingEntity entity) {
        return entity.isInWaterOrBubble() ? SPEED_MULTIPLIER_WHEN_CHASING_IN_WATER : SPEED_MULTIPLIER_ON_LAND;
    }

    private static float getSpeedModifier(LivingEntity entity) {
        return entity.isInWaterOrBubble() ? SPEED_MULTIPLIER_WHEN_IDLING_IN_WATER : SPEED_MULTIPLIER_ON_LAND;
    }
}