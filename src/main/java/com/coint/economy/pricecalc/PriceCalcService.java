package com.coint.economy.pricecalc;

import com.coint.economy.economy.GluonMath;
import com.coint.economy.economy.PriceImporter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-side entry point of the price calculator.
 *
 * <p>Runs the recipe tree on the server thread (the recipe manager is authoritative), stores the
 * computed layer and replies to the client with either a price, a recipe picker or a "missing
 * base price" hint. A pending request is remembered so setting a base price via
 * {@code /coint price base ...} immediately retries the calculation.</p>
 */
public final class PriceCalcService {

    private record Pending(String itemId, long at) {}

    private static final Map<UUID, Pending> PENDING = new ConcurrentHashMap<>();

    private PriceCalcService() {}

    /** Handles the P key: calculates the held/hovered item. */
    public static void request(ServerPlayer player, String requestedId) {
        String itemId = normalize(player, requestedId);
        if (itemId == null) return;

        PriceCalcStorage.ensureLoaded();

        ResourceLocation rl = ResourceLocation.tryParse(itemId);
        if (rl == null) {
            player.sendSystemMessage(Component.literal("[PriceCalc] Некорректный id: " + itemId));
            return;
        }

        Double base = PriceCalcStorage.getItemUnitPrice(rl);
        if (base != null && Double.isFinite(base) && base >= 0D) {
            PENDING.remove(player.getUUID());
            reply(player, itemId, PriceCalcNetwork.PriceCalcResultPacket.SUCCESS,
                    units(base), "base", List.of());
            return;
        }

        PriceCalcStorage.ComputedPrice computed = PriceCalcStorage.getComputedPrice(itemId);
        if (computed != null && Double.isFinite(computed.price) && computed.price >= 0D) {
            PENDING.remove(player.getUUID());
            reply(player, itemId, PriceCalcNetwork.PriceCalcResultPacket.SUCCESS,
                    units(computed.price), computed.recipeId, List.of());
            return;
        }

        if (player.getServer() == null) return;

        PriceCalcResolver resolver;
        PriceCalcResolver.Resolution resolution;
        try {
            resolver = new PriceCalcResolver(player.getServer());
            resolution = resolver.resolve(itemId);
        } catch (Throwable t) {
            player.sendSystemMessage(Component.literal(
                    "[PriceCalc] Ошибка расчёта: " + t.getClass().getSimpleName()));
            return;
        }

        switch (resolution.status()) {
            case SUCCESS -> {
                Map<String, PriceCalcResultEntry> staged = new LinkedHashMap<>(resolver.stagedResults());
                staged.put(itemId, new PriceCalcResultEntry(resolution.price(), resolution.recipeId()));
                PriceCalcStorage.putComputedPrices(staged);
                PriceImporter.reload();
                PENDING.remove(player.getUUID());
                reply(player, itemId, PriceCalcNetwork.PriceCalcResultPacket.SUCCESS,
                        units(resolution.price()), resolution.recipeId(), List.of());
            }
            case CHOICE -> {
                PENDING.remove(player.getUUID());
                reply(player, itemId, PriceCalcNetwork.PriceCalcResultPacket.CHOICE, 0L, "",
                        resolution.choices());
            }
            case MISSING_BASE -> {
                PENDING.put(player.getUUID(), new Pending(itemId, System.currentTimeMillis()));
                reply(player, itemId, PriceCalcNetwork.PriceCalcResultPacket.MISSING_BASE, 0L,
                        resolution.detail(), List.of());
            }
            case CYCLE -> reply(player, itemId, PriceCalcNetwork.PriceCalcResultPacket.CYCLE,
                    0L, resolution.detail(), List.of());
            case DEPTH_LIMIT -> reply(player, itemId,
                    PriceCalcNetwork.PriceCalcResultPacket.DEPTH_LIMIT, 0L, resolution.detail(),
                    List.of());
            case INVALID_RECIPE -> reply(player, itemId,
                    PriceCalcNetwork.PriceCalcResultPacket.INVALID_RECIPE, 0L, resolution.detail(),
                    List.of());
            default -> reply(player, itemId, PriceCalcNetwork.PriceCalcResultPacket.UNSUPPORTED,
                    0L, resolution.detail(), List.of());
        }
    }

    /** The player picked a recipe in the picker: remember it and recalculate. */
    public static void choose(ServerPlayer player, String itemId, String recipeId) {
        if (itemId == null || itemId.isBlank() || recipeId == null || recipeId.isBlank()) return;
        PriceCalcStorage.setPreferredRecipe(itemId, recipeId);
        PriceCalcStorage.removeComputedPrice(itemId);
        request(player, itemId);
    }

    /** Called after a base price changed; retries the last missing calculation of that player. */
    public static void retryPending(ServerPlayer player) {
        Pending pending = PENDING.get(player.getUUID());
        if (pending == null) return;
        // expire after 10 minutes so a forgotten hint does not stay forever
        if (System.currentTimeMillis() - pending.at() > 10L * 60L * 1000L) {
            PENDING.remove(player.getUUID());
            return;
        }
        PENDING.remove(player.getUUID());
        request(player, pending.itemId());
    }

    private static String normalize(ServerPlayer player, String requestedId) {
        if (requestedId != null && !requestedId.isBlank()) return requestedId;
        var held = player.getMainHandItem();
        if (held == null || held.isEmpty()) {
            player.sendSystemMessage(Component.literal(
                    "[PriceCalc] Возьми предмет в руку или наведи на слот."));
            return null;
        }
        return BuiltInRegistries.ITEM.getKey(held.getItem()).toString();
    }

    private static long units(double displayGluons) {
        long units = Math.round(displayGluons * GluonMath.UNITS_PER_GLUON);
        return displayGluons > 0D && units <= 0L ? 1L : units;
    }

    private static void reply(ServerPlayer player, String itemId, int status, long units,
                              String detail, List<PriceCalcResolver.Choice> choices) {
        PriceCalcNetwork.sendResult(player, new PriceCalcNetwork.PriceCalcResultPacket(
                itemId, status, units, detail, choices));
    }
}
