# Texture Guide

Moddet har brug for texture filer (.png) for alle blokke og items. Disse skal oprettes manuelt eller downloaded.

## Påkrævede Texture Filer

### Block Textures
Placér i: `src/main/resources/assets/parasitemod/textures/block/`

- `parasitic_ore.png` - 16x16 pixel texture for parasitic ore
- `deepslate_parasitic_ore.png` - 16x16 pixel texture for deepslate variant

### Item Textures
Placér i: `src/main/resources/assets/parasitemod/textures/item/`

**Materials:**
- `parasitic_ingot.png` - 16x16 pixel texture for ingot
- `raw_parasitic_ore.png` - 16x16 pixel texture for raw ore

**Tools:**
- `parasitic_sword.png` - 16x16 pixel texture for sword
- `parasitic_pickaxe.png` - 16x16 pixel texture for pickaxe
- `parasitic_axe.png` - 16x16 pixel texture for axe
- `parasitic_shovel.png` - 16x16 pixel texture for shovel
- `parasitic_hoe.png` - 16x16 pixel texture for hoe

**Armor (Item Icons):**
- `parasitic_helmet.png` - 16x16 pixel texture for helmet icon
- `parasitic_chestplate.png` - 16x16 pixel texture for chestplate icon
- `parasitic_leggings.png` - 16x16 pixel texture for leggings icon
- `parasitic_boots.png` - 16x16 pixel texture for boots icon

### Armor Layer Textures (Worn on Player)
Placér i: `src/main/resources/assets/parasitemod/textures/models/armor/`

**Note:** Armor også kræver layer textures for at vise på spilleren:
- `parasitic_layer_1.png` - 64x32 texture (helmet, chestplate, boots)
- `parasitic_layer_2.png` - 64x32 texture (leggings)

Disse er mere avancerede og kræver en armor texture template. Se Minecraft wiki for armor texture guides.

## Texture Count Summary
- **Total Required:** 17 textures
  - 2 block textures
  - 11 item textures
  - 2 armor layer textures
  - 2 ore-related item textures (already counted)

## Hvordan Laver Man Textures?

### Option 1: Brug et grafik program
- Brug et program som Aseprite, GIMP, Photoshop eller Paint.NET
- Opret 16x16 pixel PNG filer
- Brug Minecraft's farvepalette for best results

### Option 2: Brug en Online Generator
- https://www.blockbench.net/ - 3D modeling tool med texture editor
- https://minecraft.tools/ - diverse generators

### Option 3: Download Placeholder Textures
For testing kan du bruge placeholder textures:
- Kopiér Minecraft's existing ore textures
- Recolor dem til at se parasitiske ud (grønne, røde eller lilla toner)

## Parasitisk Tema
For at holde temaet konsistent, brug:
- **Farver**: Grøn, rød, lilla, sort (parasit-agtige farver)
- **Stil**: Organisk, pulserende, inficeret look
- **Inspiration**: Svampe, infektion, tentakler, biomasse

## Testing Uden Textures
Hvis textures mangler, vil Minecraft vise missing texture patterns (lilla/sort checkerboard).
Moddet vil stadig fungere, men vil ikke se godt ud.
