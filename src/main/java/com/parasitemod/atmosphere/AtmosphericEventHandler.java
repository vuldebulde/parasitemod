package com.parasitemod.atmosphere;

import com.parasitemod.infection.InfectionHelper;
import com.parasitemod.infection.MutationTier;
import com.parasitemod.sounds.WhisperSoundHandler;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.tick.PlayerTickEvent;
import net.minecraftforge.event.tick.ServerTickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Event handler for atmospheric infection effects
 * Integrates WorldInfectionTracker, PlayerInfectionEffects, and InfectionMessages
 */
@Mod.EventBusSubscriber
public class AtmosphericEventHandler {
    // Track last environmental message time per player
    private static final Map<UUID, Long> lastEnvironmentalMessage = new HashMap<>();
    private static final int ENVIRONMENTAL_MESSAGE_MIN_INTERVAL = 2400; // 2 minutes
    private static final int ENVIRONMENTAL_MESSAGE_MAX_INTERVAL = 6000; // 5 minutes

    // Track last world phase check
    private static final Map<ServerLevel, InfectionPhase> lastWorldPhase = new HashMap<>();

    /**
     * Server tick - update world infection tracker
     */
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Pre event) {
        // Update world infection tracker for all dimensions
        for (ServerLevel level : event.getServer().getAllLevels()) {
            WorldInfectionTracker tracker = WorldInfectionTracker.get(level);
            tracker.tick(level);

            // Check for phase changes
            checkWorldPhaseChange(level, tracker);

            // Handle torch flickering (Phase 0 effect)
            InfectionPhase phase = tracker.getCurrentPhase();
            long currentTime = level.getGameTime();
            TorchFlickerHandler.tick(level, phase, currentTime);
        }
    }

    /**
     * Player tick - apply player infection effects
     */
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ServerLevel level = (ServerLevel) player.level();
        long currentTime = level.getGameTime();

        // Apply player infection effects
        PlayerInfectionEffects.tick(player, currentTime);

        // Play atmospheric horror sounds
        WhisperSoundHandler.tick(player, level, currentTime);

        // Send environmental messages based on world phase
        sendEnvironmentalMessages(player, level, currentTime);

        // Play distorted weather sounds if raining
        if (level.isRaining()) {
            WhisperSoundHandler.playDistortedWeatherSound(player, true);
        }

        // Apply health cap
        applyHealthCap(player);
    }

    /**
     * Food consumption - modify saturation
     */
    @SubscribeEvent
    public static void onFoodEaten(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        ItemStack food = event.getItem();
        FoodProperties foodProps = food.getItem().getFoodProperties(food, player);

        if (foodProps == null) {
            return;
        }

        // Get modified food properties
        FoodProperties modified = PlayerInfectionEffects.modifyFoodProperties(player, foodProps);

        // Calculate saturation reduction
        float originalSaturation = foodProps.saturation() * foodProps.nutrition() * 2.0f;
        float modifiedSaturation = modified.saturation() * modified.nutrition() * 2.0f;
        float reduction = originalSaturation - modifiedSaturation;

        // Apply reduction by removing saturation
        if (reduction > 0) {
            player.getFoodData().setSaturation(
                Math.max(0, player.getFoodData().getSaturationLevel() - reduction)
            );
        }

        // Send message about food tasting wrong
        MutationTier tier = InfectionHelper.getMutationTier(player);
        if (tier.ordinal() >= MutationTier.MUTATING.ordinal() && player.getRandom().nextFloat() < 0.3f) {
            if (player instanceof ServerPlayer serverPlayer) {
                InfectionMessages.sendPlayerInfectionMessage(serverPlayer, tier);
            }
        }
    }

    /**
     * Healing - reduce effectiveness
     */
    @SubscribeEvent
    public static void onPlayerHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        float originalAmount = event.getAmount();
        float modifiedAmount = PlayerInfectionEffects.modifyHealAmount(player, originalAmount);

        // Set reduced heal amount
        event.setAmount(modifiedAmount);
    }

    /**
     * Player login - sync infection data
     */
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ServerLevel level = (ServerLevel) player.level();
        WorldInfectionTracker tracker = WorldInfectionTracker.get(level);

        // Sync current infection data to newly joined player
        tracker.syncToPlayer(player);
    }

    /**
     * Player changed dimension - sync infection data for new dimension
     */
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        ServerLevel level = (ServerLevel) player.level();
        WorldInfectionTracker tracker = WorldInfectionTracker.get(level);

        // Sync infection data for new dimension
        tracker.syncToPlayer(player);
    }

    /**
     * Player logout - cleanup data
     */
    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        PlayerInfectionEffects.clearPlayerData(player.getUUID());
        WhisperSoundHandler.clearPlayerData(player.getUUID());
        lastEnvironmentalMessage.remove(player.getUUID());
    }

    /**
     * Check for world phase changes and broadcast messages
     */
    private static void checkWorldPhaseChange(ServerLevel level, WorldInfectionTracker tracker) {
        InfectionPhase currentPhase = tracker.getCurrentPhase();
        InfectionPhase lastPhase = lastWorldPhase.get(level);

        if (lastPhase == null) {
            lastWorldPhase.put(level, currentPhase);
            return;
        }

        // Phase changed - broadcast to all players
        if (currentPhase != lastPhase) {
            for (ServerPlayer player : level.players()) {
                InfectionMessages.sendWorldPhaseMessage(player, currentPhase);
            }

            lastWorldPhase.put(level, currentPhase);
        }
    }

    /**
     * Send environmental corruption messages to players
     */
    private static void sendEnvironmentalMessages(ServerPlayer player, ServerLevel level, long currentTime) {
        WorldInfectionTracker tracker = WorldInfectionTracker.get(level);
        InfectionPhase phase = tracker.getCurrentPhase();

        // Only send for corruption phases (Phase 0)
        if (phase.getTierEquivalent() != 0) {
            return;
        }

        UUID playerId = player.getUUID();
        Long lastMessage = lastEnvironmentalMessage.get(playerId);

        // Calculate random interval between min and max
        int minInterval = ENVIRONMENTAL_MESSAGE_MIN_INTERVAL;
        int maxInterval = ENVIRONMENTAL_MESSAGE_MAX_INTERVAL;
        int randomInterval = minInterval + player.getRandom().nextInt(maxInterval - minInterval);

        // Check if enough time has passed
        if (lastMessage != null && currentTime - lastMessage < randomInterval) {
            return;
        }

        // Check probability based on phase
        if (phase.shouldTriggerEffect()) {
            InfectionMessages.sendEnvironmentalMessage(player, phase);
            lastEnvironmentalMessage.put(playerId, currentTime);
        }
    }

    /**
     * Apply health cap to infected players
     */
    private static void applyHealthCap(ServerPlayer player) {
        if (!PlayerInfectionEffects.shouldCapHealth(player)) {
            return;
        }

        float maxHealth = PlayerInfectionEffects.getMaxHealth(player);
        double capPercentage = PlayerInfectionEffects.getHealthCapPercentage(player);
        float healthCap = (float) (maxHealth * capPercentage);

        // If player health exceeds cap, set to cap
        if (player.getHealth() > healthCap) {
            player.setHealth(healthCap);
        }
    }

    /**
     * Get world infection tracker for debugging
     */
    public static WorldInfectionTracker getTracker(ServerLevel level) {
        return WorldInfectionTracker.get(level);
    }
}
