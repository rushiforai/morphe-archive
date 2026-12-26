package app.noam.patches.geocaching.search

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.noam.patches.geocaching.misc.extension.extensionHookPatch
import app.noam.patches.geocaching.shared.Constants
import com.android.tools.smali.dexlib2.Opcode

/** GeocacheApi.search (/mobile/v2/map/search), which caps the results for Basic members. */
internal object GeocacheSearchFingerprint : Fingerprint(
    definingClass = "Lcom/groundspeak/geocaching/intro/network/api/geocaches/b;",
    name = "k",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljs4;", "Lkotlin/coroutines/jvm/internal/ContinuationImpl;"),
)

internal val searchReplacePatch = bytecodePatch(
    name = "Map search from geocaching.com",
    description = "Map caches come from geocaching.com's search the way c:geo gets them, without the app's cap " +
        "and with every map filter applied.",
) {
    compatibleWith(Constants.COMPATIBILITY)

    dependsOn(extensionHookPatch)

    execute {
        // Suspend function: p1 = search params, p2 = continuation, resumed by the extension off-thread.
        // The Events screen's search (and its resume, with null params) stays the app's own.
        GeocacheSearchFingerprint.method.apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p1 .. p1 }, ${Constants.GC_LIVE_SEARCH}->isMapSearch(Ljava/lang/Object;)Z
                    move-result v0
                    if-eqz v0, :noam_app_search
                    invoke-static/range { p1 .. p2 }, ${Constants.GC_LIVE_SEARCH}->searchAsync(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
                    move-result-object v0
                    return-object v0
                """,
                ExternalLabel("noam_app_search", getInstruction(0)),
            )
        }

        // "geocaching.com sign-in" in the map menu: the search needs the website session. Added right
        // after the map menu is inflated (onCreateMenu, which ends with the inflate), and shown again
        // at each return of onPrepareMenu, which hides every item it doesn't know.
        val mapMenu = mutableClassDefBy("Lcom/groundspeak/geocaching/intro/mainmap/map/m;").methods
        mapMenu.first { it.name == "d" && it.parameters.size == 2 }.apply {
            addInstruction(implementation!!.instructions.size - 1,
                "invoke-static/range { p1 .. p1 }, ${Constants.GC_LIVE_SESSION}->addMenu(Landroid/view/Menu;)V")
        }
        mapMenu.first { it.name == "b" && it.parameters.size == 1 }.apply {
            val returns = implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
            require(returns.isNotEmpty()) { "Map menu preparation not found" }
            returns.reversed().forEach { addInstruction(it, "invoke-static { }, ${Constants.GC_LIVE_SESSION}->showMenu()V") }
        }
    }
}
