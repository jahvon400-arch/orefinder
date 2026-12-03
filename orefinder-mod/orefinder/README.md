# Ore Finder (Fabric, Minecraft Java 26.3)

Y = on/off. U = menu (pick one ore, 1 chunk or 3x3). Both keys can be changed in Controls.

## Build the mod (one time, needs internet)
1. Install Java 25 (the JDK), for example from https://adoptium.net
2. Unzip this folder.
3. Windows: double-click `build-windows.bat`.
   Mac/Linux: open a terminal in this folder and run `sh gradlew build`.
4. The mod appears at `build/libs/orefinder-1.0.0.jar`.

## Install
1. Install Fabric Loader for Minecraft 26.3 from https://fabricmc.net/use
2. Put these in your `mods` folder: `orefinder-1.0.0.jar` and Fabric API (for 26.3).
3. Optional: add Mod Menu to get a settings button in the mod list.
4. Start Minecraft with the Fabric profile.

## Good to know
- Use it in single-player or on servers that allow it. Many servers ban ore finders.
- Blocks are not actually made transparent. The ore's glow is drawn on top of them.
- Some servers hide real ores from the game, so the finder would show wrong spots there.
