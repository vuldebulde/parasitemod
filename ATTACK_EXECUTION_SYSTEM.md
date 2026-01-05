# Attack Execution System Documentation

## Overview

The Attack Execution System is the complete implementation of the Hive Mind's ability to learn from player behavior, plan strategic attacks, and execute coordinated mob assaults. This system closes the loop from intelligence gathering to actual combat.

## Architecture

### Component Diagram

```
Scout Entities
    ↓ (submit reports)
ParasiteHiveMind
    ↓ (analyze behavior)
PlayerBehaviorData
    ↓ (detect patterns)
AttackPlan
    ↓ (execute)
AttackExecutor
    ↓ (spawn & command)
MobCoordinator
    ↓ (control)
HiveMindCommands → Infected Mobs
```

## System Components

### 1. HiveMindCommand Interface
**Location:** `com.parasitemod.hivemind.commands.HiveMindCommand`

Base interface for all mob commands with priority system.

```java
public interface HiveMindCommand {
    void execute(Mob mob);           // Execute command logic
    boolean isValid(Mob mob);        // Check if command is still valid
    int getPriority();               // 0-10, higher = more important
    String getCommandType();         // Command identifier
    void onComplete(Mob mob);        // Cleanup when command ends
}
```

**Priority Levels:**
- 9: AttackTargetCommand (combat)
- 8: BlockAreaCommand (strategic positioning)
- 7: MoveToCommand (general movement)
- 6: GroupUpCommand (coordination)

### 2. Command Implementations

#### MoveToCommand
- **Purpose:** Navigate mob to specific position
- **Priority:** 7
- **Duration:** 5 minutes (6000 ticks)
- **Completion:** Arrives within 2 blocks or expires

#### BlockAreaCommand
- **Purpose:** Guard and patrol an area
- **Priority:** 8
- **Duration:** 10 minutes (12000 ticks)
- **Behavior:** Patrols within radius, sets aggressive mode
- **Use Case:** Blocking escape routes

#### AttackTargetCommand
- **Purpose:** Hunt and attack specific entity by UUID
- **Priority:** 9 (highest)
- **Duration:** 5 minutes (6000 ticks)
- **Behavior:** Sets target, enables aggressive mode, pursues
- **Completion:** Target dies or command expires

#### GroupUpCommand
- **Purpose:** Rally multiple mobs to convergence point
- **Priority:** 6
- **Duration:** 2.5 minutes (3000 ticks)
- **Behavior:** Fast movement (1.3 speed), wait when arrived
- **Use Case:** Coordinating group attacks

### 3. MobCoordinator
**Location:** `com.parasitemod.hivemind.MobCoordinator`

Central command & control system that manages all mob commands.

**Key Features:**
- **Priority Queue:** Higher priority commands override lower ones
- **Command Queue:** Queued commands execute when current command completes
- **Group Management:** Coordinate multiple mobs simultaneously
- **Automatic Cleanup:** Removes dead/invalid mobs

**Main Methods:**
```java
sendCommand(Mob mob, HiveMindCommand command)
    → Sends command to individual mob, respects priority

sendGroupCommand(String groupId, HiveMindCommand command, ServerLevel level)
    → Sends command to all mobs in group

createGroup(String groupId, List<Mob> mobs)
    → Creates mob group for coordinated actions

tick(ServerLevel level)
    → Executes all active commands, processes queues, cleans up
```

**Command Priority Logic:**
1. Check if mob has active command
2. If new command has lower priority → queue it
3. If new command has higher priority → complete old, execute new
4. When command completes → check queue for next command

### 4. AttackExecutor
**Location:** `com.parasitemod.hivemind.AttackExecutor`

Executes attack plans by spawning mobs and issuing commands.

**Execution Flow:**
1. Read AttackPlan (target location, blocking positions, strategy)
2. Spawn mobs at strategic locations
3. Create mob group for coordination
4. Issue initial commands (BlockArea for blockers, GroupUp for rally)
5. Track attack progress
6. Transition to attack phase after rally (2.5 minutes)
7. Issue AttackTargetCommand to group
8. Complete after 10 minutes or all mobs dead

**Mob Spawning Strategy:**
- 40% Parasitic Zombies (custom entity)
- 60% Infected vanilla mobs (Zombie, Skeleton, Spider, Cave Spider)
- All vanilla mobs set to Tier 5 (Fully Parasitic)
- Spawn in circular distribution 15-25 blocks from target

**Mob Count by Strategy:**
- RECONNAISSANCE: 2 mobs
- AMBUSH: 5 mobs
- FRONTAL_ASSAULT: 8 mobs
- BLOCK_ESCAPE: 6 mobs
- SIEGE_BASE: 12 mobs
- COORDINATED_STRIKE: 10 mobs
- ATTRITION: 15 mobs

**Position Finding:**
- Uses circular distribution (random angle, random distance)
- Scans vertically to find ground level
- Requires solid block + 2 air blocks above
- 10 attempts, fallback to target location

### 5. Integration with ParasiteHiveMind

**Updated Methods:**

#### coordinateMobs(ServerLevel level)
```java
private void coordinateMobs(ServerLevel level) {
    // Tick all active commands
    mobCoordinator.tick(level);

    // Execute new attack plans
    for (AttackPlan plan : activePlans.values()) {
        if (plan.getCurrentPhase() == PREPARING && !plan.isExecuted()) {
            attackExecutor.executeAttackPlan(plan, level);
        }

        // Update ongoing attacks
        if (plan.isExecuted() && plan.getCurrentPhase() != COMPLETED) {
            attackExecutor.updateAttack(plan, level);
        }
    }
}
```

#### createAttackPlan(PlayerBehaviorData data, ServerLevel level)
Enhanced to:
- Detect escape routes and add blocking positions
- Identify base locations for siege attacks
- Fallback to last known position if no specific target
- Advance plan to PREPARING phase for execution

## Complete Attack Flow

### Phase 1: Intelligence Gathering
1. Scout entities observe players
2. Submit ScoutReport to ParasiteHiveMind
3. ParasiteHiveMind updates PlayerBehaviorData
4. PlayerBehaviorData detects patterns:
   - Escape routes (used 5+ times)
   - Base location (50+ checks in area)
   - Defense analysis (walls, weapons)

### Phase 2: Strategic Planning
1. Hive Mind checks if player has 50+ observations
2. Creates AttackPlan based on detected patterns:
   - If escape route detected → BLOCK_ESCAPE strategy
   - If base detected → SIEGE_BASE strategy
   - Select mob count based on strategy
3. Plan advances to PREPARING phase

### Phase 3: Execution - Rally
1. AttackExecutor spawns mobs at strategic positions:
   - Blockers at escape routes
   - Attackers in circle around target
2. Creates mob group for coordination
3. Issues GroupUpCommand to rally at convergence point
4. Mobs converge (2.5 minutes)

### Phase 4: Execution - Attack
1. After rally timeout, AttackExecutor issues AttackTargetCommand
2. Entire mob group switches to attack mode:
   - Sets player as target
   - Enables aggressive mode
   - Pursues until target dies or command expires
3. Attack continues for up to 10 minutes
4. Plan completes when timeout reached or all mobs dead

## Testing the System

### How to Trigger an Attack

1. **Get observed by scouts:**
   - Spawn scout entities near you
   - Wait for them to submit reports (every 30 seconds)

2. **Build behavior patterns:**
   - Move around to establish position history
   - Use the same escape route 5+ times
   - Build a base and return to it frequently

3. **Wait for intelligence threshold:**
   - System needs 50+ observations before planning
   - Takes approximately 25 minutes of scout observation

4. **Attack triggers automatically:**
   - Hive Mind creates attack plan
   - Mobs spawn at strategic positions
   - Attack executes in phases

### Testing Commands

You can test commands manually using Minecraft commands:

```mcfunction
# Spawn a parasitic zombie
/summon parasitemod:parasitic_zombie ~ ~ ~

# Spawn multiple for group testing
/summon parasitemod:parasitic_zombie ~5 ~ ~
/summon parasitemod:parasitic_zombie ~-5 ~ ~
/summon parasitemod:parasitic_zombie ~ ~ ~5
```

### Debug Output

The system prints extensive debug messages:

```
[MobCoordinator] Sent ATTACK_TARGET to mob <uuid>
[AttackExecutor] Executing Block Escape with 6 mobs
[AttackExecutor] Spawned blocker at [100, 64, 200]
[AttackExecutor] Rally complete - sending attack command to 6 mobs
[Hive Mind] Executing attack plan: Block Escape Route
```

## Performance Considerations

### Tick Optimization
- Hive Mind ticks every 20 ticks (1 second)
- MobCoordinator ticks every tick but only processes active commands
- Scout reports processed in batches

### Memory Management
- Old player data removed after 1 hour (72000 ticks)
- Expired attack plans automatically removed
- Command queues cleaned when mobs die
- Report history limited to last 100 reports

### Scalability
- ConcurrentHashMap for thread-safe player data
- Command priority prevents mob command spam
- Group commands more efficient than individual commands

## Configuration

### Tunable Constants

#### MoveToCommand.java
```java
private static final long COMMAND_DURATION = 6000; // 5 minutes
private static final double ARRIVAL_THRESHOLD = 2.0; // blocks
```

#### BlockAreaCommand.java
```java
private static final long COMMAND_DURATION = 12000; // 10 minutes
private static final int DEFAULT_PATROL_RADIUS = 3; // blocks
```

#### AttackTargetCommand.java
```java
private static final long COMMAND_DURATION = 6000; // 5 minutes
private static final double SEARCH_RADIUS = 32.0; // blocks
```

#### GroupUpCommand.java
```java
private static final long RALLY_TIME = 3000; // 2.5 minutes
private static final double ARRIVAL_DISTANCE = 9.0; // 3 blocks squared
private static final double RALLY_SPEED = 1.3; // movement multiplier
```

#### AttackExecutor.java
```java
private static final int MIN_SPAWN_DISTANCE = 15; // blocks
private static final int MAX_SPAWN_DISTANCE = 25; // blocks
private static final double PARASITIC_ZOMBIE_CHANCE = 0.4; // 40%
```

## Integration Points

### Required Classes
- ✅ ParasiteHiveMind
- ✅ PlayerBehaviorData
- ✅ AttackPlan
- ✅ AttackStrategy
- ✅ ScoutEntity
- ✅ ScoutReport
- ✅ InfectionHelper
- ✅ MutationTier
- ✅ ParasiticZombieEntity
- ✅ ModEntities

### Event Integration
System automatically integrates with:
- HiveMindEventHandler (tick events)
- InfectionEventHandler (mob infection)
- Entity spawn events (mob spawning)

## Future Enhancements

### Planned Features
1. **Adaptive Learning:**
   - Adjust strategies based on attack success/failure
   - Remember which strategies work against specific players

2. **Multi-Player Coordination:**
   - Coordinate attacks against multiple players
   - Pincer movements, diversions

3. **Advanced Tactics:**
   - Ambush commands (hide and wait)
   - Retreat commands (fall back and regroup)
   - Distraction commands (draw player attention)

4. **Nexus Integration:**
   - Spawn mobs from physical Nexus blocks
   - Limit attack range based on Nexus coverage

5. **Resource Management:**
   - Limit total mobs spawned per attack
   - Cooldown between attacks
   - Spawn cost system

## Files Created

1. `HiveMindCommand.java` - Command interface
2. `MoveToCommand.java` - Movement command
3. `BlockAreaCommand.java` - Area control command
4. `AttackTargetCommand.java` - Combat command
5. `GroupUpCommand.java` - Rally command
6. `MobCoordinator.java` - Command management system
7. `AttackExecutor.java` - Plan execution engine

## Files Modified

1. `ParasiteHiveMind.java` - Added coordinator and executor integration
2. `AttackPlan.java` - (no changes needed, works as-is)

## Summary

The Attack Execution System completes the Hive Mind AI loop:

**Scout → Report → Learn → Plan → Execute → Attack**

This creates a dynamic, intelligent enemy that:
- ✅ Learns from player behavior
- ✅ Plans strategic attacks
- ✅ Coordinates multiple mobs
- ✅ Blocks escape routes
- ✅ Executes group assaults
- ✅ Adapts to player defenses

The system is fully functional and ready for testing. All components integrate seamlessly with the existing infection and hive mind systems.
