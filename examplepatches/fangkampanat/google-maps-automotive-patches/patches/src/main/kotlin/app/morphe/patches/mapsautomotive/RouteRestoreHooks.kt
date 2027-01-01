package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import java.util.logging.Logger

// Why Maps does or does not take up the last trip as it starts, for the problem report. Part of the core patch; Maps itself
// is not changed. In 26.11.300005.E one class (iwk, "CarNavRestoreLoader") does it: e(outcome) takes every end, an enum
// with readable names, and g(int) counts the steps. Required: anything else than one of each fails the patch.

private const val ROUTE_RESTORE_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/RouteRestore;"
private const val OUTCOME_TRACE = "Nav restore attempt outcome was: %s\n"
private const val KNOWN_OUTCOME = "SUCCESS_FROM_CACHED_DIRECTIONS"
private val routeRestoreLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.RouteRestoreHooks")

private fun Method.holdsText(text: String) = implementation?.instructions?.any { stringReferenceOf(it)?.string == text } == true

internal fun BytecodePatchContext.recordRouteRestore() {
    requireExtensionMethod(ROUTE_RESTORE_CLASS, "outcome", listOf("Ljava/lang/Object;"), "V")
    requireExtensionMethod(ROUTE_RESTORE_CLASS, "step", listOf("I"), "V")
    val loaders = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        classDef.methods.filter { it.holdsText(OUTCOME_TRACE) }.forEach { loaders += classDef to it }
    }
    val (loader, outcome) = loaders.singleOrNull()
        ?: throw PatchException("Expected one end of Maps' route restore, found ${loaders.joinToString { "${it.second}" }}")
    val names = outcome.parameterTypes.singleOrNull()?.toString()?.let { classDefByOrNull(it) }
    if (AccessFlags.STATIC.isSet(outcome.accessFlags) || outcome.returnType != "V" || names?.superclass != "Ljava/lang/Enum;" ||
        names.methods.none { it.name == "<clinit>" && it.holdsText(KNOWN_OUTCOME) }
    ) {
        throw PatchException("$outcome does not take the outcome of the route restore")
    }
    val steps = loader.methods.filter {
        !AccessFlags.STATIC.isSet(it.accessFlags) && it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } == listOf("I")
    }
    val step = steps.singleOrNull() ?: throw PatchException("Expected one step counter in ${loader.type}, found ${steps.joinToString()}")
    mutableMethodOf(outcome).addInstruction(0, "invoke-static/range { p1 .. p1 }, $ROUTE_RESTORE_CLASS->outcome(Ljava/lang/Object;)V")
    mutableMethodOf(step).addInstruction(0, "invoke-static/range { p1 .. p1 }, $ROUTE_RESTORE_CLASS->step(I)V")
    routeRestoreLogger.info("Route restore: ends in $outcome, steps in $step")
}
