package com.parasitemod.network;

import com.parasitemod.atmosphere.InfectionPhase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Packet for syncing infection phase from server to client
 * Sent when:
 * - Player joins the server
 * - Infection phase changes
 * - Player changes dimensions
 *
 * Allows client-side rendering (sky color, fog) to use accurate phase data
 */
public class WorldInfectionSyncPacket {

    private final int phaseOrdinal;
    private final int infectedMobs;
    private final int infectedPlayers;
    private final int infectedBlocks;
    private final int convertedChunks;
    private final double infectionPercentage;

    /**
     * Constructor for creating packet
     */
    public WorldInfectionSyncPacket(InfectionPhase phase, int infectedMobs, int infectedPlayers,
                                   int infectedBlocks, int convertedChunks, double infectionPercentage) {
        this.phaseOrdinal = phase.ordinal();
        this.infectedMobs = infectedMobs;
        this.infectedPlayers = infectedPlayers;
        this.infectedBlocks = infectedBlocks;
        this.convertedChunks = convertedChunks;
        this.infectionPercentage = infectionPercentage;
    }

    /**
     * Encode packet to buffer
     */
    public void encode(FriendlyByteBuf buf) {
        buf.writeInt(phaseOrdinal);
        buf.writeInt(infectedMobs);
        buf.writeInt(infectedPlayers);
        buf.writeInt(infectedBlocks);
        buf.writeInt(convertedChunks);
        buf.writeDouble(infectionPercentage);
    }

    /**
     * Decode packet from buffer
     */
    public static WorldInfectionSyncPacket decode(FriendlyByteBuf buf) {
        int phaseOrdinal = buf.readInt();
        int infectedMobs = buf.readInt();
        int infectedPlayers = buf.readInt();
        int infectedBlocks = buf.readInt();
        int convertedChunks = buf.readInt();
        double infectionPercentage = buf.readDouble();

        InfectionPhase phase = InfectionPhase.values()[phaseOrdinal];

        return new WorldInfectionSyncPacket(phase, infectedMobs, infectedPlayers,
                                           infectedBlocks, convertedChunks, infectionPercentage);
    }

    /**
     * Handle packet on client side
     */
    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context ctx = contextSupplier.get();
        ctx.enqueueWork(() -> {
            // Update client-side infection data
            ClientInfectionData.setCurrentPhase(getPhase());
            ClientInfectionData.setInfectedMobs(infectedMobs);
            ClientInfectionData.setInfectedPlayers(infectedPlayers);
            ClientInfectionData.setInfectedBlocks(infectedBlocks);
            ClientInfectionData.setConvertedChunks(convertedChunks);
            ClientInfectionData.setInfectionPercentage(infectionPercentage);
        });
        ctx.setPacketHandled(true);
    }

    /**
     * Get the infection phase from ordinal
     */
    public InfectionPhase getPhase() {
        if (phaseOrdinal >= 0 && phaseOrdinal < InfectionPhase.values().length) {
            return InfectionPhase.values()[phaseOrdinal];
        }
        return InfectionPhase.CLEAN;
    }

    /**
     * Getters
     */
    public int getInfectedMobs() {
        return infectedMobs;
    }

    public int getInfectedPlayers() {
        return infectedPlayers;
    }

    public int getInfectedBlocks() {
        return infectedBlocks;
    }

    public int getConvertedChunks() {
        return convertedChunks;
    }

    public double getInfectionPercentage() {
        return infectionPercentage;
    }
}
