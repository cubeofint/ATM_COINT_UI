package com.coint.economy.pricecalc.client;

import com.coint.economy.economy.GluonMath;
import com.coint.economy.pricecalc.PriceCalcNetwork;
import com.coint.economy.pricecalc.PriceCalcStorage;
import com.coint.economy.pricecalc.PublicPrices;
import com.coint.ui.client.ClientPrefs;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.lwjgl.glfw.GLFW;

/**
 * Price-calculator keys and tooltip layer.
 *
 * <p>P requests a calculation, O edits the public minimum price. Both keys are only live while
 * the calculator tooltip is enabled ({@code /coint price tooltip}) and the player has access
 * (OP2), exactly like the GTO version.</p>
 */
@EventBusSubscriber(modid = "coint_ui", value = Dist.CLIENT)
public final class PriceCalcClientEvents {

    public static final KeyMapping CALCULATE_PRICE = new KeyMapping(
            "key.coint_economy.calculate_price", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_P, "key.categories.coint_economy");
    public static final KeyMapping SET_MIN_PRICE = new KeyMapping(
            "key.coint_economy.set_min_price", InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_O, "key.categories.coint_economy");

    private static volatile boolean accessAllowed;

    private PriceCalcClientEvents() {}

    @SubscribeEvent
    public static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(CALCULATE_PRICE);
        event.register(SET_MIN_PRICE);
    }

    public static void setAccessAllowed(boolean allowed) {
        accessAllowed = allowed;
    }

    public static boolean isAccessAllowed() {
        return accessAllowed;
    }

    public static boolean isTooltipEnabled() {
        return accessAllowed && ClientPrefs.priceTooltip();
    }

    public static void onCommand(int action) {
        Minecraft mc = Minecraft.getInstance();
        switch (action) {
            case PriceCalcNetwork.PriceCalcCommandPacket.TOGGLE_TOOLTIP -> {
                boolean enabled = !ClientPrefs.priceTooltip();
                ClientPrefs.setPriceTooltip(enabled);
                announce(mc, enabled);
            }
            case PriceCalcNetwork.PriceCalcCommandPacket.ENABLE_TOOLTIP -> {
                ClientPrefs.setPriceTooltip(true);
                announce(mc, true);
            }
            case PriceCalcNetwork.PriceCalcCommandPacket.DISABLE_TOOLTIP -> {
                ClientPrefs.setPriceTooltip(false);
                announce(mc, false);
            }
            default -> {
            }
        }
    }

    private static void announce(Minecraft mc, boolean enabled) {
        if (mc.player == null) return;
        mc.player.displayClientMessage(Component.literal("[PriceCalc] Тултип калькуляции: "
                        + (enabled ? "включён" : "выключен"))
                .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.GRAY), false);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            drain();
            return;
        }
        boolean active = isTooltipEnabled() && canAct(mc);
        if (active) {
            while (CALCULATE_PRICE.consumeClick()) PriceCalcClient.calculate(mc);
            while (SET_MIN_PRICE.consumeClick()) PriceCalcClient.openMinEditor(mc);
        } else {
            drain();
        }
    }

    private static boolean canAct(Minecraft mc) {
        return mc.screen == null || mc.screen instanceof AbstractContainerScreen<?>;
    }

    private static void drain() {
        while (CALCULATE_PRICE.consumeClick()) { }
        while (SET_MIN_PRICE.consumeClick()) { }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        accessAllowed = false;
        PublicPrices.clear();
        PriceCalcClient.clearCache();
        drain();
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack == null || stack.isEmpty()) return;
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();

        long publicUnits = PublicPrices.priceOf(id);
        if (publicUnits > 0L) {
            event.getToolTip().add(Component.literal("Минимальная цена: "
                            + GluonMath.formatPlain(publicUnits) + " G")
                    .withStyle(ChatFormatting.GREEN));
        }

        if (!isTooltipEnabled()) return;

        long computedUnits = PriceCalcClient.computedUnits(id);
        if (computedUnits <= 0L) {
            PriceCalcStorage.ensureLoaded();
            PriceCalcStorage.ComputedPrice computed = PriceCalcStorage.getComputedPrice(id);
            if (computed != null && Double.isFinite(computed.price) && computed.price >= 0D) {
                computedUnits = Math.round(computed.price * GluonMath.UNITS_PER_GLUON);
            }
        }
        if (computedUnits > 0L) {
            event.getToolTip().add(Component.literal("Расчётная стоимость: "
                            + GluonMath.formatPlain(computedUnits) + " глюонов")
                    .withStyle(ChatFormatting.GOLD));
        } else if (publicUnits <= 0L) {
            event.getToolTip().add(Component.literal("[P] — рассчитать стоимость")
                    .withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
