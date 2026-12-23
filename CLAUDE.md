# Notes for working on this repository

## Checklist for new blocks, entities and models

- **Z-fighting on flat parts.** The vanilla axolotl model has flat, zero-thickness boxes (the tail,
  the fin along the back, the gills and the legs). Each has a face on both sides in the same plane,
  with a different texture on each. Drawn without back-face culling, both sides render and flicker.
  Vanilla draws axolotls with `RenderTypes.entityCutout`, which does not cull. Draw axolotl models
  (and any model of our own with flat boxes) with a culling render type such as
  `RenderTypes.entityCutoutCull`, as `StuffedAxolotlModels.renderType` does.
- Look for it in the screenshots of the new block's test group: take a close-up from the side, where
  the tail and fins are seen at an angle, and zoom in on them.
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
