# 📦 Parasite Mod - Transfer Package

Dette er Parasite Mod projektet klar til at blive overført til en anden udviklings-miljø.

---

## 📋 Hvad er inkluderet i denne pakke

### ✅ **Source Code**
- Alle Java source filer (`src/main/java/`)
- Alle resource filer (`src/main/resources/`)
- Build configuration (`build.gradle`, `gradle.properties`)
- Gradle wrapper (`gradlew`, `gradlew.bat`, `gradle/`)

### ✅ **Documentation**
- `README.md` - Projekt overview og development status
- `SOUND_GENERATION_GUIDE.md` - Komplet guide til at generere lyde
- `SOUND_PRIORITY.md` - Prioriteret liste over lyde
- `ATMOSPHERIC_SYSTEM_IMPLEMENTATION.md` - Atmospheric system docs
- `TRANSFER_README.md` - Denne fil

### ✅ **Tools**
- `convert_sounds.py` - Batch audio konverterings script

### ❌ **Hvad er IKKE inkluderet**
- Build artifacts (`build/` folder)
- Gradle cache (`.gradle/` folder)
- IDE files (`.idea/`, `.vscode/`)
- Compiled classes (`.class` filer)
- Log files
- Runtime folders (`run/`)

---

## 🚀 Setup på ny maskine

### 1. **Unzip projektet**
```bash
# Udpak zip filen til ønsket location
unzip parasitemod.zip -d C:\Projects\
cd C:\Projects\valdemar2
```

### 2. **Verificer Java version**
```bash
java -version
# Skal være Java 21 eller nyere
```

### 3. **Build projektet**
```bash
# Windows
gradlew build

# Linux/Mac
./gradlew build
```

### 4. **Kør development environment**
```bash
# Client
gradlew runClient

# Server
gradlew runServer

# Data generator
gradlew runData
```

---

## 🎵 Lyde Status

**Nuværende status:** Folder struktur oprettet, ingen lydfiler endnu

**For at tilføje lyde:**
1. Læs `SOUND_GENERATION_GUIDE.md`
2. Følg `SOUND_PRIORITY.md` (start med Tier 1)
3. Generer lyde med AI (ElevenLabs/Suno)
4. Konverter med `convert_sounds.py`
5. Test i spillet

**Total lyde nødvendige:** 114
- 🔴 Tier 1 (Kritisk): 21 lyde
- 🟡 Tier 2 (Vigtigt): 32 lyde
- 🟢 Tier 3 (Polering): 27 lyde
- ⚪ Tier 4 (Optional): 34 lyde

---

## 📊 Development Status

**Nuværende fase:** Fase 7 - Player Mutation & Abilities (IN PROGRESS)

**Færdige faser:**
- ✅ Fase 1: Foundation & Setup
- ✅ Fase 2: Basic Items & Blocks
- ✅ Fase 3: Tools, Armor & Crafting
- ✅ Fase 4: Basic Mobs
- ✅ Fase 5: Mutation System Foundation
- ✅ Fase 6: Mutation System Spreading

**Kommende faser:**
- ⏳ Fase 7: Player Mutation & Abilities (IN PROGRESS)
- ⬜ Fase 8: World Generation & Biome Conversion
- ⬜ Fase 9: Advanced Mobs & Hive Mind AI
- ⬜ Fase 10: Boss, Special Events & Polish

---

## 🔧 Tekniske Detaljer

**Minecraft Version:** 1.21
**Forge Version:** 51.0.33+
**Java Version:** 21
**Mod ID:** parasitemod
**Mod Version:** 1.0.0

---

## 📁 Projekt Struktur

```
valdemar2/
├── src/
│   └── main/
│       ├── java/com/parasitemod/
│       │   ├── block/          # Custom blocks
│       │   ├── entity/         # Custom entities/mobs
│       │   ├── item/           # Items, tools, armor
│       │   ├── mutation/       # Mutation system
│       │   ├── sounds/         # Sound registry
│       │   ├── world/          # World generation
│       │   └── ParasiteMod.java
│       └── resources/
│           └── assets/parasitemod/
│               ├── sounds/     # Sound files (.ogg)
│               ├── textures/   # Textures
│               ├── models/     # Block/item models
│               └── sounds.json # Sound definitions
├── gradle/                     # Gradle wrapper
├── build.gradle                # Build configuration
├── README.md                   # Main documentation
├── SOUND_GENERATION_GUIDE.md   # Sound guide
├── SOUND_PRIORITY.md           # Sound priority list
└── convert_sounds.py           # Audio converter script
```

---

## 🐛 Troubleshooting

### Build fejler?
```bash
# Clean og rebuild
gradlew clean build
```

### Gradle wrapper virker ikke?
```bash
# Regenerer wrapper (kræver Gradle installeret)
gradle wrapper
```

### Java version forkert?
- Download Java 21 JDK fra https://adoptium.net/
- Sæt JAVA_HOME environment variable

### Mod loader ikke i Minecraft?
- Check at du bruger Forge 1.21
- Verificer at .jar filen er i `mods/` folderen
- Check logs i `logs/latest.log`

---

## 📞 Support

Hvis du har problemer:
1. Check `logs/latest.log` for fejl
2. Verificer Java 21 er installeret
3. Sørg for Forge 1.21 er korrekt installeret
4. Rebuild projektet: `gradlew clean build`

---

## 📝 Næste Opgaver

1. **Lyde** - Generer de 21 kritiske Tier 1 lyde
2. **Fase 7** - Færdiggør Player Mutation & Abilities
3. **Test** - Test infection system grundigt
4. **Fase 8** - Start World Generation & Biome Conversion

---

**Projekt skabt med Claude Code**
**Transfer pakke genereret:** 2025-12-26

God fornøjelse med udviklingen! 🎮
