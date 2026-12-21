package com.github.xandergos.terraindiffusionmc.world;

import com.github.xandergos.terraindiffusionmc.config.TerrainDiffusionConfig;
import com.github.xandergos.terraindiffusionmc.pipeline.LocalTerrainProvider;
import com.github.xandergos.terraindiffusionmc.pipeline.LocalTerrainProvider.HeightmapData;
import com.mojang.serialization.MapCodec;
import net.minecraft.util.Interval;
import net.minecraft.world.level.levelgen.densityfunction.DensityBuffer;
import net.minecraft.world.level.levelgen.densityfunction.DensityFunction;
import net.minecraft.world.level.levelgen.densityfunction.DensitySampler;
import net.minecraft.world.level.levelgen.densityfunction.DensityVolume;
import net.minecraft.world.level.levelgen.densityfunction.DfRewriteRule;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;

/**
 * Density function backed by the Terrain Diffusion heightmap.
 *
 * <p>Minecraft 26.3+ samples density functions through compiled {@link DensitySampler}s. This function is stateless;
 * the tile lookup happens in {@link Sampler}. The value is {@code targetHeight(x, z) - y}, so it is positive below
 * the terrain surface and negative above it.
 */
public class TerrainDiffusionDensityFunction implements DensityFunction {
    public static final MapCodec<TerrainDiffusionDensityFunction> CODEC =
            MapCodec.unit(TerrainDiffusionDensityFunction::new);

    /** Conservative bounds: y spans the world height and targetHeight is within a few thousand blocks. */
    private static final Interval RANGE = Interval.of(-4096.0f, 8192.0f);

    @Override
    public DensitySampler compileSampler(DensityFunction.CompileContext context) {
        return new Sampler();
    }

    @Override
    public DensityFunction rewriteChildren(DfRewriteRule rule) {
        return this;
    }

    @Override
    public Interval range() {
        return RANGE;
    }

    @Override
    public int domainAxes() {
        return DensityFunction.ALL_AXES;
    }

    @Override
    public MapCodec<? extends DensityFunction> codec() {
        return CODEC;
    }

    /**
     * Per-thread cache of the most recently used heightmap tile, so scanning a volume does not hit the tile
     * provider once per sampled point. Cleared automatically when the world seed changes.
     */
    static final class TileCache {
        int blockStartX = Integer.MIN_VALUE;
        int blockStartZ = Integer.MIN_VALUE;
        int blockEndX = Integer.MIN_VALUE;
        int blockEndZ = Integer.MIN_VALUE;
        long seed = Long.MIN_VALUE;
        HeightmapData data;

        private static final ThreadLocal<TileCache> LOCAL = ThreadLocal.withInitial(TileCache::new);

        static TileCache get() {
            return LOCAL.get();
        }

        /** Loads the tile holding block column (x, z) if this thread's cached tile is another one. */
        HeightmapData tile(int x, int z) {
            long currentSeed = LocalTerrainProvider.getSeed();
            if (x < blockStartX || x >= blockEndX || z < blockStartZ || z >= blockEndZ || currentSeed != seed) {
                int tileSize = TerrainDiffusionConfig.tileSize();
                int tileShift = Integer.numberOfTrailingZeros(tileSize);
                blockStartX = (x >> tileShift) << tileShift;
                blockStartZ = (z >> tileShift) << tileShift;
                blockEndX = blockStartX + tileSize;
                blockEndZ = blockStartZ + tileSize;
                seed = currentSeed;
                data = LocalTerrainProvider.getInstance().fetchHeightmap(blockStartZ, blockStartX, blockEndZ, blockEndX);
            }
            return data;
        }

        /** Returns the terrain surface height in Minecraft Y for the given block column, or {@code fallbackY}. */
        int surfaceHeight(int x, int z, int fallbackY) {
            HeightmapData tile = tile(x, z);
            if (tile == null || tile.heightmap == null) {
                return fallbackY;
            }
            int localX = Math.max(0, Math.min(tile.width - 1, x - blockStartX));
            int localZ = Math.max(0, Math.min(tile.height - 1, z - blockStartZ));
            return HeightConverter.convertToMinecraftHeight(tile.heightmap[localZ][localX]);
        }
    }

    private static final class Sampler implements DensitySampler {
        @Override
        public float sampleValue(SamplerContext context, int x, int y, int z) {
            return TileCache.get().surfaceHeight(x, z, 0) - y;
        }

        @Override
        public void sampleVolume(SamplerContext context, DensityBuffer buffer, DensityVolume volume) {
            DensitySampler.sampleVolumeNaive(context, buffer, volume, this);
        }
    }
}
