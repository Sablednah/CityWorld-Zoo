package com.sablednah.cityworldzoo;

import com.mojang.logging.LogUtils;
import com.sablednah.cityworldzoo.neoforge.ZooCommands;
import com.sablednah.cityworldzoo.neoforge.ZooEvents;
import com.sablednah.cityworldzoo.neoforge.ZooSpawns;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import org.slf4j.Logger;

/**
 * CityWorld: Zoo — zoo animals from zombie media, as ordinary vanilla-style {@code Animal}s.
 *
 * <p>Eight species ({@link ZooEntities}), each a spawn egg, breedable, with vanilla goals and nothing
 * exotic, so another mod (ZombieMod's genera) can use them as base bodies. A datapack in this jar
 * ({@code data/cityworld_zoo/cityworld/zoo/}) fills CityWorld's zoos with them; without CityWorld
 * the animals still exist, from eggs.</p>
 *
 * <p><b>The hard rule:</b> CityWorld creates these entities on a worldgen thread through the generation
 * region (spawn reason {@code CHUNK_GENERATION}), then calls {@code finalizeSpawn}. Nothing in a
 * constructor or a {@code finalizeSpawn} may read the real level, or world creation deadlocks at
 * "Preparing spawn area". No species overrides {@code finalizeSpawn}; the self-test checks that.</p>
 */
public class ZooMod implements ModInitializer {
    public static final String MODID = "cityworld_zoo";
    public static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        LOGGER.info("CityWorld: Zoo {} initialising", BuildInfo.describe());
        ZooConfig.load();
        ZooEntities.register();
        ZooSounds.register();
        ZooSpawns.register();
        ZooEvents.register();
        CommandRegistrationCallback.EVENT.register((dispatcher, registries, environment) -> ZooCommands.register(dispatcher));
    }
}
