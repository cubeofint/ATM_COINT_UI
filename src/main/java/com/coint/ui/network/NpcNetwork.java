package com.coint.ui.network;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import com.coint.ui.CointUiMod;
import com.coint.ui.npc.NpcEntity;
import com.coint.ui.npc.NpcIngredient;
import com.coint.ui.npc.NpcMenuData;
import com.coint.ui.npc.NpcQuests;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Server-authoritative daily contract board. */
public final class NpcNetwork {

    private static final String PROTOCOL = com.coint.ui.network.CointNet.PROTOCOL;

    private NpcNetwork() {}

    public static void register(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
        net.neoforged.neoforge.network.registration.PayloadRegistrar r = event.registrar(PROTOCOL);
        CointNet.both(r, OpenPacket.class, OpenPacket::encode, OpenPacket::decode, OpenPacket::handle);
        CointNet.both(r, ClaimPacket.class, ClaimPacket::encode, ClaimPacket::decode, ClaimPacket::handle);
        CointNet.both(r, RevealPacket.class, RevealPacket::encode, RevealPacket::decode, RevealPacket::handle);
        CointNet.both(r, RefreshPacket.class, RefreshPacket::encode, RefreshPacket::decode, RefreshPacket::handle);
        CointNet.both(r, AdminRequestPacket.class, AdminRequestPacket::encode, AdminRequestPacket::decode, AdminRequestPacket::handle);
        CointNet.both(r, AdminDataPacket.class, AdminDataPacket::encode, AdminDataPacket::decode, AdminDataPacket::handle);
        CointNet.both(r, AdminSavePacket.class, AdminSavePacket::encode, AdminSavePacket::decode, AdminSavePacket::handle);
        CointNet.both(r, AdminResultPacket.class, AdminResultPacket::encode, AdminResultPacket::decode, AdminResultPacket::handle);
    }

    public static void open(ServerPlayer player, NpcEntity npc) {
        if (player == null || npc == null) return;
        PacketDistributor.sendToPlayer(player, new OpenPacket(NpcQuests.build(player, npc.getNpcId())));
    }

    public static void claim(String npcId, int slot) {
        PacketDistributor.sendToServer(new ClaimPacket(npcId, slot));
    }

    public static void reveal(String npcId, int slot) {
        PacketDistributor.sendToServer(new RevealPacket(npcId, slot));
    }

    public static void refresh(String npcId) {
        PacketDistributor.sendToServer(new RefreshPacket(npcId));
    }

    public static void requestAdmin() {
        PacketDistributor.sendToServer(new AdminRequestPacket());
    }

    public static void saveAdmin(String json) {
        PacketDistributor.sendToServer(new AdminSavePacket(json));
    }

    public static final class OpenPacket implements CointPayload {
        private final NpcMenuData data;

        public OpenPacket(NpcMenuData data) {
            this.data = data;
        }

        static void encode(OpenPacket packet, RegistryFriendlyByteBuf buf) {
            NpcMenuData data = packet.data;
            buf.writeUtf(data.npcId(), 32);
            buf.writeUtf(data.tierName(), 24);
            buf.writeVarInt(data.tierIndex());
            buf.writeVarInt(data.picksLeft());
            buf.writeVarInt(data.picksTotal());
            buf.writeVarInt(data.entries().size());
            for (NpcMenuData.Entry entry : data.entries()) {
                buf.writeVarInt(entry.slot());
                buf.writeUtf(entry.kind(), 32);
                buf.writeUtf(entry.tier(), 16);
                buf.writeBoolean(entry.revealed());
                buf.writeBoolean(entry.done());
                buf.writeBoolean(entry.tierOk());
                buf.writeVarInt(entry.rewardXp());
                buf.writeVarInt(entry.rewardG());
                buf.writeUtf(entry.title(), 128);
                buf.writeUtf(entry.description(), 512);
                buf.writeVarInt(entry.rewardItems().size());
                for (net.minecraft.world.item.ItemStack reward : entry.rewardItems()) {
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, reward);
                }
                buf.writeVarInt(entry.ingredients().size());
                for (NpcIngredient ing : entry.ingredients()) {
                    buf.writeUtf(ing.itemId(), 64);
                    buf.writeUtf(ing.fluidId(), 64);
                    buf.writeVarInt(ing.need());
                    buf.writeVarInt(ing.have());
                    ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, ing.stack() == null
                            ? net.minecraft.world.item.ItemStack.EMPTY : ing.stack());
                }
            }
        }

        static OpenPacket decode(RegistryFriendlyByteBuf buf) {
            String npcId = buf.readUtf(32);
            String tierName = buf.readUtf(24);
            int tierIndex = buf.readVarInt();
            int picksLeft = buf.readVarInt();
            int picksTotal = buf.readVarInt();
            int size = Math.max(0, Math.min(64, buf.readVarInt()));
            List<NpcMenuData.Entry> entries = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                int slot = buf.readVarInt();
                String kind = buf.readUtf(32);
                String tier = buf.readUtf(16);
                boolean revealed = buf.readBoolean();
                boolean done = buf.readBoolean();
                boolean tierOk = buf.readBoolean();
                int xp = buf.readVarInt();
                int g = buf.readVarInt();
                String title = buf.readUtf(128);
                String description = buf.readUtf(512);
                int rewardCount = Math.max(0, Math.min(16, buf.readVarInt()));
                List<net.minecraft.world.item.ItemStack> rewards =
                        new ArrayList<>(rewardCount);
                for (int r = 0; r < rewardCount; r++) {
                    rewards.add(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
                }
                int lines = Math.max(0, Math.min(8, buf.readVarInt()));
                List<NpcIngredient> ingredients = new ArrayList<>(lines);
                for (int l = 0; l < lines; l++) {
                    String itemId = buf.readUtf(64);
                    String fluidId = buf.readUtf(64);
                    int need = buf.readVarInt();
                    int have = buf.readVarInt();
                    net.minecraft.world.item.ItemStack stack = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
                    ingredients.add(new NpcIngredient(itemId, fluidId, need, have, stack));
                }
                entries.add(new NpcMenuData.Entry(slot, kind, List.copyOf(ingredients),
                        revealed, done, tierOk, tier, xp, g, title, description,
                        List.copyOf(rewards)));
            }
            return new OpenPacket(new NpcMenuData(npcId, tierName, tierIndex, picksLeft,
                    picksTotal, List.copyOf(entries)));
        }

        static void handle(OpenPacket packet, PacketContext ctx) {
            ctx.setPacketHandled(true);
            com.coint.ui.client.mui.NpcFragment.open(packet.data);
        }
    }

    public static final class ClaimPacket implements CointPayload {
        private final String npcId;
        private final int slot;

        public ClaimPacket(String npcId, int slot) {
            this.npcId = npcId;
            this.slot = slot;
        }

        static void encode(ClaimPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(packet.npcId, 32);
            buf.writeVarInt(packet.slot);
        }

        static ClaimPacket decode(RegistryFriendlyByteBuf buf) {
            return new ClaimPacket(buf.readUtf(32), buf.readVarInt());
        }

        static void handle(ClaimPacket packet, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                NpcQuests.Result result = NpcQuests.claim(player, packet.npcId, packet.slot);
                NpcMenuData data = NpcQuests.build(player, packet.npcId);
                if (result == NpcQuests.Result.OK) {
                    NpcMenuData.Entry entry = data.entries().stream()
                            .filter(e -> e.slot() == packet.slot).findFirst().orElse(null);
                    int xp = entry == null ? 0 : entry.rewardXp();
                    int g = entry == null ? 0 : entry.rewardG();
                    player.displayClientMessage(Component.literal("Контракт выполнен: +"
                                    + xp + " XP, +" + g + " G")
                            .withStyle(ChatFormatting.GOLD), false);
                } else {
                    player.displayClientMessage(Component.literal(errorText(result))
                            .withStyle(ChatFormatting.RED), false);
                }
                PacketDistributor.sendToPlayer(player, new OpenPacket(data));
            }
            ctx.setPacketHandled(true);
        }
    }

    public static final class RevealPacket implements CointPayload {
        private final String npcId;
        private final int slot;

        public RevealPacket(String npcId, int slot) {
            this.npcId = npcId;
            this.slot = slot;
        }

        static void encode(RevealPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(packet.npcId, 32);
            buf.writeVarInt(packet.slot);
        }

        static RevealPacket decode(RegistryFriendlyByteBuf buf) {
            return new RevealPacket(buf.readUtf(32), buf.readVarInt());
        }

        static void handle(RevealPacket packet, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                NpcQuests.Result result = NpcQuests.reveal(player, packet.npcId, packet.slot);
                if (result != NpcQuests.Result.OK) {
                    player.displayClientMessage(Component.literal(errorText(result))
                            .withStyle(ChatFormatting.RED), false);
                }
                PacketDistributor.sendToPlayer(player, new OpenPacket(NpcQuests.build(player, packet.npcId)));
            }
            ctx.setPacketHandled(true);
        }
    }

    public static final class RefreshPacket implements CointPayload {
        private final String npcId;

        public RefreshPacket(String npcId) {
            this.npcId = npcId;
        }

        static void encode(RefreshPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(packet.npcId, 32);
        }

        static RefreshPacket decode(RegistryFriendlyByteBuf buf) {
            return new RefreshPacket(buf.readUtf(32));
        }

        static void handle(RefreshPacket packet, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                NpcEntity npc = NpcQuests.npcNear(player, packet.npcId);
                if (npc != null) open(player, npc);
            }
            ctx.setPacketHandled(true);
        }
    }

    /* ------------------------------------------------------ contract admin */

    public static final class AdminRequestPacket implements CointPayload {
        public AdminRequestPacket() {}

        static void encode(AdminRequestPacket packet, RegistryFriendlyByteBuf buf) {}

        static AdminRequestPacket decode(RegistryFriendlyByteBuf buf) {
            return new AdminRequestPacket();
        }

        static void handle(AdminRequestPacket packet, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null && player.hasPermissions(2)) {
                PacketDistributor.sendToPlayer(player, new AdminDataPacket(com.coint.ui.npc.ContractStore.json()));
            }
            ctx.setPacketHandled(true);
        }
    }

    public static final class AdminDataPacket implements CointPayload {
        private final String json;

        public AdminDataPacket(String json) {
            this.json = json;
        }

        static void encode(AdminDataPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(packet.json, 4_000_000);
        }

        static AdminDataPacket decode(RegistryFriendlyByteBuf buf) {
            return new AdminDataPacket(buf.readUtf(4_000_000));
        }

        static void handle(AdminDataPacket packet, PacketContext ctx) {
            ctx.setPacketHandled(true);
            com.coint.ui.client.mui.ContractAdminFragment.open(packet.json);
        }
    }

    public static final class AdminSavePacket implements CointPayload {
        private final String json;

        public AdminSavePacket(String json) {
            this.json = json;
        }

        static void encode(AdminSavePacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeUtf(packet.json, 4_000_000);
        }

        static AdminSavePacket decode(RegistryFriendlyByteBuf buf) {
            return new AdminSavePacket(buf.readUtf(4_000_000));
        }

        static void handle(AdminSavePacket packet, PacketContext ctx) {
            ServerPlayer player = ctx.getSender();
            if (player != null && player.hasPermissions(2)) {
                java.util.List<String> errors =
                        com.coint.ui.npc.ContractStore.saveJson(packet.json);
                if (errors.isEmpty()) {
                    com.coint.ui.npc.NpcQuests.resetAllOnline(player.getServer());
                }
                PacketDistributor.sendToPlayer(player, new AdminResultPacket(errors, com.coint.ui.npc.ContractStore.json()));
            }
            ctx.setPacketHandled(true);
        }
    }

    public static final class AdminResultPacket implements CointPayload {
        private final java.util.List<String> errors;
        private final String json;

        public AdminResultPacket(java.util.List<String> errors, String json) {
            this.errors = errors;
            this.json = json;
        }

        static void encode(AdminResultPacket packet, RegistryFriendlyByteBuf buf) {
            buf.writeVarInt(packet.errors.size());
            for (String error : packet.errors) buf.writeUtf(error, 512);
            buf.writeUtf(packet.json, 4_000_000);
        }

        static AdminResultPacket decode(RegistryFriendlyByteBuf buf) {
            int size = Math.max(0, Math.min(64, buf.readVarInt()));
            java.util.List<String> errors = new java.util.ArrayList<>(size);
            for (int i = 0; i < size; i++) errors.add(buf.readUtf(512));
            return new AdminResultPacket(errors, buf.readUtf(4_000_000));
        }

        static void handle(AdminResultPacket packet, PacketContext ctx) {
            ctx.setPacketHandled(true);
            com.coint.ui.client.mui.ContractAdminFragment.result(packet.errors, packet.json);
        }
    }

    private static String errorText(NpcQuests.Result result) {
        return switch (result) {
            case NPC -> "NPC рядом нет.";
            case SLOT -> "Неверный слот.";
            case HIDDEN -> "Сначала открой контракт.";
            case ALREADY -> "Этот контракт уже открыт.";
            case LIMIT -> "На сегодня выбор контрактов закончен — сброс в 00:00 МСК.";
            case DONE -> "Этот контракт уже выполнен.";
            case TIER -> "Твоя эпоха слишком низкая.";
            case ITEMS -> "Не хватает предметов.";
            case FLUIDS -> "Не хватает жидкостей в капсулах или баках.";
            case ECONOMY -> "Экономика недоступна.";
            default -> "Не удалось выполнить контракт.";
        };
    }
}
