package com.coint.cosmetics.network;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Supplier;

/**
 * Client to server: ask for the availability list. Sent once when a menu was opened by another
 * mod without the list, not polled.
 */
public final class C2SRequestUsablePacket implements CointPayload {
    public C2SRequestUsablePacket() {
    }

    public C2SRequestUsablePacket(RegistryFriendlyByteBuf buf) {
    }

    public void encode(RegistryFriendlyByteBuf buf) {
    }

    public static void handle(C2SRequestUsablePacket packet, PacketContext ctx) {
        PacketContext context = ctx;
        ServerPlayer player = context.getSender();
        if (player != null) {
            CosmeticNetwork.sendUsable(player);
        }
        context.setPacketHandled(true);
    }
}
