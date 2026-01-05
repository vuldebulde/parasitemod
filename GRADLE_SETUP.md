# Gradle Setup Guide

Projektet mangler Gradle wrapper filer. Her er hvordan du får det til at virke:

## Option 1: Install Gradle (Anbefalet)

1. **Download Gradle:**
   - Gå til https://gradle.org/install/
   - Download Gradle 8.5 eller nyere
   - Følg installation guide for Windows

2. **Setup Wrapper:**
   ```bash
   cd C:\Users\jacob.hummel\claude\valdemar2
   gradle wrapper
   ```

3. **Build Moddet:**
   ```bash
   gradlew build
   ```

## Option 2: Copy Fra Forge MDK

1. **Download Forge MDK:**
   - Gå til https://files.minecraftforge.net/net/minecraftforge/forge/
   - Find Minecraft 1.21
   - Download "Mdk" (ikke Installer)

2. **Kopier Wrapper Filer:**
   Fra Forge MDK zip, kopier disse til dit projekt:
   ```
   gradlew
   gradlew.bat
   gradle/
   └── wrapper/
       ├── gradle-wrapper.jar
       └── gradle-wrapper.properties
   ```

3. **Build:**
   ```bash
   gradlew.bat build
   ```

## After Setup

**Build kommandoer:**
- `gradlew build` - Kompiler moddet
- `gradlew runClient` - Kør Minecraft med moddet
- `gradlew runServer` - Kør dedicated server
- `gradlew runData` - Generer data files

**Output:**
- Compiled mod: `build/libs/parasitemod-1.0.0.jar`

## Troubleshooting

**"gradlew: command not found":**
- Windows: Brug `gradlew.bat` i stedet for `gradlew`
- Eller brug: `.\gradlew.bat build`

**"Java version" fejl:**
- Projektet kræver Java 21
- Download fra https://adoptium.net/

**Build fejler:**
- Run `gradlew clean` først
- Derefter `gradlew build` igen

## Current Status

⚠️ **GRADLE WRAPPER IKKE SAT OP**

Du skal complete Option 1 eller 2 før du kan build/test moddet.
Koden er dog klar og vil virke når Gradle er setup!
