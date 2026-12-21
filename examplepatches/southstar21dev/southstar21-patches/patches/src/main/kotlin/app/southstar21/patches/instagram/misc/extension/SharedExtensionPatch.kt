package app.southstar21.patches.instagram.misc.extension

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import app.southstar21.patches.instagram.shared.MainActivityConstructorFingerprint
import app.southstar21.patches.instagram.shared.MainActivityWindowFocusFingerprint
import app.southstar21.patches.instagram.shared.SettingsScreenCreateViewFingerprint
import app.southstar21.util.reportedAsHook
import com.android.tools.smali.dexlib2.Opcode

internal const val INSTAGRAM_HOOKS_CLASS = "Lapp/southstar21/extension/instagram/InstagramHooks;"
private const val SETTINGS_ROW_CLASS = "Lapp/southstar21/extension/instagram/menu/SettingsScreenRow;"

/**
 * Bundles the Instagram extension (extensions/instagram) into the app and calls its shared
 * hook, which sets up settings, adds the southstar21 Patches button to the profile page and
 * starts every included patch. Also adds the menu's row to Instagram's Settings and activity
 * screen. Every Instagram patch depends on this.
 */
val sharedExtensionPatch = bytecodePatch {
    extendWith("extensions/instagram.mpe")

    execute {
        MainActivityWindowFocusFingerprint.method.addInstruction(
            0,
            "invoke-static { p0 }, $INSTAGRAM_HOOKS_CLASS->onMainActivityWindowFocusChanged(Landroid/app/Activity;)V",
        )

        // An earlier hook, at the end of the constructor, so patches can change views before
        // the first frame is drawn. The focus hook above stays as the fallback.
        MainActivityConstructorFingerprint.method.apply {
            val returns = instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }
                .map { it.index }
            check(returns.isNotEmpty()) { "InstagramMainActivity.<init> has no return-void" }
            returns.asReversed().forEach { index ->
                addInstruction(
                    index,
                    "invoke-static { p0 }, $INSTAGRAM_HOOKS_CLASS->onMainActivityConstructed(Landroid/app/Activity;)V",
                )
            }
        }

        // The menu's row on Instagram's Settings and activity screen. The fragment is noted when
        // onCreateView starts, and the view it returns goes through the row hook. Both calls only
        // read registers that are already there, so other bundles hooking the same returns still
        // find the method as they expect. Left out if this build's screen isn't found: the profile
        // button still opens the menu.
        SettingsScreenCreateViewFingerprint.methodOrNull.reportedAsHook("Shared extension", "settings row")?.apply {
            hookReturnedObjects(
                "$SETTINGS_ROW_CLASS->withRow(Landroid/view/View;)Landroid/view/View;",
            )
            addInstruction(
                0,
                "invoke-static/range { p0 .. p0 }, $SETTINGS_ROW_CLASS->creating(Ljava/lang/Object;)V",
            )
        }
    }
}
