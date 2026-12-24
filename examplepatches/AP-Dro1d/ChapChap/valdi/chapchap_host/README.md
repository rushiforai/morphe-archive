# ChapChap Valdi host subscreens

Source for the compiled Valdi module injected into Snapchat's own Valdi runtime at patch time.

- `src/HostRoot.tsx` exports `SnapHostRoot` (component path `SnapHostRoot@chapchap_nav_probe/src/HostRoot`).
- It renders a Valdi `scroll`/`view`/`label`/`textfield` page stack (toolbar title, back arrow, sections, toggle/choice rows, search field) from a JSON page model supplied by `fr.josselinonduty.snapchat.ui.ValdiHost`.
- Java supplies the view model as a `HashMap` (`pageJson`, `onEvent`, `onClose`, `onRegisterBack`) using a `ValdiFunction` proxy; JS callbacks return `update:<pageJson>`, `push:<pageJson>`, `pop`, or `close`.
- The module namespace is `chapchap_nav_probe` (Bazel module name) and the packaged asset is `assets/chapchap_nav_probe.valdimodule`; the base64 copy lives in `patches/src/main/kotlin/fr/josselinonduty/snapchat/ValdiHostAssets.kt` and is added to the APK by `ValdiHostPatch.kt`.

## Rebuild in WSL Ubuntu

```bash
export PATH="$HOME/node22/bin:$HOME/.local/bin:$HOME/jdk17/bin:$PATH"
export JAVA_HOME="$HOME/jdk17"
cd ~/projects/chapchap_nav_probe
cp /mnt/d/opencode\ fr\ fr/morphe-patches/valdi/chapchap_host/src/HostRoot.tsx modules/chapchap_nav_probe/src/HostRoot.tsx
bazel build //modules/chapchap_nav_probe:chapchap_nav_probe --noshow_progress
# copy android/release/assets/chapchap_nav_probe.valdimodule to analysis/chapchap_host.valdimodule
# regenerate ValdiHostAssets.kt base64 from it, then run:
./gradlew.bat :patches:buildAndroid --no-daemon --console=plain
```

The host's compiled `valdi_navigation` module does not support the public HEAD `NavigationRoot`/`NavigationView` (blank render), so the stack, back handling and page titles are implemented directly in `HostRoot.tsx` using Valdi primitives; Java registers a JS back callback so hardware back pops pages or closes to Settings while preserving Settings search query/scroll.

## Animated transitions and hosted native panels (dev176-dev178)

- `SnapHostRoot` animates push/pop with Valdi `ElementRef` + `this.animate({ duration: 0.24, curve: AnimationCurve.EaseOut }, ...)`: the page wrapper fades opacity 0 -> 1 and slides `translationX` +/-44 -> 0. When the target page JSON has `reduceMotion: true` (set by Java from `Prefs.REDUCE_MOTION` or system animator scale 0), the stack swaps instantly.
- Deep native ModPanel pages (`action|native_panel|...`) are no longer opened by dismissing the Valdi dialog. `ValdiHost.openEmbeddedPanel` constructs `ModPanel.prepareEmbedded(closeCallback)` and adds its root view above the Valdi root in the same Dialog container with a 220 ms fade/slide-up; hardware Back goes to the embedded panel first, and closing the panel removes only that view so the Valdi page stack/scroll and host Settings query remain intact. If embedding fails it falls back to dismiss -> `ModOverlay.openPanel`.
- Final compiled dev178 asset: 4,623 bytes, SHA-256 `aef0ea92bee78696a9b58860cb6ee2bd2c62636024a723c4a25c927b6d4f50d8`.

## Snap Map right-rail button (dev234)

- `HostRoot.tsx` also exports `SnapRailButton` (component path `SnapRailButton@chapchap_nav_probe/src/HostRoot`), a 40dp circle with a white target/globe view-drawn icon. Props: `onTap: () => void`, optional `active?: boolean` (active switches bg `#5A1138 -> #7A1750` and rings `#FFFFFF -> #FF4DB2`).
- `Hooks.onValdiRootAttach` captures the `MapChrome@map_chrome/src/MapChrome` Valdi runtime; `ValdiHost.createRailButtonView(activity, onTap)` renders the component into a `ValdiRootView` and `ValdiHost.updateRailButtonActive(view, active, onTap)` calls `setViewModelUntyped` to refresh the active state. `SnapMapRail` anchors that view at the top of Snap Map's right rail and keeps the old native button as fallback.
- Final compiled dev234 asset: 5,269 bytes, SHA-256 `063491fe4d9777baa63f7e52eb26d90998fa976c5864d1478bba3adbbe7576d1` (includes `SnapRailButton`; rebuilt in WSL with `bazel build //modules/chapchap_nav_probe:chapchap_nav_probe`).
