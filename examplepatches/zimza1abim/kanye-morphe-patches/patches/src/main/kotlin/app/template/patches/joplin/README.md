# Joplin

Three independent patches. Use the original APK, not an already patched installation.
Keep the existing Morphe signing key; do not uninstall Joplin or clear its data on a
signature mismatch.

| Patch | Folder | Needs a prebuilt bundle |
|---|---|---|
| Joplin zero-flash custom font | `fontswap` | No |
| Joplin pink themes | `theme` | Yes |
| Joplin highlight colors | `highlight` | Yes |

`Compatibility.kt` lists the releases of the font patch. Themes support the releases in
`adapters/index.properties`, highlights only the newest of them. The compatibility check has one target for each
(`joplin`, `joplin-features`), so a new Joplin release can get the font before its adapter exists.

## Font

Works on Android code only; Joplin's JavaScript is not changed.

- `NativeFontHooks.kt` finds React Native's typeface method by its Android parameter and return
  types and wraps it. Icon and other unknown families keep their glyphs.
- `shared/TextPaintDefaults.kt` covers text that has no font set, which
  Android 10 and later no longer lets an app redirect globally. `JoplinSystemTypefaces` covers
  native dialogs, menus and `sans-serif` aliases.
- Joplin writes each note page to its own storage and opens it as `file://`. `JoplinFontRequests`
  returns that page with the font style at the top of its head, so nothing flashes, and serves the
  font file. Pages it does not see get the same style from `JoplinFontWebView` once they show.
  KaTeX, MathJax, SVG and icon elements are excluded.
- The settings screen opens from the app icon's long-press menu, from Android's app info screen
  (Additional settings in the app), and from Settings > Appearance when the bundle is patched.
  Joplin publishes five shortcuts itself, the limit before Android 11, so older releases get no
  long-press entry. A change applies after a restart.
- `JoplinThemeFallback`: Joplin stops at startup when the saved theme is not in its bundle. If a
  pink theme was selected and the app is patched again without the themes, the saved choice goes
  back to Joplin's default before Joplin opens its database.

## Themes and highlights

They live in Joplin's JavaScript, so each release needs an adapter: a delta against the APK's own
bundle (`<version>.bdelta`, see `scripts/delta/BundleDelta.java`) chosen by the original bundle's
hash. An unknown bundle is refused, never replaced with another release's JavaScript.

One adapter carries both features, switched off. `JoplinBundlePatch.kt` writes it once, and each
patch turns on its own switch in the bundle (`scripts/joplin/source/morpheFeatures.ts`), so any
combination works with a single file per release.

- **Themes** (`scripts/joplin/pink-themes.cjs`): Blush Pink, Baby Pink, Baby Pink Night and Baby
  Pink OLED, ids 23 to 26. Status bar icons follow the header's brightness.
  `node scripts/joplin/contrast.test.cjs` holds every text and surface pair to WCAG AA; run it
  after changing a color.
- **Highlights** (`scripts/joplin/highlight-transform.cjs`): a marker button in the editor toolbar
  opens a row of six colors, in the Markdown and the rich text editor. A highlight is stored as
  `<span style="color: #0f3d14;">==text==</span>`, the format of a desktop plugin with the same
  colors (`source/morpheHighlightColors.ts`). The text color only marks which highlight it is:
  Joplin keeps it when a note is saved from the rich text editor, while it drops background
  colors. Apps without the patch or plugin show every highlight in their default color.
  The transform also makes the Markdown editor redraw once parsing is finished; on a slow start
  Joplin otherwise keeps showing raw tags, and a selection made then lands inside a tag.

## Add a release

Check out the official tag `android-vVERSION`, run `corepack yarn install --immutable` there, then:

```sh
ANDROID_HOME=/path/to/sdk node scripts/joplin/update-release.cjs VERSION /path/to/source /path/to/original.apk
./gradlew buildAndroid
```

The script checks the APK and the source tag, resets edits of an earlier run, applies its edits
(each needs exactly one match, otherwise it stops), runs the highlight tests, builds the editor
scripts and the Hermes bundle, and registers the adapter beside the previous ones.

## License

The bundle changes follow Joplin's AGPL-3.0-or-later. Corresponding source: the official
`android-v<version>` tags of https://github.com/laurent22/joplin plus `scripts/joplin/`.
