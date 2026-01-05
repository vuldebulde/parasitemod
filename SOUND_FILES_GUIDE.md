# Sound Files Guide - Atmospheric Horror Sounds

## Overview

The mod now has a complete sound system for atmospheric horror effects. This guide explains where to place sound files and how to create or obtain them.

## Sound System Architecture

### Files Created:
1. **ModSounds.java** - Sound event registry (17 sounds total)
2. **sounds.json** - Sound configuration with volume/pitch settings
3. **WhisperSoundHandler.java** - Playback logic with 3D positional audio
4. **en_us.json** - Subtitle localizations

### Sound Categories:

#### Whispers (5 sounds)
- `whisper_1.ogg` through `whisper_5.ogg`
- Volume: 0.25-0.35 (quiet, hard to hear)
- Pitch: 0.7-1.0 (varied, unsettling)
- Purpose: Phase 0 paranoia, creepy background audio
- Examples: Reversed speech, layered voices, incomprehensible murmurs

#### Breathing (2 sounds)
- `breathing_slow.ogg` - Slow, ominous breathing
- `breathing_heavy.ogg` - Heavy, labored breathing
- Volume: 0.4-0.45
- Pitch: 0.8-0.9
- Purpose: Infected player internal sounds
- Frequency: Increases with infection tier

#### Ambient Horror (3 sounds)
- `drone.ogg` - Low frequency drone
- `static.ogg` - Radio static/white noise
- `echo.ogg` - Echoing void sounds
- Volume: 0.15-0.25 (subtle, atmospheric)
- Purpose: Phase 0 environmental corruption
- Note: `drone.ogg` streams (longer sound)

#### Distorted Weather (2 sounds)
- `rain_distorted.ogg` - Pitch-shifted, reversed rain
- `wind_distorted.ogg` - Warped wind sounds
- Volume: 0.4-0.5
- Purpose: Make normal weather feel wrong
- Note: Both stream (continuous playback)

#### Infection Sounds (3 sounds)
- `heartbeat.ogg` - Loud, irregular heartbeat
- `pulse.ogg` - Infection pulsing through body
- `squelch.ogg` - Flesh reshaping (disturbing)
- Volume: 0.5-0.7
- Purpose: Player infection feedback (Tier 2+)

#### Hive Mind (2 sounds)
- `call.ogg` - Ominous hive mind calling
- `whisper.ogg` - Hive mind speaking to player
- Volume: 0.25-0.3
- Pitch: 0.5-0.7 (very low)
- Purpose: Phase 3+ advanced infection

## Required File Structure

```
src/main/resources/assets/parasitemod/sounds/
├── ambient/
│   ├── whisper_1.ogg
│   ├── whisper_2.ogg
│   ├── whisper_3.ogg
│   ├── whisper_4.ogg
│   ├── whisper_5.ogg
│   ├── breathing_slow.ogg
│   ├── breathing_heavy.ogg
│   ├── drone.ogg
│   ├── static.ogg
│   ├── echo.ogg
│   ├── rain_distorted.ogg
│   └── wind_distorted.ogg
│
├── infection/
│   ├── heartbeat.ogg
│   ├── pulse.ogg
│   └── squelch.ogg
│
└── hive/
    ├── call.ogg
    └── whisper.ogg
```

**IMPORTANT:** All sound files must be:
- **.ogg format** (Minecraft requirement)
- **Mono audio** (not stereo) for 3D positional audio to work correctly
- **Reasonable file size** (<500KB for short sounds, <2MB for streaming sounds)

## How to Create Sound Files

### Option 1: Create Your Own (Recommended for Uniqueness)

**Tools Needed:**
- **Audacity** (free audio editor) - https://www.audacityteam.org/

**Steps:**

1. **Record or Find Base Audio:**
   - Whispers: Record yourself whispering creepy phrases
   - Breathing: Record slow/heavy breathing
   - Ambient: Use long sustained tones or noise

2. **Apply Effects in Audacity:**
   - For whispers:
     - Effect → Reverb (large room, 50% wet)
     - Effect → Change Pitch (-20% to -40%)
     - Effect → Reverse (for some whispers)
     - Effect → Echo (delay 0.5s, decay 0.3)

   - For breathing:
     - Effect → Bass Boost
     - Effect → Reverb (subtle)
     - Effect → Amplify (normalize to -3dB)

   - For ambient horror:
     - Generate → Tone (40-80 Hz sine wave for drone)
     - Effect → Paulstretch (for eerie stretching)
     - Layer multiple tones with different frequencies

   - For distorted weather:
     - Use Minecraft rain/wind sounds as base
     - Effect → Change Pitch (-50% to -70%)
     - Effect → Reverse
     - Effect → Distortion (soft, 20-40%)

3. **Export:**
   - File → Export → Export as OGG
   - Set Quality: 5-7 (balance between file size and quality)
   - Make sure "Mono" is selected

### Option 2: Use Royalty-Free Sound Libraries

**Recommended Sources:**
- **Freesound.org** - Huge library, CC0 and CC-BY licenses
- **ZapSplat.com** - Free with attribution
- **BBC Sound Effects** - 16,000+ sounds, free for personal use

**Search Terms:**
- "whisper creepy"
- "breathing horror"
- "ambient drone horror"
- "rain distorted"
- "heartbeat slow"
- "static noise"

**After downloading:**
- Convert to OGG using Audacity
- Convert stereo → mono: Tracks → Mix → Mix Stereo to Mono
- Adjust pitch/reverb as needed

### Option 3: AI-Generated Sounds

**Tools:**
- **ElevenLabs** (speech synthesis for whispers)
- **Soundraw.io** (AI music/ambient)

**For whispers:**
1. Generate creepy whispered text with AI voice generator
2. Apply effects in Audacity (reverb, pitch shift, echo)
3. Export as mono OGG

## Sound Design Guidelines

### Whispers:
- Should be **barely understandable**
- Mix of different pitches (high and low)
- Occasional reversed speech
- Examples of phrases:
  - "Come with us..."
  - "Join the parasite..."
  - "No escape..."
  - "We are watching..."
  - (Incomprehensible reversed murmurs)

### Breathing:
- **Slow breathing:** 0.5-1 breath per second, deep and deliberate
- **Heavy breathing:** Labored, struggling, like suffocating
- Should feel **internal** to the player
- Add subtle wet/gurgling quality for infection

### Ambient Horror:
- **Drone:** Low frequency (40-100 Hz), continuous, ominous
- **Static:** Like old radio, intermittent bursts
- **Echo:** Distant sounds bouncing in void, disorienting
- Should be **subtle** - players shouldn't immediately notice
- Creates subconscious unease

### Distorted Weather:
- Take normal rain/wind → make it **wrong**
- Pitch shift down 50-70%
- Add reverb and echo
- Occasional glitches/cuts
- Should make player think "that doesn't sound right..."

### Infection Sounds:
- **Heartbeat:** Irregular rhythm, occasional skipped beats
- **Pulse:** Wet, organic, rhythmic throbbing
- **Squelch:** Disgusting flesh sounds (like walking in mud but... worse)
- Should be **visceral** and uncomfortable

### Hive Mind:
- **Call:** Deep, resonant, otherworldly
- **Whisper:** Layered voices speaking as one
- Very low pitch (0.5-0.7)
- Should feel **alien** and **commanding**

## Testing Sounds

Once you've placed the `.ogg` files in the correct folders:

1. **Build the mod:**
   ```bash
   gradle build
   ```

2. **Launch Minecraft:**
   - Sounds will auto-load from `assets/parasitemod/sounds/`

3. **Trigger sounds in-game:**
   - Get infected (Tier 1+) → hear breathing, infection sounds
   - Infect 10+ mobs → hear whispers and ambient horror
   - Stand in rain with 50+ infected → hear distorted weather

4. **Debug sound playback:**
   - Check F3 debug menu for sound events
   - Enable subtitles in settings to see when sounds play

## Performance Considerations

### Streaming vs. Non-Streaming:
- **Streaming** (`"stream": true`):
  - Longer sounds (>30 seconds)
  - Lower memory usage
  - Examples: drone, rain_distorted, wind_distorted

- **Non-Streaming** (`"stream": false`):
  - Short sounds (<30 seconds)
  - Loaded into memory
  - Examples: whispers, breathing, heartbeat

### File Size Recommendations:
- Whispers: 50-200 KB (5-15 seconds)
- Breathing: 100-300 KB (8-20 seconds)
- Ambient (short): 100-400 KB (10-30 seconds)
- Ambient (streaming): 500KB-2MB (1-5 minutes looping)
- Infection sounds: 50-200 KB (3-10 seconds)

## Sound Playback Logic

### How Sounds Are Triggered:

#### Phase 0 (Environmental Corruption):
```
10-200 infected entities
→ Whispers: Every 30s-2min (10-90% probability)
→ Ambient: Every 40s-1m40s (2-18% probability)
→ Distorted weather: When raining (2% per check)
```

#### Phase 1+ (Player Infection):
```
Tier 1+:
→ Breathing: Every 1-3 minutes (15-75% probability based on tier)

Tier 2-3:
→ Heartbeat: 5% chance per player tick

Tier 3-4:
→ Infection pulse: 4% chance per tick

Tier 3+:
→ Mutation squelch: 2% chance per tick (rare, disturbing)
```

#### Phase 3+ (Hive Mind Active):
```
500+ infected entities
→ Hive mind call: 1% chance per tick
→ Hive mind whisper (apocalypse): 5% chance per tick
```

### 3D Positional Audio:
- Sounds play from **random directions** 5-15 blocks away
- Height variation: -2 to +2 blocks from player
- Creates immersive, unsettling atmosphere
- Player can't pinpoint source → increases paranoia

## Placeholder Solution

If you don't have sound files yet, the mod will still work - it just won't play any sounds. Minecraft will log warnings like:

```
[WARN] Missing sound for event parasitemod:whisper_1
```

This is **harmless** and won't crash the game.

To temporarily disable missing sound warnings:
1. The sound system is already implemented
2. Just ignore the warnings until you add `.ogg` files
3. Everything else (messages, effects, visuals) still works

## Quick Start - Minimal Sound Pack

If you want to get started quickly, create just 3 sounds:

1. **whisper_1.ogg** - One creepy whisper (test Phase 0)
2. **breathing_slow.ogg** - One breathing sound (test infected player)
3. **ambient_drone.ogg** - One low drone (test atmosphere)

Place these in their respective folders and test. Add more variety later.

## Summary

**What's Implemented:**
- ✅ Complete sound event system (17 sounds)
- ✅ 3D positional audio playback
- ✅ Phase-based sound triggering
- ✅ Volume and pitch variation
- ✅ Sound cooldown system
- ✅ Integration with atmospheric effects

**What You Need to Do:**
- ❌ Create or obtain `.ogg` sound files
- ❌ Place files in correct folder structure
- ❌ Test in-game and adjust volume/pitch if needed

**File Locations:**
- Sound files: `src/main/resources/assets/parasitemod/sounds/`
- Configuration: `src/main/resources/assets/parasitemod/sounds.json` (already created)
- Code: `src/main/java/com/parasitemod/sounds/` (already created)

The sound system is **fully functional** - it just needs the actual audio files to play!
