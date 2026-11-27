package com.coint.cosmetics.network;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import com.coint.cosmetics.config.ServerPlacements;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Client to server: the tuner's values, promoted to the server-wide placement file.
 * Only creative players may confirm, and everyone online gets the new values immediately.
 */
public record C2SConfirmPlacementsPacket(Map<String, float[]> placements) implements CointPayload {
    public C2SConfirmPlacementsPacket(RegistryFriendlyByteBuf buf) {
        this(read(buf));
    }

    private static Map<String, float[]> read(RegistryFriendlyByteBuf buf) {
        int count = buf.readVarInt();
        Map<String, float[]> map = new HashMap<>();
        for (int i = 0; i < count; i++) {
            String id = buf.readUtf(64);
            float[] values = new float[7];
            for (int v = 0; v < 7; v++) {
                values[v] = buf.readFloat();
            }
            map.put(id, values);
        }
        return map;
    }

    public void encode(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(this.placements.size());
        for (Map.Entry<String, float[]> entry : this.placements.entrySet()) {
            buf.writeUtf(entry.getKey(), 64);
            float[] values = entry.getValue();
            for (int i = 0; i < 7; i++) {
                buf.writeFloat(values[i]);
            }
        }
    }

    public static void handle(C2SConfirmPlacementsPacket packet, PacketContext ctx) {
        PacketContext context = ctx;
        ServerPlayer player = context.getSender();
        if (player != null && player.isCreative()) {
            ServerPlacements.putAll(packet.placements());
            S2CSyncPlacementsPacket sync = S2CSyncPlacementsPacket.current();
            net.neoforged.neoforge.network.PacketDistributor.sendToAllPlayers(sync);
            player.displayClientMessage(Component.literal("[XYZ] Saved " + packet.placements().size()
                    + " placement(s) for all players").withStyle(ChatFormatting.GREEN), false);
        }
        context.setPacketHandled(true);
    }
}
