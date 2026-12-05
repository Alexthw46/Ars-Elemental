package alexthw.ars_elemental.common.entity.ai;

import alexthw.ars_elemental.common.entity.MermaidEntity;
import com.google.common.collect.ImmutableMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class CastSpellAtTargetBehavior extends Behavior<MermaidEntity> {
    private final Consumer<MermaidEntity> spellCallback;
    private final int cooldownTicks;
    private final double minRangeSqr;
    private final double preferredRangeSqr;
    private final double maxEngageRangeSqr;
    private final float moveSpeedModifier;
    private int ticksUntilNextCast;

    public CastSpellAtTargetBehavior(
            Consumer<MermaidEntity> spellCallback,
            int cooldownTicks,
            double minRange,
            double preferredRange,
            double maxEngageRange,
            float moveSpeedModifier
    ) {
        super(ImmutableMap.of(
                MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT,
                MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED
        ));
        this.spellCallback = spellCallback;
        this.cooldownTicks = cooldownTicks;
        this.minRangeSqr = minRange * minRange;
        this.preferredRangeSqr = preferredRange * preferredRange;
        this.maxEngageRangeSqr = maxEngageRange * maxEngageRange;
        this.moveSpeedModifier = moveSpeedModifier;
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, MermaidEntity mermaid) {
        return mermaid.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET)
                .filter(target -> target.isAlive() && mermaid.distanceToSqr(target) <= maxEngageRangeSqr)
                .isPresent();
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, @NotNull MermaidEntity mermaid, long gameTime) {
        return checkExtraStartConditions(level, mermaid);
    }

    @Override
    protected void start(@NotNull ServerLevel level, @NotNull MermaidEntity mermaid, long gameTime) {
        ticksUntilNextCast = 0;
    }

    @Override
    protected void tick(@NotNull ServerLevel level, MermaidEntity mermaid, long gameTime) {
        mermaid.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).ifPresent(target -> {
            Brain<MermaidEntity> brain = mermaid.getBrain();
            brain.setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(target, true));

            double distSqr = mermaid.distanceToSqr(target);
            if (distSqr > preferredRangeSqr) {
                brain.setMemory(
                        MemoryModuleType.WALK_TARGET,
                        new WalkTarget(new EntityTracker(target, false), moveSpeedModifier, (int) Math.sqrt(preferredRangeSqr))
                );
            } else if (distSqr < minRangeSqr) {
                Vec3 awayDir = mermaid.position().subtract(target.position());
                if (awayDir.lengthSqr() > 1.0E-4D) {
                    Vec3 desiredPos = mermaid.position().add(awayDir.normalize().scale(3.0D));
                    brain.setMemory(
                            MemoryModuleType.WALK_TARGET,
                            new WalkTarget(desiredPos, moveSpeedModifier, 1)
                    );
                }
            } else {
                brain.eraseMemory(MemoryModuleType.WALK_TARGET);
                mermaid.getNavigation().stop();
            }

            if (ticksUntilNextCast > 0) {
                ticksUntilNextCast--;
                return;
            }

            spellCallback.accept(mermaid);
            ticksUntilNextCast = cooldownTicks;
        });
    }

    @Override
    protected void stop(@NotNull ServerLevel level, MermaidEntity mermaid, long gameTime) {
        mermaid.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }
}