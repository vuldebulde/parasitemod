# Parasite Mod

Et Minecraft 1.21 Forge mod med parasitiske fjender og et komplekst mutation-system.

## Features

- **Parasitiske Malme & Værktøjer**: Nye malme med tilhørende tools og armor
- **Mutation System**: Mobs, spilleren og verden muterer over tid
- **Infection Spreading**: Parasitisk infektion spreder sig gennem verden
- **Boss Fight**: Episk parasit boss med multi-phase kamp
- **Mad & Planter**: Parasitiske crops med unique effects
- **World Generation**: Parasitiske strukturer og ore generation

## Krav

- Minecraft 1.21
- Forge 51.0.33+
- Java 21

## Setup & Kompilering

### 1. Setup Gradle Wrapper (kun første gang)

Hvis du har Gradle installeret:
```bash
gradle wrapper
```

Eller download Gradle wrapper manuelt fra Forge MDK.

### 2. Build Moddet

```bash
gradlew build
```

Moddet findes efter build i: `build/libs/parasitemod-1.0.0.jar`

### 3. Kør Development Environment

**Client**:
```bash
gradlew runClient
```

**Server**:
```bash
gradlew runServer
```

### 4. Generer Data (worldgen, recipes, etc.)

```bash
gradlew runData
```

## Installation

1. Download eller build mod .jar filen
2. Placer den i din Minecraft `mods/` folder
3. Start Minecraft med Forge 1.21

## Development Status

✅ Fase 1: Foundation & Setup - DONE
✅ Fase 2: Basic Items & Blocks - DONE
✅ Fase 3: Tools, Armor & Crafting - DONE
✅ Fase 4: Basic Mobs - DONE (Parasitic Zombie, Spore Cloud)
✅ Fase 5: Mutation System Foundation - DONE (Complete infection framework!)
✅ Fase 6: Mutation System Spreading - DONE (All 4 infection sources working!)
⏳ Fase 7: Player Mutation & Abilities - IN PROGRESS
⬜ Fase 8: World Generation & Biome Conversion
⬜ Fase 9: Advanced Mobs & Hive Mind AI
⬜ Fase 10: Boss, Special Events & Polish

**🎉 MAJOR MILESTONE: Core infection system fully implemented!**
- 6 mutation tiers (0-5)
- AI behavior changes per tier
- Visual particle effects
- All infection spreading mechanics
- 2,500+ lines of code

## License

All Rights Reserved

## Credits

Created with Claude Code
