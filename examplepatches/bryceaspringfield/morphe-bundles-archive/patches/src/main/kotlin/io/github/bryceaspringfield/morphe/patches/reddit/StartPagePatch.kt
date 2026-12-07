package io.github.bryceaspringfield.morphe.patches.reddit

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import io.github.bryceaspringfield.morphe.patches.hookReturns
import io.github.bryceaspringfield.morphe.patches.reddit.Constants.COMPATIBILITY_REDDIT
import java.util.logging.Logger

private const val START_PAGE_EXTENSION =
    "Lio/github/bryceaspringfield/morphe/extension/reddit/StartPage;"

private const val MAIN_ACTIVITY = "Lcom/reddit/launch/main/MainActivity;"
private const val SCREEN_DEEPLINKER = "Lcom/reddit/screen/deeplinking/ScreenDeepLinker;"

private val startPageLogger = Logger.getLogger("StartPagePatch")

@Suppress("unused")
val startPagePatch = bytecodePatch(
    name = "Start page",
    description = "Opens a chosen page when Reddit starts: Home (the default, no change), Popular, Latest, or a " +
            "community the user types. Select it together with Morphe Patches' Reddit patches, whose settings " +
            "screen (Settings > Morphe) gets the Start page row.",
    default = true
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    dependsOn(keywordFilterSettingsPatch)

    finalize {
        enableFeature("startPage")
        val candidates = mutableClassDefByOrNull(MAIN_ACTIVITY)?.methods?.filter {
            it.returnType == SCREEN_DEEPLINKER &&
                    it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/content/Intent;") &&
                    it.implementation != null &&
                    it.instructions.any { instruction -> instruction.opcode == Opcode.RETURN_OBJECT }
        }.orEmpty()
        if (candidates.size > 1) startPageLogger.warning("MainActivity has ${candidates.size} deep-link extractors; the start page stays Home")
        val extract = candidates.singleOrNull()
        if (extract == null) {
            startPageLogger.warning("MainActivity's deep-link extractor is missing; the start page stays Home")
            return@finalize
        }
        extract.hookReturns(
            Opcode.RETURN_OBJECT,
            """
                invoke-static { {reg} }, $START_PAGE_EXTENSION->launchDeeplinker(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object {reg}
                check-cast {reg}, $SCREEN_DEEPLINKER
            """
        )
        startPageLogger.info("Start page hooked MainActivity's deep-link extractor")
    }
}
