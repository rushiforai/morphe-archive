package app.template.patches.kimi

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.KIMI_COMPATIBILITY

/**
 * Adds an in-app "Morphe settings" entry on Kimi's own settings screen.
 *
 * Kimi's UI is Compose inside a single activity, driven by her own navigator
 * (`Lka/o;` pushes typed `Lka/l;` destinations — AndroidX `NavController` is not
 * used, and the app's Compose trace strings are stripped by R8), so there is no
 * fragment, settings Activity or string route to anchor on. The verified seams:
 *
 * - **Add:** the hub constructs one row-click handler per row
 *   (`Lt50/b;.<init>(Lka/c0;I)V` on 3.2.6; `Lp50/u1;.<init>(Lka/b0;I)V` on older
 *   builds; the int is the row index). On the settings hub the indices are 0..9;
 *   the drawer that renders on the home screen uses 10, 11, 25, 28 — so a row
 *   index in 0..9 is an exclusive "the settings screen is composed" signal
 *   (verified on device).
 * - **Remove:** every destination transition through Kimi's navigator
 *   (`Lka/o;.a/c/f`, all taking the destination) hides the entry, so leaving the
 *   settings screen — by back or by tapping a row — removes it.
 *
 * The hub's own recomposition re-adds the entry, so it never appears on the
 * home, chat or login screens.
 */
@Suppress("unused")
val kimiSettingsEntryPatch = patch(
    name = "Morphe settings entry",
    description = "Adds a Morphe settings entry on top of Kimi's own settings screen " +
        "(Kimi's UI is Compose with her own navigator, so no native settings seam exists " +
        "to inject into). The entry appears only on the settings screen and opens the " +
        "Morphe settings screen; the launcher long-press shortcut stays available.",
    default = true,
) {
    compatibleWith(KIMI_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // Capture the activity the entry is attached to, and clear any entry
        // left over from a previous process.
        kimiMainActivityOnCreate.method.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, Lapp/template/extension/phaseai/kimi/KimiHooks;->captureActivity(Landroid/app/Activity;)V
            """.trimIndent(),
        )
        // Add: a settings-hub row handler is constructed only while the hub is
        // composed (hub rows are 0..9; the drawer's are 10+).
        kimiHubRowHandler.method.addInstructions(
            0,
            """
            invoke-static {v2}, Lapp/template/extension/phaseai/kimi/KimiHooks;->onHubRow(I)V
            """.trimIndent(),
        )
        // Remove: any destination transition (push, pop, replace) leaves the hub.
        kimiNavPush.method.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, Lapp/template/extension/phaseai/kimi/KimiHooks;->navPush(Ljava/lang/Object;)V
            """.trimIndent(),
        )
        kimiNavPop.method.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, Lapp/template/extension/phaseai/kimi/KimiHooks;->navPop(Ljava/lang/Object;)V
            """.trimIndent(),
        )
        kimiNavReplace.method.addInstructions(
            0,
            """
            invoke-static/range {p0 .. p0}, Lapp/template/extension/phaseai/kimi/KimiHooks;->navReplace(Ljava/lang/Object;)V
            """.trimIndent(),
        )
    }
}