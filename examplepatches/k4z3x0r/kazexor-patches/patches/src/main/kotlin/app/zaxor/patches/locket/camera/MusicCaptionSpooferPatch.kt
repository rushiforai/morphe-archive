/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/camera/MusicCaptionSpooferPatch.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Now Playing Music Caption Spoofer & Custom Song Studio

package app.zaxor.patches.locket.camera

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.smali.ExternalLabel
import app.zaxor.patches.locket.network.spoofFirebaseCertPatch
import app.zaxor.patches.locket.settings.locketSettingsMenuPatch
import app.zaxor.patches.locket.shared.Constants.CATEGORY_CAMERA_MEDIA
import app.zaxor.patches.locket.shared.Constants.COMPATIBILITY_LOCKET
import app.zaxor.patches.locket.shared.PatchFeatureId
import app.zaxor.patches.locket.shared.PatchOptionId
import app.zaxor.patches.locket.shared.applyPatchDefaultInMainApplication
import app.zaxor.patches.locket.shared.ensureNotificationListenerService
import app.zaxor.patches.locket.shared.hermes.HermesMutation
import app.zaxor.patches.locket.shared.localRegisterCount
import app.zaxor.patches.locket.shared.markFeatureAppliedInMainApplication
import app.zaxor.patches.locket.shared.queueBundleMutations
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val LOCKET_MEDIA_LISTENER_SERVICE_NAME =
    "app.zaxor.extension.locket.LocketMediaListenerService"
private const val LIVE_MUSIC_READER_CLASS = "Lapp/zaxor/extension/locket/LocketLiveMusicReader;"
private val ALLOWED_MUSIC_PROVIDERS = setOf("spotify", "apple_music", "youtube_music")

private val nativeCurrentlyPlayingTrackFingerprint = Fingerprint(
    returnType = "Ljava/lang/Object;",
    strings = listOf("getSpotifyCurrentlyPlayingTrack", "incompatible"),
)

/**
 * Intercepts Locket's native "Now Playing" button (`t5` on `NowPlayingButton.onPress`) and
 * rendered music pill (`t4` on `MusicInfo.onPress`) inside `MusicCaptionOverlayWritePath`,
 * bridging live to `LocketOverlayFallback` / `LocketLiveMusicReader` so YouTube Music, Spotify,
 * Apple Music, SoundCloud, Zing MP3 & custom spoofed tracks inject natively without restart, and
 * extends `isValidMusicUrl` to trust HTTPS YouTube Music and SoundCloud links.
 */
internal val musicCaptionSpooferPatch = patch {
    compatibleWith(COMPATIBILITY_LOCKET)
    category(CATEGORY_CAMERA_MEDIA)

    dependsOn(
        spoofFirebaseCertPatch,
        locketSettingsMenuPatch,
        unlockOverlaysPatch,
        fixWeatherLocationOverlaysPatch,
    )

    val musicSpoofProvider by stringOption(
        key = "musicSpoofProvider",
        default = "spotify",
        values = mapOf(
            "Spotify (Default)" to "spotify",
            "Apple Music" to "apple_music",
            "YouTube Music" to "youtube_music",
        ),
        title = "Spoofed music platform",
        description = "Default streaming service badge shown in spoofed Now Playing music cards.",
        required = false,
    ) { value -> value in ALLOWED_MUSIC_PROVIDERS }

    execute {
        markFeatureAppliedInMainApplication(PatchFeatureId.MUSIC_CAPTION_SPOOFER)

        val resolvedProvider = (musicSpoofProvider ?: "spotify")
            .takeIf { it in ALLOWED_MUSIC_PROVIDERS } ?: "spotify"
        applyPatchDefaultInMainApplication(PatchOptionId.MUSIC_SPOOF_PROVIDER, resolvedProvider)
        applyPatchDefaultInMainApplication(PatchOptionId.NOW_PLAYING_AUTO_SYNC, "true")
        applyPatchDefaultInMainApplication(PatchOptionId.NOW_PLAYING_SYNC_BADGE, "true")

        resourceXml("AndroidManifest.xml").use { manifest ->
            val application = manifest.elements("application").firstOrNull()
                ?: throw PatchException("AndroidManifest.xml does not contain an <application> element.")
            application.ensureNotificationListenerService(
                serviceName = LOCKET_MEDIA_LISTENER_SERVICE_NAME,
                label = "Locket Live Now Playing",
            )
        }

        queueBundleMutations(
            "Now Playing Music spoofer",
            HermesMutation.SpoofMusicCaption(
                configKey = "musicCaptionData",
                payloadKey = "song_title",
            ),
        )

        // Native 2.4.1+ Apple Music / YouTube Music / Universal Live Music bridge:
        // Structurally discovers the TrackInfo (6x Object + Byte tag) & Success wrapper constructors
        // inside getSpotifyCurrentlyPlayingTrack and returns live Apple Music / YT Music / spoofed tracks.
        nativeCurrentlyPlayingTrackFingerprint.methodOrNull?.let { targetMethod ->
            val mutableMethod = mutableClassDefBy(targetMethod.definingClass).methods.firstOrNull {
                it.name == targetMethod.name &&
                    it.parameterTypes == targetMethod.parameterTypes &&
                    it.returnType == targetMethod.returnType
            }
            val insns = mutableMethod?.implementation?.instructions?.toList()
            if (mutableMethod != null && insns != null && mutableMethod.localRegisterCount() >= 9) {
                var trackCtorRef: MethodReference? = null
                var trackTagByte = 8
                var successCtorRef: MethodReference? = null
                for (i in insns.indices) {
                    val insn = insns[i]
                    if (insn.opcode == Opcode.INVOKE_DIRECT_RANGE || insn.opcode == Opcode.INVOKE_DIRECT) {
                        val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference ?: continue
                        if (ref.name == "<init>" &&
                            ref.parameterTypes.size == 7 &&
                            ref.parameterTypes.take(6).all { it.toString() == "Ljava/lang/Object;" } &&
                            ref.parameterTypes[6].toString() == "B"
                        ) {
                            trackCtorRef = ref
                            if (i > 0 && insns[i - 1] is NarrowLiteralInstruction) {
                                trackTagByte = (insns[i - 1] as NarrowLiteralInstruction).narrowLiteral
                            }
                            if (i + 1 < insns.size) {
                                val nextRef = (insns[i + 1] as? ReferenceInstruction)?.reference as? MethodReference
                                if (nextRef != null &&
                                    nextRef.name == "<init>" &&
                                    nextRef.parameterTypes.size == 1 &&
                                    nextRef.parameterTypes[0].toString() == ref.definingClass
                                ) {
                                    successCtorRef = nextRef
                                    break
                                }
                            }
                        }
                    }
                }
                val tCtor = trackCtorRef
                val sCtor = successCtorRef
                if (tCtor != null && sCtor != null) {
                    mutableMethod.addInstructionsWithLabels(
                        0,
                        """
                            invoke-static {}, $LIVE_MUSIC_READER_CLASS->resolveNative241TrackPayload()[Ljava/lang/String;
                            move-result-object v8
                            if-eqz v8, :zaxor_stock_music
                            new-instance v0, ${tCtor.definingClass}
                            const/4 v7, 0x0
                            aget-object v1, v8, v7
                            const/4 v7, 0x1
                            aget-object v2, v8, v7
                            const/4 v7, 0x2
                            aget-object v3, v8, v7
                            const/4 v7, 0x3
                            aget-object v4, v8, v7
                            const/4 v7, 0x4
                            aget-object v5, v8, v7
                            const/4 v7, 0x5
                            aget-object v6, v8, v7
                            const/16 v7, $trackTagByte
                            invoke-direct/range {v0 .. v7}, ${tCtor.definingClass}-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;B)V
                            new-instance v1, ${sCtor.definingClass}
                            invoke-direct {v1, v0}, ${sCtor.definingClass}-><init>(${tCtor.definingClass})V
                            return-object v1
                        """.trimIndent(),
                        ExternalLabel("zaxor_stock_music", mutableMethod.getInstruction(0)),
                    )
                }
            }
        }
    }
}
