package me.toidicakhia.patches.vtvgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import me.toidicakhia.patches.shared.Constants.VTVGO_COMPATIBILITY

private const val MAIN_ACTIVITY_TYPE = "Lvn/vtv/vtvgo/MainFlutterActivity;"
private const val KEEP_SCREEN_ON_METHOD = "vtvgoKeepScreenOn"

/**
 * Adds FLAG_KEEP_SCREEN_ON while VTVGo is in the foreground so playback is
 * not interrupted by the display timeout. MainFlutterActivity.onResume has a
 * single local register, too few to inline getWindow/addFlags, so a static
 * helper with its own registers is injected and called from onResume.
 */
@Suppress("unused")
val vtvgoKeepScreenAwakePatch = bytecodePatch(
    name = "Keep screen awake",
    description = "Keeps the screen on while VTVGo is open so playback is not interrupted by the display timeout.",
    default = true
) {
    compatibleWith(VTVGO_COMPATIBILITY)

    execute {
        val mainActivityClass = mutableClassDefBy(MAIN_ACTIVITY_TYPE)
        val exists = mainActivityClass.methods.any { m ->
            m.name == KEEP_SCREEN_ON_METHOD &&
                    m.parameterTypes.size == 1 &&
                    m.parameterTypes[0].toString() == "Landroid/app/Activity;" &&
                    m.returnType == "V"
        }
        if (!exists) {
            val helperMethod = ImmutableMethod(
                mainActivityClass.type,
                KEEP_SCREEN_ON_METHOD,
                listOf(ImmutableMethodParameter("Landroid/app/Activity;", null, null)),
                "V",
                AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                null,
                null,
                MutableMethodImplementation(3),
            ).toMutable()

            helperMethod.addInstructions(
                0,
                """
                    invoke-virtual {p0}, Landroid/app/Activity;->getWindow()Landroid/view/Window;
                    move-result-object v0
                    if-eqz v0, :done
                    const/16 v1, 0x80
                    invoke-virtual {v0, v1}, Landroid/view/Window;->addFlags(I)V
                    :done
                    return-void
                """.trimIndent(),
            )
            mainActivityClass.methods.add(helperMethod)
        }

        // Right after the invoke-super at index 0 (same anchor as the
        // video-quality patch), before the picture-in-picture early return.
        MainFlutterActivityOnResumeFingerprint.matchSingle().method.addInstruction(
            1,
            "invoke-static {p0}, $MAIN_ACTIVITY_TYPE->$KEEP_SCREEN_ON_METHOD(Landroid/app/Activity;)V",
        )
    }
}
