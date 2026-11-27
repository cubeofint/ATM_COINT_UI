package com.coint.ui.npc;

import com.coint.ui.CointUiMod;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import com.coint.registry.DeferredRegister;
import net.minecraft.core.registries.BuiltInRegistries;
import com.coint.registry.RegistryObject;

/** Entity type registration for the quest NPC. */
@EventBusSubscriber(modid = CointUiMod.MOD_ID)
public final class NpcRegistry {

    public static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, CointUiMod.MOD_ID);

    public static final RegistryObject<EntityType<NpcEntity>> NPC =
            ENTITIES.register("npc", () -> EntityType.Builder
                    .of(NpcEntity::new, MobCategory.MISC)
                    .sized(0.6F, 1.8F)
                    .clientTrackingRange(10)
                    .updateInterval(10)
                    .build("npc"));

    public static final RegistryObject<EntityType<TextLabelEntity>> TEXT_LABEL =
            ENTITIES.register("text_label", () -> EntityType.Builder
                    .of(TextLabelEntity::new, MobCategory.MISC)
                    .sized(0.1F, 0.1F)
                    .clientTrackingRange(10)
                    .updateInterval(20)
                    .build("text_label"));

    private NpcRegistry() {}

    @SubscribeEvent
    public static void onAttributes(EntityAttributeCreationEvent event) {
        event.put(NPC.get(), NpcEntity.createAttributes().build());
    }
}
