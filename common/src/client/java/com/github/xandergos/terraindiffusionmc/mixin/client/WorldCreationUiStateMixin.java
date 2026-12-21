package com.github.xandergos.terraindiffusionmc.mixin.client;

import com.github.xandergos.terraindiffusionmc.client.WorldScaleSettingsScreen;
import net.minecraft.client.gui.screens.worldselection.PresetEditor;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Supplies a preset editor for Terrain Diffusion worlds so the World tab's Customize button is enabled
 * and opens the world scale settings screen.
 *
 * <p>Minecraft 26.x derives the Customize button's state and action from {@link WorldCreationUiState#getPresetEditor()}.
 * The mod's world preset has no vanilla preset editor, so this hook returns one for that preset only.
 */
@Mixin(WorldCreationUiState.class)
public abstract class WorldCreationUiStateMixin {
    private static final ResourceKey<WorldPreset> TERRAIN_DIFFUSION_PRESET_KEY =
            ResourceKey.create(Registries.WORLD_PRESET, Identifier.fromNamespaceAndPath("terrain-diffusion-mc", "terrain_diffusion"));

    @Inject(method = "getPresetEditor", at = @At("HEAD"), cancellable = true)
    private void terrainDiffusionMc$customizeTerrainDiffusion(CallbackInfoReturnable<PresetEditor> cir) {
        WorldCreationUiState self = (WorldCreationUiState) (Object) this;
        WorldCreationUiState.WorldTypeEntry worldType = self.getWorldType();
        if (worldType == null) {
            return;
        }
        Holder<WorldPreset> preset = worldType.preset();
        if (preset == null) {
            return;
        }
        if (preset.unwrapKey().filter(TERRAIN_DIFFUSION_PRESET_KEY::equals).isPresent()) {
            cir.setReturnValue((parent, settings) -> new WorldScaleSettingsScreen(parent));
        }
    }
}
