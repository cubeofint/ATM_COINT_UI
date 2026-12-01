package com.coint.economy.pricecalc;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Server-side store of the <b>public minimum</b> item prices.
 *
 * <p>These are the prices every player sees in the item tooltip and the prices used by the trade
 * risk score. They are deliberately independent from {@code base_prices_*.json}: base prices feed
 * the calculator, minimums are hand-set by admins. Stored in
 * {@code config/coint_economy/pricecalc/public_prices.json} as item id -> fixed-point gluon units.</p>
 */
public final class PublicPricesStorage {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Type MAP_TYPE = new TypeToken<LinkedHashMap<String, Long>>() {}.getType();

    private static final Object LOCK = new Object();
    private static Map<String, Long> prices = new LinkedHashMap<>();
    private static boolean loaded;

    private PublicPricesStorage() {}

    private static Path file() {
        return PriceCalcStorage.getDirectory().resolve("public_prices.json");
    }

    public static void ensureLoaded() {
        synchronized (LOCK) {
            if (loaded) return;
            loaded = true;
            Path path = file();
            try {
                if (Files.isRegularFile(path)) {
                    String json = Files.readString(path, StandardCharsets.UTF_8);
                    Map<String, Long> read = GSON.fromJson(json, MAP_TYPE);
                    if (read != null) prices = new LinkedHashMap<>(read);
                }
            } catch (Throwable ignored) {
                prices = new LinkedHashMap<>();
            }
        }
    }

    public static long priceOf(String itemId) {
        if (itemId == null || itemId.isBlank()) return 0L;
        ensureLoaded();
        synchronized (LOCK) {
            Long value = prices.get(itemId);
            return value == null ? 0L : Math.max(0L, value);
        }
    }

    public static boolean set(String itemId, long units) {
        if (itemId == null || itemId.isBlank()) return false;
        ensureLoaded();
        synchronized (LOCK) {
            long value = Math.max(0L, units);
            prices.put(itemId, value);
            write();
            return true;
        }
    }

    public static boolean remove(String itemId) {
        if (itemId == null) return false;
        ensureLoaded();
        synchronized (LOCK) {
            boolean removed = prices.remove(itemId) != null;
            if (removed) write();
            return removed;
        }
    }

    public static Map<String, Long> snapshot() {
        ensureLoaded();
        synchronized (LOCK) {
            return new LinkedHashMap<>(prices);
        }
    }

    public static int size() {
        ensureLoaded();
        synchronized (LOCK) {
            return prices.size();
        }
    }

    public static void reload() {
        synchronized (LOCK) {
            loaded = false;
        }
        ensureLoaded();
    }

    private static void write() {
        Path path = file();
        try {
            Files.createDirectories(path.getParent());
            Path tmp = path.resolveSibling("public_prices.json.tmp");
            Files.writeString(tmp, GSON.toJson(prices), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, path, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ignored) {
            // A failed write must not break the trade that triggered the price lookup.
        }
    }
}
