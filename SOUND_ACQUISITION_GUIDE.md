# Sound Acquisition Guide - Quick Start

## Hurtigste Metode: Download Færdige Lyde

### Freesound.org (Anbefalet - Gratis & Legal)

**Trin 1: Opret Konto**
- Gå til https://freesound.org/
- Opret gratis konto (tager 2 minutter)
- Log ind

**Trin 2: Download Lyde**

#### Whispers (5 lyde):
Søg efter: `"creepy whisper"`, `"horror whisper"`, `"reversed speech"`

Anbefalede downloads:
1. https://freesound.org/people/klankbeeld/sounds/198244/ - "Whisper 01"
2. https://freesound.org/people/DJ_Fetou/sounds/411614/ - "Creepy Whispers"
3. Søg `"reversed voice"` - download any 3 variationer

**Filter:**
- License: CC0 (ingen attribution nødvendig) ELLER CC-BY
- Duration: 5-30 sekunder
- Format: Download i WAV eller MP3 (konverterer til OGG senere)

#### Breathing (2 lyde):
Søg: `"heavy breathing"`, `"slow breathing horror"`

Anbefalede:
1. https://freesound.org/people/Garuda1982/sounds/538915/ - "Heavy Breathing"
2. https://freesound.org/people/InspectorJ/sounds/339962/ - "Breathing Slow"

#### Ambient Horror (3 lyde):
Søg: `"drone horror"`, `"static noise"`, `"echo ambient"`

Anbefalede:
1. Drone: https://freesound.org/people/klankbeeld/sounds/245934/ - "Drone Low"
2. Static: Søg `"radio static"` - download any
3. Echo: Søg `"reverb echo ambient"` - download any

#### Distorted Weather (2 lyde):
Søg: `"rain"`, `"wind"`

Download normale lyde og distort dem selv (instruktioner nedenfor):
1. Rain: https://freesound.org/people/InspectorJ/sounds/410784/
2. Wind: https://freesound.org/people/InspectorJ/sounds/400632/

#### Infection Sounds (3 lyde):
Søg: `"heartbeat slow"`, `"pulse bass"`, `"squelch wet"`

Anbefalede:
1. Heartbeat: https://freesound.org/people/Garuda1982/sounds/538914/
2. Pulse: Søg `"bass pulse"` eller `"drum pulse low"`
3. Squelch: https://freesound.org/people/Breviceps/sounds/445978/ - "Mud Squelch"

#### Hive Mind (2 lyde):
Søg: `"horror voice deep"`, `"alien voice"`

Anbefalede:
1. Call: Søg `"deep voice reverb"`
2. Whisper: Søg `"layered voices"`

---

## Konvertering til OGG Format

### Trin 1: Download Audacity
- Gå til https://www.audacityteam.org/download/
- Download og installer (gratis, open source)

### Trin 2: Åbn Lydfil i Audacity
1. File → Open
2. Vælg den downloadede lydfil (WAV, MP3, etc.)

### Trin 3: Konverter Stereo → Mono
**VIGTIGT:** Minecraft 3D audio kræver mono!

1. Klik på filnavnet i venstre side (track dropdown)
2. Vælg: **Split Stereo to Mono**
3. Delete den ene track (X knap)
4. Eller: Tracks → Mix → **Mix Stereo to Mono**

### Trin 4: Tilføj Effects (Valgfrit men anbefalet)

#### For Whispers:
```
Effect → Reverb
- Room Size: 75
- Reverberance: 50
- Damping: 50
→ OK

Effect → Change Pitch
- Percent Change: -30
→ OK

Effect → Echo
- Delay time: 0.5
- Decay factor: 0.3
→ OK
```

#### For Distorted Rain/Wind:
```
Effect → Change Pitch
- Percent Change: -60
→ OK

Effect → Reverse
(Yes, helt reverse lyden)

Effect → Distortion
- Type: Soft Clipping
- Drive: 30
→ OK
```

#### For Breathing:
```
Effect → Bass Boost
- Frequency: 100 Hz
- Boost: 12 dB
→ OK

Effect → Reverb
- Room Size: 20
- Reverberance: 20
→ OK
```

### Trin 5: Normaliser Volume
```
Effect → Normalize
- Normalize peak amplitude to: -3.0 dB
→ OK
```

### Trin 6: Eksporter som OGG
1. File → Export → **Export as OGG**
2. Quality: **5** (god balance mellem kvalitet og filstørrelse)
3. Navngiv korrekt (f.eks. `whisper_1.ogg`)
4. Tryk **Export**

### Trin 7: Placer Filen
Flyt `.ogg` filen til:
```
src/main/resources/assets/parasitemod/sounds/ambient/whisper_1.ogg
```

Gentag for alle lyde!

---

## AI-Generated Alternative (Hurtigere)

### ElevenLabs (Whispers)
1. Gå til https://elevenlabs.io/
2. Opret gratis konto (10,000 tegn/måned gratis)
3. Vælg en creepy stemme (f.eks. "Deep Male" eller "Whisper")
4. Skriv tekst:
   ```
   Come with us... Join the parasite... No escape... We are watching...
   ```
5. Generer og download
6. Åbn i Audacity og tilføj effects (reverb, pitch down, echo)
7. Eksporter som OGG

### Ambient Drone (Simpel)
1. Åbn Audacity
2. Generate → Tone
   - Waveform: **Sine**
   - Frequency: **60 Hz**
   - Amplitude: **0.5**
   - Duration: **30 seconds**
3. Generate → Tone (igen, i ny track)
   - Frequency: **45 Hz**
   - Amplitude: **0.3**
   - Duration: **30 seconds**
4. Tracks → Mix → **Mix and Render**
5. Effect → Paulstretch
   - Stretch Factor: **2.0**
6. Export as OGG → `drone.ogg`

---

## Minimal Test Pack (Start Her!)

For at teste systemet hurtigt, lav kun **3 lyde først:**

### 1. whisper_1.ogg (Nemmeste)
1. Record dig selv hvisker: "Come... with... us..."
2. Åbn i Audacity
3. Stereo → Mono
4. Effect → Reverb (standard settings)
5. Effect → Change Pitch (-30%)
6. Export as OGG
7. Placer i: `sounds/ambient/whisper_1.ogg`

### 2. breathing_slow.ogg
1. Record dig selv tage 5 langsomme, dybe vejrtrækninger
2. Åbn i Audacity
3. Stereo → Mono
4. Effect → Bass Boost
5. Export as OGG
6. Placer i: `sounds/ambient/breathing_slow.ogg`

### 3. ambient_drone.ogg
1. Brug "Ambient Drone" guide ovenfor (Generate Tone)
2. Export as OGG
3. Placer i: `sounds/ambient/drone.ogg`

**Test i spil:**
1. Build mod: `gradle build`
2. Start Minecraft
3. Infect 10+ mobs
4. Vent 1-2 minutter
5. Du skulle høre whispers!

---

## Folder Struktur Reference

```
src/main/resources/assets/parasitemod/sounds/
├── ambient/
│   ├── whisper_1.ogg        ← Fra Freesound "creepy whisper"
│   ├── whisper_2.ogg        ← Fra Freesound variation
│   ├── whisper_3.ogg        ← Fra Freesound reversed
│   ├── whisper_4.ogg        ← Fra ElevenLabs AI
│   ├── whisper_5.ogg        ← Self-recorded + effects
│   ├── breathing_slow.ogg   ← Fra Freesound "slow breathing"
│   ├── breathing_heavy.ogg  ← Fra Freesound "heavy breathing"
│   ├── drone.ogg            ← Generate Tone 60Hz + Paulstretch
│   ├── static.ogg           ← Fra Freesound "radio static"
│   ├── echo.ogg             ← Fra Freesound "reverb ambient"
│   ├── rain_distorted.ogg   ← Rain sound + pitch -60% + reverse
│   └── wind_distorted.ogg   ← Wind sound + pitch -60% + distortion
│
├── infection/
│   ├── heartbeat.ogg        ← Fra Freesound "heartbeat slow"
│   ├── pulse.ogg            ← Fra Freesound "bass pulse"
│   └── squelch.ogg          ← Fra Freesound "mud squelch"
│
└── hive/
    ├── call.ogg             ← Fra Freesound "deep voice" + pitch -50%
    └── whisper.ogg          ← Multiple whispers layered + reverb
```

---

## Troubleshooting

### Problem: "Missing sound" warning i log
**Løsning:** Filen er ikke placeret korrekt eller forkert navngivet
- Check spelling (whisper_1.ogg ikke Whisper_1.ogg)
- Check sti (ambient/ ikke Ambient/)

### Problem: Ingen lyd i spil
**Løsning:**
- Check Minecraft sound settings (Master Volume > 0)
- Check sound er i Mono format (ikke Stereo)
- Rebuild mod: `gradle clean build`

### Problem: Lyd er for høj/lav
**Løsning:** Edit `sounds.json`:
```json
"whisper_1": {
  "sounds": [{
    "volume": 0.5  ← Increase/decrease her (0.0 to 1.0)
  }]
}
```

### Problem: Fil for stor (>5MB)
**Løsning:** I Audacity export:
- Reduce Quality til 3-4
- Trim sound duration
- Resample til 22050 Hz (Effect → Resample)

---

## Quick Links

- **Freesound.org:** https://freesound.org/
- **Audacity Download:** https://www.audacityteam.org/download/
- **ElevenLabs (AI voice):** https://elevenlabs.io/
- **OGG Converter Online:** https://convertio.co/wav-ogg/ (hvis du ikke vil bruge Audacity)
- **Minecraft Sounds Wiki:** https://minecraft.wiki/w/Sounds.json

---

## Næste Step Efter Lyde

Når du har placeret mindst 3 lydfiler:

1. **Build mod:**
   ```bash
   cd C:\Users\jacob.hummel\claude\valdemar2
   gradle build
   ```

2. **Test i Minecraft:**
   - Start spil
   - Spawn mobs og infect dem
   - Vent 1-2 minutter
   - Lyt efter whispers!

3. **Hvis det virker:**
   - Vi kan fortsætte med næste feature (torch flickering, tentacles, block corruption)

4. **Hvis det ikke virker:**
   - Check console for errors
   - Vi debugger sammen

---

## Hurtig Opsummering

1. Download Audacity
2. Gå til Freesound.org
3. Søg "creepy whisper", download 1-2 lyde
4. Åbn i Audacity
5. Stereo → Mono
6. Export as OGG
7. Placer i `sounds/ambient/whisper_1.ogg`
8. Build mod og test!

**Estimeret tid:** 15-30 minutter for 3 test-lyde.

Lad mig vide når du har lydfiler eller hvis du får problemer!
