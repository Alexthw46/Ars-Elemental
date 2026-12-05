package alexthw.ars_elemental.common.entity.ai;

import alexthw.ars_elemental.common.entity.MermaidEntity;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class GoHomeBehavior extends Behavior<MermaidEntity> {
    private static final int STOP_DISTANCE_SQR = 5 * 5;
    private static final float SPEED_MODIFIER = 1.5F;

    public GoHomeBehavior() {
        super(ImmutableMap.of(
                MemoryModuleType.WALK_TARGET, MemoryStatus.REGISTERED
        ), 200);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, MermaidEntity mermaid) {
        BlockPos home = mermaid.getHome();
        if (home == null) {
            return false;
        }
        if (mermaid.getRandom().nextFloat() >= 0.02F) {
            return false;
        }
        return mermaid.blockPosition().distSqr(home) > (20 * 20);
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, MermaidEntity mermaid, long gameTime) {
        BlockPos home = mermaid.getHome();
        return home != null && mermaid.blockPosition().distSqr(home) > STOP_DISTANCE_SQR;
    }

    @Override
    protected void start(@NotNull ServerLevel level, @NotNull MermaidEntity mermaid, long gameTime) {
        updateWalkTarget(mermaid);
    }

    @Override
    protected void tick(@NotNull ServerLevel level, @NotNull MermaidEntity mermaid, long gameTime) {
        if (gameTime % 20L == 0L) {
            updateWalkTarget(mermaid);
        }
    }

    @Override
    protected void stop(@NotNull ServerLevel level, MermaidEntity mermaid, long gameTime) {
        mermaid.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        mermaid.getNavigation().stop();
    }

    private void updateWalkTarget(MermaidEntity mermaid) {
        BlockPos home = mermaid.getHome();
        if (home != null) {
            mermaid.getBrain().setMemory(
                    MemoryModuleType.WALK_TARGET,
                    new WalkTarget(Vec3.atCenterOf(home), SPEED_MODIFIER, 2)
            );
        }
    }
}