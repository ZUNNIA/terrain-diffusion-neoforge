# Terrain Diffusion NeoForge

This is the NeoForge 26.4 port of [Terrain Diffusion](https://github.com/xandergos/terrain-diffusion-mc) by [xandergos](https://github.com/xandergos), a Minecraft mod that generates realistic terrain with diffusion models. The original research behind the mod was accepted to SIGGRAPH 2026.

The fork is based on the upstream `develop` branch (version 2.3.0, Minecraft 1.21.11) and ports it to Minecraft 26.4 and NeoForge `26.4.0.34-beta`. It keeps the original terrain pipeline and biome set without the extra hydrology, caves, biomes and landforms added by Orogeny. The Fabric module is removed; this repository builds and ships the NeoForge mod only.

## Requirements

- Minecraft 26.4 with NeoForge `26.4.0.34-beta` or a newer 26.4 build
- Java 25 or newer
- A GPU with about 1.5 GB of free VRAM (DirectML on Windows, or CUDA on supported NVIDIA systems); the CPU build works without a GPU but is slow except on Apple Silicon, where it uses CoreML
- About 2.5 GB of extra RAM for the models
- An internet connection the first time the mod loads so it can download the models (about 2.5 GB) into `.minecraft/terrain-diffusion-models`
- No Fabric API is needed

## Which build should I use?

| Build | Use on | Setup |
| --- | --- | --- |
| **windows** (recommended) | Windows with any modern GPU (DirectML) | None |
| **cuda** | NVIDIA GPUs on Linux (or Windows if you prefer CUDA) | [CUDA + cuDNN install](CUDA_INSTALL.md) |
| **cpu** | Everything else; uses CoreML on Apple Silicon Macs | None |

All three variants target the same Minecraft and NeoForge versions.

## Getting started

1. Put the NeoForge jar for your build in the NeoForge `mods/` folder.
2. Launch Minecraft once while online so the models can download. They are downloaded and loaded when the game starts.
3. Create a world and choose **Terrain Diffusion** as the world type.
4. Click **Customize** and set the world scale (1 to 6; 2 is a good balance). See [World scale](#world-scale).
5. The mod searches for a land spawn near the world origin. If the area around (0, 0) is all ocean, the search can take a little longer.

## Commands

| Command | What it does |
| --- | --- |
| `/td-explore` | Starts the local terrain explorer and prints a link (for example `http://localhost:19801`) to open in a browser. Click the coarse map for a detailed view with coordinates, and use the layer filters to inspect terrain and climate. |

## Configuration

Settings live in `config/terrain-diffusion-mc.properties`, created on first launch:

```
# Inference device: "cpu", "gpu", or "auto" (try GPU first and fall back to CPU).
# On the CPU build this is treated as "auto".
inference.device=gpu

# Keep only one model on the GPU at a time (about 1.5-2 GB VRAM). Set to false with ~2.5+ GB free
# for faster generation because model swaps cost time.
inference.offload_models=true

# Validate SHA-256 hashes of the model files on disk.
validate_model=true

# Port for the local explorer web UI started by /td-explore.
explorer.port=19801

# Terrain generation region side length in blocks; a power of two such as 128, 256, 512 or 1024.
# Larger tiles generate in larger batches; smaller tiles are more responsive.
tile_size=256

# Coarse-pixel region sizes used while searching for a land spawn.
spawn_search.initial_size=16
spawn_search.max_size=128
```

### World scale

The world scale is chosen in the world creation screen and saved with the world:

- Scale `n` means one block covers `30 / n` real-world metres (`scale=1` is 30 m/block, `scale=2` is 15 m/block, up to `scale=6` at 5 m/block).
- The world height per scale is set by the pre-registered dimension types (`terrain_diffusion_scale_1` to `terrain_diffusion_scale_6`), so tall terrain is not clipped as easily.
- Lower scales invoke the model more often (more GPU load). Higher scales make taller worlds (more CPU and memory load).

## Troubleshooting

- **A dynamic link library (DLL) initialization routine failed:** update to a current Java 25 runtime.
- **LoadLibrary failed with error 126 (CUDA build only):** CUDA or cuDNN is not installed correctly; see [CUDA_INSTALL.md](CUDA_INSTALL.md).
- **`Failed to load terrain-diffusion models`:** usually not enough RAM. The models need about 2.5 GB of RAM in addition to Minecraft.
- **Slow first chunks or empty chunks while moving:** the diffusion model runs on the GPU or CPU whenever a new 256-block tile is requested. On integrated GPUs the first visit to an area is noticeably slower. Let the chunk finish loading before moving on.
- **The game reports a different NeoForge version:** this port targets NeoForge `26.4.0.34-beta`; newer 26.4 beta builds may require an update.

Report port-specific problems on the [ZUNNIA issue tracker](https://github.com/ZUNNIA/terrain-diffusion-neoforge/issues). Problems shared with the original mod can also be reported on the [upstream issue tracker](https://github.com/xandergos/terrain-diffusion-mc/issues).

## Building from source

Building requires Java 25 and internet access because the build fetches the pinned model manifest metadata from Hugging Face.

```
./gradlew build -PuseDml=true    # Windows (DirectML), the default
./gradlew build -PuseCuda=true   # CUDA
./gradlew build -PuseCpu=true    # CPU (and CoreML on macOS)
./gradlew buildAll               # all three variants
```

Jars are written to `build/libs/` as `terrain-diffusion-neoforge-<version>-<build>+26.4.jar`. The Windows build uses `libs/onnxruntime-dml.jar` from this repository; see the [ONNX Runtime build docs](https://onnxruntime.ai/docs/build/inferencing.html) and [DirectML requirements](https://onnxruntime.ai/docs/execution-providers/DirectML-ExecutionProvider.html#build) to rebuild it yourself.

Development runs:

```
./gradlew runClient
./gradlew runServer
```

## Project layout

- `common/src/main/java`: loader-neutral terrain pipeline, explorer, config and lifecycle code.
- `common/src/client/java`: client world-scale settings screen and the world creation mixin.
- `common/src/main/resources`: data pack JSON, assets and mixin configuration.
- `neoforge/src/main/java`: NeoForge entrypoint and event wiring.
- `neoforge/src/main/resources/META-INF/neoforge.mods.toml`: NeoForge mod metadata template.

The mod id on NeoForge is `terrain_diffusion_mc`; the data pack namespace stays `terrain-diffusion-mc` as in the original. The registry ids remain `terrain-diffusion-mc:terrain_diffusion` and `terrain-diffusion-mc:terrain_diffusion_surface`, and the world preset remains `terrain-diffusion-mc:terrain_diffusion`.

## Credits and license

- **Terrain Diffusion** by [xandergos](https://github.com/xandergos) (Alexander Goslin): original mod, model pipeline and research, MIT license.
- **NeoForge 26.4 port** by [danneko1](https://github.com/danneko1), MIT license.
- The AI models are downloaded at runtime from [xandergos/terrain-diffusion-30m-onnx](https://huggingface.co/xandergos/terrain-diffusion-30m-onnx) and are not bundled in this repository or its jars.

This project is released under the MIT license; see [LICENSE.txt](LICENSE.txt). The original copyright notice is kept and the port adds its own.
