/*
 * Original work by semicoloncolonel (https://github.com/semicoloncolonel).
 * If you port or adapt this patch, please credit semicoloncolonel.
 */
package semicoloncolonel.mobilestream.patches.peacock.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import semicoloncolonel.mobilestream.patches.peacock.shared.Constants

private const val QUALITY =
    "Lsemicoloncolonel/mobilestream/extension/peacock/misc/PeacockQuality;"

// Peacock 7.12.12. The playout request (POST play.ovp.peacocktv.com
// /video/playouts/vod) describes the device, and on a Galaxy S25 Ultra it sent
// maxVideoFormat "HD" and supportedColourSpaces ["SDR"], although the phone
// decodes HEVC and its screen supports HDR10. The server answered with an
// H.264 SDR stream at up to 1080p and 4.4 Mbps.
//
// The request is built from the player SDK's DeviceParams (videoCodec,
// maxVideoFormat, colourSpaces, robustness). The app's settings cap the
// format at HD and the colour spaces at SDR before DeviceParams is built, and
// that happens on more than one path, so the patch rewrites the constructor's
// arguments: the format becomes UHD, and the colour spaces become HDR10 (only
// when the built-in screen reports HDR10) and SDR. The constructor's defaults
// mask is cleared for those two arguments, so its defaults cannot put HD or
// SDR back. The device still lists its own codecs, and the player still
// skips renditions it cannot decode.
//
// Result on the S25: a recent Universal movie came back as UHD HEVC HDR10
// with renditions up to 2160p at 15 Mbps, and the phone decoded 2560x1440 in
// HDR10. It did not reach 2160p: the log showed "Retry enabled for HDCP
// failure", the same limit Paramount+ and HBO Max hit on this phone. A one-hour
// episode came back as HD H.264 for the same request, so titles without a 4K
// master are unchanged. The request still reports hdcpEnabled false, a constant
// in the SDK.
//
// The SDK's classes are obfuscated, so they are found by strings: DeviceParams
// by its toString text, the format enum through the constructor's parameter
// type, and the colour space enum by its constant names.
internal object DeviceParamsToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = listOf("DeviceParams(hdcpEnabled=false, videoCodec="),
)

internal object ColourSpaceEnumFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("DOLBY_VISION8_1", "HDR10", "SDR"),
)

// Returns the static field an enum's <clinit> stores right after loading [name].
private fun MutableMethod.enumField(name: String): String {
    val instructions = implementation?.instructions?.toList() ?: throw PatchException("$definingClass has no code")
    val start = instructions.indexOfFirst {
        (it as? ReferenceInstruction)?.reference.let { ref -> ref is StringReference && ref.string == name }
    }
    if (start < 0) throw PatchException("Enum constant $name not found in $definingClass")
    val store = instructions.drop(start).firstOrNull { it.opcode == Opcode.SPUT_OBJECT }
        ?: throw PatchException("Enum field for $name not found in $definingClass")
    val field = (store as ReferenceInstruction).reference as FieldReference
    return "${field.definingClass}->${field.name}:${field.type}"
}

@Suppress("unused")
val forceHighestQualityPatch = bytecodePatch(
    name = "Force highest quality",
    description = "Asks Peacock for 4K and HDR10 where a title has them, instead of HD and SDR. " +
        "Experimental: turn it off if videos fail to play.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)
    extendWith("extensions/extension.mpe")

    execute {
        val deviceParams = DeviceParamsToStringFingerprint.method.definingClass
        val constructor = mutableClassDefBy(deviceParams).methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.size == 5 &&
                it.parameterTypes[2] == "Ljava/util/ArrayList;" && it.parameterTypes[4] == "I"
        } ?: throw PatchException("DeviceParams constructor not found")
        val formatType = constructor.parameterTypes[1].toString()

        val formatClinit = mutableClassDefBy(formatType).methods.firstOrNull { it.name == "<clinit>" }
            ?: throw PatchException("Video format enum not found")
        val uhd = formatClinit.enumField("UHD")
        val hdr10 = ColourSpaceEnumFingerprint.method.enumField("HDR10")
        val sdr = ColourSpaceEnumFingerprint.method.enumField("SDR")

        // p1 codec, p2 format, p3 colour spaces, p4 robustness, p5 defaults
        // mask (bit 4 defaults the format, bit 8 the colour spaces).
        constructor.addInstructions(
            0,
            """
                and-int/lit8 p5, p5, -0xd
                sget-object p2, $uhd
                sget-object v0, $hdr10
                sget-object p3, $sdr
                invoke-static { v0, p3 }, $QUALITY->colourSpaces(Ljava/lang/Object;Ljava/lang/Object;)Ljava/util/ArrayList;
                move-result-object p3
            """,
        )
    }
}
