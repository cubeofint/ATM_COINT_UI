package com.coint.cosmetics.api;

import net.minecraft.resources.ResourceLocation;

/**
 * GeckoLib asset locations for one cosmetic.
 * <p>
 * By convention an item with id {@code <namespace>:<path>} uses
 * {@code geo/<path>.geo.json}, {@code textures/models/<path>.png} and
 * {@code animations/<path>.animation.json}. Override {@link CosmeticItem#modelData()} to change it.
 */
public record CosmeticModelData(ResourceLocation model, ResourceLocation texture, ResourceLocation animation) {

    public static CosmeticModelData of(ResourceLocation itemId) {
        String namespace = itemId.getNamespace();
        String path = itemId.getPath();
        return new CosmeticModelData(
                ResourceLocation.fromNamespaceAndPath(namespace, "geo/" + path + ".geo.json"),
                ResourceLocation.fromNamespaceAndPath(namespace, "textures/models/" + path + ".png"),
                ResourceLocation.fromNamespaceAndPath(namespace, "animations/" + path + ".animation.json"));
    }
}
