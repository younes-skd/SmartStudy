Place the realistic human avatar assets here:

Supported layouts:

1. Single-file model
- `realistic_human_avatar.glb`

2. Multi-file glTF model
- `realistic_human_avatar.gltf`
- texture files in the same `avatar/` folder
- optional `.bin` geometry file in the same `avatar/` folder

Recommended model format:
- Binary glTF (`.glb`)
- Rigged human bust or upper body
- Idle animation named `idle`, if available
- Talking animation named `talk` or `speaking`, if available
- Optimized for mobile, ideally under 15 MB
- PBR textures packed into the `.glb`

If your download came with separate textures, it is usually a `.gltf` package rather than a self-contained `.glb`.

The app currently keeps the procedural human avatar as a fallback. This folder is the drop-in location for the real human model that will replace it.
