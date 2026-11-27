package com.coint.ui.integration;

import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

/** Installs the Cosmetics access policy when the server starts. */
@EventBusSubscriber(modid = "coint_ui")
public final class CosmeticIntegration {
    private CosmeticIntegration() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
    }
}
