package com.coint.economy.trade;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import com.coint.economy.economy.GluonMath;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.function.Supplier;

/** Server → client: one of your lots was sold. Shows a toast and a chat line. */
public record S2CSaleNotificationPacket(ItemStack item, int amount, long total, String buyer) implements CointPayload {

    public S2CSaleNotificationPacket(RegistryFriendlyByteBuf buf) {
        this(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), buf.readVarInt(), buf.readVarLong(), buf.readUtf(32));
    }

    public void encode(RegistryFriendlyByteBuf buf) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, item == null ? ItemStack.EMPTY : item.copyWithCount(1));
        buf.writeVarInt(Math.max(0, amount));
        buf.writeVarLong(Math.max(0L, total));
        buf.writeUtf(buyer == null ? "" : buyer, 32);
    }

    public static void handle(S2CSaleNotificationPacket packet, PacketContext ctx) {
        PacketContext context = ctx;
        context.enqueueWork(() -> {
            if (FMLEnvironment.dist == Dist.CLIENT) {
                com.coint.economy.client.mui.SaleToasts.show(packet);
            }
        });
        context.setPacketHandled(true);
    }

    /** Chat line: two rows, the amount in bold. */
    public static Component line(ItemStack item, int amount, long total, String buyer) {
        Component sold = Component.translatable("coint_economy.sale.sold", amount,
                item == null ? Component.empty() : ItemNames.component(item));
        Component money = Component.literal(GluonMath.format(total) + " G")
                .withStyle(net.minecraft.ChatFormatting.BOLD);
        Component who = Component.translatable("coint_economy.sale.buyer",
                buyer == null || buyer.isBlank() ? "—" : TradeText.clean(buyer, 24));
        return Component.empty().append(sold).append(" ").append(money)
                .append("\n").append(who);
    }

    /**
     * Same text for the COINT UI card: explicit newline plus {@code §l} around the amount
     * (NotificationToast understands both).
     */
    public static String markup(ItemStack item, int amount, long total, String buyer) {
        String sold = Component.translatable("coint_economy.sale.sold", amount,
                item == null ? Component.empty() : ItemNames.component(item)).getString();
        String who = Component.translatable("coint_economy.sale.buyer",
                buyer == null || buyer.isBlank() ? "—" : TradeText.clean(buyer, 24)).getString();
        return sold + " §l" + GluonMath.format(total) + " G§r\n" + who;
    }
}
