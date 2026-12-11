# Atlas Utility Client

A Fabric client-side quality-of-life mod for Minecraft 1.20.1 / Java 17.

## Included
- Right Shift opens the module screen.
- Minus opens the nearby block scanner screen.
- Fullbright, Coordinates, AutoSprint and StatusHUD have working handlers.
- Incremental scanner checks a bounded area around the player and reads only chunks already loaded by the client.
- Search results are displayed in the top-right HUD area.

## Important scope and multiplayer behavior
This project intentionally does not bypass server anti-XRay, reveal unloaded/hidden server data, inspect private player bases, automate PvP, or issue probing commands to servers. A client cannot legitimately discover blocks that a server has withheld or obfuscated. The scanner is bounded and only inspects block states currently available to the local client. Use inspection tools only in single-player worlds or multiplayer environments where the server owner permits them.

The scanner's search radius is deliberately modest and its work is spread over ticks. Values such as 999999999999999 are not usable scan radii: attempting to iterate that many positions would freeze or crash the game.

## Build locally
1. Install JDK 17.
2. Open this project folder in a terminal.
3. Run `gradle --no-daemon clean build`.
4. The mod JAR appears in `build/libs/`.

You can also open the folder in IntelliJ IDEA and import it as a Gradle project.

## Build on GitHub
1. Create a new GitHub repository.
2. Extract this ZIP and upload the project contents (the `build.gradle` file must be at the repository root).
3. Push to the `main` branch.
4. Open the repository's **Actions** tab and wait for **Build Fabric Mod** to finish.
5. Open the successful workflow run and download the `atlas-utility-client` artifact.
6. Put the downloaded JAR in `.minecraft/mods` alongside Fabric API for Minecraft 1.20.1.

## Controls
- Right Shift: module menu
- Minus: scanner menu
- In the module menu, click a row to toggle it; use the search box and category filters.
- In scanner mode, type a block registry fragment such as `diamond_ore`, `ancient_debris`, `chest`, or `spawner`, then press **Scan query**.

## Notes
The first build requires Gradle to download Minecraft, mappings, Fabric Loom and Fabric API. This environment generated the project archive but did not execute an online Gradle build, so the first GitHub Actions run is the authoritative compile check.
\n## Current release scope\nThis is a compact, working foundation rather than the requested 155-170-module suite. It includes four implemented toggle modules and the independent nearby block scanner. It does not claim to contain a conversational LLM, autonomous survival agent, custom through-wall ESP renderer, or 150+ fully implemented modules. Those require separate, testable development stages.\n