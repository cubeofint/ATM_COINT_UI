package com.coint.economy.trade;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.function.Supplier;

/** Server → client: the purchase/sale card shown inside the terminal (no HUD toast). */
public record S2CPurchasePopupPacket(ItemStack item, int amount, long totalPrice, boolean sale) implements CointPayload {

    public S2CPurchasePopupPacket(RegistryFriendlyByteBuf buf) {
        this(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), buf.readVarInt(), buf.readVarLong(), buf.readBoolean());
    }

    public void encode(RegistryFriendlyByteBuf buf) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, item == null || item.isEmpty() ? ItemStack.EMPTY : item.copyWithCount(1));
        buf.writeVarInt(Math.max(0, amount));
        buf.writeVarLong(Math.max(0L, totalPrice));
        buf.writeBoolean(sale);
    }

    public static void handle(S2CPurchasePopupPacket packet, PacketContext ctx) {
        PacketContext context = ctx;
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                com.coint.economy.client.mui.ClientPurchasePopup.set(
                        new com.coint.economy.client.mui.ClientPurchasePopup.Purchase(
                                packet.item(), packet.amount(), packet.totalPrice(),
                                packet.sale(), System.currentTimeMillis()));
            }
        });
        context.setPacketHandled(true);
    }
}
