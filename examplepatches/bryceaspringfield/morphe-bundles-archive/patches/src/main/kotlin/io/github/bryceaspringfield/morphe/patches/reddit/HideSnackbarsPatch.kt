package io.github.bryceaspringfield.morphe.patches.reddit

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import io.github.bryceaspringfield.morphe.patches.reddit.Constants.COMPATIBILITY_REDDIT
import java.util.logging.Logger

private const val EXTENSION_CLASS = "Lio/github/bryceaspringfield/morphe/extension/reddit/HideKeywordContentPatch;"

private const val TOAST_HOST_STATE = "Ldefpackage/xbm0;"
private const val SCREEN_DISPATCHER = "Ldefpackage/m5s0;"
private const val CROSSPOST_SCREEN = "Lcom/reddit/postsubmit/crosspostnudge/recommendations/CrosspostNudgeRecommendationsScreen;"

private val logger = Logger.getLogger("HideSnackbarsPatch")

@Suppress("unused")
val hideSnackbarsPatch = bytecodePatch(
    name = "Hide popups",
    description = "Adds switches in Settings > Morphe, off until turned on, to hide the bottom snackbars " +
            "(Post hidden, Saved, and the like) and the crosspost suggestion sheet shown after submitting a post.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    dependsOn(keywordFilterSettingsPatch)

    finalize {
        hideSnackbars()
        hideCrosspostSheet()
    }
}

private fun app.morphe.patcher.patch.BytecodePatchContext.hideSnackbars() {
    val targets = mutableListOf<Triple<com.android.tools.smali.dexlib2.iface.ClassDef, String, List<String>>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/") || classDef.type.startsWith("Lio/github/bryceaspringfield/")) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.returnType == "V" && AccessFlags.STATIC.isSet(method.accessFlags) &&
                    method.parameterTypes.map { it.toString() }.contains(TOAST_HOST_STATE)) {
                targets.add(Triple(classDef, method.name, method.parameterTypes.map { it.toString() }))
            }
        }
    }
    var hooked = 0
    targets.forEach { (classDef, name, params) ->
        val method = mutableClassDefBy(classDef).methods.firstOrNull {
            it.name == name && it.parameterTypes.map { t -> t.toString() } == params
        } ?: return@forEach
        val virtualCount = method.implementation?.let { implementation ->
            implementation.registerCount - method.parameterTypes.size
        } ?: 0
        if (virtualCount < 1) {
            logger.warning("Snackbars: ${classDef.type}->${name} has no local register; it stays unhooked")
            return@forEach
        }
        val scratch = method.parameterTypes.size
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static { }, $EXTENSION_CLASS->snackbarsHidden()Z
                move-result v$scratch
                if-eqz v$scratch, :continue
                return-void
            """,
            ExternalLabel("continue", method.getInstruction(0))
        )
        hooked++
        logger.info("Snackbars: hooked ${classDef.type}->${name}(${params.joinToString(", ")})")
    }
    if (hooked == 0) {
        logger.warning("Found no static method taking the toast host state $TOAST_HOST_STATE; the snackbar switch has no effect")
    }
}

private fun app.morphe.patcher.patch.BytecodePatchContext.hideCrosspostSheet() {
    val classDef = classDefByOrNull(SCREEN_DISPATCHER)
    if (classDef == null) {
        logger.warning("The screen dispatcher $SCREEN_DISPATCHER is missing; the crosspost sheet cannot be hidden")
        return
    }
    val method = mutableClassDefBy(classDef).methods.firstOrNull {
        it.name == "L" && it.returnType == "V" && AccessFlags.STATIC.isSet(it.accessFlags) &&
                it.parameterTypes.size == 3 &&
                it.parameterTypes[0].toString() == "Landroid/content/Context;" &&
                it.parameterTypes[1].toString() == "Lcom/reddit/screen/BaseScreen;"
    }
    if (method == null) {
        logger.warning("The screen dispatcher method m5s0.L(Context, BaseScreen, callback) is missing; the crosspost sheet cannot be hidden")
        return
    }
    val virtualCount = method.implementation?.let { implementation ->
        implementation.registerCount - method.parameterTypes.size
    } ?: 0
    if (virtualCount < 1) {
        logger.warning("The screen dispatcher has no local register; the crosspost sheet cannot be hidden")
        return
    }
    val scratch = method.parameterTypes.size
    method.addInstructionsWithLabels(
        0,
        """
            invoke-static { }, $EXTENSION_CLASS->crosspostSuggestionsHidden()Z
            move-result v$scratch
            if-eqz v$scratch, :continue
            instance-of v$scratch, p1, $CROSSPOST_SCREEN
            if-eqz v$scratch, :continue
            return-void
        """,
        ExternalLabel("continue", method.getInstruction(0))
    )
    logger.info("Crosspost sheet: hooked ${classDef.type}->L(Context, BaseScreen, ${method.parameterTypes[2]})")
}
