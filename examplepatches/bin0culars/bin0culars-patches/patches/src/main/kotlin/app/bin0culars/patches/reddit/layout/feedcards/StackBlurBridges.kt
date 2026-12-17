package app.bin0culars.patches.reddit.layout.feedcards

import app.bin0culars.patches.reddit.layout.glassnav.fillBridge
import app.bin0culars.patches.reddit.layout.glassnav.toSmali
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import java.util.logging.Logger

internal fun hookStackBlurBridges() {
    val logger = Logger.getLogger("feedCardsPatch")
    val blurType = BlurEffectToStringFingerprint.originalClassDefOrNull?.type
    if (blurType == null) {
        logger.warning("BlurEffect class not found; stack blur disabled")
        return
    }
    ShadowLayerBlockFingerprint.match()
    val scopeClass = layerScopeType()
    val setter = classDefBy(scopeClass).methods.singleOrNull {
        it.returnType == "V" &&
            it.parameterTypes.size == 1 &&
            it.parameterTypes[0].toString() == blurType
    }
    if (setter == null) {
        logger.warning("RenderEffect setter not found on $scopeClass; stack blur disabled")
        return
    }
    fillBridge(
        "layerRenderEffect",
        """
            check-cast p0, $scopeClass
            check-cast p1, $blurType
            invoke-virtual { p0, p1 }, ${setter.toSmali()}
            return-void
        """,
        extensionClass = EXTENSION_CLASS,
    )
    fillNewBlurEffectBridge(blurType)
}

private fun fillNewBlurEffectBridge(blurType: String) {
    val extClass = mutableClassDefBy(EXTENSION_CLASS)
    val stub = extClass.methods.firstOrNull { it.name == "newBlurEffect" }
        ?: throw PatchException("Could not find bridge stub newBlurEffect in $EXTENSION_CLASS")
    val paramRegisters = stub.parameterTypes.sumOf {
        val type = it.toString()
        if (type == "J" || type == "D") 2 else 1
    }
    val params = stub.parameterTypes.map { ImmutableMethodParameter(it.toString(), null, null) }
    val replacement = ImmutableMethod(
        stub.definingClass,
        stub.name,
        params,
        stub.returnType,
        stub.accessFlags,
        null,
        null,
        MutableMethodImplementation(paramRegisters + 2),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                new-instance v0, $blurType
                const/4 v1, 0x0
                invoke-direct { v0, p0, p1, v1 }, $blurType-><init>(FFI)V
                return-object v0
            """.trimIndent(),
        )
    }
    extClass.methods.remove(stub)
    extClass.methods.add(replacement)
}
