package me.toidicakhia.patches.locket.extra

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import me.toidicakhia.patches.locket.*
import me.toidicakhia.patches.shared.Constants.LOCKET_COMPATIBILITY

private const val EXTRA_MENU_ENTRY = "Lme/toidicakhia/extension/locket/extra/LocketExtraEntry;"

/** Locket's own profile-sheet row composable (`adf.c` in 2.2.3). */
private const val SETTINGS_ROW_METHOD =
    "Ladf;->c(Lecf;IFFLkotlin/jvm/functions/Function1;Ljava/lang/String;" +
        "Ljava/lang/String;JZZLo26;II)V"

/**
 * Adds the Locket Extra entry to the Support section of Locket's profile menu
 * and enables the native Extra dialog.
 *
 * <p>Locket 2.2.3 renders the profile/settings sheet with Jetpack Compose.
 * The Support section lambda (`sx5.invoke`) already emits its five stock rows
 * through `adf.c`; a copy of the last row call is appended after it, with the
 * gear icon and a "Locket Extra" title, using the `LocketExtraEntry` click
 * handler. The Extra row therefore sits after "Report a problem", matching
 * the main-branch placement in the Support section.
 *
 * <p>The row call is emitted directly instead of through a helper so the
 * Compose group start/end bookkeeping stays identical to the stock rows.
 * `i3` is stock `0x3e0` with bit 6 cleared (`0x3a0`), so the explicit title is
 * used instead of the enum's stock string.
 *
 * <p>The `com.locket.locket://x/extras` deep link is still intercepted in
 * `onNewIntent` as a fallback entry point.
 */
@Suppress("unused")
internal val locketExtraMenuPatch = bytecodePatch(
    description = "Adds a Locket Extra row to the Support section of the profile menu with " +
        "the Gold runtime switches, camera capture mode, JPEG quality, a pause control and " +
        "a restart action."
) {
    compatibleWith(LOCKET_COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        // MainActivity.onResume starts with super.onResume(), so install after
        // it. The entry point keeps the activity reference for the menu row
        // and warms up the username lookup.
        LocketMainActivityOnResumeFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static {p0}, $EXTRA_MENU_ENTRY->install(Landroid/app/Activity;)V"
        )

        // Insert before super so the handler can clear the deep-link data and
        // stop Locket's own deep-link handling from also consuming the
        // synthetic com.locket.locket:// URL.
        LocketMainActivityOnNewIntentFingerprint.matchSingle().method.addInstruction(
            0,
            "invoke-static {p0, p1}, $EXTRA_MENU_ENTRY->handleIntent(Landroid/app/Activity;Landroid/content/Intent;)V"
        )

        val supportMethod = LocketProfileSupportSectionFingerprint.matchSingle().method
        val rowCall = supportMethod.instructions.toList().indexOfLast { instruction ->
            instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
                (instruction as? ReferenceInstruction)
                    ?.reference
                    ?.toString() == SETTINGS_ROW_METHOD
        }
        if (rowCall < 0) {
            throw PatchException("Could not find the Support row composable in sx5.invoke.")
        }

        // The stock call is `adf.c(SUPPORT, menu_error, 20.41f, 20.41f, click,
        // null, null, 0, false, false, composer, 0xd86, 0x3e0)`. Keep the
        // composer in v0, switch the icon to the gear, pass the Extra title in
        // str2 (v14), and clear the `str2` default bit in i3.
        supportMethod.addInstructions(
            rowCall + 1,
            """
                sget-object v8, Lecf;->H0:Lecf;
                const v9, 0x7f070185
                const v10, 0x41a347ae
                const v11, 0x41a347ae
                invoke-static {}, $EXTRA_MENU_ENTRY->menuAction()Lkotlin/jvm/functions/Function1;
                move-result-object v12
                const/4 v13, 0x0
                const-string v14, "Locket Extra"
                const-wide/16 v15, 0x0
                const/16 v17, 0x0
                const/16 v18, 0x0
                move-object/from16 v19, v0
                const/16 v20, 0xd86
                const/16 v21, 0x3a0
                invoke-static/range {v8 .. v21}, Ladf;->c(Lecf;IFFLkotlin/jvm/functions/Function1;Ljava/lang/String;Ljava/lang/String;JZZLo26;II)V
            """
        )
    }
}
