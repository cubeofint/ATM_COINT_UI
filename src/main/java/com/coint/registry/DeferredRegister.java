package com.coint.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.function.Supplier;

/**
 * Source-compatible bridge over NeoForge's {@code DeferredRegister}.
 *
 * <p>The mod was written against Forge 1.20.1 where {@code DeferredRegister.create(...)} accepts
 * either a {@code ResourceKey} or an {@code IForgeRegistry}. NeoForge only accepts the former,
 * and {@code RegistryObject} was renamed to {@code DeferredHolder} with an extra type parameter.
 * This thin wrapper keeps the original declaration style working (and type-checks the value
 * against its registry) without touching ~130 call sites.</p>
 */
public final class DeferredRegister<R> {

    private final net.neoforged.neoforge.registries.DeferredRegister<R> inner;

    private DeferredRegister(net.neoforged.neoforge.registries.DeferredRegister<R> inner) {
        this.inner = inner;
    }

    public static <R> DeferredRegister<R> create(ResourceKey<Registry<R>> key, String modid) {
        return new DeferredRegister<>(net.neoforged.neoforge.registries.DeferredRegister.create(key, modid));
    }

    @SuppressWarnings("unchecked")
    public static <R> DeferredRegister<R> create(Registry<R> registry, String modid) {
        ResourceKey<Registry<R>> key = (ResourceKey<Registry<R>>) (ResourceKey<?>) registry.key();
        return create(key, modid);
    }

    public <T extends R> RegistryObject<T> register(String name, Supplier<T> supplier) {
        DeferredHolder<R, T> holder = inner.register(name, supplier);
        return new RegistryObject<>(holder.getId(), holder.getKey(), holder);
    }

    public void register(IEventBus bus) {
        inner.register(bus);
    }
}
