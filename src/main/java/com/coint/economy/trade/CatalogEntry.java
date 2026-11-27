package com.coint.economy.trade;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

/**
 * One wire-ready row of the global market.
 *
 * <p>No coordinates are ever sent: {@code lotId} is an opaque per-session id resolved on the
 * server, so a client (or a griefer sniffing packets) cannot learn where every shop stands.</p>
 */
public record CatalogEntry(long lotId, int offerIndex, String seller, boolean own, boolean here,
                           boolean offline, boolean fit, ItemStack item, long price, String tier,
                           int limit, long stock) {

    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarLong(lotId);
        buf.writeVarInt(offerIndex);
        buf.writeUtf(seller == null ? "" : seller, 32);
        buf.writeBoolean(own);
        buf.writeBoolean(here);
        buf.writeBoolean(offline);
        buf.writeBoolean(fit);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, item == null || item.isEmpty() ? ItemStack.EMPTY : item.copyWithCount(1));
        buf.writeVarLong(Math.max(0L, price));
        buf.writeUtf(tier == null ? "" : tier, 32);
        buf.writeVarInt(Math.max(0, limit));
        buf.writeVarLong(Math.max(0L, stock));
    }

    public static CatalogEntry read(RegistryFriendlyByteBuf buf) {
        return new CatalogEntry(buf.readVarLong(), buf.readVarInt(), buf.readUtf(32),
                buf.readBoolean(), buf.readBoolean(), buf.readBoolean(), buf.readBoolean(),
                ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), buf.readVarLong(), buf.readUtf(32), buf.readVarInt(),
                buf.readVarLong());
    }

    /** Client-side status: what the row can do right now. */
    public String status() {
        if (own) return "МОЙ ЛОТ";
        if (offline) return "ОФЛАЙН";
        if (stock <= 0L) return "НЕТ В МЭ";
        if (!fit) return "НЕТ МЕСТА";
        return "В НАЛИЧИИ";
    }
}
