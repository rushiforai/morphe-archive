/*
 * Ported from ajstrick81's HBO Max Android TV patches (GPL-3.0):
 * https://github.com/ajstrick81/morphe-androidtv-patches/tree/main/patches/src/main/kotlin/ajstrick81/morphe/patches/hbomax
 * "Remove Ad Periods (keep 5.1)" was written by Joker4Life12 (github.com/Joker4Life12),
 * and the Nowtilus switch by ajstrick81. ALL CREDIT GOES TO THEM.
 */

package semicoloncolonel.mobilestream.patches.hbomax.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.hbomax.shared.Constants

private const val FILTER = "Lsemicoloncolonel/mobilestream/extension/hbomax/ads/HboManifestFilter;"
private const val ORIGIN_FILTER = "Lsemicoloncolonel/mobilestream/extension/hbomax/ads/HboAdOriginFilter;"

// HBO Max stitches its ads, and the promos it plays before a title, into the
// main DASH manifest as extra periods. Each title also has a backup manifest
// without them, which carries only stereo audio and lower resolutions. The
// filter compares the two, removes the main manifest's ad periods, and swaps
// in the backup's timeline so the app's ad markers and chapters line up. The
// main manifest's video and 5.1 audio are kept. When the two do not match
// cleanly, nothing is changed.
//
// Blocking HBO's ad servers instead makes HBO Max switch the whole title to
// the backup manifest, which plays in stereo at as low as 640x352. That is
// kept only as the "Use the backup stream" option, for the titles whose ads
// the filter leaves in.

// PlayableKt keeps its name: getStreamInfo(Playable, StreamInfo$Type).
internal object GetStreamInfoFingerprint : Fingerprint(
    custom = { method, _ ->
        method.definingClass == "Lcom/discovery/player/common/models/PlayableKt;" &&
            method.name == "getStreamInfo" &&
            method.parameterTypes.firstOrNull()?.toString() == "Lcom/discovery/player/common/models/Playable;"
    },
)

// media3's DashManifestParser keeps its name. HBO's own parser (q49 in
// 22.2.1.2) extends it and calls super.parse with the same stream.
internal object DashManifestParseFingerprint : Fingerprint(
    returnType = "Landroidx/media3/exoplayer/dash/manifest/DashManifest;",
    parameters = listOf("Landroid/net/Uri;", "Ljava/io/InputStream;"),
    custom = { method, _ ->
        method.definingClass == "Landroidx/media3/exoplayer/dash/manifest/DashManifestParser;" &&
            method.name == "parse"
    },
)

// CreateTimelineUseCase.invoke(StreamInfo), renamed (s76 in 22.2.1.2). Found
// by the message it logs when a stream has no timeline.
internal object CreateTimelineFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, _ ->
        method.name == "invoke" &&
            method.implementation?.instructions?.any { instruction ->
                instruction.opcode == Opcode.CONST_STRING &&
                    ((instruction as ReferenceInstruction).reference as? StringReference)
                        ?.string == "No timeline generated. StreamInfo "
            } == true
    },
)

// media3 DefaultHttpDataSource.open(DataSpec), found by its log-tag string.
// Its superclass is media3's BaseDataSource; the fallback guards open() on
// every data source that extends it.
internal object DefaultHttpDataSourceOpenFingerprint : Fingerprint(
    returnType = "J",
    custom = { method, classDef ->
        method.name == "open" &&
            method.parameterTypes.size == 1 &&
            classDef.methods.any { candidate ->
                candidate.implementation?.instructions?.any { instruction ->
                    instruction.opcode == Opcode.CONST_STRING &&
                        ((instruction as ReferenceInstruction).reference as? StringReference)
                            ?.string == "DefaultHttpDataSource"
                } == true
            }
    },
)

internal object UseBackupStreamFingerprint : Fingerprint(
    definingClass = ORIGIN_FILTER,
    name = "useBackupStream",
    returnType = "Z",
)

internal object NowtilusEnabledFingerprint : Fingerprint(
    returnType = "Z",
    custom = { method, _ ->
        method.definingClass == "Lcom/mediamelon/core/qubit/ep/RegisterAPI;" &&
            method.name == "isNowtilusEnabled"
    },
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads",
    description = "Removes the ads and promos that HBO Max stitches into its videos, and keeps full quality.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY, Constants.STREAM_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    val useBackupStream by booleanOption(
        key = "useBackupStream",
        default = false,
        title = "Use the backup stream",
        description = "When the ads in a title cannot be removed, plays HBO Max's backup stream without them. " +
            "The backup stream has stereo audio and a lower resolution, as low as 534p.",
        required = true,
    )

    execute {
        // 1) Bind each title's backup manifest, and start fetching it.
        GetStreamInfoFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p0 .. p0 }, $FILTER->captureStreams(Ljava/lang/Object;)V",
        )

        // 2) Remove the ad periods from the main manifest before it is parsed.
        DashManifestParseFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1, p2 }, $FILTER->filter(Ljava/lang/Object;Ljava/io/InputStream;)Ljava/io/InputStream;
                move-result-object p2
            """.trimIndent(),
        )

        // 3) Build the app's timeline from the backup stream when the manifest is filtered.
        CreateTimelineFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $FILTER->timelineStreamInfo(Ljava/lang/Object;)Ljava/lang/Object;
                move-result-object p1
            """.trimIndent(),
        )

        // 4) The backup-stream fallback: guard every media3 data source's
        //    open(DataSpec). The guard blocks ad servers only when the option
        //    is on and the title playing now kept its ads.
        if (useBackupStream == true) {
            UseBackupStreamFingerprint.method.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """.trimIndent(),
            )
            val base = DefaultHttpDataSourceOpenFingerprint.classDef.superclass
                ?: error("HBO Skip ads: DefaultHttpDataSource has no superclass")
            val dataSpecType = DefaultHttpDataSourceOpenFingerprint.method.parameterTypes.first().toString()
            val sources = mutableListOf<String>()
            classDefForEach { classDef ->
                if (classDef.superclass == base &&
                    classDef.methods.any { it.isDataSourceOpen(dataSpecType) }
                ) {
                    sources += classDef.type
                }
            }
            check(sources.isNotEmpty()) { "HBO Skip ads: no data sources found" }
            sources.forEach { type ->
                mutableClassDefBy(type).methods
                    .filter { it.isDataSourceOpen(dataSpecType) }
                    .forEach { method ->
                        method.addInstructions(
                            0,
                            "invoke-static/range { p1 .. p1 }, $ORIGIN_FILTER->guard(Ljava/lang/Object;)V",
                        )
                    }
            }
        }

        // 5) MediaMelon's Nowtilus SSAI integration off, as in the TV patch.
        //    isNowtilusEnabled has .locals 1.
        NowtilusEnabledFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
        )
    }
}

private fun com.android.tools.smali.dexlib2.iface.Method.isDataSourceOpen(dataSpecType: String) =
    name == "open" &&
        returnType == "J" &&
        implementation != null &&
        parameterTypes.size == 1 &&
        parameterTypes[0].toString() == dataSpecType
