# Blast Armor Color (Fabric, Minecraft 1.21.11)

Client-side mod. Armor pieces (helmet, chestplate, leggings, boots) with **Blast Protection**
are tinted in a colour you choose directly on the worn 3D armor model. Works for other players too.
The original armor texture stays visible (the colour is multiplied onto it). Nothing else is changed.

## Using it
* `/blastcolor` – opens the settings screen (hue / saturation / brightness sliders, HEX field, live preview)
* `/blastcolor #FF8800` – set the colour directly
* `/blastcolor on` / `/blastcolor off` – switch on/off
* Settings are saved in `config/blastcolor.json`.

## Getting the JAR (no installation needed)
1. Create a free account on github.com and a new empty repository.
2. Upload ALL files of this folder (drag & drop; keep the `.github` folder!).
3. Open the **Actions** tab, wait for the "build" run to finish (green check).
4. Open the run, download the artifact **blastcolor-jar**, unzip it.
5. Put `blastcolor-1.0.0.jar` (not the `-sources` one) into your `mods` folder (needs Fabric API).

If the run is red, open it and send me the error text from the failed step.

## Building locally
Needs JDK 21. Copy `minecraft_version`, `yarn_mappings`, `loader_version`, `loom_version`
and `fabric_api_version` for 1.21.11 from https://fabricmc.net/develop/ into `gradle.properties`,
add a Gradle wrapper, then `./gradlew build`. The jar ends up in `build/libs/`.
