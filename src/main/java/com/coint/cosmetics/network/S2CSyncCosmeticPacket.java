package com.coint.cosmetics.network;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import com.coint.cosmetics.api.CosmeticCategory;
import com.coint.cosmetics.client.CosmeticClientPacketHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.EnumMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Server to client: every cosmetic worn by {@code playerId}, keyed by category.
 */
public record S2CSyncCosmeticPacket(UUID playerId, Map<CosmeticCategory, ItemStack> worn) implements CointPayload {
    public S2CSyncCosmeticPacket(RegistryFriendlyByteBuf buf) {
        this(buf.readUUID(), read(buf));
    }

    private static Map<CosmeticCategory, ItemStack> read(RegistryFriendlyByteBuf buf) {
        int count = buf.readVarInt();
        Map<CosmeticCategory, ItemStack> worn = new EnumMap<>(CosmeticCategory.class);
        for (int i = 0; i < count; i++) {
            CosmeticCategory category = CosmeticCategory.byId(buf.readUtf(32));
            if (category != null) {
                worn.put(category, ItemStack.OPTIONAL_STREAM_CODEC.decode(buf));
            }
        }
        return worn;
    }

    public void encode(RegistryFriendlyByteBuf buf) {
        buf.writeUUID(this.playerId);
        buf.writeVarInt(this.worn.size());
        this.worn.forEach((category, stack) -> {
            buf.writeUtf(category.id(), 32);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, stack);
        });
    }

    public static void handle(S2CSyncCosmeticPacket packet, PacketContext ctx) {
        PacketContext context = ctx;
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                CosmeticClientPacketHandler.handleSync(packet);
            }
        });
        context.setPacketHandled(true);
    }
}
