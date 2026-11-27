package com.coint.registry;

import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Supplier;

/**
 * Source-compatible bridge over NeoForge's {@code DeferredHolder}.
 *
 * @see DeferredRegister
 */
public final class RegistryObject<T> implements Supplier<T> {

    private final ResourceLocation id;
    private final ResourceKey<T> key;
    private final Supplier<T> supplier;

    @SuppressWarnings("unchecked")
    RegistryObject(ResourceLocation id, ResourceKey<?> key, Supplier<T> supplier) {
        this.id = id;
        this.key = (ResourceKey<T>) key;
        this.supplier = supplier;
    }

    @Override
    public T get() {
        return supplier.get();
    }

    public T getValue() {
        return get();
    }

    public ResourceLocation getId() {
        return id;
    }

    public ResourceKey<T> getKey() {
        return key;
    }

    public boolean isPresent() {
        return true;
    }
}
