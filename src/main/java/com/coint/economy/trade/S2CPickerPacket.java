package com.coint.economy.trade;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

/** One page of the terminal picker, already filtered and sorted on the server. */
public record S2CPickerPacket(net.minecraft.core.BlockPos consolePos, int source, int page,
                              int pages, int total, java.util.List<MEContent> rows) implements CointPayload {

    public S2CPickerPacket(RegistryFriendlyByteBuf buf) {
        this(buf.readBlockPos(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                buf.readVarInt(), readRows(buf));
    }

    private static java.util.List<MEContent> readRows(RegistryFriendlyByteBuf buf) {
        int size = Math.min(buf.readVarInt(), TerminalPickPacket.PAGE_SIZE);
        java.util.List<MEContent> rows = new java.util.ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            rows.add(MEContent.read(buf));
        }
        return rows;
    }

    public void encode(RegistryFriendlyByteBuf buf) {
        buf.writeBlockPos(consolePos);
        buf.writeVarInt(source);
        buf.writeVarInt(page);
        buf.writeVarInt(pages);
        buf.writeVarInt(total);
        java.util.List<MEContent> safe = rows == null ? java.util.List.of() : rows;
        buf.writeVarInt(Math.min(safe.size(), TerminalPickPacket.PAGE_SIZE));
        for (int i = 0; i < safe.size() && i < TerminalPickPacket.PAGE_SIZE; i++) {
            safe.get(i).write(buf);
        }
    }

    public static void handle(S2CPickerPacket packet, PacketContext ctx) {
        PacketContext context = ctx;
        context.enqueueWork(() -> {
            if (net.neoforged.fml.loading.FMLEnvironment.dist
                    == net.neoforged.api.distmarker.Dist.CLIENT) {
                com.coint.economy.client.mui.ClientPickerData.set(packet);
            }
        });
        context.setPacketHandled(true);
    }
}
