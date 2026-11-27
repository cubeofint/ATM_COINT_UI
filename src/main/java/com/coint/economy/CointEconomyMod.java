package com.coint.economy;

import com.coint.economy.network.EconomyNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * COINT Economy — gluon-based virtual economy (merged into the COINT jar).
 *
 * <p>Registries keep the {@code coint_economy} namespace so existing worlds, blocks, items and
 * terminal data stay valid after the merge. Only the mod id is now {@code coint_ui}.</p>
 */
public final class CointEconomyMod {
    public static final String MOD_ID = "coint_economy";
    public static final Logger LOGGER = LoggerFactory.getLogger("COINT Economy");

    private CointEconomyMod() {}

    /** Called from {@code CointUiMod} once the shared mod event bus exists. */
    public static void init(IEventBus modBus) {
        modBus.addListener(CointEconomyMod::registerPayloads);
        com.coint.economy.trade.TradeRegistry.register(modBus);
        LOGGER.info("COINT Economy loaded!");
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        EconomyNetwork.register(event);
    }
}
