package com.coint.ui.client.npc;

import com.coint.ui.CointUiMod;
import com.coint.ui.npc.NpcRegistry;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

/** Client renderer registration. */
@EventBusSubscriber(modid = CointUiMod.MOD_ID, value = Dist.CLIENT)
public final class NpcClientSetup {

    private NpcClientSetup() {}

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(NpcRegistry.NPC.get(), NpcRenderer::new);
        event.registerEntityRenderer(NpcRegistry.TEXT_LABEL.get(), TextLabelRenderer::new);
    }
}
