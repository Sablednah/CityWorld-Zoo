package com.sablednah.cityworldzoo.neoforge;

import com.sablednah.cityworldzoo.ZooConfig;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

/** Server lifecycle: config and messages load before the server opens; the self-test runs once it is up, when asked. */
public final class ZooEvents {

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            ZooConfig.load();
            Lang.load();
        });
        ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            if (Boolean.getBoolean("cityworld_zoo.selftest")) SelfTest.run(server);
        });
    }

    private ZooEvents() {}
}
