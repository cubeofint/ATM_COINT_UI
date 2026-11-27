package com.coint.cosmetics.client;

import com.coint.cosmetics.CosmeticMod;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Predicate;

@EventBusSubscriber(modid = "coint_ui", value = Dist.CLIENT)
public final class CosmeticModClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(CosmeticModClient.class);

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        LOGGER.info("COINT Cosmetics client setup");
        // Force-register cosmetic textures from the jar: modpacks like GTO can fail to expose
        // added PNGs through mod_resources, which renders them black/magenta.
        // Must run on the render thread: TextureManager.register uploads the image through
        // RenderSystem, and FMLClientSetupEvent itself fires on a mod-loading worker thread
        // ("Rendersystem called from wrong thread" for every file).
        event.enqueueWork(CosmeticTextures::registerAll);
        event.enqueueWork(() -> {
            var rm = Minecraft.getInstance().getResourceManager();
            boolean model = rm.getResource(
                    ResourceLocation.fromNamespaceAndPath(CosmeticMod.MOD_ID, "models/item/medal_trainee.json")).isPresent();
            boolean geo = rm.getResource(
                    ResourceLocation.fromNamespaceAndPath(CosmeticMod.MOD_ID, "geo/medal_trainee.geo.json")).isPresent();
            boolean texture = rm.getResource(
                    ResourceLocation.fromNamespaceAndPath(CosmeticMod.MOD_ID, "textures/models/medal_trainee.png")).isPresent();
            LOGGER.info("COINT Cosmetics assets: model={} geo={} texture={}", model, geo, texture);
        });

        // EMI hides items through its plugin API. The @EmiEntrypoint class is not picked up in
        // this modpack, so install the predicate directly and re-add it after every EMI reload
        // (EmiHidden.clear() wipes all plugin filters).
        NeoForge.EVENT_BUS.addListener(CosmeticModClient::hideCosmeticsFromEmi);
    }

    private static final Predicate<Object> EMI_HIDE = stack -> {
        try {
            Object id = stack.getClass().getMethod("getId").invoke(stack);
            return id != null && "coint_cosmetics".equals(id.toString().split(":")[0]);
        } catch (Throwable ignored) {
            return false;
        }
    };

    private static void hideCosmeticsFromEmi(ClientTickEvent.Post event) {
        try {
            Class<?> hidden = Class.forName("dev.emi.emi.runtime.EmiHidden");
            Field field = hidden.getField("pluginDisabledFilters");
            Object value = field.get(null);
            if (!(value instanceof List<?> raw) || raw.contains(EMI_HIDE)) {
                return;
            }
            ((List<Object>) raw).add(EMI_HIDE);
            try {
                Class.forName("dev.emi.emi.registry.EmiStackList")
                        .getMethod("bakeFiltered").invoke(null);
            } catch (Throwable ignored) {
            }
            LOGGER.info("Installed EMI filter for coint_cosmetics items");
        } catch (Throwable ignored) {
            // EMI is not installed — nothing to hide from.
        }
    }
}
