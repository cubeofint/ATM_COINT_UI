package com.coint.cosmetics.sound;

import com.coint.cosmetics.CosmeticMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import com.coint.registry.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import com.coint.registry.RegistryObject;

/**
 * Sound events registered by the mod.
 * <p>
 * The client sound engine only resolves {@code sounds.json} entries for events that exist in
 * the sound registry, so a bare {@link SoundEvent#createVariableRangeEvent} produces
 * "Unable to play unknown soundEvent" and stays silent.
 */
public final class CosmeticSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(BuiltInRegistries.SOUND_EVENT, CosmeticMod.MOD_ID);

    /** Soft menu click, the same .ogg as the COINT UI mod. */
    public static final RegistryObject<SoundEvent> CLICK = SOUNDS.register("click",
            () -> SoundEvent.createVariableRangeEvent(
                    ResourceLocation.fromNamespaceAndPath(CosmeticMod.MOD_ID, "click")));

    private CosmeticSounds() {
    }
}
