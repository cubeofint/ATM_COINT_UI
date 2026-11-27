package com.coint.cosmetics.item;

import com.coint.cosmetics.api.CosmeticCategory;
import com.coint.cosmetics.api.CosmeticModelData;
import com.coint.cosmetics.api.CosmeticRarity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * Staff medal variant. Uses the exact same geometry/UV/animation as {@link MedalTrainee};
 * only the texture (named after this item's registry id) differs between ranks.
 */
public class MedalVariation extends CosmeticItemBase {
    public MedalVariation(Properties properties) {
        super(properties);
    }

    @Override
    public CosmeticCategory category() {
        return CosmeticCategory.MEDAL_ANCHOR;
    }

    @Override
    public CosmeticRarity rarity() {
        return CosmeticRarity.STAFF;
    }

    @Override
    public CosmeticModelData modelData() {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey((Item) this);
        String path = id.getPath();
        return new CosmeticModelData(
                ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "geo/medal_trainee.geo.json"),
                ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "textures/models/" + path + "_v2.png"),
                ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "animations/medal_trainee.animation.json"));
    }
}
