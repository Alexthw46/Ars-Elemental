package alexthw.ars_elemental.common.entity.ai;

import alexthw.ars_elemental.common.entity.MermaidEntity;
import com.google.common.collect.ImmutableSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.monster.Drowned;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

public class DrownedTargetSensor extends Sensor<MermaidEntity> {
    private static final double MAX_RANGE_SQR = 12.0 * 12.0;

    public DrownedTargetSensor() {
        super(20); // scan once per second
    }

    @Override
    public @NotNull Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(
                MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES,
                MemoryModuleType.ATTACK_TARGET,
                MemoryModuleType.HAS_HUNTING_COOLDOWN
        );
    }

    @Override
    protected void doTick(@NotNull ServerLevel level, MermaidEntity mermaid) {
        Brain<MermaidEntity> brain = mermaid.getBrain();
        if (brain.hasMemoryValue(MemoryModuleType.HAS_HUNTING_COOLDOWN)) {
            return;
        }
        if (brain.getMemory(MemoryModuleType.ATTACK_TARGET).filter(LivingEntity::isAlive).isPresent()) {
            return;
        }

        brain.getMemory(MemoryModuleType.NEAREST_VISIBLE_LIVING_ENTITIES)
                .flatMap(visible -> visible.findClosest(entity ->
                        entity instanceof Drowned
                                && entity.isAlive()
                                && mermaid.distanceToSqr(entity) <= MAX_RANGE_SQR
                ))
                .ifPresent(target -> brain.setMemory(MemoryModuleType.ATTACK_TARGET, target));
    }
}