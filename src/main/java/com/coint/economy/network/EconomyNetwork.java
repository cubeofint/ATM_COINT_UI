package com.coint.economy.network;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import com.coint.ui.network.CointNet;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import com.coint.economy.CointEconomyMod;
import com.coint.economy.client.ClientEconomyCache;
import com.coint.economy.economy.EconomyManager;
import com.coint.economy.economy.EconomySnapshot;
import com.coint.economy.economy.GluonStore;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Forge network channel for the economy mod.
 *
 * <p>Same rules as the other COINT mods: the client never decides anything — every
 * dashboard/action packet is generated server-side after permission checks, and admin
 * screens are opened by the server, not by the client.</p>
 *
 * <ul>
 *   <li>id 0 — S2C local balance</li>
 *   <li>id 1 — S2C open the admin dashboard</li>
 *   <li>id 2 — S2C full dashboard snapshot</li>
 *   <li>id 3 — C2S request a fresh snapshot (permission 2)</li>
 * </ul>
 */
public final class EconomyNetwork {
    private static final String PROTOCOL = com.coint.ui.network.CointNet.PROTOCOL;

    private EconomyNetwork() {}

    public static void register(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
        net.neoforged.neoforge.network.registration.PayloadRegistrar r = event.registrar(PROTOCOL);
        CointNet.both(r, SyncBalancePacket.class, SyncBalancePacket::encode, SyncBalancePacket::decode, SyncBalancePacket::handle);
        CointNet.both(r, OpenDashboardPacket.class, OpenDashboardPacket::encode, OpenDashboardPacket::decode, OpenDashboardPacket::handle);
        CointNet.both(r, EconomySnapshotPacket.class, EconomySnapshotPacket::encode, EconomySnapshotPacket::decode, EconomySnapshotPacket::handle);
        CointNet.both(r, RequestSnapshotPacket.class, RequestSnapshotPacket::encode, RequestSnapshotPacket::decode, RequestSnapshotPacket::handle);
        CointNet.both(r, com.coint.economy.trade.S2COpenTerminalPacket.class, com.coint.economy.trade.S2COpenTerminalPacket::encode, com.coint.economy.trade.S2COpenTerminalPacket::new, com.coint.economy.trade.S2COpenTerminalPacket::handle);
        CointNet.both(r, com.coint.economy.trade.TerminalBuyPacket.class, com.coint.economy.trade.TerminalBuyPacket::encode, com.coint.economy.trade.TerminalBuyPacket::decode, com.coint.economy.trade.TerminalBuyPacket::handle);
        CointNet.both(r, com.coint.economy.trade.TerminalOfferPacket.class, com.coint.economy.trade.TerminalOfferPacket::encode, com.coint.economy.trade.TerminalOfferPacket::decode, com.coint.economy.trade.TerminalOfferPacket::handle);
        CointNet.both(r, com.coint.economy.trade.TerminalPickPacket.class, com.coint.economy.trade.TerminalPickPacket::encode, com.coint.economy.trade.TerminalPickPacket::decode, com.coint.economy.trade.TerminalPickPacket::handle);
        CointNet.both(r, com.coint.economy.trade.S2CPickerPacket.class, com.coint.economy.trade.S2CPickerPacket::encode, com.coint.economy.trade.S2CPickerPacket::new, com.coint.economy.trade.S2CPickerPacket::handle);
        CointNet.both(r, com.coint.economy.trade.S2CSaleNotificationPacket.class, com.coint.economy.trade.S2CSaleNotificationPacket::encode, com.coint.economy.trade.S2CSaleNotificationPacket::new, com.coint.economy.trade.S2CSaleNotificationPacket::handle);
        CointNet.both(r, com.coint.economy.trade.S2CBuySoundPacket.class, com.coint.economy.trade.S2CBuySoundPacket::encode, com.coint.economy.trade.S2CBuySoundPacket::new, com.coint.economy.trade.S2CBuySoundPacket::handle);
        CointNet.both(r, com.coint.economy.trade.TerminalAdminRemovePacket.class, com.coint.economy.trade.TerminalAdminRemovePacket::encode, com.coint.economy.trade.TerminalAdminRemovePacket::decode, com.coint.economy.trade.TerminalAdminRemovePacket::handle);
        CointNet.both(r, com.coint.economy.trade.S2CNoticePacket.class, com.coint.economy.trade.S2CNoticePacket::encode, com.coint.economy.trade.S2CNoticePacket::new, com.coint.economy.trade.S2CNoticePacket::handle);
        CointNet.both(r, com.coint.economy.trade.S2CPurchasePopupPacket.class, com.coint.economy.trade.S2CPurchasePopupPacket::encode, com.coint.economy.trade.S2CPurchasePopupPacket::new, com.coint.economy.trade.S2CPurchasePopupPacket::handle);
        CointNet.both(r, com.coint.economy.trade.TerminalBuyOrderPacket.class, com.coint.economy.trade.TerminalBuyOrderPacket::encode, com.coint.economy.trade.TerminalBuyOrderPacket::decode, com.coint.economy.trade.TerminalBuyOrderPacket::handle);
        CointNet.both(r, com.coint.economy.trade.TerminalSellPacket.class, com.coint.economy.trade.TerminalSellPacket::encode, com.coint.economy.trade.TerminalSellPacket::decode, com.coint.economy.trade.TerminalSellPacket::handle);
    }

    /** Pushes the current gluon balance of one player to their client. */
    public static void syncBalance(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new SyncBalancePacket(GluonStore.balanceOf(player.getUUID())));
    }

    /** Sends the whole dashboard aggregate to one client. */
    public static void pushSnapshot(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) return;
        PacketDistributor.sendToPlayer(player, new EconomySnapshotPacket(EconomyManager.build(server)));
    }

    /** Snapshot first, then the open packet — the client screen never renders empty data. */
    public static void openDashboard(ServerPlayer player) {
        pushSnapshot(player);
        PacketDistributor.sendToPlayer(player, new OpenDashboardPacket());
    }

    // ---- S2C: current balance -------------------------------------------------
    public static final class SyncBalancePacket implements CointPayload {
        private final long balance;

        public SyncBalancePacket(long balance) { this.balance = balance; }

        static void encode(SyncBalancePacket m, RegistryFriendlyByteBuf buf) { buf.writeLong(m.balance); }
        static SyncBalancePacket decode(RegistryFriendlyByteBuf buf) { return new SyncBalancePacket(buf.readLong()); }

        static void handle(SyncBalancePacket m, PacketContext ctx) {
            ClientEconomyCache.update(m.balance);
            ctx.setPacketHandled(true);
        }
    }

    // ---- S2C: open the admin dashboard ----------------------------------------
    public static final class OpenDashboardPacket implements CointPayload {
        public OpenDashboardPacket() {}

        static void encode(OpenDashboardPacket m, RegistryFriendlyByteBuf buf) { }
        static OpenDashboardPacket decode(RegistryFriendlyByteBuf buf) { return new OpenDashboardPacket(); }

        static void handle(OpenDashboardPacket m, PacketContext ctx) {
            com.coint.economy.client.mui.EconomyDashboard.open();
            ctx.setPacketHandled(true);
        }
    }

    // ---- S2C: full dashboard snapshot -----------------------------------------
    public static final class EconomySnapshotPacket implements CointPayload {
        private final EconomySnapshot snapshot;

        public EconomySnapshotPacket(EconomySnapshot snapshot) { this.snapshot = snapshot; }

        static void encode(EconomySnapshotPacket m, RegistryFriendlyByteBuf buf) {
            EconomySnapshot s = m.snapshot;
            buf.writeLong(s.moneySupply());
            buf.writeLong(s.circulating());
            buf.writeLong(s.volume24h());
            buf.writeLong(s.minted24h());
            buf.writeLong(s.burned24h());
            buf.writeLong(s.transferred24h());
            buf.writeVarInt(s.accounts());
            buf.writeVarInt(s.ledgerSize());
            buf.writeLong(s.generatedAt());
            buf.writeDouble(s.supplyTrend());
            buf.writeDouble(s.circulatingTrend());
            buf.writeDouble(s.volumeTrend());
            buf.writeDouble(s.playersTrend());
            buf.writeVarInt(s.priceCount());
            buf.writeUtf(s.priceSource(), 16);

            long[] chart = s.chart();
            buf.writeVarInt(chart.length);
            for (long v : chart) buf.writeLong(v);

            buf.writeVarInt(s.top().size());
            for (EconomySnapshot.TopPlayer p : s.top()) {
                buf.writeUtf(p.name(), 32);
                buf.writeLong(p.balance());
                buf.writeDouble(p.share());
            }

            buf.writeVarInt(s.transactions().size());
            for (EconomySnapshot.Transaction t : s.transactions()) {
                buf.writeUtf(t.type(), 16);
                buf.writeUtf(t.from(), 32);
                buf.writeUtf(t.to(), 32);
                buf.writeLong(t.amount());
                buf.writeUtf(t.reason(), 128);
                buf.writeLong(t.time());
            }

            buf.writeVarInt(s.prices().size());
            for (EconomySnapshot.PriceRow p : s.prices()) {
                buf.writeUtf(p.itemId(), 160);
                buf.writeLong(p.price());
                buf.writeUtf(p.source(), 16);
                buf.writeUtf(p.recipe(), 200);
            }
        }

        static EconomySnapshotPacket decode(RegistryFriendlyByteBuf buf) {
            long supply = buf.readLong();
            long circulating = buf.readLong();
            long volume = buf.readLong();
            long minted = buf.readLong();
            long burned = buf.readLong();
            long transferred = buf.readLong();
            int accounts = buf.readVarInt();
            int ledgerSize = buf.readVarInt();
            long generatedAt = buf.readLong();
            double supplyTrend = buf.readDouble();
            double circulatingTrend = buf.readDouble();
            double volumeTrend = buf.readDouble();
            double playersTrend = buf.readDouble();
            int priceCount = buf.readVarInt();
            String priceSource = buf.readUtf(16);

            int chartLen = Math.min(buf.readVarInt(), EconomySnapshot.CHART_POINTS);
            long[] chart = new long[chartLen];
            for (int i = 0; i < chartLen; i++) chart[i] = buf.readLong();

            int topLen = Math.min(buf.readVarInt(), 256);
            List<EconomySnapshot.TopPlayer> top = new ArrayList<>(topLen);
            for (int i = 0; i < topLen; i++) {
                top.add(new EconomySnapshot.TopPlayer(buf.readUtf(32), buf.readLong(), buf.readDouble()));
            }

            int txLen = Math.min(buf.readVarInt(), 256);
            List<EconomySnapshot.Transaction> tx = new ArrayList<>(txLen);
            for (int i = 0; i < txLen; i++) {
                tx.add(new EconomySnapshot.Transaction(buf.readUtf(16), buf.readUtf(32),
                        buf.readUtf(32), buf.readLong(), buf.readUtf(128), buf.readLong()));
            }

            int priceLen = Math.min(buf.readVarInt(), 512);
            List<EconomySnapshot.PriceRow> prices = new ArrayList<>(priceLen);
            for (int i = 0; i < priceLen; i++) {
                prices.add(new EconomySnapshot.PriceRow(buf.readUtf(160), buf.readLong(),
                        buf.readUtf(16), buf.readUtf(200)));
            }

            return new EconomySnapshotPacket(new EconomySnapshot(supply, circulating, volume,
                    minted, burned, transferred, accounts, ledgerSize, generatedAt,
                    supplyTrend, circulatingTrend, volumeTrend, playersTrend,
                    priceCount, priceSource,
                    chart, top, tx, prices));
        }

        static void handle(EconomySnapshotPacket m, PacketContext ctx) {
            ClientEconomyCache.setSnapshot(m.snapshot);
            com.coint.economy.client.mui.EconomyFragment.onSnapshotUpdated();
            ctx.setPacketHandled(true);
        }
    }

    // ---- C2S: request a fresh snapshot ----------------------------------------
    public static final class RequestSnapshotPacket implements CointPayload {
        public RequestSnapshotPacket() {}

        static void encode(RequestSnapshotPacket m, RegistryFriendlyByteBuf buf) { }
        static RequestSnapshotPacket decode(RegistryFriendlyByteBuf buf) { return new RequestSnapshotPacket(); }

        static void handle(RequestSnapshotPacket m, PacketContext ctx) {
            PacketContext c = ctx;
            ServerPlayer player = c.getSender();
            if (player == null) {
                c.setPacketHandled(true);
                return;
            }
            if (!player.hasPermissions(2)) {
                c.setPacketHandled(true);
                return;
            }
            pushSnapshot(player);
            c.setPacketHandled(true);
        }
    }

    /** Client helper for the dashboard "Refresh" button. */
    public static void requestSnapshot() {
        try {
            PacketDistributor.sendToServer(new RequestSnapshotPacket());
        } catch (Throwable t) {
            CointEconomyMod.LOGGER.warn("[ECO] cannot request snapshot: {}", t.toString());
        }
    }
}
