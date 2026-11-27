package com.coint.cosmetics.network;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import com.coint.cosmetics.client.CosmeticClientPacketHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Server to client: the availability list (answer to one {@link C2SRequestUsablePacket}). */
public record S2CUsableUpdatePacket(List<String> usable) implements CointPayload {
    public S2CUsableUpdatePacket(RegistryFriendlyByteBuf buf) {
        this(read(buf));
    }

    private static List<String> read(RegistryFriendlyByteBuf buf) {
        int count = buf.readVarInt();
        List<String> values = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            values.add(buf.readUtf(64));
        }
        return values;
    }

    public void encode(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(this.usable.size());
        for (String value : this.usable) {
            buf.writeUtf(value, 64);
        }
    }

    public static void handle(S2CUsableUpdatePacket packet, PacketContext ctx) {
        PacketContext context = ctx;
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                CosmeticClientPacketHandler.handleUsableUpdate(packet.usable());
            }
        });
        context.setPacketHandled(true);
    }
}
