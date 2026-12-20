package app.bin0culars.patches.reddit.layout.swipeposts

import app.bin0culars.patches.reddit.layout.feedcards.GraphicsLayerBlockFingerprint
import app.bin0culars.patches.reddit.layout.feedcards.ShadowLayerBlockFingerprint
import app.bin0culars.patches.reddit.layout.feedcards.fillFloatLayerBridge
import app.bin0culars.patches.reddit.layout.feedcards.fillModifierPairBridge
import app.bin0culars.patches.reddit.layout.feedcards.fillRequiredHeightBridge
import app.bin0culars.patches.reddit.layout.feedcards.findLayerResetSetters
import app.bin0culars.patches.reddit.layout.feedcards.hookCardShadowBridges
import app.bin0culars.patches.reddit.layout.feedcards.hookFloatStateBridges
import app.bin0culars.patches.reddit.layout.glassnav.toSmali
import app.bin0culars.patches.reddit.layout.quickbuttons.fillBridge
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val DEFAULT_DRAG_STATE_COROUTINE =
    "Landroidx/compose/foundation/gestures/DefaultDraggableState\$drag\$2;"
private const val ORIENTATION_TYPE = "Landroidx/compose/foundation/gestures/Orientation;"

internal fun hookSwipePostsBridges() {
    hookCardShadowBridges(EXTENSION_CLASS)
    hookFloatStateBridges(EXTENSION_CLASS)
    fillModifierPairBridge("graphicsLayer", GraphicsLayerBlockFingerprint.originalMethod, EXTENSION_CLASS)
    fillRequiredHeightBridge(EXTENSION_CLASS)

    val scopeClass = (
        (ShadowLayerBlockFingerprint.instructionMatches[0].instruction as ReferenceInstruction)
            .reference as TypeReference
        ).type
    val resetSetters = findLayerResetSetters(scopeClass)
    fillFloatLayerBridge("layerTranslationX", resetSetters[3], EXTENSION_CLASS)
    fillFloatLayerBridge("layerRotationZ", resetSetters[8], EXTENSION_CLASS)

    hookDragBridges()
}

private fun hookDragBridges() {
    val drag2Class = classDefBy(DEFAULT_DRAG_STATE_COROUTINE)
    val dragStateType = drag2Class.fields.firstOrNull { it.name == "this\$0" }?.type
        ?: throw PatchException("Could not find this\$0 in ${drag2Class.type}")
    fillBridge(
        "newDragState",
        locals = 1,
        """
            new-instance v0, $dragStateType
            check-cast p0, Lkotlin/jvm/functions/Function1;
            invoke-direct { v0, p0 }, $dragStateType-><init>(Lkotlin/jvm/functions/Function1;)V
            return-object v0
        """,
        EXTENSION_CLASS,
    )

    val draggableRef = DraggableModifierFingerprint.originalMethod
    val callbackType = draggableRef.parameterTypes[6].toString()
    fillBridge(
        "dragCallbackType",
        locals = 1,
        """
            const-class v0, $callbackType
            return-object v0
        """,
        EXTENSION_CLASS,
    )

    val param0 = draggableRef.parameterTypes[0].toString()
    val param1 = draggableRef.parameterTypes[1].toString()
    val param7 = draggableRef.parameterTypes[7].toString()
    fillBridge(
        "draggable",
        locals = 10,
        """
            check-cast p0, $param0
            check-cast p1, $param1
            check-cast p2, $callbackType
            check-cast p3, $param7
            move-object v0, p0
            move-object v1, p1
            sget-object v2, $ORIENTATION_TYPE->Horizontal:$ORIENTATION_TYPE
            const/4 v3, 0x1
            const/4 v4, 0x0
            const/4 v5, 0x0
            move-object v6, p2
            move-object v7, p3
            const/4 v8, 0x0
            const/16 v9, 0x9c
            invoke-static/range { v0 .. v9 }, ${draggableRef.toSmali()}
            move-result-object v0
            return-object v0
        """,
        EXTENSION_CLASS,
    )
}
