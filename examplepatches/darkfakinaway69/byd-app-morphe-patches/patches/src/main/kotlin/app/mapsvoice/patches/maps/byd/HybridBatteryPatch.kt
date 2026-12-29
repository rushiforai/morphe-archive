package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.maps.mapsMethodsWhere
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.maps.stringRef
import app.mapsvoice.patches.settings.addToBydSettings
import app.mapsvoice.patches.maps.fieldRef
import app.mapsvoice.patches.maps.methodRef
import app.mapsvoice.patches.maps.registerList
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import java.util.logging.Logger

// Maps' own electric-car planner for a BYD plug-in hybrid (owner, 2026-12-19: only the stock planner's look and
// elements). Three parts, each in BYD Settings → EV/Hybrid (Off, EV or Hybrid):
// - the car's battery for Maps' planner (EnergyFeedHooks.kt): Maps sees an electric car and reads its energy model from
//   this app, built from what BYD Destroyer Services says (get_arrivals);
// - Hybrid: battery and fuel on arrival as Services says. Maps shows every battery-on-arrival percentage
//   (guidance card, stops, search and place rows) through one value, BatteryOnArrivalInfo, made by one constructor taking
//   the icon and the percentage text first; at its end the text passes through HybridBattery.arrivalText. Found by its
//   toString ("BatteryOnArrivalInfo(icon="). With the fuel beside it the battery comes first, with an icon of its own, and
//   Maps' icon (which it draws after the text) is left out: Maps' layouts skip a missing one, and only the value's
//   hashCode needs it (learned from fangkampanat's Battery icon patch, GPLv3), so that one call becomes null-safe;
// - Hybrid: no automatic charging stops unless chosen (ChargingStopsHooks.kt), and then no battery alert either,
//   which the guidance voice reads aloud (BatteryAlertHooks.kt), unless the fuel doesn't last: then it is about the fuel;
// - Hybrid: a figure on far trips too, no "Charging required" and no "End of battery range" (BatteryFigureHooks.kt);
// - the search card's shortcut: fuel stations or charging stations, as chosen (StationShortcutHooks.kt);
// - Hybrid: the place card's "Arrive with" / "Return with" sentences too (ArrivalSentenceHooks.kt).
// Not for use with another patch that feeds the same planner. Anything not found fails the patch.

private const val HYBRID_BATTERY = "Lapp/mapsvoice/extension/maps/byd/HybridBattery;"
private const val INFO_TITLE = "BatteryOnArrivalInfo(icon="
private const val CHAR_SEQUENCE = "Ljava/lang/CharSequence;"
private const val OBJECT = "Ljava/lang/Object;"
private const val PERCENT_TEXT = ", percentText="
private const val SERVICES_PACKAGE = "com.gil.byd.destroyer.services"

private val logger = Logger.getLogger("app.mapsvoice.patches.maps.byd.HybridBatteryPatch")

@Suppress("unused")
val hybridBatteryPatch = patch(
    name = "BYD battery planner",
    description = "Maps' own electric-car planner (battery on arrival, charging) with the car's battery and battery size " +
        "from BYD Destroyer Services. Automatically follows Full EV or Hybrid from Services (for hybrids, battery on arrival " +
        "stops at the level the car keeps, and Maps adds no charging stops unless chosen). " +
        "Off, Google Maps original, or BYD Destroyer Services in BYD Settings → EV/Hybrid. " +
        "Don't use it with another patch that feeds Maps the battery.",
) {
    compatibleWith(COMPATIBILITY_MAPS_AUTOMOTIVE)
    extendWith("extensions/extension.mpe")

    execute {
        var applicationClass: String? = null
        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").first()
            val name = application.attribute("android:name")
            val pkg = manifest.root.attribute("package") ?: ""
            applicationClass = name?.let { "L" + (if (it.startsWith(".")) pkg + it else it).replace('.', '/') + ";" }
            val authority = pkg + ENERGY_AUTHORITY_SUFFIX
            if (application.elements("provider").any { authority in (it.attribute("android:authorities") ?: "").split(';') }) {
                throw PatchException("The energy-model authority $authority is already declared")
            }
            application.appendChild("provider") {
                setAttribute("android:name", ENERGY_PROVIDER)
                setAttribute("android:authorities", authority)
                setAttribute("android:exported", "false")
            }
            // Android 11+ hides apps Maps doesn't declare.
            val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
            if (queries.elements("package").none { it.attribute("android:name") == SERVICES_PACKAGE }) {
                queries.appendChild("package") { setAttribute("android:name", SERVICES_PACKAGE) }
            }
        }
        addToBydSettings(HYBRID_BATTERY)
        feedEnergyModel(applicationClass ?: throw PatchException("Maps' manifest names no Application"))
        passChargingStops(HYBRID_BATTERY)
        chooseStationShortcuts(HYBRID_BATTERY)
        passArrivalSentences(HYBRID_BATTERY)
        passAlertTexts(HYBRID_BATTERY)
        silenceBatteryAlerts(HYBRID_BATTERY, passBatteryFigures(HYBRID_BATTERY))
        passRangeEnd(HYBRID_BATTERY)
        val classes = mutableSetOf<String>()
        mapsMethodsWhere { it.stringRef()?.startsWith(INFO_TITLE) == true }.forEach { classes += it.first.type }
        val type = classes.singleOrNull()
            ?: throw PatchException("Expected one class with '$INFO_TITLE', found $classes")
        val found = mutableListOf<Pair<ClassDef, Method>>()
        classDefForEach { classDef ->
            if (classDef.type != type) return@classDefForEach
            classDef.methods.filter { it.name == "<init>" }.forEach { found += classDef to it }
        }
        val (classDef, method) = found.singleOrNull()
            ?: throw PatchException("Expected one $type constructor, found ${found.size}")
        val parameters = method.parameterTypes.map(CharSequence::toString)
        // The icon (an object) first, the text second: p0 this, p1 icon, p2 text.
        if (parameters.size < 2 || parameters[0].length < 2 || !parameters[0].startsWith("L") || parameters[1] != CHAR_SEQUENCE) {
            throw PatchException("$type constructor ($parameters) does not take the icon and the text first")
        }
        val iconType = parameters[0]
        // The two fields, as toString reads them after its labels.
        val toString = classDef.methods.singleOrNull { it.name == "toString" && it.parameterTypes.isEmpty() }
            ?.implementation?.instructions?.toList() ?: throw PatchException("$type has no toString")
        fun fieldAfter(label: String): FieldReference {
            val at = toString.indexOfFirst { it.stringRef()?.startsWith(label) == true }
            if (at < 0) throw PatchException("$type's toString lacks '$label'")
            return toString.drop(at + 1).firstOrNull { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.definingClass == type }
                ?.fieldRef() ?: throw PatchException("$type's toString reads no field after '$label'")
        }
        val icon = fieldAfter(INFO_TITLE)
        val text = fieldAfter(PERCENT_TEXT)
        if (text.type != CHAR_SEQUENCE || icon.type != iconType) {
            throw PatchException("$type: the icon $icon and text $text don't match the constructor ($parameters)")
        }
        // At the end of the constructor, after Maps stored both: the text passes through HybridBattery and is stored
        // again. p1 and p2 are free by then.
        // iget/iput reach registers up to v15 only: p2 must be one of them.
        val parameterRegisters = parameters.sumOf { if (it == "J" || it == "D") 2 else 1 } + 1
        val p2 = method.implementation!!.registerCount - parameterRegisters + 2
        if (p2 > 15) throw PatchException("$type's constructor: its text arrives in v$p2, out of reach")
        val ctor = mutable(classDef, method)
        val returns = ctor.implementation!!.instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
        if (returns.isEmpty()) throw PatchException("$type's constructor has no return")
        for (at in returns.reversed()) {
            ctor.addInstructionsAtControlFlowLabel(
                at,
                """
                    iget-object p1, p0, $icon
                    iget-object p2, p0, $text
                    invoke-static/range { p1 .. p2 }, $HYBRID_BATTERY->arrivalText($OBJECT$CHAR_SEQUENCE)$CHAR_SEQUENCE
                    move-result-object p2
                    iput-object p2, p0, $text
                    invoke-static/range { p1 .. p2 }, $HYBRID_BATTERY->arrivalIcon($OBJECT$CHAR_SEQUENCE)$OBJECT
                    move-result-object p1
                    check-cast p1, $iconType
                    iput-object p1, p0, $icon
                """,
            )
        }
        allowNoIcon(classDef, icon)
        logger.info("BYD battery planner: battery on arrival in $type's constructor")
    }
}

/** The value's hashCode calls hashCode() on its icon right after reading it: that call becomes Objects.hashCode (none: 0). */
private fun allowNoIcon(classDef: ClassDef, icon: FieldReference) {
    val hash = classDef.methods.singleOrNull { it.name == "hashCode" && it.parameterTypes.isEmpty() && it.returnType == "I" }
        ?: throw PatchException("${classDef.type} has no hashCode")
    val code = hash.implementation?.instructions?.toList() ?: throw PatchException("$hash has no code")
    val read = code.indices.filter {
        code[it].opcode == Opcode.IGET_OBJECT && code[it].fieldRef()?.let { f -> f.definingClass == icon.definingClass && f.name == icon.name } == true
    }.singleOrNull() ?: throw PatchException("$hash does not read the icon once")
    val register = (code[read] as TwoRegisterInstruction).registerA
    val call = code.getOrNull(read + 1)
    val called = call?.methodRef()
    // Already so when another patch has done it.
    if (call?.opcode == Opcode.INVOKE_STATIC && called?.definingClass == "Ljava/util/Objects;" && called.name == "hashCode") return
    if (call?.opcode != Opcode.INVOKE_VIRTUAL || called?.name != "hashCode" || called.parameterTypes.isNotEmpty() ||
        call.registerList() != listOf(register) || register > 15
    ) {
        throw PatchException("$hash does not call hashCode() on the icon right after reading it")
    }
    mutable(classDef, hash).replaceInstruction(read + 1, "invoke-static { v$register }, Ljava/util/Objects;->hashCode(Ljava/lang/Object;)I")
}
