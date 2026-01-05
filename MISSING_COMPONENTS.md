# 🔍 Parasite Mod - Manglende Komponenter

## ❌ KRITISK - Mangler for at moddet kan køre

### 1. **Mob Registrering** (4 mobs)
**Status:** Kode komplet, mangler kun registrering

Mangler registrering i:
- ✅ `SoundHunterEntity.java` - kode færdig
- ✅ `NightmareBurrowerEntity.java` - kode færdig
- ✅ `CrusherEntity.java` - kode færdig
- ✅ `OvermindEntity.java` - kode færdig

**Hvad skal gøres:**
```
1. Tilføj til ModEntities.java
2. Tilføj til ParasiteMod.java (attributes)
3. Tilføj spawn eggs til ModItems.java
4. Tilføj oversættelser til en_us.json
```

**Tid:** 10-15 minutter

---

### 2. **Loot Tables** (ALLE mobs mangler)
**Status:** ❌ Ingen entity loot tables

**Manglende filer:**
```
src/main/resources/data/parasitemod/loot_table/entities/
├── burrower.json                    ❌
├── infected_humanoid.json           ❌
├── parasite_egg.json                ❌
├── whisperer.json                   ❌
├── nest.json                        ❌
├── obliterator.json                 ❌
├── nest_titan.json                  ❌
├── culshers.json                    ❌
├── sound_hunter.json                ❌
├── nightmare_burrower.json          ❌
├── crusher.json                     ❌
└── overmind.json                    ❌
```

**Hvad de skal droppe:**
- Parasitic materials (essence, flesh, etc.)
- Tier-specific drops
- Boss drops (unique items)
- XP orbs

**Tid:** 30-45 minutter

---

### 3. **Texturer** (INGEN texturer)
**Status:** ❌ Ingen custom textures

**Manglende:**
```
src/main/resources/assets/parasitemod/textures/
├── entity/                          ❌ HELT TOM
│   ├── burrower.png
│   ├── infected_humanoid_t1.png
│   ├── infected_humanoid_t2.png
│   ├── infected_humanoid_t3.png
│   ├── infected_humanoid_t4.png
│   ├── whisperer.png
│   ├── nest.png
│   ├── obliterator.png
│   ├── culshers.png
│   └── overmind.png
│
├── block/                           ❌ Mangler nye blokke
│   ├── infected_dirt.png
│   ├── corrupted_grass_block_side.png
│   └── parasitic_stone.png
│
└── item/                            ✅ Har basis items
    └── (tools og armor findes)
```

**Note:** Bruger vanilla models lige nu

**Tid:** 5-10 timer (hvis du laver dem selv)

---

### 4. **Lyde** (Bruger vanilla placeholders)
**Status:** ⚠️ Lyde er defineret men filer mangler

**Manglende lydfiler:**
```
src/main/resources/assets/parasitemod/sounds/
├── whisper.ogg                      ❌
├── breathing.ogg                    ❌
├── ambient_horror.ogg               ❌
├── distorted_ambient.ogg            ❌
├── heartbeat.ogg                    ❌
├── pulse.ogg                        ❌
├── mutation.ogg                     ❌
├── hive_mind_call.ogg              ❌
├── tentacle_emerge.ogg             ❌
├── tentacle_writhe.ogg             ❌
├── tentacle_attack.ogg             ❌
├── chunk_corruption_start.ogg      ❌
├── wasteland_ambient.ogg           ❌
├── block_infect.ogg                ❌
├── spore_burst.ogg                 ❌
├── plant_death.ogg                 ❌
└── world_scream.ogg                ❌
```

**Note:** sounds.json er konfigureret, men bruger vanilla lyde nu

**Reference:** Se `SOUND_DESIGN_GUIDE.md` for hvordan man laver dem

**Tid:** 3-5 timer (med Audacity)

---

### 5. **Natural Spawning** (Ingen mobs spawner naturligt)
**Status:** ❌ Ingen spawn rules defineret

**Mangler:**
```java
// I ParasiteMod.java eller egen SpawnHandler.java
- Spawn weights per biome
- Phase-based spawn rates
- Biome restrictions
- Pack sizes
- Min/max group counts
```

**Eksempel mangler:**
```java
// Infected Humanoid spawner i alle biomes efter Phase 2
// Burrower spawner underground Y=10-50
// Whisperer spawner kun i Phase 3+
// Bosses spawner kun i specielle strukturer
```

**Tid:** 30 minutter

---

### 6. **Block Drops** (Nye blokke mangler loot)
**Status:** ⚠️ Infected blocks mangler loot tables

**Manglende:**
```
src/main/resources/data/parasitemod/loot_table/blocks/
├── infected_dirt.json               ❌
├── corrupted_grass.json             ❌
└── parasitic_stone.json             ❌
```

**Tid:** 10 minutter

---

## ⚠️ VIGTIGT - Bør tilføjes snart

### 7. **Advancements/Achievements**
**Status:** ❌ Ingen achievements

**Mangler:**
```
src/main/resources/data/parasitemod/advancements/
├── root.json
├── kill_first_infected.json
├── survive_phase_3.json
├── defeat_nightmare_burrower.json
├── defeat_crusher.json
├── defeat_overmind.json
├── cure_infected_humanoid.json
└── destroy_nest.json
```

**Tid:** 1 time

---

### 8. **Boss Strukturer/Arenaer**
**Status:** ❌ Ingen structures

**Mangler:**
```
- Nightmare Burrower arena (underground)
- Crusher spawn location
- Overmind throne room
- Nest spawn structures
```

**Tid:** 2-3 timer

---

### 9. **Cure Item** (Nævnt i kode)
**Status:** ❌ Ikke implementeret

I `InfectedHumanoidEntity.java` kan entities cures, men der er ingen cure item!

**Mangler:**
- Cure potion/item
- Recipe til cure
- How to use cure

**Tid:** 30 minutter

---

### 10. **Parasitic Materials** (Drops fra mobs)
**Status:** ❌ Items ikke oprettet

**Manglende items:**
```java
// Nævnt i TODO comments:
- Parasitic Essence (fra alle infected)
- Infected Flesh (fra humanoids)
- Burrower Chitin (fra burrower)
- Nest Heart (fra nest entity)
- Boss drops (unique materials)
```

**Tid:** 1 time

---

## 📝 NICE TO HAVE - Kan vente

### 11. **Custom Entity Models**
**Status:** ❌ Bruger vanilla models

Alle entities bruger standard Monster model. For bedre visuals:
- Blockbench models (.json)
- Custom animationer
- Tier-baserede variations

**Tid:** 10-15 timer

---

### 12. **JEI Integration**
**Status:** ❌ Ikke implementeret

For bedre crafting info:
- Recipe viewers
- Infection info
- Loot information

**Tid:** 1-2 timer

---

### 13. **Config File**
**Status:** ❌ Ingen config

Spillere kan ikke justere:
- Spawn rates
- Mob damage/health
- Phase progression speed
- Sound volumes

**Tid:** 1 time

---

### 14. **Multiplayer Testing**
**Status:** ❓ Ikke testet

Potentielle issues:
- Client-server sync
- Boss health bars
- Hive mind coordination
- Performance med mange mobs

**Tid:** Varierer

---

## 📊 Prioriteret Liste

### 🔴 KRITISK (Gør NU)
1. ✅ Registrer de 4 sidste mobs (10 min)
2. ❌ Lav entity loot tables (45 min)
3. ❌ Lav block loot tables (10 min)
4. ❌ Tilføj natural spawning (30 min)

**Total:** ~2 timer for basis funktionalitet

---

### 🟡 VIGTIGT (Denne uge)
5. ❌ Lav achievements (1 time)
6. ❌ Opret cure item (30 min)
7. ❌ Opret parasitic materials (1 time)
8. ❌ Lav custom sounds (3-5 timer)

**Total:** ~6-8 timer for polished experience

---

### 🟢 KAN VENTE (Senere)
9. ❌ Custom entity models (10-15 timer)
10. ❌ Custom texturer (5-10 timer)
11. ❌ Boss strukturer (2-3 timer)
12. ❌ Config system (1 time)
13. ❌ JEI integration (1-2 timer)

**Total:** ~20-30 timer for full polish

---

## ✅ Hvad DU HAR

### Fuldt Implementeret
- ✅ 12 mob entities (8 registered, 4 pending)
- ✅ 7 custom AI goals
- ✅ Infection system (komplet)
- ✅ Hive mind system
- ✅ Phase progression
- ✅ Block infection spreading
- ✅ Biome corruption
- ✅ Tools & armor (komplet med recipes)
- ✅ Ore generation
- ✅ Sound system (definitions, mangler filer)
- ✅ Client-server networking
- ✅ Boss health bars
- ✅ Tentacle rendering

### Delvist Implementeret
- ⚠️ Lyde (defineret, mangler .ogg filer)
- ⚠️ Textures (bruger vanilla)
- ⚠️ Models (bruger vanilla)

---

## 🎯 Anbefalet Næste Skridt

**For at få moddet playable NU:**
```
1. Registrer de 4 sidste mobs           (15 min)
2. Lav basic loot tables for alle mobs  (1 time)
3. Tilføj natural mob spawning          (30 min)
4. Test i creative mode                 (30 min)
```

**Total: 2-3 timer til fuldt funktionelt mod!**

Efter det kan du teste gameplay og gradvist tilføje polish (sounds, textures, achievements).

---

## 💡 Quick Fixes

### Hvis du vil teste NU uden alt:
1. Registrer de 4 mobs
2. Brug spawn eggs i creative
3. Test mob behavior
4. Tilføj loot tables bagefter

### Hvis du vil have det professionelt:
1. Færdiggør alle kritiske punkter
2. Tilføj sounds (brug Freesound.org + Audacity)
3. Lav simple textures (kan copy-paste og recolor vanilla)
4. Test balance

---

Vil du have mig til at hjælpe med nogle af de manglende dele? Jeg kan starte med:
- ✅ Registrere de 4 sidste mobs
- ✅ Lave alle loot tables
- ✅ Opsætte natural spawning
- ✅ Lave cure item
- ✅ Oprette parasitic material items

Hvad vil du have lavet først? 🎮
