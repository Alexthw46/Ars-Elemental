package alexthw.ars_elemental.common.blocks.wraith_block;

import alexthw.ars_elemental.ConfigHandler.Common;
import alexthw.ars_elemental.common.entity.WraithEntity;
import alexthw.ars_elemental.registry.ModRegistry;
import alexthw.ars_elemental.registry.ModTiles;
import com.hollingsworth.arsnouveau.api.util.BlockUtil;
import com.hollingsworth.arsnouveau.api.util.SourceUtil;
import com.hollingsworth.arsnouveau.client.particle.GlowParticleData;
import com.hollingsworth.arsnouveau.client.particle.ParticleColor;
import com.hollingsworth.arsnouveau.client.particle.ParticleUtil;
import com.hollingsworth.arsnouveau.common.block.tile.SummoningTile;
import com.hollingsworth.arsnouveau.common.entity.EntityFollowProjectile;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import com.hollingsworth.nuggets.client.overlay.IWorldTooltipProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

public class DisenchantingAltarTile extends SummoningTile implements Container, IWorldTooltipProvider {

    public static final int WORK_THRESHOLD = 100;           // Total progress needed (e.g., 100 = 5s with 1 Wraith)
    public static final int POST_EXTRACTION_COOLDOWN = 160; // 8s grace window after a strip attempt

    private static final int SOURCE_RANGE = 6;

    protected ItemStack stack = ItemStack.EMPTY;
    private int workProgress = 0;
    private int cooldownTicks = 0;

    public DisenchantingAltarTile(BlockPos pos, BlockState state) {
        super(ModTiles.WRAITH_LECTERN_TILE.get(), pos, state);
    }

    @Override
    public void convertedEffect() {
        super.convertedEffect();
        if (level == null) return;
        if (tickCounter >= 120 && !level.isClientSide) {
            converted = true;
            level.setBlockAndUpdate(worldPosition, level.getBlockState(worldPosition).setValue(SummoningTile.CONVERTED, true));
            WraithEntity wraithEntity = new WraithEntity(level, true);
            wraithEntity.setPos(worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5);
            wraithEntity.setHome(getBlockPos());
            level.addFreshEntity(wraithEntity);
            ParticleUtil.spawnPoof((ServerLevel) level, worldPosition.above());
            tickCounter = 0;
            return;
        }
        if (tickCounter % 10 == 0 && !level.isClientSide) {
            RandomSource r = level.random;
            EntityFollowProjectile proj1 =
                    new EntityFollowProjectile(
                            level,
                            worldPosition.offset(r.nextInt(4) - 2, 3, r.nextInt(4) - 2),
                            worldPosition,
                            155 + r.nextInt(100),
                            155 + r.nextInt(100),
                            155 + r.nextInt(100)
                    );
            level.addFreshEntity(proj1);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null) {
            return;
        } else if (level.isClientSide && cooldownTicks > 0) {
            ParticleOptions particleData = GlowParticleData.createData(new ParticleColor(
                    200,
                    105,
                    50
            ), 0.15F, 0.65F, 45);
            // spawn small flames on the four corners
            level.addParticle(
                    particleData,
                    getBlockPos().getX() + 0.25,
                    getBlockPos().getY() + 0.85,
                    getBlockPos().getZ() + 0.25,
                    0, 0.01, 0);
            level.addParticle(
                    particleData,
                    getBlockPos().getX() + 0.75,
                    getBlockPos().getY() + 0.85,
                    getBlockPos().getZ() + 0.75,
                    0, 0.01, 0);
            level.addParticle(
                    particleData,
                    getBlockPos().getX() + 0.25,
                    getBlockPos().getY() + 0.85,
                    getBlockPos().getZ() + 0.75,
                    0, 0.01, 0);
            level.addParticle(
                    particleData,
                    getBlockPos().getX() + 0.75,
                    getBlockPos().getY() + 0.75,
                    getBlockPos().getZ() + 0.25,
                    0, 0.01, 0);
            return;
        }

        if (cooldownTicks > 0) {
            cooldownTicks--;
            if (cooldownTicks == 0) {
                updateBlock();
            }
        }


    }

    // -------------------------------------------------------------------------
    // Helpers for Wraith Mob Goal
    // -------------------------------------------------------------------------

    /**
     * Checks whether this altar is ready for a Wraith to approach and channel work.
     */
    public boolean canDisenchantmentStart() {
        if (level == null || level.isClientSide || !converted || isOff) {
            return false;
        }
        if (stack.isEmpty() || stack.is(Items.ENCHANTED_BOOK)) {
            return false;
        }
        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        if (enchantments.isEmpty()) {
            return false;
        }
        if (cooldownTicks > 0) {
            return false;
        }
        return hasWorkResources(enchantments);
    }

    /**
     * Checks whether adjacent inventories hold catalysts and nearby jars hold Source
     * for at least one enchantment on the held item.
     */
    public boolean hasWorkResources(ItemEnchantments enchantments) {
        if (!(level instanceof ServerLevel serverLevel)) return false;

        List<IItemHandler> inventories = BlockUtil.getAdjacentInventories(serverLevel, worldPosition);
        if (inventories.isEmpty()) return false;

        boolean hasBook = hasItemCount(inventories, s -> s.is(Items.BOOK), 1);
        if (!hasBook) return false;

        for (Holder<Enchantment> enchant : enchantments.keySet()) {
            int enchantLevel = enchantments.getLevel(enchant);
            float rarityMult = getRarityMultiplier(enchant);
            int sourceCost = Math.round(Common.DISENCHANT_MANA_SCALING.get() * enchantLevel * rarityMult);
            int gemCost = Math.max(1, enchantLevel * (enchant.is(EnchantmentTags.TREASURE) ? 2 : 1));

            boolean hasGems = hasItemCount(inventories, s -> s.is(ItemsRegistry.GREATER_EXPERIENCE_GEM.get()), gemCost);
            boolean hasSource = SourceUtil.hasSourceNearby(worldPosition, serverLevel, SOURCE_RANGE, sourceCost);
            if (hasGems && hasSource) {
                return true;
            }
        }
        return false;
    }

    /**
     * Adds channeling progress from an active Wraith. Once WORK_THRESHOLD is reached,
     * executes a single disenchantment attempt and enters a post-extraction cooldown.
     */
    public void addWorkProgress(int amount) {
        if (!(level instanceof ServerLevel serverLevel) || amount <= 0) return;
        if (!canDisenchantmentStart()) {
            return;
        }

        this.workProgress += amount;
        if (this.workProgress >= WORK_THRESHOLD) {
            this.workProgress = 0;
            executeDisenchantAttempt(serverLevel);
            this.cooldownTicks = POST_EXTRACTION_COOLDOWN;
        }
        updateBlock();
    }

    public void resetWork() {
        this.workProgress = 0;
        this.cooldownTicks = 0;
        updateBlock();
    }

    public int getWorkProgress() {
        return workProgress;
    }

    public int getCooldownTicks() {
        return cooldownTicks;
    }

    // -------------------------------------------------------------------------
    // Core Disenchantment Execution
    // -------------------------------------------------------------------------

    public void executeDisenchantAttempt(ServerLevel serverLevel) {
        if (stack.isEmpty() || stack.is(Items.ENCHANTED_BOOK)) return;

        ItemEnchantments enchantments = EnchantmentHelper.getEnchantmentsForCrafting(stack);
        if (enchantments.isEmpty()) {
            tryEjectStack();
            return;
        }

        List<IItemHandler> inventories = BlockUtil.getAdjacentInventories(serverLevel, worldPosition);
        if (inventories.isEmpty()) return;

        // 1. Pick a random enchantment from the item
        List<Holder<Enchantment>> entries = new ArrayList<>(enchantments.keySet());
        RandomSource random = serverLevel.getRandom();
        Holder<Enchantment> targetEnchant = entries.get(random.nextInt(entries.size()));
        int enchantLevel = enchantments.getLevel(targetEnchant);

        // 2. Calculate Source & Gem catalyst costs
        float rarityMult = getRarityMultiplier(targetEnchant);
        int sourceCost = Math.round(Common.DISENCHANT_MANA_SCALING.get() * enchantLevel * rarityMult);
        int gemCost = Math.max(1, enchantLevel * (targetEnchant.is(EnchantmentTags.TREASURE) ? 2 : 1));

        // 3. Locate catalysts across all adjacent inventories
        IItemHandler parchmentInv = null;
        int parchmentSlot = -1;
        for (IItemHandler inv : inventories) {
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (!s.isEmpty() && s.is(Items.BOOK) && s.getCount() >= 1) {
                    parchmentInv = inv;
                    parchmentSlot = i;
                    break;
                }
            }
            if (parchmentSlot != -1) break;
        }

        IItemHandler gemInv = null;
        int gemSlot = -1;
        for (IItemHandler inv : inventories) {
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (!s.isEmpty() && s.is(ItemsRegistry.GREATER_EXPERIENCE_GEM.get()) && s.getCount() >= gemCost) {
                    gemInv = inv;
                    gemSlot = i;
                    break;
                }
            }
            if (gemSlot != -1) break;
        }

        if (parchmentSlot == -1 || gemSlot == -1) return;
        if (!SourceUtil.hasSourceNearby(worldPosition, serverLevel, SOURCE_RANGE, sourceCost)) return;

        // 4. Consume Source & catalysts
        if (SourceUtil.takeSourceMultipleWithParticles(worldPosition, serverLevel, SOURCE_RANGE, sourceCost) == null) {
            return;
        }
        parchmentInv.extractItem(parchmentSlot, 1, false);
        gemInv.extractItem(gemSlot, gemCost, false);

        // 5. Roll Success vs Failure
        float successChance = calculateSuccessChance(stack);
        if (random.nextFloat() <= successChance) {
            handleSuccess(serverLevel, inventories, targetEnchant, enchantLevel);
        } else {
            handleFailure(serverLevel, inventories, targetEnchant, enchantLevel, random);
        }

        setChanged();
        updateBlock();
    }

    private void handleSuccess(ServerLevel level, List<IItemHandler> inventories, Holder<Enchantment> enchant, int enchantLevel) {
        removeEnchantmentFromHeld(enchant);
        incrementFractures(stack);

        ItemStack book = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchant, enchantLevel));
        insertOrDrop(level, inventories, book);

        spawnSuccessVfx(level);

        if (EnchantmentHelper.getEnchantmentsForCrafting(stack).isEmpty()) {
            tryEjectStack();
        }
    }

    private void handleFailure(ServerLevel level, List<IItemHandler> inventories, Holder<Enchantment> enchant,
                               int enchantLevel, RandomSource random) {
        float roll = random.nextFloat();

        if (roll < Common.DESTROYED_FAILURE_CHANCE.get()) {
            // 50% Soul Shatter: Item breaks into consolation Experience Gems
            this.stack = ItemStack.EMPTY;
            this.workProgress = 0;
            int salvageGems = enchantLevel + random.nextInt(3);
            insertOrDrop(level, inventories, new ItemStack(ItemsRegistry.GREATER_EXPERIENCE_GEM.get(), salvageGems));
            spawnFailureVfx(level, 0);

        } else if (roll < (Common.DESTROYED_FAILURE_CHANCE.get() + Common.DURABILITY_FAILURE_CHANCE.get())) {
            // 30% Enchantment Burn: Target enchant is lost & item takes 33% max durability damage
            removeEnchantmentFromHeld(enchant);
            incrementFractures(stack);
            if (stack.isDamageableItem()) {
                int dmg = Math.max(1, Mth.floor(stack.getMaxDamage() * Common.DURABILITY_FAILURE_LOSS.get()));
                stack.hurtAndBreak(dmg, level, null, item -> {
                    this.stack = ItemStack.EMPTY;
                    this.workProgress = 0;
                });
            }
            spawnFailureVfx(level, 1);
        } else {
            // 20% Hexed Book: Extraction succeeds, but attaches a random Curse to the book
            removeEnchantmentFromHeld(enchant);
            incrementFractures(stack);

            ItemStack hexedBook = EnchantedBookItem.createForEnchantment(new EnchantmentInstance(enchant, enchantLevel));
            Registry<Enchantment> enchantments = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
            Iterable<Holder<Enchantment>> curses = enchantments.getTagOrEmpty(EnchantmentTags.CURSE);
            ArrayList<Holder<Enchantment>> curseList = new ArrayList<>();
            for (var curse : curses) {
                curseList.add(curse);
            }
            if (!curseList.isEmpty()) {
                var curse = curseList.get(random.nextInt(curseList.size()));
                hexedBook.enchant(curse, 1);

                insertOrDrop(level, inventories, hexedBook);
                spawnFailureVfx(level, 2);
            }
        }
        if (!stack.isEmpty() && EnchantmentHelper.getEnchantmentsForCrafting(stack).isEmpty()) {
            tryEjectStack();
        }
    }

    private void spawnSuccessVfx(ServerLevel level) {
        double cx = worldPosition.getX() + 0.5D;
        double cy = worldPosition.getY() + 0.9D;
        double cz = worldPosition.getZ() + 0.5D;

        // Rising soul/enchantment motes + ring burst
        for (int i = 0; i < 18; i++) {
            double angle = (Math.PI * 2.0D * i) / 18.0D;
            double vx = Math.cos(angle) * 0.06D;
            double vz = Math.sin(angle) * 0.06D;
            level.sendParticles(
                    ParticleTypes.ENCHANT,
                    cx, cy, cz,
                    1, vx, 0.14D, vz, 0.02D
            );
        }
        ParticleUtil.spawnPoof(level, worldPosition.above());
    }

    private void spawnFailureVfx(ServerLevel level, int type) {
        double cx = worldPosition.getX() + 0.5D;
        double cy = worldPosition.getY() + 0.9D;
        double cz = worldPosition.getZ() + 0.5D;

        switch (type) {
            case 0 -> {
                // Sharp outward burst + dark soul/smoke dispersion
                level.sendParticles(ParticleTypes.SMOKE, cx, cy, cz, 20, 0.25D, 0.20D, 0.25D, 0.04D);
                level.sendParticles(ParticleTypes.WITCH, cx, cy, cz, 14, 0.20D, 0.25D, 0.20D, 0.03D);
            }
            case 1 -> {
                // Scorching ember/flame & ash rise
                level.sendParticles(ParticleTypes.FLAME, cx, cy, cz, 16, 0.18D, 0.15D, 0.18D, 0.02D);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, cx, cy + 0.1D, cz, 10, 0.15D, 0.15D, 0.15D, 0.02D);
            }
            case 2 -> {
                // Eerie curse/witch particles lingering above the altar
                level.sendParticles(ParticleTypes.WITCH, cx, cy + 0.1D, cz, 24, 0.22D, 0.30D, 0.22D, 0.02D);
                level.sendParticles(ParticleTypes.SOUL, cx, cy + 0.2D, cz, 8, 0.15D, 0.12D, 0.15D, 0.01D);
            }
        }
    }

    public float calculateSuccessChance(ItemStack stack) {
        int fractures = stack.getOrDefault(ModRegistry.SOUL_FRACTURES.get(), 0);
        double damagePenalty = 0f;

        if (stack.isDamageableItem() && stack.getMaxDamage() > 0) {
            float damageRatio = (float) stack.getDamageValue() / (float) stack.getMaxDamage();
            damagePenalty = Common.DURABILITY_DISENCHANT_PENALTY.get() * damageRatio;
        }

        double chance = (0.95 - (Common.SOUL_FRACTURE_DISENCHANT_PENALTY.get() * fractures) - damagePenalty);
        return (float) Math.max(Common.MINIMUM_SUCCESS_CHANCE.get(), chance);
    }

    private float getRarityMultiplier(Holder<Enchantment> enchant) {
        if (enchant.is(EnchantmentTags.TREASURE)) {
            return 2.5f;
        }
        int weight = enchant.value().getWeight();
        if (weight <= 2) return 2.0f;
        if (weight <= 5) return 1.5f;
        return 1.0f;
    }

    private void removeEnchantmentFromHeld(Holder<Enchantment> toRemove) {
        EnchantmentHelper.updateEnchantments(stack, mutable -> mutable.removeIf(holder -> holder.equals(toRemove)));
    }

    private void incrementFractures(ItemStack stack) {
        int current = stack.getOrDefault(ModRegistry.SOUL_FRACTURES.get(), 0);
        stack.set(ModRegistry.SOUL_FRACTURES.get(), current + 1);
    }

    private void tryEjectStack() {
        if (stack.isEmpty() || level == null) return;
        List<IItemHandler> inventories = BlockUtil.getAdjacentInventories(level, worldPosition);
        ItemStack remaining = stack.copy();
        for (IItemHandler inv : inventories) {
            if (remaining.isEmpty()) break;
            remaining = ItemHandlerHelper.insertItemStacked(inv, remaining, false);
        }
        this.stack = remaining;
        if (this.stack.isEmpty()) {
            this.workProgress = 0;
        }
        setChanged();
        updateBlock();
    }

    private void insertOrDrop(ServerLevel level, List<IItemHandler> inventories, ItemStack toInsert) {
        ItemStack remaining = toInsert.copy();
        for (IItemHandler inv : inventories) {
            if (remaining.isEmpty()) break;
            remaining = ItemHandlerHelper.insertItemStacked(inv, remaining, false);
        }
        if (!remaining.isEmpty()) {
            Containers.dropItemStack(level,
                    worldPosition.getX() + 0.5, worldPosition.getY() + 1.0, worldPosition.getZ() + 0.5, remaining);
        }
    }

    private boolean hasItemCount(List<IItemHandler> inventories, java.util.function.Predicate<ItemStack> predicate, int minCount) {
        for (IItemHandler inv : inventories) {
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack s = inv.getStackInSlot(i);
                if (!s.isEmpty() && predicate.test(s) && s.getCount() >= minCount) {
                    return true;
                }
            }
        }
        return false;
    }

    // -------------------------------------------------------------------------
    // Container & Persistence
    // -------------------------------------------------------------------------

    @Override
    public int getContainerSize() {
        return 1;
    }

    @Override
    public boolean isEmpty() {
        return stack.isEmpty();
    }

    @Override
    public @NotNull ItemStack getItem(int pSlot) {
        return stack;
    }

    @Override
    public @NotNull ItemStack removeItem(int pSlot, int pAmount) {
        ItemStack copyStack = stack.copy().split(pAmount);
        stack.shrink(pAmount);
        if (stack.isEmpty()) {
            this.workProgress = 0;
            this.cooldownTicks = 0;
        }
        setChanged();
        updateBlock();
        return copyStack;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int pSlot) {
        ItemStack stack = this.stack.copy();
        this.stack = ItemStack.EMPTY;
        resetWork();
        return stack;
    }

    @Override
    public void setItem(int pSlot, @NotNull ItemStack pStack) {
        this.stack = pStack;
        resetWork();
    }

    @Override
    public boolean canPlaceItem(int pIndex, @NotNull ItemStack pStack) {
        return stack.isEmpty() && pStack.isEnchanted() && !pStack.is(Items.ENCHANTED_BOOK);
    }

    @Override
    public boolean stillValid(@NotNull Player pPlayer) {
        return false;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public void clearContent() {
        this.stack = ItemStack.EMPTY;
        resetWork();
    }

    public ItemStack getStack() {
        return this.stack;
    }

    public void setStack(ItemStack otherStack) {
        this.stack = otherStack;
        resetWork();
    }

    @Override
    protected void loadAdditional(CompoundTag compound, HolderLookup.Provider pRegistries) {
        super.loadAdditional(compound, pRegistries);
        this.stack = ItemStack.parseOptional(pRegistries, compound.getCompound("itemStack"));
        this.workProgress = compound.getInt("WorkProgress");
        this.cooldownTicks = compound.getInt("CooldownTicks");
    }

    @Override
    public void saveAdditional(CompoundTag tag, HolderLookup.Provider pRegistries) {
        super.saveAdditional(tag, pRegistries);
        tag.put("itemStack", stack.saveOptional(pRegistries));
        tag.putInt("WorkProgress", workProgress);
        tag.putInt("CooldownTicks", cooldownTicks);
    }

    @Override
    public void getTooltip(List<Component> tooltip) {
        if (getStack().isEmpty()) return;
        float odds = this.calculateSuccessChance(getStack()) * 100f;
        tooltip.add(
                Component.translatable("tooltip.ars_elemental.soul_extraction", odds)
        );
    }
}