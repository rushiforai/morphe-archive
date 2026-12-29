package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.maps.isMapsCode
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.stringRef
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import app.morphe.patcher.patch.mutableClassDefBy
import java.util.logging.Logger

// The battery alert while navigating (out of range, low battery on arrival): its text comes with the route from Google's
// server, the guidance voice reads it aloud, and its card offers "Add charging stop" (owner, 2026-12-28: heard on a hybrid with
// "By fuel"). Google's flag for automatic stops (ChargingStopsHooks.kt) doesn't stop it.
//
// Maps' waypoint alert controller (named in its trace text) starts its one alert method with: is this a battery alert, and
// should those be kept silent now? Then it returns. The answer to the second question passes through
// HybridBattery.silenceRouteAlert, so only battery alerts are kept silent: a closed destination is still announced. Before it, a method
// added to the controller reads Maps' battery figure for the end of the route (BatteryFigureHooks.kt) and hands it to
// HybridBattery.routeFigure: on a hybrid the alert comes when the fuel doesn't last, and is then about the fuel (AlertTextHooks.kt).
//
// Without a route Maps has a suggestion of its own below about 10% (it searches charging stations). Its class (named in its dump)
// has one yes/no question without parameters, "should it stay quiet now?" (already navigating): the same answer goes through there.

private const val CONTROLLER = "WaypointAlertController.onNavigationUiStateChanged"
private const val SUGGESTION = "MSCWBILP:"
private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.BatteryAlertHooks")

private const val ROUTE_FIGURE = "mapsvoiceRouteFigure"

internal fun silenceBatteryAlerts(hybrid: String, figure: RouteFigure) {
    val controllers = mutableListOf<ClassDef>()
    val suggestions = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        fun names(text: String) = classDef.methods.any { m -> m.implementation?.instructions?.any { it.stringRef() == text } == true }
        if (names(CONTROLLER)) controllers += classDef
        if (names(SUGGESTION)) suggestions += classDef
    }
    val controller = controllers.singleOrNull()
        ?: throw PatchException("Expected one class naming '$CONTROLLER', found ${controllers.map { it.type }}")
    val suggestion = suggestions.singleOrNull()
        ?: throw PatchException("Expected one class naming '$SUGGESTION', found ${suggestions.map { it.type }}")
    // Its own static question about the alert; when yes, a question about the route; when yes again, the way out.
    val found = mutableListOf<Pair<Method, Int>>()
    controller.methods.forEach { method ->
        val code = method.implementation?.instructions?.toList() ?: return@forEach
        for (i in 0..code.size - 7) {
            val battery = code[i].methodRef() ?: continue
            if (code[i].opcode != Opcode.INVOKE_STATIC || battery.definingClass != controller.type || battery.returnType != "Z" ||
                battery.parameterTypes.size != 1
            ) continue
            val silent = code[i + 4].methodRef() ?: continue
            if (code[i + 1].opcode == Opcode.MOVE_RESULT && code[i + 2].opcode == Opcode.IF_EQZ && code[i + 3].opcode == Opcode.IGET_OBJECT &&
                code[i + 4].opcode == Opcode.INVOKE_VIRTUAL && silent.returnType == "Z" && silent.parameterTypes.size == 1 &&
                code[i + 5].opcode == Opcode.MOVE_RESULT && code[i + 6].opcode == Opcode.IF_NEZ &&
                (code[i + 5] as OneRegisterInstruction).registerA == (code[i + 6] as OneRegisterInstruction).registerA
            ) found += method to i + 6
        }
    }
    val (method, at) = found.singleOrNull()
        ?: throw PatchException("Expected one battery alert check in ${controller.type}, found ${found.size}")
    val register = (method.implementation!!.instructions.toList()[at] as OneRegisterInstruction).registerA
    val route = method.parameterTypes.first().toString()
    val plan = figure.ask.parameterTypes.first().toString()
    val planField = mutableListOf<String>()
    classDefForEach { c -> if (c.type == route) c.fields.filter { it.type == plan }.forEach { planField += "$route->${it.name}:$plan" } }
    val legs = method(plan, figure)
    mutableClassDefBy(controller.type).methods.add(
        ImmutableMethod(
            controller.type, ROUTE_FIGURE, listOf(ImmutableMethodParameter(route, null, null)), "V",
            AccessFlags.PUBLIC.value or AccessFlags.STATIC.value, null, null, MutableMethodImplementation(5),
        ).toMutable().apply {
            addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $hybrid->figures()Ljava/lang/Object;
                    move-result-object v0
                    if-eqz v0, :none
                    check-cast v0, ${figure.ask.definingClass}
                    iget-object v1, p0, ${planField.singleOrNull() ?: throw PatchException("Expected one $plan in $route, found $planField")}
                    if-eqz v1, :none
                    invoke-virtual { v1 }, $plan->$legs()I
                    move-result v2
                    if-lez v2, :none
                    add-int/lit8 v2, v2, -0x1
                    const/4 v3, 0x0
                    invoke-virtual { v0, v1, v2, v3 }, ${figure.ask}
                    move-result-object v0
                    iget-object v0, v0, ${figure.level}
                    iget v0, v0, ${figure.percent}
                    invoke-static { v0 }, $hybrid->routeFigure(I)V
                    return-void
                    :none
                    const/high16 v0, -0x80000000
                    invoke-static { v0 }, $hybrid->routeFigure(I)V
                    return-void
                """,
            )
        },
    )
    // The alert method's first parameter is the route; the check is its first statement, so it is still there.
    mutable(controller, method).addInstructionsAtControlFlowLabel(
        at,
        """
            invoke-static/range { p1 .. p1 }, ${controller.type}->$ROUTE_FIGURE($route)V
            invoke-static/range { v$register .. v$register }, $hybrid->silenceRouteAlert(Z)Z
            move-result v$register
        """,
    )
    val quiet = suggestion.methods.filter { it.returnType == "Z" && it.parameterTypes.isEmpty() && it.implementation != null }.singleOrNull()
        ?: throw PatchException("Expected one yes/no question in ${suggestion.type}")
    val body = mutable(suggestion, quiet)
    val returns = quiet.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN }
    if (returns.isEmpty()) throw PatchException("${suggestion.type}->${quiet.name} never returns")
    for ((index, instruction) in returns.reversed()) {
        val answer = (instruction as OneRegisterInstruction).registerA
        body.addInstructionsAtControlFlowLabel(
            index,
            """
                invoke-static/range { v$answer .. v$answer }, $hybrid->silenceBatteryAlert(Z)Z
                move-result v$answer
            """,
        )
    }
    logger.info("Battery alerts: ${controller.type}->${method.name}, ${suggestion.type}->${quiet.name}")
}

/** How the route's plan says how many places it goes to: the first thing Maps' reader asks it. */
private fun method(plan: String, figure: RouteFigure): String {
    var name: String? = null
    classDefForEach { c ->
        if (c.type != figure.ask.definingClass) return@classDefForEach
        val ask = c.methods.first { it.name == figure.ask.name && it.parameterTypes.map(CharSequence::toString) == figure.ask.parameterTypes.map(CharSequence::toString) }
        name = ask.code().firstNotNullOfOrNull { i -> i.methodRef()?.takeIf { it.definingClass == plan && it.returnType == "I" && it.parameterTypes.isEmpty() } }?.name
    }
    return name ?: throw PatchException("${figure.ask} doesn't ask $plan for its places")
}
