package com.sablednah.cityworldzoo;

import java.util.List;
import java.util.function.Supplier;

import com.sablednah.cityworldzoo.entity.BrownBear;
import com.sablednah.cityworldzoo.entity.Deer;
import com.sablednah.cityworldzoo.entity.Elephant;
import com.sablednah.cityworldzoo.entity.Giraffe;
import com.sablednah.cityworldzoo.entity.Lion;
import com.sablednah.cityworldzoo.entity.RhesusMacaque;
import com.sablednah.cityworldzoo.entity.Tiger;
import com.sablednah.cityworldzoo.entity.Zebra;
import com.sablednah.cityworldzoo.entity.ZooAnimal;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The eight species: entity type, spawn egg, attributes and spawn placement, declared once each.
 *
 * <p>Every species registers {@code ATTACK_DAMAGE} (ZombieMod's infected versions get melee goals and
 * vanilla's {@code Mob.doHurtTarget} throws on a mob without it), {@code FOLLOW_RANGE} and
 * {@code MOVEMENT_SPEED}. All of them are in {@code #cityworld_zoo:zoo_animals}
 * ({@code data/cityworld_zoo/tags/entity_type/zoo_animals.json}) for Threadwork's spawn rules.</p>
 *
 * <p>No natural spawns: zoos (CityWorld) and packs (Threadwork) decide where these live. The spawn
 * placements exist so a spawner, a datapack biome modifier or {@code /summon} gets the vanilla
 * on-ground rule.</p>
 */
public final class ZooEntities {

    public static final TagKey<EntityType<?>> ZOO_ANIMALS = TagKey.create(Registries.ENTITY_TYPE, id("zoo_animals"));

    /** One species: its id, type, spawn egg and the attribute set it is registered with. */
    public record Species<T extends ZooAnimal>(String id, EntityType<T> type,
            Supplier<Item> egg, Supplier<AttributeSupplier.Builder> attributes) {
        public EntityType<T> entityType() { return type; }
        public ResourceLocation identifier() { return ZooEntities.id(id); }
    }

    private static <T extends ZooAnimal> Species<T> species(String id, EntityType.EntityFactory<T> factory,
            float width, float height, float eyeHeight, Supplier<AttributeSupplier.Builder> attributes) {
        // Registered here, as the class loads (ZooMod names it as the mod starts): Fabric registers straight into the
        // game's registries, the type before the egg that needs it. build() with no id: with one, vanilla looks the
        // id up in its data fixers and logs an ERROR for every type a mod adds (NeoForge patches that out).
        EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, id(id), EntityType.Builder.of(factory, MobCategory.CREATURE)
                .sized(width, height).eyeHeight(eyeHeight).clientTrackingRange(10).build());
        // 1.21.1 has no per-mob egg texture (26.2's Item.Properties.spawnEgg): the egg is vanilla's spawn egg, whose
        // two tint colours are white so the painted 32x32 egg in models/item shows as drawn.
        Item egg = Registry.register(BuiltInRegistries.ITEM, id(id + "_spawn_egg"), new SpawnEggItem(type, 0xFFFFFF, 0xFFFFFF, new Item.Properties()));
        return new Species<>(id, type, () -> egg, attributes);
    }

    public static final Species<Giraffe> GIRAFFE = species("giraffe", Giraffe::new, 1.8F, 5.2F, 4.5F, Giraffe::createAttributes);
    public static final Species<RhesusMacaque> RHESUS_MACAQUE = species("rhesus_macaque", RhesusMacaque::new, 0.5F, 0.9F, 0.7F, RhesusMacaque::createAttributes);
    public static final Species<Zebra> ZEBRA = species("zebra", Zebra::new, 1.4F, 1.6F, 1.5F, Zebra::createAttributes);
    public static final Species<Deer> DEER = species("deer", Deer::new, 0.7F, 1.6F, 1.3F, Deer::createAttributes);
    public static final Species<Lion> LION = species("lion", Lion::new, 1.2F, 1.4F, 1.1F, Lion::createAttributes);
    public static final Species<Tiger> TIGER = species("tiger", Tiger::new, 1.2F, 1.5F, 1.2F, Tiger::createAttributes);
    public static final Species<Elephant> ELEPHANT = species("elephant", Elephant::new, 1.6F, 3.0F, 2.5F, Elephant::createAttributes);
    public static final Species<BrownBear> BROWN_BEAR = species("brown_bear", BrownBear::new, 1.4F, 1.4F, 1.1F, BrownBear::createAttributes);

    /** Declared after the species it lists: a collection declared before its fillers is null when they run. */
    public static final List<Species<? extends ZooAnimal>> ALL = List.of(GIRAFFE, RHESUS_MACAQUE, ZEBRA, DEER, LION, TIGER, ELEPHANT, BROWN_BEAR);

    /** Whether a type is one of ours by tag (26.2 dropped {@code EntityType.is(TagKey)}; the holder keeps it). */
    public static boolean isZooAnimal(EntityType<?> type) {
        return type.builtInRegistryHolder().is(ZOO_ANIMALS);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(ZooMod.MODID, path);
    }

    /** Attributes, spawn placements and the creative tab. The types and eggs registered as this class loaded. */
    public static void register() {
        for (Species<? extends ZooAnimal> s : ALL) {
            FabricDefaultAttributeRegistry.register(s.entityType(), s.attributes().get());
            place(s);
        }
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.SPAWN_EGGS).register(entries -> {
            for (Species<? extends ZooAnimal> s : ALL) entries.accept(s.egg().get());
        });
    }

    private static <T extends ZooAnimal> void place(Species<T> s) {
        SpawnPlacements.register(s.entityType(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                Animal::checkAnimalSpawnRules);
    }

    private ZooEntities() {}
}
