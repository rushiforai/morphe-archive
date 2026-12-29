package ajstrick81.morphe.patches.primevideo.ads

import ajstrick81.morphe.patches.primevideo.misc.extension.primeVideoExtensionPatch
import ajstrick81.morphe.patches.primevideo.shared.Constants
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.p0Register
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableTypeReference

private const val SKIP_ADS_EXTENSION_CLASS = "Lajstrick81/morphe/extension/primevideo/ads/SkipAdsPatch;"
private const val IMMUTABLE_MAP_TYPE = "Lcom/google/common/collect/ImmutableMap;"
private const val UPLOAD_RESULT_TYPE = "Lcom/amazon/minerva/client/thirdparty/transport/UploadResult;"

@Suppress("unused")
val skipAdsPatch = patch(
    name = "Skip ads",
    description = "Multi-layer ad suppression targeting the SSAI schedule, impression reporting, and the Volley network chokepoint.",
) {
    // 6.24.5 repackages the Java dependencies with R8. These four named Java
    // seams no longer exist there; native libignite suppression remains the
    // complete ad-blocking implementation for that version.
    compatibleWith(Constants.COMPATIBILITY_6_23)

    dependsOn(primeVideoExtensionPatch)

    execute {

        // ─────────────────────────────────────────────────────────────────────
        // Hook 1 — media3 ServerSideAdInsertionMediaSource.setAdPlaybackStates()
        //
        // Strips all AdGroups from the incoming SSAI ad schedule before
        // ExoPlayer sees it. Absent entirely from 6.24.5.
        // ─────────────────────────────────────────────────────────────────────
        val media3Method = SetAdPlaybackStatesMedia3Fingerprint.method
        val media3P1 = media3Method.p0Register + 1
        media3Method.addInstructions(
            0,
            listOf(
                BuilderInstruction3rc(
                    Opcode.INVOKE_STATIC_RANGE,
                    media3P1,
                    1,
                    ImmutableMethodReference(
                        SKIP_ADS_EXTENSION_CLASS,
                        "skipAllMedia3AdGroups",
                        listOf(IMMUTABLE_MAP_TYPE),
                        IMMUTABLE_MAP_TYPE,
                    ),
                ),
                BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, media3P1),
            ),
        )

        // ─────────────────────────────────────────────────────────────────────
        // Hook 2 — ExoPlayer2 ServerSideAdInsertionMediaSource.setAdPlaybackStates()
        //
        // Same strategy for the GMS Ads SDK ExoPlayer2 variant.
        // ─────────────────────────────────────────────────────────────────────
        val exo2Method = SetAdPlaybackStatesExo2Fingerprint.method
        val exo2P1 = exo2Method.p0Register + 1
        exo2Method.addInstructions(
            0,
            listOf(
                BuilderInstruction3rc(
                    Opcode.INVOKE_STATIC_RANGE,
                    exo2P1,
                    1,
                    ImmutableMethodReference(
                        SKIP_ADS_EXTENSION_CLASS,
                        "skipAllExo2AdGroups",
                        listOf(IMMUTABLE_MAP_TYPE),
                        IMMUTABLE_MAP_TYPE,
                    ),
                ),
                BuilderInstruction11x(Opcode.MOVE_RESULT_OBJECT, exo2P1),
            ),
        )

        // ─────────────────────────────────────────────────────────────────────
        // Hook 3 — MetricsTransporter.transmit(SerializedBatch)
        //
        // Returns a fake SUCCESS UploadResult without making any network
        // request, so Amazon receives no impression delivery data.
        //
        // Constructs UploadResult("SUCCESS", "ok") directly — no extension
        // class needed since UploadResult is in the app's own DEX.
        // ─────────────────────────────────────────────────────────────────────
        val transmitMethod = MetricsTransporterTransmitFingerprint.method
        require(transmitMethod.implementation!!.registerCount >= 3) {
            "MetricsTransporter.transmit requires at least 3 registers"
        }
        transmitMethod.addInstructions(
            0,
            listOf(
                BuilderInstruction21c(
                    Opcode.NEW_INSTANCE,
                    0,
                    ImmutableTypeReference(UPLOAD_RESULT_TYPE),
                ),
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    1,
                    ImmutableStringReference("SUCCESS"),
                ),
                BuilderInstruction21c(
                    Opcode.CONST_STRING,
                    2,
                    ImmutableStringReference("ok"),
                ),
                BuilderInstruction35c(
                    Opcode.INVOKE_DIRECT,
                    3,
                    0,
                    1,
                    2,
                    0,
                    0,
                    ImmutableMethodReference(
                        UPLOAD_RESULT_TYPE,
                        "<init>",
                        listOf("Ljava/lang/String;", "Ljava/lang/String;"),
                        "V",
                    ),
                ),
                BuilderInstruction11x(Opcode.RETURN_OBJECT, 0),
            ),
        )

        // ─────────────────────────────────────────────────────────────────────
        // Hook 4 — Volley BasicNetwork.performRequest(Request)
        //
        // Rejects known ad-decisioning / ad-tracking hosts with a real
        // NoConnectionError before any HTTP work happens. Verified firing on
        // 6.23.23, where it blocked threeplr-*.api.amazonvideo.com.
        //
        // It never sees /cdp/getVideoAds: Ignite fetches ad decisions through
        // libcurl, which never touches Volley. That call is handled by the
        // native hook instead.
        // ─────────────────────────────────────────────────────────────────────
        val performRequestMethod = BasicNetworkPerformRequestFingerprint.method
        val performRequestP1 = performRequestMethod.p0Register + 1
        performRequestMethod.addInstruction(
            0,
            BuilderInstruction3rc(
                Opcode.INVOKE_STATIC_RANGE,
                performRequestP1,
                1,
                ImmutableMethodReference(
                    SKIP_ADS_EXTENSION_CLASS,
                    "enforceAdBlock",
                    listOf("Lcom/android/volley/Request;"),
                    "V",
                ),
            ),
        )
    }
}
