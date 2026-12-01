package com.coint.economy.pricecalc.client;

import com.coint.economy.economy.GluonMath;
import com.coint.economy.pricecalc.PriceCalcNetwork;
import com.coint.economy.pricecalc.PriceCalcResolver;
import com.coint.economy.trade.ItemNames;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/** Client side of the price calculator: target picking, result rendering and the recipe picker. */
public final class PriceCalcClient {

    /** Computed values received from the server for this session (dedicated servers have no
     *  client-side computed_prices.json). */
    private static final java.util.Map<String, Long> COMPUTED =
            new java.util.concurrent.ConcurrentHashMap<>();

    private PriceCalcClient() {}

    public static long computedUnits(String itemId) {
        Long value = itemId == null ? null : COMPUTED.get(itemId);
        return value == null ? 0L : value;
    }

    public static void clearCache() {
        COMPUTED.clear();
    }

    public static void calculate(Minecraft mc) {
        String id = targetId(mc);
        if (id == null) {
            message(mc, Component.literal("[PriceCalc] Наведи на предмет или возьми его в руку.")
                    .withStyle(ChatFormatting.YELLOW));
            return;
        }
        PriceCalcNetwork.sendRequest(id);
    }

    public static void openMinEditor(Minecraft mc) {
        String id = targetId(mc);
        if (id == null) {
            message(mc, Component.literal("[PriceCalc] Наведи на предмет или возьми его в руку.")
                    .withStyle(ChatFormatting.YELLOW));
            return;
        }
        ItemStack stack = stackOf(id);
        String name = stack == null || stack.isEmpty() ? id : ItemNames.display(stack);
        mc.setScreen(new SetPublicPriceScreen(mc.screen, id, name,
                com.coint.economy.pricecalc.PublicPrices.priceOf(id)));
    }

    public static void handleResult(PriceCalcNetwork.PriceCalcResultPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        ItemStack stack = stackOf(packet.itemId());
        String name = stack == null || stack.isEmpty() ? packet.itemId() : ItemNames.display(stack);

        switch (packet.status()) {
            case PriceCalcNetwork.PriceCalcResultPacket.SUCCESS -> {
                COMPUTED.put(packet.itemId(), packet.units());
                message(mc,
                    Component.literal("[PriceCalc] ").withStyle(ChatFormatting.AQUA)
                            .append(Component.literal(name).withStyle(ChatFormatting.WHITE))
                            .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                            .append(Component.literal(GluonMath.formatPlain(packet.units()) + " G")
                                    .withStyle(ChatFormatting.GOLD))
                            .append(Component.literal(packet.detail().isBlank()
                                    ? "" : "  (" + shortRecipe(packet.detail()) + ")")
                                    .withStyle(ChatFormatting.DARK_GRAY)));
            }
            case PriceCalcNetwork.PriceCalcResultPacket.MISSING_BASE -> missingBase(mc,
                    packet.itemId(), packet.detail().isBlank() ? packet.itemId() : packet.detail());
            case PriceCalcNetwork.PriceCalcResultPacket.CHOICE -> {
                if (packet.choices().isEmpty()) return;
                mc.setScreen(new PriceRecipePickerScreen(mc.screen, packet.itemId(),
                        packet.choices()));
            }
            default -> message(mc, Component.literal("[PriceCalc] Не удалось посчитать: "
                    + packet.detail()).withStyle(ChatFormatting.RED));
        }
    }

    /** Called when the public minimum price map changes: nothing to rebuild, tooltips read live. */
    public static void onPublicPrices() {
        // no-op: ItemTooltipEvent reads PublicPrices on every render
    }

    private static void missingBase(Minecraft mc, String itemId, String detail) {
        Component link = Component.literal(detail).withStyle(style -> style
                .withColor(ChatFormatting.AQUA)
                .withUnderlined(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND,
                        "/coint price base item " + itemId + " "))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        Component.literal("Клик — подставить команду в чат"))));
        message(mc, Component.literal("[PriceCalc] Нет базовой цены для ")
                .withStyle(ChatFormatting.YELLOW).append(link));
    }

    static String targetId(Minecraft mc) {
        if (mc.screen instanceof AbstractContainerScreen<?> screen) {
            Slot slot = screen.getSlotUnderMouse();
            if (slot != null && slot.hasItem()) {
                return BuiltInRegistries.ITEM.getKey(slot.getItem().getItem()).toString();
            }
        }
        if (mc.player != null) {
            ItemStack held = mc.player.getMainHandItem();
            if (!held.isEmpty()) {
                return BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
            }
        }
        return null;
    }

    static ItemStack stackOf(String itemId) {
        try {
            var rl = net.minecraft.resources.ResourceLocation.tryParse(itemId);
            if (rl == null) return ItemStack.EMPTY;
            var item = BuiltInRegistries.ITEM.get(rl);
            return item == null ? ItemStack.EMPTY : new ItemStack(item);
        } catch (Throwable ignored) {
            return ItemStack.EMPTY;
        }
    }

    private static String shortRecipe(String recipeId) {
        int slash = recipeId.indexOf('/');
        return slash >= 0 && slash + 1 < recipeId.length() ? recipeId.substring(slash + 1) : recipeId;
    }

    static void message(Minecraft mc, Component component) {
        if (mc.player != null) mc.player.displayClientMessage(component, false);
    }
}
