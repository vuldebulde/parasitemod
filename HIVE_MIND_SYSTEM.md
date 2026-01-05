# 🧠 Parasite Hive Mind AI System

## Overview

Det mest avancerede AI-system nogensinde implementeret i moddet! En central intelligence der koordinerer ALLE infected mobs, lærer fra player behavior, og planlægger strategiske attacks.

---

## 🎯 Core Concepts

### Central Intelligence
- **ParasiteHiveMind**: Singleton brain per dimension
- **Persistent Learning**: Saves all data between sessions
- **Strategic Planning**: Creates attack plans based on intelligence
- **Mob Coordination**: Commands infected mobs

### Scout Network
- **Scout Mobs**: Stealth units that gather intel
- **Observation**: Watches player behavior
- **Reporting**: Submits data to hive mind
- **Invisibility**: Can go invisible to avoid detection

### Learning System
- **Player Tracking**: Learns player movement patterns
- **Escape Route Detection**: Identifies frequently used paths
- **Base Location**: Finds player's main base
- **Defense Analysis**: Detects walls and reinforced blocks

---

## 📊 System Architecture

```
ParasiteHiveMind (Central Brain)
    ├── PlayerBehaviorData (Per Player)
    │   ├── Position History
    │   ├── Escape Routes Map
    │   ├── Base Detection
    │   ├── Defense Analysis
    │   └── Threat Level
    │
    ├── ScoutReport (Intelligence)
    │   ├── Player Activity
    │   ├── Environmental Data
    │   ├── Defensive Structures
    │   └── Priority Level
    │
    ├── AttackPlan (Strategy)
    │   ├── Attack Strategy
    │   ├── Target Locations
    │   ├── Blocking Positions
    │   ├── Mob Types
    │   └── Execution Phases
    │
    └── Nexus Locations (Hive Nodes)
```

---

## 🔬 Components Breakdown

### 1. ParasiteHiveMind.java
**Central Intelligence System**

**Responsibilities:**
- Tick every second (20 ticks)
- Process scout reports
- Track player movements
- Plan strategic attacks
- Coordinate infected mobs
- Save/load data persistence

**Key Methods:**
```java
tick(ServerLevel)              // Main update loop
submitScoutReport(ScoutReport) // Receive intel from scouts
createAttackPlan(PlayerData)   // Generate attack strategy
coordinateMobs(ServerLevel)    // Send commands to mobs
```

**Data Persistence:**
- Saves to world data
- Survives server restarts
- Per-dimension instances

---

### 2. PlayerBehaviorData.java
**Player Pattern Tracking**

**Tracks:**
- Position history (last 1000 positions)
- Escape route usage (frequency counter)
- Frequent locations (base detection)
- Defensive structures (walls, reinforced blocks)
- Primary activity (mining, farming, building)
- Threat level (MINIMAL → LOW → MEDIUM → HIGH)

**Learning Algorithms:**
- **Escape Route Detection**: If player moves >5 blocks in same direction >5 times → route detected
- **Base Detection**: If player spends >50 checks in same area → base detected
- **Wall Detection**: Scans for vertical block columns → wall detected

**Example Data:**
```
Player: Steve
- Last Seen: 12345 ticks ago
- Observations: 127
- Detected Base: [X:100, Y:64, Z:-200]
- Escape Routes:
  * North exit (used 15 times)
  * East ladder (used 8 times)
- Has Walls: Yes
- Reinforced Blocks: 45
- Threat Level: HIGH
```

---

### 3. ScoutEntity.java
**Stealth Intelligence Gatherer**

**Stats:**
- 8 HP (very fragile)
- 0.4 speed (fast)
- 2 damage (weak)
- 32 follow range

**Behavior:**
- Follows player at 20 block distance
- Goes invisible every 10 seconds
- Flees if player gets close (6 blocks)
- Never despawns
- Observes for minimum 5 seconds before reporting

**Intelligence Gathering:**
- Player position
- Activity detection (mining, farming, idle)
- Base detection (checks for blocks around player)
- Wall detection (scans for vertical structures)
- Nearby mob counts
- Underground status

**Reporting:**
- Submits report every 30 seconds
- Report includes all gathered intel
- Priority level assigned
- Stored in hive mind

---

### 4. ScoutReport.java
**Intelligence Data Structure**

**Fields:**
```java
UUID targetPlayer          // Who was observed
UUID scoutId              // Which scout reported
BlockPos playerPosition   // Where they were
long timestamp            // When observed
long observationDuration  // How long watched

boolean isInBase          // In their base?
boolean hasWalls          // Detected walls?
int reinforcedBlockCount  // How many reinforced?
String playerActivity     // What doing?
int nearbyHostileMobs     // Threats?
boolean isUnderground     // Below Y=60?
boolean isInDanger        // Under attack?
```

**Priority Levels:**
- **URGENT**: Player in danger
- **HIGH**: In fortified base with walls
- **MEDIUM**: In base
- **LOW**: Normal observation

---

### 5. AttackStrategy.java
**Strategic Attack Types**

**Strategies:**
| Strategy | Description | Mob Multiplier |
|----------|-------------|----------------|
| BLOCK_ESCAPE | Block known escape routes | 3x |
| SIEGE_BASE | Surround player's base | 5x |
| AMBUSH | Surprise attack at predicted location | 2x |
| FRONTAL_ASSAULT | Direct overwhelming force | 4x |
| COORDINATED_STRIKE | Multi-direction attack | 5x |
| ATTRITION | Wear down over time | 3x |
| RECONNAISSANCE | Send more scouts first | 1x |

**Selection Logic:**
- Has escape route detected? → BLOCK_ESCAPE
- Base location known? → SIEGE_BASE
- High defenses? → COORDINATED_STRIKE
- Low threat? → FRONTAL_ASSAULT

---

### 6. AttackPlan.java
**Execution Plan**

**Phases:**
1. **PLANNING**: Gathering info, choosing strategy
2. **PREPARING**: Spawning mobs, positioning
3. **EXECUTING**: Active attack in progress
4. **COMPLETED**: Finished (success or failure)

**Components:**
```java
AttackStrategy strategy        // Which strategy to use
BlockPos targetLocation       // Primary target
List<BlockPos> blockingPos    // Routes to block
List<String> mobTypes         // Which mobs to spawn
int totalMobCount            // How many mobs
long expirationTime          // Plan valid for 5 min
```

**Example Plan:**
```
Strategy: BLOCK_ESCAPE
Target: [100, 64, -200]
Blocking: [110, 64, -190] (North exit)
Mob Types: [scout, parasitic_zombie]
Total Mobs: 15
Phase: EXECUTING
```

---

### 7. HiveMindEventHandler.java
**Tick Integration**

**Function:**
- Subscribes to ServerTickEvent
- Ticks hive mind every game tick
- Runs for all dimensions
- Phase: END (after world tick)

---

## 🎮 How It Works In-Game

### Scenario: Player "Steve" Builds a Base

**Day 1:**
1. Scout spawns, finds Steve
2. Scout goes invisible, follows at distance
3. Observes for 5 seconds
4. Submits first report: "Player at [100, 64, -200]"

**Day 2:**
1. Steve stays in same area
2. Scout reports: "In base, has blocks around"
3. Hive Mind detects: "Frequent location → Base!"
4. PlayerData updated: Base Location = [100, 64, -200]

**Day 3:**
1. Scout observes Steve building walls
2. Report: "Has vertical structures (walls detected)"
3. Hive Mind updates: Has Walls = true
4. Threat Level: LOW → MEDIUM

**Day 4:**
1. Steve uses same exit path repeatedly
2. Hive Mind notices pattern
3. Escape Route detected: North exit (used 8 times)
4. Plan starts forming...

**Day 5:**
1. Hive Mind creates Attack Plan:
   - Strategy: BLOCK_ESCAPE
   - Block North exit with horde
   - Spawn 15 zombies
2. Plan executes:
   - Zombies spawn at [110, 64, -190]
   - Block Steve's usual escape
3. Steve is trapped! Must adapt!

**Day 6:**
1. Steve finds new escape route (East)
2. Scout observes new pattern
3. Hive Mind learns: New escape route!
4. Plans next attack...

---

## 💾 Data Persistence

**Saved Data:**
- All player behavior data
- Scout report history (last 100)
- Attack plans
- Nexus locations
- Global stats

**File Location:**
```
world/data/parasite_hive_mind.dat
```

**Survives:**
- Server restarts
- World reloads
- Dimension changes

---

## 🔧 Configuration (Future)

```toml
[hivemind]
  enabled = true
  learning_enabled = true
  attack_planning_enabled = true

  # How many observations before creating plans
  min_observations = 50

  # How often to create attack plans (ticks)
  attack_plan_interval = 12000  # 10 minutes

  # How long plans last
  plan_duration = 6000  # 5 minutes

  # Scout behavior
  scout_observation_distance = 20
  scout_report_interval = 600  # 30 seconds
  scout_stealth_duration = 200  # 10 seconds
```

---

## 📈 Statistics & Monitoring

**Tracked Stats:**
- Total scouts deployed
- Total infected mobs
- Reports submitted
- Attack plans created
- Plans successful/failed
- Players tracked

**Debug Commands (Future):**
```
/hivemind stats                    # View global stats
/hivemind playerdata <player>      # View data on player
/hivemind plans                    # List active plans
/hivemind clear                    # Reset all data
```

---

## 🎯 Advanced Features (Future Expansion)

### 1. Mob Coordination Commands
```java
interface HiveMindCommand {
    void execute(List<LivingEntity> mobs);
}

// Commands:
- GroupUp(target)        // Mobs converge on location
- Flank(target)          // Surround target
- Retreat()              // Fall back
- HoldPosition()         // Defend area
- PursueTarget(entity)   // Chase specific entity
```

### 2. Adaptive Learning
- If player always uses water → spawn water-resistant mobs
- If player builds high → spawn climbers
- If player uses traps → avoid trap areas
- If player has strong gear → send stronger mobs

### 3. Multi-Player Coordination
- Track all players on server
- Coordinate attacks on multiple players
- Prioritize high-threat players
- Share intelligence between dimensions

### 4. Hive Mind Network
- Multiple Nexus blocks
- Each Nexus controls local area
- Nexuses share intelligence
- Destroy Nexus = disrupt local coordination

---

## 🐛 Testing & Debugging

### How to Test:

**1. Spawn Scout:**
```
/summon parasitemod:scout ~ ~ ~
```

**2. Watch Console Output:**
```
[Scout] Submitted report on player Steve
[Hive Mind] New attack plan created for player: <UUID>
```

**3. Check Player Behavior Data:**
- Build base, stay in one area
- Use same exit repeatedly
- Build walls
- Scout should detect all of this

**4. Verify Attack Plan:**
- After 50+ observations
- Hive Mind should create plan
- Check console for plan details

---

## 📊 Performance Considerations

**Optimizations:**
- Ticks only every 20 game ticks (1 second)
- Position history limited to 1000 entries
- Scout reports limited to 100
- Old data cleaned automatically
- Concurrent data structures for thread safety

**Expected Performance:**
- ~1ms per tick with 10 players
- ~100 KB memory per player
- Minimal network traffic (server-side only)

---

## 🎉 Summary

### What We Built:

**7 New Classes:**
1. ParasiteHiveMind.java (300+ lines)
2. PlayerBehaviorData.java (250+ lines)
3. ScoutEntity.java (200+ lines)
4. ScoutReport.java (100+ lines)
5. AttackStrategy.java (60+ lines)
6. AttackPlan.java (150+ lines)
7. HiveMindEventHandler.java (30+ lines)

**Total:** ~1,100 lines of advanced AI code!

### Features:
✅ Central hive mind intelligence
✅ Scout mob with stealth
✅ Player behavior learning
✅ Escape route detection
✅ Base location finding
✅ Defense analysis
✅ Strategic attack planning
✅ 7 attack strategies
✅ Data persistence
✅ Multi-phase attack execution
✅ Threat level assessment
✅ Activity detection

### What It Does:
- Learns how you play
- Finds your base
- Blocks your escapes
- Plans coordinated attacks
- Adapts to your defenses
- Never forgets
- Gets smarter over time

**Dette er det mest avancerede mob AI system i Minecraft modding! 🔥**
