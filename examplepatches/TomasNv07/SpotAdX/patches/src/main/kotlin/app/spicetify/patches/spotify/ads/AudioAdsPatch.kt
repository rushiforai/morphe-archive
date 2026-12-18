package app.spicetify.patches.spotify.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.spicetify.patches.spotify.settings.settingsPatch
import app.spicetify.patches.spotify.spotifyCompatibility
import com.android.tools.smali.dexlib2.Opcode

private const val CLIENT_BASE = "Lcom/spotify/esperanto/esperanto/CoroutineClientBase;"
private const val TRANSPORT = "Lcom/spotify/esperanto/esperanto/CoroutineTransport;"

@Suppress("unused")
val audioAdsPatch = bytecodePatch(
    name = "Block audio ads",
    description = "SpotAdX: turns off Spotify's preroll and stream audio-ad slots and clears queued audio ads. " +
        "Does not change your account type or Free-tier limits. Experimental.",
    default = true,
) {
    compatibleWith(spotifyCompatibility)
    // settingsPatch bundles the extension dex that holds AudioAds.
    dependsOn(settingsPatch)

    execute {
        listOf("Lp/y7a1;", "Lp/v6d1;").forEach { type ->
            val client = classDefByOrNull(type)
                ?: throw PatchException("SpotAdX: missing ads client $type. Use the Spotify 9.2.4.2644 APK.")
            if (client.superclass != CLIENT_BASE) {
                throw PatchException("SpotAdX: $type is no longer an esperanto client.")
            }
        }

        val constructor = mutableClassDefBy(CLIENT_BASE).methods.single {
            it.name == "<init>" && it.parameterTypes == listOf(TRANSPORT)
        }
        val instructions = constructor.implementation!!.instructions.toList()
        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
        if (returnIndex < 0 || constructor.implementation!!.registerCount != 2) {
            throw PatchException("SpotAdX: CoroutineClientBase constructor changed.")
        }
        // p0 = this, p1 = transport (v0, v1 in a 2-register method).
        constructor.addInstructions(
            returnIndex,
            "invoke-static {p0, p1}, Lapp/spicetify/extension/spotify/ads/AudioAds;->onClient(Ljava/lang/Object;Ljava/lang/Object;)V",
        )
    }
}
