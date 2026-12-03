package com.coint.ui.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Bridges the old Forge {@code SimpleChannel.messageBuilder(...)} style onto NeoForge's
 * {@link PayloadRegistrar}. One call per packet replaces the five-line builder chain.
 */
public final class CointNet {

    /** One version for every COINT payload: NeoForge requires all payloads on a
     *  connection to share the same version, otherwise the handshake is rejected. */
    public static final String PROTOCOL = "3";

    private CointNet() {}

    public static <T extends CointPayload> void both(PayloadRegistrar r, Class<T> cls,
                                                     BiConsumer<T, RegistryFriendlyByteBuf> encoder,
                                                     Function<RegistryFriendlyByteBuf, T> decoder,
                                                     BiConsumer<T, PacketContext> handler) {
        r.playBidirectional(CointPayload.typeOf(cls), codec(encoder, decoder), handler(handler));
    }

    public static <T extends CointPayload> void client(PayloadRegistrar r, Class<T> cls,
                                                       BiConsumer<T, RegistryFriendlyByteBuf> encoder,
                                                       Function<RegistryFriendlyByteBuf, T> decoder,
                                                       BiConsumer<T, PacketContext> handler) {
        r.playToClient(CointPayload.typeOf(cls), codec(encoder, decoder), handler(handler));
    }

    public static <T extends CointPayload> void server(PayloadRegistrar r, Class<T> cls,
                                                       BiConsumer<T, RegistryFriendlyByteBuf> encoder,
                                                       Function<RegistryFriendlyByteBuf, T> decoder,
                                                       BiConsumer<T, PacketContext> handler) {
        r.playToServer(CointPayload.typeOf(cls), codec(encoder, decoder), handler(handler));
    }

    private static <T extends CointPayload> StreamCodec<RegistryFriendlyByteBuf, T> codec(
            BiConsumer<T, RegistryFriendlyByteBuf> encoder,
            Function<RegistryFriendlyByteBuf, T> decoder) {
        return StreamCodec.of((buf, value) -> encoder.accept(value, buf), decoder::apply);
    }

    private static <T extends CointPayload> net.neoforged.neoforge.network.handling.IPayloadHandler<T> handler(
            BiConsumer<T, PacketContext> handler) {
        return (payload, context) -> handler.accept(payload, PacketContext.of(context));
    }

    /** Convenience for mod constructors that only receive the mod event bus. */
    public static PayloadRegistrar registrar(RegisterPayloadHandlersEvent event, String version) {
        return event.registrar(version);
    }

    public static void sendToPlayer(net.minecraft.server.level.ServerPlayer player,
                                    CustomPacketPayload payload) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, payload);
    }
}
