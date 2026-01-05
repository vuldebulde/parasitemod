"""
Batch Audio Converter for Parasite Mod
Converts WAV/MP3 files to OGG format for Minecraft

Usage:
1. Place all your downloaded sounds in a folder
2. Run: python convert_sounds.py <input_folder>
3. Files will be converted and moved to correct locations

Requirements:
    pip install pydub
    Download ffmpeg from https://ffmpeg.org/download.html
"""

import os
import sys
from pathlib import Path
from pydub import AudioSegment

# Base sound directory
SOUND_DIR = Path("src/main/resources/assets/parasitemod/sounds")

# Sound file mappings: filename -> destination folder
SOUND_MAPPINGS = {
    # Atmospheric sounds
    "whisper_1": "ambient",
    "whisper_2": "ambient",
    "whisper_3": "ambient",
    "whisper_4": "ambient",
    "whisper_5": "ambient",
    "breathing_slow": "ambient",
    "breathing_heavy": "ambient",
    "drone": "ambient",
    "static": "ambient",
    "echo": "ambient",
    "rain_distorted": "ambient",
    "wind_distorted": "ambient",

    # Infection sounds
    "heartbeat": "infection",
    "pulse": "infection",
    "squelch": "infection",
    "block_infect": "infection",
    "spore_burst": "infection",
    "plant_death": "infection",

    # Hive sounds
    "call": "hive",
    "hive_whisper": "hive",

    # Tentacle sounds
    "emerge": "tentacle",
    "writhe": "tentacle",
    "tentacle_attack": "tentacle",

    # Biome sounds
    "corruption_start": "biome",
    "corruption_complete": "biome",
    "wasteland_ambient": "biome",

    # Apocalypse
    "world_scream": "apocalypse",

    # Entity sounds
    "parasitic_zombie_idle": "entity",
    "parasitic_zombie_hurt": "entity",
    "parasitic_zombie_death": "entity",
    "parasitic_zombie_attack": "entity",
    "parasitic_zombie_step": "entity",

    "burrower_dig": "entity",
    "burrower_emerge": "entity",
    "burrower_hurt": "entity",
    "burrower_death": "entity",
    "burrower_idle": "entity",

    "nightmare_burrower_dig": "entity",
    "nightmare_burrower_emerge": "entity",
    "nightmare_burrower_screech": "entity",
    "nightmare_burrower_hurt": "entity",
    "nightmare_burrower_death": "entity",

    "crusher_step": "entity",
    "crusher_attack": "entity",
    "crusher_roar": "entity",
    "crusher_hurt": "entity",
    "crusher_death": "entity",

    "sound_hunter_echolocation": "entity",
    "sound_hunter_screech": "entity",
    "sound_hunter_attack": "entity",
    "sound_hunter_hurt": "entity",
    "sound_hunter_death": "entity",

    "whisperer_ambient": "entity",
    "whisperer_attack": "entity",
    "whisperer_hurt": "entity",
    "whisperer_death": "entity",

    "culshers_move": "entity",
    "culshers_attack": "entity",
    "culshers_hurt": "entity",
    "culshers_death": "entity",

    "nest_ambient": "entity",
    "nest_spawn": "entity",
    "nest_hurt": "entity",
    "nest_death": "entity",

    "nest_titan_step": "entity",
    "nest_titan_roar": "entity",
    "nest_titan_attack": "entity",
    "nest_titan_hurt": "entity",
    "nest_titan_death": "entity",

    "obliterator_charge": "entity",
    "obliterator_blast": "entity",
    "obliterator_move": "entity",
    "obliterator_hurt": "entity",
    "obliterator_death": "entity",

    "egg_pulse": "entity",
    "egg_hatch": "entity",
    "egg_break": "entity",

    "infected_humanoid_idle": "entity",
    "infected_humanoid_hurt": "entity",
    "infected_humanoid_death": "entity",
    "infected_humanoid_attack": "entity",

    "overmind_roar": "entity",
    "overmind_attack": "entity",
    "overmind_hurt": "entity",
    "overmind_death": "entity",
    "overmind_phase_transition": "entity",

    # Music
    "phase_1_music": "music",
    "phase_2_music": "music",
    "phase_3_music": "music",
    "phase_4_music": "music",
    "phase_5_music": "music",
    "wasteland_music": "music",
    "boss_music": "music",

    # Items
    "cure_serum_use": "items",
    "experimental_cure_use": "items",
    "domination_serum_use": "items",
    "purging_serum_use": "items",
    "symbiotic_cure_use": "items",
    "scythe_swing": "items",
    "scythe_hit": "items",
    "overmind_armor_equip": "items",
    "chitinous_armor_equip": "items",
    "infested_armor_equip": "items",

    # Blocks
    "parasitic_block_break": "blocks",
    "parasitic_block_place": "blocks",
    "parasitic_block_step": "blocks",
}


def convert_to_ogg(input_file: Path, output_file: Path, quality: int = 5):
    """
    Convert audio file to OGG format

    Args:
        input_file: Path to input audio file (WAV, MP3, etc.)
        output_file: Path to output OGG file
        quality: OGG quality (1-10, default 5)
    """
    print(f"Converting {input_file.name} -> {output_file.name}")

    # Load audio file
    audio = AudioSegment.from_file(str(input_file))

    # Export as OGG
    audio.export(
        str(output_file),
        format="ogg",
        codec="libvorbis",
        parameters=["-q:a", str(quality)]
    )

    print(f"✓ Saved to {output_file}")


def process_folder(input_folder: str):
    """Process all audio files in input folder"""
    input_path = Path(input_folder)

    if not input_path.exists():
        print(f"Error: Folder '{input_folder}' not found!")
        return

    # Find all audio files
    audio_files = []
    for ext in ['*.wav', '*.mp3', '*.flac', '*.m4a']:
        audio_files.extend(input_path.glob(ext))

    if not audio_files:
        print("No audio files found!")
        return

    print(f"Found {len(audio_files)} audio files")
    print("-" * 50)

    converted = 0
    skipped = 0

    for audio_file in audio_files:
        # Get filename without extension
        base_name = audio_file.stem.lower()

        # Try to find mapping
        destination = None
        output_name = None

        # Check if filename matches any mapping
        for sound_name, folder in SOUND_MAPPINGS.items():
            if sound_name in base_name:
                destination = SOUND_DIR / folder
                output_name = f"{sound_name}.ogg"
                break

        if not destination:
            print(f"⚠ Skipping {audio_file.name} - no mapping found")
            skipped += 1
            continue

        # Create output path
        output_file = destination / output_name

        # Convert
        try:
            convert_to_ogg(audio_file, output_file)
            converted += 1
        except Exception as e:
            print(f"✗ Error converting {audio_file.name}: {e}")
            skipped += 1

    print("-" * 50)
    print(f"✓ Converted: {converted}")
    print(f"⚠ Skipped: {skipped}")
    print(f"Total: {len(audio_files)}")


def main():
    print("=" * 50)
    print("Parasite Mod Audio Converter")
    print("=" * 50)

    if len(sys.argv) < 2:
        print("\nUsage: python convert_sounds.py <input_folder>")
        print("\nExample: python convert_sounds.py C:\\Downloads\\sounds")
        return

    input_folder = sys.argv[1]
    process_folder(input_folder)

    print("\n✓ Done!")


if __name__ == "__main__":
    main()
