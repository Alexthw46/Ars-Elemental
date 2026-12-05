package alexthw.ars_elemental.common.entity.ai;

import alexthw.ars_elemental.common.blocks.mermaid_block.MermaidTile;
import alexthw.ars_elemental.common.entity.MermaidEntity;
import alexthw.ars_elemental.common.entity.spells.EntityLerpedProjectile;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.EntityTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.level.pathfinder.Path;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MermaidChannelBehavior extends Behavior<MermaidEntity> {
    private static final int CHANNEL_DURATION = 100;
    private static final int COOLDOWN_TICKS = 100;

    @Nullable
    private LivingEntity target;
    private boolean approached;
    private int timeChanneling;
    private boolean finished;

    public MermaidChannelBehavior() {
        super(ImmutableMap.of(
                MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED,
                MemoryModuleType.LOOK_TARGET, MemoryStatus.REGISTERED
        ), CHANNEL_DURATION + 200);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, MermaidEntity mermaid) {
        if (!mermaid.isTamed() || mermaid.channelCooldown > 0) {
            return false;
        }
        MermaidTile shrine = mermaid.getShrine();
        return shrine != null && !shrine.isOff;
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, @NotNull MermaidEntity mermaid, long gameTime) {
        if (finished || !checkExtraStartConditions(level, mermaid)) {
            return false;
        }
        return target != null && !target.isRemoved() && target.isAlive();
    }

    @Override
    protected void start(@NotNull ServerLevel level, MermaidEntity mermaid, long gameTime) {
        MermaidTile shrine = mermaid.getShrine();
        this.target = shrine != null ? shrine.getRandomEntity() : null;
        this.timeChanneling = 0;
        this.finished = false;

        if (this.target == null) {
            this.target = mermaid;
            this.approached = true;
        } else {
            this.approached = false;
            mermaid.getBrain().setMemory(
                    MemoryModuleType.WALK_TARGET,
                    new WalkTarget(new EntityTracker(this.target, false), 1.0F, 2)
            );
        }
    }

    @Override
    protected void tick(@NotNull ServerLevel level, @NotNull MermaidEntity mermaid, long gameTime) {
        if (finished || target == null) {
            return;
        }

        double distSqr = mermaid.distanceToSqr(target);
        if (!approached && distSqr > 2.0 * 2.0) {
            if (gameTime % 20L == 0L) {
                Path path = mermaid.getNavigation().createPath(target, 1);
                if (path == null || !path.canReach()) {
                    approached = true;
                    mermaid.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
                    mermaid.getNavigation().stop();
                } else {
                    mermaid.getBrain().setMemory(
                            MemoryModuleType.WALK_TARGET,
                            new WalkTarget(new EntityTracker(target, false), 1.0F, 2)
                    );
                }
            }
            return;
        }

        approached = true;
        mermaid.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        mermaid.getNavigation().stop();
        mermaid.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new EntityTracker(target, true));
        mermaid.setChannelingEntity(target.getId());
        mermaid.setChanneling(true);

        timeChanneling++;
        if (timeChanneling >= CHANNEL_DURATION) {
            completeChanneling(level, mermaid);
        }
    }

    private void completeChanneling(ServerLevel level, MermaidEntity mermaid) {
        mermaid.setChanneling(false);
        mermaid.setChannelingEntity(-1);
        finished = true;

        MermaidTile shrine = mermaid.getShrine();
        if (shrine != null && target != null) {
            BlockPos targetPos = target.blockPosition();
            if (shrine.getBlockPos().getY() + 2 >= targetPos.getY()) {
                targetPos = targetPos.above(shrine.getBlockPos().getY() - targetPos.getY());
            } else {
                targetPos = targetPos.below();
            }
            EntityLerpedProjectile item = new EntityLerpedProjectile(
                    level, targetPos, shrine.getBlockPos(), 20, 100, 200
            );
            level.addFreshEntity(item);
            shrine.giveProgress();
        }
        mermaid.channelCooldown = COOLDOWN_TICKS;
    }

    @Override
    protected void stop(@NotNull ServerLevel level, MermaidEntity mermaid, long gameTime) {
        finished = false;
        approached = false;
        timeChanneling = 0;
        target = null;
        mermaid.setChannelingEntity(-1);
        mermaid.setChanneling(false);
        mermaid.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }
}