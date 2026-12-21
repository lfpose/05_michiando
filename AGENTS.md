# AGENTS.md — michiando

Native Android app (Kotlin + Jetpack Compose). Built **only in CI**: there is no local Android SDK in the agent sandbox.

## Build & release
- Push to `main` → `.github/workflows/android.yml` runs `./gradlew assembleRelease` and publishes a GitHub release `v0.1.<run>` with the APK.
- If the build fails, the "Report build errors" step emits `::error` annotations with the compiler output (readable via the check-runs API).
- versionCode = GitHub run number. Signing key in `keystore/` (hobby key, intentional) so updates install in place.

## Design
- Source of truth: `design-handoff/DESIGN.md` (tokens, type, borders, shadows, texture) + `design-handoff/references/`.
- Surfaces use `ui/Ink.kt`: `inkSurface` (1.5dp organic ink border + hard offset shadow, never blurred `shadow()`), `tactile` for buttons (press = shift 1dp, shadow collapses), `InkShape` for organic corners, `paperGrain` overlay on the root, `DottedRule` for id-card rows.
- Keep the garden sparse: no extra doodles, paw prints or sparkles.

## Conventions
- UI text in Spanish, strictly lowercase (labels, headings, dates, metadata), playful. Fonts: Courier Prime (`Mono`) for UI, Covered By Your Grace (`Hand`) for titles/names.
- Colors only from `ui/Theme.kt` `Pal` (mirrors DESIGN.md tokens). Paper/cream background, ink black, lime highlight.
- Hand-drawn feel: wobble paths with `art/Sketch.wobble`; never plain straight vector strokes for decorative art.
- Log messages are prefixed with `::` (e.g. `Log.e("michiando", "::capture failed", e)`).
- Local-first: `data/CatRepository` stores `cats.json` + files in `filesDir`. No network except map tiles.

## Map of the code
- `art/Poses.kt` — cat silhouettes (SVG paths in a 200×200 box) used as viewfinder, sticker mask and sprite shape.
- `art/StickerArt.kt` — cut-out + riso halftone sticker rendering.
- `art/GardenArt.kt` — procedural garden backdrop (the 2d "riso"/"foto" garden looks).
- `garden3d/GardenScene.kt` — the default 3d garden: Filament (1.75.x, pinned: 1.76+ needs compileSdk 37) renders `assets/garden/garden.glb` + one rigged `cat.glb` per cat, walks/sits/sleeps/eats them. `ui/screens/Garden3D.kt` hosts it (TextureView, transparent over the paper) and draws names/bubbles in Compose. Falls back to the 2d garden if the engine fails.
- `art/FurPalette.kt` — reads 3 fur tones from the cat's masked photo (k-means) and recolours the template cat texture.
- `tools/garden/` — bun script that builds `assets/garden/*` from CC0 sources (Kenney, Vuena). Re-run it after changing the layout.
- `ui/screens/` — Garden, Album, Map, Camera, Catch (result), Cat (profile), Photos (viewer), Scan (extra shots).

## Capture flow
1. Camera: pick a silhouette (chip row at the TOP, away from the shutter, to avoid mis-taps), drag it onto the cat, pinch = camera zoom (the silhouette keeps its size; on gallery photos pinch sizes the silhouette instead). One good photo.
2. Catch: name it, "al jardín", or "guardar y sacar más fotos".
3. Scan (optional): plain camera, high-res shots from many angles → `Cat.scans` in `scans/<catId>/`. Kept out of the album; raw material for a future texturing / 3d modelling step. Also reachable from the cat profile ("para el modelo 3d").
