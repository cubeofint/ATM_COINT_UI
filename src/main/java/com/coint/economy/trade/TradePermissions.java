package com.coint.economy.trade;

import com.coint.economy.CointEconomyMod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;

/**
 * Publishes the tier permission nodes to Forge (and therefore LuckPerms):
 * {@code coint_economy.progression.<tier>} for every tier in the config.
 */
@EventBusSubscriber(modid = "coint_ui")
public final class TradePermissions {
    private TradePermissions() {
    }

    @SubscribeEvent
    public static void gather(PermissionGatherEvent.Nodes event) {
        event.addNodes(TradeTiers.allNodes());
    }
}
