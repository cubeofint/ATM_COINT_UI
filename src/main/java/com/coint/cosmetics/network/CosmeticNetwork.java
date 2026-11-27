package com.coint.cosmetics.network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import com.coint.ui.network.CointNet;
import com.coint.ui.network.CointPayload;
import com.coint.ui.network.PacketContext;

import com.coint.cosmetics.CosmeticMod;
import com.coint.cosmetics.api.CosmeticCategory;
import com.coint.cosmetics.slot.CosmeticSlots;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class CosmeticNetwork {
    private static final String PROTOCOL = com.coint.ui.network.CointNet.PROTOCOL;

    private CosmeticNetwork() {
    }

    public static void register(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
        net.neoforged.neoforge.network.registration.PayloadRegistrar r = event.registrar(PROTOCOL);
        CointNet.both(r, S2CSyncCosmeticPacket.class, S2CSyncCosmeticPacket::encode, S2CSyncCosmeticPacket::new, S2CSyncCosmeticPacket::handle);

        CointNet.both(r, C2SUnequipPacket.class, C2SUnequipPacket::encode, C2SUnequipPacket::new, C2SUnequipPacket::handle);

        CointNet.both(r, S2COpenCosmeticMenuPacket.class, S2COpenCosmeticMenuPacket::encode, S2COpenCosmeticMenuPacket::new, S2COpenCosmeticMenuPacket::handle);

        CointNet.both(r, C2SSelectCosmeticPacket.class, C2SSelectCosmeticPacket::encode, C2SSelectCosmeticPacket::new, C2SSelectCosmeticPacket::handle);

        CointNet.both(r, S2CTuneCosmeticPacket.class, S2CTuneCosmeticPacket::encode, S2CTuneCosmeticPacket::new, S2CTuneCosmeticPacket::handle);

        CointNet.both(r, S2CSyncPlacementsPacket.class, S2CSyncPlacementsPacket::encode, S2CSyncPlacementsPacket::new, S2CSyncPlacementsPacket::handle);

        CointNet.both(r, S2CConfirmPlacementsRequestPacket.class, S2CConfirmPlacementsRequestPacket::encode, S2CConfirmPlacementsRequestPacket::new, S2CConfirmPlacementsRequestPacket::handle);

        CointNet.both(r, C2SConfirmPlacementsPacket.class, C2SConfirmPlacementsPacket::encode, C2SConfirmPlacementsPacket::new, C2SConfirmPlacementsPacket::handle);

        CointNet.both(r, C2SRequestUsablePacket.class, C2SRequestUsablePacket::encode, C2SRequestUsablePacket::new, C2SRequestUsablePacket::handle);

        CointNet.both(r, S2CUsableUpdatePacket.class, S2CUsableUpdatePacket::encode, S2CUsableUpdatePacket::new, S2CUsableUpdatePacket::handle);
    }

    /** Sends the current state of {@code target} to every player that can see them, plus themself. */    public static void broadcast(ServerPlayer target) {
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target, new S2CSyncCosmeticPacket(target.getUUID(), CosmeticSlots.getAll(target)));
    }

    /** Sends the current state of {@code target} to a single player. */
    public static void sendTo(ServerPlayer receiver, ServerPlayer target) {
        PacketDistributor.sendToPlayer(receiver, new S2CSyncCosmeticPacket(target.getUUID(), CosmeticSlots.getAll(target)));
    }

    /** Tells the player to open the cosmetic selection menu (via /cointcosmetics). */
    public static void sendOpenMenu(ServerPlayer player) {
        sendOpenMenu(player, false);
    }

    /** Opens the menu, optionally in the dev placement tuner mode. */
    public static void sendOpenMenu(ServerPlayer player, boolean tune) {
        PacketDistributor.sendToPlayer(player, S2COpenCosmeticMenuPacket.forPlayer(player, tune));
    }

    /** Dev tuner: sends new placement values (or a clear request) to one client. */
    public static void sendTune(ServerPlayer player, S2CTuneCosmeticPacket packet) {
        PacketDistributor.sendToPlayer(player, packet);
    }

    /** Sends the server-confirmed placements to one player. */
    public static void sendPlacements(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, S2CSyncPlacementsPacket.current());
    }

    /** Asks the client for its tuned placements (debug confirm). */
    public static void requestConfirm(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new S2CConfirmPlacementsRequestPacket());
    }

    /** Client reply for debug confirm. */
    public static void sendConfirm(C2SConfirmPlacementsPacket packet) {
        PacketDistributor.sendToServer(packet);
    }

    /** Client: one-shot availability request (used when the menu was opened without the list). */
    public static void requestUsable() {
        PacketDistributor.sendToServer(new C2SRequestUsablePacket());
    }

    /** Server: answer a one-shot availability request. */
    public static void sendUsable(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new S2CUsableUpdatePacket(S2COpenCosmeticMenuPacket.usableFor(player)));
    }

    /** Asks the server to wear the cosmetic with the given registry id. */
    public static void sendSelectCosmetic(ServerPlayer player, String itemId) {
        PacketDistributor.sendToPlayer(player, new C2SSelectCosmeticPacket(itemId, ""));
    }

    /** Sends a client to server selection request (from the /cointcosmetics menu). */
    public static void sendSelectCosmeticFromClient(C2SSelectCosmeticPacket packet) {
        PacketDistributor.sendToServer(packet);
    }

    /** Asks the server to take off every worn cosmetic. */
    public static void requestUnequip() {
        PacketDistributor.sendToServer(new C2SUnequipPacket((String) null));
    }

    /** Asks the server to take off the cosmetic of one category. */
    public static void requestUnequip(CosmeticCategory category) {
        PacketDistributor.sendToServer(new C2SUnequipPacket(category.id()));
    }
}
