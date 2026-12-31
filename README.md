# Blox Fruits-style powers for Forge 1.20.4

One project, one jar, three mods: `bloxfruits_systems` (shared data, keys, HUD, levels, milk reset),
`bloxfruits_ice_core` and `flame_fruit_mod`.

## Build
Requires JDK 17 and internet access.

    ./gradlew runClient     # test in a dev client (Windows: gradlew.bat)
    ./gradlew build         # jar in build/libs/

Or push to GitHub: `.github/workflows/build.yml` builds the jar as a downloadable artifact.

## Play
* Get fruits: chest loot, Food & Drinks creative tab, or `/give @s flame_fruit_mod:flame_fruit`
* Right-click to eat. Z X C V F cast (rebind in Controls). Sneak brakes flight and skating.
* Milk removes the fruit and keeps level, XP and Strength Points.
* `/bfruit level 300` (operator) for testing.
* Config: `config/bloxfruits_systems.toml`

## Design notes
* Networking, key bindings, the HUD and the loot modifier live once in `systems`; each fruit is a `FruitKit`.
* Temporary blocks are saved with the world. They are restored on expiry, milk, breaking and server stop.
  If a chunk unloads first, they are restored when it next loads.
* Visuals are vanilla particles and vanilla textures; there are no custom models or ripped assets.
* With F bound to a move, offhand swap on F is suppressed while you have a fruit.
