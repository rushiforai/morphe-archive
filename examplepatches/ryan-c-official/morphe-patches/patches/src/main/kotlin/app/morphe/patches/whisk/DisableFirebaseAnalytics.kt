/*
 * Google Flow (com.google.android.apps.labs.whisk) - disable Firebase Analytics event upload.
 *
 * The app wires Firebase Analytics end-to-end: the Flutter plugin
 * FlutterFirebaseAnalyticsPlugin registers on channel 'plugins.flutter.io/firebase_analytics'
 * and every Dart-side logEvent/setUserId/setUserProperty call funnels into one dispatcher
 * class (R8: Liuv;) whose method i(Liun;)V submits the event to an ExecutorService for
 * asynchronous upload to app-measurement.com.
 *
 * That single method is the choke point: it has 28 callers across the APK, including the
 * Pigeon logEvent bridge and the Visual Elements forwarder (which pipes VE interaction
 * events into the Firebase stream). Stubbing it to return-void kills:
 *
 *   - all Firebase Analytics events (project_*, share_*, sign_in_*, video_generation, ...)
 *   - user ID / user property assignment (setUserId, setUserProperty)
 *   - Visual Elements click/interaction tracking (forwarded into Firebase)
 *   - session ID / app instance ID reporting
 *
 * ANCHORING
 *
 * The dispatcher is located by shape, not by R8 name. Two structural features uniquely
 * identify it:
 *
 *   1. PRIMARY: a public final method that takes exactly one parameter, returns void,
 *      reads an ExecutorService field, and calls ExecutorService.execute() with that
 *      parameter. This is the event submission path.
 *   2. SECONDARY: the same class also declares a method taking
 *      (String, String, Bundle, boolean) — the Firebase Analytics logEvent wrapper.
 *      This signature is highly distinctive and narrows from 17 ExecutorService-using
 *      classes to exactly one.
 *
 * R8 renames the class (Liuv;), the parameter types (Liun;), and the method names
 * (i, k) on every build, but the structural pattern survives as long as the Firebase
 * SDK's internal architecture is unchanged.
 *
 * The patch replaces the entire method body with return-void, so no event is ever
 * submitted to the executor. The executor itself is not touched (it may be used by
 * other paths), and the Firebase Analytics collection-enabled flag is not toggled
 * (the app never calls setAnalyticsCollectionEnabled itself — only the Pigeon bridge
 * exposes it to Dart, and the guard already exists in-tree).
 *
 * What this does NOT cover:
 *   - Whisk's first-party FrontendEventLogger (Dart AOT, v1/flow:batchLogFrontendEvents)
 *     — no native choke point; would need a network-layer deny.
 *   - Primes/Clearcut performance telemetry — see DisablePrimesTelemetry patch.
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
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val COMPATIBLE_PACKAGE = "com.google.android.apps.labs.whisk"

private const val EXECUTOR_SERVICE = "Ljava/util/concurrent/ExecutorService;"
private const val EXECUTE_METHOD = "execute"

private const val BUNDLE = "Landroid/os/Bundle;"
private const val STRING = "Ljava/lang/String;"

/**
 * True when this instruction reads an ExecutorService field (iget-object whose
 * field type is ExecutorService).
 */
private fun Instruction.isExecutorServiceFieldRead(): Boolean =
    opcode == Opcode.IGET_OBJECT &&
        ((this as? ReferenceInstruction)?.reference as? FieldReference)?.type == EXECUTOR_SERVICE

/**
 * True when this instruction calls ExecutorService.execute(Runnable).
 */
private fun Instruction.isExecuteCall(): Boolean {
    if (opcode != Opcode.INVOKE_INTERFACE && opcode != Opcode.INVOKE_VIRTUAL) return false
    val ref = (this as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return ref.definingClass == EXECUTOR_SERVICE && ref.name == EXECUTE_METHOD
}

/**
 * True when this method is the Firebase Analytics dispatcher: it has exactly one
 * parameter, returns void, reads an ExecutorService field, and calls execute() on it
 * with that parameter.
 */
private fun Method.isDispatcherMethod(): Boolean {
    if (parameterTypes.size != 1) return false
    if (returnType != "V") return false
    val impl = implementation ?: return false
    val list = impl.instructions.toList()
    return list.any { it.isExecutorServiceFieldRead() } && list.any { it.isExecuteCall() }
}

/**
 * True when this method has the logEvent shape: (String, String, Bundle, boolean) -> void.
 * This is the Firebase Analytics logEvent wrapper that uniquely identifies the dispatcher class.
 */
private fun Method.isLogEventMethod(): Boolean {
    val params = parameterTypes.toList()
    return params.size == 4 &&
        params[0] == STRING &&
        params[1] == STRING &&
        params[2] == BUNDLE &&
        params[3] == "Z" &&
        returnType == "V"
}

/**
 * Locates the Firebase Analytics dispatcher class by shape.
 *
 * @return the dispatcher method (R8: Liuv;->i(Liun;)V).
 */
private fun BytecodePatchContext.firebaseDispatcher(): MutableMethod {
    var foundType: String? = null
    var foundName: String? = null
    var count = 0

    classDefForEach { classDef: ClassDef ->
        if (count > 1) return@classDefForEach

        // SECONDARY anchor: the class must have a method with the logEvent shape.
        val hasLogEvent = classDef.methods.any { it.isLogEventMethod() }
        if (!hasLogEvent) return@classDefForEach

        // PRIMARY anchor: find the dispatcher method on this class.
        classDef.methods.forEach { method ->
            if (count > 1) return@forEach
            if (method.isDispatcherMethod()) {
                foundType = classDef.type
                foundName = method.name
                count++
            }
        }
    }

    check(count == 1) {
        "expected exactly one Firebase Analytics dispatcher, found $count — unsupported build"
    }
    val type = foundType ?: error("unreachable")
    val name = foundName ?: error("unreachable")
    return mutableClassDefBy(type).methods.first { it.name == name }
}

/** Stubs this void method to immediately return. */
private fun MutableMethod.stubReturnVoid() {
    val total = instructions.size
    removeInstructions(0, total)
    clearTryBlocks()
    addInstruction(0, "return-void")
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
val disableFirebaseAnalytics: Patch = bytecodePatch(
    name = "Disable Firebase Analytics",
    description = "Stops all Firebase Analytics event uploads (app-measurement.com), including " +
        "user ID tracking, user properties, and Visual Elements interaction forwarding. " +
        "Does not affect Whisk's own first-party telemetry (FrontendEventLogger) which lives " +
        "in the Dart layer.",
) {
    compatibleWith(
        Compatibility(
            packageName = COMPATIBLE_PACKAGE,
            name = "Google Flow",
            apkFileType = ApkFileType.APK,
        ),
    )

    execute {
        firebaseDispatcher().stubReturnVoid()
    }
}
