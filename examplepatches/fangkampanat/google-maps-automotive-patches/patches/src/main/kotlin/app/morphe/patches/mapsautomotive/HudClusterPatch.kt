package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import org.w3c.dom.Element
import java.util.logging.Logger

// HUD and instrument cluster, a separate patch: during guidance, Maps' next turn on a BYD car's head-up display, and on its
// instrument cluster BYD's own turn card or Google's cluster map. HudCluster decides, BydScreens talks to the car, ClusterMap
// shows the map. Off until chosen in a Settings row that only cars with these functions show.
//
// - The turn: the guidance hands itself over at the end of every constructor (as for Traffic delay; both patches work alone
//   and in either order). Maps' names for TurnReader (26.11.300005.E): the state's step, distances, times and whether the
//   car is on the route from the labels of its toString; the step's kind, its side, its text and the side of the traffic from
//   its toString; its roundabout exit and sharpness from the code that turns a step into Android Automotive's maneuver
//   ("generateManeuver()"), which reads only these two numbers of a step: the exit with a check for a negative one, the
//   sharpness into its switches; the road from the step's one method for a cue and the method that the cue's toString prints
//   as "name".
// - Guidance on or off: the speed limit source's flag (hookGuidanceFlag). It goes with Maps' screen, so closing Maps is hooked
//   apart: Maps' navigation service hears of each removed task and ends the guidance when the app has none left. The extension
//   leaves the tasks out that our own patches add, and hears right before that end.
// - The cluster map is EmbeddedClusterActivity, which Maps declares for Android Automotive's cluster. ClusterMap runs it in
//   Maps' process without the system knowing it, so androidx's lifecycle class gets the steps the system would send, and
//   androidx's count of the process' started and resumed activities (which only hears it stop) leaves it out: Maps would
//   count as closed while it is open.
// - Manifest: the permissions of BYD's instrument and head-up display classes, and "Display over other apps" for the map's
//   window.
// Required: the cluster activity as inspected (in Maps' own process), one class or method for each of the above, and names
// that are the only ones in their class (the extension looks them up by name); else the patch fails.

private const val HUD_CLUSTER = "Lapp/morphe/extension/mapsautomotive/patches/HudCluster;"
private const val CLUSTER_MAP = "Lapp/morphe/extension/mapsautomotive/patches/ClusterMap;"
// Must match ClusterMap.ACTIVITY in the extension.
private const val CLUSTER_SCREEN = "com.google.android.apps.gmm.car.embedded.auxiliarymap.EmbeddedClusterActivity"
private const val NAVIGATION_SERVICE = "Lcom/google/android/libraries/geo/navcore/service/base/NavigationService;"
private const val GENERATE_MANEUVER = "ProtoBasedNavStateGenerator.generateManeuver()"
private const val LIFECYCLE_CALLBACKS = "Landroid/app/Application\$ActivityLifecycleCallbacks;"
private const val ACTIVITY = "Landroid/app/Activity;"
private const val BUNDLE = "Landroid/os/Bundle;"
private val screenPermissions = listOf(
    "android.permission.BYDAUTO_INSTRUMENT_COMMON",
    "android.permission.BYDAUTO_INSTRUMENT_GET",
    "android.permission.BYDAUTO_INSTRUMENT_SET",
    "android.permission.BYDAUTO_WHUD_COMMON",
    "android.permission.BYDAUTO_WHUD_GET",
    "android.permission.BYDAUTO_WHUD_SET",
    "android.permission.SYSTEM_ALERT_WINDOW",
)
private val hudLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.HudClusterPatch")

private val hudClusterManifestPatch = resourcePatch {
    dependsOn(manifestPatch)
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            val application = manifest.directChildren("application").single()
            requireClusterScreen(application)
            screenPermissions.forEach { name ->
                if (manifest.directChildren("uses-permission").any { it.getAttribute("android:name") == name }) return@forEach
                val permission = document.createElement("uses-permission")
                permission.setAttribute("android:name", name)
                manifest.insertBefore(permission, application)
            }
        }
    }
}

@Suppress("unused")
val hudClusterPatch = bytecodePatch(
    name = "HUD and instrument cluster",
    description = "For BYD cars with a head-up display or an instrument cluster that takes navigation from apps (known from a " +
        "Sealion 7, where the HUD, the turn card and both maps on the cluster work). During guidance: " +
        "the next turn on the HUD, and BYD's turn card or Google's map on the cluster. Off by default: choose in the HUD and " +
        "instrument cluster row in Settings, which other cars do not show.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch, hudClusterManifestPatch, mapsUnitsPatch)

    execute {
        requireExtensionMethod(HUD_CLUSTER, "onApplicationCreate", listOf("Landroid/app/Application;"), "V")
        requireExtensionMethod(HUD_CLUSTER, "onGuidance", listOf("Ljava/lang/Object;"), "V")
        requireExtensionMethod(HUD_CLUSTER, "guidance", listOf("Z"), "V")
        requireExtensionMethod(HUD_CLUSTER, "tasksLeft", listOf("Ljava/util/List;"), "Ljava/util/List;")
        requireExtensionMethod(HUD_CLUSTER, "closed", emptyList(), "V")
        requireExtensionMethod(HUD_CLUSTER, "getSettingsTitle", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(HUD_CLUSTER, "getSettingsSummary", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(HUD_CLUSTER, "getSettingsAction", listOf("Landroid/content/Context;", "Landroid/view/View;"), "Ljava/lang/Runnable;")
        requireExtensionMethod(CLUSTER_MAP, "hosts", listOf(ACTIVITY), "Z")

        handOverTurns()
        hookGuidanceFlag(speedLimitSourceType(), "$HUD_CLUSTER->guidance(Z)V")
        tellClosed()
        setHudResult("lifecycleCallbacks", lifecycleCallbacks())
        leaveOutOfCount()
        findHierarchyHook(APPLICATION_CLASS, "Maps application onCreate") {
            it.name == "onCreate" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }.addInstruction(0, "invoke-static/range { p0 .. p0 }, $HUD_CLUSTER->onApplicationCreate(Landroid/app/Application;)V")
        IncludedFeatures.settingsRows += HUD_CLUSTER
        IncludedFeatures.features += "hud_cluster"
    }
}

private fun fail(what: String): Nothing = throw PatchException("HUD and instrument cluster: $what")

private fun requireClusterScreen(application: Element) {
    val screens = application.directChildren("activity").filter { it.getAttribute("android:name") == CLUSTER_SCREEN }
    val screen = screens.singleOrNull() ?: fail("expected one $CLUSTER_SCREEN, found ${screens.size}")
    val process = screen.getAttribute("android:process")
    if (process.isNotEmpty()) fail("$CLUSTER_SCREEN runs in process '$process', not Maps' own")
}

private fun BytecodePatchContext.handOverTurns() {
    val state = mapsClassWith("combinedSecondsRemainingToNextDestination", "navigation state") { it == "metersToNextStep" }
    val holders = mapsClasses { classDef ->
        classDef.methods.any { it.parameterTypes.isEmpty() && it.returnType == state.type } &&
            classDef.methods.any { it.parameterTypes.isEmpty() && it.returnType == "[" + state.type }
    }
    val guidance = holders.singleOrNull() ?: fail("expected one guidance class, found ${holders.map { it.type }}")
    // The extension asks the object's own class for its methods.
    if (!AccessFlags.FINAL.isSet(guidance.accessFlags)) fail("the guidance class ${guidance.type} is not final")
    val current = guidance.methods.single { it.parameterTypes.isEmpty() && it.returnType == state.type }

    val step = state.fieldAt("curStep", Opcode.IGET_OBJECT)
    val time = state.fieldAt("combinedSecondsRemainingToNextDestination", Opcode.IGET_OBJECT)
    val seconds = state.methods.filter { method ->
        method.parameterTypes.isEmpty() && method.returnType == "I" &&
            method.code().let { code -> code.any { it.field()?.isIn(state, time.name) == true } && code.any { it.method()?.name == "toSeconds" } }
    }
    setHudResult(
        "guidanceNames",
        listOf(
            guidance.only(current),
            state.only(step),
            state.only(state.fieldAt("metersToNextStep", Opcode.IGET)),
            state.only(state.fieldAt("metersRemainingToNextDestination", Opcode.IGET)),
            state.only(seconds.singleOrNull() ?: fail("expected one method for the seconds in ${state.type}, found $seconds")),
            state.only(state.fieldAt("isOnRoute", Opcode.IGET_BOOLEAN)),
            state.only(state.fieldAt("hasEverBeenOnRoute", Opcode.IGET_BOOLEAN)),
            state.only(state.fieldAt("metersRemaining", Opcode.IGET)),
        ).joinToString(" "),
    )
    setHudResult("stepNames", stepNames(classDefByOrNull(step.type) ?: fail("no step class ${step.type}")))

    val constructors = guidance.methods.filter { it.name == "<init>" }
    if (constructors.isEmpty()) fail("no constructor in ${guidance.type}")
    constructors.forEach { constructor ->
        // Places in the changed method: Traffic delay may have hooked it before.
        val method = mutableMethodOf(constructor)
        val returns = method.code().withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
        if (returns.isEmpty()) fail("no return in a constructor of ${guidance.type}")
        returns.sortedDescending().forEach { index ->
            method.addInstruction(index, "invoke-static/range { p0 .. p0 }, $HUD_CLUSTER->onGuidance(Ljava/lang/Object;)V")
        }
    }
    hudLogger.info("HUD and instrument cluster: guidance ${guidance.type} (${constructors.size} constructor(s)), state ${state.type}")
}

private fun BytecodePatchContext.stepNames(step: ClassDef): String {
    val cueType = step.fieldAt("exitNumber", Opcode.IGET_OBJECT).type
    val cues = step.methods.filter { it.parameterTypes.isEmpty() && it.returnType == cueType && !AccessFlags.STATIC.isSet(it.accessFlags) }
    val cue = classDefByOrNull(cueType) ?: fail("no cue class $cueType")

    val dump = cue.methods.singleOrNull { it.name == "toString" }?.code() ?: fail("no toString in $cueType")
    val label = dump.indexOfFirst { it.string() == "name" }
    if (label < 0) fail("no name in $cueType's toString")
    val printed = (label - 1 downTo 0).firstNotNullOfOrNull { dump[it].method() } ?: fail("no name before its label in $cueType")
    if (printed.definingClass != cueType || printed.parameterTypes.isNotEmpty() || printed.returnType != "Ljava/lang/String;") {
        fail("$printed is not the name of $cueType")
    }

    val sites = mutableListOf<Method>()
    mapsClasses { classDef -> classDef.methods.filterTo(sites) { m -> m.code().any { it.string() == GENERATE_MANEUVER } }; false }
    val site = sites.singleOrNull() ?: fail("expected one maneuver generator, found $sites")
    val code = site.code()
    val numbers = code.indices.filter { code[it].opcode == Opcode.IGET && code[it].field()?.definingClass == step.type }
    fun register(index: Int) = (code[index] as TwoRegisterInstruction).registerA
    val exits = numbers.filter {
        val next = code.getOrNull(it + 1)
        next?.opcode == Opcode.IF_LTZ && (next as OneRegisterInstruction).registerA == register(it)
    }
    val sharpness = numbers.filter { read ->
        val use = (read + 1 until code.size).firstOrNull { i -> register(read) in code[i].registersNamed() }
        val less = use?.let { code[it] }
        less?.opcode == Opcode.ADD_INT_LIT8 && (less as NarrowLiteralInstruction).narrowLiteral == -1 &&
            code.getOrNull(use + 1)?.let { it.opcode == Opcode.PACKED_SWITCH && (it as OneRegisterInstruction).registerA == register(read) } == true
    }
    if (numbers.size != 2 || exits.size != 1 || sharpness.size != 1 || exits == sharpness) {
        fail("expected the exit and the sharpness in $site, found ${numbers.map { code[it].field()!!.name }}, exit $exits, sharpness $sharpness")
    }
    val text = step.fieldAt("text", Opcode.IGET_OBJECT)
    if (text.type != "Landroid/text/Spanned;") fail("the text of ${step.type} is a ${text.type}")
    return listOf(
        step.only(step.fieldAt("maneuverType", Opcode.IGET_OBJECT)),
        step.only(step.fieldAt("turnSide", Opcode.IGET_OBJECT)),
        step.only(code[sharpness.single()].field()!!),
        step.only(code[exits.single()].field()!!),
        step.only(cues.singleOrNull() ?: fail("expected one method for a cue in ${step.type}, found $cues")),
        cue.only(printed),
        step.only(step.fieldAt("drivingSide", Opcode.IGET_OBJECT)),
        step.only(text),
    ).joinToString(" ")
}

// Maps' look at the tasks left when one is removed, and after it its own end of the guidance: the one call with a boolean.
private fun BytecodePatchContext.tellClosed() {
    val removed = findHierarchyHook(NAVIGATION_SERVICE, "navigation service onTaskRemoved") {
        it.name == "onTaskRemoved" && it.returnType == "V" && it.parameters() == listOf("Landroid/content/Intent;")
    }
    val code = removed.code()
    val tasks = code.indices.filter { code[it].method()?.let { call -> call.definingClass == "Landroid/app/ActivityManager;" && call.name == "getAppTasks" } == true }
    val ends = code.indices.filter { code[it].method()?.let { call -> call.returnType == "V" && call.parameterTypes.map { type -> type.toString() } == listOf("Z") } == true }
    val list = tasks.singleOrNull()?.plus(1)
    val end = ends.singleOrNull()
    val targets = jumpTargets(removed, code)
    val register = (list?.let { code.getOrNull(it) }?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction)?.registerA
    if (list == null || register == null || register > 15 || end == null || end <= list || list + 1 in targets || end in targets) {
        fail("expected one look at the tasks left and then one end of the guidance in $removed, found $tasks and $ends")
    }
    removed.addInstruction(end, "invoke-static {}, $HUD_CLUSTER->closed()V")
    removed.addInstructions(
        list + 1,
        """
            invoke-static {v$register}, $HUD_CLUSTER->tasksLeft(Ljava/util/List;)Ljava/util/List;
            move-result-object v$register
        """,
    )
    hudLogger.info("HUD and instrument cluster: $removed tells that Maps is closed")
}

// androidx's ReportFragment.LifecycleCallbacks: the only class of lifecycle callbacks that registers itself in an activity.
private fun BytecodePatchContext.lifecycleCallbacks(): String {
    val steps = listOf("onActivityPostCreated", "onActivityPostStarted", "onActivityPostResumed", "onActivityPrePaused", "onActivityPreStopped", "onActivityPreDestroyed")
    val found = mapsClasses { classDef ->
        LIFECYCLE_CALLBACKS in classDef.interfaces &&
            classDef.methods.any { it.name == "registerIn" && it.parameters() == listOf(ACTIVITY) && AccessFlags.STATIC.isSet(it.accessFlags) }
    }
    val callbacks = found.singleOrNull() ?: fail("expected one androidx lifecycle class, found ${found.map { it.type }}")
    if (!callbacks.methods.map { it.name }.containsAll(steps) || callbacks.methods.none { it.name == "<init>" && it.parameterTypes.isEmpty() }) {
        fail("${callbacks.type} differs from androidx's lifecycle callbacks")
    }
    return callbacks.type.removePrefix("L").removeSuffix(";").replace('/', '.')
}

// androidx's ProcessLifecycleOwner: its callbacks count an activity up through a second class, made in onActivityPreCreated,
// and down in their own onActivityPaused and onActivityStopped. Both start by reading the owner and its count into the
// activity's register, so that register is free for the answer.
private fun BytecodePatchContext.leaveOutOfCount() {
    val found = mapsClasses { classDef ->
        val created = classDef.methods.singleOrNull { it.name == "onActivityPreCreated" && it.parameters() == listOf(ACTIVITY, BUNDLE) }
        val counting = created?.code()?.firstOrNull { it.opcode == Opcode.NEW_INSTANCE }
            ?.let { classDefByOrNull(((it as ReferenceInstruction).reference as TypeReference).type) }
        counting?.methods?.map { it.name }?.containsAll(listOf("onActivityPostStarted", "onActivityPostResumed")) == true
    }
    val owner = found.singleOrNull() ?: fail("expected one count of started activities, found ${found.map { it.type }}")
    for (name in listOf("onActivityPaused", "onActivityStopped")) {
        val original = owner.methods.singleOrNull { it.name == name && it.parameters() == listOf(ACTIVITY) } ?: fail("no $name in ${owner.type}")
        val code = original.code()
        val activity = original.implementation!!.registerCount - 1
        val reads = code.take(2).map { it as? TwoRegisterInstruction }
        if (code[0].opcode != Opcode.IGET_OBJECT || reads[0]?.registerB != activity - 1 || code[1].opcode != Opcode.IGET || reads[1]?.registerA != activity ||
            reads[1]?.registerB == activity
        ) {
            fail("unexpected start of $original")
        }
        val method = mutableMethodOf(original)
        method.addInstructionsWithLabels(
            0,
            """
                invoke-static/range { p1 .. p1 }, $CLUSTER_MAP->hosts($ACTIVITY)Z
                move-result p1
                if-eqz p1, :counted
                return-void
            """,
            ExternalLabel("counted", method.implementation!!.instructions.first()),
        )
    }
    hudLogger.info("HUD and instrument cluster: ${owner.type} counts Maps' screens without the cluster map")
}

private fun BytecodePatchContext.setHudResult(name: String, value: String) {
    val method = classDefByOrNull(HUD_CLUSTER)?.methods?.singleOrNull { it.name == name } ?: fail("no $HUD_CLUSTER.$name")
    mutableMethodOf(method).addInstructions(0, "const-string v0, \"$value\"\nreturn-object v0")
    hudLogger.info("HUD and instrument cluster: $name $value")
}

private fun BytecodePatchContext.mapsClasses(fits: (ClassDef) -> Boolean): List<ClassDef> {
    val found = mutableListOf<ClassDef>()
    classDefForEach { if (!it.type.startsWith("Lapp/morphe/") && fits(it)) found += it }
    return found
}

// The one class with a method that names [text] and also a string that [also] accepts.
private fun BytecodePatchContext.mapsClassWith(text: String, what: String, also: (String) -> Boolean): ClassDef {
    val found = mapsClasses { classDef ->
        classDef.methods.any { method ->
            val strings = method.code().mapNotNull { it.string() }
            text in strings && strings.any(also)
        }
    }
    return found.singleOrNull() ?: fail("expected one $what class, found ${found.map { it.type }}")
}

// The own field that a class' toString reads for [label]: between the calls before and after the label.
private fun ClassDef.fieldAt(label: String, opcode: Opcode): FieldReference {
    val code = methods.singleOrNull { it.name == "toString" && it.parameterTypes.isEmpty() }?.code() ?: fail("no toString in $type")
    val at = code.indexOfFirst { it.string() == label }
    if (at < 0) fail("no \"$label\" in $type")
    val from = (at - 1 downTo 0).firstOrNull { code[it].method() != null } ?: 0
    val to = (at + 1 until code.size).firstOrNull { code[it].method() != null } ?: code.lastIndex
    val fields = (from..to).filter { code[it].opcode == opcode }.mapNotNull { code[it].field() }.filter { it.definingClass == type }
    return fields.singleOrNull() ?: fail("expected one field at \"$label\" in $type, found ${fields.map { it.name }}")
}

// The names, after a check that no other field, or method without arguments, of the class has it.
private fun ClassDef.only(field: FieldReference): String {
    if (field.definingClass != type || fields.count { it.name == field.name } != 1) fail("${field.name} is not the only one in $type")
    return field.name
}

private fun ClassDef.only(method: MethodReference): String {
    if (method.definingClass != type || methods.count { it.name == method.name && it.parameterTypes.isEmpty() } != 1) fail("$method is not the only one in $type")
    return method.name
}

private fun Method.code(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()
private fun Method.parameters() = parameterTypes.map { it.toString() }
private fun Instruction.string(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.method(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.field(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun FieldReference.isIn(owner: ClassDef, called: String) = definingClass == owner.type && name == called

// The registers an instruction of one or two registers names; enough for the short way from the sharpness to its switch.
private fun Instruction.registersNamed(): List<Int> = when (this) {
    is TwoRegisterInstruction -> listOf(registerA, registerB)
    is OneRegisterInstruction -> listOf(registerA)
    else -> emptyList()
}
