# Witchery NEI Rituals

NEI pages for [Witchery](https://www.curseforge.com/minecraft/mc-mods/witchery)'s rituals, for Minecraft 1.7.10 with
the GTNH build of NEI. Witchery already shows its kettle, cauldron, distillery, oven and spinning wheel recipes in NEI;
this adds the circle rituals.

Written by Claude (Anthropic) for Tiago Oliveira's modpack.

## What it shows
- **Usage (U)** on an item: every ritual that consumes it (spirit dust, mandrake root, a charged attuned stone...).
- **Usage on a chalk:** every ritual whose circles use that chalk. Usage on the golden chalk (heart glyph): all
  rituals.
- **Recipe (R)** on an item a ritual creates (Rite of Summoning items and the like).
- A **Witchery Rituals** tab listing every ritual; click a circle to open it.

Each page has:
- the circles, drawn with the Book of Circle Magic's own artwork (small, medium and large; white, purple or red), and
  the heart glyph in the middle;
- the items to drop in the circle (optional items on a row of their own, marked in their tooltip);
- creatures to sacrifice, altar power, the creature summoned, and conditions (night, day, rain, storm, Overworld,
  erases the circle);
- the book's description of the ritual.

## Config
`showHiddenRituals` (default false): also list the rituals the book leaves out (portable and other variants).

## Requirements
Forge 1.7.10, Witchery 0.24.1, NotEnoughItems (GTNH). Client side; servers don't need it.

## Building
`./gradlew build` (Java 21 to run Gradle; the mod targets Java 8). Witchery is compiled against from CurseForge (via
Curse Maven) and never included in the jar.

## License
MIT. Witchery is by Emoniph and is not part of this project.
