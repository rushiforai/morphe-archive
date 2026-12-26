package app.godusopp.patches.websankul.screenshots

import app.godusopp.patches.websankul.shared.Constants
import app.godusopp.patches.websankul.shared.FLAG_SECURE
import app.godusopp.patches.websankul.shared.collectAppxClassTypes
import app.godusopp.patches.websankul.shared.patchMethodInClass
import app.godusopp.patches.websankul.shared.returnBooleanEarly
import app.godusopp.patches.websankul.shared.returnVoidEarly
import app.godusopp.patches.websankul.shared.stripFlagSecureWindowCalls
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val DEV_CONSTANTS = "Lcom/appx/core/constant/DeveloperConstants;"
private const val APPX_APP = "Lcom/appx/core/Appx;"
private const val SPLASH_ACTIVITY = "Lcom/appx/core/activity/SplashActivity;"
private const val MAIN_ACTIVITY = "Lcom/appx/core/activity/MainActivity;"
private const val CUSTOM_APP_COMPAT = "Lcom/appx/core/activity/CustomAppCompatActivity;"
private const val SECURITY_UTILS = "Lcom/appx/core/utils/SecurityUtils;"
private const val BASE_PDF_ACTIVITY = "Lcom/appx/core/activity/BasePdfFileRendererActivity;"

/**
 * Enables screenshots, screen recording, and external display mirroring cleanly on WebSankul
 * without triggering MainActivity.isScreenshotEnabled() NullPointerException or playback blocks.
 */
@Suppress("unused")
val allowScreenshotsAndRecordingPatch = patch(
    name = "Allow screenshots and recording",
    description = "Allows screenshots, screen recording, downloaded PDF capture, and external display " +
        "mirroring while preventing AppX anti-tamper crashes and playback blocks.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_WEBSANKUL)

    execute {
        // 1. Force DISABLE_SCREENSHOT and VIDEO_PLAYERS_SCREEN_RECORD to false in SplashActivity.setSecurity().
        patchMethodInClass(SPLASH_ACTIVITY, "setSecurity", emptyList(), "V") { method ->
            method.addInstructions(
                0,
                """
                    const/4 v0, 0x0
                    sput-boolean v0, $DEV_CONSTANTS->DISABLE_SCREENSHOT:Z
                    sput-boolean v0, $DEV_CONSTANTS->VIDEO_PLAYERS_SCREEN_RECORD:Z
                    return-void
                """.trimIndent(),
            )
        }

        // 2. Disable timer/verification helpers that re-enable screenshot restrictions.
        listOf(
            SPLASH_ACTIVITY to "verifyScreenshotAccess",
            SPLASH_ACTIVITY to "removeScreenshotAccess",
            APPX_APP to "removeAccess",
            APPX_APP to "startTimer",
        ).forEach { (cls, name) ->
            patchMethodInClass(cls, name, emptyList(), "V") { it.returnVoidEarly() }
        }

        // 3. Bypass SecurityUtils.isContentScreenshotEnabled(Activity) and PDF download restriction.
        patchMethodInClass(
            SECURITY_UTILS,
            "isContentScreenshotEnabled",
            listOf("Landroid/app/Activity;"),
            "Z",
        ) { it.returnBooleanEarly(false) }

        patchMethodInClass(
            BASE_PDF_ACTIVITY,
            "canScreenshotDownloadedPdf",
            emptyList(),
            "Z",
        ) { it.returnBooleanEarly(true) }

        // 4. Bypass CustomAppCompatActivity.checkMirroring() so external displays / scrcpy work cleanly.
        patchMethodInClass(CUSTOM_APP_COMPAT, "checkMirroring", emptyList(), "V") {
            it.returnVoidEarly()
        }

        // 5. Across all com.appx / co.nick classes:
        //    - bypass isScreenshotEnabled() checks (void -> return-void, boolean -> return false)
        //    - bypass checkMirroringForCasting()
        //    - strip Window.setFlags/addFlags calls passing FLAG_SECURE (8192)
        val candidateTypes = collectAppxClassTypes { classDef ->
            classDef.methods.any { method ->
                val impl = method.implementation ?: return@any false
                (method.name == "isScreenshotEnabled" && method.parameterTypes.isEmpty()) ||
                    (method.name == "checkMirroringForCasting" && method.parameterTypes.isEmpty()) ||
                    impl.instructions.any { insn ->
                        val mr = (insn as? ReferenceInstruction)?.reference as? MethodReference
                        mr?.definingClass == "Landroid/view/Window;" &&
                            (mr.name == "setFlags" || mr.name == "addFlags")
                    } ||
                    impl.instructions.any { insn ->
                        (insn as? NarrowLiteralInstruction)?.narrowLiteral == FLAG_SECURE
                    }
            }
        }

        candidateTypes.forEach { classType ->
            val mutableClass = mutableClassDefByOrNull(classType) ?: return@forEach
            mutableClass.methods.forEach { method ->
                if (method.implementation == null) return@forEach
                when {
                    method.name == "isScreenshotEnabled" && method.parameterTypes.isEmpty() -> {
                        if (method.returnType == "V") {
                            method.returnVoidEarly()
                        } else if (method.returnType == "Z") {
                            method.returnBooleanEarly(false)
                        }
                    }

                    method.name == "checkMirroringForCasting" &&
                        method.parameterTypes.isEmpty() &&
                        method.returnType == "V" -> {
                        method.returnVoidEarly()
                    }

                    else -> {
                        method.stripFlagSecureWindowCalls()
                    }
                }
            }
        }

        // Also ensure MainActivity.isScreenshotEnabled() is always covered even if missed by scan.
        patchMethodInClass(MAIN_ACTIVITY, "isScreenshotEnabled", emptyList(), "V") {
            it.returnVoidEarly()
        }
    }
}
