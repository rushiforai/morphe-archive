package app.morphe.patches.torque.network

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.torque.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.torque.shared.Constants.COMPATIBILITY_TORQUE_PRO
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/DisableTelemetryPatch;"

/** The defaults of the web upload URL, which point at Torque's servers, and what replaces them. */
private val UPLOAD_URL_STRINGS = mapOf(
    "http://in.torque-bhp.com/torque.php" to "",
    "http://in.torque-bhp.com" to "",
    // Ends the summary of the URL setting, after "default:".
    " http://in.torque-bhp.com" to " none, enter your own",
)

/** Starts the query of a map tile from Torque's tile servers. */
private const val MAP_TILE_QUERY = "?z="

@Suppress("unused")
val disableTelemetryPatch = bytecodePatch(
    name = "Disable telemetry",
    description = "Allows connections to the Wi-Fi adapter, OpenStreetMap, theme downloads and a custom " +
            "website if you enter one. Disables all other network access, including torque-bhp.com and " +
            "ian-hawkins.com (update checks, optional tracking, etc.), social media and OpenStreetMap track " +
            "uploads (not working anyway), and anything else. Dashboard map now loads its tiles from " +
            "OpenStreetMap instead of Torque's servers.",
) {
    compatibleWith(COMPATIBILITY_TORQUE_PRO)

    dependsOn(networkHookPatch)

    execute {
        val callers = mutableListOf<Method>()
        classDefForEach { classDef ->
            classDef.methods.filterTo(callers) { method ->
                method.implementation?.instructions?.any {
                    it.opcode == Opcode.CONST_STRING &&
                            ((it as ReferenceInstruction).reference as StringReference).string in UPLOAD_URL_STRINGS
                } == true
            }
        }

        var replaced = 0
        callers.forEach { caller ->
            mutableClassDefBy(caller.definingClass).methods.single {
                it.name == caller.name && it.returnType == caller.returnType &&
                        it.parameterTypes.map(CharSequence::toString) == caller.parameterTypes.map(CharSequence::toString)
            }.apply {
                implementation!!.instructions.forEachIndexed { index, instruction ->
                    if (instruction.opcode != Opcode.CONST_STRING) return@forEachIndexed
                    val string = ((instruction as ReferenceInstruction).reference as StringReference).string
                    val replacement = UPLOAD_URL_STRINGS[string] ?: return@forEachIndexed
                    val register = (instruction as OneRegisterInstruction).registerA
                    replaceInstruction(index, "const-string v$register, \"$replacement\"")
                    replaced++
                }
            }
        }
        check(replaced >= 3) { "Expected the web upload URL defaults, found $replaced" }

        // The dashboard map loads its tiles through Torque's servers. Loads them from OpenStreetMap.
        val mapTiles = mutableListOf<Method>()
        classDefForEach { classDef ->
            classDef.methods.filterTo(mapTiles) { method ->
                method.returnType == "Ljava/lang/String;" && method.implementation?.instructions?.any {
                    it.opcode == Opcode.CONST_STRING &&
                            ((it as ReferenceInstruction).reference as StringReference).string == MAP_TILE_QUERY
                } == true
            }
        }
        check(mapTiles.size == 1) { "Expected one map tile URL method, found ${mapTiles.size}" }
        mapTiles.single().let { method ->
            mutableClassDefBy(method.definingClass).methods.single {
                it.name == method.name && it.parameterTypes.map(CharSequence::toString) ==
                        method.parameterTypes.map(CharSequence::toString)
            }.apply {
                implementation!!.instructions.withIndex()
                    .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                    .reversed()
                    .forEach { (index, instruction) ->
                        val register = (instruction as OneRegisterInstruction).registerA
                        addInstructions(
                            index,
                            """
                                invoke-static { v$register }, $EXTENSION_CLASS->mapTileUrl(Ljava/lang/String;)Ljava/lang/String;
                                move-result-object v$register
                            """
                        )
                    }
            }
        }

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
