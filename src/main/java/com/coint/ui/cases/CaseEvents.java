package com.coint.ui.cases;

import com.coint.ui.network.CaseNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Case sync and persistence hooks. */
@EventBusSubscriber(modid = "coint_ui")
public final class CaseEvents {
    private CaseEvents() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CaseNetwork.syncCatalog(player);
            CaseNetwork.sync(player);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        if (event.getEntity() instanceof ServerPlayer to) {
            CaseInventory.copy(event.getOriginal(), to);
            CaseNetwork.syncCatalog(to);
            CaseNetwork.sync(to);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CaseService.grantPending(player);
        }
    }
}
