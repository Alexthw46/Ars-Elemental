package alexthw.ars_elemental.client;

import alexthw.ars_elemental.common.blocks.wraith_block.DisenchantingAltarTile;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.NotNull;

public class WraithDisenchanterRenderer implements BlockEntityRenderer<DisenchantingAltarTile> {

    public WraithDisenchanterRenderer(BlockEntityRendererProvider.Context pContext) {
    }

    @Override
    public void render(DisenchantingAltarTile tileEntityIn, float pPartialTick, @NotNull PoseStack matrixStack, @NotNull MultiBufferSource pBufferSource, int pPackedLight, int pPackedOverlay) {
        if (tileEntityIn.getStack() == null || tileEntityIn.getStack().isEmpty()) return;

        matrixStack.pushPose();
        matrixStack.translate(0.5, 1, 0.5);
        matrixStack.scale(0.5f, 0.5f, 0.5f);
        matrixStack.mulPose(Axis.YP.rotationDegrees((pPartialTick + (float) ClientInfo.ticksInGame) * 3f));
        Minecraft.getInstance().getItemRenderer().renderStatic(tileEntityIn.getStack(),
                ItemDisplayContext.FIXED,
                pPackedLight,
                pPackedOverlay,
                matrixStack,
                pBufferSource,
                tileEntityIn.getLevel(),
                (int) tileEntityIn.getBlockPos().asLong());

        matrixStack.popPose();
    }
}
