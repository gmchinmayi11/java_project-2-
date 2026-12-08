# Optional Asset Overrides

THE SEVENTH WITNESS runs out of the box using procedural 3D geometry,
procedural textures (`ProceduralTextureFactory`), and synthesized OpenAL audio
(`ProceduralSoundGenerator`).

If you wish to replace any procedural surfaces or audio cues with custom files:
- Place textures under `src/main/resources/Textures/`
- Place `.wav` or `.ogg` audio files under `src/main/resources/Audio/`
- Update `ProceduralTextureFactory` or `AudioManager` to load via `assetManager`.
