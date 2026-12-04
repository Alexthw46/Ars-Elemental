package alexthw.ars_elemental.common.items;

import alexthw.ars_elemental.common.blocks.wraith_block.DisenchantingAltarTile;
import alexthw.ars_elemental.common.entity.WraithEntity;
import alexthw.ars_elemental.registry.ModItems;
import com.hollingsworth.arsnouveau.api.item.AbstractSummonCharm;
import com.hollingsworth.arsnouveau.common.block.tile.SummoningTile;
import com.hollingsworth.arsnouveau.common.items.data.PersistentFamiliarData;
import com.hollingsworth.arsnouveau.setup.registry.DataComponentRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class WraithCharm extends AbstractSummonCharm {

    public WraithCharm(Properties props) {
        super(props.component(DataComponentRegistry.PERSISTENT_FAMILIAR_DATA, new PersistentFamiliarData().setColor("green")));
    }

    @Override
    public InteractionResult useOnBlock(UseOnContext context, Level world, BlockPos pos) {
        if (world.getBlockState(pos).getBlock() == Blocks.ENCHANTING_TABLE) {
            world.setBlockAndUpdate(pos, ModItems.WRAITH_ALTAR.get().defaultBlockState());
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOnSummonTile(UseOnContext context, Level world, SummoningTile tile, BlockPos pos) {
        if (world.getBlockEntity(pos) instanceof DisenchantingAltarTile) {
            WraithEntity wraith = new WraithEntity(world, true);
            Vec3 vec = context.getClickLocation();
            wraith.fromCharmData(context.getItemInHand().getOrDefault(DataComponentRegistry.PERSISTENT_FAMILIAR_DATA, new PersistentFamiliarData()));
            wraith.setPos(vec.x, vec.y, vec.z);
            wraith.setHome(pos);
            world.addFreshEntity(wraith);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
