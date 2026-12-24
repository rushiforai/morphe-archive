package semicoloncolonel.mobilestream.patches.hbomax.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import semicoloncolonel.mobilestream.patches.hbomax.shared.Constants

// Force highest quality: HBO Max phone 22.0.0.321 and later, and 7.14.0.530.
// Discovery's player builds Media3's adaptive selection, a BOLA selection, or
// a hybrid of the two, depending on the ABR config from the server. All of them
// extend Media3's BaseTrackSelection, and the player reads the rendition to
// play from getSelectedIndex(). Two levers, matched to that player:
//
// 1. Track selection (Resolution option). Each getSelectedIndex() of those
//    classes now returns HboQuality.index(this): the rendition at the chosen
//    height, or the closest one below it. Audio and text tracks keep the app's
//    own choice, kept as getSelectedIndex$msp(). R8 compiled these methods with
//    one register, so the hook reuses p0 instead of wrapping the code in place.
//    The track selector also passes over renditions larger than its viewport;
//    for 2160 the viewport is at least 3840x2160.
//
// 2. Decode capability (Decode check option, off by default). Media3 decides
//    decodability in MediaCodecInfo. "Size and frame rate" forces
//    isVideoSizeAndRateSupportedV21 true, the performance-point gate, while
//    the codec, profile, and mime checks stay honest. "All formats" also forces
//    isFormatSupported(Context, Format) true, for a device that under-reports
//    codec support; forcing a format the device cannot decode makes playback
//    stutter or fail. A build that inlines or renames a method skips it.
//
// The server decides which renditions exist, from the plan and from the device
// identity it records when the session starts (bootstrap), not from the device
// description in the playback request. On 2026-12-11 a Galaxy S25 Ultra on the
// Standard plan received Dune: Part Two, a 4K Dolby Vision title, as SDR at up
// to 1920x800, even with the request rewritten to a 4K, BT.2020, Android TV
// sink. Standard includes 1080p only; 4K and HDR need Premium.
//
// This patch replaces Video quality and Force decode capability. The
// Resolution option keeps its key; the old Aggressive switch is the "All
// formats" value of the Decode check option.

private const val HYBRID = "Lcom/discovery/player/tracks/HybridTrackSelection;"
private const val BASE_TRACK_SELECTION = "Landroidx/media3/exoplayer/trackselection/BaseTrackSelection;"
private const val QUALITY = "Lsemicoloncolonel/mobilestream/extension/hbomax/HboQuality;"

internal object TrackSelectorViewportFingerprint : Fingerprint(
    strings = listOf("4K- Track selector viewport size "),
)

private const val MEDIACODEC_INFO = "Landroidx/media3/exoplayer/mediacodec/MediaCodecInfo;"

internal object VideoSizeAndRateSupportedFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.type == MEDIACODEC_INFO &&
            method.name == "isVideoSizeAndRateSupportedV21" &&
            method.returnType == "Z"
    },
)

internal object IsFormatSupportedFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.type == MEDIACODEC_INFO &&
            method.name == "isFormatSupported" &&
            method.returnType == "Z" &&
            method.parameterTypes.size == 2 &&
            method.parameterTypes.first().toString() == "Landroid/content/Context;"
    },
)

@Suppress("unused")
val forceHighestQualityPatch = bytecodePatch(
    name = "Force highest quality",
    description = "Plays the resolution you choose instead of letting the app pick one. " +
        "Videos can buffer if your connection is too slow for it.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY, Constants.STREAM_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    val resolution by stringOption(
        key = "resolution",
        default = "2160",
        values = mapOf("480p" to "480", "720p" to "720", "1080p" to "1080", "2160p (4K)" to "2160"),
        title = "Resolution",
        description = "The resolution to play. When a title does not have it, the closest lower one plays.",
        required = true,
    ) { it in setOf("480", "720", "1080", "2160") }

    val decodeCheck by stringOption(
        key = "decodeCheck",
        default = "none",
        values = mapOf(
            "Off" to "none",
            "Size and frame rate" to "sizeRate",
            "All formats" to "all",
        ),
        title = "Decode check (experimental)",
        description = "Makes the app treat video as decodable so it can request higher renditions. " +
            "Size and frame rate keeps the codec checks. All formats is for a device that under-reports " +
            "codec support and is more likely to break playback.",
        required = true,
    ) { it in setOf("none", "sizeRate", "all") }

    execute {
        val height = resolution!!.toInt()
        // The Android TV build renames Media3's BaseTrackSelection; its
        // HybridTrackSelection extends it. The phone build keeps the name.
        val base = classDefByOrNull(HYBRID)?.superclass
            ?: BASE_TRACK_SELECTION.takeIf { classDefByOrNull(it) != null }
            ?: throw PatchException("HBO Max: BaseTrackSelection not found")

        // Every class below BaseTrackSelection, at any depth.
        val subclasses = mutableSetOf(base)
        var grew = true
        while (grew) {
            grew = false
            classDefForEach { classDef ->
                if (classDef.superclass in subclasses && subclasses.add(classDef.type)) grew = true
            }
        }
        subclasses.remove(base)

        var hooked = 0
        subclasses.forEach { type ->
            val classDef = mutableClassDefBy(type)
            classDef.methods.filter {
                it.name == "getSelectedIndex" && it.parameterTypes.isEmpty() && it.returnType == "I" &&
                    !AccessFlags.ABSTRACT.isSet(it.accessFlags) && it.implementation != null
            }.toList().forEach { method ->
                classDef.methods.add(
                    ImmutableMethod(
                        method.definingClass,
                        "getSelectedIndex\$msp",
                        emptyList(),
                        "I",
                        method.accessFlags,
                        null,
                        null,
                        method.implementation,
                    ).toMutable(),
                )
                method.addInstructions(
                    0,
                    """
                        invoke-static { p0 }, $QUALITY->index(Ljava/lang/Object;)I
                        move-result p0
                        return p0
                    """,
                )
                hooked++
            }
        }

        // The track selector's viewport: the method that logs it reads the
        // display size into a Point first.
        val viewport = TrackSelectorViewportFingerprint.method
        val instructions = viewport.implementation!!.instructions.toList()
        val pointCall = instructions.indexOfFirst {
            (it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_VIRTUAL) &&
                ((it as ReferenceInstruction).reference as? MethodReference)?.returnType == "Landroid/graphics/Point;"
        }
        if (pointCall < 0 || instructions[pointCall + 1].opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("HBO Max: display size read not found")
        }
        val point = (instructions[pointCall + 1] as OneRegisterInstruction).registerA
        viewport.addInstructions(
            pointCall + 2,
            """
                invoke-static { v$point }, $QUALITY->viewport(Landroid/graphics/Point;)Landroid/graphics/Point;
                move-result-object v$point
            """,
        )

        if (hooked == 0) throw PatchException("HBO Max: no track selection to hook")

        // Decode capability. methodOrNull, so a build that inlines or renames a
        // method is skipped instead of failing every other HBO Max patch.
        val returnTrue = "const/4 v0, 0x1\nreturn v0"
        if (decodeCheck != "none") {
            val sizeRate = VideoSizeAndRateSupportedFingerprint.methodOrNull
            sizeRate?.addInstructions(0, returnTrue)
            val format = if (decodeCheck == "all") IsFormatSupportedFingerprint.methodOrNull else null
            format?.addInstructions(0, returnTrue)
            if (sizeRate == null && format == null) {
                throw PatchException("HBO Max: no MediaCodecInfo capability method to force")
            }
        }

        // The chosen resolution.
        mutableClassDefBy(QUALITY).methods.first { it.name == "targetHeight" }.addInstructions(
            0,
            """
                const-string v0, "$height"
                return-object v0
            """,
        )
    }
}
