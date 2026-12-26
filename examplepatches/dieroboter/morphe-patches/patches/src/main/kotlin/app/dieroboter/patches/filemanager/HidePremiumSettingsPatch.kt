package app.dieroboter.patches.filemanager

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.dieroboter.patches.shared.Constants.COMPATIBILITY_FILE_MANAGER
import com.android.tools.smali.dexlib2.AccessFlags

private const val SETTINGS_FRAGMENT = "Lax/c7/u1;"
private const val PREFERENCE_SCREEN = "Landroidx/preference/PreferenceScreen;"
private const val PREFERENCE_GROUP = "Landroidx/preference/PreferenceGroup;"
private const val PREFERENCE = "Landroidx/preference/Preference;"

/**
 * Hide premium section in settings (File Manager 3.8.7).
 *
 * The Settings screen is an AndroidX PreferenceFragmentCompat
 * (ax/c7/u1) inflated from res/xml/settings.xml. Its top section is a
 * PreferenceCategory keyed "settings_payment" holding a Preference
 * keyed "payment_screen" that opens the payment activity, plus the
 * Theme (night_mode) preference.
 * The fragment's refresh method y3() runs when the screen is created
 * and again on every resume; it looks both preferences up by key and
 * updates their state and titles from the license verdicts.
 *
 * This patch prepends a short block to y3() that sets
 * the payment row invisible (Preference.setVisible(false), R8-renamed
 * to G0(Z)V on the facade class; its backing field is the one the
 * preference-list flattening reads through isVisible()). Only the row
 * is hidden: the category also holds the Theme (night_mode) preference,
 * so hiding the category would take Theme with it. The Premium header
 * and Theme stay visible. y3()'s own visibility logic only ever hides
 * these or leaves them as they are, so the prepended hide is never
 * undone.
 *
 * The preferences deliberately stay in the hierarchy: y3() itself
 * dereferences both lookups later in its body without null checks, and
 * the fragment's setup attaches the row's click listener the same way,
 * so removing the preferences (from the XML or at runtime) would crash
 * Settings. Hiding is also idempotent - y3() re-runs on resume.
 *
 * Premium itself is unaffected (see the "Unlock premium" patch), and
 * the payment screen remains reachable from the main menu; only the
 * payment row in Settings is hidden. The patch name predates the
 * row-only behavior and is kept as the patch's identity in Manager.
 *
 * Register note: the block runs at index 0, where only the parameter
 * register (p0, the fragment) is live. It uses v0/v1 as scratch; the
 * original prologue rewrites both before reading them (the screen
 * lookup into v0 at its index 0, a const-string into v1 at its
 * index 1). The screen field and the row lookup are null-guarded so a
 * future shape change degrades to "row stays visible" instead of an
 * NPE in Settings; the guards branch to the original first
 * instruction through an ExternalLabel (tail inserted first), since
 * in-text labels in inserted blocks have assembled to wrong targets
 * with this patcher.
 */
@Suppress("unused")
val hidePremiumSettingsPatch = bytecodePatch(
    name = "Hide premium section in settings",
    description = "Hides the Premium entry at the top of the Settings screen by " +
        "setting it invisible whenever the settings screen refreshes. The Premium " +
        "header and the Theme setting under it stay visible, premium stays unlocked, " +
        "and the payment screen remains reachable from the main menu.",
    default = true
) {
    compatibleWith(COMPATIBILITY_FILE_MANAGER)

    execute {
        val refreshMethod = fileManagerMethod(SETTINGS_FRAGMENT, "y3", "", "V")
        // The inserted block addresses p0 in 4-bit register encoding
        // (iget-object v0, p0), so p0 must be the instance register and
        // stay within v0..v15.
        if (AccessFlags.STATIC.isSet(refreshMethod.accessFlags)) {
            throw PatchException(
                "Hide premium anchor failed: y3 is unexpectedly static."
            )
        }
        if ((refreshMethod.implementation?.registerCount ?: 0) > 16) {
            throw PatchException(
                "Hide premium anchor failed: y3 registerCount " +
                    "${refreshMethod.implementation?.registerCount} exceeds " +
                    "4-bit register encoding."
            )
        }
        // p0 is the only parameter; v0/v1 must be true locals.
        if ((refreshMethod.implementation?.registerCount ?: 0) - 1 < 2) {
            throw PatchException(
                "Hide premium anchor failed: y3 lacks 2 scratch registers."
            )
        }
        if (refreshMethod.implementation?.instructions.isNullOrEmpty()) {
            throw PatchException(
                "Hide premium anchor failed: y3 has no instructions."
            )
        }
        val originalFirst = refreshMethod.getInstruction(0)
        // Tail first, then the guarded head branching past it to the
        // original body when either lookup comes back null.
        refreshMethod.addInstructions(
            0,
            """
            const/4 v1, 0x0
            invoke-virtual {v0, v1}, $PREFERENCE->G0(Z)V
            """
        )
        refreshMethod.addInstructionsWithLabels(
            0,
            """
            iget-object v0, p0, $SETTINGS_FRAGMENT->D1:$PREFERENCE_SCREEN
            if-eqz v0, :hide_premium_done
            const-string/jumbo v1, "payment_screen"
            invoke-virtual {v0, v1}, $PREFERENCE_GROUP->M0(Ljava/lang/CharSequence;)$PREFERENCE
            move-result-object v0
            if-eqz v0, :hide_premium_done
            """,
            ExternalLabel("hide_premium_done", originalFirst)
        )
    }
}
