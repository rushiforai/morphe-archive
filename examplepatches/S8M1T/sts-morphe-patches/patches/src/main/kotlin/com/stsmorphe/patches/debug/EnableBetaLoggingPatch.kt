package com.stsmorphe.patches.debug

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import com.stsmorphe.patches.shared.Constants
import com.stsmorphe.patches.shared.findMutableMethod

@Suppress("unused")
val enableBetaLoggingPatch = patch(
    name = "Forward BetaLog to Logcat",
    description = "Routes BetaLogging.BetaLog(tag, message) to android.util.Log.d so Java-side diagnostics appear in adb logcat.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY_SLAY_THE_SPIRE)
    category("Debug")

    execute {
        val betaLogMethod = findMutableMethod(
            classDescriptor = "Lcom/humble/SlayTheSpire/BetaLogging;",
            methodName = "BetaLog",
            parameterTypes = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
            returnType = "V",
        )

        betaLogMethod.addInstructions(
            0,
            """
            if-eqz p0, :skip
            if-eqz p1, :skip
            invoke-static {p0, p1}, Landroid/util/Log;->d(Ljava/lang/String;Ljava/lang/String;)I
            :skip
            return-void
            """.trimIndent(),
        )
    }
}
