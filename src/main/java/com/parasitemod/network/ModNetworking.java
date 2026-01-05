package com.parasitemod.network;

import com.parasitemod.ParasiteMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * Network channel registration for client-server communication
 */
public class ModNetworking {

    private static final String PROTOCOL_VERSION = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
        new ResourceLocation(ParasiteMod.MOD_ID, "main"),
        () -> PROTOCOL_VERSION,
        PROTOCOL_VERSION::equals,
        PROTOCOL_VERSION::equals
    );

    private static int packetId = 0;

    private static int nextId() {
        return packetId++;
    }

    /**
     * Register all packets
     * Called during mod initialization
     */
    public static void registerPackets() {
        // Register WorldInfectionSyncPacket (Server -> Client)
        CHANNEL.messageBuilder(WorldInfectionSyncPacket.class, nextId(), NetworkDirection.PLAY_TO_CLIENT)
            .encoder(WorldInfectionSyncPacket::encode)
            .decoder(WorldInfectionSyncPacket::decode)
            .consumerMainThread(WorldInfectionSyncPacket::handle)
            .add();

        ParasiteMod.LOGGER.info("Registered network packets");
    }

    /**
     * Send infection sync packet to a specific player
     */
    public static void sendToPlayer(WorldInfectionSyncPacket packet, ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    /**
     * Send infection sync packet to all players
     */
    public static void sendToAllPlayers(WorldInfectionSyncPacket packet) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), packet);
    }

    /**
     * Send infection sync packet to all players in a dimension
     */
    public static void sendToDimension(WorldInfectionSyncPacket packet, net.minecraft.server.level.ServerLevel level) {
        CHANNEL.send(PacketDistributor.DIMENSION.with(() -> level.dimension()), packet);
    }
}
