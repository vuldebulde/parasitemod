# Sound Files Checklist

**All .ogg files that need to be created for the Parasite Mod**

---

## Directory Structure

Create these directories:
```
src/main/resources/assets/parasitemod/sounds/
├── ambient/
├── infection/
├── tentacle/
├── biome/
├── hive/
└── apocalypse/
```

---

## Required Sound Files (27 total)

### Ambient Sounds (12 files)

**Location:** `src/main/resources/assets/parasitemod/sounds/ambient/`

- [ ] `whisper_1.ogg` - Unintelligible reversed whisper, low pitch
- [ ] `whisper_2.ogg` - Multiple overlapping whispers
- [ ] `whisper_3.ogg` - Single creepy word (reversed)
- [ ] `whisper_4.ogg` - Breathing + whisper hybrid
- [ ] `whisper_5.ogg` - Insect chittering + whisper
- [ ] `breathing_slow.ogg` - Labored, sick breathing (3-4s loop)
- [ ] `breathing_heavy.ogg` - Rapid, panicked breathing
- [ ] `drone.ogg` - Deep sub-bass drone (10-15s loop)
- [ ] `static.ogg` - Metallic resonance/static
- [ ] `echo.ogg` - Organic squelching with heartbeat
- [ ] `rain_distorted.ogg` - Corrupted rain sound (6-10s loop)
- [ ] `wind_distorted.ogg` - Corrupted wind sound (6-10s loop)

### Infection Sounds (6 files)

**Location:** `src/main/resources/assets/parasitemod/sounds/infection/`

- [ ] `heartbeat.ogg` - Heavy heartbeat sound
- [ ] `pulse.ogg` - Pulsing infection energy
- [ ] `squelch.ogg` - Wet mutation/transformation sound
- [ ] `block_infect.ogg` - Block corruption sound (crack + hiss + squelch, 1s)
- [ ] `spore_burst.ogg` - Spore particles bursting (puff + fizz, 0.8s)
- [ ] `plant_death.ogg` - Plant wilting/dying (crinkle + sigh, 1-2s)

### Tentacle Sounds (3 files)

**Location:** `src/main/resources/assets/parasitemod/sounds/tentacle/`

- [ ] `emerge.ogg` - Tentacles bursting from entity (2-3s: tear + burst + slither + slap)
- [ ] `writhe.ogg` - Ambient tentacle movement (3-5s loop: wet sliding + suction pops)
- [ ] `attack.ogg` - Tentacle whip attack (0.5-1s: whip crack + wet slap)

### Biome Sounds (3 files)

**Location:** `src/main/resources/assets/parasitemod/sounds/biome/`

- [ ] `corruption_start.ogg` - Chunk begins corrupting (4-5s: earth groan + crackle + descending tone)
- [ ] `corruption_complete.ogg` - Chunk conversion finishes (2-3s: gasp + pulse + wind fade-in)
- [ ] `wasteland_ambient.ogg` - Wasteland background loop (20-30s: dead wind + distant tentacles + purple hum)

### Hive Mind Sounds (2 files)

**Location:** `src/main/resources/assets/parasitemod/sounds/hive/`

- [ ] `call.ogg` - Neural network alert (1s: electronic blip + organic undertone)
- [ ] `whisper.ogg` - Hive mind telepathic command (1.5s: bass pulses + alien voice)

### Apocalypse Sound (1 file)

**Location:** `src/main/resources/assets/parasitemod/sounds/apocalypse/`

- [ ] `world_scream.ogg` - Phase 5 begins (5-8s: massive roar + layered screams + reality tearing + bass drop)

---

## Quick Creation Guide

### Option 1: Use Freesound.org (Fastest)

1. Go to https://freesound.org/ (create free account)
2. Search for base sound (e.g., "whisper", "drone", "breathing")
3. Download WAV file
4. Open in Audacity
5. Apply effects (see SOUND_DESIGN_GUIDE.md for each sound)
6. Export as OGG Vorbis (Quality 5)
7. Place in correct directory

### Option 2: Record Yourself (Most Custom)

1. Use phone mic or computer mic
2. Record base sound (breathing, whisper, etc.)
3. Import to Audacity
4. Apply effects:
   - Change Pitch (-20% to -50%)
   - Add Reverb (70-90%)
   - Low-Pass Filter (2000 Hz)
   - Normalize (-1.0 dB)
5. Export as OGG
6. Place in correct directory

### Option 3: Synthesize (For Drones/Alien Sounds)

1. Download Vital or Surge XT (free synthesizers)
2. Create sine wave (40-80 Hz for drones)
3. Add LFO modulation (pulsing effect)
4. Add reverb/delay
5. Record 10-30 seconds
6. Export as WAV, convert to OGG in Audacity

---

## Testing Each Sound

After creating a sound, test it:

```
1. Place .ogg file in correct directory
2. Start game
3. Trigger sound:
   - Whispers: Walk around during Phase 0
   - Block infect: Place infected dirt, watch it spread
   - Tentacle emerge: Infect mob to Tier 3
   - Chunk corruption: Let chunks get 80% infected
   - Plant death: Corrupted grass kills plant above
4. Check subtitle appears
5. Adjust volume/pitch in sounds.json if needed
```

---

## Sound Properties Reference

From `sounds.json`:

| Sound | Volume | Pitch | Stream | Usage |
|-------|--------|-------|--------|-------|
| whisper_1 | 0.3 | 0.8 | No | Atmospheric horror |
| tentacle_emerge | 0.8 | 0.9 | No | Tentacles burst from mob |
| block_infect | 0.4 | 0.9 | No | Block corrupts |
| spore_burst | 0.5 | 1.0 | No | Particles spread |
| chunk_corruption_start | 0.7 | 0.7 | No | Chunk begins converting |
| chunk_corruption_complete | 0.6 | 0.8 | No | Chunk fully corrupted |
| wasteland_ambient | 0.2 | 0.9 | Yes | Wasteland background (loops) |
| plant_death | 0.3 | 0.8 | No | Plant killed by corrupted grass |
| world_scream | 1.0 | 0.7 | No | Phase 5 apocalypse starts |
| tentacle_writhe | 0.3 | 0.8 | Yes | Ambient tentacle movement (loops) |

**Stream: Yes** = File streams instead of loading into memory (use for loops >3s)
**Stream: No** = File fully loads (use for short sounds)

---

## Fallback Plan

If you can't create all sounds immediately:

**Priority 1 (Minimum Viable):**
- [ ] whisper_1.ogg (reuse for all 5 whispers)
- [ ] drone.ogg (reuse for all ambient)
- [ ] block_infect.ogg (core gameplay)
- [ ] tentacle_emerge.ogg (visual sync)

**Priority 2 (Enhanced Experience):**
- [ ] All whisper variations
- [ ] Breathing sounds
- [ ] Chunk corruption sounds
- [ ] Spore burst

**Priority 3 (Full Immersion):**
- [ ] All ambient sounds
- [ ] Wasteland ambient loop
- [ ] World scream
- [ ] Hive mind sounds

**Can temporarily reuse vanilla sounds:**
- Breathing → `minecraft:entity.player.breath`
- Static → `minecraft:block.portal.ambient`
- Plant death → `minecraft:block.grass.break`

But custom sounds will be MUCH better!

---

## Current Status

✅ **Code:** All 27 sounds registered in ModSounds.java
✅ **Config:** All sounds defined in sounds.json
✅ **Subtitles:** All subtitles added to en_us.json
✅ **Integration:** Sounds called from:
   - BiomeConversionHandler (chunk corruption)
   - InfectedDirtBlock (block infection)
   - CorruptedGrassBlock (plant death)
   - TentacleRenderer (ready for integration)
   - WhisperSoundHandler (atmospheric)

❌ **Missing:** The actual .ogg files!

---

## Next Steps

1. **Create sound files:**
   - Use SOUND_DESIGN_GUIDE.md for detailed instructions
   - Start with Priority 1 sounds
   - Test each sound in-game

2. **Adjust if needed:**
   - Modify volume/pitch in sounds.json
   - Tweak subtitle text in en_us.json

3. **Share sounds:**
   - Can share .ogg files with others
   - Consider uploading to OpenGameArt.org for community

---

## Resources

**Tools:**
- Audacity: https://www.audacityteam.org/
- Vital synth: https://vital.audio/
- Surge XT: https://surge-synthesizer.github.io/

**Sounds:**
- Freesound.org: https://freesound.org/
- BBC Sound Effects: https://sound-effects.bbcrewind.co.uk/
- Zapsplat: https://www.zapsplat.com/

**Guides:**
- SOUND_DESIGN_GUIDE.md (comprehensive guide)
- SOUND_ACQUISITION_GUIDE.md (download instructions)

---

Good luck creating the sounds! 🔊🦠
