# Changelog

## 2.3.0-neoforge.1

NeoForge 26.4 port based on upstream `develop` (`93e3bbe`, version 2.3.0).

### Port
- Ported Terrain Diffusion MC to Minecraft 26.4 and NeoForge `26.4.0.34-beta` with Java 25 and ModDevGradle.
- Removed the Fabric module and build; this fork ships the NeoForge mod only. The mod ids, data pack namespace, commands, config file, model directory and world preset keep the upstream names.
- Replaced `KeyDispatchDataCodec` density functions with 26.4 compiled samplers and added the `chunk_surface_level` density function used by the new material rule system.
- Moved the surface rule to `worldgen/material_rule/terrain_diffusion.json` and updated dimension types for 26.4's required clock, dragon fight and attribute fields.
- Updated the biome source to the 26.4 `NoiseBiomeResolver` API and moved spawn selection to NeoForge's `LevelEvent.CreateSpawnPosition` event, limited to Terrain Diffusion worlds.
- Ported the world scale customization to the 26.4 world creation UI through `WorldCreationUiState` and kept the custom world scale screen.
- Embedded the ONNX Runtime through NeoForge Jar-in-Jar for the windows (DirectML), cuda and cpu variants.
- Added a NeoForge build, CI workflow and English documentation. The original code remains MIT licensed with the original copyright notice preserved and a port copyright added.
