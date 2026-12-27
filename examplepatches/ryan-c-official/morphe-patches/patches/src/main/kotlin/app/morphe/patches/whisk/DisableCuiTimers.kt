/*
 * Google Flow (com.google.android.apps.labs.whisk) - disable CUI (Critical User Journey) timers.
 *
 * The app registers a custom Flutter MethodChannel 'labs.media.whisk/cui' whose handler
 * (R8: Lhpo;) dispatches three methods: startCui, endCui, cancelCui. Each starts/stops
 * a timer tagged with one of 51 CUI tags (GENERATE_T2I, GENERATE_T2V, UPSAMPLE_IMAGE,
 * DOWNLOAD_VIDEO, LOGIN, SIGN_IN_SHEET, GOOGLE_ONE_PURCHASE, etc.) and feeds the timing
 * data into the Primes telemetry pipeline and Google One intervention triggers.
 *
 * ANCHORING
 *
 * The handler is located by shape, not by R8 name: it is the only class whose
 * onMethodCall method references all three of the strings "startCui", "endCui",
 * and "cancelCui" (these are Dart-side method names passed through the platform
 * channel, so they are NOT obfuscated — R8 only renames Java identifiers, not
 * string literals).
 *
 * The patch stubs onMethodCall to immediately call result.success(null) and return.
 * This means every CUI method call from Dart gets a null success response, so:
 *   - no timer is started, stopped, or cancelled
 *   - no timing data reaches the Primes pipeline
 *   - Google One intervention triggers (which fire based on CUI timing) never fire
 *   - the UI continues normally — CUI is purely a background telemetry mechanism
 *
 * The CUI timer service (Llqu;) is not touched; it simply never receives any work.
 */
package app.morphe.patches.whisk

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val COMPATIBLE_PACKAGE = "com.google.android.apps.labs.whisk"

private const val ON_METHOD_CALL = "onMethodCall"
private const val ON_METHOD_CALL_DESC =
    "(Lio/flutter/plugin/common/MethodCall;Lio/flutter/plugin/common/MethodChannel\$Result;)V"

/** The three Dart-side method names that uniquely identify the CUI handler. */
private val CUI_METHOD_NAMES = setOf("startCui", "endCui", "cancelCui")

/**
 * True when this instruction is a const-string referencing one of the CUI method names.
 */
private fun Instruction.isCuiMethodString(): Boolean =
    opcode == Opcode.CONST_STRING &&
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string in CUI_METHOD_NAMES

/**
 * Locates the CUI channel handler by shape: the only class whose onMethodCall
 * references all three CUI method name strings.
 *
 * @return the onMethodCall method.
 */
private fun BytecodePatchContext.cuiHandler(): MutableMethod {
    var foundType: String? = null
    var count = 0

    classDefForEach { classDef: ClassDef ->
        if (count > 1) return@classDefForEach
        classDef.methods.forEach { method ->
            if (count > 1) return@forEach
            if (method.name != ON_METHOD_CALL) return@forEach
            val impl = method.implementation ?: return@forEach
            // Check that all three CUI strings are referenced in this method.
            val strings = impl.instructions
                .filter { it.isCuiMethodString() }
                .map { ((it as ReferenceInstruction).reference as StringReference).string }
                .toSet()
            if (strings == CUI_METHOD_NAMES) {
                foundType = classDef.type
                count++
            }
        }
    }

    check(count == 1) {
        "expected exactly one CUI handler, found $count — unsupported build"
    }
    val type = foundType ?: error("unreachable")
    return mutableClassDefBy(type).methods.first {
        it.name == ON_METHOD_CALL
    }
}

/** Stubs onMethodCall to call result.success(null) using safe p-registers. */
private fun MutableMethod.stubSuccessNullSafe() {
    // onMethodCall(MethodCall, Result) — p0=this, p1=MethodCall, p2=Result.
    // MethodChannel$Result.success(Object) takes two registers: the receiver (Result)
    // and the argument (null). const/16 + a single-register range is NOT enough — the
    // verifier rejects a 1-register invoke on a 2-arg method and the app crashes at load.
    // All target methods have >=2 locals, so v0/v1 are free. Copy the receiver into v0,
    // zero v1, and use invoke-interface/range {v0 .. v1}.
    val impl = implementation ?: error("onMethodCall has no implementation")
    val locals = impl.registerCount - parameterTypes.size - 1
    check(locals >= 2) { "expected >=2 free locals, found $locals (registers=${impl.registerCount}, params=${parameterTypes.size})" }
    removeInstructions(0, instructions.size)
    clearTryBlocks()
    addInstruction(0, "move-object/from16 v0, p2")
    addInstruction(1, "const/4 v1, 0x0")
    addInstruction(2, "invoke-interface/range {v0 .. v1}, Lio/flutter/plugin/common/MethodChannel\$Result;->success(Ljava/lang/Object;)V")
    addInstruction(3, "return-void")
}


private fun MutableMethod.clearTryBlocks() {
    val impl = this.implementation ?: return
    try {
        var cls: Class<*>? = impl::class.java
        while (cls != null) {
            try {
                val f = cls.getDeclaredField("tryBlocks")
                f.isAccessible = true
                (f.get(impl) as? MutableList<*>)?.clear()
                return
            } catch (nsf: NoSuchFieldException) {
                cls = cls.superclass
            }
        }
    } catch (e: Exception) {
        // best effort
    }
}

@Suppress("unused")
val disableCuiTimers: Patch = bytecodePatch(
    name = "Disable CUI timers",
    description = "Disables the Critical User Journey (CUI) timer system that tracks latency for " +
        "51 user flows (image/video generation, sign-in, downloads, Google One purchases, etc.) " +
        "and feeds timing data into the Primes telemetry pipeline and Google One intervention " +
        "triggers. The UI continues normally — CUI is purely a background measurement mechanism.",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Google Flow",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        cuiHandler().stubSuccessNullSafe()
    }
}
