package app.bin0culars.patches.reddit.layout.navbareditor

import app.bin0culars.patches.reddit.layout.glassnav.fillBridge
import app.bin0culars.patches.reddit.layout.glassnav.toSmali
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.Match
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method

internal const val EXTENSION_SHORTCUTS_CLASS =
    "Lapp/bin0culars/extension/reddit/NavigationShortcuts;"

private const val EXTENSION_SHORTCUT_TAB_FACTORY_INTERFACE =
    "Lapp/bin0culars/extension/reddit/NavigationBarEditorPatch\$ShortcutTabFactoryInterface;"

private const val COMPOSABLE_LAMBDA_TYPE =
    "Landroidx/compose/runtime/internal/a;"

private fun findComposableLambdaCtor(): Method? =
    classDefByOrNull(COMPOSABLE_LAMBDA_TYPE)?.methods?.firstOrNull { method ->
        method.name == "<init>" &&
            method.parameterTypes.size == 3 &&
            method.parameterTypes[0].toString() == "I" &&
            method.parameterTypes[1].toString() == "Z" &&
            method.parameterTypes[2].toString().startsWith("L")
    }

private fun hookIconRegistry(iconRegistryMatch: Match) {
    val method = iconRegistryMatch.method
    val insertIndex = iconRegistryMatch.instructionMatches.last().index + 1
    val nextInstruction = method.instructions.getOrNull(insertIndex)
        ?: throw PatchException("Missing instruction after icon registry map call")
    val isMoveResult = nextInstruction.opcode in setOf(
        Opcode.MOVE_RESULT,
        Opcode.MOVE_RESULT_WIDE,
        Opcode.MOVE_RESULT_OBJECT,
    )
    val hasLabels = method.implementation?.instructions?.getOrNull(insertIndex)?.location?.labels?.isNotEmpty() == true
    if (isMoveResult || hasLabels) {
        throw PatchException("Unexpected instruction after icon registry map call: ${nextInstruction.opcode}")
    }

    val hookSmali = """
        move-result-object v0
        invoke-static { v0 }, $EXTENSION_SHORTCUTS_CLASS->setIconRegistry(Ljava/util/Map;)V
    """.trimIndent()
    method.addInstructions(insertIndex, hookSmali)
}

private fun fillShortcutBridges(
    iconRegistryClassType: String,
    drawIconMatch: Match,
    composableLambdaCtor: Method,
) {
    val drawIconMethod = drawIconMatch.originalMethod
    val drawIconParams = drawIconMethod.parameterTypes
    val blockParamType = composableLambdaCtor.parameterTypes[2].toString()

    fillBridge(
        "drawIconBridge",
        """
            check-cast p0, ${drawIconParams[0]}
            check-cast p2, ${drawIconParams[2]}
            check-cast p6, ${drawIconParams[5]}
            invoke-static/range { p0 .. p8 }, ${drawIconMethod.toSmali()}
            return-void
        """,
        extensionClass = EXTENSION_SHORTCUTS_CLASS,
    )
    fillBridge(
        "newComposableBridge",
        """
            new-instance p3, $COMPOSABLE_LAMBDA_TYPE
            check-cast p2, $blockParamType
            invoke-direct { p3, p0, p1, p2 }, ${composableLambdaCtor.toSmali()}
            return-object p3
        """,
        extensionClass = EXTENSION_SHORTCUTS_CLASS,
    )
    val iconRegistryClassName = iconRegistryClassType
        .removeSurrounding("L", ";")
        .replace('/', '.')
    fillBridge(
        "getIconRegistryClassName",
        """
            const-string p0, "$iconRegistryClassName"
            return-object p0
        """,
        extensionClass = EXTENSION_SHORTCUTS_CLASS,
    )
}

internal fun applyShortcutTabsIfSupported(
    tabModelClass: MutableClass,
    tabModelCtor: Method,
): Boolean {
    val iconRegistryMatch = IconRegistryFingerprint.matchOrNull()
    val drawIconMatch = DrawIconFingerprint.matchOrNull()
    val composableLambdaCtor = findComposableLambdaCtor()
    if (iconRegistryMatch == null || drawIconMatch == null || composableLambdaCtor == null) {
        return false
    }

    hookIconRegistry(iconRegistryMatch)
    fillShortcutBridges(iconRegistryMatch.classDef.type, drawIconMatch, composableLambdaCtor)

    tabModelClass.addNewTabMethod(
        interfaceType = EXTENSION_SHORTCUT_TAB_FACTORY_INTERFACE,
        methodName = "bin0_newShortcutTab",
        extraParamTypes = listOf("Ljava/lang/Object;"),
        registerCount = 11,
        iconSetupSmali = """
            move-object v4, p3
            check-cast v4, $COMPOSABLE_LAMBDA_TYPE
        """,
        constructor = tabModelCtor,
    )

    Fingerprint(
        definingClass = EXTENSION_SHORTCUTS_CLASS,
        name = "isSupported",
    ).method.addInstructions(
        0,
        """
            const/4 v0, 0x1
            return v0
        """,
    )
    return true
}
