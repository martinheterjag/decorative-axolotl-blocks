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

## Tests

Client game tests are split into groups (see the Testing section of the README). While working on a
feature, run only its group: `./gradlew runClientGameTest -Ptests=<group>`.
