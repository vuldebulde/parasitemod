# Atmospheric Horror Phase System

## Overview

This system adds psychological horror and environmental distortion effects that escalate as the parasite infection spreads in the world. Players experience subtle wrongness before visible infection begins.

## Phase Progression

### Phase 0: Environmental Corruption (Pre-Infection)
**Trigger:** When total infected entities in the world reaches certain thresholds
**Duration:** Until player becomes infected

**Effects:**
- 🌧️ **Distorted Ambient Sounds**
  - Rain sounds pitch-shifted and reversed
  - Cave sounds play on surface
  - Random whispers and breathing sounds
  - Footsteps echo when alone

- 🔥 **Torch Instability**
  - Torches flicker randomly
  - 1% chance per second to extinguish
  - Relight after 5-10 seconds
  - Particle effects when flickering

- ☀️ **Sky/Light Anomalies**
  - Sun flickers (brightness pulses)
  - Sky color shifts slightly toward purple/pink
  - Random brief darkness (0.5 seconds)
  - Stars visible during day occasionally

- 💬 **Paranoia Messages**
  - Random unsettling chat messages
  - "You feel watched..."
  - "Something is wrong here..."
  - "The air feels heavy..."
  - "Did you hear that?"
  - Appears every 2-5 minutes

**Intensity Scaling:**
- 0-10 infected: No effects
- 10-50 infected: Rare effects (10% chance)
- 50-100 infected: Uncommon effects (30% chance)
- 100-200 infected: Common effects (60% chance)
- 200+ infected: Constant effects (90% chance)

### Phase 1: Active Infection Spread (Tier 1-2)
**Trigger:** Player reaches Tier 1 (Exposed) or Tier 2 (Infected)
**Effects:**

**Existing:**
- Mobs stare at player (current StareAtPlayerGoal)

**Enhanced:**
- 👁️ **Longer Staring Duration**
  - Increase from 2-4 seconds to 5-10 seconds
  - Mobs follow player with eyes only
  - Multiple mobs can stare simultaneously

- 🦠 **Visual Infection Indicators**
  - Purple spore particles around player
  - Occasional screen edge darkening
  - Subtle vignette effect

- 💬 **Infection Messages**
  - "You don't feel well..."
  - "Your vision blurs momentarily..."
  - "Something is growing inside you..."

### Phase 2: Player Physical Degradation (Tier 2-3)
**Trigger:** Player reaches Tier 2 (Infected) or Tier 3 (Mutating)

**Effects:**

- 🍖 **Reduced Food Efficiency**
  - Food gives 50% less saturation
  - Hunger depletes 25% faster
  - Food poisoning chance increased
  - Rotten flesh becomes more appealing

- ❤️ **Nerfed Regeneration**
  - Natural regeneration 50% slower
  - Regeneration potions 30% less effective
  - Maximum health reduced by 2 hearts
  - Health doesn't regenerate above 80%

- 🤢 **Physical Symptoms**
  - Nausea effect (brief, random)
  - Slowness I (periodic)
  - Mining fatigue (when hungry)
  - Screen shaking occasionally

- 💬 **Degradation Messages**
  - "Food tastes like ash..."
  - "Your body feels wrong..."
  - "Healing doesn't work like it used to..."
  - "You're changing..."

### Phase 3: Mob Transformation (Tier 3-4)
**Trigger:** Player reaches Tier 3 (Mutating) or world has 300+ infected

**Effects:**

- 👹 **Mob Visual Changes**
  - Infected mobs grow tentacles
  - Purple/pink discoloration of texture
  - Glowing purple eyes
  - Distorted body proportions
  - Particle aura constantly

- ⚔️ **Aggressive Behavior**
  - All infected mobs become hostile
  - Mobs hunt healthy mobs (existing HuntHealthyMobsGoal)
  - Erratic aggression patterns (existing ErraticAggressionGoal)
  - Infected mobs coordinate attacks

- 🌫️ **Area Effects**
  - Infected mobs leave spore trails
  - SporeCloud entities spawn periodically
  - Ground beneath infected mobs decays
  - Plants wither near infected mobs

### Phase 4: World Corruption (Tier 4+ or 500+ infected)
**Trigger:** Player reaches Tier 4 (Transformed) or world infection critical

**Effects:**

- 🧱 **Block Infection Spread**
  - Dirt → Infected Dirt (purple-tinted)
  - Grass → Corrupted Grass (dead, purple)
  - Stone → Parasitic Stone (veiny texture)
  - Wood → Rotting Wood (weakened, discolored)
  - Ores become Parasitic Ore variants

- 🌳 **Environmental Transformation**
  - Trees grow twisted and wrong
  - Water turns murky purple
  - Crops die and won't grow
  - Animals flee the area
  - New infected vegetation grows

- 🏗️ **Block Spread Mechanics**
  - Infection spreads from infected mobs (5 block radius)
  - Spreads from infected blocks to adjacent blocks
  - Spreads faster near Nexus blocks
  - Can be blocked by Reinforcer tool
  - Spread rate: 1 block per 10 seconds

- 🌍 **Biome Conversion**
  - When 80% of chunks are infected → becomes "Parasitic Wasteland" biome
  - Purple fog effects
  - Constant darkness (light level reduction)
  - Hostile mob spawn rate increased 300%
  - New infected mob variants spawn

### Phase 5: Parasitic Apocalypse (Tier 5 or 1000+ infected)
**Trigger:** Player reaches Tier 5 (Fully Parasitic) or total world domination

**Effects:**

- 🦑 **Everything Has Tentacles**
  - ALL mobs grow animated tentacles
  - Blocks have pulsing tentacle growths
  - Tentacles emerge from ground randomly
  - Sky has writhing tentacle patterns

- ⚔️ **Total Hostility**
  - EVERY mob becomes aggressive (even former passives)
  - Hostile mobs have 200% health and damage
  - Mob spawn rates increased 500%
  - Constant mob pressure on player

- 🌍 **World Completely Infected**
  - 90%+ of all blocks corrupted
  - Entire chunks become Parasitic Wasteland
  - No safe zones remain
  - Sky permanently dark purple/pink
  - Constant particle effects everywhere

- 🧠 **Hive Mind Fully Active**
  - Maximum intelligence and coordination
  - Sophisticated attack strategies
  - Multiple simultaneous coordinated attacks
  - Mobs work together perfectly

- 🎯 **Final Stage Mechanics**
  - Nexus blocks spawn naturally
  - New mega-infected boss mobs
  - Player is part of hive mind
  - May gain parasite abilities
  - Point of no return (very hard to cure)

## Implementation Plan

### 1. World Infection Tracker
**Class:** `WorldInfectionTracker`
**Location:** `com.parasitemod.infection.WorldInfectionTracker`

```java
public class WorldInfectionTracker extends SavedData {
    private int totalInfectedMobs = 0;
    private int totalInfectedPlayers = 0;
    private long lastEffectUpdate = 0;

    public InfectionPhase getCurrentPhase() {
        int total = totalInfectedMobs + (totalInfectedPlayers * 10);

        if (total < 10) return InfectionPhase.CLEAN;
        if (total < 50) return InfectionPhase.CORRUPTION_RARE;
        if (total < 100) return InfectionPhase.CORRUPTION_UNCOMMON;
        if (total < 200) return InfectionPhase.CORRUPTION_COMMON;
        return InfectionPhase.CORRUPTION_SEVERE;
    }
}
```

### 2. Environmental Effects Handler
**Class:** `EnvironmentalCorruptionHandler`
**Location:** `com.parasitemod.atmosphere.EnvironmentalCorruptionHandler`

**Responsibilities:**
- Monitor world infection level
- Trigger atmospheric effects based on phase
- Manage effect cooldowns and probabilities
- Client-side rendering effects

**Effects:**
- `flickerTorches()` - Random torch extinguishing
- `distortAmbientSounds()` - Play corrupted sounds
- `flickerSkylight()` - Brief darkness pulses
- `sendParanoiaMessage()` - Random chat messages
- `shiftSkyColor()` - Gradual purple tint

### 3. Player Infection Effects Handler
**Class:** `PlayerInfectionEffects`
**Location:** `com.parasitemod.infection.PlayerInfectionEffects`

**Responsibilities:**
- Apply player-specific infection effects
- Modify food and regeneration mechanics
- Add visual effects (vignette, particles)
- Manage status effects

**Effects:**
- `reduceFoodSaturation()` - Event handler for food consumption
- `nerfRegeneration()` - Event handler for health restoration
- `applyPhysicalSymptoms()` - Random debuffs
- `spawnInfectionParticles()` - Visual indicators

### 4. Chat Message System
**Class:** `InfectionMessages`
**Location:** `com.parasitemod.atmosphere.InfectionMessages`

**Message Categories:**
- Environmental corruption warnings
- Paranoia messages
- Infection progression messages
- Physical degradation messages

**Format:**
```java
public enum MessageCategory {
    PARANOIA(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC),
    INFECTION(ChatFormatting.DARK_PURPLE, ChatFormatting.ITALIC),
    DEGRADATION(ChatFormatting.DARK_RED, ChatFormatting.BOLD);

    private final ChatFormatting[] formatting;
}
```

## Technical Implementation

### Event Handlers Needed

1. **ServerTickEvent**
   - Update WorldInfectionTracker
   - Trigger environmental effects
   - Send paranoia messages

2. **PlayerTickEvent**
   - Apply player infection effects
   - Spawn visual particles
   - Check for degradation symptoms

3. **LivingEntityUseItemEvent.Finish**
   - Modify food saturation values
   - Apply food efficiency reduction

4. **LivingHealEvent**
   - Reduce healing effectiveness
   - Apply regeneration nerf

5. **BlockEvent.EntityPlaceEvent (Torch)**
   - Mark torches for flickering
   - Track torch positions

### Client-Side Effects

1. **Sky Rendering**
   - Hook into sky color calculation
   - Add purple tint based on infection level
   - Flicker brightness values

2. **Sound System**
   - Custom ambient sound events
   - Pitch-shift vanilla sounds
   - Add whisper/breathing sounds

3. **Screen Effects**
   - Vignette shader overlay
   - Screen shake effects
   - Brief darkness flashes

## Configuration

### Tunable Values

```java
// Phase 0 - Environmental
public static final int INFECTION_THRESHOLD_RARE = 10;
public static final int INFECTION_THRESHOLD_UNCOMMON = 50;
public static final int INFECTION_THRESHOLD_COMMON = 100;
public static final int INFECTION_THRESHOLD_SEVERE = 200;

public static final double TORCH_FLICKER_CHANCE = 0.01; // 1% per second
public static final int TORCH_RELIGHT_TIME = 100; // 5 seconds

public static final int PARANOIA_MESSAGE_MIN_INTERVAL = 2400; // 2 minutes
public static final int PARANOIA_MESSAGE_MAX_INTERVAL = 6000; // 5 minutes

// Phase 2 - Player Effects
public static final double FOOD_SATURATION_MULTIPLIER = 0.5; // 50% reduction
public static final double HUNGER_RATE_MULTIPLIER = 1.25; // 25% faster

public static final double REGENERATION_MULTIPLIER = 0.5; // 50% slower
public static final double POTION_EFFECTIVENESS = 0.7; // 30% reduction

public static final int MAX_HEALTH_REDUCTION = 4; // 2 hearts
public static final double HEALTH_CAP_PERCENTAGE = 0.8; // 80%
```

## Message Lists

### Paranoia Messages (Phase 0)
```
"You feel watched..."
"Something is wrong here..."
"The air feels heavy..."
"Did you hear that?"
"Your skin crawls..."
"Shadows move at the corner of your vision..."
"Everything seems... off..."
"You can't shake the feeling of dread..."
"The silence is deafening..."
"Something is coming..."
```

### Infection Messages (Phase 1)
```
"You don't feel well..."
"Your vision blurs momentarily..."
"Something is growing inside you..."
"Your thoughts feel foggy..."
"You hear whispers in your mind..."
"The infection spreads through you..."
"Your body tingles strangely..."
"Reality seems to shift..."
```

### Degradation Messages (Phase 2)
```
"Food tastes like ash..."
"Your body feels wrong..."
"Healing doesn't work like it used to..."
"You're changing..."
"Your hunger is insatiable..."
"Pain means nothing anymore..."
"Your flesh reshapes itself..."
"You barely recognize yourself..."
```

## Visual Design

### Particle Effects

**Phase 0:**
- None (purely audio/visual distortion)

**Phase 1:**
- Purple spore particles (SPORE_BLOSSOM_AIR tinted)
- Occasional black smoke
- Frequency: 1 particle per 20 ticks

**Phase 2:**
- Crimson spores (denser)
- Dripping purple particles
- Screen edge vignette
- Frequency: 3 particles per 20 ticks

### Color Palette

**Corruption Colors:**
- Early: `#1a0a1a` (very dark purple)
- Medium: `#4a1a4a` (dark purple)
- Severe: `#7a2a7a` (medium purple)
- Critical: `#aa4aaa` (bright purple)

**Sky Tint Progression:**
- Clean: Normal sky colors
- Rare: +2% purple tint
- Uncommon: +5% purple tint
- Common: +10% purple tint
- Severe: +20% purple tint

## Testing Checklist

### Phase 0 Testing
- [ ] Infect 10+ mobs, verify rare effects
- [ ] Infect 50+ mobs, verify uncommon effects
- [ ] Infect 100+ mobs, verify common effects
- [ ] Check torch flickering works
- [ ] Verify paranoia messages appear
- [ ] Test sky color changes
- [ ] Verify sound distortions

### Phase 1 Testing
- [ ] Get infected to Tier 1
- [ ] Verify mobs stare longer
- [ ] Check infection particles spawn
- [ ] Verify infection messages appear

### Phase 2 Testing
- [ ] Get infected to Tier 2
- [ ] Eat food, verify reduced saturation
- [ ] Take damage, verify slower regeneration
- [ ] Use healing potion, verify reduced effect
- [ ] Check physical symptom debuffs
- [ ] Verify degradation messages

## Integration with Existing Systems

### Works With:
- ✅ Existing mutation tier system (InfectionData)
- ✅ Behavior AI system (StareAtPlayerGoal)
- ✅ Particle effects (InfectionClientHandler)
- ✅ Hive Mind tracking (ParasiteHiveMind)

### New Dependencies:
- WorldInfectionTracker (tracks global infection level)
- EnvironmentalCorruptionHandler (atmospheric effects)
- PlayerInfectionEffects (player debuffs)
- InfectionMessages (chat system)

## Performance Considerations

- Environmental effects check every second (20 ticks), not every tick
- Torch flickering uses BlockPos caching, not world scanning
- Particle spawning limited by infection tier
- Message cooldowns prevent chat spam
- Sky rendering uses existing hooks, no custom shaders needed

## Files to Create

1. `WorldInfectionTracker.java` - Global infection level tracking
2. `EnvironmentalCorruptionHandler.java` - Atmospheric effects
3. `PlayerInfectionEffects.java` - Player debuffs and effects
4. `InfectionMessages.java` - Chat message system
5. `InfectionPhase.java` - Enum for corruption phases
6. `AtmosphericEventHandler.java` - Event integration

## Files to Modify

1. `InfectionEventHandler.java` - Add PlayerInfectionEffects integration
2. `StareAtPlayerGoal.java` - Increase staring duration
3. `InfectionClientHandler.java` - Add vignette and screen effects
4. `InfectionData.java` - Track when player reaches new phases

## Summary

This atmospheric horror system creates a progression of dread:

**Stage 0:** "Something is wrong but I can't tell what..."
**Stage 1:** "Oh no, I'm infected..."
**Stage 2:** "I'm losing myself..."
**Stage 3-5:** "I am the parasite now." (existing system)

The psychological horror builds before any visible infection, making the experience more immersive and terrifying.
