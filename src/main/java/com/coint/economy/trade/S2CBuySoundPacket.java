package com.coint.economy.trade;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.function.Supplier;

/** Server → client: the purchase went through, play the notice chime. */
public record S2CBuySoundPacket() implements CointPayload {

    public S2CBuySoundPacket(RegistryFriendlyByteBuf buf) {
        this();
    }

    public void encode(RegistryFriendlyByteBuf buf) {
    }

    public static void handle(S2CBuySoundPacket packet, PacketContext ctx) {
        PacketContext context = ctx;
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                com.coint.economy.client.mui.EcoSounds.purchase();
            }
        });
        context.setPacketHandled(true);
    }
}
