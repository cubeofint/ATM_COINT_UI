package com.coint.economy.trade;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

/** One ME item plus its real amount and base gluon price, used by the "sell" picker. */
public record MEContent(ItemStack item, long amount, long basePrice) {

    public void write(RegistryFriendlyByteBuf buf) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, item == null ? ItemStack.EMPTY : item.copyWithCount(1));
        buf.writeVarLong(Math.max(0L, amount));
        buf.writeVarLong(Math.max(0L, basePrice));
    }

    public static MEContent read(RegistryFriendlyByteBuf buf) {
        return new MEContent(ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), buf.readVarLong(), buf.readVarLong());
    }
}
