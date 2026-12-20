package app.bin0culars.patches.reddit.layout.feedcards

import app.bin0culars.patches.reddit.layout.glassnav.fillBridge
import app.bin0culars.patches.reddit.layout.glassnav.toSmali
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private data class ShadowLayerRefs(
    val scopeClass: String,
    val shadow: MethodReference,
    val shape: MethodReference,
    val clip: MethodReference,
)

internal fun hookStackBridges() {
    hookModifierStackBridges()
    hookCoordsBridges()
    hookFloatStateBridges()
    hookLayerScopeBridges()
    hookFeedLayoutBridges()
    hookCardShadowBridges()
    hookScrollBridge()
    hookInteropFilterBridges()
}

private fun hookModifierStackBridges() {
    fillModifierPairBridge("graphicsLayer", GraphicsLayerBlockFingerprint.originalMethod)
    fillModifierPairBridge(
        "onPositioned",
        OnPositionedUserFingerprint.match().instructionMatches[1].methodReference,
    )
}

internal fun fillModifierPairBridge(
    bridgeName: String,
    ref: MethodReference,
    extensionClass: String = EXTENSION_CLASS,
) {
    fillBridge(
        bridgeName,
        """
            check-cast p0, ${ref.parameterTypes[0]}
            check-cast p1, ${ref.parameterTypes[1]}
            invoke-static { p0, p1 }, ${ref.toSmali()}
            move-result-object p0
            return-object p0
        """,
        extensionClass = extensionClass,
    )
}

private fun hookCoordsBridges() {
    val posMatch = PositionInParentFingerprint.match()
    val parentRef = posMatch.instructionMatches[0].methodReference
    fillBridge(
        "parentCoords",
        """
            check-cast p0, ${parentRef.definingClass}
            invoke-interface { p0 }, ${parentRef.toSmali()}
            move-result-object p0
            return-object p0
        """,
        extensionClass = EXTENSION_CLASS,
    )
    val localPosRef = posMatch.instructionMatches[4].methodReference
    fillBridge(
        "localPositionOf",
        """
            check-cast p0, ${localPosRef.definingClass}
            check-cast p1, ${localPosRef.parameterTypes[0]}
            invoke-interface { p0, p1, p2, p3 }, ${localPosRef.toSmali()}
            move-result-wide p0
            return-wide p0
        """,
        extensionClass = EXTENSION_CLASS,
    )
    val coordsType = posMatch.originalMethod.parameterTypes[0].toString()
    val coordsClass = classDefBy(coordsType)
    val attachedRef = coordsClass.methods.single { it.parameterTypes.isEmpty() && it.returnType == "Z" }
    val sizeRef = coordsClass.methods.single { it.parameterTypes.isEmpty() && it.returnType == "J" }
    fillBridge(
        "coordsAttached",
        """
            check-cast p0, $coordsType
            invoke-interface { p0 }, ${attachedRef.toSmali()}
            move-result p0
            return p0
        """,
        extensionClass = EXTENSION_CLASS,
    )
    fillBridge(
        "coordsSize",
        """
            check-cast p0, $coordsType
            invoke-interface { p0 }, ${sizeRef.toSmali()}
            move-result-wide p0
            return-wide p0
        """,
        extensionClass = EXTENSION_CLASS,
    )
}

internal fun hookFloatStateBridges(extensionClass: String = EXTENSION_CLASS) {
    val stateRef = MutableFloatStateFingerprint.originalMethod
    val stateType = stateRef.returnType
    fillBridge(
        "newFloatState",
        """
            invoke-static { p0 }, ${stateRef.toSmali()}
            move-result-object p0
            return-object p0
        """,
        extensionClass = extensionClass,
    )
    fillBridge(
        "stateValue",
        """
            check-cast p0, $stateType
            invoke-interface { p0 }, $stateType->getValue()Ljava/lang/Object;
            move-result-object p0
            return-object p0
        """,
        extensionClass = extensionClass,
    )
    fillBridge(
        "setStateValue",
        """
            check-cast p0, $stateType
            invoke-interface { p0, p1 }, $stateType->setValue(Ljava/lang/Object;)V
            return-void
        """,
        extensionClass = extensionClass,
    )
}

private fun hookLayerScopeBridges() {
    val shadowRefs = findShadowLayerRefs()
    val resetSetters = findLayerResetSetters(shadowRefs.scopeClass)
    fillFloatLayerBridge("layerScaleX", resetSetters[0])
    fillFloatLayerBridge("layerScaleY", resetSetters[1])
    fillFloatLayerBridge("layerAlpha", resetSetters[2])
    fillFloatLayerBridge("layerTranslationY", resetSetters[4])
    fillFloatLayerBridge("layerShadow", shadowRefs.shadow)
    fillBridge(
        "layerShape",
        """
            check-cast p0, ${shadowRefs.shape.definingClass}
            check-cast p1, ${shadowRefs.shape.parameterTypes[0]}
            invoke-virtual { p0, p1 }, ${shadowRefs.shape.toSmali()}
            return-void
        """,
        extensionClass = EXTENSION_CLASS,
    )
    fillBridge(
        "layerClip",
        """
            check-cast p0, ${shadowRefs.clip.definingClass}
            invoke-virtual { p0, p1 }, ${shadowRefs.clip.toSmali()}
            return-void
        """,
        extensionClass = EXTENSION_CLASS,
    )
}

internal fun fillFloatLayerBridge(
    bridgeName: String,
    ref: MethodReference,
    extensionClass: String = EXTENSION_CLASS,
) {
    fillBridge(
        bridgeName,
        """
            check-cast p0, ${ref.definingClass}
            invoke-virtual { p0, p1 }, ${ref.toSmali()}
            return-void
        """,
        extensionClass = extensionClass,
    )
}

private fun findShadowLayerRefs(): ShadowLayerRefs {
    val match = ShadowLayerBlockFingerprint.match()
    val scopeClass = layerScopeType()
    val calls = match.originalMethod.implementation?.instructions?.toList().orEmpty()
        .asSequence()
        .filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { it.definingClass == scopeClass }
        .take(3)
        .toList()
    if (calls.size < 3) {
        throw PatchException("Expected 3 invoke-virtual calls on $scopeClass, found ${calls.size}")
    }
    return ShadowLayerRefs(scopeClass, calls[0], calls[1], calls[2])
}

internal fun findLayerResetSetters(scopeClass: String): List<MethodReference> {
    val match = LayerScopeResetFingerprint.match(classDefBy(scopeClass))
    val setters = match.originalMethod.implementation?.instructions?.toList().orEmpty()
        .asSequence()
        .filter { it.opcode == Opcode.INVOKE_VIRTUAL || it.opcode == Opcode.INVOKE_VIRTUAL_RANGE }
        .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
        .filter { isFloatSetter(it, scopeClass) }
        .take(9)
        .toList()
    if (setters.size < 9) {
        throw PatchException("Expected 9 (F)V setters in $scopeClass reset, found ${setters.size}")
    }
    return setters
}

private fun isFloatSetter(ref: MethodReference, scopeClass: String): Boolean =
    ref.definingClass == scopeClass &&
        ref.returnType == "V" &&
        ref.parameterTypes.size == 1 &&
        ref.parameterTypes[0].toString() == "F"
