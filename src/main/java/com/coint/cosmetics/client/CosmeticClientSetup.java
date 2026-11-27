package com.coint.cosmetics.client;

import com.coint.cosmetics.CosmeticMod;
import com.coint.cosmetics.client.renderer.CosmeticLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = "coint_ui", value = Dist.CLIENT)
public final class CosmeticClientSetup {
    private CosmeticClientSetup() {
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (net.minecraft.client.resources.PlayerSkin.Model skin : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skin);
            if (renderer != null) {
                renderer.addLayer(new CosmeticLayer(renderer));
            }
        }
    }
}
