# Dev test world: superflat + portal (Quick Play)

The Gradle run **`runClientDevPortal`** launches the client with:

- `--quickPlaySingleplayer SC_Flat_Portal`

So it opens (or creates the entry for) a single-player world whose **folder name** must be **`SC_Flat_Portal`**.

## One-time setup

1. Run normal **`runClient`** once.
2. **Create new world** with these exact settings:
   - **Name:** `SC_Flat_Portal` (must match the launch arg).
   - **Game mode:** Creative (recommended for frame placement).
   - **World type:** **Superflat**.
   - **Customize** the preset to something useful for portals, for example:
     - **Layers:** `minecraft:bedrock,7*minecraft:deepslate,52*minecraft:stone`  
       (thick stone/deepslate to mine and build frames; adjust thickness as you like.)
     - Or use the default superflat and fly; add deepslate diamond / emerald ore from creative inventory for the frame.
3. Enter the world and build the **standard Sparkling Caverns portal** in the overworld:
   - Frame: blocks in `#sparkling_caverns:cavern_portal_frame` (deepslate diamond ore, deepslate emerald ore, or `diamond_block` for QA).
   - Inner 2×3 empty, activate by throwing an **emerald block** (item entity) onto the frame (see mod README).
4. Leave the game so the world saves under `run/saves/SC_Flat_Portal/`.

## Daily dev

- **`./gradlew runClientDevPortal`** — jumps straight into `SC_Flat_Portal` with the portal already at spawn (or wherever you built it).
- **`./gradlew runClient`** — normal client without Quick Play.

Do not delete `run/saves/SC_Flat_Portal` if you want to keep the portal. This path is normally **gitignored** with other `run/` contents.

## Notes

- Quick Play world name is **case-sensitive** and must stay `SC_Flat_Portal` unless you change both `build.gradle` and this doc.
- Return trip from the cavern dimension uses the **same frame rules**; deepslate emerald ore frames work so you can build home portals from cavern terrain.
