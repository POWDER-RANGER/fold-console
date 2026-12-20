# Theming: how to add a skin

A **skin** is every visual choice that can change without touching layout code: colors, type scale,
tile shape and density. Screens never hard-code a color or size; they read the active skin.

## Where things live

| Piece | File |
|---|---|
| Skin data model (`Skin`, `SkinColors`, `TypeScale`, `TileShape`, `Density`) and the registry `Skins.ALL` | `core/src/main/kotlin/dev/powderranger/foldconsole/core/Skin.kt` |
| Readability test every skin must pass | `core/src/test/kotlin/dev/powderranger/foldconsole/core/SkinTest.kt` |
| Compose bridge (`SkinTheme`, `LocalSkin`, shorthand `S.*`) | `app/src/main/kotlin/dev/powderranger/foldconsole/ui/SkinTheme.kt` |

The skin model is plain Kotlin with no Android imports, so a skin can be written and tested on any machine.
The user switches skins with the **Skin** button in the header; the choice is saved on the phone.

## Fields

`Skin(id, name, author, colors, type, shape, density)`

- `id`: short, unique, lowercase (saved in preferences; do not rename after release).
- `name`: shown on the Skin button. `author`: who designed it.
- `colors` (all `0xAARRGGBB` Longs):
  - `background` window; `surface` tiles and panels; `surfaceRaised` buttons and banners; `border` hairlines.
  - `textPrimary` titles and values; `textSecondary` labels and placeholders; `textMono` live readouts.
  - `accent` selected pill and tab underline; `accentContainer` selected pill fill.
  - `warn` Stop buttons, permission prompts, "not installed".
  - `categoryNetwork`, `categoryRadio`, `categoryControl`, `categoryDevice`: tile category labels and timeline markers.
- `type` (`TypeScale`, sp): `titleSp`, `headingSp`, `bodySp`, `labelSp`, `monoSp`, and `monoReadouts`
  (true draws readouts and timeline in monospace).
- `shape` (`TileShape`, dp): `cornerDp` tiles and panels, `borderDp` hairline width, `buttonCornerDp`.
- `density`: `COMFORTABLE` (16dp padding, 14dp gaps) or `COMPACT` (10dp, 8dp). Touch targets stay at least 40dp.

## Rules a skin must meet (enforced by `SkinTest`)

Against `background`, `surface` and `surfaceRaised`:
- `textPrimary`, `textSecondary`, `textMono`, `warn`: contrast at least **4.5:1** (WCAG AA text).
- `accent` and all four category colors: at least **3:1**.
- `textPrimary` on `accentContainer`: at least 4.5:1.

Run `FC_CORE_ONLY=1 ./gradlew :core:test` to check. A skin that fails does not merge.

## Minimal example

Add this to `Skins` in `Skin.kt`, then add it to `ALL`:

```kotlin
val EMBER = Skin(
    id = "ember",
    name = "Ember",
    author = "Your name or handle",
    colors = SkinColors(
        background = 0xFF120C0A,
        surface = 0xFF1C1411,
        surfaceRaised = 0xFF2A1E19,
        border = 0xFF4A362D,
        textPrimary = 0xFFF5ECE6,
        textSecondary = 0xFFC2AFA4,
        textMono = 0xFFE8D9CF,
        accent = 0xFFFF8A4C,
        accentContainer = 0xFF4A2414,
        warn = 0xFFFFB067,
        categoryNetwork = 0xFFFFB067,
        categoryRadio = 0xFF7CC4FF,
        categoryControl = 0xFF9EE6A8,
        categoryDevice = 0xFFD2B6FF,
    ),
    type = TypeScale(titleSp = 24f, monoReadouts = true),
    shape = TileShape(cornerDp = 4f),
    density = Density.COMPACT,
)

val ALL: List<Skin> = listOf(NIGHT, DAYLIGHT, EMBER)
```

(Check the numbers with the test; the example values are a starting point, not a verified palette.)

## Ideas open for design

- More skins: a red-light night skin, an e-ink style grayscale skin, a "terminal" skin.
- New fields worth proposing (open a PR that adds the field, its default, and its use in `S.*`):
  tile elevation or glow, header style, pill shape, custom fonts (bundled under `app/src/main/res/font`).
- Per-category icons for tiles.
