package com.coint.economy.client;

import com.coint.economy.CointEconomyMod;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

/**
 * Client-only lifecycle hooks: drop cached snapshot/balance on disconnect so a dashboard
 * opened later can never show figures from a different server.
 */
@EventBusSubscriber(modid = "coint_ui", value = Dist.CLIENT)
public final class EconomyClientEvents {
    private EconomyClientEvents() {}

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientEconomyCache.clear();
    }
}
