# Testing Guide - Parasite Mod

## Prerequisites

1. **Setup Gradle** (see GRADLE_SETUP.md)
2. **Java 21** installed
3. **Minecraft 1.21** compatible

---

## Building the Mod

```bash
# Clean previous builds
gradlew clean

# Build the mod
gradlew build

# Output location
build/libs/parasitemod-1.0.0.jar
```

---

## Running in Development

### Client (with GUI)
```bash
gradlew runClient
```

### Server (headless)
```bash
gradlew runServer
```

---

## Testing Infection System

### 1. Test Player Weapon Infection

**Steps:**
1. Start game in Creative mode
2. Open Parasite Mod creative tab
3. Get Parasitic Sword
4. Spawn a cow (vanilla spawn egg)
5. Hit the cow with the sword
6. Run command: `/data get entity @e[type=cow,limit=1,sort=nearest]`
7. **Expected:** Cow should have infection data attached
8. Wait ~20 minutes (1 Minecraft day)
9. **Expected:** Cow mutates to Tier 2, starts staring at player

### 2. Test Parasitic Zombie

**Steps:**
1. Get Parasitic Zombie spawn egg from creative tab
2. Spawn the zombie
3. **Expected:** Zombie should have green/purple particles
4. Spawn a pig nearby
5. **Expected:** Zombie attacks pig
6. **Expected:** Pig becomes infected after being hit
7. Wait for pig to mutate
8. **Expected:** Pig eventually becomes hostile (Tier 4)

### 3. Test Ore Proximity Infection

**Steps:**
1. Get Parasitic Ore blocks from creative tab
2. Place 10-20 ore blocks in a cluster
3. Spawn passive mobs nearby (within 5 blocks)
4. Wait 1-2 minutes
5. **Expected:** Some mobs become infected (low probability)
6. **Visual:** Infected mobs get spore particles

### 4. Test Spore Cloud (if implemented)

**Steps:**
1. Summon spore cloud: `/summon parasitemod:spore_cloud ~ ~ ~`
2. Spawn mobs nearby
3. **Expected:** Mobs within cloud radius get infected quickly
4. **Visual:** Green/purple particles floating in the air

---

## Testing Mutation Progression

### Tier 1: Exposed

**Timeline:** 0-20 minutes after infection

**Expected Behavior:**
- Occasional staring at player (2-3 seconds)
- Normal movement otherwise
- No aggression
- Subtle particle effects

**Test:**
```
/data get entity @e[limit=1,sort=nearest]
```
Look for `mutationTier: 1`

### Tier 2: Infected

**Timeline:** 20-40 minutes after infection

**Expected Behavior:**
- More frequent staring
- Slower movement (-10% speed)
- Slightly stronger if hostile (+10% damage)
- More visible spore particles

### Tier 3: Mutating

**Timeline:** 40-60 minutes after infection

**Expected Behavior:**
- Random aggression bursts (attack then flee)
- Avoids sunlight
- +20% damage, +10% speed
- Can spread infection on hit
- Tentacle growths (visual - if rendering implemented)

### Tier 4: Transformed

**Timeline:** 60-80 minutes after infection

**Expected Behavior:**
- Fully hostile to player and non-infected mobs
- +40% damage, +20% speed, +50% health
- Heavy spore trail
- Multiple tentacles visible
- Actively hunts healthy mobs

### Tier 5: Fully Parasitic

**Timeline:** 80+ minutes after infection

**Expected Behavior:**
- Boss-like stats (+100% damage/health, +40% speed)
- Natural armor (+4)
- Regeneration
- Intense particle aura
- Can spawn spore clouds (if implemented)
- Infects blocks while walking (Phase 7 feature)

---

## Debug Commands

### Check Entity Infection Data
```
/data get entity @e[limit=1,sort=nearest]
```

### Manually Set Mutation Tier (requires NBT editing)
```
/data merge entity @e[limit=1,sort=nearest] {ForgeData:{parasitemod:infection_data:{mutationTier:3}}}
```

### Kill All Infected Mobs
```
# No direct command - would need custom implementation
```

### Spawn Test Environment
```
# Create testing arena
/fill ~-10 ~ ~-10 ~10 ~ ~10 minecraft:stone
/fill ~-9 ~1 ~-9 ~9 ~5 ~9 minecraft:air

# Place ore cluster
/fill ~-2 ~1 ~-2 ~2 ~1 ~2 parasitemod:parasitic_ore

# Spawn test mobs
/summon minecraft:cow ~ ~1 ~3
/summon minecraft:pig ~ ~1 ~-3
/summon minecraft:sheep ~3 ~1 ~
/summon parasitemod:parasitic_zombie ~-5 ~1 ~
```

---

## Expected Console Output

### On Mod Load
```
[ParasiteMod] Parasite Mod initialized! The infection begins...
[ParasiteMod] Registered infection capability system
[ParasiteMod] Registered entity attributes
```

### On Entity Infection
```
[InfectionHelper] Cow infected with PLAYER_WEAPON
```

### On Mutation Progression
```
[InfectionData] Cow mutated to Exposed
[InfectionData] Cow mutated to Infected
...
```

---

## Performance Testing

### Stress Test: Many Infected Mobs

**Steps:**
1. Spawn 50+ mobs
2. Infect them all
3. Monitor FPS and TPS
4. **Expected:** Minimal performance impact
5. **Particle system** should not cause lag

### Stress Test: Ore Proximity

**Steps:**
1. Create large ore cluster (100+ blocks)
2. Spawn 20+ mobs nearby
3. **Expected:** Infection checks every 20 ticks shouldn't lag
4. **Performance:** Should handle 5-block radius checks efficiently

---

## Visual Verification

### Particles Per Tier

| Tier | Particles | Frequency |
|------|-----------|-----------|
| 0 | None | - |
| 1 | None | - |
| 2 | Spore Blossom Air | 5% |
| 3 | Spore + Mycelium | 15% |
| 4 | Crimson Spore + Mycelium | 30% |
| 5 | Crimson/Warped Spore + Dripping | 50% |

### Color Tinting (if implemented)

| Tier | Color | RGB |
|------|-------|-----|
| 0 | Normal | - |
| 1 | Very Dark Gray | #1a1a1a |
| 2 | Dark Gray | #4a4a4a |
| 3 | Purple-Gray | #7a4a7a |
| 4 | Purple | #aa4aaa |
| 5 | Bright Magenta | #ff00ff |

---

## Known Issues / Limitations

### Current Implementation

✅ **Working:**
- Core infection system
- Mutation tier progression (1 day per tier)
- All 4 infection sources
- Particle effects
- AI behavior changes
- Parasitic zombie mob

⚠️ **Partial:**
- Stat multipliers (basic implementation)
- Visual rendering (particles only, no model changes)

❌ **Not Yet Implemented:**
- Tentacle rendering
- Model distortions
- Player infection HUD
- Cure items/potions
- Block infection spreading
- Biome conversion
- Boss mob (advanced parasitic entity)
- Food/plants system
- Scanner tool
- Reinforcer tool

### Phase Completion Status

- ✅ Phase A: Core System
- ✅ Phase B: Infection Spreading
- ✅ Phase C: Behavior Changes
- ✅ Phase D: Visual System (Partial - particles only)
- ❌ Phase E: Player Mutation
- ❌ Phase F: Polish

---

## Troubleshooting

### Mobs Not Getting Infected

**Check:**
1. Are you using the parasitic sword? (not regular sword)
2. Is the mob immune? (check `InfectionHelper.shouldBeImmune()`)
3. Are you hitting on server side? (singleplayer = integrated server)

### No Mutation Progress

**Check:**
1. Is time passing? (check `/time query daytime`)
2. Is the mob still alive?
3. Check infection data: `/data get entity @e[limit=1,sort=nearest]`

### No Particles Showing

**Check:**
1. Are you on client side?
2. Is tier >= 2?
3. Particle settings in video options
4. Check F3 debug screen for particle count

### Parasitic Zombie Not Spawning

**Check:**
1. Did you register entity in ParasiteMod.java?
2. Did you register entity attributes?
3. Check logs for registration errors
4. Try using spawn egg from creative tab

---

## Reporting Issues

When reporting bugs, include:
1. Minecraft version
2. Forge version
3. Mod version
4. Steps to reproduce
5. Expected vs actual behavior
6. Log files (`logs/latest.log`)
7. Screenshots/video if visual bug

---

## Next Steps for Full Testing

Once Phase E and F are complete:

1. **Player Mutation Testing**
   - Test player infection
   - Test cure items
   - Test player abilities per tier
   - Test HUD overlay

2. **Advanced Features**
   - Scanner tool functionality
   - Reinforcer tool block protection
   - Block infection spreading
   - Biome conversion
   - Boss fights

3. **Balance Testing**
   - Mutation speed (currently 1 day/tier)
   - Infection probabilities
   - Stat multipliers
   - Mob difficulty progression

4. **Multiplayer Testing**
   - Sync infection data between players
   - Server performance with many infected mobs
   - PvP with infected players
