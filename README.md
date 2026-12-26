# VAntix (Fabric, Minecraft 1.21.8)

Status: source only. It has not been compiled against Minecraft and not run in game.

Build (JDK 25, Gradle 9.9.4; the mod itself targets Java 21):

    gradle build

The jar appears in `build/libs/`. Put `vantix-1.0.0.jar` and Fabric API 0.136.1+1.21.8 into `mods/`.

Right Shift opens the menu. Left click toggles a module, right click opens its settings.
ESP, radar, KillAura and FullBright work in singleplayer only; KillAura attacks mobs only.

Known limits: 2D boxes can drift slightly with view bobbing, and are hidden while any corner of an
entity is behind the camera.
