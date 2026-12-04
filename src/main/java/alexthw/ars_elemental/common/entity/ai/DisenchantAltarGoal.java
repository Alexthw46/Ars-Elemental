package alexthw.ars_elemental.common.entity.ai;

import alexthw.ars_elemental.common.blocks.wraith_block.DisenchantingAltarTile;
import alexthw.ars_elemental.common.entity.WraithEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class DisenchantAltarGoal extends Goal {

    private static final double MOVE_SPEED = 1.0D;
    private static final double WORK_REACH_DISTANCE = 2.75D;
    private static final int PROGRESS_PER_TICK = 1;

    private final WraithEntity wraith;
    private @Nullable BlockPos targetPos;
    private int repathCooldown = 0;

    public DisenchantAltarGoal(WraithEntity wraith) {
        this.wraith = wraith;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (wraith.level().isClientSide || wraith.isLeashed()) {
            return false;
        }
        if (repathCooldown > 0) {
            repathCooldown--;
            return false;
        }

        var altar = wraith.getHome();
        if (altar == null) {
            repathCooldown = 20;
            return false;
        }

        this.targetPos = altar;
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        if (wraith.level().isClientSide || targetPos == null || !wraith.isAlive()) {
            return false;
        }
        if (!(wraith.level().getBlockEntity(targetPos) instanceof DisenchantingAltarTile altar)) {
            return false;
        }
        return altar.canDisenchantmentStart();
    }

    @Override
    public void start() {
        repathCooldown = 0;
        wraith.setChanneling(true);
        navigateToAltar();
    }

    @Override
    public void stop() {
        this.targetPos = null;
        this.repathCooldown = 10;
        wraith.setChanneling(false);
        wraith.getNavigation().stop();
    }

    @Override
    public void tick() {
        if (targetPos == null || !(wraith.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(serverLevel.getBlockEntity(targetPos) instanceof DisenchantingAltarTile altar) || !altar.canDisenchantmentStart()) {
            stop();
            return;
        }

        Vec3 altarCenter = Vec3.atCenterOf(targetPos).add(0.0D, 0.35D, 0.0D);
        wraith.getLookControl().setLookAt(altarCenter.x, altarCenter.y, altarCenter.z, 15.0F, 15.0F);

        double distSq = wraith.distanceToSqr(altarCenter);
        double reachSq = WORK_REACH_DISTANCE * WORK_REACH_DISTANCE;

        if (distSq > reachSq) {
            if (--repathCooldown <= 0) {
                navigateToAltar();
                repathCooldown = 10;
            }
            return;
        }

        // Within working range: hold position and channel progress into the shared tile counter
        wraith.getNavigation().stop();
        altar.addWorkProgress(PROGRESS_PER_TICK);

    }

    private void navigateToAltar() {
        if (targetPos == null) return;
        wraith.getNavigation().moveTo(
                targetPos.getX() + 0.5D,
                targetPos.getY() + 0.5D,
                targetPos.getZ() + 0.5D,
                MOVE_SPEED
        );
    }

}