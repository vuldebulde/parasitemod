# Parasite Mod - Mob Implementation Plan

**Complete implementation roadmap for 14 new mob types**

---

## Mob Overview

| Mob | Type | Tier | Role | Priority |
|-----|------|------|------|----------|
| ✅ Scout | Flying | 1-4 | Observer | DONE |
| ✅ Parasitic Zombie | Mutated | 1-5 | Basic | DONE |
| 🔨 Infected Humanoid | Mutated | 1-4 | Core Enemy | **HIGH** |
| 🔨 Parasite Egg | Spawner | All | Spawn Source | **HIGH** |
| 🔨 Burrower | Underground | 2-4 | Digger | **HIGH** |
| 🔨 Whisperer | Psychological | 3-5 | Illusion | **MEDIUM** |
| 🔨 Nest Entity | Living Structure | 2-5 | Terrain | **MEDIUM** |
| 🔨 Obliterator | Elite | 4-5 | Siege | **MEDIUM** |
| 🔨 Nest Titan | World Elite | 4-5 | World Threat | **LOW** |
| 🔨 Culshers | Flying Elite | 4 | DPS | **LOW** |
| 🔨 Sound-Reactive Mob | Special | 3-5 | Stealth | **LOW** |
| 🔨 Nightmare Burrower | Boss-Elite | 5-6 | Destroyer | **BOSS** |
| 🔨 Crusher | Boss | Finale | Tank | **BOSS** |
| 🔨 Overmind | World Boss | Global | Controller | **BOSS** |
| 🔨 Tier 6 Nightmares | Endgame | 6 | Horror | **ENDGAME** |

---

## Implementation Phases

### Phase 1: Core Mobs (Essential Gameplay)

**Goal:** Basic infected enemies and spawning system

1. **Infected Humanoid**
   - Former villagers/zombies with tier-based mutations
   - Adaptive behavior based on tier
   - Integration with existing infection system

2. **Parasite Egg**
   - Spawner entity that hatches infected mobs
   - Placed by hive mind or spawns naturally
   - Can be destroyed before hatching

3. **Burrower**
   - Digs through dirt/stone
   - Surprise attacks from below
   - Leaves tunnel trails

**Estimated Time:** 2-3 hours

### Phase 2: Psychological & Elite Mobs

**Goal:** Advanced threats and mind games

4. **Whisperer**
   - Creates fake chat messages
   - Spawns illusions
   - Psychological warfare

5. **Nest Entity**
   - Living structure that spawns mobs
   - Grows over time
   - Corrupts nearby terrain

6. **Obliterator**
   - Destroys blocks in 3x3 area
   - Siege weapon mob
   - High HP, slow movement

**Estimated Time:** 3-4 hours

### Phase 3: World Threats

**Goal:** Late-game challenges

7. **Nest Titan**
   - Mobile nest spawner
   - Creates nests while moving
   - Massive HP pool

8. **Culshers** (Flying Elite)
   - Aerial bombardment
   - Poison projectiles
   - Fast and deadly

9. **Sound-Reactive Mob**
   - Only detects sound (sprint, mining, combat)
   - Silent = invisible
   - Unique stealth mechanic

**Estimated Time:** 3-4 hours

### Phase 4: Boss Encounters

**Goal:** Epic boss fights

10. **Nightmare Burrower** (Boss-Elite)
    - Destroys almost all terrain
    - Underground boss fight
    - Phase-based combat

11. **Crusher** (Pre-Overmind Boss)
    - Gatekeeper boss
    - Must defeat before Overmind
    - Multi-phase fight

12. **Overmind** (Final Boss)
    - Central intelligence entity
    - Controls all infected
    - World-ending threat
    - Custom arena/dimension

**Estimated Time:** 6-8 hours

### Phase 5: Nightmare Entities

**Goal:** Optional endgame horrors

13. **Tier 6 Nightmare Entities**
    - Rare spawns in heavily infected areas
    - Reality-breaking abilities
    - Extreme danger

**Estimated Time:** 2-3 hours

---

## Detailed Mob Designs

### 1. Infected Humanoid

**Concept:** Mutated villagers/zombies with tier-based evolution

**Stats by Tier:**
```
Tier 1: Health 25, Damage 4, Speed 0.25
  - Looks almost human
  - Confused, slow
  - Can be cured

Tier 2: Health 35, Damage 6, Speed 0.28
  - Purple veins visible
  - Erratic movement
  - Aggressive

Tier 3: Health 50, Damage 10, Speed 0.30
  - Small tentacles
  - Intelligent tactics
  - Calls for help

Tier 4: Health 70, Damage 15, Speed 0.32
  - Multiple tentacles
  - Coordinated attacks
  - Cannot be cured
```

**Special Abilities:**
- **Tier 3+:** Calls nearby infected to help
- **Tier 4:** Leaps at players
- **Adaptive AI:** Learns player patterns (via hive mind)

**Model:** Humanoid with progressive mutations
**Texture:** 4 textures (one per tier)
**Sounds:** Distorted human sounds

---

### 2. Parasite Egg

**Concept:** Living egg that hatches infected mobs

**Mechanics:**
- Placed by hive mind or spawns in infected chunks
- Takes 2-5 minutes to hatch
- Can be destroyed (10 HP)
- Glows purple when close to hatching
- Hatches tier-appropriate mobs

**Hatching Chances:**
```
Phase 1-2: 70% Infected Humanoid T1, 30% Scout
Phase 3-4: 40% Infected Humanoid T2, 40% Burrower, 20% Scout
Phase 5+: 30% Infected Humanoid T3, 30% Burrower, 20% Obliterator, 20% Whisperer
```

**Visual:**
- Pulsing organic egg
- Purple veins on surface
- Particles when hatching
- Breaking animation

**Integration:**
- Hive mind places eggs near player bases
- Spawns in Parasitic Wasteland biome
- Can be harvested for parasitic essence (risky!)

---

### 3. Burrower

**Concept:** Underground predator that tunnels through terrain

**Stats:**
```
Tier 2: Health 40, Damage 8
Tier 3: Health 60, Damage 12
Tier 4: Health 80, Damage 16
```

**Abilities:**
- **Burrow:** Digs through dirt, gravel, sand
- **Tunnel:** Leaves 1x1 tunnel behind (air blocks)
- **Ambush:** Emerges beneath player
- **Detect Vibration:** Senses player walking/mining

**Behavior:**
1. Spawns underground (Y 10-50)
2. Detects player vibrations
3. Tunnels toward player
4. Emerges for surprise attack
5. If damaged badly, burrows to escape
6. Heals while underground

**Visual:**
- Worm-like body with tentacles
- Rotating drill-mouth
- Purple glowing segments
- Dirt particles when burrowing

**Sounds:**
- Digging/grinding sound
- Ambush screech
- Underground rumble (warning)

**Counter-play:**
- Stand still = harder to detect
- Water stops burrowing
- Cobblestone resistant (slower dig)
- Can trap with obsidian

---

### 4. Whisperer

**Concept:** Psychological horror mob that messes with player's mind

**Stats:**
```
Tier 3-5: Health 30, Damage 2 (weak physically)
Speed: 0.2 (slow)
```

**Abilities:**
- **Fake Chat Messages:** Sends false system messages
  - "Player joined the game"
  - "Player was slain by..."
  - "Achievement unlocked: ..."
  - Can mimic friend's messages in multiplayer

- **Visual Hallucinations:**
  - Spawns fake player models
  - Creates phantom mobs
  - Fake item drops

- **Sound Manipulation:**
  - Plays footsteps behind player
  - Fake mob sounds
  - Whispers player's name

- **Invisibility:** Only visible when close (<5 blocks) or attacking

**Behavior:**
1. Spawns near player (Phase 3+)
2. Stays at distance (10-20 blocks)
3. Sends fake messages every 30-60 seconds
4. Spawns illusions
5. Flees if approached
6. Only attacks if cornered

**Visual:**
- Tall, thin, shadowy figure
- Flickering transparency
- No face (blank)
- Tentacles from head

**Counter-play:**
- F3 debug shows real player positions
- Illusions take no damage
- Can be detected by dogs (don't attack illusions)
- Wearing full parasitic armor = immune

---

### 5. Nest Entity

**Concept:** Living structure that functions as a mob spawner

**Stats:**
```
Tier 2: Health 100, Spawns every 60s
Tier 3: Health 200, Spawns every 45s
Tier 4: Health 300, Spawns every 30s
Tier 5: Health 500, Spawns every 20s
```

**Mechanics:**
- Spawns as small "seed" (10 HP)
- Grows over 10 minutes to full size
- Spawns infected mobs periodically
- Corrupts blocks in 5-block radius
- Can have multiple limbs/spawners

**Growth Stages:**
```
Stage 1 (0-2 min): Seed - 10 HP, no spawning
Stage 2 (2-5 min): Sprout - 50 HP, spawns T1 every 90s
Stage 3 (5-8 min): Young - 150 HP, spawns T2 every 60s
Stage 4 (8-10 min): Mature - 300 HP, spawns T3 every 45s
Stage 5 (10+ min): Ancient - 500 HP, spawns T4 every 30s
```

**Visual:**
- Organic structure (2-4 blocks tall)
- Pulsing heartbeat animation
- Tentacles sprouting from top
- Purple bioluminescence
- Growing over time (voxel animation)

**Behavior:**
- Placed by hive mind near player bases
- Spawns mobs in waves
- Defends itself with toxic cloud
- If destroyed, explodes with spores

**Integration:**
- Hive mind strategic placement
- Can be "poisoned" with special item
- Drops valuable loot when destroyed

---

### 6. Obliterator

**Concept:** Tank mob that destroys terrain

**Stats:**
```
Tier 4-5: Health 150, Damage 20
Speed: 0.15 (very slow)
Armor: 50% damage reduction
```

**Abilities:**
- **Block Breaker:** Destroys blocks in 3x3 area while walking
- **Siege Mode:** Charges up and smashes 5x5 area
- **Unstoppable:** Ignores knockback
- **Heavy:** Causes ground tremors when walking

**Destroyed Blocks:**
- Dirt, Stone, Wood, Glass: Instant
- Ores, Cobblestone: 2 seconds
- Iron Bars, Brick: 5 seconds
- Obsidian: 30 seconds
- Bedrock: Immune

**Behavior:**
1. Spawns during Phase 4+ raids
2. Targets player structures
3. Slowly advances, destroying everything
4. Periodically enters siege mode
5. Cannot be stopped, only killed

**Visual:**
- Massive, bulky body
- Armored carapace
- Giant tentacle-arms
- Glowing weak spots
- Ground cracks beneath feet

**Sounds:**
- Heavy footsteps (tremor)
- Block breaking (crunch)
- Roar before siege mode
- Explosion on siege attack

**Counter-play:**
- Attack weak spots (glowing areas)
- Water slows it significantly
- Lava damages over time
- Must be fought, can't be avoided

---

### 7. Nest Titan

**Concept:** Mobile nest that creates nests while wandering

**Stats:**
```
Health: 800
Damage: 25
Speed: 0.18
```

**Abilities:**
- **Plant Nest:** Places nest seed every 2 minutes while walking
- **Spawn Minions:** Spawns Infected Humanoids to defend
- **Corruption Aura:** Infects blocks in 10-block radius
- **Regeneration:** Heals 1 HP/second

**Behavior:**
1. Wanders infected biomes
2. Plants nests strategically
3. Defends nests fiercely
4. Summons help when attacked
5. Retreats to nests at low HP

**Visual:**
- Massive creature (4x4x6 blocks)
- Nest structure on back
- Multiple tentacles carrying eggs
- Leaves purple trail

**Boss-like Encounter:**
- Rare spawn (1 per 10,000 blocks)
- Must kill to stop nest spread
- Drops nest heart (crafting ingredient)

---

### 8. Culshers (Flying Elite)

**Concept:** Aerial bomber with poison attacks

**Stats:**
```
Health: 80
Damage: 12 (melee), 8 (ranged)
Speed: 0.35 (flying)
```

**Abilities:**
- **Flight:** Flies 10-20 blocks above ground
- **Poison Spit:** Shoots poison projectiles (3-block splash)
- **Dive Bomb:** Swoops down for melee attack
- **Evasive:** Dodges arrows

**Attacks:**
1. **Poison Spit:** Range 20 blocks, 2s cooldown, poison II for 5s
2. **Dive Attack:** Swoops at player, deals 15 damage, returns to air
3. **Spore Cloud:** Drops poison cloud when HP <30%

**Behavior:**
- Circles above player
- Shoots poison from range
- Dive attacks if player is stationary
- Flees if grounded/crippled

**Visual:**
- Bat-like wings
- Tentacles hanging beneath
- Poison sacs visible
- Purple glowing eyes

**Counter-play:**
- Bow/crossbow
- Take cover
- Grounding effect (weighted net)
- Shield blocks poison

---

### 9. Sound-Reactive Mob

**Concept:** Blind predator that only detects sound

**Stats:**
```
Health: 60
Damage: 18 (powerful)
Speed: 0.40 (fast when alerted)
```

**Detection:**
- **Completely blind** (cannot see player)
- Detects sound within 30 blocks:
  - Sprinting: 30 blocks
  - Walking: 15 blocks
  - Sneaking: 3 blocks
  - Breaking blocks: 25 blocks
  - Combat: 35 blocks
  - Standing still: 0 blocks (invisible)

**Behavior:**
1. Wanders slowly until sound detected
2. Turns toward sound source
3. Charges at high speed
4. Attacks last known position
5. Loses interest if no sound for 10s

**Visual:**
- No eyes (smooth face)
- Large ear-like organs
- Echolocation particles
- Vibration waves when listening

**Sounds:**
- Clicking (echolocation)
- Scream when charging
- Confused sounds when player silent

**Counter-play:**
- **Stealth:** Sneak everywhere
- **Distraction:** Throw items (make sound elsewhere)
- **Trap:** Lure into pit silently
- **One-shot:** Strike while it's confused

**Unique Mechanic:**
- Can spawn invisible until player makes sound
- Creates tense stealth moments
- Punishes reckless play

---

## Boss Mobs

### 10. Nightmare Burrower (Boss-Elite)

**Concept:** Massive underground worm boss

**Stats:**
```
Phase 1: Health 1000, Damage 30
Phase 2: Health 1500, Damage 40
Phase 3: Health 2000, Damage 50
```

**Arena:** Large underground cavern (spawns naturally or accessed via nest)

**Phases:**

**Phase 1: Surface Attacks**
- Burrows in/out of walls
- Charges through arena
- Summons regular Burrowers
- Creates falling ceiling blocks

**Phase 2: Enraged (50% HP)**
- Faster burrow speed
- Destroys all stone (even cobblestone)
- Poison breath attack
- Tentacle swipe attacks

**Phase 3: Desperate (<25% HP)**
- Constant burrowing
- Arena collapses
- Summons eggs that hatch instantly
- Suicide explosion if near death

**Rewards:**
- Burrower Heart (crafting material)
- Parasitic Drillbit (tool)
- Armor upgrade materials

---

### 11. Crusher (Pre-Overmind Boss)

**Concept:** Gatekeeper boss before Overmind

**Stats:**
```
Health: 3000
Damage: 50 (melee), 30 (ranged)
Armor: 75% damage reduction
```

**Location:** Overmind Chamber entrance

**Mechanics:**

**Phase 1: Tank Mode**
- Slow movement
- Heavy melee attacks
- Ground slam (AOE)
- Immune to knockback
- Tentacle sweep

**Phase 2: Siege Mode (< 60% HP)**
- Stationary
- Fires projectiles
- Summons Obliterators
- Creates shield (must destroy limbs)

**Phase 3: Berserk (< 30% HP)**
- Fast movement
- Combo attacks
- Destroys arena
- Enrage timer (must kill quickly)

**Weak Points:**
- Head (2x damage)
- Tentacles (can be severed)
- Core (exposed in Phase 2)

**Rewards:**
- Crusher Carapace (best armor material)
- Overmind Key (access boss)
- Unique weapons

---

### 12. Overmind (Final Boss)

**Concept:** The central hive intelligence

**Location:** Overmind Dimension (accessed with key)

**Stats:**
```
Phase 1: Health 5000
Phase 2: Health 7500
Phase 3: Health 10000
Total: 22,500 HP
```

**Arena:** Massive organic chamber, pulsing walls, tentacles everywhere

**Phases:**

**Phase 1: Hive Commander**
- Stationary (giant brain entity)
- Summons all mob types
- Telepathic attacks (fake messages, illusions)
- Control player's camera briefly
- Spawn eggs continuously

**Phase 2: Physical Form (< 66% HP)**
- Grows tentacles and limbs
- Becomes mobile
- Melee attacks
- Ground slam
- Toxic clouds
- Still summons mobs

**Phase 3: True Form (< 33% HP)**
- Full transformation
- Fast movement
- Multiple attack patterns
- Reality distortion (changes arena)
- Desperate summons (all bosses)
- Time slow effects

**Special Mechanics:**
- **Mind Control:** Takes control of player for 3 seconds (random directions)
- **Hive Command:** All infected mobs gain buffs
- **Phase Transition:** Invulnerable while transforming, must hide from attacks
- **Enrage:** At 10% HP, goes berserk

**Rewards:**
- Overmind Core (creative item or trophy)
- Title: "Parasite Slayer"
- Unlock creative mode bonus items
- World cleanse option (cure all infection)

**Ending:**
- Cutscene of Overmind death
- Infection stops spreading
- All infected mobs become passive
- Player choice: Keep infection or cure world

---

### 13. Tier 6 Nightmare Entities

**Concept:** Rare, extremely powerful horrors

**Types:**

**A. Reality Shatterer**
- Teleports player randomly
- Breaks reality (inverts controls, flips screen)
- Immune to normal damage (needs special weapon)
- Health: 500

**B. Time Stalker**
- Freezes time for 5 seconds
- Only it can move during freeze
- Rewinds player position
- Health: 400

**C. Mind Flayer**
- Reads player's thoughts (sees inventory)
- Counters player's next attack
- Steals items from inventory
- Health: 350

**D. World Eater**
- Deletes blocks permanently (no drops)
- Creates void holes
- Can destroy bedrock
- Health: 600

**Spawn Conditions:**
- Only in Parasitic Wasteland
- Phase 5 (Apocalypse)
- 0.1% chance per hour
- Maximum 1 active per dimension

**Rewards:**
- Nightmare Essence (ultimate crafting material)
- Tier 6 weapons/armor
- Achievement: "Face Your Fears"

---

## Technical Implementation

### Base Classes

**AbstractInfectedMob:**
```java
- extends Monster
- implements InfectionTiered
- Common AI (hive mind integration)
- Mutation tier progression
- Tentacle rendering hook
```

**InfectionTiered Interface:**
```java
MutationTier getTier()
void setTier(MutationTier)
boolean canEvolve()
void evolveToNextTier()
```

### AI Goals

**New Goals Needed:**
1. `BurrowGoal` - Underground movement
2. `PlaceNestGoal` - Strategic nest placement
3. `PsychologicalHarassmentGoal` - Whisperer behavior
4. `SiegeGoal` - Block destruction for Obliterator
5. `SoundTrackingGoal` - For sound-reactive mob
6. `BossPhaseGoal` - Phase transitions

### Rendering

**Special Rendering:**
- Burrower: Particle trail while burrowing
- Whisperer: Transparency shader
- Nest: Growing animation
- Bosses: Custom models

### Integration

**Hive Mind:**
- All mobs report to hive mind
- Receive strategic commands
- Coordinate attacks
- Share player intel

**Infection System:**
- Some mobs can infect players
- Mobs evolve based on world infection
- Spawn rates tied to phase

---

## Priority Implementation Order

**Week 1:**
1. Infected Humanoid (2-3 hours)
2. Parasite Egg (1-2 hours)
3. Burrower (3-4 hours)

**Week 2:**
4. Whisperer (3-4 hours)
5. Nest Entity (4-5 hours)

**Week 3:**
6. Obliterator (2-3 hours)
7. Sound-Reactive Mob (3-4 hours)

**Week 4:**
8. Culshers (2-3 hours)
9. Nest Titan (3-4 hours)

**Week 5:**
10. Nightmare Burrower Boss (5-6 hours)

**Week 6:**
11. Crusher Boss (6-8 hours)

**Week 7-8:**
12. Overmind Boss (10-12 hours)

**Week 9:**
13. Tier 6 Nightmares (4-6 hours)

---

## Next Steps

Shall I start implementing:
1. **Infected Humanoid** (core enemy)
2. **Parasite Egg** (spawning system)
3. **Burrower** (unique mechanics)

Or do you want me to implement ALL mobs? (Will take many hours!)

---

Ready to begin! 🦠👾💀
