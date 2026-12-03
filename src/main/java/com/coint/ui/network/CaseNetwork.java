package com.coint.ui.network;

import com.coint.ui.cases.CaseCatalog;
import com.coint.ui.cases.CaseInventory;
import com.coint.ui.cases.CaseService;
import com.coint.ui.client.ClientCases;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.List;

/**
 * Network channel for virtual cases: catalog sync, owned counts, open/claim requests and the reel
 * result. Rewritten for NeoForge payloads; the GTO version used Forge's {@code SimpleChannel}.
 */
public final class CaseNetwork {

    private CaseNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar(CointNet.PROTOCOL);
        CointNet.both(r, CaseListPacket.class, CaseListPacket::encode, CaseListPacket::decode,
                CaseListPacket::handle);
        CointNet.both(r, OpenCasePacket.class, OpenCasePacket::encode, OpenCasePacket::decode,
                OpenCasePacket::handle);
        CointNet.both(r, CaseResultPacket.class, CaseResultPacket::encode,
                CaseResultPacket::decode, CaseResultPacket::handle);
        CointNet.both(r, CaseErrorPacket.class, CaseErrorPacket::encode,
                CaseErrorPacket::decode, CaseErrorPacket::handle);
        CointNet.both(r, ClaimCasePacket.class, ClaimCasePacket::encode,
                ClaimCasePacket::decode, ClaimCasePacket::handle);
        CointNet.both(r, CaseClaimedPacket.class, CaseClaimedPacket::encode,
                CaseClaimedPacket::decode, CaseClaimedPacket::handle);
        CointNet.both(r, CaseCatalogPacket.class, CaseCatalogPacket::encode,
                CaseCatalogPacket::decode, CaseCatalogPacket::handle);
    }

    /* --------------------------------------------------------------- sending */

    public static void syncCatalog(ServerPlayer player) {
        if (player == null) return;
        CointNet.sendToPlayer(player, new CaseCatalogPacket(CaseCatalog.toJson()));
    }

    public static void sync(ServerPlayer player) {
        if (player == null) return;
        List<Entry> entries = new ArrayList<>();
        for (var def : CaseCatalog.all()) {
            entries.add(new Entry(def.id, CaseInventory.count(player, def.id)));
        }
        CointNet.sendToPlayer(player, new CaseListPacket(entries));
    }

    public static void result(ServerPlayer player, String caseId, ItemStack reward,
                              int index, List<ItemStack> reel, int remaining) {
        if (player == null) return;
        CointNet.sendToPlayer(player, new CaseResultPacket(caseId, reward, index, reel, remaining));
    }

    public static void error(ServerPlayer player, String message) {
        if (player == null) return;
        CointNet.sendToPlayer(player, new CaseErrorPacket(
                message == null ? "Неизвестная ошибка." : message));
    }

    public static void claimed(ServerPlayer player, String caseId) {
        if (player == null) return;
        CointNet.sendToPlayer(player, new CaseClaimedPacket(caseId));
    }

    public static void open(String caseId) {
        PacketDistributor.sendToServer(new OpenCasePacket(caseId));
    }

    public static void claim(String caseId) {
        PacketDistributor.sendToServer(new ClaimCasePacket(caseId));
    }

    public record Entry(String id, int count) {
    }

    /* -------------------------------------------------------------- payloads */

    public static final class CaseCatalogPacket implements CointPayload {
        private final String json;

        public CaseCatalogPacket(String json) {
            this.json = json == null ? "" : json;
        }

        static void encode(CaseCatalogPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.json, 32767);
        }

        static CaseCatalogPacket decode(RegistryFriendlyByteBuf buf) {
            return new CaseCatalogPacket(buf.readUtf(32767));
        }

        static void handle(CaseCatalogPacket m, PacketContext ctx) {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ctx.enqueueWork(() -> CaseCatalog.applyJson(m.json));
            }
            ctx.setPacketHandled(true);
        }
    }

    public static final class CaseListPacket implements CointPayload {
        private final List<Entry> entries;

        public CaseListPacket(List<Entry> entries) {
            this.entries = entries == null ? List.of() : List.copyOf(entries);
        }

        static void encode(CaseListPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(m.entries.size());
            for (Entry entry : m.entries) {
                buf.writeUtf(entry.id(), 64);
                buf.writeVarInt(Math.max(0, entry.count()));
            }
        }

        static CaseListPacket decode(RegistryFriendlyByteBuf buf) {
            int size = Math.min(buf.readVarInt(), 256);
            List<Entry> entries = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                entries.add(new Entry(buf.readUtf(64), buf.readVarInt()));
            }
            return new CaseListPacket(entries);
        }

        static void handle(CaseListPacket m, PacketContext ctx) {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ctx.enqueueWork(() -> {
                    List<ClientCases.Entry> entries = new ArrayList<>(m.entries.size());
                    for (Entry entry : m.entries) {
                        entries.add(new ClientCases.Entry(entry.id(), entry.count()));
                    }
                    ClientCases.apply(entries);
                });
            }
            ctx.setPacketHandled(true);
        }
    }

    public static final class OpenCasePacket implements CointPayload {
        private final String caseId;

        public OpenCasePacket(String caseId) {
            this.caseId = caseId == null ? "" : caseId;
        }

        static void encode(OpenCasePacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.caseId, 64);
        }

        static OpenCasePacket decode(RegistryFriendlyByteBuf buf) {
            return new OpenCasePacket(buf.readUtf(64));
        }

        static void handle(OpenCasePacket m, PacketContext ctx) {
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null) return;
                if (!com.coint.economy.trade.PacketGuard.allow(player, "case-open", 350L)) return;
                CaseService.open(player, m.caseId);
            });
            ctx.setPacketHandled(true);
        }
    }

    public static final class CaseResultPacket implements CointPayload {
        private final String caseId;
        private final ItemStack reward;
        private final int index;
        private final List<ItemStack> reel;
        private final int remaining;

        public CaseResultPacket(String caseId, ItemStack reward, int index,
                                List<ItemStack> reel, int remaining) {
            this.caseId = caseId == null ? "" : caseId;
            this.reward = reward == null ? ItemStack.EMPTY : reward.copy();
            this.index = Math.max(0, index);
            this.reel = reel == null ? List.of() : List.copyOf(reel);
            this.remaining = Math.max(0, remaining);
        }

        static void encode(CaseResultPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.caseId, 64);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, m.reward);
            buf.writeVarInt(m.index);
            buf.writeVarInt(m.reel.size());
            for (ItemStack stack : m.reel) {
                ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
            }
            buf.writeVarInt(m.remaining);
        }

        static CaseResultPacket decode(RegistryFriendlyByteBuf buf) {
            String caseId = buf.readUtf(64);
            ItemStack reward = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
            int index = buf.readVarInt();
            int size = Math.min(buf.readVarInt(), 256);
            List<ItemStack> reel = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                reel.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
            }
            return new CaseResultPacket(caseId, reward, index, reel, buf.readVarInt());
        }

        static void handle(CaseResultPacket m, PacketContext ctx) {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ctx.enqueueWork(() -> ClientCases.applyResult(new ClientCases.Result(
                        m.caseId, m.reward, m.index, m.reel, m.remaining)));
            }
            ctx.setPacketHandled(true);
        }
    }

    public static final class CaseErrorPacket implements CointPayload {
        private final String message;

        public CaseErrorPacket(String message) {
            this.message = message == null ? "Неизвестная ошибка." : message;
        }

        static void encode(CaseErrorPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.message, 256);
        }

        static CaseErrorPacket decode(RegistryFriendlyByteBuf buf) {
            return new CaseErrorPacket(buf.readUtf(256));
        }

        static void handle(CaseErrorPacket m, PacketContext ctx) {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ctx.enqueueWork(() -> {
                    ClientCases.applyError(m.message);
                    if (net.minecraft.client.Minecraft.getInstance().screen == null) {
                        com.coint.ui.client.NotificationToast.show(m.message);
                    }
                });
            }
            ctx.setPacketHandled(true);
        }
    }

    public static final class ClaimCasePacket implements CointPayload {
        private final String caseId;

        public ClaimCasePacket(String caseId) {
            this.caseId = caseId == null ? "" : caseId;
        }

        static void encode(ClaimCasePacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.caseId, 64);
        }

        static ClaimCasePacket decode(RegistryFriendlyByteBuf buf) {
            return new ClaimCasePacket(buf.readUtf(64));
        }

        static void handle(ClaimCasePacket m, PacketContext ctx) {
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null) return;
                if (!com.coint.economy.trade.PacketGuard.allow(player, "case-claim", 200L)) return;
                CaseService.claim(player, m.caseId);
            });
            ctx.setPacketHandled(true);
        }
    }

    public static final class CaseClaimedPacket implements CointPayload {
        private final String caseId;

        public CaseClaimedPacket(String caseId) {
            this.caseId = caseId == null ? "" : caseId;
        }

        static void encode(CaseClaimedPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.caseId, 64);
        }

        static CaseClaimedPacket decode(RegistryFriendlyByteBuf buf) {
            return new CaseClaimedPacket(buf.readUtf(64));
        }

        static void handle(CaseClaimedPacket m, PacketContext ctx) {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ctx.enqueueWork(() -> ClientCases.applyClaimed(m.caseId));
            }
            ctx.setPacketHandled(true);
        }
    }
}
