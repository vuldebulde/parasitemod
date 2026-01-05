package com.parasitemod.world.biome;

import com.parasitemod.ParasiteMod;
import com.parasitemod.atmosphere.WorldInfectionTracker;
import com.parasitemod.blocks.BlockInfectionHelper;
import com.parasitemod.core.init.ModBiomes;
import com.parasitemod.sounds.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashSet;
import java.util.Set;

/**
 * Handles converting chunks to Parasitic Wasteland biome
 * when 80%+ of blocks are infected
 *
 * Features:
 * - Periodic chunk scanning for infection percentage
 * - Automatic biome conversion at 80% threshold
 * - Persistent tracking of converted chunks
 * - Integration with WorldInfectionTracker
 */
@Mod.EventBusSubscriber(modid = ParasiteMod.MOD_ID)
public class BiomeConversionHandler extends SavedData {

    private static final String DATA_NAME = "parasitemod_biome_conversion";

    // Conversion threshold - 80% of blocks infected
    private static final float CONVERSION_THRESHOLD = 0.80f;

    // Sample size for infection check (don't check every block for performance)
    private static final int SAMPLE_SIZE = 64; // Check 64 random blocks per chunk

    // Tick interval for chunk scanning (every 5 seconds)
    private static final int SCAN_INTERVAL = 100; // 5 seconds

    // Converted chunks (persisted)
    private final Set<ChunkPos> convertedChunks = new HashSet<>();

    // Chunks queued for conversion
    private final Set<ChunkPos> conversionQueue = new HashSet<>();

    private BiomeConversionHandler() {
        super();
    }

    /**
     * Get or create BiomeConversionHandler for a level
     */
    public static BiomeConversionHandler get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
            new Factory<>(
                BiomeConversionHandler::new,
                BiomeConversionHandler::load,
                null
            ),
            DATA_NAME
        );
    }

    /**
     * Load from NBT
     */
    public static BiomeConvectionHandler load(CompoundTag nbt) {
        BiomeConversionHandler handler = new BiomeConversionHandler();

        // Load converted chunks
        ListTag convertedList = nbt.getList("ConvertedChunks", Tag.TAG_COMPOUND);
        for (Tag tag : convertedList) {
            CompoundTag chunkTag = (CompoundTag) tag;
            int x = chunkTag.getInt("X");
            int z = chunkTag.getInt("Z");
            handler.convertedChunks.add(new ChunkPos(x, z));
        }

        ParasiteMod.LOGGER.info("Loaded {} converted chunks", handler.convertedChunks.size());
        return handler;
    }

    @Override
    public CompoundTag save(CompoundTag nbt) {
        // Save converted chunks
        ListTag convertedList = new ListTag();
        for (ChunkPos pos : convertedChunks) {
            CompoundTag chunkTag = new CompoundTag();
            chunkTag.putInt("X", pos.x);
            chunkTag.putInt("Z", pos.z);
            convertedList.add(chunkTag);
        }
        nbt.put("ConvertedChunks", convertedList);

        return nbt;
    }

    /**
     * Tick event - periodically scan chunks for infection
     */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.dimension() != Level.OVERWORLD) continue;

            long time = level.getGameTime();
            if (time % SCAN_INTERVAL != 0) continue;

            BiomeConversionHandler handler = get(level);
            handler.tick(level, time);
        }
    }

    /**
     * Main tick - scan chunks and process conversions
     */
    public void tick(ServerLevel level, long currentTime) {
        // Process conversion queue
        processConversionQueue(level);

        // Scan for new chunks to convert (limit to 1 chunk per tick for performance)
        scanForInfectedChunks(level, currentTime);
    }

    /**
     * Scan loaded chunks for infection levels
     */
    private void scanForInfectedChunks(ServerLevel level, long currentTime) {
        // Only scan chunks near players
        for (var player : level.players()) {
            ChunkPos playerChunk = new ChunkPos(player.blockPosition());

            // Check 3x3 chunk area around player
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    ChunkPos checkPos = new ChunkPos(playerChunk.x + dx, playerChunk.z + dz);

                    // Skip if already converted
                    if (convertedChunks.contains(checkPos)) continue;

                    // Skip if already queued
                    if (conversionQueue.contains(checkPos)) continue;

                    // Check if chunk is loaded
                    if (!level.hasChunk(checkPos.x, checkPos.z)) continue;

                    // Scan chunk for infection
                    float infectionPercent = scanChunkInfection(level, checkPos);

                    if (infectionPercent >= CONVERSION_THRESHOLD) {
                        queueChunkForConversion(checkPos, infectionPercent);
                    }
                }
            }
        }
    }

    /**
     * Scan a chunk and calculate infection percentage
     */
    private float scanChunkInfection(ServerLevel level, ChunkPos chunkPos) {
        LevelChunk chunk = level.getChunk(chunkPos.x, chunkPos.z);

        int infectedCount = 0;
        int totalSamples = 0;

        // Sample random blocks in chunk
        for (int i = 0; i < SAMPLE_SIZE; i++) {
            // Random position in chunk
            int x = chunkPos.getMinBlockX() + level.random.nextInt(16);
            int z = chunkPos.getMinBlockZ() + level.random.nextInt(16);

            // Random Y level (focus on surface and caves)
            int y = level.random.nextInt(128) - 64; // Y -64 to 64

            BlockPos pos = new BlockPos(x, y, z);
            BlockState state = chunk.getBlockState(pos);

            // Check if block is infected
            if (BlockInfectionHelper.isInfected(state)) {
                infectedCount++;
            }

            totalSamples++;
        }

        return (float) infectedCount / totalSamples;
    }

    /**
     * Queue chunk for conversion
     */
    private void queueChunkForConversion(ChunkPos pos, float infectionPercent) {
        conversionQueue.add(pos);
        ParasiteMod.LOGGER.info("Chunk {} queued for biome conversion ({:.1f}% infected)",
            pos, infectionPercent * 100);
        setDirty();
    }

    /**
     * Play corruption start sound at chunk center
     */
    private void playCorruptionStartSound(ServerLevel level, ChunkPos pos) {
        BlockPos centerPos = pos.getMiddleBlockPosition(64);
        level.playSound(
            null,
            centerPos,
            ModSounds.CHUNK_CORRUPTION_START.get(),
            net.minecraft.sounds.SoundSource.AMBIENT,
            1.0f,
            0.7f
        );
    }

    /**
     * Process chunks queued for conversion
     */
    private void processConversionQueue(ServerLevel level) {
        if (conversionQueue.isEmpty()) return;

        // Convert one chunk per tick to avoid lag
        ChunkPos convertPos = conversionQueue.iterator().next();
        conversionQueue.remove(convertPos);

        convertChunkBiome(level, convertPos);
    }

    /**
     * Convert a chunk's biome to Parasitic Wasteland
     */
    private void convertChunkBiome(ServerLevel level, ChunkPos chunkPos) {
        if (!level.hasChunk(chunkPos.x, chunkPos.z)) return;

        LevelChunk chunk = level.getChunk(chunkPos.x, chunkPos.z);

        // Get wasteland biome holder
        Holder<Biome> wastelandBiome = level.registryAccess()
            .registryOrThrow(net.minecraft.core.registries.Registries.BIOME)
            .getHolderOrThrow(ModBiomes.PARASITIC_WASTELAND_KEY);

        // Convert all biome sections in chunk
        for (int sectionIndex = chunk.getMinSection(); sectionIndex < chunk.getMaxSection(); sectionIndex++) {
            var section = chunk.getSection(chunk.getSectionIndexFromSectionY(sectionIndex));

            // Replace biome palette with wasteland
            // Note: This is a simplified approach - actual implementation may need more work
            // depending on exact Minecraft version API
            try {
                // Access biome data and fill with wasteland biome
                var biomes = section.getBiomes();
                for (int x = 0; x < 4; x++) {
                    for (int y = 0; y < 4; y++) {
                        for (int z = 0; z < 4; z++) {
                            biomes.getAndSet(x, y, z, wastelandBiome);
                        }
                    }
                }
            } catch (Exception e) {
                ParasiteMod.LOGGER.error("Failed to convert biome in chunk {}: {}", chunkPos, e.getMessage());
            }
        }

        // Mark chunk as modified
        chunk.setUnsaved(true);

        // Mark as converted
        convertedChunks.add(chunkPos);
        setDirty();

        // Notify tracker
        WorldInfectionTracker tracker = WorldInfectionTracker.get(level);
        tracker.onChunkConverted(chunkPos);

        ParasiteMod.LOGGER.info("Converted chunk {} to Parasitic Wasteland!", chunkPos);

        // Play corruption complete sound
        BlockPos centerPos = chunkPos.getMiddleBlockPosition(64);
        level.playSound(
            null,
            centerPos,
            ModSounds.CHUNK_CORRUPTION_COMPLETE.get(),
            net.minecraft.sounds.SoundSource.AMBIENT,
            1.2f,
            0.8f
        );

        // Notify nearby players
        notifyPlayersOfConversion(level, chunkPos);

        // Send chunk update to clients
        level.getChunkSource().chunkMap.getPlayers(chunkPos, false).forEach(player -> {
            player.connection.send(chunk.getPacketToSend());
        });
    }

    /**
     * Send ominous message to players near conversion
     */
    private void notifyPlayersOfConversion(ServerLevel level, ChunkPos chunkPos) {
        BlockPos centerPos = chunkPos.getMiddleBlockPosition(64);

        level.players().forEach(player -> {
            double distance = player.distanceToSqr(centerPos.getX(), player.getY(), centerPos.getZ());

            // Within 128 blocks
            if (distance < 128 * 128) {
                player.sendSystemMessage(
                    net.minecraft.network.chat.Component.literal("The land around you withers and dies...")
                        .withStyle(net.minecraft.ChatFormatting.DARK_PURPLE)
                );
            }
        });
    }

    /**
     * Check if a chunk has been converted
     */
    public boolean isConverted(ChunkPos pos) {
        return convertedChunks.contains(pos);
    }

    /**
     * Get number of converted chunks
     */
    public int getConvertedChunkCount() {
        return convertedChunks.size();
    }

    /**
     * Manually queue a chunk for conversion (for testing)
     */
    public void forceConvertChunk(ServerLevel level, ChunkPos pos) {
        if (!convertedChunks.contains(pos)) {
            queueChunkForConversion(pos, 1.0f);
        }
    }
}
