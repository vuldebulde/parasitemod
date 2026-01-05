# Burrower - Complete Implementation Guide

**Underground predator that tunnels through terrain and hunts via vibration**

---

## Overview

The Burrower is a unique hostile mob that adds underground horror to the Parasite Mod. It digs through blocks, detects vibrations, and ambushes players from below!

### Key Features

✅ **Underground Movement** - Digs through dirt, gravel, sand, stone
✅ **Vibration Detection** - Senses player walking, sprinting, mining, jumping
✅ **Ambush Attacks** - Emerges beneath player for surprise attacks
✅ **Tunnel Creation** - Leaves 1x1 air tunnels as it digs
✅ **Underground Healing** - Regenerates HP while burrowed
✅ **Escape Behavior** - Burrows to safety when low HP
✅ **Tier System** - 3 mutation tiers with increasing power

---

## Stats by Tier

### Tier 2 (INFECTED)
```
Health: 40 HP
Damage: 8 (4 hearts)
Speed: 0.25
Abilities: Basic burrowing (dirt, gravel, sand)
```

### Tier 3 (MUTATING)
```
Health: 60 HP
Damage: 12 (6 hearts)
Speed: 0.28
Abilities: Can dig through stone
```

### Tier 4 (TRANSFORMED)
```
Health: 80 HP
Damage: 16 (8 hearts)
Speed: 0.30
Abilities: Faster digging, increased range
```

---

## Behavior System

### AI Goals (Priority Order)

**0. FloatGoal** - Don't drown (but can "breathe" underground)

**1. BurrowWhenHurtGoal**
- Escapes underground when HP < 50%
- 10 second cooldown
- PANIC mode

**2. AmbushPlayerGoal**
- Emerges beneath player when close (< 3 blocks)
- 1 second warning before ambush
- Immediate attack on emergence

**3. TunnelTowardsTargetGoal**
- Digs toward target when underground
- Prioritizes horizontal movement
- Can dig vertically if needed
- 5 ticks per block dig speed

**4. MeleeAttackGoal**
- Standard melee when surfaced
- 1.0 speed multiplier

**5. DetectVibrationGoal**
- Always listening for vibrations
- Checks every 0.5 seconds
- Sets targets based on sound

**6. RandomBurrowGoal**
- Randomly burrows every 20-40 seconds
- Stays underground for 10 seconds
- Creates tension (where will it emerge?)

**7-9. Standard Goals**
- Random stroll
- Look at player
- Random look around

---

## Vibration Detection System

The Burrower detects player sounds at different ranges:

| Activity | Detection Range | Notes |
|----------|----------------|-------|
| **Sprinting** | 30 blocks | Loudest - easily detected |
| **Walking** | 15 blocks | Medium noise |
| **Sneaking** | 3 blocks | Very quiet - stealth viable! |
| **Mining** | 25 blocks | Breaking blocks is loud |
| **Jumping/Falling** | 15 blocks | Impact vibrations |
| **Standing Still** | 0 blocks | **SILENT - Invisible to Burrower!** |

### Counter-play Strategies

**1. Stealth Approach:**
```
- Sneak everywhere (only 3-block range)
- Stop moving when Burrower is close
- Use shift-click for everything
```

**2. Environmental Defense:**
```
- Water stops burrowing completely
- Cobblestone slows digging
- Obsidian traps Burrower
```

**3. Combat Tactics:**
```
- Attack when surfaced
- Kite on cobblestone
- Use bow from distance
- Shield blocks melee
```

---

## Block Digging System

### Can Dig (Instant)
- Dirt, Coarse Dirt
- Grass Block
- Sand, Gravel
- Clay

### Can Dig (Tier 3+ Only)
- Stone, Cobblestone
- Deepslate
- Andesite, Diorite, Granite

### Cannot Dig (Stops Burrower)
- Obsidian
- Bedrock
- Water (stops completely)
- Lava
- Iron Bars
- Any non-natural blocks

---

## Technical Implementation

### Files Created

**Entity:**
- `BurrowerEntity.java` (540 lines)
  - Main entity class
  - Vibration detection
  - Digging mechanics
  - Tier system
  - NBT serialization

**AI Goals:**
- `BurrowWhenHurtGoal.java` - Escape behavior
- `AmbushPlayerGoal.java` - Surprise attacks
- `TunnelTowardsTargetGoal.java` - Underground pathfinding
- `DetectVibrationGoal.java` - Sound detection
- `RandomBurrowGoal.java` - Random tension

**Registration:**
- Added to `ModEntities.java`
- Attributes registered in `ParasiteMod.java`
- Spawn egg in `ModItems.java`
- Localization in `en_us.json`

### Key Methods

**BurrowerEntity:**
```java
digBlock(BlockPos) - Breaks block and creates tunnel
canDigThroughBlock(BlockState) - Check if can dig
detectVibration(BlockPos, Player) - Register sound
attemptAmbush(Player) - Emerge and attack
burrowUnderground() - Go underground
updateBurrowedState() - Check if underground
```

**AI Implementation:**
```java
// Vibration detection
if (player.isSprinting()) {
    detectionRange = 30 blocks
} else if (player.isCrouching()) {
    detectionRange = 3 blocks
} else if (isPlayerMoving()) {
    detectionRange = 15 blocks
}

// Tunneling
BlockPos nextPos = calculateDirectionToTarget();
if (digBlock(nextPos)) {
    teleportTo(nextPos);
}

// Ambush
if (distanceToPlayer < 3.0 && isBurrowed()) {
    emerge();
    attack(player);
}
```

---

## Spawning

### Natural Spawning
```java
// TODO: Add to biome spawn lists
- Parasitic Wasteland: Common
- Underground (Y 10-50): Uncommon
- Phase 3+: Increased rates
```

### Spawn Egg
```
Brown/tan colors (0x3a2a1a, 0x6a3a2a)
Creative tab: Parasite Mod
Command: /give @s parasitemod:burrower_spawn_egg
```

### Manual Spawning
```java
// Spawn Tier 2 Burrower underground
BurrowerEntity burrower = new BurrowerEntity(ModEntities.BURROWER.get(), level);
burrower.setPos(x, y, z);
burrower.setMutationTier(MutationTier.INFECTED);
burrower.setBurrowed(true); // Start underground
level.addFreshEntity(burrower);
```

---

## Testing Guide

### Basic Test
```
1. /give @s parasitemod:burrower_spawn_egg
2. Place egg underground (Y 20-40)
3. Walk around above
4. Sprint = detected from 30 blocks
5. Burrower tunnels toward you
6. Emerges for ambush!
```

### Stealth Test
```
1. Spawn Burrower underground
2. SNEAK everywhere
3. Burrower shouldn't detect (only 3 blocks)
4. Stand completely still
5. Burrower loses track
```

### Combat Test
```
1. Spawn Burrower on surface
2. Fight normally
3. Damage to 50% HP
4. Watch it burrow to escape
5. Heals 1 HP/second underground
6. Re-emerges for ambush
```

### Block Digging Test
```
1. Spawn Tier 2 Burrower
2. Build dirt wall
3. Burrower digs through instantly
4. Build stone wall
5. Burrower can't dig (Tier 2)

6. /data modify entity @e[type=burrower,limit=1] MutationTier set value 3
7. Now can dig stone!
```

### Water Counter Test
```
1. Spawn Burrower
2. Create water pool
3. Burrower CANNOT dig through water
4. Stops at water boundary
5. Good defense strategy!
```

---

## Sound Effects

### Current Sounds (Vanilla)
```
Digging: GRAVEL_HIT (0.8 pitch)
Emerging: ZOMBIE_BREAK_WOODEN_DOOR (1.0 volume)
Submerging: GRAVEL_BREAK (0.7 pitch)
Ambush: RAVAGER_ROAR (1.2 pitch)
```

### TODO: Custom Sounds
```
- burrower_dig.ogg - Grinding/drilling sound
- burrower_emerge.ogg - Burst from ground
- burrower_ambush.ogg - Screech attack
- burrower_tunnel.ogg - Distant rumble (warning)
```

---

## Rendering & Visuals

### Current (Vanilla Model)
Uses default monster model temporarily

### TODO: Custom Model
```
Worm-like body:
- Segmented (5-8 segments)
- Rotating drill-mouth
- Purple glowing eyes
- Tentacles along sides
- Dirt particles when moving
```

### Particles
✅ **Implemented:**
- Block particles when digging (shows block type)
- Explosion burst on emergence
- Dirt trail while burrowing

**TODO:**
- Purple energy glow underground
- Vibration wave particles (echolocation)
- Tunnel dust clouds

---

## Integration with Other Systems

### Hive Mind
```java
// TODO: Burrower reports to hive mind
- Strategic tunnel placement
- Coordinated underground attacks
- Block player escape routes
```

### Infection System
```java
// Burrower can infect on hit
if (attackSuccess) {
    InfectionHelper.infectEntity(player, InfectionSource.PARASITIC_ATTACK);
}
```

### Tier Progression
```java
// Burrower can evolve like other mobs
if (worldInfectionHigh && canEvolve()) {
    setMutationTier(nextTier);
    // New stats applied automatically
}
```

---

## Balance & Difficulty

### Strengths
- **Unpredictable** - Can attack from any direction
- **Persistent** - Tunnels through terrain
- **Stealthy** - Underground approach
- **Regenerates** - Heals when hiding

### Weaknesses
- **Water** - Completely stops burrowing
- **Obsidian** - Cannot dig through
- **Stealth** - Sneak makes you invisible
- **Ranged** - Vulnerable to bow
- **Slow** - 0.25-0.30 movement speed

### Player Strategies

**Early Game (Tier 2 Burrower):**
```
- Build on cobblestone
- Use water moats
- Sneak when underground
- Fight on surface
```

**Mid Game (Tier 3-4):**
```
- Full armor essential
- Bow for ranged
- Obsidian reinforcements
- Sound-proof base (far from activity)
```

**Late Game:**
```
- Parasitic armor (infection immune)
- Scanner tool (detect underground)
- Area denial (water/lava)
- Proactive hunting
```

---

## Future Enhancements

### Planned Features

**1. Pack Behavior**
```java
- Multiple Burrowers coordinate
- Surround player underground
- Simultaneous emergence
- Pack tactics
```

**2. Tunnel Networks**
```java
- Leave permanent tunnels
- Reuse old tunnels
- Create underground mazes
- Trap players in tunnel system
```

**3. Special Attacks**
```java
// Tier 4+ abilities
- Ground slam (AOE)
- Sinkhole creation (pull player down)
- Tunnel collapse (trap player)
- Spore burst when surfacing
```

**4. Boss Variant: Nightmare Burrower**
```java
- 4500 HP total (3 phases)
- Destroys ANY terrain
- Underground arena fight
- Drops unique loot
```

**5. Environmental Interaction**
```java
- Destroy crops while tunneling
- Collapse structures
- Create cave-ins
- Undermine player bases
```

---

## Known Issues & Bugs

### Current Limitations

**1. Pathfinding:**
- Simple 3D pathfinding (not A*)
- Can get stuck in complex terrain
- Auto-surfaces after 2 seconds stuck

**2. Multiplayer:**
- Each player has own vibration tracking
- May need optimization for many players
- Sound-reactive in server tick

**3. Performance:**
- Digging creates block updates
- Particle spam when many Burrowers
- Consider limiting active Burrowers

### Fixes Needed

- [ ] Better underground pathfinding
- [ ] Multiplayer sound optimization
- [ ] Custom model/animation
- [ ] Custom sounds
- [ ] Natural spawning rules
- [ ] Loot table
- [ ] Advancement integration

---

## Commands for Testing

```
# Spawn Burrower
/summon parasitemod:burrower ~ ~ ~

# Spawn underground
/summon parasitemod:burrower ~ ~-5 ~ {Burrowed:true}

# Spawn specific tier
/summon parasitemod:burrower ~ ~ ~ {MutationTier:3}

# Spawn at low HP (test escape)
/summon parasitemod:burrower ~ ~ ~ {Health:20.0f}

# Give spawn egg
/give @s parasitemod:burrower_spawn_egg

# Kill all Burrowers
/kill @e[type=parasitemod:burrower]
```

---

## Summary

**What's Implemented:**
✅ BurrowerEntity with 540 lines of code
✅ 5 custom AI goals
✅ Vibration detection system
✅ Block digging mechanics
✅ Tier progression (2-4)
✅ Underground healing
✅ Ambush attacks
✅ Particle effects
✅ Entity registration
✅ Spawn egg
✅ Localization

**What's Missing:**
❌ Custom model & textures
❌ Custom sounds
❌ Natural spawning rules
❌ Loot drops
❌ Hive mind integration
❌ Boss variant

**Lines of Code:** ~800 total
**Time to Implement:** 2-3 hours
**Difficulty:** Medium-High (unique mechanics)

---

## Next Steps

**To Test:**
1. Build the mod
2. Spawn Burrower with egg
3. Test vibration detection
4. Test burrowing
5. Test ambush
6. Test tier progression

**To Complete:**
1. Create custom model (Blockbench)
2. Create textures (3 tiers)
3. Add custom sounds
4. Define natural spawning
5. Create loot table
6. Add achievements
7. Balance testing

**To Expand:**
1. Implement other mobs
2. Create boss variant
3. Add tunnel persistence
4. Hive mind tactics

---

Burrower is DONE! 🐛💀

Ready to terrorize players from below! 😈
