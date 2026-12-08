package com.seuusuario.nightsforest.registry;

import com.seuusuario.nightsforest.NightsForestMod;
import com.seuusuario.nightsforest.entity.BatAllyEntity;
import com.seuusuario.nightsforest.entity.CatAllyEntity;
import com.seuusuario.nightsforest.entity.CultistEntity;
import com.seuusuario.nightsforest.entity.DeerEntity;
import com.seuusuario.nightsforest.entity.OwlEntity;
import com.seuusuario.nightsforest.entity.RamEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Registro central de entidades.
 *
 * ETAPA 1: Cervo, Coruja, Cultista.
 * ETAPA 2: Carneiro, Morcego, Gato (ativados).
 */
public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, NightsForestMod.MODID);

    // ------------------------------------------------------------------ ALIADOS (ETAPA 1)
    public static final RegistryObject<EntityType<DeerEntity>> DEER = ENTITY_TYPES.register("deer",
            () -> EntityType.Builder.of(DeerEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 1.9F).clientTrackingRange(10).build(id("deer")));

    public static final RegistryObject<EntityType<OwlEntity>> OWL = ENTITY_TYPES.register("owl",
            () -> EntityType.Builder.of(OwlEntity::new, MobCategory.CREATURE)
                    .sized(0.5F, 0.7F).clientTrackingRange(8).build(id("owl")));

    // ------------------------------------------------------------------ ALIADOS (ETAPA 2)
    public static final RegistryObject<EntityType<RamEntity>> RAM = ENTITY_TYPES.register("ram",
            () -> EntityType.Builder.of(RamEntity::new, MobCategory.CREATURE)
                    .sized(0.9F, 1.3F).clientTrackingRange(10).build(id("ram")));

    /** AMBIENT: nasce em cavernas escuras, como o morcego vanilla. */
    public static final RegistryObject<EntityType<BatAllyEntity>> BAT = ENTITY_TYPES.register("bat",
            () -> EntityType.Builder.of(BatAllyEntity::new, MobCategory.AMBIENT)
                    .sized(0.5F, 0.7F).clientTrackingRange(8).build(id("bat")));

    public static final RegistryObject<EntityType<CatAllyEntity>> CAT = ENTITY_TYPES.register("cat",
            () -> EntityType.Builder.of(CatAllyEntity::new, MobCategory.CREATURE)
                    .sized(0.6F, 0.7F).clientTrackingRange(8).build(id("cat")));

    // ------------------------------------------------------------------ HOSTIL (unico)
    public static final RegistryObject<EntityType<CultistEntity>> CULTIST = ENTITY_TYPES.register("cultist",
            () -> EntityType.Builder.of(CultistEntity::new, MobCategory.MONSTER)
                    .sized(0.6F, 1.95F).clientTrackingRange(10).build(id("cultist")));

    private static String id(String path) {
        return new ResourceLocation(NightsForestMod.MODID, path).toString();
    }

    /** Chamado por ModEventBusEvents. */
    public static void registerAttributes(EntityAttributeCreationEvent event) {
        event.put(DEER.get(), DeerEntity.createAttributes().build());
        event.put(OWL.get(), OwlEntity.createAttributes().build());
        event.put(CULTIST.get(), CultistEntity.createAttributes().build());
        event.put(RAM.get(), RamEntity.createAttributes().build());
        event.put(BAT.get(), BatAllyEntity.createAttributes().build());
        event.put(CAT.get(), CatAllyEntity.createAttributes().build());
    }

    /** Chamado por ModEventBusEvents. Cultistas NAO nascem naturalmente: so via ataques ao acampamento. */
    public static void registerSpawnPlacements(SpawnPlacementRegisterEvent event) {
        event.register(DEER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(OWL.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Mob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(RAM.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                RamEntity::checkRamSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(BAT.get(), SpawnPlacements.Type.NO_RESTRICTIONS, Heightmap.Types.MOTION_BLOCKING,
                BatAllyEntity::checkSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        event.register(CAT.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
    }

    private ModEntities() {}
}
