package app.bin0culars.patches.reddit.layout.navbareditor

import app.bin0culars.patches.reddit.layout.glassnav.BottomNavButtonFingerprint
import app.bin0culars.patches.reddit.layout.glassnav.fillBridge
import app.bin0culars.patches.reddit.layout.glassnav.findMutableStateFactory
import app.bin0culars.patches.reddit.layout.glassnav.toSmali
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.string

private object ScreenAttachFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/screen/BaseScreen;",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(string("onAttach")),
)

private object ScreenDetachFingerprint : Fingerprint(
    definingClass = "Lcom/reddit/screen/BaseScreen;",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(string("onDetach")),
)

private object BottomNavButtonWrapperFingerprint : Fingerprint(
    isStatic = true,
    returnType = "V",
    custom = { method, classDef ->
        val p = method.parameterTypes
        classDef.type == BottomNavButtonFingerprint.classDef.type &&
            p.size == 14 &&
            p[1].toString() == "Lkotlin/jvm/functions/Function0;" &&
            p[2].toString() == "Ljava/lang/String;" &&
            p[3].toString() == "Z" &&
            p[12].toString() == "I" &&
            p[13].toString() == "I"
    },
)

internal fun hookShortcutHighlight() {
    val stateFactoryRef = findMutableStateFactory()
        ?: throw PatchException("Could not find Compose mutableStateOf factory")
    fillBridge(
        "createHighlightState",
        """
            invoke-static { p0 }, ${stateFactoryRef.toSmali()}
            move-result-object p0
            return-object p0
        """,
        extensionClass = EXTENSION_SHORTCUTS_CLASS,
    )

    ScreenAttachFingerprint.method.addInstructions(
        0,
        "invoke-static { p0 }, $EXTENSION_SHORTCUTS_CLASS->onScreenAttached(Ljava/lang/Object;)V",
    )
    ScreenDetachFingerprint.method.addInstructions(
        0,
        "invoke-static { p0 }, $EXTENSION_SHORTCUTS_CLASS->onScreenDetached(Ljava/lang/Object;)V",
    )

    val wrapperMatches = BottomNavButtonWrapperFingerprint.matchAll(BottomNavButtonFingerprint.classDef)
    if (wrapperMatches.size != 1) {
        throw PatchException(
            "Expected 1 bottom nav button wrapper method, found ${wrapperMatches.size}",
        )
    }
    wrapperMatches.single().method.addInstructions(
        0,
        """
            move-object/from16 v0, p2
            move/from16 v1, p3
            invoke-static { v0, v1 }, $EXTENSION_SHORTCUTS_CLASS->isTabSelected(Ljava/lang/String;Z)Z
            move-result v1
            move/from16 p3, v1
        """.trimIndent(),
    )
}
