package app.spotifybyd.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

// Song on the BYD instrument cluster. The player part is ported from BYD Multi Patcher's cluster relay; what is sent to
// the cluster is what worked in a BYD Destroyer 05 (see ClusterRelay).
// - A content provider (ClusterStarter) starts ClusterRelay when the app's main process starts. The relay connects to
//   the app's own player and sends the song, play / pause and progress to BYD's
//   BYDAutoInstrumentDevice.
// - Spotify's player lets in only the apps on its list, checked by signature; its caller check (user id, package),
//   which onGetRoot calls, first lets in Spotify itself (ClusterRelay.selfCaller). onGetRoot first renames Spotify
//   itself to com.waze (ClusterRelay.callerName), an app on its list: Spotify gives itself no player.
// - The BYD instrument permissions, as BYD Multi Patcher declares them.

private const val RELAY = "Lapp/spotifybyd/extension/cluster/ClusterRelay;"
private const val STARTER = "app.spotifybyd.extension.cluster.ClusterStarter"
private val PERMISSIONS = listOf(
    "android.permission.BYDAUTO_INSTRUMENT_COMMON",
    "android.permission.BYDAUTO_INSTRUMENT_GET",
    "android.permission.BYDAUTO_INSTRUMENT_SET",
)

/** BYD's number for Spotify as the music source. YouTube Music keeps the relay's own: local music (1). */
private const val SOURCE_SPOTIFY = 18

@Suppress("unused")
val instrumentClusterPatch = patch(
    name = "Song on the BYD instrument cluster",
    description = "Shows the song Spotify or YouTube Music plays, play / pause and its progress on the BYD " +
        "instrument cluster.",
) {
    compatibleWith(COMPATIBILITY_SPOTIFY, COMPATIBILITY_YOUTUBE_MUSIC)
    extendWith(EXTENSION)

    execute {
        if (!isSpotify) {
            // YouTube Music: its player allowlist also lets in YouTube Music itself (the relay).
            allowYouTubeMusicCaller(RELAY)
            addClusterManifest("com.google.android.apps.youtube.music")
            return@execute
        }
        mutableClassDefBy(RELAY).methods.single { it.name == "musicSource" }
            .addInstructions(0, "const/16 v0, $SOURCE_SPOTIFY\nreturn v0")
        // The caller check: (user id, package) boolean of onGetRoot's class.
        val root = OnGetRootFingerprint.method
        fun isCheck(ref: MethodReference) = ref.definingClass == root.definingClass && ref.returnType == "Z" &&
            ref.parameterTypes.map(CharSequence::toString) == listOf("I", "Ljava/lang/String;")
        val check = root.instructions.firstNotNullOfOrNull { ins ->
            val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
            ref?.takeIf { ins.opcode == Opcode.INVOKE_VIRTUAL && isCheck(it) }
        } ?: throw PatchException("Song on the BYD instrument cluster: no caller check in Spotify's $root")
        // Spotify gives itself no player, so the relay asks as another app on its list (ClusterRelay.callerName).
        root.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $RELAY->callerName(Ljava/lang/String;I)Ljava/lang/String;
                move-result-object p1
            """,
        )
        mutableClassDefBy(check.definingClass).methods.single { it.name == check.name && isCheck(it) }.apply {
            addInstructionsAtControlFlowLabel(
                0,
                """
                    invoke-static { p1 }, $RELAY->selfCaller(I)Z
                    move-result t0
                    if-eqz t0, :check
                    return t0
                """,
                ExternalLabel("check", getInstruction(0)),
            )
        }

        addClusterManifest("com.spotify.music")
    }
}

/** The BYD instrument permissions, and the provider that starts the relay when the app starts. */
private fun addClusterManifest(defaultPackage: String) {
    resourceXml("AndroidManifest.xml").use { manifest ->
        val top = manifest.root
        val packageName = top.attribute("package") ?: defaultPackage
        for (permission in PERMISSIONS) {
            if (manifest.elements("uses-permission").none { it.attribute("android:name") == permission }) {
                top.appendChild("uses-permission") { setAttribute("android:name", permission) }
            }
        }
        val application = manifest.elements("application").first()
        if (application.children("provider").none { it.attribute("android:name") == STARTER }) {
            application.appendChild("provider") {
                setAttribute("android:name", STARTER)
                setAttribute("android:authorities", "$packageName.spotifybyd.cluster")
                setAttribute("android:exported", "false")
            }
        }
    }
}
