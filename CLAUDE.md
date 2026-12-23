# Notes for working on this repository

## Checklist for new blocks, entities and models

- **Z-fighting on flat parts.** The vanilla axolotl model has flat, zero-thickness boxes (the tail,
  the fin along the back, the gills and the legs), each with a face on both sides in the same plane.
  Measured on the 26.3 textures: only the **legs** have a picture on both faces, so only they flicker
  when drawn without back-face culling (vanilla draws axolotls with `RenderTypes.entityCutout`, which
  does not cull). The gills, the tail and the back fin have a picture on one face and are clear on the
  other, so with culling (`RenderTypes.entityCutoutCull`, as `StuffedAxolotlModels.renderType` does)
  they would vanish when seen from the clear side, e.g. the gills from behind. So bake axolotl
  models through `FlatFaces.showFrontFromBehind`, which puts the front picture (mirrored) on the clear
  face of flat boxes that are not legs, and draw them culled. (`client/mob/AxolotlPartLayer` instead
  draws the gills and the tail fin without culling.)
- Look for it in the screenshots of the new block's test group: take close-ups from the side and from
  behind, where the tail and fins are seen at an angle, and zoom in on them (flickering, or parts
  missing from one side).
- **Solid blocks need `minecraft:blocks_motion`.** In 26.3 a block counts as solid ground in
  heightmaps (worldgen, rain, portal placement), for suffocation and for fluid flow only through that
  tag. `motion_blocking_tag()` in `tools/generate_resources.py` adds every block with a blockstate
  except stairs, slabs and beds (which vanilla tags cover), the portal and potted axolotls; add new
  non-solid blocks to its exclusions.

## Axolotl Dimension worldgen

- Every colour of head block is ground in one biome and tree in another, so code tells them apart
  by facing: ground from the surface rules faces **south**, tree and palm blocks face **east**
  (`AxolotlDimension.isGround` / `isTreeBlock`, `ground_block_state` / `tree_block_state` in the
  generator). Keep to it in new worldgen, or buildings and portals will treat trees as ground.
- Inside a Java feature, the `*_WG` heightmaps do not see blocks placed earlier in the same feature.

## Tests

Client game tests are split into groups (see the Testing section of the README). While working on a
feature, run only its group: `./gradlew runClientGameTest -Ptests=<group>`.
