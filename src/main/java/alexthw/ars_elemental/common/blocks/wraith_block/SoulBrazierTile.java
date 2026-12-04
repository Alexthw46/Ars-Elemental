package alexthw.ars_elemental.common.blocks.wraith_block;

import alexthw.ars_elemental.registry.ModTiles;
import com.alexthw.sauce.registry.ModRegistry;
import com.hollingsworth.arsnouveau.api.util.BlockUtil;
import com.hollingsworth.arsnouveau.api.util.SourceUtil;
import com.hollingsworth.arsnouveau.client.ClientInfo;
import com.hollingsworth.arsnouveau.client.particle.GlowParticleData;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.common.block.tile.SummoningTile;
import com.hollingsworth.arsnouveau.common.items.ItemScroll;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import com.hollingsworth.nuggets.client.overlay.IWorldTooltipProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class SoulBrazierTile extends SummoningTile implements IWorldTooltipProvider {

    // Intervals (in ticks)
    private static final int CONDENSE_INTERVAL = 100;   // Every 5 seconds
    // Rates & Costs
    private static final double SIPHON_RANGE = 4.0D;
    private static final int XP_PER_SIPHON_STEP = 3;   // Smooth gradual drain per second
    private static final int SOURCE_PER_CONDENSE = 50;  // Source drained per condensation batch
    private static final int SOURCE_RANGE = 6;
    ItemStack scrollStack = ItemStack.EMPTY;
    private int storedXp = 0;
    private int syphonBackoff = 0;

    public SoulBrazierTile(BlockPos pos, BlockState state) {
        super(ModTiles.SOUL_BRAZIER_TILE.get(), pos, state);
        isOff = true;
    }

    @Override
    public void getTooltip(List<Component> tooltip) {
        tooltip.add(Component.translatable("tooltip.ars_elemental.collected_essence", this.getStoredXp()));
        tooltip.add(Component.translatable("tooltip.ars_elemental.syphon", this.isOff ? "Disabled" : "Active"));
    }

    @Override
    public void tick() {
        super.tick();

        if (level == null) {
            return;
        } else if (level.isClientSide()) {
            level.addParticle(
                    GlowParticleData.createData(new ParticleColor(
                            50,
                            255,
                            20
                    ), 0.2F, 0.65F, 175),
                    getBlockPos().getX() + 0.5 + ParticleUtil.inRange(-0.15, 0.15),
                    getBlockPos().getY() + 0.55,
                    getBlockPos().getZ() + 0.5 + ParticleUtil.inRange(-0.15, 0.15),
                    0, 0.01, 0);
        }

        long gameTime = level.getGameTime();

        // 1. Gradual Player Siphoning (controlled by SummoningTile#isOff via Redstone)
        if (!this.isOff)
            if (syphonBackoff <= 0) {
                trySiphonNearbyPlayers();
            } else syphonBackoff--;

        if (level.isClientSide) return;

        // 2. Condensation Cycle (every 100 ticks)
        if (gameTime % CONDENSE_INTERVAL == 0 && storedXp >= GemTier.LESSER.getXpValue()) {
            condenseStoredXp();
        }
    }

    /**
     * Gradually drains XP from nearby players in fixed steps.
     */
    public void trySiphonNearbyPlayers() {
        if (level == null) return;

        AABB area = new AABB(worldPosition).inflate(SIPHON_RANGE);
        List<Player> players = level.getEntitiesOfClass(Player.class, area,
                p -> !p.isSpectator() && p.totalExperience > 0);

        if (players.isEmpty()) {
            syphonBackoff = 100;
            return;
        }

        for (Player player : players) {
            int available = player.totalExperience;
            int toDrain = Math.min(XP_PER_SIPHON_STEP, available);

            if (toDrain > 0) {
                if (level.isClientSide) {
                    Vec3 vec = player.position();
                    level.addAlwaysVisibleParticle(GlowParticleData.createData(new ParticleColor(50, 255, 20)),
                            false,
                            (float) (vec.x) - Math.sin((ClientInfo.ticksInGame) / 8D),
                            (float) (vec.y) + Math.sin(ClientInfo.ticksInGame / 5d) / 8D + 0.5,
                            (float) (vec.z) - Math.cos((ClientInfo.ticksInGame) / 8D),
                            0, 0, 0);
                } else {
                    player.giveExperiencePoints(-toDrain);
                    this.storedXp += toDrain;
                    updateBlock();
                }
            }
        }
    }

    public void condenseStoredXp() {
        if (!(level instanceof ServerLevel serverLevel)) return;

        List<IItemHandler> targetInv = BlockUtil.getAdjacentInventories(level, getBlockPos());
        if (targetInv.isEmpty()) return;

        // Determine which tiers are permitted by adjacent Allow/Deny Scrolls and have enough buffered XP
        Set<GemTier> allowedTiers = new HashSet<>();
        for (GemTier tier : GemTier.values()) {
            if (storedXp >= tier.getXpValue())
                // Mimic scrolls need inventory context
                for (IItemHandler handler : targetInv)
                    if (isGemAllowed(new ItemStack(tier.getItem()), handler)) {
                        allowedTiers.add(tier);
                    }
        }

        if (allowedTiers.isEmpty()) {
            return;
        }

        if (SourceUtil.takeSourceMultipleWithParticles(worldPosition, serverLevel, SOURCE_RANGE, SOURCE_PER_CONDENSE) == null) {
            return;
        }

        int xpConsumed = 0;

        // Condense greedily across allowed tiers (highest value first)
        for (GemTier tier : allowedTiers) {
            int remainingXp = storedXp - xpConsumed;
            int count = remainingXp / tier.getXpValue();
            if (count > 0) {
                xpConsumed += insertGems(targetInv, new ItemStack(tier.getItem(), count), tier.getXpValue());
            }
        }

        if (xpConsumed > 0) {
            this.storedXp -= xpConsumed;
            updateBlock();
            level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.BLOCKS, 0.6f, 1.1f);
        }
    }

    /**
     * Evaluates Ars Nouveau Allow/Deny scrolls placed on adjacent Arcane Pedestals.
     * Matches Ars Nouveau's standard pedestal-scroll filtering convention:
     * - If any Allow Scroll is present, at least one must return SortPref.ALLOW.
     * - If any Deny Scroll returns SortPref.DENY, the gem tier is skipped.
     */
    private boolean isGemAllowed(ItemStack gemStack, IItemHandler targetInv) {
        if (scrollStack.isEmpty()) {
            return true;
        }

        if (scrollStack.getItem() instanceof ItemScroll scroll) {
            ItemScroll.SortPref pref = scroll.getSortPref(gemStack, scrollStack, targetInv);
            return pref != ItemScroll.SortPref.INVALID;
        }

        return true;
    }

    /**
     * Called by LivingExperienceDropEvent when a mob dies near this brazier.
     * Returns the amount of XP absorbed so the event can reduce/cancel the orb drop.
     */
    public int absorbDroppedXp(int amount) {
        if (amount <= 0) return 0;
        this.storedXp += amount;
        updateBlock();
        return amount;
    }

    private int insertGems(List<IItemHandler> handlers, ItemStack stack, int xpPerItem) {
        if (stack.isEmpty() || handlers == null || handlers.isEmpty()) return 0;

        int originalCount = stack.getCount();
        ItemStack remaining = stack.copy();

        for (IItemHandler handler : handlers) {
            if (remaining.isEmpty()) {
                break;
            }
            remaining = ItemHandlerHelper.insertItemStacked(handler, remaining, false);
        }

        int inserted = originalCount - remaining.getCount();
        return inserted * xpPerItem;
    }

    public void extractGemsToPlayer(Player player) {
        // Optional manual fallback: converts stored XP directly into player's inventory on right-click
        int xpConsumed = 0;
        // Condense greedily across allowed tiers (highest value first)
        for (GemTier tier : GemTier.values()) {
            int remainingXp = storedXp - xpConsumed;
            int count = Math.floorDiv(remainingXp, tier.getXpValue());
            if (count > 0) {
                ItemHandlerHelper.giveItemToPlayer(player, tier.getItem().getDefaultInstance(), count);
                xpConsumed += count * tier.getXpValue();
            }
        }
        if (xpConsumed > 0) {
            this.storedXp -= xpConsumed;
            updateBlock();
            level.playSound(null, worldPosition, SoundEvents.AMETHYST_BLOCK_CHIME,
                    SoundSource.BLOCKS, 0.6f, 1.1f);
        }
    }

    public int getStoredXp() {
        return storedXp;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("StoredXp", storedXp);
        tag.put("scrollStack", scrollStack.saveOptional(registries));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.storedXp = tag.getInt("StoredXp");
        this.scrollStack = ItemStack.parseOptional(registries, tag.getCompound("scrollStack"));
    }

    public enum GemTier {
        SUPREME(192, ModRegistry.SUPREME_EXPERIENCE_GEM::get),

        GRAND(48, ModRegistry.GRAND_EXPERIENCE_GEM::get),

        GREATER(12, () -> ItemsRegistry.GREATER_EXPERIENCE_GEM.get()),

        LESSER(3, () -> ItemsRegistry.EXPERIENCE_GEM.get());

        private final int xpValue;
        private final Supplier<Item> itemSupplier;

        GemTier(int xpValue, Supplier<Item> itemSupplier) {
            this.xpValue = xpValue;
            this.itemSupplier = itemSupplier;
        }

        public int getXpValue() {
            return xpValue;
        }

        public Item getItem() {
            return itemSupplier.get();
        }
    }

}
