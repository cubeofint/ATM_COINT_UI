package com.coint.cosmetics.event;

import com.coint.cosmetics.api.CosmeticAccess;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.server.permission.events.PermissionGatherEvent;

/** Registers our permission nodes with Forge (and thus LuckPerms on the server). */
public final class CosmeticPermissionSetup {
    private CosmeticPermissionSetup() {
    }

    /** Called from CosmeticMod constructor — PermissionGatherEvent lives on the FORGE bus. */
    public static void register() {
        NeoForge.EVENT_BUS.register(new CosmeticPermissionSetup());
    }

    @SubscribeEvent
    public void registerPermissions(PermissionGatherEvent.Nodes event) {
        event.addNodes(CosmeticAccess.allPermissionNodes());
    }
}
