package io.github.luckylunch6727.twitch.patches.ads.video

import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import io.github.luckylunch6727.twitch.patches.misc.settings.settingsPatch
import io.github.luckylunch6727.twitch.patches.shared.Constants.ADBLOCKER_CLASS
import io.github.luckylunch6727.twitch.patches.shared.Constants.ADBLOCK_HTTP_CLIENT_CLASS
import io.github.luckylunch6727.twitch.patches.shared.Constants.COMPATIBILITY_TWITCH
import io.github.luckylunch6727.twitch.patches.shared.Constants.EXTENSION_PACKAGE
import io.github.luckylunch6727.twitch.patches.shared.enableFeature
import io.github.luckylunch6727.twitch.patches.shared.sharedExtensionPatch

/** Host of the ad API that the app asks which ads to show. */
private const val AD_HOST = "edge.ads.twitch.tv"

private const val HTTP_CLIENT_TYPE = "Lcom/amazonaws/ivs/net/HttpClient;"

/**
 * The work is done by the extension. This patch gives it the playlists:
 * the HTTP client of the video player is wrapped, so every playlist goes through the extension
 * before the player reads it. The addresses of the ad API are also passed through the extension,
 * so it can make those requests fail.
 */
@Suppress("unused")
val blockVideoAdsPatch = bytecodePatch(
    name = "Block video ads",
    description = "Removes ads from live streams. Loads the stream without ads when ads start, " +
        "or removes the ad segments. Can be configured in the app settings menu.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_TWITCH)

    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        enableFeature("adblock")

        // Wrap the client that the player creates.
        HttpClientFactoryCreateFingerprint.method.apply {
            val returnIndices = implementation!!.instructions.withIndex()
                .filter { it.value.opcode == Opcode.RETURN_OBJECT }
                .map { it.index }
            if (returnIndices.isEmpty()) throw PatchException("No return in HttpClientFactory.create")

            returnIndices.asReversed().forEach { index ->
                val register = getInstruction<OneRegisterInstruction>(index).registerA
                // Replaced, not inserted before, so branches to the return also reach the hook.
                replaceInstruction(
                    index,
                    "invoke-static/range { v$register .. v$register }, " +
                        "$ADBLOCK_HTTP_CLIENT_CLASS->wrap($HTTP_CLIENT_TYPE)$HTTP_CLIENT_TYPE",
                )
                addInstructions(
                    index + 1,
                    """
                        move-result-object v$register
                        return-object v$register
                    """,
                )
            }
        }

        // Pass every address of the ad API through the extension (Retrofit base URLs and
        // the addresses built for ad requests).
        var patched = 0
        classDefByStrings(AD_HOST, StringComparisonType.CONTAINS).filter { classDef ->
            // Not the extension: its own copy of the host (the list of blocked hosts) must stay
            // as it is, or the extension would call itself without end.
            !classDef.type.startsWith("$EXTENSION_PACKAGE/") && classDef.type != ADBLOCK_HTTP_CLIENT_CLASS
        }.forEach { classDef ->
            mutableClassDefBy(classDef).methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach
                val indices = instructions.withIndex().filter { (_, instruction) ->
                    (instruction.opcode == Opcode.CONST_STRING || instruction.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((instruction as ReferenceInstruction).reference as StringReference).string.contains(AD_HOST)
                }.map { it.index }

                indices.asReversed().forEach { index ->
                    val register = method.getInstruction<OneRegisterInstruction>(index).registerA
                    method.addInstructions(
                        index + 1,
                        """
                            invoke-static/range { v$register .. v$register }, $ADBLOCKER_CLASS->adServerUrl(Ljava/lang/String;)Ljava/lang/String;
                            move-result-object v$register
                        """,
                    )
                    patched++
                }
            }
        }
        if (patched == 0) throw PatchException("No address of the ad API found")
    }
}
