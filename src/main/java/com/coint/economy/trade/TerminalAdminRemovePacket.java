package com.coint.economy.trade;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import com.coint.economy.network.EconomyNetwork;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.function.Supplier;

/**
 * Operator-only moderation: remove a lot by its opaque session id.
 *
 * <p>Owners remove their own lots through {@link TerminalOfferPacket}; this path lets an admin
 * clean up a wrongly published lot without the right to publish into someone else's shop.</p>
 */
public final class TerminalAdminRemovePacket implements CointPayload {
    private final long lotId;

    public TerminalAdminRemovePacket(long lotId) {
        this.lotId = lotId;
    }

    public static void send(long lotId) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(new TerminalAdminRemovePacket(lotId));
    }

    public static void encode(TerminalAdminRemovePacket m, RegistryFriendlyByteBuf buf) {
        buf.writeVarLong(m.lotId);
    }

    public static TerminalAdminRemovePacket decode(RegistryFriendlyByteBuf buf) {
        return new TerminalAdminRemovePacket(buf.readVarLong());
    }

    public static void handle(TerminalAdminRemovePacket m, PacketContext ctx) {
        PacketContext c = ctx;
        c.enqueueWork(() -> {
            ServerPlayer player = c.getSender();
            if (player == null || !player.hasPermissions(2)) {
                return;
            }
            if (!PacketGuard.allow(player, "admin", 250L)) {
                return;
            }
            LotSessions.Ref ref = LotSessions.get(player.getUUID(), m.lotId);
            if (ref == null || ref.buyOrder()) {
                Notices.error(player, "Лот не найден — обнови витрину.");
                return;
            }
            if (player.distanceToSqr(ref.pos().getX() + 0.5, ref.pos().getY() + 0.5,
                    ref.pos().getZ() + 0.5) > 64.0D) {
                return;
            }
            ServerLevel level = player.getServer() == null ? null
                    : player.getServer().getLevel(
                    ResourceKey.create(Registries.DIMENSION, ref.dimension()));
            if (level == null || !level.hasChunkAt(ref.pos())) {
                Notices.error(player, "Терминал в незагруженном чанке.");
                return;
            }
            BlockEntity be = level.getBlockEntity(ref.pos());
            if (!(be instanceof ExchangerBlockEntity console)) {
                Notices.error(player, "Терминал не найден.");
                return;
            }
            TradeOffer offer = console.offer(ref.index());
            if (offer == null || !offer.sameItem(ref.item())) {
                Notices.error(player, "Лот не найден — обнови витрину.");
                return;
            }
            if (console.removeOffer(ref.index())) {
                Notices.info(player, "Лот снят (модерация).");
            }
            S2COpenTerminalPacket.refresh(player, console);
        });
        c.setPacketHandled(true);
    }
}
