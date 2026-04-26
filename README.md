# Sparkling Caverns

Fabric mod for Minecraft **1.20.1** (Loader **≥ 0.18.4**). Adds the **Sparkling Caverns** dimension and a portal built like a minimal nether portal from **deepslate diamond ore**, activated by throwing an **emerald block** through the frame.

## Build

```bash
./gradlew build
```

Output: `build/libs/sparkling_caverns-<version>.jar` (remapped).

## Run (dev)

```bash
./gradlew runClient
```

## GN

Operator index: `repos_notes/sparkling-caverns/README.md` in the Governance Nexus repo.

## Dimension terrain troubleshooting

If the Cavern dimension still looks empty after `has_ceiling: false` on the dimension type:

1. Temporarily set `coordinate_scale` to `1.0` in `data/sparkling_caverns/dimension_type/sparkling_caverns.json` and re-test.
2. Temporarily use a fixed plains `biome_source` in `dimension/sparkling_caverns.json` (`type: minecraft:fixed`, `biome: minecraft:plains`) to rule out multi-noise issues.
3. Temporarily remove `WorldGenRegionMixin` from `sparkling_caverns.mixins.json` to check whether worldgen is blocked (should not be for void columns).

