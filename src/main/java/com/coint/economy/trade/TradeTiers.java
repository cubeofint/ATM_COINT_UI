package com.coint.economy.trade;

import com.coint.economy.economy.EconomyConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import net.neoforged.neoforge.server.permission.nodes.PermissionNode;
import net.neoforged.neoforge.server.permission.nodes.PermissionTypes;

import java.math.BigInteger;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Progression gate for the trading exchanger.
 *
 * <p>The machine can require a GregTech tier (steam → max). A buyer may only purchase when their
 * own tier is at least the required one; each tier above the requirement gives a configured
 * discount. Tier checks go through Forge's {@link PermissionAPI}, so LuckPerms (or any other
 * permission handler) can grant {@code coint_economy.progression.<tier>} to a group.</p>
 */
public final class TradeTiers {
    private static final BigInteger TEN_THOUSAND = BigInteger.valueOf(10_000L);
    private static final Map<String, PermissionNode<Boolean>> NODES = new HashMap<>();

    private TradeTiers() {
    }

    /** Builds the permission nodes once; Forge publishes them via PermissionGatherEvent. */
    public static java.util.Collection<PermissionNode<?>> allNodes() {
        NODES.clear();
        for (String tier : EconomyConfig.tradeTiers()) {
            String id = normalize(tier);
            if (id.isEmpty() || NODES.containsKey(id)) {
                continue;
            }
            NODES.put(id, new PermissionNode<>(
                    "coint_economy", "progression." + id, PermissionTypes.BOOLEAN,
                    (player, uuid, context) -> false));
        }
        return new java.util.ArrayList<>(NODES.values());
    }

    public static String normalize(String tier) {
        return tier == null ? "" : tier.trim().toLowerCase(Locale.ROOT);
    }

    public static int index(String tier) {
        return EconomyConfig.tradeTiers().indexOf(normalize(tier));
    }

    public static String name(int index) {
        List<String> tiers = EconomyConfig.tradeTiers();
        return index >= 0 && index < tiers.size()
                ? tiers.get(index).toUpperCase(Locale.ROOT) : "—";
    }

    /** Eras are gone: consoles are always available. */
    public static int minConsoleTier() {
        return 0;
    }

    /** Eras are gone: every player gets the full lot allowance. */
    public static int maxLots(ServerPlayer player) {
        return 56;
    }

    /** Highest tier the player holds, or -1 when they hold none. */    public static int playerTier(ServerPlayer player) {
        if (player == null) {
            return -1;
        }
        int highest = -1;
        List<String> tiers = EconomyConfig.tradeTiers();
        if (EconomyConfig.tradeOperatorsHaveMaxTier() && player.hasPermissions(2)) {
            return tiers.size() - 1;
        }
        String prefix = EconomyConfig.tradeTierPermissionPrefix();
        if (!prefix.isBlank()) {
            for (int i = 0; i < tiers.size(); i++) {
                PermissionNode<Boolean> node = node(prefix + tiers.get(i));
                if (node != null && Boolean.TRUE.equals(PermissionAPI.getPermission(player, node))) {
                    highest = i;
                }
            }
        }
        // Packs often drive progression with scoreboard teams ("/team join MV <nick>").
        if (highest < 0 && EconomyConfig.tradeTiersFromTeam() && player.getTeam() != null) {
            String team = player.getTeam().getName();
            int teamTier = index(team);
            if (teamTier < 0) {
                teamTier = index(team.replaceAll("[^A-Za-z]", ""));
            }
            if (teamTier >= 0) {
                highest = teamTier;
            }
        }
        return highest;
    }

    /**
     * Guesses the GregTech era of an item: registry path tokens ({@code gtceu:lv_electric_motor})
     * first, then a parenthesised tier in the display name ({@code Электрический мотор (LV)}).
     * Returns an empty string when the item carries no era.
     */
    public static String detect(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id != null) {
            String path = id.getPath().toLowerCase(Locale.ROOT);
            String[] tokens = path.split("_");
            String bestTier = "";
            for (String token : tokens) {
                if ("stone".equals(token) || "steam".equals(token)) {
                    // "stone" is too common in ids; "steam" is only a fallback below.
                    continue;
                }
                String tier = normalize(token);
                if (!tier.isEmpty() && index(tier) >= 0
                        && (bestTier.isEmpty() || index(tier) > index(bestTier))) {
                    bestTier = tier;
                }
            }
            // An explicit voltage token always wins: hv_steam_turbine is HV, not STEAM.
            if (!bestTier.isEmpty()) {
                return bestTier;
            }
            for (String token : tokens) {
                if ("steam".equals(token)) {
                    return "steam";
                }
            }
        }
        String name = ItemNames.display(stack).toLowerCase(Locale.ROOT);
        for (String tier : EconomyConfig.tradeTiers()) {
            if (name.contains("(" + tier + ")")) {
                return tier;
            }
        }
        return "";
    }

    private static PermissionNode<Boolean> node(String fullNode) {
        String id = fullNode;
        int dot = id.lastIndexOf('.');
        if (dot >= 0) {
            id = id.substring(dot + 1);
        }
        return NODES.get(normalize(id));
    }

    public static Quote quote(ServerPlayer player, String requiredTierId,
                              long pricePerDeal, int deals) {
        long basePrice = Math.max(0L, pricePerDeal);
        int safeDeals = Math.max(1, deals);
        long baseTotal = Math.multiplyExact(basePrice, safeDeals);
        // Eras are gone: every trade is allowed, no tier discount.
        return new Quote(Status.UNRESTRICTED, "", -1, 0, 0, baseTotal, baseTotal);
    }

    /** Applies basis points (3300 = 33 %) with round-up, so the seller never loses a unit. */
    public static long applyDiscount(long baseAmount, int basisPoints) {
        long amount = Math.max(0L, baseAmount);
        int bps = Math.max(0, Math.min(10_000, basisPoints));
        if (amount == 0L || bps == 0) {
            return amount;
        }
        if (bps >= 10_000) {
            return 0L;
        }
        BigInteger numerator = BigInteger.valueOf(amount)
                .multiply(BigInteger.valueOf(10_000L - (long) bps))
                .add(TEN_THOUSAND.subtract(BigInteger.ONE));
        return numerator.divide(TEN_THOUSAND).longValueExact();
    }

    public enum Status {
        UNRESTRICTED,
        ELIGIBLE,
        BELOW_REQUIRED,
        INVALID_REQUIRED_TIER
    }

    public record Quote(Status status, String requiredTierId, int requiredTierIndex,
                        int playerTierIndex, int discountBasisPoints, long baseTotal,
                        long effectiveTotal) {
        public boolean allowed() {
            return status == Status.UNRESTRICTED || status == Status.ELIGIBLE;
        }

        public long discountAmount() {
            return Math.max(0L, baseTotal - effectiveTotal);
        }
    }
}
