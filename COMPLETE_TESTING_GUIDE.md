# Complete Testing Guide - Parasite Mod

## Overview

This guide covers testing ALL implemented features of the Parasite Mod, from basic infection to advanced hive mind AI and atmospheric horror effects.

## Quick Start - Minimal Test

**Goal:** Verify mod loads and basic features work (5 minutes)

1. **Build and run:**
   ```bash
   gradle build
   cd run
   # Or launch from IDE
   ```

2. **Check mod loaded:**
   - Main menu → Mods
   - Find "Parasite Mod" in list
   - Version should match

3. **Test basic items:**
   - Creative mode
   - Open creative inventory
   - Search "parasite"
   - Should see: sword, pickaxe, armor, ores, spawn eggs

4. **Test basic infection:**
   - Spawn a cow: `/summon cow ~ ~ ~`
   - Give yourself parasitic sword: `/give @s parasitemod:parasitic_sword`
   - Hit cow with sword
   - Check console: Should see infection message

✅ **If these work, mod is functioning!**

---

## Phase-by-Phase Testing

### Phase 0: Environmental Corruption

**Requirements:** 10-200 infected entities

#### Test 1: World Infection Tracking
```bash
# Spawn and infect multiple mobs
/summon zombie ~ ~ ~ {CustomName:'["Test1"]'}
# Repeat 10-20 times
# Hit each with parasitic sword

# Check console for:
[World Infection] Phase changed: Clean → Subtle Corruption
```

**Expected:** Phase transitions at 10, 50, 100, 200 infected

#### Test 2: Paranoia Messages
```
1. Infect 10+ mobs
2. Wait in-game (don't skip time)
3. Expected: Within 2-5 minutes, chat message appears:
   - "You feel watched..."
   - "Something is wrong here..."
   - Gray italic text
```

**Frequency:**
- 10 infected: Very rare (may take 5+ min)
- 50 infected: Occasional (1-2 min)
- 100 infected: Common (30-60 sec)
- 200+ infected: Constant (every 30 sec)

#### Test 3: Torch Flickering
```
1. Build a room with 20-30 torches
2. Infect 50-100 mobs
3. Stand in center of room
4. Wait and observe

Expected:
- Torches randomly extinguish with smoke poof
- Air for 5-10 seconds
- Small flickers before relighting
- Torch relights with flame burst
```

**Frequency:**
- 50 infected: 1 torch every 1-2 minutes
- 100 infected: 1 torch every 30-60 seconds
- 200 infected: Multiple torches flickering constantly

#### Test 4: Whisper Sounds (IF SOUND FILES PRESENT)
```
1. Add at least whisper_1.ogg to sounds/ambient/
2. Infect 50+ mobs
3. Wait in quiet area

Expected:
- Whispers from random directions every 30s-2min
- Hard to hear, creepy
- 3D positional audio
- Subtitle: "Whispers echo..."
```

**Note:** Will only work if .ogg files are in place!

---

### Phase 1: Player Infection

**Requirements:** Player infected to Tier 1+

#### Test 1: Get Infected
```bash
# Method 1: Spawn parasitic zombie
/summon parasitemod:parasitic_zombie ~ ~ ~

# Let it hit you

# Method 2: Spawn spore cloud
/summon parasitemod:spore_cloud ~ ~1 ~

# Walk through it

# Method 3: Hit yourself with infected mob
# (Use any mob hit with parasitic sword)
```

**Verification:**
- Check console: Should see infection tier messages
- Wait 1 Minecraft day (20 minutes real time)
- Tier should progress: 0 → 1 → 2 → 3 → 4 → 5

#### Test 2: Infection Messages
```
After getting infected:
- Tier 1: "You don't feel well..."
- Tier 2: "Something is growing inside you..."
- Tier 3: "Your body feels wrong..."
- Purple/red italic text
```

**Expected:** Messages every 2-5 minutes based on tier

#### Test 3: Breathing Sounds (IF SOUND FILES PRESENT)
```
1. Get infected to Tier 1+
2. Wait in quiet area

Expected:
- Heavy/slow breathing sounds
- Feels "internal" (not positional)
- More frequent with higher tier
- Tier 1: Rare
- Tier 5: Very common
```

---

### Phase 2: Player Physical Effects

**Requirements:** Player Tier 2+ (Infected or Mutating)

#### Test 1: Food Nerf
```
1. Get infected to Tier 2
2. Eat any food (e.g., bread, steak)
3. Check saturation bar

Expected:
- Tier 2: Food gives 70% saturation
- Tier 3: Food gives 50% saturation
- Tier 4: Food gives 30% saturation
- Tier 5: Food gives 10% saturation

Compare to eating when healthy - much less filling!
```

**Verification:**
- Hunger depletes faster
- Need to eat more often
- Occasional message: "Food tastes like ash..."

#### Test 2: Regeneration Nerf
```
1. Get infected to Tier 2
2. Take damage (fall, mob hit)
3. Observe healing rate

Expected:
- Tier 2: Heals 70% as fast
- Tier 3: Heals 50% as fast
- Very slow regeneration
```

**Test with potion:**
```
/give @s minecraft:potion{Potion:"minecraft:healing"}
# Use it while infected
# Heals less than normal
```

#### Test 3: Health Cap
```
1. Get infected to Tier 2
2. Check max health

Expected:
- Tier 2: 18 HP (9 hearts) max
- Tier 3: 16 HP (8 hearts) max
- Tier 4: 14 HP (7 hearts) max
- Health won't regenerate above cap
```

#### Test 4: Physical Symptoms
```
Get infected to Tier 3+

Expected random effects:
- Nausea (screen wobble)
- Weakness (less damage)
- Slowness (slower movement)
- Mining fatigue (slower mining)

Tier 5 bonuses:
- Damage resistance
- Night vision (can see in dark!)
```

---

### Phase 3: Hive Mind AI (Advanced)

**Requirements:** 50+ observations, Scout entities

#### Test 1: Scout Behavior
```bash
# Spawn a scout near you
/summon parasitemod:scout ~ ~ ~

Expected behavior:
- Goes invisible after 5 seconds
- Follows you from ~20 blocks away
- Doesn't attack
- Observes you
- Every 30 seconds submits report

Check console:
[Scout] Observing player at [X, Y, Z]
[Hive Mind] Received scout report...
```

#### Test 2: Player Behavior Learning
```
1. Spawn 2-3 scouts
2. Move around naturally for 5-10 minutes:
   - Build a base
   - Use same path multiple times
   - Return to base frequently

3. Check console for learning:
   [Hive Mind] Detected escape route at [X, Y, Z]
   [Hive Mind] Base location identified at [X, Y, Z]
```

**Required:** 50+ observations before attack plan

#### Test 3: Attack Plan Creation
```
After 50+ observations:

Expected console output:
[Hive Mind] New attack plan created for player: <UUID>
[Hive Mind] Strategy: Block Escape Route
[Hive Mind] Executing attack plan: ...
```

#### Test 4: Coordinated Attack
```
After attack plan created:

Expected:
- Mobs spawn in circle around you (15-25 blocks)
- Some mobs spawn at your escape routes
- Mobs rally to a convergence point
- After 2.5 minutes, they attack simultaneously
- Console shows coordination messages
```

**Verify:**
- Multiple mobs attack at once
- Some block escape routes
- They work together (not random)

---

### Phase 4: Mob Behavior Changes

#### Test 1: Tier 1-2 Staring (Creepy!)
```bash
# Infect a passive mob (cow, pig, sheep)
/summon cow ~ ~ ~
# Hit with parasitic sword
# Wait 1 Minecraft day for Tier 2

Expected:
- Mob stops moving
- Turns to stare at you
- Stares for 5-10 seconds
- No attack, just... staring
- CREEPY!
```

#### Test 2: Tier 3 Erratic Aggression
```
# Infect mob to Tier 3 (wait 2 Minecraft days)

Expected:
- Mob attacks you
- Attacks for 5 seconds
- Suddenly flees for 3 seconds
- Attacks again
- Erratic, unpredictable behavior
```

#### Test 3: Tier 4-5 Hunting
```
# Infect mob to Tier 4-5

Expected:
- Mob becomes fully hostile
- Hunts healthy mobs actively
- Hunts players
- Aggressive all the time
- Infects other mobs on hit
```

---

## Attack Execution Testing

### Test Full Hive Mind Loop

**Setup (10-15 minutes):**
```
1. Spawn 3 scouts:
   /summon parasitemod:scout ~5 ~ ~
   /summon parasitemod:scout ~-5 ~ ~
   /summon parasitemod:scout ~ ~ ~5

2. Build a small base with clear entrance/exit

3. Walk around for 5 minutes:
   - Enter/exit base using same path
   - Do normal activities

4. Wait for 50+ observations
```

**Expected Attack Sequence:**

```
Phase 1 - PLANNING:
[Hive Mind] 50 observations reached
[Hive Mind] Creating attack plan...
[Hive Mind] Strategy: Block Escape Route

Phase 2 - PREPARING:
[Hive Mind] Executing attack plan
[AttackExecutor] Executing Block Escape with 6 mobs
[AttackExecutor] Spawned blocker at [escape route]

Phase 3 - RALLYING:
[MobCoordinator] Sent GROUP_UP to 6 mobs
Mobs converge to rally point

Phase 4 - ATTACKING (after 2.5 min):
[AttackExecutor] Rally complete - sending attack command
[MobCoordinator] Sent ATTACK_TARGET to 6 mobs
All mobs attack you simultaneously!
```

**Verify:**
- ✅ Mobs spawn at your escape route
- ✅ Mobs rally together first
- ✅ Coordinated attack after rally
- ✅ Console shows all coordination messages

---

## Command System Testing

### Test Individual Commands

#### MoveToCommand
```
Expected: Mob navigates to specific position
Speed: Normal movement speed
Duration: 5 minutes max
Completion: Arrives within 2 blocks OR expires
```

#### BlockAreaCommand
```
Expected: Mob patrols area, becomes aggressive
Patrol: Random positions within radius
Duration: 10 minutes
Priority: 8 (high)
```

#### AttackTargetCommand
```
Expected: Mob hunts specific player/entity
Behavior: Sets target, pursues relentlessly
Duration: 5 minutes
Priority: 9 (highest)
```

#### GroupUpCommand
```
Expected: Multiple mobs rally to point
Behavior: Fast movement (1.3x speed), wait when arrived
Duration: 2.5 minutes
Priority: 6 (medium-high)
```

---

## Performance Testing

### Test 1: Many Infected Entities
```
# Spawn 100+ mobs
/execute as @s run summon zombie ~5 ~ ~
# Repeat with command block or script

# Infect all
# Give yourself parasitic sword
# Hit each one (tedious but thorough)

Monitor:
- FPS (should stay reasonable)
- Console spam (shouldn't be excessive)
- Memory usage
```

**Expected:**
- Hive mind handles 100+ infected smoothly
- Torch flickering limited to 5/tick (no lag)
- Sound system plays max 3-4 sounds simultaneously

### Test 2: Many Torches
```
# Fill a large area with torches (100+)
/fill ~-10 ~ ~-10 ~10 ~ ~10 torch

# Infect 200+ mobs
# Stand in center

Expected:
- Only 5 torches flicker per tick
- No significant FPS drop
- Particle effects render smoothly
```

---

## Persistence Testing

### Test 1: World Save/Load
```
1. Get infected to Tier 3
2. Infect 50+ mobs
3. Have extinguished torches
4. Have active attack plan

5. Save and quit
6. Reload world

Verify:
✅ Player infection tier preserved
✅ Infected mobs still infected
✅ World infection phase maintained
✅ Extinguished torches relight after time
✅ Hive mind data loads (check console)
```

### Test 2: Dimension Travel
```
1. Get infected in Overworld
2. Go to Nether
3. Return to Overworld

Expected:
✅ Infection persists through dimension change
✅ Each dimension has separate WorldInfectionTracker
✅ Hive mind separate per dimension
```

---

## Edge Cases & Bug Testing

### Test 1: Cure Infection
```
# Currently no cure implemented
# But test what happens:

1. Get infected to Tier 5
2. Drink milk
3. Die and respawn

Expected:
- Milk doesn't cure (not implemented)
- Death preserves infection (player cloning)
- Respawn with same tier
```

### Test 2: Mob Death
```
1. Infect 10 mobs
2. Kill them all
3. Check world infection count

Expected:
- WorldInfectionTracker decrements
- Phase may drop back down
- Dead mobs cleaned from hive mind
```

### Test 3: Torch Replacement
```
1. Let torch extinguish
2. While extinguished, place block there
3. Wait for relight time

Expected:
- Torch doesn't relight (position blocked)
- Torch removed from tracker
- No crash or error
```

### Test 4: Player Logout During Attack
```
1. Trigger hive mind attack
2. Mobs spawn and rally
3. Log out before they attack
4. Log back in

Expected:
- Attack plan expires or completes
- Mobs remain but stop coordinating
- No crash on reconnect
```

---

## Console Message Verification

### Expected Console Output

**On Mod Load:**
```
[Parasite Mod] initialized! The infection begins...
[Parasite Mod] Registered infection capability system
[Parasite Mod] Registered entity attributes
```

**On Infection:**
```
[InfectionHelper] Entity infected: <entity>
[InfectionData] Tier progressed: HEALTHY → EXPOSED
```

**On World Phase Change:**
```
[World Infection] Phase changed: Clean → Subtle Corruption (Infected: 10)
```

**On Hive Mind Activity:**
```
[Scout] Observing player at [X, Y, Z]
[Hive Mind] Received scout report from Scout <UUID>
[Hive Mind] New attack plan created for player: <UUID>
[AttackExecutor] Executing Block Escape with 6 mobs
[MobCoordinator] Sent ATTACK_TARGET to mob <UUID>
```

**On Torch Flicker:**
```
[TorchFlicker] Extinguished torch at [X, Y, Z]
[TorchFlicker] Relit torch at [X, Y, Z]
```

---

## Checklist Summary

### Core Systems:
- [ ] Mod loads without errors
- [ ] Items appear in creative menu
- [ ] Parasitic ore generates in world
- [ ] Parasitic ingot smelts from ore

### Infection System:
- [ ] Mobs can be infected
- [ ] Infection progresses over time
- [ ] Behavior changes at each tier
- [ ] Player can be infected
- [ ] Infection persists through save/load

### Atmospheric Horror:
- [ ] Chat messages appear (paranoia, infection, degradation)
- [ ] World phase tracks infection level
- [ ] Phase transitions broadcast to players

### Phase 0 Effects:
- [ ] Torch flickering works
- [ ] Torches relight after 5-10 seconds
- [ ] Particle effects on extinguish/relight
- [ ] Frequency scales with infection

### Phase 2 Effects:
- [ ] Food gives less saturation when infected
- [ ] Regeneration slower when infected
- [ ] Max health reduced
- [ ] Physical symptom debuffs apply

### Hive Mind AI:
- [ ] Scouts observe players
- [ ] Player behavior data collected
- [ ] Escape routes detected
- [ ] Base location identified
- [ ] Attack plans created after 50+ observations

### Attack Execution:
- [ ] Mobs spawn at strategic positions
- [ ] Mobs rally together
- [ ] Coordinated attack after rally
- [ ] Commands work (MoveTo, BlockArea, Attack, GroupUp)
- [ ] MobCoordinator manages priorities

### Sound System (IF FILES PRESENT):
- [ ] Whispers play from random directions
- [ ] Breathing sounds play when infected
- [ ] Ambient horror sounds play
- [ ] Hive mind sounds play at high phases
- [ ] 3D positional audio works

### Performance:
- [ ] No significant lag with 100+ infected
- [ ] Torch flickering doesn't cause FPS drops
- [ ] Console not spammed with messages
- [ ] Memory usage reasonable

---

## Common Issues & Solutions

### Issue: "Missing sound" warnings
**Cause:** Sound files not present
**Solution:** Add .ogg files or ignore (doesn't break mod)

### Issue: No torch flickering
**Cause:** Not enough infected entities
**Solution:** Infect 50-100 mobs to see frequent flickering

### Issue: No attack plans
**Cause:** Less than 50 observations
**Solution:** Let scouts observe for longer (5-10 min)

### Issue: Infection not progressing
**Cause:** Time not passing
**Solution:** Don't sleep - wait for real time to pass (or /time add)

### Issue: Mobs don't change behavior
**Cause:** Not at right tier yet
**Solution:** Wait for progression (24000 ticks = 1 day per tier)

---

## Success Criteria

✅ **Mod is working perfectly if:**
1. Infection spreads and progresses
2. Chat messages appear appropriate to phase/tier
3. Torches flicker when 50+ infected
4. Food/regen nerfs apply when player infected
5. Scouts observe and submit reports
6. Attack plans created after 50+ observations
7. Mobs coordinate and attack together
8. No crashes or major errors
9. Performance acceptable
10. Save/load preserves all data

---

## Next Steps After Testing

Once you've verified everything works:
1. Report any bugs found
2. Add sound files for full experience
3. Test new features as they're implemented:
   - Sky color tinting
   - Tentacle rendering
   - Infected blocks
   - Biome conversion

Happy testing! 🦠
