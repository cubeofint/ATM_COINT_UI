package com.coint.ui.network;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.protocol.PacketFlow;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Minimal port of Forge's {@code NetworkEvent.Context} API used by the existing packet handlers:
 * {@code enqueueWork}, {@code setPacketHandled}, {@code getSender} and
 * {@code getDirection().getReceptionSide().isClient()}.
 */
public final class PacketContext {

    private final IPayloadContext context;

    private PacketContext(IPayloadContext context) {
        this.context = context;
    }

    public static PacketContext of(IPayloadContext context) {
        return new PacketContext(context);
    }

    public IPayloadContext unwrap() {
        return context;
    }

    public void enqueueWork(Runnable runnable) {
        context.enqueueWork(runnable);
    }

    /** NeoForge always marks the payload as handled after the handler returns. */
    public void setPacketHandled(boolean handled) {
        // no-op
    }

    public ServerPlayer getSender() {
        return context.player() instanceof ServerPlayer player ? player : null;
    }

    public Direction getDirection() {
        return new Direction(context.flow());
    }

    public static final class Direction {
        private final PacketFlow flow;

        Direction(PacketFlow flow) {
            this.flow = flow;
        }

        public Side getReceptionSide() {
            return new Side(flow == PacketFlow.CLIENTBOUND);
        }
    }

    public static final class Side {
        private final boolean client;

        Side(boolean client) {
            this.client = client;
        }

        public boolean isClient() {
            return client;
        }
    }
}
