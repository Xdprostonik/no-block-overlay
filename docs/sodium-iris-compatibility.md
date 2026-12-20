# Sodium and Iris compatibility audit

## Result

No runtime-code change is included. The repository's mixins target vanilla rendering methods, while the inspected Sodium and Iris sources show alternate render paths and hooks whose runtime interaction with this mod cannot be established from source inspection alone. Adding a compatibility branch without testing the combined runtime would be speculative.

No Sodium or Iris dependency was added, and no existing setting, key binding, configuration behavior, fog/brightness behavior, or gameplay logic was changed.

## Files reviewed

Local project files:

- `src\main\java\com\example\noblockoverlay\NoBlockOverlayClient.java`
- `src\main\java\com\example\noblockoverlay\config\OverlayConfig.java`
- `src\main\java\com\example\noblockoverlay\EffectState.java`
- `src\main\java\com\example\noblockoverlay\mixin\InGameOverlayRendererMixin.java`
- `src\main\java\com\example\noblockoverlay\mixin\InGameHudMixin.java`
- `src\main\java\com\example\noblockoverlay\mixin\BackgroundRendererMixin.java`
- `src\main\java\com\example\noblockoverlay\mixin\LightmapTextureManagerMixin.java`
- `src\main\java\com\example\noblockoverlay\mixin\GameRendererMixin.java`
- `src\main\java\com\example\noblockoverlay\mixin\WorldRendererMixin.java`
- `src\main\resources\no-block-overlay.mixins.json`
- `build.gradle`
- `gradle.properties`
- `src\main\resources\fabric.mod.json`

Upstream source references reviewed:

- Sodium `mc1.21.4-0.6.13`: [LevelRendererMixin](https://github.com/CaffeineMC/sodium/blob/mc1.21.4-0.6.13/common/src/main/java/net/caffeinemc/mods/sodium/mixin/core/render/world/LevelRendererMixin.java), [FogRendererMixin](https://github.com/CaffeineMC/sodium/blob/mc1.21.4-0.6.13/common/src/main/java/net/caffeinemc/mods/sodium/mixin/features/render/world/sky/FogRendererMixin.java), [GuiMixin](https://github.com/CaffeineMC/sodium/blob/mc1.21.4-0.6.13/common/src/main/java/net/caffeinemc/mods/sodium/mixin/features/options/overlays/GuiMixin.java), [mixin configuration](https://github.com/CaffeineMC/sodium/blob/mc1.21.4-0.6.13/common/src/main/resources/sodium-common.mixins.json).
- Iris branch `1.21.4`, source revision `661baeb68bc2ff280f34ae643fca3b9916e1ed8b`: [MixinFogRenderer](https://github.com/IrisShaders/Iris/blob/661baeb68bc2ff280f34ae643fca3b9916e1ed8b/common/src/main/java/net/irisshaders/iris/mixin/MixinFogRenderer.java), [MixinLightTexture](https://github.com/IrisShaders/Iris/blob/661baeb68bc2ff280f34ae643fca3b9916e1ed8b/common/src/main/java/net/irisshaders/iris/mixin/MixinLightTexture.java), [MixinGameRenderer](https://github.com/IrisShaders/Iris/blob/661baeb68bc2ff280f34ae643fca3b9916e1ed8b/common/src/main/java/net/irisshaders/iris/mixin/MixinGameRenderer.java), [MixinScreenEffectRenderer](https://github.com/IrisShaders/Iris/blob/661baeb68bc2ff280f34ae643fca3b9916e1ed8b/common/src/main/java/net/irisshaders/iris/mixin/MixinScreenEffectRenderer.java), [MixinGui](https://github.com/IrisShaders/Iris/blob/661baeb68bc2ff280f34ae643fca3b9916e1ed8b/common/src/main/java/net/irisshaders/iris/mixin/gui/MixinGui.java), [MixinLevelRenderer](https://github.com/IrisShaders/Iris/blob/661baeb68bc2ff280f34ae643fca3b9916e1ed8b/common/src/main/java/net/irisshaders/iris/mixin/MixinLevelRenderer.java), [MixinLevelRenderer_SkipRendering](https://github.com/IrisShaders/Iris/blob/661baeb68bc2ff280f34ae643fca3b9916e1ed8b/common/src/main/java/net/irisshaders/iris/mixin/MixinLevelRenderer_SkipRendering.java), [mixin configuration](https://github.com/IrisShaders/Iris/blob/661baeb68bc2ff280f34ae643fca3b9916e1ed8b/common/src/main/resources/mixins.iris.json).

The Iris references are source-code evidence, not proof that every released Iris build or shader pack has the same behavior.

## Effect matrix

| Effect | Vanilla | Sodium | Iris without shaders | Iris with shaders | Status | Reason |
|---|---|---|---|---|---|---|
| In-wall and underwater overlays | This mod cancels the vanilla wall and underwater overlay methods when its cached state matches. | The inspected Sodium mixins do not replace these overlay methods; Sodium's GUI mixin changes the vignette option only. | Iris injects into the water-overlay method and may cancel it according to the active pipeline. No corresponding wall-overlay hook was found in the inspected source. | The water overlay remains pipeline-controlled; other overlays and shader-pack behavior are not guaranteed. | Source reviewed; runtime unverified. | Matching methods and mixin order were not tested in a combined game instance. |
| Powder-snow and portal overlays | This mod cancels the matching vanilla HUD overlay methods. | No matching replacement was found in the inspected Sodium overlay mixin. | No matching powder-snow or portal-overlay change was found in the inspected Iris GUI sources. | Shader-pack/post-processing behavior is not guaranteed; vanilla HUD behavior was not runtime-checked. | Source reviewed; runtime unverified. | Upstream source inspection is not an integration test. |
| Submerged and ambient fog | This mod redirects vanilla fog-color/submersion reads and fog construction; blindness/darkness checks remain in its code. | Sodium redirects fog-color sampling, but the inspected mixin does not overwrite the fog setup method. | Iris captures fog color/density at fog setup; the inspected injection does not cancel that method. | Iris shader pipelines may provide their own fog, so visual parity cannot be promised. | Source reviewed; runtime unverified. | Redirects to different call sites appear distinct in source, but transformed bytecode and mixin order were not tested. |
| Maximum lightmap brightness | This mod redirects one vanilla brightness maximum, except while Darkness is active. | No corresponding lightmap update mixin was found in the inspected Sodium configuration/source. | Iris captures darkness-light values in its light-texture mixin; it does not replace the inspected vanilla lightmap update in that source. | Shader lighting may change independently of the vanilla lightmap. | Source reviewed; runtime unverified. | Shader-pack output and combined mixin application were not tested. |
| Portal distortion | This mod redirects a vanilla interpolation call in the world-render path and preserves nausea. | The inspected Sodium GameRenderer hook is for console/debug behavior, not this interpolation call. | The inspected Iris GameRenderer hooks cover frame/level rendering, not this portal interpolation call. | Shader post-processing may affect the final image independently. | Source reviewed; runtime unverified. | No matching replacement was found in the inspected source; no runtime check was performed. |
| Opaque-camera chunk culling | This mod changes the spectator argument at the head of vanilla terrain setup while inside a vision-blocking block. | Sodium overwrites vanilla terrain setup and chunk-layer rendering, forwarding terrain setup to its own renderer. Whether this mod's argument modification reaches that path depends on the combined transformed method and mixin order. | Iris wraps vanilla terrain setup conditionally and changes renderer state through its pipeline. | Iris may disable frustum/occlusion culling or skip terrain rendering depending on the active pipeline. | Known interaction risk; no safe change confirmed. | This is the clearest point where vanilla and alternate renderer paths differ; validating the combined runtime is required before changing behavior. |

## Testing performed

- The user's prerequisite is recorded as manually checked: steps 1 and 2 work in-game; ordinary overlays/fog are disabled and Blindness/Darkness remain. This is user-provided evidence, not a test repeated in this audit.
- No Sodium/Iris game instance was launched. No combinations of the mod with Sodium or Iris were tested in-game.
- No `src\test` sources were present. Gradle reported `compileTestJava NO-SOURCE` and `test NO-SOURCE`.
- `gradlew.bat clean build`: `BUILD SUCCESSFUL` (8 actionable tasks).
- `git diff --cached --check` and `git diff --check`: clean after adding this report.
- `gradlew.bat clean build` printed four non-fatal `Failed to find mixin mappings ... test.tiny` notices for `compileTestJava`, then completed successfully.
- `runClient` was not launched. «Сборка и запуск не проверялись» applies to launching the game and testing the mod stack; the separate Gradle build above did run successfully.

## Unverified API and runtime details

- Whether Sodium's overwritten terrain setup retains and receives this mod's `WorldRenderer.setupTerrain` argument injection after all mixins are applied.
- Mixin application order, remapping, and exact target resolution for this mod together with Sodium 0.6.13 and Iris builds for Minecraft 1.21.4.
- Iris pipeline decisions for underwater overlays and shader-pack-specific fog, lighting, and post-processing.
- Visual behavior for any individual shader pack or Sodium/Iris release combination.

The mod does not call Sodium or Iris APIs. No undocumented API, reflection, MixinExtras, `@Overwrite`, or `require = 0` compatibility workaround was introduced.

## Manual compatibility checklist

- [ ] Launch the mod alone and verify startup, world load, and the existing toggle/config behavior.
- [ ] Repeat with Sodium only; verify startup, entering/leaving solid blocks, chunk edges, water, lava, powder snow, and portals.
- [ ] Repeat with Iris and no shader pack, first alone and then with Sodium; inspect startup logs for Mixin application errors and repeat the same visual cases.
- [ ] Repeat with Iris and a shader pack, with and without Sodium; check for crashes during startup, world load, dimension changes, and shader-pack reload. Treat shader fog, lighting, and post-processing as shader-pack-dependent.
- [ ] In each configuration, confirm Blindness, Darkness, nausea, and fire remain visible/behave as before; verify toggling and config persistence.
- [ ] Record exact Minecraft, Fabric Loader, Sodium, Iris, and shader-pack versions with any failure.
