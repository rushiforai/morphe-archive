package twitchster.patches.twitch

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import twitchster.patches.twitch.Constants.PURPLETV

private const val QUALITY_PREFS = "Ltv/twitch/android/shared/player/VideoQualityPreferences;"
private const val QUALITY = "Ltwitchster/extension/twitch/Quality;"
private const val MANIFEST = "Ltv/twitch/android/models/manifest/ManifestModel;"
private const val ALTERNATE = "Ltv/twitch/android/models/manifest/StreamAlternateModel;"

/**
 * Twitch 18.2 (PurpleTV) keeps the picked stream quality in VideoQualityPreferences: it reads it
 * with SharedPreferences.getString(key, default) in getVideoQualityPref and saves it with
 * Editor.putString(key, value) in saveVideoQualityPref. The key goes through the extension in
 * both, which gives each connection (Wi-Fi, mobile data) its own key.
 */
@Suppress("unused")
val qualityPerNetworkPatch = patch(
    name = "Separate quality for Wi-Fi and mobile data",
    description = "The stream quality you pick is remembered separately on Wi-Fi and on mobile data. " +
        "When a stream does not have it, the highest quality below it is used instead of Auto.",
) {
    compatibleWith(PURPLETV)

    dependsOn(applicationHookPatch)

    execute {
        val prefs = mutableClassDefByOrNull(QUALITY_PREFS) ?: throw PatchException("Quality preferences not found")

        fun hook(methodName: String, call: String, code: (Instruction35c) -> String) {
            val method = prefs.methods.firstOrNull { it.name == methodName }
                ?: throw PatchException("$methodName not found")
            val instructions = method.implementation!!.instructions.toList()
            val at = instructions.indexOfFirst {
                (it.opcode == Opcode.INVOKE_INTERFACE) &&
                    ((it as ReferenceInstruction).reference as MethodReference).name == call
            }
            if (at < 0) throw PatchException("$methodName no longer calls $call")
            method.addInstructions(at, code(instructions[at] as Instruction35c))
        }

        // getString(key, default): registers C = preferences, D = key.
        hook("getVideoQualityPref", "getString") { ins ->
            """
                invoke-static {v${ins.registerC}, v${ins.registerD}}, $QUALITY->readKey(Landroid/content/SharedPreferences;Ljava/lang/String;)Ljava/lang/String;
                move-result-object v${ins.registerD}
            """
        }
        // putString(key, value): registers C = editor, D = key.
        hook("saveVideoQualityPref", "putString") { ins ->
            """
                invoke-static {v${ins.registerD}}, $QUALITY->saveKey(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v${ins.registerD}
            """
        }
        // ManifestModel.getStreamAlternate(name) looks for a quality with exactly that name and
        // otherwise returns null, which plays Auto. Its "return null" (const/4 vN, 0, a jump
        // target) is replaced in place by a call that picks the closest quality the stream has.
        val manifest = mutableClassDefByOrNull(MANIFEST) ?: throw PatchException("Stream manifest not found")
        val pick = manifest.methods.firstOrNull { it.name == "getStreamAlternate" && it.parameterTypes.size == 1 }
            ?: throw PatchException("getStreamAlternate not found")
        val code = pick.implementation!!.instructions.toList()
        val none = code.indices.lastOrNull {
            code[it].opcode == Opcode.CONST_4 && code.getOrNull(it + 1)?.opcode == Opcode.RETURN_OBJECT
        } ?: throw PatchException("getStreamAlternate no longer ends as expected")
        val registers = pick.implementation!!.registerCount
        val self = registers - 2
        val name = registers - 1
        pick.replaceInstruction(none, "invoke-direct {v$self}, $MANIFEST->getStreamAlternates()Ljava/util/List;")
        pick.addInstructions(
            none + 1,
            """
                move-result-object v0
                invoke-static {v0, v$name}, $QUALITY->closest(Ljava/util/List;Ljava/lang/String;)Ljava/lang/Object;
                move-result-object v0
                check-cast v0, $ALTERNATE
                return-object v0
            """,
        )
        enableFeature("enableQualityPerNetwork")
    }
}
