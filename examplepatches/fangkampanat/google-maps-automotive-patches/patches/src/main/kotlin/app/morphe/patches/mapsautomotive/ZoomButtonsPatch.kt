package app.morphe.patches.mapsautomotive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.util.logging.Logger

// Maps' zoom buttons (+ and -) beside the map. Maps keeps a "zoomButtonsMode" (DISABLED or ENABLED) in its screen state
// and the button column (iaw in 26.11.300005.E) listens to it: the listener (iaq) stores "is ENABLED" in a boolean of the
// column's view model (icy.e) and binds the model's views again (iaw.m, the same call as the model's own icy.a()). The
// group with the buttons takes its visibility from that boolean (icp: iget-boolean, Boolean.valueOf). Nothing in this
// build ever sets DISABLED.
// The patch
// - passes the value the group reads through ZoomButtons.shown, so Maps hides the group as for its own DISABLED mode and
//   gives its room to the rest of the column;
// - adds an interface method to the model that calls the model's own "bind again" method, so a choice in the Settings row
//   applies at once;
// - follows Maps' screens from MapsActivity's onCreate, to put the trip card where the buttons were (TripCardEdge, which
//   finds Maps' views by the ids checked here);
// - adds the "Zoom buttons" row to Maps' Settings;
// - keeps the driver's own zoom until the recenter button (KeptZoomHooks).
// The boolean's other reader (iby) decides about a button that only cars with a rotary controller have; it is left alone.
// Required anchors: a missing or ambiguous one, or another layout of the code, fails the patch.

private const val ZOOM_BUTTONS_CLASS = "Lapp/morphe/extension/mapsautomotive/patches/ZoomButtons;"
private const val ZOOM_MODEL = "Lapp/morphe/extension/mapsautomotive/patches/ZoomButtons\$Model;"
private const val REFRESH_ZOOM_METHOD = "morpheRefreshZoom"
/** The trace of the column's listener being added to the screen state. */
private const val ZOOM_LISTENER_TRACE = "registerZoomButtonsChangeListener"
private val ZOOM_MODES = setOf("DISABLED", "ENABLED")
/** Maps' views that TripCardEdge looks up by name: the cards' holder, the trip card, its menus, the button column. */
private val TRIP_CARD_VIEWS = listOf("overlay_main_view_holder", "status_card_view", "menu_frame_view", "map_interaction_buttons_view")
private const val BOOLEAN_VALUE_OF = "Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;"
private val zoomLogger = Logger.getLogger("app.morphe.patches.mapsautomotive.ZoomButtonsPatch")

private fun Instruction.zoomString() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.zoomField() = (this as? ReferenceInstruction)?.reference as? FieldReference

private fun Instruction.zoomMethod() = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Method.zoomCode(): List<Instruction> = implementation?.instructions?.toList() ?: emptyList()

private fun ClassDef.instanceFields() = fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }

@Suppress("unused")
val zoomButtonsPatch = bytecodePatch(
    name = "Zoom buttons",
    description = "Hides the + and - buttons beside the map and moves the arrival time card to the edge, so more of " +
        "the map shows. The Zoom buttons row in Settings brings the buttons back or leaves the card where it was. " +
        "The zoom you set also stays when you come back to Maps, until you tap the recenter button or start guidance.",
    default = true,
) {
    compatibleWith(compatibility)
    dependsOn(automotiveMicroGPatch)

    execute {
        requireExtensionMethod(ZOOM_BUTTONS_CLASS, "shown", listOf(ZOOM_MODEL, "Z"), "Z")
        requireExtensionMethod(ZOOM_BUTTONS_CLASS, "install", listOf("Landroid/app/Activity;"), "V")
        requireExtensionMethod(ZOOM_BUTTONS_CLASS, "getSettingsTitle", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(ZOOM_BUTTONS_CLASS, "getSettingsSummary", listOf("Landroid/content/Context;"), "Ljava/lang/String;")
        requireExtensionMethod(
            ZOOM_BUTTONS_CLASS, "getSettingsAction",
            listOf("Landroid/content/Context;", "Landroid/view/View;"), "Ljava/lang/Runnable;",
        )
        TRIP_CARD_VIEWS.forEach { resourceId(ResourceType.ID, it) }
        val flag = zoomFlag()
        // Both sites are found before either class changes.
        val (reader, index) = zoomGroupRead(flag)
        passThroughShown(reader, index)
        addZoomRefresh(flag)
        installTripCardEdge()
        keepZoom()
        IncludedFeatures.features += "zoom_buttons"
        IncludedFeatures.settingsRows += ZOOM_BUTTONS_CLASS
    }
}

/** The view model, its "zoom buttons enabled" field, its own "bind my views again" method and the interface binders take. */
private class ZoomFlag(val model: ClassDef, val field: String, val bindAgain: String, val modelInterface: String)

private fun BytecodePatchContext.zoomFlag(): ZoomFlag {
    val columns = mutableListOf<ClassDef>()
    classDefForEach { classDef ->
        if (classDef.type.startsWith("Lapp/morphe/")) return@classDefForEach
        if (classDef.methods.any { method -> method.zoomCode().any { it.zoomString() == ZOOM_LISTENER_TRACE } }) columns += classDef
    }
    val column = columns.singleOrNull()
        ?: throw PatchException("Expected one class with \"$ZOOM_LISTENER_TRACE\", found ${columns.joinToString { it.type }}")
    val held = column.instanceFields().map { it.type }.toSet()

    // The listener: stores into a boolean of a model the column holds, then calls a ()V method of the column.
    data class Store(val field: FieldReference, val update: MethodReference, val modes: Set<String>)
    val stores = mutableListOf<Store>()
    classDefForEach { classDef ->
        if (classDef.type == column.type || classDef.instanceFields().none { it.type == column.type }) return@classDefForEach
        classDef.methods.filter { it.returnType == "V" && it.parameterTypes.isEmpty() }.forEach { method ->
            val code = method.zoomCode()
            code.forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.IPUT_BOOLEAN) return@forEachIndexed
                val field = instruction.zoomField()?.takeIf { it.definingClass in held } ?: return@forEachIndexed
                val update = code.getOrNull(index + 1)?.takeIf { it.opcode == Opcode.INVOKE_VIRTUAL }?.zoomMethod()
                    ?.takeIf { it.definingClass == column.type && it.parameterTypes.isEmpty() && it.returnType == "V" }
                    ?: return@forEachIndexed
                val modes = code.take(index).filter { it.opcode == Opcode.SGET_OBJECT }.mapNotNull { it.zoomField()?.type }.toSet()
                stores += Store(field, update, modes)
            }
        }
    }
    val store = stores.singleOrNull()
        ?: throw PatchException("Expected one zoom button listener for ${column.type}, found ${stores.joinToString { "${it.field}" }}")
    // It compares the mode with one constant of the enum DISABLED, ENABLED.
    val mode = store.modes.singleOrNull()?.let { classDefByOrNull(it) }
        ?: throw PatchException("Expected one mode compared before ${store.field}, found ${store.modes}")
    val names = mode.methods.filter { it.name == "<clinit>" }.flatMap { method -> method.zoomCode().mapNotNull { it.zoomString() } }.toSet()
    if (mode.superclass != "Ljava/lang/Enum;" || names != ZOOM_MODES) throw PatchException("${mode.type} is not the zoom button mode: $names")

    val model = classDefByOrNull(store.field.definingClass) ?: throw PatchException("${store.field.definingClass} is not in the APK")
    val update = column.methods.single { it.name == store.update.name && it.parameterTypes.isEmpty() && it.returnType == "V" }
    val binds = update.zoomCode().filter { it.opcode == Opcode.INVOKE_VIRTUAL }.mapNotNull { it.zoomMethod() }
        .filter { it.parameterTypes.size == 1 && it.parameterTypes[0].toString() in model.interfaces }
    val bind = binds.singleOrNull() ?: throw PatchException("Expected one bind call in $update, found ${binds.joinToString()}")
    val modelInterface = bind.parameterTypes[0].toString()
    // The model's own method for the same call: "binder.bind(this)" and nothing else.
    val own = model.methods.filter { method ->
        val code = method.zoomCode()
        method.returnType == "V" && method.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(method.accessFlags) &&
            code.map { it.opcode } == listOf(Opcode.IGET_OBJECT, Opcode.INVOKE_VIRTUAL, Opcode.RETURN_VOID) &&
            code[1].zoomMethod() == bind && (code[1] as FiveRegisterInstruction).registerD == method.implementation!!.registerCount - 1
    }
    val bindAgain = own.singleOrNull() ?: throw PatchException("Expected one method of ${model.type} that calls $bind, found $own")
    zoomLogger.info("Zoom buttons: column ${column.type}, mode ${mode.type}, flag ${store.field}, bound again by $bindAgain ($bind)")
    return ZoomFlag(model, "${model.type}->${store.field.name}:Z", "${model.type}->${bindAgain.name}()V", modelInterface)
}

// The group's visibility: in a method (model)Object, the flag read and boxed at once.
private fun BytecodePatchContext.zoomGroupRead(flag: ZoomFlag): Pair<Method, Int> {
    val reads = mutableListOf<Pair<Method, Int>>()
    classDefForEach { classDef ->
        classDef.methods.filter { method ->
            method.returnType == "Ljava/lang/Object;" && method.parameterTypes.map { it.toString() } == listOf(flag.modelInterface)
        }.forEach { method ->
            val code = method.zoomCode()
            code.forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.IGET_BOOLEAN) return@forEachIndexed
                val field = instruction.zoomField() ?: return@forEachIndexed
                if ("${field.definingClass}->${field.name}:${field.type}" != flag.field) return@forEachIndexed
                val box = code.getOrNull(index + 1) ?: return@forEachIndexed
                if (memberKey(box) == BOOLEAN_VALUE_OF && box is FiveRegisterInstruction &&
                    box.registerC == (instruction as TwoRegisterInstruction).registerA
                ) {
                    reads += method to index
                }
            }
        }
    }
    return reads.singleOrNull() ?: throw PatchException("Expected one boxed read of ${flag.field}, found ${reads.joinToString { "${it.first}" }}")
}

private fun BytecodePatchContext.passThroughShown(reader: Method, index: Int) {
    val method = mutableMethodOf(reader)
    val code = method.implementation!!.instructions
    val read = code[index] as TwoRegisterInstruction
    if (read.registerA == read.registerB) throw PatchException("The model's register is overwritten by the read in $reader")
    // Inserted code before a branch target would be skipped by that branch.
    if (code[index + 1].location.labels.isNotEmpty()) throw PatchException("The instruction after the read in $reader is a branch target")
    method.addInstructions(
        index + 1,
        """
            invoke-static { v${read.registerB}, v${read.registerA} }, $ZOOM_BUTTONS_CLASS->shown(${ZOOM_MODEL}Z)Z
            move-result v${read.registerA}
        """.trimIndent(),
    )
    zoomLogger.info("Zoom buttons: the group's visibility in $reader at $index goes through ZoomButtons.shown")
}

// The model implements ZoomButtons.Model: morpheRefreshZoom() calls its own method that binds its views again.
private fun BytecodePatchContext.addZoomRefresh(flag: ZoomFlag) {
    val refresh = ImmutableMethod(
        flag.model.type, REFRESH_ZOOM_METHOD, emptyList(), "V",
        AccessFlags.PUBLIC.value or AccessFlags.FINAL.value, null, null, MutableMethodImplementation(1),
    ).toMutable().apply {
        addInstructions(
            0,
            """
                invoke-virtual { p0 }, ${flag.bindAgain}
                return-void
            """.trimIndent(),
        )
    }
    val mutable = mutableClassDefBy(flag.model)
    mutable.interfaces.add(ZOOM_MODEL)
    mutable.methods.add(refresh)
}

// The trip card's place follows Maps' screens from MapsActivity's creation on (the floating window's hook).
private fun BytecodePatchContext.installTripCardEdge() {
    val method = findHierarchyHook(MAIN_CLASS, "Maps activity onCreate") {
        it.name == "onCreate" && it.returnType == "V" &&
            it.parameterTypes.map { type -> type.toString() } == listOf("Landroid/os/Bundle;")
    }
    method.addInstruction(0, "invoke-static/range { p0 .. p0 }, $ZOOM_BUTTONS_CLASS->install(Landroid/app/Activity;)V")
    zoomLogger.info("Zoom buttons: the trip card's place is followed from $method")
}
