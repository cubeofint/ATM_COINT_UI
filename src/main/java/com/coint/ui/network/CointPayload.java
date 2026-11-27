package com.coint.ui.network;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Common marker for every COINT packet.
 *
 * <p>Forge's {@code SimpleChannel} identified packets by a numeric index assigned in one place.
 * NeoForge payloads carry their own {@link CustomPacketPayload.Type}, so the id is derived from
 * the payload class name. That keeps every packet class free of boilerplate while staying stable
 * between client and server (both run the same jar).</p>
 */
public interface CointPayload extends CustomPacketPayload {

    Map<Class<?>, Type<?>> TYPES = new ConcurrentHashMap<>();

    @Override
    default Type<? extends CustomPacketPayload> type() {
        return typeOf(getClass());
    }

    private static String pathOf(Class<?> cls) {
        // Fully-qualified name: BpNetwork.ClaimPacket and NpcNetwork.ClaimPacket
        // must not collide on the wire.
        return cls.getName().toLowerCase(Locale.ROOT)
                .replace('.', '/')
                .replace('$', '_');
    }

    static <T extends CustomPacketPayload> Type<T> typeOf(Class<T> cls) {
        @SuppressWarnings("unchecked")
        Type<T> type = (Type<T>) TYPES.computeIfAbsent(cls, c ->
                new Type<>(ResourceLocation.fromNamespaceAndPath("coint_ui", pathOf(c))));
        return type;
    }
}
