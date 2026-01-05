package com.parasitemod.hivemind;

import com.parasitemod.hivemind.commands.HiveMindCommand;
import com.parasitemod.infection.InfectionHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Coordinates infected mobs by sending and managing commands from Hive Mind
 * Central command & control system
 */
public class MobCoordinator {
    // Active commands per mob (UUID -> Command)
    private final Map<UUID, HiveMindCommand> activeCommands = new ConcurrentHashMap<>();

    // Command queue for mobs not yet found
    private final Map<UUID, Queue<HiveMindCommand>> commandQueue = new ConcurrentHashMap<>();

    // Group tracking for coordinated attacks
    private final Map<String, Set<UUID>> groups = new HashMap<>();

    /**
     * Send a command to a specific mob
     */
    public void sendCommand(Mob mob, HiveMindCommand command) {
        if (mob == null || command == null) {
            return;
        }

        UUID mobId = mob.getUUID();

        // Check priority - only override if new command has higher priority
        HiveMindCommand existing = activeCommands.get(mobId);
        if (existing != null && existing.getPriority() > command.getPriority()) {
            // Queue for later
            commandQueue.computeIfAbsent(mobId, k -> new LinkedList<>()).offer(command);
            return;
        }

        // Complete old command
        if (existing != null) {
            existing.onComplete(mob);
        }

        // Set new command
        activeCommands.put(mobId, command);
        System.out.println("[MobCoordinator] Sent " + command.getCommandType() + " to mob " + mobId);
    }

    /**
     * Send command to all mobs in a group
     */
    public void sendGroupCommand(String groupId, HiveMindCommand command, ServerLevel level) {
        Set<UUID> groupMembers = groups.get(groupId);
        if (groupMembers == null || groupMembers.isEmpty()) {
            return;
        }

        int sentCount = 0;
        for (UUID mobId : groupMembers) {
            Mob mob = findMobById(mobId, level);
            if (mob != null) {
                sendCommand(mob, command);
                sentCount++;
            }
        }

        System.out.println("[MobCoordinator] Sent group command to " + sentCount + " mobs in group " + groupId);
    }

    /**
     * Create a group of mobs for coordinated actions
     */
    public void createGroup(String groupId, List<Mob> mobs) {
        Set<UUID> memberIds = new HashSet<>();
        for (Mob mob : mobs) {
            memberIds.add(mob.getUUID());
        }
        groups.put(groupId, memberIds);
        System.out.println("[MobCoordinator] Created group " + groupId + " with " + memberIds.size() + " mobs");
    }

    /**
     * Add mob to existing group
     */
    public void addToGroup(String groupId, Mob mob) {
        groups.computeIfAbsent(groupId, k -> new HashSet<>()).add(mob.getUUID());
    }

    /**
     * Remove mob from group
     */
    public void removeFromGroup(String groupId, UUID mobId) {
        Set<UUID> group = groups.get(groupId);
        if (group != null) {
            group.remove(mobId);
            if (group.isEmpty()) {
                groups.remove(groupId);
            }
        }
    }

    /**
     * Update all active commands
     * Called every tick
     */
    public void tick(ServerLevel level) {
        // Execute active commands
        Iterator<Map.Entry<UUID, HiveMindCommand>> it = activeCommands.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, HiveMindCommand> entry = it.next();
            UUID mobId = entry.getKey();
            HiveMindCommand command = entry.getValue();

            // Find mob
            Mob mob = findMobById(mobId, level);
            if (mob == null || !mob.isAlive()) {
                // Mob dead or not found
                command.onComplete(mob);
                it.remove();
                cleanupMob(mobId);
                continue;
            }

            // Check if command still valid
            if (!command.isValid(mob)) {
                // Command expired or completed
                command.onComplete(mob);
                it.remove();

                // Check queue for next command
                Queue<HiveMindCommand> queue = commandQueue.get(mobId);
                if (queue != null && !queue.isEmpty()) {
                    HiveMindCommand nextCommand = queue.poll();
                    sendCommand(mob, nextCommand);
                }
                continue;
            }

            // Execute command
            command.execute(mob);
        }
    }

    /**
     * Find infected mob that should be receiving commands
     */
    public List<Mob> findCommandableMobs(ServerLevel level) {
        List<Mob> commandable = new ArrayList<>();

        // Find all infected mobs with tier 3+
        for (Mob mob : level.getAllEntities()) {
            if (!(mob instanceof Mob)) {
                continue;
            }

            // Check if infected and can spread (tier 3+)
            if (InfectionHelper.canSpreadInfection(mob)) {
                commandable.add(mob);
            }
        }

        return commandable;
    }

    /**
     * Find mob by UUID
     */
    private Mob findMobById(UUID mobId, ServerLevel level) {
        for (net.minecraft.world.entity.Entity entity : level.getAllEntities()) {
            if (entity.getUUID().equals(mobId) && entity instanceof Mob mob) {
                return mob;
            }
        }
        return null;
    }

    /**
     * Cleanup data for dead/removed mob
     */
    private void cleanupMob(UUID mobId) {
        activeCommands.remove(mobId);
        commandQueue.remove(mobId);

        // Remove from all groups
        for (Set<UUID> group : groups.values()) {
            group.remove(mobId);
        }
    }

    /**
     * Get active command for a mob
     */
    public HiveMindCommand getActiveCommand(UUID mobId) {
        return activeCommands.get(mobId);
    }

    /**
     * Cancel all commands for a mob
     */
    public void cancelCommands(Mob mob) {
        UUID mobId = mob.getUUID();
        HiveMindCommand command = activeCommands.remove(mobId);
        if (command != null) {
            command.onComplete(mob);
        }
        commandQueue.remove(mobId);
    }

    /**
     * Get total number of mobs under command
     */
    public int getCommandedMobCount() {
        return activeCommands.size();
    }

    /**
     * Get total number of active groups
     */
    public int getGroupCount() {
        return groups.size();
    }

    /**
     * Clear all commands and groups
     */
    public void clear() {
        activeCommands.clear();
        commandQueue.clear();
        groups.clear();
    }
}
