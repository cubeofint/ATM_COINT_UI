package com.coint.economy.trade;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.function.Supplier;

/** Server → client: a short message for the in-terminal notice bar. */
public record S2CNoticePacket(String text, boolean error) implements CointPayload {

    public S2CNoticePacket(RegistryFriendlyByteBuf buf) {
        this(buf.readUtf(256), buf.readBoolean());
    }

    public void encode(RegistryFriendlyByteBuf buf) {
        buf.writeUtf(TradeText.clean(text, 200), 256);
        buf.writeBoolean(error);
    }

    public static void handle(S2CNoticePacket packet, PacketContext ctx) {
        PacketContext context = ctx;
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                com.coint.economy.client.mui.ClientNoticeData.set(
                        new com.coint.economy.client.mui.ClientNoticeData.Notice(
                                packet.text(), packet.error(), System.currentTimeMillis()));
            }
        });
        context.setPacketHandled(true);
    }
}
