package com.coint.cosmetics.client.particle;

import com.coint.cosmetics.CosmeticMod;
import com.coint.cosmetics.particle.CosmeticParticles;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;

@EventBusSubscriber(modid = "coint_ui", value = Dist.CLIENT)
public final class CosmeticParticleProviders {
    private CosmeticParticleProviders() {
    }

    @SubscribeEvent
    public static void register(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(CosmeticParticles.LEAF.get(), LeafParticle.Provider::new);
        event.registerSpriteSet(CosmeticParticles.LEAF_RED_WHITE.get(), LeafParticle.Provider::new);
        event.registerSpriteSet(CosmeticParticles.LEAF_BLACK_TEAL.get(), LeafParticle.Provider::new);
    }
}
