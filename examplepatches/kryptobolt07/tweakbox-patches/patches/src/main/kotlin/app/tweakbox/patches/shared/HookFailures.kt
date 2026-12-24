package app.tweakbox.patches.shared

import app.morphe.patcher.patch.BytecodePatchBuilder
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchDefinition
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.packageMetadata
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.MethodImplementation
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation

/** The method's body. Fails with the method's name when it is abstract or native, instead of a bare null error. */
internal val Method.body: MethodImplementation
    get() = implementation ?: throw PatchException("$definingClass->$name has no code to patch")

internal val MutableMethod.body: MutableMethodImplementation
    get() = implementation ?: throw PatchException("$definingClass->$name has no code to patch")

/** `execute`, with any failure reported as [describeFailure] says. */
internal fun BytecodePatchBuilder.executeNamed(what: String, block: BytecodePatchContext.() -> Unit) =
    execute { explained(what) { block() } }

internal fun PatchDefinition.executeNamed(what: String, block: () -> Unit) =
    execute { explained(what, block) }

private fun explained(what: String, block: () -> Unit) {
    try {
        block()
    } catch (failure: Exception) {
        throw PatchException(
            describeFailure(what, packageMetadata.versionName, failure, otherBundles().keys),
            failure,
        )
    }
}

/**
 * Names the feature, the app version, the hook that failed and any other bundle applied in the same run. Hooks look up
 * instructions by shape, so a changed app or another bundle's edit otherwise surfaces as "no such element".
 */
internal fun describeFailure(what: String, version: String?, failure: Exception, others: Set<String>): String {
    val hook = failure.stackTrace.firstOrNull {
        it.className.startsWith("app.tweakbox.patches.") && it.fileName != "HookFailures.kt"
    }
    return buildString {
        append("$what could not be added to version $version")
        if (hook != null) append(" at ${hook.fileName}:${hook.lineNumber} (${hook.methodName})")
        append(": ${failure.message ?: failure.javaClass.simpleName}")
        if (others.isNotEmpty()) {
            append(". Patches from ${others.joinToString()} are in this run too and may have changed the same code. ")
            append("Try again without their patch for the same screen")
        }
    }
}
