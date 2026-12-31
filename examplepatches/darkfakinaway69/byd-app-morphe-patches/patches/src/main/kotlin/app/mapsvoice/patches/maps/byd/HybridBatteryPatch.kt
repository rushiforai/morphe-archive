package app.mapsvoice.patches.maps.byd

import app.mapsvoice.patches.COMPATIBILITY_MAPS_AUTOMOTIVE
import app.mapsvoice.patches.maps.mapsEntryClasses
import app.mapsvoice.patches.maps.mutable
import app.mapsvoice.patches.settings.addToBydSettings
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.iface.ClassDef
import java.util.logging.Logger

// Maps' own electric-car planner for a BYD plug-in hybrid (owner, 2026-12-19: only the stock planner's look and
// elements). Three parts, each in BYD Settings → EV/Hybrid (Off, EV or Hybrid):
// - the car's battery for Maps' planner (EnergyFeedHooks.kt): Maps sees an electric car and reads its energy model from
//   this app, built from what BYD Destroyer Services says (get_arrivals);
// - Hybrid: battery and fuel on arrival as Services says. Maps shows every battery-on-arrival percentage
//   (guidance card, stops, search and place rows) through one value, BatteryOnArrivalInfo. The text in it becomes
//   HybridBattery.onArrival's, and when that has icons of its own (BatteryAndFuel), Maps' icon goes: its layouts do without;
// - Hybrid: no automatic charging stops unless chosen (ChargingStopsHooks.kt), and then no battery alert either,
//   which the guidance voice reads aloud (BatteryAlertHooks.kt), unless the fuel doesn't last: then it is about the fuel;
// - Hybrid: a figure on far trips too, no "Charging required" and no "End of battery range" (BatteryFigureHooks.kt);
// - the search card's shortcut: fuel stations or charging stations, as chosen (StationShortcutHooks.kt);
// - Hybrid: the place card's "Arrive with" / "Return with" sentences too (ArrivalSentenceHooks.kt).
// Not for use with another patch that feeds the same planner. Anything not found fails the patch.

private const val HYBRID_BATTERY = "Lapp/mapsvoice/extension/maps/byd/HybridBattery;"
private const val BATTERY_AND_FUEL = "Lapp/mapsvoice/extension/maps/byd/BatteryAndFuel;"
private const val ON_ARRIVAL = "BatteryOnArrivalInfo(icon="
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
        val application = mapsEntryClasses().application ?: throw PatchException("Maps' manifest names no Application")
        resourceXml("AndroidManifest.xml").use { manifest ->
            val app = manifest.elements("application").first()
            val pkg = manifest.root.attribute("package") ?: ""
            val authority = pkg + ENERGY_AUTHORITY_SUFFIX
            if (app.elements("provider").any { authority in (it.attribute("android:authorities") ?: "").split(';') }) {
                throw PatchException("The energy-model authority $authority is already declared")
            }
            app.appendChild("provider") {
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
        feedEnergyModel(application)
        passChargingStops(HYBRID_BATTERY)
        chooseStationShortcuts(HYBRID_BATTERY)
        passArrivalSentences(HYBRID_BATTERY)
        passAlertTexts(HYBRID_BATTERY)
        silenceBatteryAlerts(HYBRID_BATTERY, passBatteryFigures(HYBRID_BATTERY))
        passRangeEnd(HYBRID_BATTERY)
        showOnArrival()
    }
}

/** At the end of its constructor, Maps' value for the battery on arrival gets the text (and so the icon) to show. */
private fun showOnArrival() {
    val value = mapsClassNaming(ON_ARRIVAL)
    val icon = value.labelled(ON_ARRIVAL)
    val text = value.labelled(PERCENT_TEXT)
    if (text.type != CHAR_SEQUENCE) throw PatchException("$text is no text")
    val constructor = value.methods.single { it.name == "<init>" }
    // smali's short instructions reach v0 to v15; p1 has done its work once the constructor returns.
    if (constructor.parameterTypes.isEmpty() || constructor.implementation!!.registerCount > 16) {
        throw PatchException("${value.type} is made in another way")
    }
    mutable(value, constructor).apply {
        val end = implementation!!.instructions.withIndex().single { it.value.opcode == Opcode.RETURN_VOID }
        if (end.value.location.labels.isNotEmpty()) throw PatchException("${value.type}: there are several ways to its end")
        addInstructionsWithLabels(
            end.index,
            """
                iget-object p1, p0, $text
                invoke-static { p1 }, $HYBRID_BATTERY->onArrival($CHAR_SEQUENCE)$CHAR_SEQUENCE
                move-result-object p1
                iput-object p1, p0, $text
                instance-of p1, p1, $BATTERY_AND_FUEL
                if-eqz p1, :with_icon
                const/4 p1, 0x0
                iput-object p1, p0, $icon
            """,
            ExternalLabel("with_icon", end.value),
        )
    }
    hashByText(value, text)
    logger.info("BYD battery planner: battery on arrival in ${value.type}'s constructor")
}

/** Two equal values have equal texts, and one can now be without an icon, which Maps' own hashCode needs. */
private fun hashByText(value: ClassDef, text: FieldReference) {
    val hash = value.methods.singleOrNull { it.name == "hashCode" && it.parameterTypes.isEmpty() }
        ?: throw PatchException("${value.type} has no hashCode")
    val method = mutable(value, hash)
    if (method.implementation!!.registerCount !in 2..16) throw PatchException("Unexpected registers in $hash")
    method.addInstructions(
        0,
        """
            iget-object v0, p0, $text
            invoke-static { v0 }, Ljava/util/Objects;->hashCode($OBJECT)I
            move-result v0
            return v0
        """,
    )
}
