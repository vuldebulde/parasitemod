# Complete Sound Design & Implementation Guide

**Comprehensive guide to creating all sounds for the Parasite Mod**

---

## Table of Contents

1. [Sound Overview](#sound-overview)
2. [Existing Sounds - Detailed Descriptions](#existing-sounds---detailed-descriptions)
3. [New Phase 4-5 Sounds](#new-phase-4-5-sounds)
4. [How to Create Each Sound](#how-to-create-each-sound)
5. [Free Sound Resources](#free-sound-resources)
6. [Sound Generation Tools](#sound-generation-tools)
7. [Processing & Export](#processing--export)
8. [Implementation](#implementation)

---

## Sound Overview

### Current Sounds (17)

**Atmospheric Horror:**
- `whisper_1` through `whisper_5` - Unintelligible whispers
- `breathing_1`, `breathing_2` - Heavy breathing
- `ambient_horror_1`, `ambient_horror_2`, `ambient_horror_3` - Background drones
- `distorted_weather_rain`, `distorted_weather_thunder` - Corrupted nature sounds

**Infection Sounds:**
- `infection_spread` - Block/entity infection
- `mutation_progress` - Mid-mutation sound
- `mutation_complete` - Full transformation

**Hive Mind:**
- `hive_mind_alert` - Scout report received
- `hive_mind_command` - Hive issues command

### New Phase 4-5 Sounds (10)

**Tentacle Sounds:**
- `tentacle_emerge` - Tentacles grow from entity
- `tentacle_writhe` - Ambient tentacle movement
- `tentacle_attack` - Tentacle lash attack

**Biome Conversion:**
- `chunk_corruption_start` - Chunk begins converting
- `chunk_corruption_complete` - Chunk fully converted
- `wasteland_ambient` - Parasitic Wasteland background

**Block Infection:**
- `block_infect` - Individual block corrupts
- `spore_burst` - Infection particles spread
- `plant_death` - Plant killed by corrupted grass

**Apocalypse:**
- `world_scream` - Phase 5 transition sound

---

## Existing Sounds - Detailed Descriptions

### Whisper Sounds (5 variations)

**whisper_1.ogg**
```
Type: Human whisper (processed)
Duration: 2-3 seconds
Content: Unintelligible syllables, reversed
Pitch: Low (0.8x normal)
Effects:
  - Reverb (large cathedral)
  - Low-pass filter (remove high frequencies)
  - Subtle delay/echo
Mood: Unsettling, like voices from the void

Example phonemes: "shhh... taaake... yooou..."
```

**How to create:**
1. Record yourself whispering random syllables
2. Reverse the audio
3. Pitch down 20%
4. Add heavy reverb
5. Apply low-pass filter (cut above 2kHz)
6. Add whisper noise (white noise + filter)

**whisper_2.ogg**
```
Variation: Multiple overlapping whispers
Content: 3-4 whisper tracks layered
Pitch: Varies per layer (0.7x - 1.0x)
Effects: Stereo panning (voices from different directions)
Mood: Paranoia, many voices
```

**whisper_3.ogg**
```
Variation: Sinister single word
Content: One clear (but creepy) word like "infected", "consumed", "join us"
Processing: Heavy reverb, pitch -30%, backward
Mood: Direct threat
```

**whisper_4.ogg**
```
Variation: Breathing + whisper hybrid
Content: Heavy breathing with whispered undertones
Pitch: Very low (0.6x)
Effects: Pulsing volume (breath rhythm)
Mood: Something breathing near you
```

**whisper_5.ogg**
```
Variation: Insect-like chittering + whisper
Content: Clicks, chittering, whisper fragments
Processing: High-pass whisper + insect sounds
Mood: Inhuman, alien communication
```

---

### Breathing Sounds (2 variations)

**breathing_1.ogg**
```
Type: Labored, sick breathing
Duration: 3-4 seconds (loop)
Pattern: Inhale (raspy) → Pause → Exhale (wet)
Effects:
  - Phlegm/liquid sounds on exhale
  - Slight wheeze on inhale
  - Low rumble undertone
Mood: Disease, corruption, suffering

Recording technique:
  - Breathe through partially blocked nose
  - Add slight growl in throat
  - Record close to mic (intimate, uncomfortable)
```

**breathing_2.ogg**
```
Type: Rapid, panicked breathing
Duration: 2-3 seconds
Pattern: Fast inhale-exhale cycles (hyperventilating)
Effects:
  - Increasing pitch (panic rising)
  - Reverb (distance/echo)
  - Slight distortion (corruption)
Mood: Fear, loss of control
```

---

### Ambient Horror (3 variations)

**ambient_horror_1.ogg**
```
Type: Deep drone
Duration: 10-15 seconds (loop)
Frequency: 40-80 Hz (sub-bass)
Pattern: Slow oscillation, pulsing
Effects:
  - Slow LFO (low frequency oscillation)
  - Binaural beats (unsettling frequency pairs)
  - Subtle high-frequency whine (tinnitus-like)
Mood: Dread, atmospheric tension

Generation:
  - Synthesize low sine wave
  - Add harmonic distortion
  - Layer with white noise (filtered)
  - Slow volume automation (breathing feel)
```

**ambient_horror_2.ogg**
```
Type: Metallic resonance
Duration: 8-12 seconds
Sound: Distant metal scraping, reverberating
Effects:
  - Long reverb tail
  - Pitch bend (descending)
  - Industrial echoes
Mood: Alien, mechanical horror

Real-world source:
  - Scrape metal on concrete
  - Reverse cymbal sounds
  - Bowed metal pipes
```

**ambient_horror_3.ogg**
```
Type: Organic squelching
Duration: 5-8 seconds
Sound: Wet, fleshy movement
Effects:
  - Pitch modulation (alive, moving)
  - Stereo width (surround feeling)
  - Subtle heartbeat undertone
Mood: Body horror, biological corruption

Create by:
  - Squish wet materials (fruit, gel)
  - Layer with low heartbeat
  - Add bubbling sounds
  - Pitch down 40%
```

---

### Distorted Weather

**distorted_weather_rain.ogg**
```
Type: Rain but "wrong"
Duration: 6-10 seconds (loop)
Base: Normal rain recording
Processing:
  - Bit-crush (digital corruption)
  - Random pitch glitches
  - Reverse sections
  - Add metallic tones
Mood: Nature is corrupted

Technique:
  1. Start with rain sound
  2. Apply granular synthesis (scatter droplets)
  3. Add glitch effects (buffer repeat)
  4. Mix with normal rain (50/50)
```

**distorted_weather_thunder.ogg**
```
Type: Thunder + scream hybrid
Duration: 2-4 seconds
Base: Thunder crack
Processing:
  - Layer with distant scream
  - Pitch down scream to match thunder
  - Add static/interference
  - Reverb (massive space)
Mood: The sky itself screams

Create:
  1. Thunder sound
  2. Record scream, pitch down 70%
  3. Blend at thunder peak
  4. Add radio static
```

---

### Infection Sounds

**infection_spread.ogg**
```
Type: Parasitic growth sound
Duration: 1-2 seconds
Sound profile:
  - Wet squelch (start)
  - Crackling (mid - cell division)
  - Sizzle (end - acidic)
Pitch: Descends from high to low
Effects:
  - Stereo spread (infection radiating)
  - Short reverb
Mood: Biological takeover

Layer these:
  1. Wet towel squeeze
  2. Bacon sizzling
  3. Bubble wrap pop
  4. Process together, pitch down
```

**mutation_progress.ogg**
```
Type: Body transformation
Duration: 3-4 seconds
Stages:
  - Bone cracking (0-1s)
  - Flesh tearing (1-2s)
  - Gurgling/bubbling (2-3s)
  - Low growl (3-4s)
Effects:
  - Increasing distortion
  - Volume swell
  - Pitch descent
Mood: Painful metamorphosis

Sources:
  - Snap celery (bones)
  - Tear cabbage (flesh)
  - Blow bubbles in thick liquid
  - Vocal growl
```

**mutation_complete.ogg**
```
Type: Transformation finishes
Duration: 2-3 seconds
Sound:
  - Sharp exhale/gasp
  - Energy release (whoosh)
  - Crystalline chime (corrupted)
  - Low rumble finish
Mood: Rebirth into corruption

Build from:
  - Reversed cymbal (energy buildup)
  - Breath/gasp recording
  - Glass chime, pitch down
  - Sub-bass drop
```

---

### Hive Mind Sounds

**hive_mind_alert.ogg**
```
Type: Neural network pulse
Duration: 1 second
Sound:
  - Sharp electronic blip
  - Organic undertone
  - Psychic "ping"
Pitch: High → Low sweep (500Hz → 100Hz)
Effects:
  - Chorus (multiple voices)
  - Telepathic echo
Mood: Information received

Synthesize:
  - Sine wave pitch sweep
  - Add white noise burst
  - Layer with reversed whisper
  - Short reverb
```

**hive_mind_command.ogg**
```
Type: Commanding pulse
Duration: 1.5 seconds
Sound:
  - Deep bass pulse
  - Overlaid with alien "voice"
  - Rhythmic (authoritative)
Pattern: Boom... boom... boom (3 pulses)
Mood: Obey the hive

Create:
  - Bass drum, pitch down 50%
  - Layer with low vocal tone
  - Add static interference
  - Triplet rhythm
```

---

## New Phase 4-5 Sounds

### Tentacle Sounds

**tentacle_emerge.ogg**
```
Type: Tentacles burst from entity
Duration: 2-3 seconds
Stages:
  1. Skin splitting (0.0-0.5s) - Tearing sound
  2. Flesh bursting (0.5-1.0s) - Wet explosion
  3. Tentacles unfurling (1.0-2.0s) - Slithering
  4. Final settle (2.0-2.5s) - Wet slap
Effects:
  - Volume crescendo
  - Stereo spread (tentacles in all directions)
  - Slight reverb
Mood: Body horror, eruption

How to create:
  1. Record tearing thick fabric (leather)
  2. Record splatting wet sponge
  3. Record sliding rubber on glass (slither)
  4. Layer all three
  5. Pitch down 30%
  6. Add wet mouth sounds
```

**tentacle_writhe.ogg**
```
Type: Ambient tentacle movement
Duration: 3-5 seconds (loop)
Sound:
  - Slow, wet sliding
  - Occasional suction cup pop
  - Organic squelching
  - Breathing-like rhythm
Volume: Low (background ambient)
Mood: Constant, unsettling presence

Sources:
  - Wet rubber gloves rubbing together
  - Suction cup on glass (pull off slowly)
  - Wet sponge twisting
  - Mix with underwater sounds
```

**tentacle_attack.ogg**
```
Type: Tentacle lashing out
Duration: 0.5-1 second
Sound:
  - Fast whip crack
  - Wet slap impact
  - Slight squelch
Speed: Very fast (sudden)
Mood: Aggressive, dangerous

Create:
  1. Record whip crack or towel snap
  2. Record wet slap (wet towel on surface)
  3. Tighten timing (compress to 0.5s)
  4. Add impact bass (sub drop)
  5. Slight reverb
```

---

### Biome Conversion Sounds

**chunk_corruption_start.ogg**
```
Type: Land beginning to die
Duration: 4-5 seconds
Layers:
  1. Earth groaning (low rumble)
  2. Plants withering (high crackle)
  3. Energy draining (descending tone)
  4. Distant screams (very faint)
Pattern: Builds slowly then holds
Mood: Environmental death

Create:
  - Record bending/stressing wood (groan)
  - Crinkle dry leaves (wither)
  - Synthesize falling pitch tone
  - Layer faint scream, heavy reverb
  - Mix with low thunder
```

**chunk_corruption_complete.ogg**
```
Type: Conversion finished
Duration: 2-3 seconds
Sound:
  - Final death gasp
  - Purple energy pulse
  - Silence (ominous)
  - Wasteland wind starts
Mood: Point of no return

Build:
  1. Reverse cymbal (energy buildup)
  2. Bass drop (moment of conversion)
  3. Wind ambience fade in
  4. Add particle sparkle sounds (corrupted)
```

**wasteland_ambient.ogg**
```
Type: Parasitic Wasteland background
Duration: 20-30 seconds (seamless loop)
Layers:
  - Dead wind (hollow, distant)
  - Occasional tentacle sounds (far away)
  - Purple energy hum (constant)
  - Spore particles drifting
  - Distant creature calls (corrupted animals)
Volume: Very low (background mood)
Mood: Desolate, alien, dead but alive

Create:
  1. Wind recording, apply low-pass filter
  2. Add subtle tentacle_writhe (quiet, distant)
  3. Synthesize constant 60Hz hum
  4. Layer particle sounds (sand, dust)
  5. Add rare animal calls, heavily processed
  6. Ensure seamless loop
```

---

### Block Infection Sounds

**block_infect.ogg**
```
Type: Individual block corrupts
Duration: 1 second
Sound:
  - Stone cracking
  - Spore hiss
  - Brief squelch
Pitch: Medium
Mood: Creeping corruption

Quick and simple:
  - Snap dry spaghetti (crack)
  - Short air release (hiss)
  - Tiny wet sound
  - Fast reverb tail
```

**spore_burst.ogg**
```
Type: Infection particles explode
Duration: 0.8 seconds
Sound:
  - Puff of spores
  - Particle scatter
  - Fizzing
Pattern: Quick burst → decay
Mood: Infection spreading

Create:
  - Blow dust/powder into air
  - Record fizzy tablet in water
  - Layer with air burst
  - High-frequency sparkle
  - Short decay
```

**plant_death.ogg**
```
Type: Plant killed by corrupted grass
Duration: 1-2 seconds
Sound:
  - Wilting (descending tone)
  - Dry crackle
  - Small sigh
Mood: Nature dying

Simple:
  - Crinkle dry leaves
  - Record deflating balloon (pitch down)
  - Add small exhale sound
  - Very quiet
```

---

### Apocalypse Sound

**world_scream.ogg**
```
Type: Phase 5 begins - world screams
Duration: 5-8 seconds
Sound:
  - Massive, world-shaking roar
  - Thousands of voices screaming
  - Reality tearing
  - Bass drop (earth shaking)
Layers:
  1. Extremely low bass (20Hz) - earth rumble
  2. Choir of screams (processed, layered)
  3. Metal tearing (reality breaking)
  4. Reverse explosion (inhale before scream)
  5. Final silence (1 second)
Volume: LOUD (dramatic event)
Mood: The end of everything

Create:
  1. Layer 10+ scream recordings
  2. Pitch each differently (chaos)
  3. Add massive reverb
  4. Sub-bass earthquake rumble
  5. Metal scraping/tearing sounds
  6. Build to peak, then cut to silence
  7. Professional mastering (compression, limiting)
```

---

## How to Create Each Sound

### Method 1: Recording Real Sounds (Foley)

**Equipment Needed:**
- Microphone (phone mic works for basic sounds)
- Quiet recording space
- Audacity (free software)

**Recording Tips:**
1. Record at 44.1kHz, 16-bit minimum
2. Record close to mic for intimate sounds
3. Record multiple takes
4. Record longer than needed (edit down)
5. Avoid background noise

**Materials to Have:**
- Wet towels, sponges (wet sounds)
- Vegetables (celery = bones, cabbage = flesh)
- Rubber gloves (tentacles)
- Dry leaves (withering)
- Metal objects (scraping, resonance)
- Liquids (bubbling, gurgling)

### Method 2: Synthesizing Sounds

**Free Synthesizers:**
- **Vital** (free, powerful)
- **Surge XT** (free, professional)
- **Helm** (free, beginner-friendly)

**For Drones/Ambience:**
1. Open synthesizer
2. Create sine wave oscillator
3. Set to low frequency (40-80 Hz)
4. Add slow LFO to volume (pulsing)
5. Add filter sweep
6. Record 30 seconds
7. Export as WAV

**For Sci-Fi/Alien Sounds:**
1. White noise oscillator
2. Apply band-pass filter
3. Modulate filter with LFO
4. Add reverb
5. Experiment with pitch bending

### Method 3: Processing Existing Sounds

**Freesound.org Workflow:**
1. Search for base sound (e.g., "thunder", "breathing")
2. Download (requires free account)
3. Import to Audacity
4. Apply effects (see below)
5. Export

**Essential Processing Techniques:**

**Make Sound Creepy:**
```
1. Pitch down 20-50% (lower = more unsettling)
2. Add reverb (cathedral preset)
3. Apply low-pass filter (remove high freq)
4. Add subtle delay
5. Reverse (sometimes)
```

**Make Sound Alien:**
```
1. Granular synthesis (scatter sound)
2. Ring modulation
3. Extreme pitch shifting
4. Bitcrush (digital corruption)
5. Layer with synthesized tones
```

**Make Sound Organic/Wet:**
```
1. Layer with liquid sounds
2. Add low-frequency rumble
3. Slow pitch modulation (breathing feel)
4. Compress (even out dynamics)
```

---

## Free Sound Resources

### Sound Libraries

**Freesound.org** (Best overall)
- 500,000+ free sounds
- Creative Commons licensed
- Search: "horror", "ambient", "organic", "creature"
- Download high-quality WAV files

**BBC Sound Effects**
- https://sound-effects.bbcrewind.co.uk/
- 16,000+ effects
- Free for personal use
- Professional quality

**Zapsplat**
- https://www.zapsplat.com/
- Free with attribution
- Horror section excellent
- Creature sounds

**OpenGameArt**
- https://opengameart.org/
- Game-specific sounds
- Public domain available

### Specific Sound Searches

For whispers:
```
freesound.org search: "whisper", "murmur", "voice reversed"
Good users: "qubodup", "Robinhood76"
```

For ambient horror:
```
freesound.org: "drone", "dark ambient", "horror atmosphere"
BBC: Search "science fiction" and pitch down
```

For organic/body sounds:
```
freesound.org: "squelch", "gore", "wet", "slime"
Warning: Some are gross (perfect!)
```

For nature corrupted:
```
freesound.org: "rain", "thunder", "wind"
Process with distortion/glitch effects
```

---

## Sound Generation Tools

### Audacity (Free, Essential)

**Download:** https://www.audacityteam.org/

**Basic Workflow:**
1. File → Import → Audio (load sound)
2. Select region
3. Effect → [Choose effect]
4. File → Export → Export Audio (save as OGG)

**Key Effects:**

**Change Pitch:**
- Effect → Pitch and Tempo → Change Pitch
- Set to -20% to -50% for creepy
- Check "Use high quality stretching"

**Add Reverb:**
- Effect → Reverb
- Preset: "Vocal II" or "Large Hall"
- Increase "Reverb" to 70-90 for horror
- Damping: 10-20%

**Low-Pass Filter (Remove highs):**
- Effect → EQ and Filters → Low-Pass Filter
- Rolloff: 24 dB
- Frequency: 2000 Hz
- Makes sound muffled, distant, underwater

**High-Pass Filter (Remove lows):**
- Frequency: 800 Hz
- For thin, ghostly sounds

**Reverse:**
- Effect → Reverse
- Makes sounds unnatural, alien

**Echo/Delay:**
- Effect → Delay
- Delay time: 0.3-0.5s
- Decay: 0.3
- Creates haunted feeling

**Distortion:**
- Effect → Distortion
- Type: "Hard Clipping"
- Amount: 20-40
- Corrupted, broken sound

**Normalize (Fix volume):**
- Effect → Volume and Compression → Normalize
- Peak amplitude: -1.0 dB
- Always do before export

### Advanced Tools (Optional)

**Reaper (Free Trial, Full-Featured DAW)**
- https://www.reaper.fm/
- $60 for personal license (unlimited trial)
- Professional audio editing
- Better than Audacity for complex layering

**LMMS (Free DAW)**
- https://lmms.io/
- For synthesizing sounds
- Built-in instruments
- Export to OGG directly

**Paulstretch (Extreme Time-Stretch)**
- Makes any sound into horror drone
- Stretch 10-100x length
- Creates alien atmospheres
- Free plugin for Audacity

---

## Processing & Export

### Export Settings for Minecraft

**Format:** OGG Vorbis
**Sample Rate:** 44100 Hz (standard)
**Channels:** Mono (saves space) or Stereo (better immersion)
**Bit Rate:** Quality 5-7 (160-224 kbps)

**In Audacity:**
```
1. File → Export → Export Audio
2. Format: Ogg Vorbis
3. Quality: 5 (good balance)
4. Edit Metadata:
   - Artist: Your name
   - Album: Parasite Mod
   - Title: Sound name
5. Save to: assets/parasitemod/sounds/[category]/
```

### File Naming Convention

```
whisper_1.ogg          (good - matches sounds.json)
Whisper1.ogg           (bad - capital letter)
whisper 1.ogg          (bad - space)
whisper-1.ogg          (bad - hyphen instead of underscore)
```

### Directory Structure

```
assets/parasitemod/sounds/
├── ambient/
│   ├── whisper_1.ogg
│   ├── whisper_2.ogg
│   ├── breathing_1.ogg
│   ├── ambient_horror_1.ogg
│   └── wasteland_ambient.ogg
├── infection/
│   ├── infection_spread.ogg
│   ├── mutation_progress.ogg
│   ├── block_infect.ogg
│   └── spore_burst.ogg
├── tentacle/
│   ├── tentacle_emerge.ogg
│   ├── tentacle_writhe.ogg
│   └── tentacle_attack.ogg
├── biome/
│   ├── chunk_corruption_start.ogg
│   └── chunk_corruption_complete.ogg
├── weather/
│   ├── distorted_weather_rain.ogg
│   └── distorted_weather_thunder.ogg
└── hivemind/
    ├── hive_mind_alert.ogg
    └── hive_mind_command.ogg
```

### Quality Checklist

Before finalizing each sound:

- [ ] Duration appropriate (not too long, loops smoothly)
- [ ] Volume normalized (-1.0 dB peak)
- [ ] No clipping (red waveform)
- [ ] No dead silence at start/end (or intentional)
- [ ] Exported as OGG Vorbis
- [ ] Filename matches sounds.json exactly
- [ ] In correct directory
- [ ] Mono/Stereo decision made
- [ ] Tested in-game

---

## Quick Creation Recipes

### 5-Minute Whisper

```
1. Record yourself: "take... you... join... us..." (whisper)
2. Audacity: Effect → Reverse
3. Effect → Change Pitch → -25%
4. Effect → Reverb → Vocal II preset, Reverb 80%
5. Effect → Low-Pass Filter → 2000 Hz
6. Effect → Normalize → -1.0 dB
7. Export as whisper_1.ogg
```

### 5-Minute Ambient Drone

```
1. Freesound.org: Search "dark drone"
2. Download any 30-60 second drone
3. Audacity: Import
4. Effect → Change Pitch → -40%
5. Effect → Reverb → Large Hall, Reverb 90%
6. Effect → Amplify → -6 dB (quiet background)
7. Trim to 15 seconds
8. Effect → Normalize
9. Export as ambient_horror_1.ogg
```

### 5-Minute Tentacle Emerge

```
1. Record: Squeeze wet sponge near mic
2. Record: Tear thick fabric
3. Layer both in Audacity
4. Effect → Change Pitch → -35%
5. Effect → Reverb → Small Room
6. Effect → Amplify → +3 dB
7. Trim to 2.5 seconds
8. Fade in/out (0.1s each)
9. Export as tentacle_emerge.ogg
```

### 10-Minute Wasteland Ambient (Loop)

```
1. Freesound.org: Download wind sound (30s)
2. Download distant animal call
3. Audacity: Import wind
4. Duplicate to 40 seconds
5. Track 2: Import animal call
6. Effect → Change Pitch → -60% (alien)
7. Effect → Reverb → Huge reverb
8. Place at 10s, 25s (occasional)
9. Generate → Tone → 60 Hz sine, 40s (hum)
10. Lower track volume to barely audible
11. Mix all tracks (Tracks → Mix → Mix and Render)
12. Check loop point (fade out/in at ends)
13. Effect → Normalize
14. Export as wasteland_ambient.ogg
```

---

## Implementation

I'll create the new sound events and update the sound system in the next steps!

---

## Summary

**Total Sounds: 27**
- 17 existing (already in code)
- 10 new for Phase 4-5

**Time to create all:**
- Basic quality: 2-3 hours (using freesound.org)
- High quality: 8-12 hours (custom recording + processing)
- Professional: 20-30 hours (original composition)

**Recommended approach:**
1. Start with freesound.org downloads (quick)
2. Process each to match descriptions
3. Test in-game
4. Replace with custom sounds later if needed

**Next steps:**
1. I'll add the new sound events to ModSounds.java
2. Update sounds.json
3. Create sound handler for tentacles/biome
4. You create/download the actual OGG files following this guide

Ready for implementation! 🔊
