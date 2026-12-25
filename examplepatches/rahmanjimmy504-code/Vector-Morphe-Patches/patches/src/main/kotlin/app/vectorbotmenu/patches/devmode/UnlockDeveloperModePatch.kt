package app.vectorbotmenu.patches.devmode

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.vectorbotmenu.patches.shared.Constants.COMPATIBILITY_VECTOR

private const val CHEAT_GATE_JS = "assets/www/cheat-gate.js"

/**
 * Unlocks Vector's full secret developer mode.
 *
 * Every dev feature in the shipped game flows through one gate module,
 * `assets/www/cheat-gate.js`:
 *
 *  - `devBuild()` — true only for `VECTOR_BUILD_TYPE === "dev"` builds or
 *    localhost/private-IP pages without a `VECTOR_BUILD` stamp.
 *  - `cheatsAllowed()` — `devBuild() || serverCheats()` (server-granted
 *    `localStorage["vector.cheats"]`).
 *
 * Everything else is derived from those two:
 *  - `devQuery()` returns the real URL parameters (`?bot`, `?try`, `?edit`,
 *    `?nolocations`, `?remake`, `?pad`, `?debugrec`, ...) instead of an
 *    empty set. The cheat panel's toggles persist through these flags.
 *  - `exposeDebug()` actually publishes the debug globals (`window.scene`
 *    with level/hero/world/bot/..., `window.VECTOR_PROGRESS_POPUP`)
 *    instead of deleting/freezing them.
 *  - `editorDevMode()` becomes available and defaults ON ("Editor
 *    Developer Mode" cheat-panel toggle), `publishFree()` and
 *    `editorEventShown()` work, and `debugFullAllowed()` turns on.
 *  - The cheat system (`cheats.js`): registers the `~` (Backquote) hotkey,
 *    publishes `window.VECTOR_CHEATS`, and the in-game Settings screen
 *    gains its hidden CHEATS button. The panel itself (`cheats-panel.js`,
 *    shipped in the APK) then exposes 40+ developer entries across the
 *    Progress / Run / VFX / Payments / Popups / Push / Debug / Native
 *    sections (e.g. "Bot plays", "All heroes", "All levels on 3 stars",
 *    "Record runs", "Copy logs", payment/push simulators, progress tools).
 *  - Other importers (`clip-debug.js`, `i18n.js`, `web-lobby.js`,
 *    `web-settings.js`, `pulse-boot.js`, `metaserver-client.js`,
 *    `player-profile-sync.js`, `web-locations.js`) open their dev-only
 *    paths the same way.
 *
 * Making `devBuild()` unconditionally true is therefore the whole unlock:
 * `cheatsAllowed()` is defined as `devBuild() || serverCheats()`.
 *
 * Deliberately NOT flipped: `VECTOR_FEATURES.editor` / `.showcase` in
 * `index.html`. The standalone web-editor and showcase apps
 * (`web-editor.js`, `web-showcase.js`) are not included in the production
 * APK at all, and `level.js` top-level-awaits their import when those
 * flags are on — enabling them would break level loading. The three
 * editor-only cheat entries gated on `vn("editor")` stay hidden for the
 * same reason; everything that is shipped is unlocked.
 *
 * The replacement is anchor-checked: the anchor must occur exactly once,
 * otherwise the patch throws instead of half-patching the game.
 */
@Suppress("unused")
val unlockDeveloperModePatch = patch(
    name = "Unlock developer mode (secret cheats)",
    description = "Unlocks Vector's hidden developer mode: the secret cheat panel (Settings → CHEATS, " +
        "`~` key, or the bot menu's developer-mode button) with 40+ dev toggles, the window.scene debug " +
        "object, ?bot/?try/?edit URL flags, Editor Developer Mode (on by default) and the other dev-only " +
        "paths gated behind the cheat gate. Everything stays local to the device.",
    default = true
) {
    compatibleWith(COMPATIBILITY_VECTOR)

    execute {
        // copy=true (the default) extracts the existing file from the APK
        // before we read it. copy=false would return a not-yet-decoded path
        // that does not exist under on-request decoding (Morphe Manager),
        // failing with FileNotFoundException.
        val gateFile = resourceFile(CHEAT_GATE_JS)
        if (!gateFile.exists()) {
            throw PatchException(
                "Vector developer mode patch: $CHEAT_GATE_JS not found in the input APK. " +
                    "Apply this patch to the Vector 3.2.0 .apks bundle (base.apk), not a split APK."
            )
        }
        val source = gateFile.readText()
        val anchor =
            "function a(){return globalThis.VECTOR_BUILD_TYPE===\"dev\"||" +
                "E(globalThis.location?.href??\"\",{built:!!globalThis.VECTOR_BUILD})}"
        val first = source.indexOf(anchor)
        if (first < 0) {
            throw PatchException(
                "Vector developer mode patch: devBuild() anchor not found in cheat-gate.js. " +
                    "This patch is verified against Vector 3.2.0; the game file layout has changed."
            )
        }
        if (source.indexOf(anchor, first + 1) >= 0) {
            throw PatchException(
                "Vector developer mode patch: devBuild() anchor is not unique in cheat-gate.js. " +
                    "This patch is verified against Vector 3.2.0."
            )
        }
        gateFile.writeText(
            source.substring(0, first) + "function a(){return!0}" + source.substring(first + anchor.length)
        )
    }
}
