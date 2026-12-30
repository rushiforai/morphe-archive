// Based on d0nj/morphe-patches (GPL-3.0), https://github.com/d0nj/morphe-patches:
// patches/src/main/kotlin/app/d0nj/patches/niagara/WeatherProviderPatch.kt.
// Modified for Heval's Morphe Patches on 2026-12-20: re-anchored, Open-Meteo only.

package app.template.patches.niagara.weather

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.shared.Constants.COMPATIBILITY_NIAGARA
import app.template.patches.shared.addInstructionsWithLabelsChecked
import app.morphe.patcher.util.getFreeRegisterProvider
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val EXTENSION = "Lapp/template/extension/niagara/OpenMeteoWeather;"

// Kept by kotlinx.serialization: the repository's store method parses the body with its serializer.
private const val WEATHER_RESPONSE = "Lbitpit/launcher/backend/weather/model/WeatherResponse;"

/**
 * Niagara gets the weather tile's forecast from its own server ("weather2"), which needs a signed-in
 * Niagara account: without one the fetch throws NoWeatherDataException("st missing") before any
 * request. This patch serves the same response from Open-Meteo (free, no key):
 *
 * At the start of the fetch case, on its first run (coroutine label 0), the place Niagara already
 * resolved (the location object's latitude and longitude floats) goes to the extension, which
 * requests Open-Meteo and re-encodes the answer as Niagara's WeatherResponse JSON. The extension then
 * runs the stock success path on it, by name and inside a try: the repository's store(String, now)
 * parse, whose result is returned, and the write to the "weather2" cache file. When the extension
 * returns null (no network, Open-Meteo error, or a parse error in a newer Niagara) the fetch continues
 * with Niagara's own request, as stock.
 *
 * The weather tile itself is a Pro feature; with a free account it needs Enable Premium.
 */
@Suppress("unused")
val customWeatherProviderPatch = bytecodePatch(
    name = "Custom weather provider",
    description = "Gets the weather tile's forecast from Open-Meteo.com, so it works without a Niagara account. The tile needs Niagara Pro or Enable Premium.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NIAGARA)
    extendWith("extensions/niagara.mpe")

    execute {
        val fetch = WeatherFetchFingerprint.method
        val owner = fetch.definingClass
        val label = "$owner->${fetch.name}"
        val insns = fetch.instructions.toList()

        // 1. The request: "weather2", then String.valueOf(location.<lat float>) for "lat" and the
        // same for "long", both fields of one location class.
        val endpoint = insns.indices.singleOrNull { insns[it].stringValue() == "weather2" }
            ?: throw PatchException("$label: expected one \"weather2\"")
        val latitudeLoad = insns.coordinateLoad("lat", endpoint, label)
        val longitudeLoad = insns.coordinateLoad("long", endpoint, label)
        val latitude = insns[latitudeLoad].field()
        val longitude = insns[longitudeLoad].field()
        if (latitude.definingClass != longitude.definingClass || latitude == longitude) {
            throw PatchException("$label: lat $latitude and long $longitude are not two fields of one class")
        }
        val locationType = latitude.definingClass

        // The location object: iget-object vL, this.<field>; check-cast vL, <location class>,
        // the last write of the register the latitude is read from.
        val locationRegister = (insns[latitudeLoad] as TwoRegisterInstruction).registerB
        val locationCast = (latitudeLoad - 1 downTo 0).first { insns[it].writes(locationRegister) }
        val locationLoad = locationCast - 1
        if (insns[locationCast].opcode != Opcode.CHECK_CAST || insns[locationCast].typeValue() != locationType ||
            insns[locationLoad].opcode != Opcode.IGET_OBJECT || insns[locationLoad].field().definingClass != owner ||
            (insns[locationLoad] as TwoRegisterInstruction).registerA != locationRegister
        ) {
            throw PatchException("$label: the location is not a cast field of the coroutine")
        }
        val locationField = insns[locationLoad].field()

        // 2. The success path after the request: store(String, long) on the repository (it parses
        // WeatherResponse), then the (String)V write of the same body to the "weather2" cache file.
        val storeIndex = (longitudeLoad until insns.size).firstOrNull { index ->
            val call = insns[index].methodRef()
            insns[index].opcode == Opcode.INVOKE_VIRTUAL && call != null &&
                call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "J") && call.returnType.startsWith("L")
        } ?: throw PatchException("$label: no store(String, long) call after the request")
        val store = insns[storeIndex].methodRef()!!
        val repositoryType = store.definingClass
        val storeBody = classDefBy(repositoryType).methods.single {
            it.name == store.name && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;", "J")
        }.implementation?.instructions?.toList().orEmpty()
        if (storeBody.none { it.anyReference()?.contains(WEATHER_RESPONSE) == true }) {
            throw PatchException("$label: $store does not parse $WEATHER_RESPONSE")
        }
        val persistIndex = storeIndex + 2
        val persist = insns.getOrNull(persistIndex)?.methodRef()
        if (insns[storeIndex + 1].opcode != Opcode.MOVE_RESULT_OBJECT || insns[persistIndex].opcode != Opcode.INVOKE_VIRTUAL ||
            persist?.definingClass != repositoryType || persist.returnType != "V" ||
            persist.parameterTypes.map(CharSequence::toString) != listOf("Ljava/lang/String;") ||
            (insns[persistIndex] as FiveRegisterInstruction).registerD != (insns[storeIndex] as FiveRegisterInstruction).registerD
        ) {
            throw PatchException("$label: the parsed body is no longer written to the cache right after $store")
        }
        val persistBody = classDefBy(repositoryType).methods.single {
            it.name == persist.name && it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/lang/String;") && it.returnType == "V"
        }.implementation?.instructions?.toList().orEmpty()
        if (persistBody.none { it.stringValue() == "weather2" }) {
            throw PatchException("$label: $persist does not write the \"weather2\" cache file")
        }

        // 3. The insertion point: the fetch case starts right after the merged class's case switch with
        // iget-object vR, this.<field>; check-cast vR, <repository>. Next the case reads its coroutine
        // label (iget-int of a field of the class) and branches on it (if-eqz: first run).
        val dispatch = insns.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }
        if (dispatch !in 0 until endpoint) throw PatchException("$label: no case switch before the request")
        val repositoryCast = (dispatch + 1 until endpoint).firstOrNull { index ->
            insns[index].opcode == Opcode.CHECK_CAST && insns[index].typeValue() == repositoryType &&
                insns[index - 1].opcode == Opcode.IGET_OBJECT && insns[index - 1].field().definingClass == owner &&
                (insns[index - 1] as TwoRegisterInstruction).registerA == (insns[index] as OneRegisterInstruction).registerA
        } ?: throw PatchException("$label: the fetch case does not load the repository $repositoryType first")
        if (repositoryCast != dispatch + 2) throw PatchException("$label: the repository load is not the first thing in the fetch case")
        val repositoryRegister = (insns[repositoryCast] as OneRegisterInstruction).registerA
        val insertAt = repositoryCast + 1
        val labelLoad = (insertAt until minOf(insertAt + 4, endpoint)).firstOrNull { index ->
            insns[index].opcode == Opcode.IGET && insns[index].field().let { it.definingClass == owner && it.type == "I" } &&
                insns[index + 1].opcode == Opcode.IF_EQZ &&
                (insns[index + 1] as OneRegisterInstruction).registerA == (insns[index] as TwoRegisterInstruction).registerA
        } ?: throw PatchException("$label: the fetch case does not branch on its coroutine label")
        val labelField = insns[labelLoad].field()

        // 4. Four consecutive scratch registers (4-bit, for the invoke) that are dead where the
        // stock code continues, including in catch handlers.
        if (repositoryRegister > 15) throw PatchException("$label: the repository is in v$repositoryRegister, above v15")
        val live = fetch.getFreeRegisterProvider(insertAt, 1).getUsedAndUnAvailableRegisters()
        val registerCount = fetch.implementation!!.registerCount
        val base = (0..12).firstOrNull { b ->
            b + 3 < registerCount - 2 && (b..b + 3).none { it in live || it == repositoryRegister }
        } ?: throw PatchException("$label: no four free registers below v16 at $insertAt (live $live)")
        val (vA, vB, vC, vD) = listOf("v$base", "v${base + 1}", "v${base + 2}", "v${base + 3}")

        // 5. On the first run the extension gets the forecast for (lat, lon) and runs the stock store and cache
        // write by name inside a try (the patcher cannot add a catch block here, and stock catches parse errors):
        // the parsed result is returned; null (no network, Open-Meteo or parse error) falls through to stock.
        fetch.addInstructionsWithLabelsChecked(
            insertAt,
            """
                move-object/from16 $vA, p0
                iget $vB, $vA, $labelField
                if-nez $vB, :heval_stock
                iget-object $vA, $vA, $locationField
                check-cast $vA, $locationType
                iget $vB, $vA, $latitude
                iget $vC, $vA, $longitude
                const-string $vA, "${store.name}"
                const-string $vD, "${persist.name}"
                invoke-static { v$repositoryRegister, $vB, $vC, $vA, $vD }, $EXTENSION->forecastStored(Ljava/lang/Object;FFLjava/lang/String;Ljava/lang/String;)Ljava/lang/Object;
                move-result-object $vA
                if-eqz $vA, :heval_stock
                return-object $vA
            """,
            ExternalLabel("heval_stock", fetch.getInstruction(insertAt)),
        )
    }
}

private fun Instruction.stringValue(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun Instruction.typeValue(): String? = ((this as? ReferenceInstruction)?.reference as? TypeReference)?.type

private fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference

private fun Instruction.field(): FieldReference =
    (this as? ReferenceInstruction)?.reference as? FieldReference ?: throw PatchException("$opcode has no field reference")

private fun Instruction.anyReference(): String? = (this as? ReferenceInstruction)?.reference?.toString()

private fun Instruction.writes(register: Int): Boolean = opcode.setsRegister() && (this as? OneRegisterInstruction)?.registerA == register

/**
 * Index of the float field load for request parameter [key]: `iget vF, vLocation, <float>;
 * invoke-static {vF}, String.valueOf(F); move-result-object; const-string "<key>"` (1.16.41), or the
 * older `const-string "<key>"; iget vF, ...`.
 */
private fun List<Instruction>.coordinateLoad(key: String, after: Int, label: String): Int {
    val index = (after until size).singleOrNull { this[it].stringValue() == key }
        ?: throw PatchException("$label: expected one \"$key\" after the endpoint")
    val load = when {
        getOrNull(index - 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            getOrNull(index - 2)?.methodRef()?.toString() == "Ljava/lang/String;->valueOf(F)Ljava/lang/String;" -> index - 3
        getOrNull(index + 1)?.opcode == Opcode.IGET -> index + 1
        else -> -1
    }
    val field = (getOrNull(load) as? ReferenceInstruction)?.reference as? FieldReference
    if (getOrNull(load)?.opcode != Opcode.IGET || field?.type != "F") {
        throw PatchException("$label: \"$key\" is not a float field of the location")
    }
    return load
}
