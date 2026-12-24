# Potify Morphe Patches

Adapted [Morphe](https://github.com/MorpheApp) resource branding patch for [Potify](https://github.com/amorish/Potify).

## Supported packages
- `app.potify.dev` (Potify)
- `app.potify.local` (Potify Local test)
- `app.potify.automixlab` (Potify Mix Lab)

## Patches
- **Spotify branding**: Renames Potify to Spotify and replaces default adaptive launcher (`ic_launcher_background`, `ic_launcher_foreground`, `ic_launcher_monochrome`) and splash (`splash_icon`) vector drawables where present.

## Building
Run `.\gradlew.bat build` to output `patches\build\libs\patches-1.1.0.mpp`.
