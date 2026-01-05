# Atmospheric Horror System - Implementation Summary

## Overview

The Atmospheric Horror System adds psychological horror and environmental degradation that escalates through 6 phases (0-5), creating an increasingly terrifying experience as the parasite infection spreads.

## What Has Been Implemented

### ✅ Core Systems (Complete)

#### 1. InfectionPhase Enum
**File:** `com.parasitemod.atmosphere.InfectionPhase`

Defines 9 infection phases from CLEAN to APOCALYPSE:
- Phase 0 Corruption Levels: CLEAN → RARE → UNCOMMON → COMMON → SEVERE
- Phase 1-2: EARLY_INFECTION
- Phase 3: MOB_TRANSFORMATION
- Phase 4: WORLD_CORRUPTION
- Phase 5: APOCALYPSE

Each phase has:
- Required infected count threshold
- Effect probability (10% to 100%)
- Display name and color
- Tier equivalent

#### 2. WorldInfectionTracker
**File:** `com.parasitemod.atmosphere.WorldInfectionTracker`

Tracks global infection levels using SavedData persistence:
- Counts infected mobs, players, and blocks
- Players weighted 10x more than mobs
- Blocks weighted 1/100th of mobs
- Updates every second (20 ticks)
- Calculates current infection phase
- Broadcasts phase transition events

**Key Methods:**
```java
getCurrentPhase() - Get current infection phase
getTotalInfectedWeighted() - Get total infected count
getInfectionPercentage() - Progress to next phase (0.0-1.0)
incrementInfectedBlocks(int) - Track block infection
```

#### 3. InfectionMessages
**File:** `com.parasitemod.atmosphere.InfectionMessages`

Chat message system with 50+ atmospheric messages across categories:
- **Paranoia Messages (14):** Phase 0 environmental corruption
- **Infection Messages (12):** Phase 1 early infection
- **Degradation Messages (12):** Phase 2 physical symptoms
- **Transformation Messages (10):** Phase 3 mutation
- **Apocalypse Messages (10):** Phase 5 total corruption

**Features:**
- Color-coded by severity (DARK_GRAY → DARK_PURPLE → DARK_RED → RED → LIGHT_PURPLE)
- Styled with italics and bold
- Tier change announcements
- World phase broadcasts

#### 4. PlayerInfectionEffects
**File:** `com.parasitemod.atmosphere.PlayerInfectionEffects`

Player debuff system implementing Phase 2 mechanics:

**Food Nerfs:**
- Tier 1 (Exposed): 90% food efficiency
- Tier 2 (Infected): 70% food efficiency
- Tier 3 (Mutating): 50% food efficiency
- Tier 4 (Transformed): 30% food efficiency
- Tier 5 (Fully Parasitic): 10% food efficiency

**Regeneration Nerfs:**
- Same multiplier progression as food
- Affects natural regeneration and potions
- Health capped at percentage of max

**Health Caps:**
- Tier 2: 18 HP (9 hearts), 80% regeneration cap
- Tier 3: 16 HP (8 hearts), 70% regeneration cap
- Tier 4: 14 HP (7 hearts), 60% regeneration cap
- Tier 5: 16 HP (8 hearts), 80% regeneration cap (parasite sustains)

**Physical Symptoms:**
- Tier 2: Random nausea (20% chance)
- Tier 3: Weakness, slowness, mining fatigue
- Tier 4-5: Constant weakness, but gains damage resistance and night vision

#### 5. AtmosphericEventHandler
**File:** `com.parasitemod.atmosphere.AtmosphericEventHandler`

Event integration connecting all atmospheric systems:
- **ServerTickEvent:** Updates WorldInfectionTracker
- **PlayerTickEvent:** Applies PlayerInfectionEffects, sends messages
- **LivingEntityUseItemEvent:** Modifies food saturation
- **LivingHealEvent:** Reduces healing effectiveness
- **PlayerLoggedOutEvent:** Cleanup

**Environmental Message System:**
- Random interval between 2-5 minutes
- Probability based on infection phase
- Only sent during Phase 0 corruption levels

## What Still Needs Implementation

### ⏳ Phase 0: Environmental Corruption (Partial)

#### Implemented:
- ✅ Paranoia chat messages
- ✅ World infection tracking
- ✅ Phase detection

#### Still Needed:
- ❌ **Torch Flickering**
  - Mark torches for flickering
  - 1% chance per second to extinguish
  - Relight after 5-10 seconds
  - Particle effects when flickering

- ❌ **Sky/Light Anomalies**
  - Sky color tint (purple/pink progression)
  - Sun brightness flickering
  - Brief darkness pulses
  - Random stars during day

- ❌ **Distorted Ambient Sounds**
  - Pitch-shifted rain sounds
  - Cave sounds on surface
  - Whispers (creepy, hard to hear)
  - Breathing sounds
  - Echoing footsteps

- ❌ **Screen Effects (Client-Side)**
  - Brief vignette overlay
  - Screen shake (rare)
  - Color desaturation

### ⏳ Phase 3: Mob Transformation (Not Started)

- ❌ **Visual Mob Changes**
  - Tentacle rendering on infected mobs
  - Purple/pink texture tinting
  - Glowing purple eyes
  - Distorted proportions
  - Constant particle aura

- ❌ **Area Effects**
  - Spore trails behind infected mobs
  - Periodic SporeCloud spawning
  - Ground decay beneath mobs
  - Plant withering radius

### ⏳ Phase 4: World Corruption (Not Started)

- ❌ **Infected Block Types**
  - Infected Dirt (purple-tinted)
  - Corrupted Grass (dead, purple)
  - Parasitic Stone (veiny texture)
  - Rotting Wood (weakened)
  - Infected Ore variants

- ❌ **Block Spread Mechanics**
  - Spread from infected mobs (5 block radius)
  - Block-to-block spreading
  - Faster spread near Nexus blocks
  - Reinforcer tool blocking
  - Spread rate: 1 block per 10 seconds

- ❌ **Environmental Changes**
  - Twisted tree growth
  - Purple murky water
  - Crop death/growth prevention
  - Animal fleeing behavior

- ❌ **Biome Conversion**
  - "Parasitic Wasteland" biome
  - Purple fog effects
  - Reduced light levels
  - 300% hostile mob spawn rate

### ⏳ Phase 5: Apocalypse (Not Started)

- ❌ **Universal Tentacles**
  - ALL mobs have tentacles
  - Blocks with tentacle growths
  - Tentacles emerge from ground
  - Sky tentacle patterns

- ❌ **Total Hostility**
  - All mobs become aggressive
  - 200% health/damage for hostiles
  - 500% spawn rate increase
  - Constant pressure

- ❌ **Final Mechanics**
  - Natural Nexus spawning
  - Mega-infected boss mobs
  - Player hive mind connection
  - Parasite abilities for player

## File Structure

```
src/main/java/com/parasitemod/
├── atmosphere/
│   ├── InfectionPhase.java                    ✅ Complete
│   ├── WorldInfectionTracker.java             ✅ Complete
│   ├── InfectionMessages.java                 ✅ Complete
│   ├── PlayerInfectionEffects.java            ✅ Complete
│   ├── AtmosphericEventHandler.java           ✅ Complete
│   ├── EnvironmentalCorruptionHandler.java    ❌ TODO - Phase 0 effects
│   └── sounds/
│       ├── WhisperSoundEvent.java             ❌ TODO - Custom sounds
│       └── DistortedAmbientSound.java         ❌ TODO - Sound distortion
│
├── blocks/
│   ├── InfectedDirtBlock.java                 ❌ TODO - Phase 4
│   ├── CorruptedGrassBlock.java               ❌ TODO - Phase 4
│   ├── ParasiticStoneBlock.java               ❌ TODO - Phase 4
│   └── RottingWoodBlock.java                  ❌ TODO - Phase 4
│
├── client/
│   ├── renderer/
│   │   └── TentacleRenderer.java              ❌ TODO - Phase 3 & 5
│   └── shaders/
│       └── VignetteShader.java                ❌ TODO - Phase 0 screen effects
│
└── infection/
    └── BlockInfectionSpreader.java            ❌ TODO - Phase 4 block spread
```

## Current Functionality

### What Players Will Experience Now:

#### Phase 0 (10-200 infected entities):
- ✅ Creepy chat messages appear randomly (2-5 minute intervals)
- ✅ Messages increase in frequency with infection level
- ❌ Torch flickering (not yet implemented)
- ❌ Sky color changes (not yet implemented)
- ❌ Whisper sounds (not yet implemented)

#### Phase 1-2 (Player Tier 1-2):
- ✅ Infection progression messages
- ✅ Food gives less saturation (up to 70% reduction)
- ✅ Regeneration slowed (up to 50% reduction)
- ✅ Max health reduced to 9 hearts
- ✅ Health won't regenerate above 80%
- ✅ Random nausea effects

#### Phase 3 (Player Tier 3):
- ✅ Severe food/regen nerfs (50% efficiency)
- ✅ Weakness, slowness, mining fatigue debuffs
- ✅ Max health 8 hearts
- ❌ Mob visual transformations (not yet implemented)
- ❌ Environmental decay (not yet implemented)

#### Phase 4-5 (Player Tier 4-5):
- ✅ Extreme food/regen nerfs (10-30% efficiency)
- ✅ Constant weakness
- ✅ BUT gains damage resistance and night vision (parasite bonuses)
- ✅ Max health 7-8 hearts
- ❌ World block corruption (not yet implemented)
- ❌ Biome conversion (not yet implemented)
- ❌ Everything has tentacles (not yet implemented)

## Testing Instructions

### How to Test Current Implementation:

1. **Test Phase 0 Environmental Messages:**
   ```
   - Infect 10+ mobs (spawn and infect with parasitic sword)
   - Wait 2-5 minutes
   - Should receive paranoia messages like "You feel watched..."
   - Frequency increases with more infected mobs
   ```

2. **Test Phase 2 Player Effects:**
   ```
   - Get infected to Tier 2 (wait 1 Minecraft day)
   - Eat food - notice reduced saturation
   - Take damage and regenerate - slower healing
   - Check health bar - max 9 hearts
   - Occasionally get nausea effect
   ```

3. **Test Phase 3 Mutation:**
   ```
   - Get infected to Tier 3 (wait 2 Minecraft days)
   - Eat food - only 50% effective
   - Random weakness and slowness debuffs
   - Max health reduced to 8 hearts
   ```

4. **Test World Phase Tracking:**
   ```
   - Infect many mobs (50+)
   - All players should see "The infection is everywhere..."
   - Continue infecting (200+)
   - Should see "Reality is breaking down..."
   ```

### Debug Commands (For Testing):

You can check infection levels with:
```java
// In-game (requires debug mode)
WorldInfectionTracker tracker = WorldInfectionTracker.get(level);
System.out.println("Current Phase: " + tracker.getCurrentPhase());
System.out.println("Infected: " + tracker.getTotalInfectedWeighted());
```

## Configuration

All tunable constants are defined in:
- `InfectionPhase.java` - Phase thresholds and probabilities
- `PlayerInfectionEffects.java` - Food/regen multipliers, effect intervals
- `AtmosphericEventHandler.java` - Message cooldowns and intervals

### Key Configuration Values:

```java
// Phase Thresholds
CORRUPTION_RARE: 10 infected
CORRUPTION_UNCOMMON: 50 infected
CORRUPTION_COMMON: 100 infected
CORRUPTION_SEVERE: 200 infected
EARLY_INFECTION: 300 infected
MOB_TRANSFORMATION: 500 infected
WORLD_CORRUPTION: 1000 infected
APOCALYPSE: 2000 infected

// Message Intervals
ENVIRONMENTAL_MESSAGE_MIN: 2400 ticks (2 minutes)
ENVIRONMENTAL_MESSAGE_MAX: 6000 ticks (5 minutes)
PLAYER_MESSAGE_COOLDOWN: 2400 ticks (2 minutes)

// Player Effects
EFFECT_CHECK_INTERVAL: 100 ticks (5 seconds)
FOOD_REDUCTION: 10% → 90% (by tier)
REGEN_REDUCTION: 10% → 80% (by tier)
HEALTH_CAP: 80% → 60% (by tier)
```

## Integration with Existing Systems

### Works Seamlessly With:
- ✅ Infection system (InfectionData, MutationTier)
- ✅ Hive Mind AI (ParasiteHiveMind)
- ✅ Behavior changes (Mutation AI goals)
- ✅ Particle effects (InfectionClientHandler)

### Event Priority:
- AtmosphericEventHandler: ServerTickEvent.Pre
- HiveMindEventHandler: ServerTickEvent.Post (Phase.END)
- InfectionEventHandler: Various entity events

No conflicts - each system operates independently.

## Next Steps

### Priority 1: Complete Phase 0 (Environmental Corruption)
1. Create EnvironmentalCorruptionHandler
2. Implement torch flickering system
3. Add sky color tinting (client-side)
4. Create whisper sound events
5. Add brief darkness pulses

### Priority 2: Implement Phase 3 (Mob Transformation)
1. Create tentacle renderer for infected mobs
2. Add texture tinting system
3. Implement glowing eyes effect
4. Add particle auras to transformed mobs
5. Create spore trail system

### Priority 3: Implement Phase 4 (World Corruption)
1. Create infected block types
2. Implement block spread mechanics
3. Add biome conversion system
4. Create Reinforcer tool to block spread
5. Add environmental changes (water, crops, trees)

### Priority 4: Implement Phase 5 (Apocalypse)
1. Universal tentacle rendering
2. Make all mobs hostile
3. Increase mob stats and spawn rates
4. Add mega-boss infected mobs
5. Implement player parasite abilities

## Context-Aware Messages (User Request)

The user requested that messages should react to player actions:
- **Eating food** → Food-related degradation messages
- **Taking damage** → Pain/healing messages
- **Placing torches** → Light/darkness messages
- **Mining blocks** → Digging/corruption messages
- **Sleeping** → Dream/nightmare messages
- **Combat** → Violence/bloodlust messages

This will be implemented as an enhancement to InfectionMessages with action-specific message arrays.

## Sound Design Notes (User Request)

The user wants whisper sounds that are:
- Creepy and unsettling
- Hard to hear (low volume, distorted)
- Random and occasional
- Context-aware to player actions

Implementation requires:
1. Custom sound event registration
2. Sound JSON files (assets/parasitemod/sounds.json)
3. Sound file assets (.ogg format)
4. Client-side sound trigger system
5. 3D positional audio (whispers from random directions)

## Summary

**What's Working:**
- ✅ Global infection phase tracking
- ✅ 50+ atmospheric chat messages
- ✅ Player food/regeneration nerfs (Phase 2)
- ✅ Player health caps and debuffs
- ✅ Phase transition broadcasting
- ✅ Automatic event integration

**What's Next:**
- Environmental effects (torch flickering, sky changes, sounds)
- Mob visual transformations (tentacles, particles)
- World block corruption and spreading
- Final apocalypse mechanics

The foundation is complete and functional. The atmospheric horror system now provides immediate psychological feedback through messages and player debuffs. Visual and audio effects will enhance this foundation dramatically.
