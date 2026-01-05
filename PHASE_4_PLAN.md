# Phase 4: Basic Mobs - Implementation Plan

## Overview
Fase 4 introducerer de første parasitiske mobs til moddet. Disse mobs vil danne grundlaget for infection spreading mechanics i senere faser.

## Planned Mobs

### 1. Parasitic Zombie (Basis Mob)
**Type:** Hostile
**Behavior:** Zombie-lignende, men med parasit-specifikke evner
**Stats:**
- Health: 25 HP (5 mere end normal zombie)
- Damage: 4-6 HP
- Speed: 0.25 (lidt langsommere end normal zombie)
- Armor: 2 points natural armor

**Special Abilities:**
- **Infection Attack**: 30% chance for at give Poison II i 5 sekunder ved hit
- **Parasitic Drops**: Dropper parasitic materials ved død
- **Spawn Conditions**: Spawner i nærheden af parasitic ore

**Implementation Details:**
- Extends `Zombie` class eller `Monster` class
- Custom AI for infection spreading (later phase)
- Custom model/texture (grøn-lilla zombie med tentakler)

**Drops:**
- 0-2 Rotten Flesh
- 0-1 Raw Parasitic Ore (15% chance)
- 0-1 Parasitic Ingot (5% chance, rare drop)

---

### 2. Parasitic Spider (Second Mob)
**Type:** Hostile
**Behavior:** Spider-lignende med poison abilities
**Stats:**
- Health: 18 HP
- Damage: 3 HP + poison
- Speed: 0.35 (hurtigere end zombie)
- Can climb walls

**Special Abilities:**
- **Toxic Bite**: Alle attacks giver Poison I i 8 sekunder
- **Web Spread**: Efterlader parasitic web blocks når den går
- **Night Vision**: Kan se spilleren på lang afstand

**Implementation Details:**
- Extends `Spider` class
- Custom web block type (parasitic web)
- Glowing eyes effect

**Drops:**
- 0-2 String
- 0-1 Spider Eye
- 0-1 Raw Parasitic Ore (10% chance)

---

### 3. Spore Cloud (Ambient Mob - Optional)
**Type:** Neutral/Environmental
**Behavior:** Flydende spore sky der spreder infection
**Stats:**
- Health: 5 HP
- Damage: 1 HP per tick hvis spilleren står i den
- Speed: 0.1 (meget langsom)
- Floats in air

**Special Abilities:**
- **Spore Effect**: Giver Weakness og Poison i området omkring den
- **Infects Blocks**: Konverterer jord til parasitic dirt over tid
- **Passive**: Attacker ikke aktivt, men er farlig at røre

**Implementation Details:**
- Custom entity renderer (particle effects)
- Area of effect damage
- Blocks interaction for infection spreading

**Drops:**
- Nothing (eller en spore item til senere brug)

---

## Technical Implementation Steps

### Step 1: Entity Classes
1. Create `com.parasitemod.entity` package
2. Create entity classes:
   - `ParasiticZombieEntity.java`
   - `ParasiticSpiderEntity.java`
   - `SporeCloudEntity.java` (optional)

### Step 2: Entity Registration
1. Create `ModEntities.java` in `core.init` package
2. Register all entity types using DeferredRegister
3. Register entity attributes (health, speed, etc.)
4. Register entity spawns

### Step 3: AI & Behavior
1. Implement custom AI goals:
   - `InfectionAttackGoal.java` - for infection on attack
   - `SpreadParasiteGoal.java` - for block infection (later)
2. Configure mob AI in entity constructors
3. Add potion effects on attack

### Step 4: Rendering & Models
1. Create entity renderers:
   - `ParasiticZombieRenderer.java`
   - `ParasiticSpiderRenderer.java`
2. Create entity models (using Blockbench or code)
3. Create textures for entities
4. Register renderers in client setup

### Step 5: Spawn Configuration
1. Add spawn rules in biome modifiers
2. Configure spawn weights and conditions
3. Create spawn egg items for creative mode
4. Add spawn eggs to creative tab

### Step 6: Loot Tables
1. Create loot tables for each mob:
   - `parasitic_zombie.json`
   - `parasitic_spider.json`
2. Configure drop rates and items
3. Add rare drops for parasitic materials

### Step 7: Localization
1. Add entity names to `en_us.json`:
   - `entity.parasitemod.parasitic_zombie`
   - `entity.parasitemod.parasitic_spider`
   - `entity.parasitemod.spore_cloud`
2. Add spawn egg names

---

## Files to Create

### Java Files (src/main/java/com/parasitemod/)
```
entity/
├── ParasiticZombieEntity.java
├── ParasiticSpiderEntity.java
├── SporeCloudEntity.java
└── ai/
    ├── InfectionAttackGoal.java
    └── SpreadParasiteGoal.java

entity/client/
├── ParasiticZombieRenderer.java
├── ParasiticSpiderRenderer.java
├── SporeCloudRenderer.java
├── ParasiticZombieModel.java
└── ParasiticSpiderModel.java

core/init/
└── ModEntities.java (new file)
```

### Resource Files
```
resources/assets/parasitemod/
├── textures/entity/
│   ├── parasitic_zombie.png
│   ├── parasitic_spider.png
│   └── spore_cloud.png
├── textures/item/
│   ├── parasitic_zombie_spawn_egg.png
│   └── parasitic_spider_spawn_egg.png
└── lang/
    └── en_us.json (update)

resources/data/parasitemod/
├── loot_table/entities/
│   ├── parasitic_zombie.json
│   └── parasitic_spider.json
└── forge/biome_modifier/
    └── parasitic_spawns.json
```

---

## Integration with Existing Features

### Infection Mechanic (Future Phase 5)
- Mobs will later be able to convert normal mobs to parasitic variants
- Infection attack will spread to blocks nearby
- Dead parasitic mobs leave infection patches

### Parasitic Materials
- Mobs drop raw ore and ingots
- Creates alternative way to get materials besides mining

### World Generation (Phase 7)
- Mobs spawn more frequently near parasitic structures
- Special spawn conditions in infected biomes

---

## Testing Checklist
- [ ] Mobs spawn correctly in world
- [ ] Mobs have correct health/damage stats
- [ ] Infection attacks apply potion effects
- [ ] Mobs drop correct loot
- [ ] Spawn eggs work in creative mode
- [ ] Models and textures render correctly
- [ ] AI behaves as expected
- [ ] No crashes or errors in logs

---

## Priority Order
1. **High Priority:** Parasitic Zombie (core mob, easiest to implement)
2. **Medium Priority:** Parasitic Spider (adds variety)
3. **Low Priority:** Spore Cloud (optional, more complex)

## Estimated Complexity
- **Zombie**: Moderate (extends existing mob)
- **Spider**: Moderate (extends existing mob, adds web mechanic)
- **Spore Cloud**: High (custom entity with particles and area effects)

---

## Next Steps After Phase 4
Once basic mobs are working:
- Phase 5: Add mutation system foundation
- Phase 6: Implement infection spreading from mobs to world
- Phase 8: Add boss mob with advanced mechanics
