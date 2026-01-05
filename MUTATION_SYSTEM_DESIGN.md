# Mutation System - Complete Design Document

## Overview
Et komplet infection/mutation system hvor ALLE mobs (inklusive spilleren) kan blive inficeret og gradvist mutere gennem 5+ tiers over flere in-game dage.

---

## Mutation Tier System

### Tier Progression (6 Tiers Total)
| Tier | Name | Duration | Behavior | Visual Changes |
|------|------|----------|----------|----------------|
| 0 | Healthy | - | Normal | Normal appearance |
| 1 | Exposed | 1 day | Subtle: occasional staring, slow movements | Eyes slightly darker |
| 2 | Infected | 1 day | Uncomfortable: twitching, weird sounds, stares longer | Veins visible, skin discoloration |
| 3 | Mutating | 1 day | Erratic: random aggression bursts, avoids light | Small tentacle growths, glowing spots |
| 4 | Transformed | 1 day | Hostile: attacks players/mobs, faster, stronger | Multiple tentacles, parasitic texture |
| 5 | Fully Parasitic | Permanent | Fully hostile: buffed stats, special abilities | Completely transformed, boss-like |

**Total mutation time:** 4-5 Minecraft days (80-100 real minutes)

---

## Technical Architecture

### 1. Core Components

#### A. InfectionData (Capability/Component)
Attached to every `LivingEntity` (mobs + player)

```java
public class InfectionData {
    private int mutationTier = 0;           // 0-5
    private int mutationProgress = 0;       // Ticks towards next tier
    private InfectionSource source;         // How they got infected
    private boolean isImmune = false;       // Some mobs might be immune

    // Constants
    private static final int TICKS_PER_TIER = 24000; // 1 Minecraft day

    // Methods
    public void tick(LivingEntity entity) { ... }
    public void progressMutation() { ... }
    public void applyTierEffects(LivingEntity entity) { ... }
    public void spreadInfection(LivingEntity entity) { ... }
}
```

#### B. InfectionSource (Enum)
```java
public enum InfectionSource {
    PARASITIC_ATTACK,    // Hit by parasitic mob
    ORE_PROXIMITY,       // Standing near parasitic ore
    SPORE_CLOUD,         // In spore cloud area
    PLAYER_WEAPON,       // Hit by parasitic weapon
    UNKNOWN
}
```

#### C. MutationTier (Enum)
```java
public enum MutationTier {
    HEALTHY(0, "Healthy", 0x000000),
    EXPOSED(1, "Exposed", 0x1a1a1a),
    INFECTED(2, "Infected", 0x4a4a4a),
    MUTATING(3, "Mutating", 0x7a4a7a),
    TRANSFORMED(4, "Transformed", 0xaa4aaa),
    FULLY_PARASITIC(5, "Fully Parasitic", 0xff00ff);

    // Each tier has behavior modifiers, visual effects, stat changes
}
```

---

### 2. Infection Spreading Mechanics

#### A. Parasitic Mob Attacks
```java
// In ParasiticZombieEntity (or any parasitic mob)
@Override
public boolean doHurtTarget(Entity target) {
    boolean result = super.doHurtTarget(target);
    if (result && target instanceof LivingEntity living) {
        InfectionHelper.infectEntity(living, InfectionSource.PARASITIC_ATTACK);
    }
    return result;
}
```

#### B. Ore Proximity Infection
```java
// TickEvent handler
public static void onLivingTick(LivingEntity entity) {
    if (isNearParasiticOre(entity, 5 blocks radius)) {
        // 0.1% chance per tick to get infected
        if (random.nextFloat() < 0.001f) {
            InfectionHelper.infectEntity(entity, InfectionSource.ORE_PROXIMITY);
        }
    }
}
```

#### C. Spore Cloud Infection
```java
// SporeCloudEntity (area effect entity)
@Override
public void tick() {
    List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(
        LivingEntity.class,
        getBoundingBox().inflate(3.0)
    );

    for (LivingEntity entity : nearbyEntities) {
        if (random.nextFloat() < 0.05f) { // 5% chance per tick
            InfectionHelper.infectEntity(entity, InfectionSource.SPORE_CLOUD);
        }
    }
}
```

#### D. Player Weapon Infection
```java
// In ParasiticSwordItem
@Override
public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
    boolean result = super.hurtEnemy(stack, target, attacker);
    InfectionHelper.infectEntity(target, InfectionSource.PLAYER_WEAPON);
    return result;
}
```

---

### 3. Behavior Changes Per Tier

#### Tier 1: Exposed (Subtle)
- **Passive Mobs:** Occasionally stop moving and stare at player for 2-3 seconds
- **Hostile Mobs:** No change yet
- **Sounds:** Occasional ambient sound (faint whisper)

#### Tier 2: Infected (Uncomfortable)
- **Passive Mobs:**
  - Stare at player more frequently (every 30 seconds)
  - Random head twitching
  - Slower movement (-10% speed)
- **Hostile Mobs:** Slightly more aggressive (+10% damage)
- **Sounds:** Distorted mob sounds

#### Tier 3: Mutating (Erratic)
- **Passive Mobs:**
  - Random aggression bursts (attack player for 5 seconds, then flee)
  - Avoid sunlight (seek shade)
  - Twitching intensifies
- **Hostile Mobs:**
  - +20% damage, +10% speed
  - Target other non-infected mobs
- **Sounds:** Gurgling/parasitic sounds

#### Tier 4: Transformed (Hostile)
- **All Mobs Become Hostile:**
  - Attack players AND non-infected mobs
  - +40% damage, +20% speed, +50% health
  - Spread infection on hit (100% chance)
- **AI Changes:**
  - Actively hunt healthy mobs
  - Group behavior (parasitic mobs group together)
- **Sounds:** Full parasitic sounds

#### Tier 5: Fully Parasitic (Boss-like)
- **Stats:**
  - +100% damage, +40% speed, +100% health
  - Natural armor (+4 points)
  - Regeneration (0.5 HP/second)
- **Abilities:**
  - Spawn spore clouds periodically
  - Infect blocks they walk on
  - Leap attack (like spiders)
- **Sounds:** Terrifying boss-like sounds

---

### 4. Visual Changes System

#### A. Texture Overlays (Layer System)
```java
// Render layers for mutation
public class MutationRenderLayer extends RenderLayer {
    @Override
    public void render(LivingEntity entity, ...) {
        InfectionData data = InfectionHelper.getInfectionData(entity);
        int tier = data.getMutationTier();

        // Render tentacles, glowing spots, texture overlay based on tier
        if (tier >= 3) renderTentacles(entity, tier);
        if (tier >= 2) renderVeins(entity, tier);
        if (tier >= 4) renderGlow(entity, tier);
    }
}
```

#### B. Model Modifications
- **Tier 1-2:** Color tint changes (darker, greenish)
- **Tier 3:** Small tentacle models added to body
- **Tier 4:** Multiple tentacles, body distortions
- **Tier 5:** Full parasitic transformation (new model parts)

#### C. Particle Effects
- **Tier 1:** None
- **Tier 2:** Occasional spore particles
- **Tier 3:** Regular spore particles
- **Tier 4:** Constant spore trail
- **Tier 5:** Heavy spore aura + dripping effects

---

### 5. Player Mutation System

#### A. Player Infection Tracking
```java
// Capability attached to Player
public class PlayerInfectionData extends InfectionData {
    private boolean hasSymptoms = false;
    private List<MutationAbility> unlockedAbilities = new ArrayList<>();
    private List<MutationDrawback> activeDrawbacks = new ArrayList<>();
}
```

#### B. Player Mutation Effects Per Tier

**Tier 1: Exposed**
- Visual: Screen occasionally blurs for 1 second
- Effect: None yet
- HUD: Small infection indicator appears

**Tier 2: Infected**
- Visual: Veins appear on edges of screen
- Effects:
  - Hunger depletes 20% faster
  - Mining fatigue I occasionally
- Abilities: None
- Drawbacks: Villagers avoid you

**Tier 3: Mutating**
- Visual: Green tint to screen edges, hand model shows veins
- Effects:
  - Poison resistance I
  - Occasional strength I bursts
- Abilities:
  - Can infect mobs you hit (passive)
- Drawbacks:
  - Iron golems become hostile
  - Take damage in sunlight (0.5 HP/sec)

**Tier 4: Transformed**
- Visual: Heavy green overlay, tentacle appears on hand in first person
- Effects:
  - Poison immunity
  - Strength II
  - Speed I
  - Natural regeneration
- Abilities:
  - Life steal on melee attacks
  - Can spawn small spore clouds
- Drawbacks:
  - ALL passive mobs flee
  - Villages mark you as enemy
  - Cannot sleep (parasites keep you awake)
  - Constant hunger

**Tier 5: Fully Parasitic**
- Visual: Full parasitic overlay, tentacles visible in first person
- Effects:
  - Strength III, Speed II, Resistance I
  - Full poison/wither immunity
  - Night vision
  - Water breathing (parasitic adaptation)
- Abilities:
  - Infect blocks by walking (creates parasitic dirt)
  - Summon parasitic mobs
  - Tentacle melee attack (right click)
  - Wall climbing
- Drawbacks:
  - Cannot use beds
  - Cannot trade with villagers
  - Take damage from milk/healing potions
  - Sunlight damage increased (1 HP/sec)

#### C. Player Cure System
```java
// Cure items/methods
- Milk: Reduces mutation tier by 1 (only works Tier 1-2)
- Golden Apple: Reduces tier by 1 (works Tier 1-3)
- Cure Potion: Reduces tier by 2 (works Tier 1-4)
- Complete Cure: Special item, removes all infection (works all tiers)
```

---

### 6. File Structure

```
src/main/java/com/parasitemod/
├── infection/
│   ├── InfectionData.java
│   ├── InfectionDataProvider.java (capability provider)
│   ├── InfectionHelper.java (utility methods)
│   ├── InfectionSource.java (enum)
│   ├── MutationTier.java (enum)
│   └── PlayerInfectionData.java
├── infection/effects/
│   ├── MutationEffect.java (base class)
│   ├── TierEffects.java (effects per tier)
│   └── PlayerMutationEffects.java
├── infection/behavior/
│   ├── InfectedMobBehavior.java
│   ├── StareAtPlayerGoal.java (Tier 1-2 AI)
│   ├── ErraticAggressionGoal.java (Tier 3 AI)
│   ├── HuntHealthyMobsGoal.java (Tier 4-5 AI)
│   └── SpreadInfectionGoal.java
├── infection/render/
│   ├── MutationRenderLayer.java
│   ├── TentacleRenderer.java
│   ├── ParasiteOverlayRenderer.java (for player HUD)
│   └── MutationParticles.java
├── entity/
│   ├── ParasiticZombieEntity.java (starter mob)
│   └── SporeCloudEntity.java
└── core/init/
    └── ModInfections.java (registration)
```

---

### 7. Implementation Order

#### Phase A: Core System (Priority 1)
1. Create InfectionData capability system
2. Create MutationTier enum with basic effects
3. Create InfectionHelper utility class
4. Add tick handler for mutation progression
5. Test: Manually infect mob and watch it progress through tiers

#### Phase B: Infection Spreading (Priority 2)
6. Implement parasitic attack infection
7. Implement ore proximity infection
8. Implement spore cloud entity
9. Implement player weapon infection
10. Test: Verify all infection sources work

#### Phase C: Behavior Changes (Priority 3)
11. Create custom AI goals for each tier
12. Implement tier-specific behavior modifications
13. Add passive → hostile conversion at Tier 4
14. Test: Watch cow mutate and become hostile

#### Phase D: Visual System (Priority 4)
15. Create render layers for mutations
16. Add tentacle models/rendering
17. Add particle effects per tier
18. Add color tinting system
19. Test: Visual changes appear correctly

#### Phase E: Player Mutation (Priority 5)
20. Extend system to support player
21. Implement player-specific effects per tier
22. Create HUD overlay for infection display
23. Add player abilities and drawbacks
24. Implement cure system
25. Test: Player infection and cure

#### Phase F: Polish (Priority 6)
26. Add sounds per tier
27. Add localization
28. Balance stats and timings
29. Add config file for customization
30. Full integration testing

---

### 8. Config Options

```java
// config/parasitemod-common.toml
[infection]
    # Ticks per mutation tier (default: 24000 = 1 day)
    ticksPerTier = 24000

    # Can players get infected?
    playerInfectionEnabled = true

    # Ore proximity infection chance per tick
    oreInfectionChance = 0.001

    # Parasitic attack infection chance
    attackInfectionChance = 1.0

    # Spore cloud infection chance per tick
    sporeInfectionChance = 0.05

    # Immune mob types (comma separated)
    immuneMobs = "minecraft:ender_dragon,minecraft:wither"
```

---

### 9. Data Sync & Networking

```java
// Network packets for syncing infection data
- InfectionSyncPacket: Syncs infection tier to client for rendering
- PlayerInfectionPacket: Syncs player infection for HUD
- InfectionSpreadPacket: Notifies client when infection spreads (particles)
```

---

## Summary

Dette system giver:
- ✅ Alle mobs kan blive inficeret
- ✅ 6 tiers (0-5) med gradvis progression
- ✅ 4-5 dage total mutation tid
- ✅ Realistisk behavior changes (staring → twitching → aggression)
- ✅ Visual transformations (tentacles, textures)
- ✅ Player kan også mutere med abilities/drawbacks
- ✅ Multiple infection sources
- ✅ Cure system for player

**Estimated complexity:** VERY HIGH
**Estimated implementation time:** Large project (many files and systems)
**Epic factor:** 🔥🔥🔥 EXTREMELY COOL!

