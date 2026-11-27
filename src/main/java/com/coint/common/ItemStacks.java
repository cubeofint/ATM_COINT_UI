package com.coint.common;

import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * NBT round-trip for item stacks.
 *
 * <p>1.20.5 removed {@code ItemStack#save}/{@code ItemStack#of}: item data now lives in data
 * components, so the only correct representation is the {@code ItemStack.CODEC}. Codecs need a
 * registry lookup, which we take from the running server. On the client (or very early during
 * startup) we fall back to the legacy {@code id}/{@code count} pair, which is enough for plain
 * contract/reward items.</p>
 */
public final class ItemStacks {

    private ItemStacks() {}

    public static CompoundTag save(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return new CompoundTag();
        }
        RegistryOps<Tag> ops = registryOps();
        if (ops != null) {
            var result = ItemStack.CODEC.encodeStart(ops, stack).result();
            if (result.isPresent() && result.get() instanceof CompoundTag tag) {
                return tag;
            }
        }
        CompoundTag tag = new CompoundTag();
        tag.putString("id", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        tag.putInt("count", stack.getCount());
        return tag;
    }

    public static ItemStack load(CompoundTag tag) {
        if (tag == null || tag.isEmpty()) {
            return ItemStack.EMPTY;
        }
        RegistryOps<Tag> ops = registryOps();
        if (ops != null) {
            var result = ItemStack.CODEC.parse(ops, tag).result();
            if (result.isPresent()) {
                return result.get();
            }
        }
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("id"));
        if (id == null) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item, Math.max(1, tag.getInt("count")));
    }

    public static ItemStack load(String snbt) {
        if (snbt == null || snbt.isBlank()) {
            return ItemStack.EMPTY;
        }
        try {
            return load(net.minecraft.nbt.TagParser.parseTag(snbt));
        } catch (Exception e) {
            return ItemStack.EMPTY;
        }
    }

    private static RegistryOps<Tag> registryOps() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return ops(server.registryAccess());
        }
        return null;
    }

    private static RegistryOps<Tag> ops(RegistryAccess access) {
        return RegistryOps.create(NbtOps.INSTANCE, access);
    }
}
