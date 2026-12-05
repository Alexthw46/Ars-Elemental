package alexthw.ars_elemental.common.entity.ai;

import alexthw.ars_elemental.common.entity.MermaidEntity;
import com.google.common.collect.ImmutableMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class MermaidJumpBehavior extends Behavior<MermaidEntity> {
    private static final int[] STEPS_TO_CHECK = {0, 1, 3, 5, 7};
    private final int interval;
    private long nextJumpGameTime = 0L;

    public MermaidJumpBehavior(int interval) {
        super(ImmutableMap.of(), 60);
        this.interval = Math.max(1, interval);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, MermaidEntity mermaid) {
        if (!mermaid.isInWater() || level.getGameTime() < nextJumpGameTime) {
            return false;
        }
        // Only jump when actually swimming forward horizontally, not bobbing idle
        if (mermaid.getDeltaMovement().horizontalDistanceSqr() < 0.002D) {
            return false;
        }
        if (mermaid.getRandom().nextInt(interval) != 0) {
            return false;
        }

        BlockPos surfacePos = findWaterSurface(level, mermaid.blockPosition());
        if (surfacePos == null) {
            return false;
        }

        // Prevent constant jumping in 1-block-deep water/puddles
        if (!level.getFluidState(surfacePos.below()).is(FluidTags.WATER)) {
            return false;
        }

        Direction dir = mermaid.getMotionDirection();
        int dx = dir.getStepX();
        int dz = dir.getStepZ();

        for (int step : STEPS_TO_CHECK) {
            if (!waterIsClear(level, surfacePos, dx, dz, step) || !surfaceIsClear(level, surfacePos, dx, dz, step)) {
                return false;
            }
        }
        return true;
    }

    @Nullable
    private BlockPos findWaterSurface(ServerLevel level, BlockPos startPos) {
        BlockPos pos = startPos;
        for (int i = 0; i < 4; i++) {
            if (!level.getFluidState(pos).is(FluidTags.WATER)) {
                return null;
            }
            if (level.getBlockState(pos.above()).isAir()) {
                return pos;
            }
            pos = pos.above();
        }
        return null;
    }

    private boolean waterIsClear(ServerLevel level, BlockPos surfacePos, int dx, int dz, int scale) {
        BlockPos target = surfacePos.offset(dx * scale, 0, dz * scale);
        return level.getFluidState(target).is(FluidTags.WATER) && !level.getBlockState(target).blocksMotion();
    }

    private boolean surfaceIsClear(ServerLevel level, BlockPos surfacePos, int dx, int dz, int scale) {
        return level.getBlockState(surfacePos.offset(dx * scale, 1, dz * scale)).isAir()
                && level.getBlockState(surfacePos.offset(dx * scale, 2, dz * scale)).isAir();
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, MermaidEntity mermaid, long gameTime) {
        double dy = mermaid.getDeltaMovement().y;
        boolean settledInWater = (dy * dy < 0.03F)
                && mermaid.getXRot() != 0.0F
                && Math.abs(mermaid.getXRot()) < 10.0F
                && mermaid.isInWater();
        return !settledInWater && !mermaid.onGround();
    }

    @Override
    protected void start(@NotNull ServerLevel level, MermaidEntity mermaid, long gameTime) {
        Direction dir = mermaid.getMotionDirection();
        mermaid.setDeltaMovement(mermaid.getDeltaMovement().add(dir.getStepX() * 0.5D, 0.8D, dir.getStepZ() * 0.5D));
        mermaid.setJump(true);
        mermaid.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
        mermaid.getNavigation().stop();
    }

    @Override
    protected void tick(@NotNull ServerLevel level, MermaidEntity mermaid, long gameTime) {
        Vec3 motion = mermaid.getDeltaMovement();
        if (motion.y * motion.y < 0.03F && mermaid.getXRot() != 0.0F) {
            mermaid.setXRot(Mth.rotLerp(0.2F, mermaid.getXRot(), 0.0F));
        } else if (motion.lengthSqr() > 1.0E-5D * 1.0E-5D) {
            double horiz = motion.horizontalDistance();
            float pitch = (float) (Math.atan2(-motion.y, horiz) * (180.0F / (float) Math.PI));
            mermaid.setXRot(pitch);
        }
    }

    @Override
    protected void stop(@NotNull ServerLevel level, MermaidEntity mermaid, long gameTime) {
        mermaid.setXRot(0.0F);
        mermaid.setJump(false);
        this.nextJumpGameTime = gameTime + 60L + mermaid.getRandom().nextInt(60); // 3-6 second cooldown
    }

}