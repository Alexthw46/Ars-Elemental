package alexthw.ars_elemental.documentation;

import alexthw.ars_elemental.common.items.armor.ArmorSet;
import alexthw.ars_elemental.recipe.NetheriteUpgradeRecipe;
import alexthw.ars_elemental.registry.ModEntities;
import alexthw.ars_elemental.registry.ModItems;
import com.hollingsworth.arsnouveau.ArsNouveau;
import com.hollingsworth.arsnouveau.api.documentation.DocCategory;
import com.hollingsworth.arsnouveau.api.documentation.ReloadDocumentationEvent;
import com.hollingsworth.arsnouveau.api.documentation.builder.DocEntryBuilder;
import com.hollingsworth.arsnouveau.api.documentation.entry.DocEntry;
import com.hollingsworth.arsnouveau.api.documentation.entry.EntityEntry;
import com.hollingsworth.arsnouveau.api.documentation.entry.TextEntry;
import com.hollingsworth.arsnouveau.api.documentation.search.ConnectedSearch;
import com.hollingsworth.arsnouveau.api.documentation.search.Search;
import com.hollingsworth.arsnouveau.api.registry.DocumentationRegistry;
import com.hollingsworth.arsnouveau.common.spell.effect.EffectCut;
import com.hollingsworth.arsnouveau.common.spell.effect.EffectFreeze;
import com.hollingsworth.arsnouveau.common.spell.effect.EffectGravity;
import com.hollingsworth.arsnouveau.common.spell.effect.EffectGrow;
import com.hollingsworth.arsnouveau.common.spell.effect.EffectIgnite;
import com.hollingsworth.arsnouveau.common.spell.effect.EffectLaunch;
import com.hollingsworth.arsnouveau.setup.registry.BlockRegistry;
import com.hollingsworth.arsnouveau.setup.registry.ItemsRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;

import static alexthw.ars_elemental.ArsElemental.prefix;
import static alexthw.ars_elemental.registry.ModRegistry.NETHERITE_UP;
import static com.alexthw.sauce.util.DocsUtil.getBaseEntry;
import static com.alexthw.sauce.util.DocsUtil.getBaseEntryBlock;
import static com.alexthw.sauce.util.DocsUtil.getBaseEntryGlyph;
import static com.alexthw.sauce.util.DocsUtil.getBaseEntryItem;
import static com.hollingsworth.arsnouveau.api.registry.DocumentationRegistry.*;
import static com.hollingsworth.arsnouveau.common.lib.LibBlockNames.BASIC_SPELL_TURRET;
import static com.hollingsworth.arsnouveau.common.lib.LibBlockNames.SPELL_PRISM;
import static com.hollingsworth.arsnouveau.setup.registry.Documentation.addPage;
import static com.hollingsworth.arsnouveau.setup.registry.Documentation.getLangPath;
import static com.hollingsworth.arsnouveau.setup.registry.Documentation.getRecipePages;
import static com.hollingsworth.arsnouveau.setup.registry.RegistryHelper.getRegistryName;

public class AEDocumentation {

    public static void init(ReloadDocumentationEvent.AddEntries ignored) {
        addPage(new AEDocEntryBuilder(GETTING_STARTED, "spell_schools").withIcon(ModItems.DEBUG_ICON.get()).withTextPage("ars_elemental.page.schools").withPage(TextEntry.create(Component.translatable("ars_elemental.page.anima"), Component.translatable("ars_nouveau.school.necromancy"), ModItems.ANIMA_ESSENCE.get())));

        addBasicItem(ModItems.WATER_URN.get(), DocumentationRegistry.CRAFTING);
        addBasicItem(ModItems.SOUL_BRAZIER.get(), DocumentationRegistry.CRAFTING);

        addPage(new AEDocEntryBuilder(CRAFTING, ModItems.AIR_UPSTREAM_BLOCK.get()).withName("ars_elemental.title.upstream_blocks").withIntroPage("upstream_blocks").withCraftingPages().withCraftingPages(
                ModItems.WATER_UPSTREAM_BLOCK.get(),
                ModItems.LAVA_UPSTREAM_BLOCK.get()
        ));

        var curioBag = addPage(new AEDocEntryBuilder(DocumentationRegistry.ITEMS, ModItems.CURIO_BAG.get()).withIntroPage().withCraftingPages(ModItems.CURIO_BAG.get()).withCraftingPages(ModItems.CASTER_BAG.get()));

        addBasicItem(ModItems.SPELL_MIRROR.get(), DocumentationRegistry.CRAFTING);

        var advancedPrism = addPage(new AEDocEntryBuilder(DocumentationRegistry.CRAFTING, ModItems.ADVANCED_PRISM.get()).withTextPage("ars_elemental.page1.advanced_prism")
                .withCraftingPages(ModItems.ADVANCED_PRISM.get())
                .withTextPage("ars_elemental.page2.advanced_prism")
                //.withCraftingPages(ModItems.RGB_LENS.get())
                .withCraftingPages(ModItems.ARC_LENS.get())
                .withCraftingPages(ModItems.HOMING_LENS.get())
                .withCraftingPages(ModItems.ACC_LENS.get())
                .withCraftingPages(ModItems.DEC_LENS.get())
                .withTextPage("ars_elemental.page3.advanced_prism")
                .withCraftingPages(ModItems.PIERCE_LENS.get())
                .withCraftingPages(ModItems.CHAIN_LENS.get()))
                .withRelation(getBaseEntry("block.ars_nouveau." + SPELL_PRISM));

        var elementalTurrets = addPage(new AEDocEntryBuilder(DocumentationRegistry.CRAFTING, "elemental_turrets").withIcon(ModItems.FIRE_TURRET.get()).withTextPage("ars_elemental.page1.elemental_turrets")
                .withCraftingPages(ModItems.FIRE_TURRET.get())
                .withCraftingPages(ModItems.WATER_TURRET.get())
                .withCraftingPages(ModItems.AIR_TURRET.get())
                .withCraftingPages(ModItems.EARTH_TURRET.get())
                .withCraftingPages(ModItems.SHAPING_TURRET.get()))
                .withRelation(getBaseEntry(BASIC_SPELL_TURRET));

        var elementalRelays = addPage(new AEDocEntryBuilder(SOURCE, "elemental_relays").withIcon(ModItems.WATER_RELAY.get()).withTextPage("ars_elemental.page1.elemental_relays")
                .withCraftingPages(ModItems.FIRE_RELAY.get())
                .withCraftingPages(ModItems.WATER_RELAY.get())
                .withCraftingPages(ModItems.AIR_RELAY.get())
                .withCraftingPages(ModItems.EARTH_RELAY.get()))
                .withRelations(getBaseEntryBlock(BlockRegistry.RELAY), getBaseEntryBlock(BlockRegistry.RELAY_WARP), getBaseEntryBlock(BlockRegistry.RELAY_COLLECTOR), getBaseEntryBlock(BlockRegistry.RELAY_DEPOSIT), getBaseEntryBlock(BlockRegistry.RELAY_SPLITTER));

        addBasicItem(ModItems.SPELL_HORN.get(), SPELL_CASTING);

        addPage(new AEDocEntryBuilder(SPELL_CASTING, ModItems.NECRO_FOCUS.get())
                .withIntroPage()
                .withCraftingPages(ModItems.NECRO_FOCUS.get())
                .withTextPage("ars_elemental.page1.necro_focus")
        );

        addPage(new AEDocEntryBuilder(SPELL_CASTING, ModItems.FIRE_FOCUS.get())
                .withIntroPage()
                .withCraftingPages(ModItems.LESSER_FIRE_FOCUS.get())
                .withTextPage("ars_elemental.page2.fire_focus")
                .withCraftingPages(ModItems.FIRE_FOCUS.get())
        );

        addPage(new AEDocEntryBuilder(SPELL_CASTING, ModItems.WATER_FOCUS.get())
                .withIntroPage()
                .withCraftingPages(ModItems.LESSER_WATER_FOCUS.get())
                .withTextPage("ars_elemental.page2.water_focus")
                .withCraftingPages(ModItems.WATER_FOCUS.get())
        );

        addPage(new AEDocEntryBuilder(SPELL_CASTING, ModItems.AIR_FOCUS.get())
                .withIntroPage()
                .withCraftingPages(ModItems.LESSER_AIR_FOCUS.get())
                .withTextPage("ars_elemental.page2.air_focus")
                .withCraftingPages(ModItems.AIR_FOCUS.get())
        );

        addPage(new AEDocEntryBuilder(SPELL_CASTING, ModItems.EARTH_FOCUS.get())
                .withIntroPage()
                .withCraftingPages(ModItems.LESSER_EARTH_FOCUS.get())
                .withTextPage("ars_elemental.page2.earth_focus")
                .withCraftingPages(ModItems.EARTH_FOCUS.get())
        );

        var sirenCharm = addPage(new AEDocEntryBuilder(DocumentationRegistry.CRAFTING, ModItems.SIREN_CHARM.get()).withIntroPage().withPage(EntityEntry.create(ModEntities.SIREN_ENTITY.get())).withTextPage("ars_elemental.page2.siren_charm").withCraftingPages());

        var firenandoCharm = addPage(new AEDocEntryBuilder(DocumentationRegistry.CRAFTING, ModItems.FIRENANDO_CHARM.get()).withIntroPage().withPage(EntityEntry.create(ModEntities.FIRENANDO_ENTITY.get())).withCraftingPages());

        var flashjackCharm = addPage(new AEDocEntryBuilder(DocumentationRegistry.CRAFTING, ModItems.FLASHJACK_CHARM.get()).withIntroPage().withPage(EntityEntry.create(ModEntities.FLASHJACK_ENTITY.get())).withTextPage("ars_elemental.page2.flashjack_charm").withCraftingPages());

        var wraithCharm = addPage(new AEDocEntryBuilder(DocumentationRegistry.CRAFTING, ModItems.WRAITH_CHARM.get()).withIntroPage().withPage(EntityEntry.create(ModEntities.WRAITH_ENTITY.get())).withTextPage("ars_elemental.page2.wraith_charm").withCraftingPages());

        addPage(new AEDocEntryBuilder(ARMOR, ModItems.MARK_OF_MASTERY.get()).withIntroPage().withCraftingPages().withSortNum(5));
        addArmorSet(ModItems.FIRE_ARMOR, ModItems.FIRE_ARMOR_L, ModItems.FIRE_ARMOR_H);
        addArmorSet(ModItems.WATER_ARMOR, ModItems.WATER_ARMOR_L, ModItems.WATER_ARMOR_H);
        addArmorSet(ModItems.AIR_ARMOR, ModItems.AIR_ARMOR_L, ModItems.AIR_ARMOR_H);
        addArmorSet(ModItems.EARTH_ARMOR, ModItems.EARTH_ARMOR_L, ModItems.EARTH_ARMOR_H);

        addPage(new AEDocEntryBuilder(DocumentationRegistry.ITEMS, ModItems.ENCHANTER_BANGLE.get())
                .withIntroPage()
                .withCraftingPages(ModItems.ENCHANTER_BANGLE.get())
                .withTextPage("ars_elemental.page.fire_bangle")
                .withCraftingPages(ModItems.FIRE_BANGLE.get())
                .withTextPage("ars_elemental.page.water_bangle")
                .withCraftingPages(ModItems.WATER_BANGLE.get())
                .withTextPage("ars_elemental.page.air_bangle")
                .withCraftingPages(ModItems.AIR_BANGLE.get())
                .withTextPage("ars_elemental.page.earth_bangle")
                .withCraftingPages(ModItems.EARTH_BANGLE.get())
                .withTextPage("ars_elemental.page.summon_bangle")
                .withCraftingPages(ModItems.SUMMON_BANGLE.get())
                .withTextPage("ars_elemental.page.anima_bangle")
                .withCraftingPages(ModItems.ANIMA_BANGLE.get())
        );
    }

    public static void addArmorSet(ArmorSet mediumSet, ArmorSet lightningSet, ArmorSet heavySet) {
        DocEntryBuilder builder = new AEDocEntryBuilder(ARMOR, mediumSet.getTranslationKey())
                .withIcon(mediumSet.getHat())
                .withPage(TextEntry.create("ars_elemental.page.armor_set." + mediumSet.getName(), mediumSet.getTranslationKey()))
                .withSortNum(10);

        for (ArmorSet armorSet : new ArmorSet[]{mediumSet, lightningSet, heavySet}) {
            builder.withCraftingPages(armorSet.getHat())
                    .withCraftingPages(armorSet.getChest())
                    .withCraftingPages(armorSet.getLegs())
                    .withCraftingPages(armorSet.getBoots());
        }
        registerEntry(ARMOR, builder.build());
    }


    public static void postInit(ReloadDocumentationEvent.Post ignored) {
        Level level = ArsNouveau.proxy.getClientWorld();
        RecipeManager manager = level.getRecipeManager();
        getBaseEntry("archwood").addPage(TextEntry.create(Component.translatable("ars_elemental.page2.flashing_archwood"), ModItems.FLASHING_POD.get().getName(), ModItems.FLASHING_POD.get()));
        Search.addConnectedSearch(new ConnectedSearch(ArsNouveau.prefix("archwood"), new ItemStack(ModItems.FLASHING_POD.get()).getHoverName(), new ItemStack(ModItems.FLASHING_POD.get())));
        getBaseEntry("weald_walker").addPage(EntityEntry.create(ModEntities.FLASHING_WEALD_WALKER.get(), getLangPath("weald_walker", 6)));

        ItemStack animaEssence = ModItems.ANIMA_ESSENCE.get().getDefaultInstance();
        getBaseEntry("imbuement_chamber").addPages(getRecipePages(animaEssence, prefix("imbuement_anima_essence")));
        Search.addConnectedSearch(new ConnectedSearch(ArsNouveau.prefix("imbuement_chamber"), animaEssence.getHoverName(), animaEssence));
        RecipeHolder<NetheriteUpgradeRecipe> protectionBook = manager.byKeyTyped(NETHERITE_UP.get(), prefix("invincible_book"));

        getBaseEntry("spell_books").addPage(TextEntry.create("ars_elemental.page.book_protection", "tooltip.ars_nouveau.blessed")).addPage(P4EEntry.create(protectionBook));

        DocEntry mirrorShield = getEntry(prefix("mirror_shield"));
        if (mirrorShield != null)
            getBaseEntryItem(ItemsRegistry.ENCHANTERS_SHIELD).addPage(TextEntry.create("ars_elemental.page.enchanters_shield"))
                    .withRelation(mirrorShield);

        getBaseEntryGlyph(EffectIgnite.INSTANCE).addPage(TextEntry.create("ars_elemental.page.ignite"));
        getBaseEntryGlyph(EffectGravity.INSTANCE).addPage(TextEntry.create("ars_elemental.page.gravity"));
        getBaseEntryGlyph(EffectFreeze.INSTANCE).addPage(TextEntry.create("ars_elemental.page.freeze"));
        getBaseEntryGlyph(EffectLaunch.INSTANCE).addPage(TextEntry.create("ars_elemental.page.launch"));
        getBaseEntryGlyph(EffectGrow.INSTANCE).addPage(TextEntry.create("ars_elemental.page.grow"));
        getBaseEntryGlyph(EffectCut.INSTANCE).addPage(TextEntry.create("ars_elemental.page.cut"));

    }

    public static DocEntry addBasicItem(ItemLike item, DocCategory category) {
        ItemStack stack = new ItemStack(item);
        return addPage(new AEDocEntryBuilder(category, stack.getDescriptionId())
                .withIcon(item)
                .withSortNum(100)
                .withPage(TextEntry.create(Component.translatable("ars_elemental.page." + getRegistryName(item.asItem()).getPath()), stack.getItem().getDescription(), stack)).withCraftingPages(item));
    }

    static class AEDocEntryBuilder extends DocEntryBuilder {

        public AEDocEntryBuilder(DocCategory category, String name) {
            this(category, name, prefix(name));
        }

        public AEDocEntryBuilder(DocCategory category, String name, ResourceLocation entryId) {
            super(category, name.contains(".") ? name : "ars_elemental.page." + name, entryId);
        }

        public AEDocEntryBuilder(DocCategory category, ItemLike itemLike) {
            super(category, itemLike);
        }

        public DocEntryBuilder withIntroPage(String id) {
            textCounter++;
            pages.add(TextEntry.create(Component.translatable("ars_elemental.page" + textCounter + "." + id), Component.translatable(titleKey), displayItem));
            return this;
        }
    }

}
