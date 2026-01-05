package com.parasitemod.atmosphere;

import com.parasitemod.infection.MutationTier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Random;

/**
 * Manages atmospheric chat messages based on infection state
 * Provides psychological horror through text
 */
public class InfectionMessages {
    private static final Random RANDOM = new Random();

    // Phase 0: Paranoia messages (environmental corruption)
    private static final String[] PARANOIA_MESSAGES = {
        "You feel watched...",
        "Something is wrong here...",
        "The air feels heavy...",
        "Did you hear that?",
        "Your skin crawls...",
        "Shadows move at the corner of your vision...",
        "Everything seems... off...",
        "You can't shake the feeling of dread...",
        "The silence is deafening...",
        "Something is coming...",
        "The world feels wrong...",
        "Reality bends at the edges...",
        "Whispers echo in the distance...",
        "Time feels stretched..."
    };

    // Phase 1: Early infection messages
    private static final String[] INFECTION_MESSAGES = {
        "You don't feel well...",
        "Your vision blurs momentarily...",
        "Something is growing inside you...",
        "Your thoughts feel foggy...",
        "You hear whispers in your mind...",
        "The infection spreads through you...",
        "Your body tingles strangely...",
        "Reality seems to shift...",
        "Colors look wrong...",
        "Your heartbeat sounds too loud...",
        "Everything tastes metallic...",
        "The parasite takes root..."
    };

    // Phase 2: Degradation messages
    private static final String[] DEGRADATION_MESSAGES = {
        "Food tastes like ash...",
        "Your body feels wrong...",
        "Healing doesn't work like it used to...",
        "You're changing...",
        "Your hunger is insatiable...",
        "Pain means nothing anymore...",
        "Your flesh reshapes itself...",
        "You barely recognize yourself...",
        "Something moves beneath your skin...",
        "Your bones ache...",
        "The mutation accelerates...",
        "You're becoming something else..."
    };

    // Phase 3: Transformation messages
    private static final String[] TRANSFORMATION_MESSAGES = {
        "You are not yourself anymore...",
        "The parasite guides you...",
        "Your old life seems like a dream...",
        "Humanity slips away...",
        "You hunger for infection...",
        "The hive mind calls...",
        "Your purpose is clear...",
        "Spread. Infect. Consume.",
        "You see through different eyes...",
        "The world is your host..."
    };

    // Phase 4-5: Apocalypse messages
    private static final String[] APOCALYPSE_MESSAGES = {
        "You are one with the parasite.",
        "The old world is dead.",
        "All will be infected.",
        "Resistance is futile.",
        "You are legion.",
        "The hive mind is absolute.",
        "Perfection through infection.",
        "The parasite is eternal.",
        "There is no escape.",
        "Welcome to the new world."
    };

    /**
     * Send a random message based on world infection phase
     * For environmental corruption (Phase 0)
     */
    public static void sendEnvironmentalMessage(ServerPlayer player, InfectionPhase phase) {
        if (phase == InfectionPhase.CLEAN) {
            return;
        }

        // Only send paranoia messages for corruption phases
        if (phase.getTierEquivalent() == 0) {
            String message = PARANOIA_MESSAGES[RANDOM.nextInt(PARANOIA_MESSAGES.length)];
            sendFormattedMessage(player, message, ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC);
        }
    }

    /**
     * Send a random message based on player infection tier
     */
    public static void sendPlayerInfectionMessage(ServerPlayer player, MutationTier tier) {
        String message = switch (tier) {
            case HEALTHY -> null;
            case EXPOSED, INFECTED -> INFECTION_MESSAGES[RANDOM.nextInt(INFECTION_MESSAGES.length)];
            case MUTATING -> DEGRADATION_MESSAGES[RANDOM.nextInt(DEGRADATION_MESSAGES.length)];
            case TRANSFORMED -> TRANSFORMATION_MESSAGES[RANDOM.nextInt(TRANSFORMATION_MESSAGES.length)];
            case FULLY_PARASITIC -> APOCALYPSE_MESSAGES[RANDOM.nextInt(APOCALYPSE_MESSAGES.length)];
        };

        if (message != null) {
            ChatFormatting color = switch (tier) {
                case EXPOSED, INFECTED -> ChatFormatting.DARK_PURPLE;
                case MUTATING -> ChatFormatting.DARK_RED;
                case TRANSFORMED -> ChatFormatting.RED;
                case FULLY_PARASITIC -> ChatFormatting.LIGHT_PURPLE;
                default -> ChatFormatting.GRAY;
            };

            sendFormattedMessage(player, message, color, ChatFormatting.ITALIC);
        }
    }

    /**
     * Send phase transition message when player tier changes
     */
    public static void sendTierChangeMessage(ServerPlayer player, MutationTier oldTier, MutationTier newTier) {
        String message = switch (newTier) {
            case EXPOSED -> "Something feels wrong...";
            case INFECTED -> "The infection takes hold...";
            case MUTATING -> "Your body begins to change...";
            case TRANSFORMED -> "The transformation is nearly complete...";
            case FULLY_PARASITIC -> "You are no longer human.";
            default -> null;
        };

        if (message != null) {
            sendFormattedMessage(player, message, ChatFormatting.DARK_RED, ChatFormatting.BOLD);
        }
    }

    /**
     * Send world phase transition message to all players
     */
    public static void sendWorldPhaseMessage(ServerPlayer player, InfectionPhase newPhase) {
        String message = switch (newPhase) {
            case CORRUPTION_RARE -> "The world feels different...";
            case CORRUPTION_UNCOMMON -> "Something is spreading...";
            case CORRUPTION_COMMON -> "The infection is everywhere...";
            case CORRUPTION_SEVERE -> "Reality is breaking down...";
            case EARLY_INFECTION -> "The parasite has awakened.";
            case MOB_TRANSFORMATION -> "The creatures are changing...";
            case WORLD_CORRUPTION -> "The world itself is infected.";
            case APOCALYPSE -> "THE PARASITE HAS WON.";
            default -> null;
        };

        if (message != null) {
            ChatFormatting color = newPhase.getTierEquivalent() >= 3 ?
                ChatFormatting.RED : ChatFormatting.DARK_PURPLE;
            ChatFormatting style = newPhase == InfectionPhase.APOCALYPSE ?
                ChatFormatting.BOLD : ChatFormatting.ITALIC;

            sendFormattedMessage(player, message, color, style);
        }
    }

    /**
     * Send formatted message to player
     */
    private static void sendFormattedMessage(ServerPlayer player, String message,
                                            ChatFormatting color, ChatFormatting style) {
        Component component = Component.literal(message)
            .withStyle(color)
            .withStyle(style);

        player.sendSystemMessage(component);
    }

    /**
     * Get a random message from a category (for debugging/testing)
     */
    public static String getRandomMessage(MessageCategory category) {
        return switch (category) {
            case PARANOIA -> PARANOIA_MESSAGES[RANDOM.nextInt(PARANOIA_MESSAGES.length)];
            case INFECTION -> INFECTION_MESSAGES[RANDOM.nextInt(INFECTION_MESSAGES.length)];
            case DEGRADATION -> DEGRADATION_MESSAGES[RANDOM.nextInt(DEGRADATION_MESSAGES.length)];
            case TRANSFORMATION -> TRANSFORMATION_MESSAGES[RANDOM.nextInt(TRANSFORMATION_MESSAGES.length)];
            case APOCALYPSE -> APOCALYPSE_MESSAGES[RANDOM.nextInt(APOCALYPSE_MESSAGES.length)];
        };
    }

    public enum MessageCategory {
        PARANOIA,
        INFECTION,
        DEGRADATION,
        TRANSFORMATION,
        APOCALYPSE
    }
}
