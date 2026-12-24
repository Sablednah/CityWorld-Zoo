package com.sablednah.cityworldzoo.neoforge;

import java.util.List;
import java.util.function.Predicate;

import com.sablednah.cityworldzoo.ZooConfig;
import com.sablednah.cityworldzoo.ZooEntities;
import com.sablednah.cityworldzoo.entity.ZooAnimal;

import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectionContext;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;

/**
 * Natural spawning from the config rather than from fixed data: one biome modification
 * ({@code cityworld_zoo:natural_spawns}, Fabric API's) that, as each biome is built, adds every enabled species whose
 * biome list names that biome or a tag it carries, at the configured weight and herd size.
 */
public final class ZooSpawns {

    public static void register() {
        BiomeModifications.create(ZooEntities.id("natural_spawns")).add(ModificationPhase.ADDITIONS,
                biome -> ZooConfig.NATURAL_SPAWNS.get() && ZooEntities.ALL.stream().anyMatch(s -> spawnsIn(s, biome)),
                (biome, modification) -> {
                    for (ZooEntities.Species<? extends ZooAnimal> s : ZooEntities.ALL) {
                        if (!spawnsIn(s, biome)) continue;
                        ZooConfig.Spawn c = ZooConfig.SPAWNS.get(s.id());
                        int min = c.minHerd().get(), max = Math.max(min, c.maxHerd().get());
                        modification.getSpawnSettings().addSpawn(MobCategory.CREATURE, new MobSpawnSettings.SpawnerData(s.entityType(), c.weight().get(), min, max));
                    }
                });
    }

    /** Whether the config has this species spawning in the biome being built. */
    private static boolean spawnsIn(ZooEntities.Species<? extends ZooAnimal> s, BiomeSelectionContext biome) {
        ZooConfig.Spawn c = ZooConfig.SPAWNS.get(s.id());
        return c != null && c.enabled().get() && c.weight().get() > 0
                && matches(biome.getBiomeRegistryEntry(), biome::hasTag, c.biomes().get());
    }

    /** Whether a biome is one of the entries: {@code #namespace:tag} is a tag, anything else a biome id. */
    public static boolean matches(Holder<Biome> biome, List<? extends String> entries) {
        return matches(biome, biome::is, entries);
    }

    /** The same, with the tag test given: while biomes are being built, Fabric's selection context answers it. */
    private static boolean matches(Holder<Biome> biome, Predicate<TagKey<Biome>> inTag, List<? extends String> entries) {
        for (String e : entries) {
            if (e == null || e.isBlank()) continue;
            if (e.startsWith("#")) {
                ResourceLocation id = ResourceLocation.tryParse(e.substring(1));
                if (id != null && inTag.test(TagKey.create(Registries.BIOME, id))) return true;
            } else {
                ResourceLocation id = ResourceLocation.tryParse(e);
                if (id != null && biome.is(ResourceKey.create(Registries.BIOME, id))) return true;
            }
        }
        return false;
    }

    private ZooSpawns() {}
}
