package alexthw.ars_elemental.common.components;

import alexthw.ars_elemental.registry.ModRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class ComponentEvents {

    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        ItemStack itemStack = event.getItemStack();

        if (itemStack.has(ModRegistry.SOUL_FRACTURES.get())) {
            var fractures = itemStack.get(ModRegistry.SOUL_FRACTURES.get());
            event.getToolTip().add((Component.translatable("tooltip.ars_elemental.fractures", fractures).setStyle(Style.EMPTY.withColor(ChatFormatting.DARK_PURPLE))));
        }

        if (itemStack.has(ModRegistry.P4E.get())) {
            event.getToolTip().add(Component.translatable("tooltip.ars_nouveau.blessed").setStyle(Style.EMPTY.withColor(ChatFormatting.DARK_GREEN)));
        }

    }


}
