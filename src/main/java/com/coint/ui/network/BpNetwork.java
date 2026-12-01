package com.coint.ui.network;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import com.coint.ui.CointUiMod;
import com.coint.ui.client.ClientBpCache;
import com.coint.ui.data.BpData;
import com.coint.ui.data.BpReward;
import com.coint.ui.data.BpRewards;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

/** Forge network channel for battle-pass sync and reward claiming. */
public final class BpNetwork {
    private static final String PROTOCOL = com.coint.ui.network.CointNet.PROTOCOL;   // StatsPacket carries firstJoin

    private BpNetwork() {}

    public static void register(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
        net.neoforged.neoforge.network.registration.PayloadRegistrar r = event.registrar(PROTOCOL);
        CointNet.both(r, SyncPacket.class, SyncPacket::encode, SyncPacket::decode, SyncPacket::handle);
        CointNet.both(r, ClaimPacket.class, ClaimPacket::encode, ClaimPacket::decode, ClaimPacket::handle);
        CointNet.both(r, FxPacket.class, FxPacket::encode, FxPacket::decode, FxPacket::handle);
        CointNet.both(r, RewardsPacket.class, RewardsPacket::encode, RewardsPacket::decode, RewardsPacket::handle);
        CointNet.both(r, OpenUiPacket.class, OpenUiPacket::encode, OpenUiPacket::decode, OpenUiPacket::handle);
        CointNet.both(r, OpenCosmeticsPacket.class, OpenCosmeticsPacket::encode, OpenCosmeticsPacket::decode, OpenCosmeticsPacket::handle);
        CointNet.both(r, QuestSyncPacket.class, QuestSyncPacket::encode, QuestSyncPacket::decode, QuestSyncPacket::handle);
        CointNet.both(r, QuestDonePacket.class, QuestDonePacket::encode, QuestDonePacket::decode, QuestDonePacket::handle);
        CointNet.both(r, NotificationPacket.class, NotificationPacket::encode, NotificationPacket::decode, NotificationPacket::handle);
        CointNet.both(r, ClaimDeniedPacket.class, ClaimDeniedPacket::encode, ClaimDeniedPacket::decode, ClaimDeniedPacket::handle);
        CointNet.both(r, StatsPacket.class, StatsPacket::encode, StatsPacket::decode, StatsPacket::handle);
        CointNet.both(r, AchievementsPacket.class, AchievementsPacket::encode, AchievementsPacket::decode, AchievementsPacket::handle);
        CointNet.both(r, AchievementUnlockedPacket.class, AchievementUnlockedPacket::encode, AchievementUnlockedPacket::decode, AchievementUnlockedPacket::handle);
        CointNet.both(r, TradeRequestPacket.class, TradeRequestPacket::encode, TradeRequestPacket::decode, TradeRequestPacket::handle);
        CointNet.both(r, TradeAnswerPacket.class, TradeAnswerPacket::encode, TradeAnswerPacket::decode, TradeAnswerPacket::handle);
        CointNet.both(r, TradeSentPacket.class, TradeSentPacket::encode, TradeSentPacket::decode, TradeSentPacket::handle);
        CointNet.both(r, TradeIncomingPacket.class, TradeIncomingPacket::encode, TradeIncomingPacket::decode, TradeIncomingPacket::handle);
        CointNet.both(r, TradeResultPacket.class, TradeResultPacket::encode, TradeResultPacket::decode, TradeResultPacket::handle);
        CointNet.both(r, OnlinePlayersPacket.class, OnlinePlayersPacket::encode, OnlinePlayersPacket::decode, OnlinePlayersPacket::handle);
        CointNet.both(r, ClaimAllPacket.class, ClaimAllPacket::encode, ClaimAllPacket::decode, ClaimAllPacket::handle);
        CointNet.both(r, TradeOfferPacket.class, TradeOfferPacket::encode, TradeOfferPacket::decode, TradeOfferPacket::handle);
        CointNet.both(r, TradeConfirmPacket.class, TradeConfirmPacket::encode, TradeConfirmPacket::decode, TradeConfirmPacket::handle);
        CointNet.both(r, TradeCancelPacket.class, TradeCancelPacket::encode, TradeCancelPacket::decode, TradeCancelPacket::handle);
        CointNet.both(r, TradeOpenPacket.class, TradeOpenPacket::encode, TradeOpenPacket::decode, TradeOpenPacket::handle);
        CointNet.both(r, TradeStatePacket.class, TradeStatePacket::encode, TradeStatePacket::decode, TradeStatePacket::handle);
        CointNet.both(r, TradeClosedPacket.class, TradeClosedPacket::encode, TradeClosedPacket::decode, TradeClosedPacket::handle);
        CointNet.both(r, TradeChatSendPacket.class, TradeChatSendPacket::encode, TradeChatSendPacket::decode, TradeChatSendPacket::handle);
        CointNet.both(r, TradeChatPacket.class, TradeChatPacket::encode, TradeChatPacket::decode, TradeChatPacket::handle);
        CointNet.both(r, WalletRequestPacket.class, WalletRequestPacket::encode, WalletRequestPacket::decode, WalletRequestPacket::handle);
        CointNet.both(r, WalletTransferPacket.class, WalletTransferPacket::encode, WalletTransferPacket::decode, WalletTransferPacket::handle);
        CointNet.both(r, WalletStatePacket.class, WalletStatePacket::encode, WalletStatePacket::decode, WalletStatePacket::handle);
        CointNet.both(r, WalletBalancePacket.class, WalletBalancePacket::encode, WalletBalancePacket::decode, WalletBalancePacket::handle);
        CointNet.both(r, WalletResultPacket.class, WalletResultPacket::encode, WalletResultPacket::decode, WalletResultPacket::handle);
    }

    /* ---------------------------------------------------------------- wallet */

    public static void walletState(ServerPlayer player, long balance,
                                   java.util.List<com.coint.ui.client.ClientWallet.Entry> rows,
                                   boolean available) {
        PacketDistributor.sendToPlayer(player, new WalletStatePacket(balance, rows, available));
    }

    public static void walletBalance(ServerPlayer player, long balance) {
        PacketDistributor.sendToPlayer(player, new WalletBalancePacket(balance));
    }

    public static void walletResult(ServerPlayer player, int code) {
        PacketDistributor.sendToPlayer(player, new WalletResultPacket(code));
    }

    public static final class WalletRequestPacket implements CointPayload {
        public WalletRequestPacket() {}

        static void encode(WalletRequestPacket m, RegistryFriendlyByteBuf buf) { }
        static WalletRequestPacket decode(RegistryFriendlyByteBuf buf) { return new WalletRequestPacket(); }

        static void handle(WalletRequestPacket m, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) com.coint.ui.data.Wallet.request(player);
            ctx.setPacketHandled(true);
        }
    }

    public static final class WalletTransferPacket implements CointPayload {
        private final String target;
        private final long units;

        public WalletTransferPacket(String target, long units) {
            this.target = target;
            this.units = units;
        }

        static void encode(WalletTransferPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.target == null ? "" : m.target, 32);
            buf.writeVarLong(m.units);
        }

        static WalletTransferPacket decode(RegistryFriendlyByteBuf buf) {
            return new WalletTransferPacket(buf.readUtf(32), buf.readVarLong());
        }

        static void handle(WalletTransferPacket m, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) com.coint.ui.data.Wallet.transfer(player, m.target, m.units);
            ctx.setPacketHandled(true);
        }
    }

    public static final class WalletStatePacket implements CointPayload {
        private final long balance;
        private final java.util.List<com.coint.ui.client.ClientWallet.Entry> rows;
        private final boolean available;

        public WalletStatePacket(long balance,
                                 java.util.List<com.coint.ui.client.ClientWallet.Entry> rows,
                                 boolean available) {
            this.balance = balance;
            this.rows = rows;
            this.available = available;
        }

        static void encode(WalletStatePacket m, RegistryFriendlyByteBuf buf) {
            buf.writeLong(m.balance);
            buf.writeBoolean(m.available);
            int size = m.rows == null ? 0 : Math.min(m.rows.size(), com.coint.ui.data.Wallet.HISTORY_LIMIT);
            buf.writeVarInt(size);
            for (int i = 0; i < size; i++) {
                com.coint.ui.client.ClientWallet.Entry row = m.rows.get(i);
                buf.writeLong(row.time());
                buf.writeUtf(row.type() == null ? "" : row.type(), 16);
                buf.writeUtf(row.direction() == null ? "" : row.direction(), 8);
                buf.writeUtf(row.counterparty() == null ? "" : row.counterparty(), 32);
                buf.writeVarLong(row.amount());
                buf.writeUtf(row.reason() == null ? "" : row.reason(), 64);
            }
        }

        static WalletStatePacket decode(RegistryFriendlyByteBuf buf) {
            long balance = buf.readLong();
            boolean available = buf.readBoolean();
            int size = Math.min(buf.readVarInt(), com.coint.ui.data.Wallet.HISTORY_LIMIT);
            java.util.List<com.coint.ui.client.ClientWallet.Entry> rows = new java.util.ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                rows.add(new com.coint.ui.client.ClientWallet.Entry(
                        buf.readLong(), buf.readUtf(16), buf.readUtf(8),
                        buf.readUtf(32), buf.readVarLong(), buf.readUtf(64)));
            }
            return new WalletStatePacket(balance, rows, available);
        }

        static void handle(WalletStatePacket m, PacketContext ctx) {
            if (!ctx.getDirection().getReceptionSide().isClient()) {
                ctx.setPacketHandled(true);
                return;
            }
            com.coint.ui.client.ClientWallet.setState(m.balance, m.rows, m.available);
            ctx.setPacketHandled(true);
        }
    }

    public static final class WalletBalancePacket implements CointPayload {
        private final long balance;

        public WalletBalancePacket(long balance) { this.balance = balance; }

        static void encode(WalletBalancePacket m, RegistryFriendlyByteBuf buf) { buf.writeLong(m.balance); }
        static WalletBalancePacket decode(RegistryFriendlyByteBuf buf) { return new WalletBalancePacket(buf.readLong()); }

        static void handle(WalletBalancePacket m, PacketContext ctx) {
            if (!ctx.getDirection().getReceptionSide().isClient()) {
                ctx.setPacketHandled(true);
                return;
            }
            com.coint.ui.client.ClientWallet.setBalance(m.balance);
            ctx.setPacketHandled(true);
        }
    }

    public static final class WalletResultPacket implements CointPayload {
        private final int code;

        public WalletResultPacket(int code) { this.code = code; }

        static void encode(WalletResultPacket m, RegistryFriendlyByteBuf buf) { buf.writeVarInt(m.code); }
        static WalletResultPacket decode(RegistryFriendlyByteBuf buf) { return new WalletResultPacket(buf.readVarInt()); }

        static void handle(WalletResultPacket m, PacketContext ctx) {
            if (!ctx.getDirection().getReceptionSide().isClient()) {
                ctx.setPacketHandled(true);
                return;
            }
            com.coint.ui.client.ClientWallet.result(m.code);
            ctx.setPacketHandled(true);
        }
    }

    /* ---------------------------------------------------------- trade window */

    public static void tradeOpen(ServerPlayer player, String opponent) {
        PacketDistributor.sendToPlayer(player, new TradeOpenPacket(opponent));
    }

    public static void tradeClosed(ServerPlayer player, String reason, boolean success) {
        PacketDistributor.sendToPlayer(player, new TradeClosedPacket(reason, success));
    }

    public static void tradeState(ServerPlayer player, String me, String opponent,
                                  ItemStack[] mine, ItemStack[] theirs,
                                  boolean myConfirm, boolean theirConfirm, int countdown,
                                  long myCoins, long theirCoins,
                                  long myRev, int[] mySlots, int[] myCounts) {
        PacketDistributor.sendToPlayer(player, new TradeStatePacket(me, opponent, mine, theirs, myConfirm, theirConfirm,
                        countdown, myCoins, theirCoins, myRev, mySlots, myCounts));
    }

    /**
     * Client-only packets are registered for both directions by Forge. A malicious client can
     * send one to the server; without this guard the handler would load client classes there.
     */
    private static boolean clientbound(PacketContext ctx) {
        if (ctx.getDirection().getReceptionSide().isClient()) return true;
        ctx.setPacketHandled(true);
        return false;
    }

    public static final class TradeOfferPacket implements CointPayload {
        private final int[] slots;
        private final int[] counts;
        private final long coins;
        /** opaque client revision; echoed back so the client can trust the server's clamp */
        private final long rev;

        public TradeOfferPacket(int[] slots, int[] counts, long coins, long rev) {
            this.slots = slots;
            this.counts = counts;
            this.coins = coins;
            this.rev = rev;
        }

        static void encode(TradeOfferPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(m.slots.length);
            for (int i = 0; i < m.slots.length; i++) {
                buf.writeByte(m.slots[i]);
                buf.writeVarInt(m.counts != null && i < m.counts.length ? m.counts[i] : 1);
            }
            buf.writeVarLong(m.coins);
            buf.writeVarLong(m.rev);
        }

        static TradeOfferPacket decode(RegistryFriendlyByteBuf buf) {
            int n = buf.readVarInt();
            // never trust a length from the wire: a huge n would allocate before any read fails
            if (n < 0 || n > com.coint.ui.data.TradeSessions.OFFER_SLOTS) {
                throw new IllegalArgumentException("bad trade offer size: " + n);
            }
            int[] slots = new int[n];
            int[] counts = new int[n];
            for (int i = 0; i < n; i++) {
                slots[i] = buf.readByte();
                counts[i] = buf.readVarInt();
            }
            return new TradeOfferPacket(slots, counts, buf.readVarLong(), buf.readVarLong());
        }

        static void handle(TradeOfferPacket m, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                com.coint.ui.data.TradeSessions.offer(player, m.slots, m.counts, m.coins, m.rev);
            }
            ctx.setPacketHandled(true);
        }
    }

    public static final class TradeConfirmPacket implements CointPayload {
        public TradeConfirmPacket() {}

        static void encode(TradeConfirmPacket m, RegistryFriendlyByteBuf buf) { }

        static TradeConfirmPacket decode(RegistryFriendlyByteBuf buf) { return new TradeConfirmPacket(); }

        static void handle(TradeConfirmPacket m, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) com.coint.ui.data.TradeSessions.confirm(player);
            ctx.setPacketHandled(true);
        }
    }

    public static final class TradeCancelPacket implements CointPayload {
        public TradeCancelPacket() {}

        static void encode(TradeCancelPacket m, RegistryFriendlyByteBuf buf) { }

        static TradeCancelPacket decode(RegistryFriendlyByteBuf buf) { return new TradeCancelPacket(); }

        static void handle(TradeCancelPacket m, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) com.coint.ui.data.TradeSessions.cancel(player);
            ctx.setPacketHandled(true);
        }
    }

    public static final class TradeOpenPacket implements CointPayload {
        private final String opponent;

        public TradeOpenPacket(String opponent) { this.opponent = opponent; }

        static void encode(TradeOpenPacket m, RegistryFriendlyByteBuf buf) { buf.writeUtf(m.opponent, 64); }

        static TradeOpenPacket decode(RegistryFriendlyByteBuf buf) {
            return new TradeOpenPacket(buf.readUtf(64));
        }

        static void handle(TradeOpenPacket m, PacketContext ctx) {
            if (!ctx.getDirection().getReceptionSide().isClient()) {
                ctx.setPacketHandled(true);
                return;
            }
            com.coint.ui.client.ClientTradeScreen.open(m.opponent);
            ctx.setPacketHandled(true);
        }
    }

    public static final class TradeStatePacket implements CointPayload {
        private final String me, opponent;
        private final ItemStack[] mine, theirs;
        private final boolean myConfirm, theirConfirm;
        private final int countdown;
        private final long myCoins, theirCoins;
        /** acknowledged offer revision plus the server's own view of my offer (ids + counts) */
        private final long myRev;
        private final int[] mySlots, myCounts;

        public TradeStatePacket(String me, String opponent, ItemStack[] mine, ItemStack[] theirs,
                                boolean myConfirm, boolean theirConfirm, int countdown,
                                long myCoins, long theirCoins,
                                long myRev, int[] mySlots, int[] myCounts) {
            this.me = me;
            this.opponent = opponent;
            this.mine = mine;
            this.theirs = theirs;
            this.myConfirm = myConfirm;
            this.theirConfirm = theirConfirm;
            this.countdown = countdown;
            this.myCoins = myCoins;
            this.theirCoins = theirCoins;
            this.myRev = myRev;
            this.mySlots = mySlots;
            this.myCounts = myCounts;
        }

        static void encode(TradeStatePacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.opponent, 64);
            for (ItemStack stack : m.mine) ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
            for (ItemStack stack : m.theirs) ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
            buf.writeBoolean(m.myConfirm);
            buf.writeBoolean(m.theirConfirm);
            buf.writeVarInt(m.countdown);
            buf.writeVarLong(m.myCoins);
            buf.writeVarLong(m.theirCoins);
            buf.writeVarLong(m.myRev);
            for (int i = 0; i < com.coint.ui.data.TradeSessions.OFFER_SLOTS; i++) {
                buf.writeByte(m.mySlots != null && i < m.mySlots.length ? m.mySlots[i] : -1);
                buf.writeVarInt(m.myCounts != null && i < m.myCounts.length ? m.myCounts[i] : 1);
            }
        }

        static TradeStatePacket decode(RegistryFriendlyByteBuf buf) {
            String opponent = buf.readUtf(64);
            ItemStack[] mine = new ItemStack[com.coint.ui.data.TradeSessions.OFFER_SLOTS];
            ItemStack[] theirs = new ItemStack[com.coint.ui.data.TradeSessions.OFFER_SLOTS];
            for (int i = 0; i < mine.length; i++) mine[i] = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            for (int i = 0; i < theirs.length; i++) theirs[i] = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            boolean myConfirm = buf.readBoolean();
            boolean theirConfirm = buf.readBoolean();
            int countdown = buf.readVarInt();
            long myCoins = buf.readVarLong();
            long theirCoins = buf.readVarLong();
            long myRev = buf.readVarLong();
            int[] mySlots = new int[com.coint.ui.data.TradeSessions.OFFER_SLOTS];
            int[] myCounts = new int[com.coint.ui.data.TradeSessions.OFFER_SLOTS];
            for (int i = 0; i < mySlots.length; i++) {
                mySlots[i] = buf.readByte();
                myCounts[i] = buf.readVarInt();
            }
            return new TradeStatePacket("", opponent, mine, theirs, myConfirm, theirConfirm,
                    countdown, myCoins, theirCoins, myRev, mySlots, myCounts);
        }

        static void handle(TradeStatePacket m, PacketContext ctx) {
            if (!ctx.getDirection().getReceptionSide().isClient()) {
                ctx.setPacketHandled(true);
                return;
            }
            com.coint.ui.client.ClientTradeScreen.update(m.opponent, m.mine, m.theirs,
                    m.myConfirm, m.theirConfirm, m.countdown, m.myCoins, m.theirCoins,
                    m.myRev, m.mySlots, m.myCounts);
            ctx.setPacketHandled(true);
        }
    }

    public static final class TradeClosedPacket implements CointPayload {
        private final String reason;
        private final boolean success;

        public TradeClosedPacket(String reason, boolean success) {
            this.reason = reason;
            this.success = success;
        }

        static void encode(TradeClosedPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.reason, 128);
            buf.writeBoolean(m.success);
        }

        static TradeClosedPacket decode(RegistryFriendlyByteBuf buf) {
            return new TradeClosedPacket(buf.readUtf(128), buf.readBoolean());
        }

        static void handle(TradeClosedPacket m, PacketContext ctx) {
            if (!ctx.getDirection().getReceptionSide().isClient()) {
                ctx.setPacketHandled(true);
                return;
            }
            com.coint.ui.client.ClientTradeScreen.closed(m.reason, m.success);
            ctx.setPacketHandled(true);
        }
    }

    public static void tradeChat(ServerPlayer player, String name, String text) {
        PacketDistributor.sendToPlayer(player, new TradeChatPacket(name, text));
    }

    public static final class TradeChatSendPacket implements CointPayload {
        private final String text;

        public TradeChatSendPacket(String text) { this.text = text; }

        static void encode(TradeChatSendPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.text, 256);
        }

        static TradeChatSendPacket decode(RegistryFriendlyByteBuf buf) {
            return new TradeChatSendPacket(buf.readUtf(256));
        }

        static void handle(TradeChatSendPacket m, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) com.coint.ui.data.TradeSessions.chat(player, m.text);
            ctx.setPacketHandled(true);
        }
    }

    public static final class TradeChatPacket implements CointPayload {
        private final String name;
        private final String text;

        public TradeChatPacket(String name, String text) {
            this.name = name;
            this.text = text;
        }

        static void encode(TradeChatPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.name == null ? "" : m.name, 64);
            buf.writeUtf(m.text, 256);
        }

        static TradeChatPacket decode(RegistryFriendlyByteBuf buf) {
            return new TradeChatPacket(buf.readUtf(64), buf.readUtf(256));
        }

        static void handle(TradeChatPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.ClientTradeChat.add(m.name, m.text);
            ctx.setPacketHandled(true);
        }
    }

    /** C2S: claim every available reward that fits into the inventory. */
    public static final class ClaimAllPacket implements CointPayload {
        public ClaimAllPacket() {}

        static void encode(ClaimAllPacket m, RegistryFriendlyByteBuf buf) { }

        static ClaimAllPacket decode(RegistryFriendlyByteBuf buf) { return new ClaimAllPacket(); }

        static void handle(ClaimAllPacket m, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) claimAll(player);
            ctx.setPacketHandled(true);
        }
    }

    private static void claimAll(ServerPlayer player) {
        int claimed = 0;
        boolean full = false;
        boolean economyDown = false;

        outer:
        for (int tier = 1; tier <= BpRewards.MAX_TIER; tier++) {
            for (boolean premium : new boolean[]{false, true}) {
                if (premium && !BpData.isPremium(player)) continue;
                if (BpData.getLevel(player) < tier) continue;
                if (BpData.isClaimed(player, tier, premium)) continue;

                BpReward reward = rewardFor(tier, premium);
                if (reward.isEmpty()) continue;

                // Money needs no inventory space: pay it straight into the wallet.
                if (reward.isGluons()) {
                    if (creditGluons(player, tier, premium, reward.units())) {
                        BpData.setClaimed(player, tier, premium);
                        claimed++;
                    } else {
                        economyDown = true;
                    }
                    continue;
                }

                ItemStack stack = reward.stack();
                String cosmeticId = com.coint.ui.integration.CosmeticGrants.available()
                        ? com.coint.ui.integration.CosmeticGrants.cosmeticIdOf(stack) : null;
                if (cosmeticId != null) {
                    com.coint.ui.integration.CosmeticGrants.unlock(player, cosmeticId, "Боевой пропуск");
                    BpData.setClaimed(player, tier, premium);
                    claimed++;
                    continue;
                }
                if (!hasRoom(player, stack)) {
                    full = true;
                    break outer;
                }
                player.getInventory().add(stack);
                BpData.setClaimed(player, tier, premium);
                claimed++;
            }
        }

        if (claimed > 0) {
            player.playSound(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
            sync(player);
            notify(player, "Забрано наград: " + claimed);
        }
        if (full) denyClaim(player);
        if (economyDown) notify(player, "Экономика недоступна — денежные награды остались в пропуске");
    }

    /** Reward for one tier, using the chest pool when configured. */
    private static BpReward rewardFor(int tier, boolean premium) {
        if (com.coint.ui.data.RewardPools.isConfigured()) {
            return premium ? com.coint.ui.data.RewardPools.premium(tier)
                    : com.coint.ui.data.RewardPools.free(tier);
        }
        net.minecraft.world.item.Item item = premium ? BpRewards.premium(tier) : BpRewards.free(tier);
        return BpReward.item(new ItemStack(item, BpRewards.count(tier)));
    }

    /** Public read-only view of one tier's reward (used by the admin command). */
    public static BpReward rewardOf(int tier, boolean premium) {
        return rewardFor(tier, premium);
    }

    /**
     * Pays a money reward into the wallet. Returns {@code false} when the economy is not loaded -
     * the caller must then leave the tier claimable instead of marking it as taken.
     */
    private static boolean creditGluons(ServerPlayer player, int tier, boolean premium, long units) {
        String reason = "Боевой пропуск: " + tier + " ур." + (premium ? " (premium)" : " (free)");
        boolean ok = com.coint.ui.integration.EconomyBridge.credit(player.getUUID(), units, reason);
        // Refresh the wallet chip and the history row right away, the player is still in the pass.
        if (ok) com.coint.ui.data.Wallet.sendState(player);
        return ok;
    }

    /** Outcome of one tier grant, shared by the menu claim and the admin command. */
    public enum AwardResult {
        /** Reward delivered (inventory, wallet or cosmetics) and the tier is now marked claimed. */
        OK,
        /** Tier was already claimed; only {@code force} can grant it again. */
        ALREADY_CLAIMED,
        /** The configured pool has no reward in that slot. */
        NO_REWARD,
        /** Inventory is full - nothing was granted and the tier stays claimable. */
        NO_ROOM,
        /** Money reward, but the economy mod is not loaded - nothing was granted. */
        NO_ECONOMY,
        /** Tier outside the configured pass length. */
        OUT_OF_RANGE
    }

    /**
     * Grants one tier reward exactly like a normal claim: cosmetics are unlocked, items go to the
     * inventory, money is credited to the wallet, the tier is marked claimed, the pickup sound
     * plays and the client is re-synced.
     *
     * <p>Nothing is marked claimed when the delivery failed, so a support grant can simply be
     * repeated after the player clears inventory space (or the economy comes back).</p>
     *
     * @param force grant even when the tier is already marked as claimed (support compensation)
     */
    public static AwardResult grantTier(ServerPlayer player, int tier, boolean premium, boolean force) {
        int max = com.coint.ui.data.RewardPools.isConfigured()
                ? com.coint.ui.data.RewardPools.maxTier() : BpRewards.MAX_TIER;
        if (tier < 1 || tier > Math.min(BpRewards.MAX_TIER, max)) return AwardResult.OUT_OF_RANGE;
        if (!force && BpData.isClaimed(player, tier, premium)) return AwardResult.ALREADY_CLAIMED;

        BpReward reward = rewardFor(tier, premium);
        if (reward.isEmpty()) return AwardResult.NO_REWARD;

        if (reward.isGluons()) {
            if (!creditGluons(player, tier, premium, reward.units())) return AwardResult.NO_ECONOMY;
            player.sendSystemMessage(net.minecraft.network.chat.Component
                    .literal("[COINT] Начислено на кошелёк: " + BpReward.money(reward.units()))
                    .withStyle(net.minecraft.ChatFormatting.GREEN));
            BpData.setClaimed(player, tier, premium);
            player.playSound(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
            sync(player);
            return AwardResult.OK;
        }

        ItemStack item = reward.stack();
        String cosmeticId = com.coint.ui.integration.CosmeticGrants.available()
                ? com.coint.ui.integration.CosmeticGrants.cosmeticIdOf(item) : null;
        if (cosmeticId != null) {
            com.coint.ui.integration.CosmeticGrants.unlock(player, cosmeticId, "Выдача (админ)");
            player.sendSystemMessage(net.minecraft.network.chat.Component
                    .literal("[COINT] Косметика разблокирована: " + cosmeticId)
                    .withStyle(net.minecraft.ChatFormatting.GOLD));
        } else if (!hasRoom(player, item)) {
            denyClaim(player);
            return AwardResult.NO_ROOM;
        } else {
            player.getInventory().add(item);
        }

        BpData.setClaimed(player, tier, premium);
        player.playSound(net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.0F);
        sync(player);
        return AwardResult.OK;
    }

    /** Display name of the reward for one tier (used by admin output). */
    public static String rewardName(int tier, boolean premium) {
        return rewardFor(tier, premium).display();
    }

    /* ------------------------------------------------------------- trading */

    public static void tradeSent(ServerPlayer player, String target, int seconds) {
        PacketDistributor.sendToPlayer(player, new TradeSentPacket(target, seconds));
    }

    public static void tradeIncoming(ServerPlayer player, String from) {
        PacketDistributor.sendToPlayer(player, new TradeIncomingPacket(from));
    }

    public static void tradeResult(ServerPlayer player, String text, boolean ok) {
        PacketDistributor.sendToPlayer(player, new TradeResultPacket(text, ok));
    }

    public static void sendOnline(ServerPlayer player, java.util.List<String> names) {
        PacketDistributor.sendToPlayer(player, new OnlinePlayersPacket(names));
    }

    public static final class TradeRequestPacket implements CointPayload {
        private final String target;

        public TradeRequestPacket(String target) { this.target = target; }

        static void encode(TradeRequestPacket m, RegistryFriendlyByteBuf buf) { buf.writeUtf(m.target, 64); }

        static TradeRequestPacket decode(RegistryFriendlyByteBuf buf) {
            return new TradeRequestPacket(buf.readUtf(64));
        }

        static void handle(TradeRequestPacket m, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) com.coint.ui.data.TradeRequests.request(player, m.target);
            ctx.setPacketHandled(true);
        }
    }

    public static final class TradeAnswerPacket implements CointPayload {
        private final String from;
        private final boolean accept;

        public TradeAnswerPacket(String from, boolean accept) {
            this.from = from;
            this.accept = accept;
        }

        static void encode(TradeAnswerPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.from, 64);
            buf.writeBoolean(m.accept);
        }

        static TradeAnswerPacket decode(RegistryFriendlyByteBuf buf) {
            return new TradeAnswerPacket(buf.readUtf(64), buf.readBoolean());
        }

        static void handle(TradeAnswerPacket m, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) com.coint.ui.data.TradeRequests.answer(player, m.from, m.accept);
            ctx.setPacketHandled(true);
        }
    }

    public static final class TradeSentPacket implements CointPayload {
        private final String target;
        private final int seconds;

        public TradeSentPacket(String target, int seconds) {
            this.target = target;
            this.seconds = seconds;
        }

        static void encode(TradeSentPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.target, 64);
            buf.writeVarInt(m.seconds);
        }

        static TradeSentPacket decode(RegistryFriendlyByteBuf buf) {
            return new TradeSentPacket(buf.readUtf(64), buf.readVarInt());
        }

        static void handle(TradeSentPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.ClientTrade.sent(m.target, m.seconds);
            ctx.setPacketHandled(true);
        }
    }

    public static final class TradeIncomingPacket implements CointPayload {
        private final String from;

        public TradeIncomingPacket(String from) { this.from = from; }

        static void encode(TradeIncomingPacket m, RegistryFriendlyByteBuf buf) { buf.writeUtf(m.from, 64); }

        static TradeIncomingPacket decode(RegistryFriendlyByteBuf buf) {
            return new TradeIncomingPacket(buf.readUtf(64));
        }

        static void handle(TradeIncomingPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.ClientTrade.incoming(m.from);
            com.coint.ui.client.UiSounds.notice();
            ctx.setPacketHandled(true);
        }
    }

    public static final class TradeResultPacket implements CointPayload {
        private final String text;
        private final boolean ok;

        public TradeResultPacket(String text, boolean ok) {
            this.text = text;
            this.ok = ok;
        }

        static void encode(TradeResultPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.text, 128);
            buf.writeBoolean(m.ok);
        }

        static TradeResultPacket decode(RegistryFriendlyByteBuf buf) {
            return new TradeResultPacket(buf.readUtf(128), buf.readBoolean());
        }

        static void handle(TradeResultPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.ClientTrade.result(m.text, m.ok);
            ctx.setPacketHandled(true);
        }
    }

    public static final class OnlinePlayersPacket implements CointPayload {
        private final java.util.List<String> names;

        public OnlinePlayersPacket(java.util.List<String> names) { this.names = names; }

        static void encode(OnlinePlayersPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(m.names.size());
            for (String n : m.names) buf.writeUtf(n, 32);
        }

        static OnlinePlayersPacket decode(RegistryFriendlyByteBuf buf) {
            int n = buf.readVarInt();
            // a client can send any registered packet; never allocate a client-supplied size
            if (n < 0 || n > 1024) throw new IllegalArgumentException("bad online list: " + n);
            java.util.List<String> out = new java.util.ArrayList<>(n);
            for (int i = 0; i < n; i++) out.add(buf.readUtf(32));
            return new OnlinePlayersPacket(out);
        }

        static void handle(OnlinePlayersPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.ClientTrade.setOnline(m.names);
            ctx.setPacketHandled(true);
        }
    }

    /** S2C: a tier was just unlocked — show the dedicated achievement popup. */
    public static void achievement(ServerPlayer player, String id, int tier) {
        PacketDistributor.sendToPlayer(player, new AchievementUnlockedPacket(id, tier));
    }

    public static final class AchievementUnlockedPacket implements CointPayload {
        private final String id;
        private final int tier;

        public AchievementUnlockedPacket(String id, int tier) {
            this.id = id;
            this.tier = tier;
        }

        static void encode(AchievementUnlockedPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.id);
            buf.writeByte(m.tier);
        }

        static AchievementUnlockedPacket decode(RegistryFriendlyByteBuf buf) {
            return new AchievementUnlockedPacket(buf.readUtf(), buf.readByte());
        }

        static void handle(AchievementUnlockedPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.HudToasts.push(com.coint.ui.client.AchievementToast.DURATION,
                    () -> {
                        com.coint.ui.client.UiSounds.achievement();
                        com.coint.ui.client.AchievementToast.show(m.id, m.tier);
                    });
            ctx.setPacketHandled(true);
        }
    }

    /** S2C: lifetime achievement counters. */
    public static void sendAchievements(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new AchievementsPacket(com.coint.ui.data.Achievements.snapshot(player)));
    }

    public static final class AchievementsPacket implements CointPayload {
        private final java.util.List<com.coint.ui.data.Achievements.Entry> entries;

        public AchievementsPacket(java.util.List<com.coint.ui.data.Achievements.Entry> entries) {
            this.entries = entries;
        }

        static void encode(AchievementsPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(m.entries.size());
            for (com.coint.ui.data.Achievements.Entry e : m.entries) {
                buf.writeUtf(e.id());
                buf.writeVarInt(e.value());
                buf.writeByte(e.tier());
            }
        }

        static AchievementsPacket decode(RegistryFriendlyByteBuf buf) {
            int n = buf.readVarInt();
            if (n < 0 || n > 256) throw new IllegalArgumentException("bad achievements: " + n);
            java.util.List<com.coint.ui.data.Achievements.Entry> out = new java.util.ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                out.add(new com.coint.ui.data.Achievements.Entry(buf.readUtf(64), buf.readVarInt(),
                        buf.readByte()));
            }
            return new AchievementsPacket(out);
        }

        static void handle(AchievementsPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.ClientAchievements.update(m.entries);
            ctx.setPacketHandled(true);
        }
    }

    /** S2C: profile statistics straight from the vanilla scoreboard counters. */
    public static void sendStats(ServerPlayer player) {
        var stats = player.getStats();
        int kills = stats.getValue(net.minecraft.stats.Stats.CUSTOM.get(
                net.minecraft.stats.Stats.PLAYER_KILLS));
        int deaths = stats.getValue(net.minecraft.stats.Stats.CUSTOM.get(
                net.minecraft.stats.Stats.DEATHS));
        int play = stats.getValue(net.minecraft.stats.Stats.CUSTOM.get(
                net.minecraft.stats.Stats.PLAY_TIME));
        PacketDistributor.sendToPlayer(player, new StatsPacket(kills, deaths, play, com.coint.ui.data.BpData.getFirstJoin(player)));
    }

    public static final class StatsPacket implements CointPayload {
        private final int kills, deaths, playTicks;
        private final long firstJoin;

        public StatsPacket(int kills, int deaths, int playTicks, long firstJoin) {
            this.kills = kills;
            this.deaths = deaths;
            this.playTicks = playTicks;
            this.firstJoin = firstJoin;
        }

        static void encode(StatsPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(m.kills);
            buf.writeVarInt(m.deaths);
            buf.writeVarInt(m.playTicks);
            buf.writeLong(m.firstJoin);
        }

        static StatsPacket decode(RegistryFriendlyByteBuf buf) {
            return new StatsPacket(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readLong());
        }

        static void handle(StatsPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.ClientStats.update(m.kills, m.deaths, m.playTicks, m.firstJoin);
            ctx.setPacketHandled(true);
        }
    }

    /** S2C: the claim was refused because the inventory is full. */
    public static void denyClaim(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new ClaimDeniedPacket());
    }

    public static final class ClaimDeniedPacket implements CointPayload {
        public ClaimDeniedPacket() {}

        static void encode(ClaimDeniedPacket m, RegistryFriendlyByteBuf buf) { }

        static ClaimDeniedPacket decode(RegistryFriendlyByteBuf buf) { return new ClaimDeniedPacket(); }

        static void handle(ClaimDeniedPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.ClientPopups.fireClaimDenied();
            ctx.setPacketHandled(true);
        }
    }

    /** S2C: free-form admin notification shown in the left zone. */
    public static void notify(ServerPlayer player, String text) {
        if (player == null || text == null || text.isBlank()) return;
        PacketDistributor.sendToPlayer(player, new NotificationPacket(text, 0));
    }

    /** Achievement unlocked: same card, but with the achievement chime. */
    public static void notifyAchievement(ServerPlayer player, String text) {
        if (player == null || text == null || text.isBlank()) return;
        PacketDistributor.sendToPlayer(player, new NotificationPacket(text, 1));
    }

    /** Same notification to everyone online. */
    public static void notifyAll(String text) {
        if (text == null || text.isBlank()) return;
        PacketDistributor.sendToAllPlayers(new NotificationPacket(text, 0));
    }

    public static final class NotificationPacket implements CointPayload {
        private final String text;
        private final int sound;   // 0 = notice chime, 1 = achievement chime

        public NotificationPacket(String text, int sound) {
            this.text = text;
            this.sound = sound;
        }

        static void encode(NotificationPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.text, 512);
            buf.writeByte(m.sound);
        }

        static NotificationPacket decode(RegistryFriendlyByteBuf buf) {
            return new NotificationPacket(buf.readUtf(512), buf.readByte());
        }

        static void handle(NotificationPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.NotificationToast.show(m.text, m.sound);
            ctx.setPacketHandled(true);
        }
    }

    /** Ask the client to open the COINT menu. */
    public static void openUi(net.minecraft.server.level.ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new OpenUiPacket());
    }

    /** S2C: open the ModernUI menu on the client. */
    public static final class OpenUiPacket implements CointPayload {
        public OpenUiPacket() {}

        static void encode(OpenUiPacket m, RegistryFriendlyByteBuf buf) { }
        static OpenUiPacket decode(RegistryFriendlyByteBuf buf) { return new OpenUiPacket(); }

        static void handle(OpenUiPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.mui.MuiDashboard.open();
            ctx.setPacketHandled(true);
        }
    }

    // ---- C2S: ask the server to open the cosmetics menu --------------------
    /**
     * The cosmetics menu is server driven: its open packet carries the per-player access lists,
     * so the client cannot fake which cosmetics it may equip.
     */
    public static final class OpenCosmeticsPacket implements CointPayload {
        public OpenCosmeticsPacket() {}

        static void encode(OpenCosmeticsPacket m, RegistryFriendlyByteBuf buf) {}

        static OpenCosmeticsPacket decode(RegistryFriendlyByteBuf buf) {
            return new OpenCosmeticsPacket();
        }

        static void handle(OpenCosmeticsPacket m, PacketContext ctx) {
            // C2S packet: it is handled on the server, so no clientbound guard here.
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                com.coint.ui.integration.CosmeticMenuLink.open(player);
            }
            ctx.setPacketHandled(true);
        }
    }

    /** S2C: one quest just completed — the client shows a toast and plays the chime. */
    public static void questDone(ServerPlayer player, com.coint.ui.data.Quests.Done done) {
        PacketDistributor.sendToPlayer(player, new QuestDonePacket(done.metric(), done.xp(), done.weekly()));
    }

    public static final class QuestDonePacket implements CointPayload {
        private final String metric;
        private final int xp;
        private final boolean weekly;

        public QuestDonePacket(String metric, int xp, boolean weekly) {
            this.metric = metric;
            this.xp = xp;
            this.weekly = weekly;
        }

        static void encode(QuestDonePacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.metric);
            buf.writeVarInt(m.xp);
            buf.writeBoolean(m.weekly);
        }

        static QuestDonePacket decode(RegistryFriendlyByteBuf buf) {
            return new QuestDonePacket(buf.readUtf(), buf.readVarInt(), buf.readBoolean());
        }

        static void handle(QuestDonePacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.HudToasts.push(com.coint.ui.client.QuestToast.DURATION,
                    () -> {
                        com.coint.ui.client.UiSounds.questComplete();
                        com.coint.ui.client.QuestToast.show(m.metric, m.xp);
                    });
            com.coint.ui.client.UiSounds.questComplete();
            com.coint.ui.client.ClientQuestEvents.fire(m.metric, m.xp, m.weekly);
            ctx.setPacketHandled(true);
        }
    }

    /** S2C: daily / weekly quest snapshot. */
    public static void sendQuests(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, QuestSyncPacket.of(com.coint.ui.data.Quests.snapshot(player)));
    }

    public static final class QuestSyncPacket implements CointPayload {
        private final String day, week;
        private final int dailySeconds, weeklySeconds;
        private final java.util.List<com.coint.ui.data.Quests.Entry> daily, weekly;

        private QuestSyncPacket(String day, String week, int dailySeconds, int weeklySeconds,
                                java.util.List<com.coint.ui.data.Quests.Entry> daily,
                                java.util.List<com.coint.ui.data.Quests.Entry> weekly) {
            this.day = day; this.week = week;
            this.dailySeconds = dailySeconds; this.weeklySeconds = weeklySeconds;
            this.daily = daily; this.weekly = weekly;
        }

        static QuestSyncPacket of(com.coint.ui.data.Quests.Snapshot snap) {
            return new QuestSyncPacket(snap.day(), snap.week(), snap.dailySeconds(),
                    snap.weeklySeconds(), snap.daily(), snap.weekly());
        }

        static void encode(QuestSyncPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.day);
            buf.writeUtf(m.week);
            buf.writeVarInt(m.dailySeconds);
            buf.writeVarInt(m.weeklySeconds);
            writeEntries(buf, m.daily);
            writeEntries(buf, m.weekly);
        }

        private static void writeEntries(RegistryFriendlyByteBuf buf,
                                         java.util.List<com.coint.ui.data.Quests.Entry> list) {
            buf.writeVarInt(list.size());
            for (com.coint.ui.data.Quests.Entry e : list) {
                buf.writeUtf(e.id());
                buf.writeUtf(e.metric());
                buf.writeVarInt(e.target());
                buf.writeVarInt(e.progress());
                buf.writeBoolean(e.done());
            }
        }

        private static java.util.List<com.coint.ui.data.Quests.Entry> readEntries(RegistryFriendlyByteBuf buf) {
            int n = buf.readVarInt();
            if (n < 0 || n > 256) throw new IllegalArgumentException("bad quest list: " + n);
            java.util.List<com.coint.ui.data.Quests.Entry> out = new java.util.ArrayList<>(n);
            for (int i = 0; i < n; i++) {
                out.add(new com.coint.ui.data.Quests.Entry(buf.readUtf(64), buf.readUtf(64),
                        buf.readVarInt(), buf.readVarInt(), buf.readBoolean()));
            }
            return out;
        }

        static QuestSyncPacket decode(RegistryFriendlyByteBuf buf) {
            String day = buf.readUtf();
            String week = buf.readUtf();
            int d = buf.readVarInt();
            int w = buf.readVarInt();
            java.util.List<com.coint.ui.data.Quests.Entry> daily = readEntries(buf);
            java.util.List<com.coint.ui.data.Quests.Entry> weekly = readEntries(buf);
            return new QuestSyncPacket(day, week, d, w, daily, weekly);
        }

        static void handle(QuestSyncPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.client.ClientQuests.update(m.day, m.week, m.dailySeconds,
                    m.weeklySeconds, m.daily, m.weekly);
            ctx.setPacketHandled(true);
        }
    }

    /** Push the current chest-defined reward pools to one player. */
    public static void sendRewards(net.minecraft.server.level.ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new RewardsPacket());
    }

    /** Push the reward pools to everyone (after /cointbp create_*). */
    public static void broadcastRewards() {
        PacketDistributor.sendToAllPlayers(new RewardsPacket());
    }

    /** Event kinds sent to the client for sounds / popups. */
    public static final int FX_LEVEL_UP = 0;
    public static final int FX_PREMIUM = 1;
    public static final int FX_QUEST = 2;

    public static void fx(net.minecraft.server.level.ServerPlayer player, int kind) {
        PacketDistributor.sendToPlayer(player, new FxPacket(kind));
    }

    /** S2C: play a sound and/or show a popup on the client. */
    public static final class FxPacket implements CointPayload {
        private final int kind;

        public FxPacket(int kind) { this.kind = kind; }

        static void encode(FxPacket m, RegistryFriendlyByteBuf buf) { buf.writeInt(m.kind); }
        static FxPacket decode(RegistryFriendlyByteBuf buf) { return new FxPacket(buf.readInt()); }

        static void handle(FxPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            if (m.kind == FX_LEVEL_UP) {
                com.coint.ui.client.UiSounds.levelUp();
            } else if (m.kind == FX_PREMIUM) {
                com.coint.ui.client.HudToasts.push(com.coint.ui.client.PremiumToast.DURATION,
                        () -> {
                            com.coint.ui.client.UiSounds.premiumActivated();
                            com.coint.ui.client.PremiumToast.show();
                        });
            } else if (m.kind == FX_QUEST) {
                com.coint.ui.client.UiSounds.questComplete();
            }
            ctx.setPacketHandled(true);
        }
    }

    public static void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new SyncPacket(BpData.getLevel(player), BpData.getXp(player),
                        BpData.isPremium(player),
                        BpData.getClaimedTiers(player, false),
                        BpData.getClaimedTiers(player, true)));
    }

    // ---- S2C: full progress snapshot --------------------------------------
    public static final class SyncPacket implements CointPayload {
        private final int level, xp;
        private final boolean premium;
        private final int[] claimedFree, claimedPrem;

        public SyncPacket(int level, int xp, boolean premium,
                          int[] claimedFree, int[] claimedPrem) {
            this.level = level; this.xp = xp; this.premium = premium;
            this.claimedFree = claimedFree; this.claimedPrem = claimedPrem;
        }

        static void encode(SyncPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeInt(m.level); buf.writeInt(m.xp);
            buf.writeBoolean(m.premium);
            writeTiers(buf, m.claimedFree);
            writeTiers(buf, m.claimedPrem);
        }

        private static void writeTiers(RegistryFriendlyByteBuf buf, int[] tiers) {
            int[] src = tiers == null ? new int[0] : tiers;
            buf.writeVarInt(src.length);
            for (int tier : src) buf.writeVarInt(tier);
        }

        private static int[] readTiers(RegistryFriendlyByteBuf buf) {
            int n = buf.readVarInt();
            if (n < 0 || n > BpRewards.MAX_TIER) {
                throw new IllegalArgumentException("bad claimed tier count: " + n);
            }
            int[] out = new int[n];
            for (int i = 0; i < n; i++) out[i] = buf.readVarInt();
            return out;
        }

        static SyncPacket decode(RegistryFriendlyByteBuf buf) {
            return new SyncPacket(buf.readInt(), buf.readInt(), buf.readBoolean(),
                    readTiers(buf), readTiers(buf));
        }

        static void handle(SyncPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            ClientBpCache.update(m.level, m.xp, m.premium, m.claimedFree, m.claimedPrem);
            ctx.setPacketHandled(true);
        }
    }

    // ---- S2C: reward pools (from chests) -----------------------------------
    public static final class RewardsPacket implements CointPayload {
        // 144 entries each; null = empty slot. Serialised as SNBT strings (keeps NBT).
        private boolean configured;
        private final String[] free = new String[com.coint.ui.data.RewardPools.SIZE];
        private final String[] prem = new String[com.coint.ui.data.RewardPools.SIZE];

        /** Builds the packet from the current server-side pools. */
        public RewardsPacket() {
            this.configured = com.coint.ui.data.RewardPools.isConfigured();
            for (int i = 1; i <= com.coint.ui.data.RewardPools.SIZE; i++) {
                free[i - 1] = snbt(com.coint.ui.data.RewardPools.free(i));
                prem[i - 1] = snbt(com.coint.ui.data.RewardPools.premium(i));
            }
        }

        private RewardsPacket(boolean configured) { this.configured = configured; }

        private static String snbt(com.coint.ui.data.BpReward reward) {
            return reward == null ? null : reward.snbt();
        }

        static void encode(RewardsPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeBoolean(m.configured);
            for (int i = 0; i < m.free.length; i++) put(buf, m.free[i]);
            for (int i = 0; i < m.prem.length; i++) put(buf, m.prem[i]);
        }

        private static void put(RegistryFriendlyByteBuf buf, String s) {
            buf.writeBoolean(s != null);
            if (s != null) buf.writeUtf(s);
        }

        private static String get(RegistryFriendlyByteBuf buf) {
            return buf.readBoolean() ? buf.readUtf() : null;
        }

        static RewardsPacket decode(RegistryFriendlyByteBuf buf) {
            boolean cfg = buf.readBoolean();
            RewardsPacket m = new RewardsPacket(cfg);
            for (int i = 0; i < m.free.length; i++) m.free[i] = get(buf);
            for (int i = 0; i < m.prem.length; i++) m.prem[i] = get(buf);
            return m;
        }

        static void handle(RewardsPacket m, PacketContext ctx) {
            if (!clientbound(ctx)) return;
            com.coint.ui.data.BpReward[] f = new com.coint.ui.data.BpReward[m.free.length];
            com.coint.ui.data.BpReward[] p = new com.coint.ui.data.BpReward[m.prem.length];
            for (int i = 0; i < f.length; i++) {
                f[i] = com.coint.ui.data.BpReward.parse(m.free[i]);
                p[i] = com.coint.ui.data.BpReward.parse(m.prem[i]);
            }
            com.coint.ui.client.ClientRewards.update(f, p, m.configured);
            ctx.setPacketHandled(true);
        }
    }

    /**
     * Whether the main inventory can take the whole stack. Checked before adding anything:
     * {@code Inventory.add} may insert part of a stack and still report failure.
     */
    private static boolean hasRoom(ServerPlayer player, ItemStack stack) {
        net.minecraft.world.entity.player.Inventory inv = player.getInventory();
        int remaining = stack.getCount();
        int max = Math.max(1, stack.getMaxStackSize());
        for (int i = 0; i < 36; i++) {
            ItemStack slot = inv.getItem(i);
            if (slot.isEmpty()) {
                remaining -= max;
            } else if (ItemStack.isSameItemSameComponents(slot, stack)) {
                remaining -= Math.max(0, slot.getMaxStackSize() - slot.getCount());
            }
            if (remaining <= 0) return true;
        }
        return false;
    }

    // ---- C2S: claim a tier reward -----------------------------------------
    public static final class ClaimPacket implements CointPayload {
        private final int tier;
        private final boolean premium;

        public ClaimPacket(int tier, boolean premium) {
            this.tier = tier; this.premium = premium;
        }

        static void encode(ClaimPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeInt(m.tier); buf.writeBoolean(m.premium);
        }

        static ClaimPacket decode(RegistryFriendlyByteBuf buf) {
            return new ClaimPacket(buf.readInt(), buf.readBoolean());
        }

        static void handle(ClaimPacket m, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                int tier = Math.max(1, Math.min(BpRewards.MAX_TIER, m.tier));
                // Premium rewards require the premium pass, and the level must be reached.
                if ((!m.premium || BpData.isPremium(player)) && BpData.getLevel(player) >= tier) {
                    // Full inventory / already claimed / empty slot are handled inside;
                    // a denied claim leaves the card claimable.
                    grantTier(player, tier, m.premium, false);
                }
            }
            ctx.setPacketHandled(true);
        }
    }
}
