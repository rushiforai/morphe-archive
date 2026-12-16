package dev.syrup.tekelsilen.patches.vodafone.updates

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf

private const val CONFIG = "Lcom/vodafone/selfservis/core/model/general/config/Config;"

/** The parts of Vodafone's remote configuration that tell which app version is required or recommended. */
private val updateRules = listOf("getAndroidUpdate", "getVersionInfo2", "getFixForceUpdate")

@Suppress("unused")
val disableUpdatePromptsPatch =
    patch(
        name = "Disable update prompts",
        description = "Stops the app from asking for or forcing an update. The Play Store can not replace a patched " +
            "app, because it is signed with a different key.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)

        execute {
            // Without rules the app continues as if it is up to date, and does not start a Play Store update.
            val config = mutableClassDefBy(CONFIG)
            updateRules.forEach { getter ->
                val methods = config.methods.filter { it.name == getter }
                if (methods.isEmpty()) throw PatchException("No $getter in $CONFIG")
                methods.forEach {
                    it.addInstructions(
                        0,
                        """
                            const/4 v0, 0x0
                            return-object v0
                        """,
                    )
                }
            }

            // The server can also recommend an update when logging in. This does what "remind me later" does.
            // If it refuses the login altogether, the message is kept because the app can not continue anyway.
            methodOf("Ley/r;", "o").addInstructions(
                0,
                """
                    invoke-interface/range { p3 .. p3 }, Lkotlin/jvm/functions/Function0;->invoke()Ljava/lang/Object;
                    return-void
                """,
            )
        }
    }
