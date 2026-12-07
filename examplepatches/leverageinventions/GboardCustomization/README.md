# Gboard-morphe

Minimal standalone [Morphe](https://morphe.software/) add-on patch that overrides the hardcoded ARGB color palette in GboardWu's **Snippets & Scripts** floating panel (`GboardTopRowFloatingPanelRuntime$Palette`).

Designed to run alongside [`jasonwu1994/Gboard-patches`](https://github.com/jasonwu1994/Gboard-patches) without forking or duplicating its extension bundle.

## How It Works

During Morphe's `finalize` phase—after all patches and extensions are merged—this patch locates `Palette.from(Context)` and replaces only the ARGB color constants that differ from the defaults. Any color left unchanged is skipped automatically.

## Customizing Colors

1. Open `patches/src/main/kotlin/com/custom/gboard/SnippetsPanelThemePatch.kt`.
2. Edit the hex values (`0xAARRGGBB`) inside `PanelColors` for **Dark Mode** and/or **Light Mode**.
3. Bump `version=` in `gradle.properties` (for example, `1.0.0` → `1.0.1`) so Morphe Manager detects the new build.
4. Commit to `main`. GitHub Actions will automatically compile the `.mpp`, publish a GitHub Release, and update `patches-bundle.json`.

## Adding to Morphe Manager

1. Open **Morphe Manager → Settings → Sources**.
2. Add this repository's raw `patches-bundle.json` URL alongside `jasonwu1994/Gboard-patches`:
   `https://raw.githubusercontent.com/leverageinventions/Gboard-morphe/main/patches-bundle.json`
3. When patching Gboard, keep all of Jason's patches selected (including **Snippets & Scripts**) and enable **Snippets & Scripts Panel Custom Colors**.

## License

GPLv3
