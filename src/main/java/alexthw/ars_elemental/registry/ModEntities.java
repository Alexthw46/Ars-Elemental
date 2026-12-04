package alexthw.ars_elemental.registry;

import alexthw.ars_elemental.common.entity.FirenandoEntity;
import alexthw.ars_elemental.common.entity.FlashjackEntity;
import alexthw.ars_elemental.common.entity.MermaidEntity;
import alexthw.ars_elemental.common.entity.WraithEntity;
import alexthw.ars_elemental.common.entity.familiars.FirenandoFamiliar;
import alexthw.ars_elemental.common.entity.familiars.FlashjackFamiliar;
import alexthw.ars_elemental.common.entity.familiars.MermaidFamiliar;
import alexthw.ars_elemental.common.entity.familiars.WraithFamiliar;
import alexthw.ars_elemental.common.entity.mages.AirMage;
import alexthw.ars_elemental.common.entity.mages.EarthMage;
import alexthw.ars_elemental.common.entity.mages.EntityMageBase;
import alexthw.ars_elemental.common.entity.mages.FireMage;
import alexthw.ars_elemental.common.entity.mages.WaterMage;
import alexthw.ars_elemental.common.entity.spells.*;
import alexthw.ars_elemental.common.entity.spikes.DripstoneSpikeEntity;
import alexthw.ars_elemental.common.entity.spikes.EnchantedDripstoneEntity;
import alexthw.ars_elemental.common.entity.spikes.IceSpikeEntity;
import alexthw.ars_elemental.common.entity.summon.*;
import alexthw.ars_elemental.util.CompatUtils;
import com.hollingsworth.arsnouveau.api.spell.Spell;
import com.hollingsworth.arsnouveau.common.entity.WealdWalker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import static alexthw.ars_elemental.ArsElemental.MODID;

@EventBusSubscriber(modid = MODID)
public class ModEntities {

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<MermaidEntity>> SIREN_ENTITY;
    public static final DeferredHolder<EntityType<?>, EntityType<MermaidFamiliar>> SIREN_FAMILIAR;
    public static final DeferredHolder<EntityType<?>, EntityType<FirenandoEntity>> FIRENANDO_ENTITY;
    public static final DeferredHolder<EntityType<?>, EntityType<FirenandoFamiliar>> FIRENANDO_FAMILIAR;

    public static final DeferredHolder<EntityType<?>, EntityType<FlashjackEntity>> FLASHJACK_ENTITY;
    public static final DeferredHolder<EntityType<?>, EntityType<FlashjackFamiliar>> FLASHJACK_FAMILIAR;

    public static final DeferredHolder<EntityType<?>, EntityType<WraithEntity>> WRAITH_ENTITY;
    public static final DeferredHolder<EntityType<?>, EntityType<WraithFamiliar>> WRAITH_FAMILIAR;

    public static final DeferredHolder<EntityType<?>, EntityType<WealdWalker>> FLASHING_WEALD_WALKER;

    public static final DeferredHolder<EntityType<?>, EntityType<EntityMageBase>> FIRE_MAGE;
    public static final DeferredHolder<EntityType<?>, EntityType<EntityMageBase>> WATER_MAGE;
    public static final DeferredHolder<EntityType<?>, EntityType<EntityMageBase>> AIR_MAGE;
    public static final DeferredHolder<EntityType<?>, EntityType<EntityMageBase>> EARTH_MAGE;

    public static final DeferredHolder<EntityType<?>, EntityType<SummonSkeleHorse>> SKELEHORSE_SUMMON;
    public static final DeferredHolder<EntityType<?>, EntityType<SummonDirewolf>> DIREWOLF_SUMMON;
    public static final DeferredHolder<EntityType<?>, EntityType<SummonUndead>> WSKELETON_SUMMON;
    public static final DeferredHolder<EntityType<?>, EntityType<SummonDolphin>> DOLPHIN_SUMMON;
    public static final DeferredHolder<EntityType<?>, EntityType<SummonStrider>> STRIDER_SUMMON;
    public static final DeferredHolder<EntityType<?>, EntityType<SummonCamel>> CAMEL_SUMMON;
    public static final DeferredHolder<EntityType<?>, EntityType<SummonSlime>> SLIME_SUMMON;
    public static final DeferredHolder<EntityType<?>, EntityType<SummonBee>> BEE_SUMMON;

    public static final DeferredHolder<EntityType<?>, EntityType<AllyVhexEntity>> VHEX_SUMMON;
    public static final DeferredHolder<EntityType<?>, EntityType<EntityMagnetSpell>> LINGER_MAGNET;
    public static final DeferredHolder<EntityType<?>, EntityType<EntityLerpedProjectile>> LERP_PROJECTILE;
    public static final DeferredHolder<EntityType<?>, EntityType<FlashLightning>> FLASH_LIGHTNING;
    public static final DeferredHolder<EntityType<?>, EntityType<DripstoneSpikeEntity>> DRIPSTONE_SPIKE;
    public static final DeferredHolder<EntityType<?>, EntityType<IceSpikeEntity>> ICE_SPIKE;
    public static final DeferredHolder<EntityType<?>, EntityType<EnchantedDripstoneEntity>> THROWN_SPIKE;
    public static final DeferredHolder<EntityType<?>, EntityType<EnchantedDripstoneEntity>> THROWN_ICE_SPIKE;

    public static final DeferredHolder<EntityType<?>, EntityType<EntityCarianPhalanx>> PHALANX_PROJ;
    public static final DeferredHolder<EntityType<?>, EntityType<EntityWaterJet>> WATER_JET_MARKER;
    public static final DeferredHolder<EntityType<?>, EntityType<EntityGeyser>> GEYSER;
    public static final DeferredHolder<EntityType<?>, EntityType<EntityLavaGeyser>> FIRE_GEYSER;
    public static final DeferredHolder<EntityType<?>, EntityType<EntityMistCloud>> MIST_CLOUD;

    static {

        SIREN_ENTITY = registerEntity("siren_entity", 0.4F, 1.0F, MermaidEntity::new, MobCategory.WATER_CREATURE);
        SIREN_FAMILIAR = registerEntity("siren_familiar", 0.4F, 1.0F, MermaidFamiliar::new, MobCategory.WATER_CREATURE);

        FIRENANDO_ENTITY = addEntity("firenando_entity", 1.0F, 2.2F, true, false, FirenandoEntity::new, MobCategory.CREATURE);
        FIRENANDO_FAMILIAR = addEntity("firenando_familiar", 1.0F, 1.8F, true, false, FirenandoFamiliar::new, MobCategory.CREATURE);

        FLASHJACK_ENTITY = registerEntity("flashjack_entity", 0.6F, 1.1F, FlashjackEntity::new, MobCategory.CREATURE);
        FLASHJACK_FAMILIAR = registerEntity("flashjack_familiar", 0.6F, 0.9F, FlashjackFamiliar::new, MobCategory.CREATURE);

        WRAITH_ENTITY = registerEntity("wraith_entity", 0.6F, 1.1F, WraithEntity::new, MobCategory.MONSTER);
        WRAITH_FAMILIAR = registerEntity("wraith_familiar", 0.6F, 1.1F, WraithFamiliar::new, MobCategory.CREATURE);

        FIRE_MAGE = registerEntity("fire_mage", 0.7F, 1.9F, FireMage::new, MobCategory.MONSTER);
        WATER_MAGE = registerEntity("water_mage", 0.7F, 1.9F, WaterMage::new, MobCategory.MONSTER);
        AIR_MAGE = registerEntity("air_mage", 0.7F, 1.9F, AirMage::new, MobCategory.MONSTER);
        EARTH_MAGE = registerEntity("earth_mage", 0.7F, 1.9F, EarthMage::new, MobCategory.MONSTER);

        FLASHING_WEALD_WALKER = registerEntity("flashing_weald_walker", 1.4F, 3F,
                (EntityType<WealdWalker> type, Level world) -> {
                    WealdWalker walker = new WealdWalker(type, world);
                    walker.spell = Spell.fromBinaryBase64("H4sIAAAAAAAA/+1XUW/aMBD+L37OpgSVaeN1Q9pLtar0bZoi41yCV8eObKc0Q/nvOychIQlMK4gWifKCfbbP9933cT42xKhcRmS2KT2igfEMyOwnodqEUuVPQPNZIopsFWZa/QZmuQDiVcsgIAVpqWg2mIzqx2atf1TQXLLVS5ciELTYu7LmMgrNCqgmvzyC11rOBDzwFASXGP6md6b2g0YlHzh7nMcxwnDzVFmupBshtuyWZnUSbOFS0HMheLKypOzu+pG5o2Z7FtAKZnixyQBcYklxy+WinvgffQ/n9LmbBx55/jPYgYbdLWU/C9sowjrUTZeCcegS1mEi1BoTafLl3cFgmRJK7/r6ujXwaOCSIXJLpUWXuGEynXokab6XZBa4FHJpv3FDl8IBiKkwUJYDEBFIw21FTDucIHRNI54bBxsTg5paywbV4u77/H5Oyv0UtTjLSsdGiScuk2PIXubanI3saZ/sD62pt+la+J726PbrT3DzxQ+CT8HkdPoXTWlra1w3GKG0kGZgrC7CmKZcFKQ8cFVdT4YUddURnceCcn2M9qTC+vVS6V2oPGp1fPZH+rA6d/L4DyIZNXbEYccwnMYvpplbfHxQezdVNJpy8W/Weh5ThVJwRhdNrtkQCl5oiy7RDe8HcFeXn6vqvL8w2yEWmfPUHCXvr+/R6VrAqvnDFhCEuIDS8hovz37stRQW7vR7/T+5/u9Z33loR4KVVqX4J6Du9a/w53iBJL9xDzjuEA7JqhWP2yCpUxFBsOz4jJR/AXdD+xRbDwAA");
                    // new Spell(MethodProjectile.INSTANCE, EffectSpark.INSTANCE, EffectLaunch.INSTANCE, EffectLaunch.INSTANCE, EffectDelay.INSTANCE, EffectWindshear.INSTANCE);
                    return walker;
                }, MobCategory.CREATURE);

        SKELEHORSE_SUMMON = addEntity("summon_skelehorse", 1.4F, 1.6F, true, true, SummonSkeleHorse::new, MobCategory.CREATURE);
        CAMEL_SUMMON = addEntity("summon_camel", 1.7F, 2.375F, true, true, SummonCamel::new, MobCategory.CREATURE);
        DOLPHIN_SUMMON = addEntity("summon_dolphin", 0.9F, 0.6F, false, true, SummonDolphin::new, MobCategory.WATER_CREATURE);
        STRIDER_SUMMON = addEntity("summon_strider", 0.9F, 1.7F, true, true, SummonStrider::new, MobCategory.CREATURE);

        DIREWOLF_SUMMON = addEntity("summon_direwolf", 0.9F, 1.0F, false, CompatUtils.isSummonRework(), SummonDirewolf::new, MobCategory.CREATURE);
        WSKELETON_SUMMON = addEntity("summon_wskeleton", 1.0F, 1.8F, false, CompatUtils.isSummonRework(), SummonUndead::new, MobCategory.CREATURE);
        SLIME_SUMMON = addEntity("summon_slime", 0.52F, 0.52F, false, CompatUtils.isSummonRework(), SummonSlime::new, MobCategory.CREATURE);
        BEE_SUMMON = addEntity("summon_bee", 0.7F, 0.6F, false, CompatUtils.isSummonRework(), SummonBee::new, MobCategory.CREATURE);

        VHEX_SUMMON = registerEntity("summon_vhex", 0.4F, 0.8F, AllyVhexEntity::new, MobCategory.MONSTER);
        LINGER_MAGNET = addEntity("linger_magnet", 0.5F, 0.5F, true, true, EntityMagnetSpell::new, MobCategory.MISC);
        LERP_PROJECTILE = addEntity("lerp", 0.5F, 0.5F, true, true, EntityLerpedProjectile::new, MobCategory.MISC);
        PHALANX_PROJ = ENTITIES.register("phalanx_projectile", () -> EntityType.Builder.<EntityCarianPhalanx>of(EntityCarianPhalanx::new, MobCategory.MISC)
                .setTrackingRange(16)
                .noSave()
                .setTrackingRange(20)
                .fireImmune()
                .setShouldReceiveVelocityUpdates(true)
                .sized(0.5F, 0.5F)
                .build(MODID + ":" + "phalanx_projectile"));

        WATER_JET_MARKER = addEntity("water_jet", 0.5f, 0.5f, true, true, EntityWaterJet::new, MobCategory.MISC);
        FLASH_LIGHTNING = addEntity("flash_lightning", 0.5F, 0.5F, true, true, FlashLightning::new, MobCategory.MISC);
        GEYSER = addEntity("geyser", 1, 1, true, true, EntityGeyser::new, MobCategory.MISC);
        FIRE_GEYSER = addEntity("lava_geyser", 1, 1, true, true, EntityLavaGeyser::new, MobCategory.MISC);
        MIST_CLOUD = addEntity("mist_cloud", 1, 1, true, true, EntityMistCloud::new, MobCategory.MISC);
        DRIPSTONE_SPIKE = addEntity("dripstone_spike", 1.0F, 1.0F, true, true, DripstoneSpikeEntity::new, MobCategory.MISC);
        ICE_SPIKE = addEntity("ice_spike", 1.0F, 1.0F, true, true, IceSpikeEntity::new, MobCategory.MISC);
        THROWN_SPIKE = addEntity("conjured_dripstone", .7F, .7F, true, true, EnchantedDripstoneEntity::new, MobCategory.MISC);
        THROWN_ICE_SPIKE = addEntity("conjured_ice_spike", .7F, .7F, true, true, (entityType, level) -> new EnchantedDripstoneEntity(entityType, level, true), MobCategory.MISC);

    }

    static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> registerEntity(String name, float width, float height, EntityType.EntityFactory<T> factory, MobCategory kind) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(factory, kind).setTrackingRange(16).sized(width, height).build(MODID + ":" + name));
    }

    static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> addEntity(String name, float width, float height, boolean fire, boolean noSave, EntityType.EntityFactory<T> factory, MobCategory kind) {
        return ENTITIES.register(name, () -> {
            EntityType.Builder<T> builder = EntityType.Builder.of(factory, kind)
                    .setTrackingRange(32)
                    .sized(width, height);
            if (noSave) {
                builder.noSave();
            }
            if (fire) {
                builder.fireImmune();
            }
            return builder.build(MODID + ":" + name);
        });
    }


    @SubscribeEvent
    public static void registerSP(RegisterSpawnPlacementsEvent event) {

        event.register(FLASHING_WEALD_WALKER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, com.hollingsworth.arsnouveau.setup.registry.ModEntities::genericGroundSpawn, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(SIREN_ENTITY.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (p_186238_, p_186239_, p_186240_, p_186241_, p_186242_) -> MermaidEntity.checkSurfaceWaterAnimalSpawnRules(p_186239_, p_186241_), RegisterSpawnPlacementsEvent.Operation.OR);
        event.register(FLASHJACK_ENTITY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING, FlashjackEntity::checkSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(WRAITH_ENTITY.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, WraithEntity::checkMonsterSpawnRules, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(FIRE_MAGE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::surfaceSpawn, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(AIR_MAGE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::surfaceSpawn, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(WATER_MAGE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::surfaceSpawn, RegisterSpawnPlacementsEvent.Operation.AND);
        event.register(EARTH_MAGE.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, ModEntities::surfaceSpawn, RegisterSpawnPlacementsEvent.Operation.AND);

    }

    public static boolean surfaceSpawn(EntityType<? extends Entity> animal, LevelAccessor worldIn, MobSpawnType reason, BlockPos pos, RandomSource random) {
        return worldIn.getBlockState(pos.below()).is(BlockTags.DIRT) && pos.getY() > 45 && worldIn.getBrightness(LightLayer.BLOCK, pos) <= 6;
    }

}
