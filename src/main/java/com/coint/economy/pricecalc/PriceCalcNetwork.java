package com.coint.economy.pricecalc;

import com.coint.ui.network.CointNet;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Network layer of the price calculator: public minimum prices, admin access and P-key requests.
 *
 * <p>The calculator itself runs on the server ({@link PriceCalcService}); the client only sends
 * an item id and renders the reply. That keeps the recipe tree authoritative and avoids shipping
 * the whole recipe index to every client.</p>
 */
public final class PriceCalcNetwork {

    private PriceCalcNetwork() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar(CointNet.PROTOCOL);
        CointNet.both(r, PublicPricesPacket.class, PublicPricesPacket::encode,
                PublicPricesPacket::decode, PublicPricesPacket::handle);
        CointNet.both(r, SetPublicPricePacket.class, SetPublicPricePacket::encode,
                SetPublicPricePacket::decode, SetPublicPricePacket::handle);
        CointNet.both(r, PriceCalcAccessPacket.class, PriceCalcAccessPacket::encode,
                PriceCalcAccessPacket::decode, PriceCalcAccessPacket::handle);
        CointNet.both(r, PriceCalcCommandPacket.class, PriceCalcCommandPacket::encode,
                PriceCalcCommandPacket::decode, PriceCalcCommandPacket::handle);
        CointNet.both(r, PriceCalcRequestPacket.class, PriceCalcRequestPacket::encode,
                PriceCalcRequestPacket::decode, PriceCalcRequestPacket::handle);
        CointNet.both(r, PriceCalcChoicePacket.class, PriceCalcChoicePacket::encode,
                PriceCalcChoicePacket::decode, PriceCalcChoicePacket::handle);
        CointNet.both(r, PriceCalcResultPacket.class, PriceCalcResultPacket::encode,
                PriceCalcResultPacket::decode, PriceCalcResultPacket::handle);
    }

    /* --------------------------------------------------------------- sending */

    public static void syncPublicPrices(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new PublicPricesPacket(PublicPricesStorage.snapshot()));
    }

    public static void broadcastPublicPrices() {
        PacketDistributor.sendToAllPlayers(new PublicPricesPacket(PublicPricesStorage.snapshot()));
    }

    public static void sendAccess(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new PriceCalcAccessPacket(player.hasPermissions(2)));
    }

    public static void sendCommand(ServerPlayer player, int action) {
        PacketDistributor.sendToPlayer(player, new PriceCalcCommandPacket(action));
    }

    public static void sendResult(ServerPlayer player, PriceCalcResultPacket packet) {
        PacketDistributor.sendToPlayer(player, packet);
    }

    public static void sendRequest(String itemId) {
        PacketDistributor.sendToServer(new PriceCalcRequestPacket(itemId));
    }

    public static void sendChoice(String itemId, String recipeId) {
        PacketDistributor.sendToServer(new PriceCalcChoicePacket(itemId, recipeId));
    }

    public static void sendPublicPrice(String itemId, long units) {
        PacketDistributor.sendToServer(new SetPublicPricePacket(itemId, units));
    }

    /* --------------------------------------------------------------- payloads */

    /** S2C: full public minimum price map (units). */
    public static final class PublicPricesPacket implements CointPayload {
        private final Map<String, Long> prices;

        public PublicPricesPacket(Map<String, Long> prices) {
            this.prices = prices == null ? Map.of() : prices;
        }

        static void encode(PublicPricesPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(m.prices.size());
            for (Map.Entry<String, Long> e : m.prices.entrySet()) {
                buf.writeUtf(e.getKey(), 256);
                buf.writeLong(e.getValue());
            }
        }

        static PublicPricesPacket decode(RegistryFriendlyByteBuf buf) {
            int size = buf.readVarInt();
            Map<String, Long> map = new LinkedHashMap<>();
            for (int i = 0; i < size; i++) {
                map.put(buf.readUtf(256), buf.readLong());
            }
            return new PublicPricesPacket(map);
        }

        static void handle(PublicPricesPacket m, PacketContext ctx) {
            PublicPrices.apply(m.prices);
            if (ctx.getDirection().getReceptionSide().isClient()) {
                com.coint.economy.pricecalc.client.PriceCalcClient.onPublicPrices();
            }
            ctx.setPacketHandled(true);
        }
    }

    /** C2S: an admin set/removed a public minimum price. */
    public static final class SetPublicPricePacket implements CointPayload {
        private final String itemId;
        private final long units;

        public SetPublicPricePacket(String itemId, long units) {
            this.itemId = itemId == null ? "" : itemId;
            this.units = units;
        }

        static void encode(SetPublicPricePacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.itemId, 256);
            buf.writeLong(m.units);
        }

        static SetPublicPricePacket decode(RegistryFriendlyByteBuf buf) {
            return new SetPublicPricePacket(buf.readUtf(256), buf.readLong());
        }

        static void handle(SetPublicPricePacket m, PacketContext ctx) {
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null || !player.hasPermissions(2)) return;
                if (m.units <= 0L) {
                    PublicPricesStorage.remove(m.itemId);
                } else {
                    PublicPricesStorage.set(m.itemId, m.units);
                }
                PriceCalcNetwork.broadcastPublicPrices();
                player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
                        "[PriceCalc] Минималка сохранена: " + m.itemId + " = "
                                + com.coint.economy.economy.GluonMath.formatPlain(m.units) + " G")
                        .withStyle(net.minecraft.ChatFormatting.GOLD));
            });
            ctx.setPacketHandled(true);
        }
    }

    /** S2C: whether the player may open calculator UI (OP2). */
    public static final class PriceCalcAccessPacket implements CointPayload {
        private final boolean allowed;

        public PriceCalcAccessPacket(boolean allowed) {
            this.allowed = allowed;
        }

        static void encode(PriceCalcAccessPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeBoolean(m.allowed);
        }

        static PriceCalcAccessPacket decode(RegistryFriendlyByteBuf buf) {
            return new PriceCalcAccessPacket(buf.readBoolean());
        }

        static void handle(PriceCalcAccessPacket m, PacketContext ctx) {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                com.coint.economy.pricecalc.client.PriceCalcClientEvents.setAccessAllowed(m.allowed);
            }
            ctx.setPacketHandled(true);
        }
    }

    /** S2C: small client-side command, e.g. toggle the tooltip layer. */
    public static final class PriceCalcCommandPacket implements CointPayload {
        public static final int TOGGLE_TOOLTIP = 0;
        public static final int ENABLE_TOOLTIP = 1;
        public static final int DISABLE_TOOLTIP = 2;

        private final int action;

        public PriceCalcCommandPacket(int action) {
            this.action = action;
        }

        static void encode(PriceCalcCommandPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(m.action);
        }

        static PriceCalcCommandPacket decode(RegistryFriendlyByteBuf buf) {
            return new PriceCalcCommandPacket(buf.readVarInt());
        }

        static void handle(PriceCalcCommandPacket m, PacketContext ctx) {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ctx.enqueueWork(() -> com.coint.economy.pricecalc.client.PriceCalcClientEvents
                        .onCommand(m.action));
            }
            ctx.setPacketHandled(true);
        }
    }

    /** C2S: "P" on an item. */
    public static final class PriceCalcRequestPacket implements CointPayload {
        private final String itemId;

        public PriceCalcRequestPacket(String itemId) {
            this.itemId = itemId == null ? "" : itemId;
        }

        static void encode(PriceCalcRequestPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.itemId, 256);
        }

        static PriceCalcRequestPacket decode(RegistryFriendlyByteBuf buf) {
            return new PriceCalcRequestPacket(buf.readUtf(256));
        }

        static void handle(PriceCalcRequestPacket m, PacketContext ctx) {
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null) return;
                PriceCalcService.request(player, m.itemId);
            });
            ctx.setPacketHandled(true);
        }
    }

    /** C2S: the player picked a recipe in the picker. */
    public static final class PriceCalcChoicePacket implements CointPayload {
        private final String itemId;
        private final String recipeId;

        public PriceCalcChoicePacket(String itemId, String recipeId) {
            this.itemId = itemId == null ? "" : itemId;
            this.recipeId = recipeId == null ? "" : recipeId;
        }

        static void encode(PriceCalcChoicePacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.itemId, 256);
            buf.writeUtf(m.recipeId, 256);
        }

        static PriceCalcChoicePacket decode(RegistryFriendlyByteBuf buf) {
            return new PriceCalcChoicePacket(buf.readUtf(256), buf.readUtf(256));
        }

        static void handle(PriceCalcChoicePacket m, PacketContext ctx) {
            ctx.enqueueWork(() -> {
                ServerPlayer player = ctx.getSender();
                if (player == null) return;
                PriceCalcService.choose(player, m.itemId, m.recipeId);
            });
            ctx.setPacketHandled(true);
        }
    }

    /** S2C: calculation result (or a list of recipes to choose from). */
    public static final class PriceCalcResultPacket implements CointPayload {
        public static final int SUCCESS = 0;
        public static final int MISSING_BASE = 1;
        public static final int CHOICE = 2;
        public static final int CYCLE = 3;
        public static final int DEPTH_LIMIT = 4;
        public static final int INVALID_RECIPE = 5;
        public static final int UNSUPPORTED = 6;

        private final String itemId;
        private final int status;
        private final long units;
        private final String detail;
        private final List<PriceCalcResolver.Choice> choices;

        public PriceCalcResultPacket(String itemId, int status, long units, String detail,
                                     List<PriceCalcResolver.Choice> choices) {
            this.itemId = itemId == null ? "" : itemId;
            this.status = status;
            this.units = units;
            this.detail = detail == null ? "" : detail;
            this.choices = choices == null ? List.of() : choices;
        }

        static void encode(PriceCalcResultPacket m, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(m.itemId, 256);
            buf.writeVarInt(m.status);
            buf.writeLong(m.units);
            buf.writeUtf(m.detail, 512);
            buf.writeVarInt(m.choices.size());
            for (PriceCalcResolver.Choice choice : m.choices) {
                buf.writeUtf(choice.recipeId(), 256);
                buf.writeUtf(choice.summary(), 512);
                buf.writeVarInt(choice.outputCount());
            }
        }

        static PriceCalcResultPacket decode(RegistryFriendlyByteBuf buf) {
            String itemId = buf.readUtf(256);
            int status = buf.readVarInt();
            long units = buf.readLong();
            String detail = buf.readUtf(512);
            int size = buf.readVarInt();
            List<PriceCalcResolver.Choice> choices = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                choices.add(new PriceCalcResolver.Choice(buf.readUtf(256), buf.readUtf(512),
                        buf.readVarInt()));
            }
            return new PriceCalcResultPacket(itemId, status, units, detail, choices);
        }

        static void handle(PriceCalcResultPacket m, PacketContext ctx) {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ctx.enqueueWork(() -> com.coint.economy.pricecalc.client.PriceCalcClient
                        .handleResult(m));
            }
            ctx.setPacketHandled(true);
        }

        public String itemId() { return itemId; }
        public int status() { return status; }
        public long units() { return units; }
        public String detail() { return detail; }
        public List<PriceCalcResolver.Choice> choices() { return choices; }
    }
}
