package app.bin0culars.patches.reddit.layout.feedcards

import app.bin0culars.patches.reddit.layout.glassnav.BottomNavBarFingerprint
import app.bin0culars.patches.reddit.layout.glassnav.LottieDrawFingerprint
import app.bin0culars.patches.reddit.layout.glassnav.fillBridge
import app.bin0culars.patches.reddit.layout.glassnav.findCanvasCall
import app.bin0culars.patches.reddit.layout.glassnav.findDrawBehind
import app.bin0culars.patches.reddit.layout.glassnav.findDrawContext
import app.bin0culars.patches.reddit.layout.glassnav.findLambdaClassType
import app.bin0culars.patches.reddit.layout.glassnav.findNativeField
import app.bin0culars.patches.reddit.layout.glassnav.findScopeRefs
import app.bin0culars.patches.reddit.layout.glassnav.orThrow
import app.bin0culars.patches.reddit.layout.glassnav.toSmali
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.util.registersUsed
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction

internal fun hookCardShadowBridges(extensionClass: String = EXTENSION_CLASS) {
    val bottomNavBarMethod = BottomNavBarFingerprint.method
    val bottomNavIndex = BottomNavBarFingerprint.instructionMatches.first().index

    val (drawBehindIndex, drawBehindRef) = findDrawBehind(bottomNavBarMethod, bottomNavIndex)
    val drawBehindInst = bottomNavBarMethod.instructions[drawBehindIndex]
    val vF = (drawBehindInst as? FiveRegisterInstruction)?.registerD
        ?: drawBehindInst.registersUsed.getOrNull(1)
            .orThrow("Could not find 2nd argument of drawBehind")

    val lambdaType = findLambdaClassType(bottomNavBarMethod, drawBehindIndex, vF)
    val scopeRefs = findScopeRefs(lambdaType)

    fillModifierPairBridge("drawWithContent", drawBehindRef, extensionClass)
    fillBridge(
        "drawScopeSize",
        """
            check-cast p0, ${scopeRefs.drawScopeType}
            invoke-interface { p0 }, ${scopeRefs.sizeRef}
            move-result-wide v0
            return-wide v0
        """,
        extensionClass = extensionClass,
    )
    fillBridge(
        "drawContent",
        """
            check-cast p0, ${scopeRefs.contentDrawScopeType}
            invoke-virtual { p0 }, ${scopeRefs.drawContentRef}
            return-void
        """,
        extensionClass = extensionClass,
    )

    val lottieMethod = LottieDrawFingerprint.method
    val scopeType = lottieMethod.parameterTypes.firstOrNull()?.toString()
        .orThrow("Missing scopeType in LottieDrawFingerprint")
    val (drawContextIdx, drawContextRef) = findDrawContext(lottieMethod, scopeType)
    val canvasCall = findCanvasCall(lottieMethod, drawContextIdx, drawContextRef.returnType)
    val nativeField = findNativeField(lottieMethod)
    val canvasInvokeOp = if (canvasCall.isInterface) "invoke-interface" else "invoke-virtual"
    fillBridge(
        "composeCanvas",
        """
            check-cast p0, $scopeType
            invoke-interface { p0 }, ${drawContextRef.toSmali()}
            move-result-object p0
            $canvasInvokeOp { p0 }, ${canvasCall.ref.toSmali()}
            move-result-object p0
            return-object p0
        """,
        extensionClass = extensionClass,
    )
    fillBridge(
        "nativeCanvas",
        """
            check-cast p0, ${nativeField.definingClass}
            iget-object p0, p0, ${nativeField.toSmali()}
            return-object p0
        """,
        extensionClass = extensionClass,
    )
}
