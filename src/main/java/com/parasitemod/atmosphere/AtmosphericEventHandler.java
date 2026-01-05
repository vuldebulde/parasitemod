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
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Event handler for atmospheric infection effects
 * Integrates WorldInfectionTracker, PlayerInfectionEffects, and InfectionMessages
 *
 * TODO: Fix for Minecraft 1.21 - ServerTickEvent and PlayerTickEvent have been moved/changed
 * The tick events need to be updated to use the new event system
 */
@Mod.EventBusSubscriber
public class AtmosphericEventHandler {
    // Track last environmental message time per player
    private static final Map<UUID, Long> lastEnvironmentalMessage = new HashMap<>();
    private static final int ENVIRONMENTAL_MESSAGE_MIN_INTERVAL = 2400; // 2 minutes
    private static final int ENVIRONMENTAL_MESSAGE_MAX_INTERVAL = 6000; // 5 minutes

    // Track last world phase check
    private static final Map<ServerLevel, InfectionPhase> lastWorldPhase = new HashMap<>();

    // TODO: Implement ServerTickEvent handler for Minecraft 1.21
    // This should update WorldInfectionTracker and TorchFlickerHandler

    // TODO: Implement PlayerTickEvent handler for Minecraft 1.21
    // This should apply PlayerInfectionEffects and WhisperSoundHandler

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

        // Reduce saturation directly
        if (reduction > 0) {
            player.getFoodData().setSaturation(
                Math.max(0, player.getFoodData().getSaturationLevel() - reduction)
            );
        }
    }

    /**
     * Healing - reduce healing effectiveness based on infection tier
     */
    @SubscribeEvent
    public static void onPlayerHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        // Get infection tier
        MutationTier tier = InfectionHelper.getInfectionTier(player);

        // Reduce healing based on tier
        float healAmount = event.getAmount();
        float modifier = PlayerInfectionEffects.getHealingModifier(tier);

        event.setAmount(healAmount * modifier);
    }

    /**
     * Player respawn - keep infection status
     */
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        // Infection persists through death
        // Data is stored in capability, which persists automatically
    }

    /**
     * Get world infection tracker for debugging
     */
    public static WorldInfectionTracker getTracker(ServerLevel level) {
        return WorldInfectionTracker.get(level);
    }
}
