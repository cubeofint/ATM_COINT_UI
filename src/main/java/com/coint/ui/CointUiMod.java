package com.coint.ui;

import com.coint.cosmetics.CosmeticMod;
import com.coint.economy.CointEconomyMod;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(CointUiMod.MOD_ID)
public class CointUiMod {
    public static final String MOD_ID = "coint_ui";
    public static final Logger LOGGER = LoggerFactory.getLogger("COINT UI");

    public CointUiMod(IEventBus modBus) {
        modBus.addListener(CointUiMod::registerPayloads);
        com.coint.ui.npc.NpcRegistry.ENTITIES.register(modBus);
        CointEconomyMod.init(modBus);
        CosmeticMod.init(modBus);
        LOGGER.info("COINT loaded! Press N to open the HUD.");
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        com.coint.ui.network.BpNetwork.register(event);
        com.coint.ui.network.NpcNetwork.register(event);
        com.coint.economy.pricecalc.PriceCalcNetwork.register(event);
        com.coint.ui.network.CaseNetwork.register(event);
    }
}
