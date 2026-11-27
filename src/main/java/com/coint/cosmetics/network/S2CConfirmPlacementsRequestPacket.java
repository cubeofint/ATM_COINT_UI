package com.coint.cosmetics.network;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import com.coint.cosmetics.client.CosmeticClientPacketHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.function.Supplier;

/** Server to client: "send me your tuned placements" (used by {@code debug confirm}). */
public final class S2CConfirmPlacementsRequestPacket implements CointPayload {
    public S2CConfirmPlacementsRequestPacket() {
    }

    public S2CConfirmPlacementsRequestPacket(RegistryFriendlyByteBuf buf) {
    }

    public void encode(RegistryFriendlyByteBuf buf) {
    }

    public static void handle(S2CConfirmPlacementsRequestPacket packet, PacketContext ctx) {
        PacketContext context = ctx;
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                CosmeticClientPacketHandler.handleConfirmRequest();
            }
        });
        context.setPacketHandled(true);
    }
}
