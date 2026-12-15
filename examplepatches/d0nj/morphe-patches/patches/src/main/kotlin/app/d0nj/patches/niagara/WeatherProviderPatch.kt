package app.d0nj.patches.niagara

import app.d0nj.patches.niagara.Constants.COMPATIBILITY_NIAGARA
import app.d0nj.patches.shared.childElements
import app.d0nj.patches.shared.elementByName
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

private const val ADAPTER_OPEN_METEO = "Lapp/d0nj/extension/niagara/OpenMeteoWeather;"
private const val ADAPTER_BREEZY_WEATHER = "Lapp/d0nj/extension/niagara/BreezyWeather;"
private const val ADAPTER_MET_NORWAY = "Lapp/d0nj/extension/niagara/MetNorwayWeather;"
private const val PROVIDER_BREEZY_WEATHER = "breezy-weather"
private const val PROVIDER_MET_NORWAY = "met-norway"
private const val BREEZY_LOCATION_NOTICE = "Niagara uses the nearest saved Breezy Weather location to your selection. " +
    "If none is nearby, it uses Breezy Weather’s current location when available."
private val STORE_PARAMS = listOf("Ljava/lang/String;", "J")

private object WeatherFetchFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    strings = listOf("weather2", "lat", "long"),
)

@Suppress("unused")
val weatherProviderPatch = bytecodePatch(
    name = "Custom weather provider",
    description = "Serves the at-a-glance weather tile without a Niagara account, " +
        "using Open-Meteo, MET Norway or Breezy Weather. Breezy Weather needs version 6.1.0 or " +
        "newer with at least one location, and Niagara must be granted the \"Read Breezy Weather " +
        "data\" permission from Niagara's app info → Permissions screen. $BREEZY_LOCATION_NOTICE",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NIAGARA)

    extendWith("extensions/extension.mpe")

    val weatherProviderOption by stringOption(
        key = "weatherProvider",
        default = "open-meteo",
        values = mapOf(
            "Open-Meteo" to "open-meteo",
            "MET Norway" to PROVIDER_MET_NORWAY,
            "Breezy Weather" to PROVIDER_BREEZY_WEATHER,
        ),
        title = "Weather provider",
        description = "Source for the at-a-glance tile's forecast. Open-Meteo and MET Norway " +
            "work out of the box. Breezy Weather reads your installed Breezy Weather app (6.1.0+, " +
            "at least one location) — grant Niagara the Breezy Weather read permission from " +
            "Niagara's app info → Permissions.",
        required = true,
    )

    dependsOn(
        resourcePatch {
            execute {
                val providerName = when (weatherProviderOption) {
                    PROVIDER_BREEZY_WEATHER -> "Breezy Weather"
                    PROVIDER_MET_NORWAY -> "MET Norway"
                    else -> "Open-Meteo"
                }
                document("res/values/strings.xml").use { strings ->
                    strings.elementByName("open_weather").textContent = providerName
                    if (weatherProviderOption == PROVIDER_BREEZY_WEATHER) {
                        strings.elementByName("weather_location_notice").textContent = BREEZY_LOCATION_NOTICE
                    }
                }

                if (weatherProviderOption != PROVIDER_BREEZY_WEATHER) return@execute

                for (directory in get("res").listFiles().orEmpty()) {
                    if (!directory.name.startsWith("values-")) continue
                    val file = directory.resolve("strings.xml")
                    if (!file.isFile || !file.readText().contains("weather_location_notice")) continue
                    document("res/${directory.name}/strings.xml").use { strings ->
                        val root = strings.documentElement
                        val notice = root.childElements().firstOrNull {
                            it.getAttribute("name") == "weather_location_notice"
                        }
                        if (notice != null) root.removeChild(notice)
                    }
                }

                document("AndroidManifest.xml").use { manifest ->
                    val root = manifest.documentElement

                    val hasPermission = manifest.getElementsByTagName("uses-permission")
                        .let { nodes ->
                            (0 until nodes.length).any { i ->
                                nodes.item(i).attributes?.getNamedItem("android:name")?.nodeValue ==
                                    "org.breezyweather.READ_PROVIDER"
                            }
                        }
                    if (!hasPermission) {
                        val permission = manifest.createElement("uses-permission")
                        permission.setAttribute("android:name", "org.breezyweather.READ_PROVIDER")
                        root.appendChild(permission)
                    }

                    val queries = manifest.getElementsByTagName("queries").item(0)
                        ?: manifest.createElement("queries").also { root.appendChild(it) }
                    val hasPackage = queries.childNodes
                        .let { nodes ->
                            (0 until nodes.length).any { i ->
                                (nodes.item(i) as? org.w3c.dom.Element)
                                    ?.getAttribute("android:name") == "org.breezyweather"
                            }
                        }
                    if (!hasPackage) {
                        val packageNode = manifest.createElement("package")
                        packageNode.setAttribute("android:name", "org.breezyweather")
                        queries.appendChild(packageNode)
                    }
                }
            }
        },
    )

    execute {
        val fetch = WeatherFetchFingerprint.matchAll().singleOrNull()
            ?: throw PatchException("Expected one Niagara weather fetch coroutine")
        val adapter = when (weatherProviderOption) {
            PROVIDER_BREEZY_WEATHER -> ADAPTER_BREEZY_WEATHER
            PROVIDER_MET_NORWAY -> ADAPTER_MET_NORWAY
            else -> ADAPTER_OPEN_METEO
        }
        fetch.method.redirectFetchToAdapter(adapter)
    }
}

private fun MutableMethod.redirectFetchToAdapter(adapter: String) {
    val body = instructions
    val dispatch = body.indexOfFirst { it.opcode == Opcode.PACKED_SWITCH }
    if (dispatch < 0 || implementation!!.registerCount < 6) {
        throw PatchException("Unsupported Niagara weather coroutine layout")
    }
    val branch = body.drop(dispatch + 1).takeWhile { it.opcode != Opcode.RETURN_OBJECT }
    val repository = branch.captureType(0, definingClass)
        ?: throw PatchException("Expected weather repository after dispatch")
    val endpoint = branch.indexOfFirst { it.stringValue() == "weather2" }
    if (endpoint < 0) throw PatchException("Weather fetch is not the switch fall-through")

    val request = branch.drop(endpoint + 1)
    val latitude = request.coordinateField("lat")
    val longitude = request.coordinateField("long")
    if (latitude.definingClass != longitude.definingClass || latitude == longitude) {
        throw PatchException("Inconsistent Niagara coordinate fields")
    }
    val coordinatesType = latitude.definingClass
    val capture = (2 until endpoint).singleOrNull { branch.captureType(it, definingClass) == coordinatesType }
        ?: throw PatchException("Expected one Niagara coordinates capture")
    val coordinates = (branch[capture] as ReferenceInstruction).reference as FieldReference
    val store = request.filter { it.opcode == Opcode.INVOKE_VIRTUAL }
        .map { (it as ReferenceInstruction).reference as MethodReference }
        .singleOrNull {
            it.definingClass == repository && it.parameterTypes == STORE_PARAMS && it.returnType.startsWith("L")
        } ?: throw PatchException("Expected one weather store call in the fetch branch")

    val repositoryRegister = (branch.first() as TwoRegisterInstruction).registerA
    addInstructions(
        dispatch + 3,
        """
            move-object v0, v$repositoryRegister
            move-object/from16 v1, p0
            iget-object v1, v1, $coordinates
            check-cast v1, $coordinatesType
            iget v2, v1, $latitude
            iget v3, v1, $longitude
            invoke-static {v2, v3}, $adapter->forecast(FF)Ljava/lang/String;
            move-result-object v1
            invoke-static {v1}, $adapter->requireForecast(Ljava/lang/String;)Ljava/lang/String;
            move-result-object v1
            invoke-static {}, Ljava/lang/System;->currentTimeMillis()J
            move-result-wide v2
            invoke-virtual {v0, v1, v2, v3}, $store
            move-result-object v0
            return-object v0
        """.trimIndent(),
    )
}

private fun List<Instruction>.captureType(index: Int, owner: String): String? {
    val load = getOrNull(index) ?: return null
    val cast = getOrNull(index + 1) ?: return null
    if (load.opcode != Opcode.IGET_OBJECT || cast.opcode != Opcode.CHECK_CAST) return null
    if ((load as TwoRegisterInstruction).registerA != (cast as OneRegisterInstruction).registerA) return null
    val field = (load as ReferenceInstruction).reference as FieldReference
    if (field.definingClass != owner) return null
    return ((cast as ReferenceInstruction).reference as TypeReference).type
}

private fun Instruction.stringValue(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun List<Instruction>.coordinateField(key: String): FieldReference {
    val index = indices.singleOrNull { this[it].stringValue() == key }
        ?: throw PatchException("Expected one $key parameter in the weather request")
    // Niagara 1.16.41 converts the float to a string before loading the parameter key.
    val conversion = (getOrNull(index - 2) as? ReferenceInstruction)?.reference as? MethodReference
    val load = when {
        getOrNull(index + 1)?.opcode == Opcode.IGET -> this[index + 1]
        getOrNull(index - 1)?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            getOrNull(index - 2)?.opcode == Opcode.INVOKE_STATIC &&
            conversion.toString() == "Ljava/lang/String;->valueOf(F)Ljava/lang/String;" -> getOrNull(index - 3)
        else -> null
    }
    val field = (load as? ReferenceInstruction)?.reference as? FieldReference
    if (load?.opcode != Opcode.IGET || field?.type != "F") {
        throw PatchException("Expected a float field for weather parameter $key")
    }
    return field
}
