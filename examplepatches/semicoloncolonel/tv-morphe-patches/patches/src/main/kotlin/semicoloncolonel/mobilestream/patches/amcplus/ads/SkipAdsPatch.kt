package semicoloncolonel.mobilestream.patches.amcplus.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import semicoloncolonel.mobilestream.patches.amcplus.misc.disableOtaUpdatesPatch
import semicoloncolonel.mobilestream.patches.amcplus.shared.Constants
import semicoloncolonel.mobilestream.patches.amcplus.shared.requireNativeLibrariesPatch

private const val EXTENSION = "Lsemicoloncolonel/mobilestream/extension/amcplus/ads/AmcPlusSkipAds;"

// AMC+ 2.1.0 plays every title through DICE's Doris player. The playback API
// says which ads a title has: server-side ads stitched into the stream by
// Yospace or AWS MediaTailor, or Google IMA client-side ads when there is no
// server-side provider. Every Doris ad extension reports its ad events to the
// player's DorisAdHandler.
//
// Server-side ads are part of the stream, so each one is skipped as it starts
// through the player's own skip, which seeks to the end of the ad whether or
// not the ad allows skipping. See AmcPlusSkipAds in the extension. The phone
// app's Skip ads (mobile-enhancement-patches, AMC+ 3.10.0) works the same way.
//
// IMA client-side ads cannot be skipped through Doris, so their properties are
// dropped from Vesper's AdConfig, and no IMA ad is requested.
//
// Not tested: Steven's AMC+ plan serves no ads.

// The player. Its constructor builds the DorisAdHandler.
internal object ExoDorisConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/diceplatform/doris/ExoDoris;",
    name = "<init>",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size > 10 },
)

// DorisAdHandler.handleAdEvent(DorisAdEvent): the single sink for ad events.
internal object HandleAdEventFingerprint : Fingerprint(
    definingClass = "Lcom/diceplatform/doris/internal/DorisAdHandler;",
    name = "handleAdEvent",
    parameters = listOf("Lcom/diceplatform/doris/entity/DorisAdEvent;"),
    returnType = "V",
)

// Vesper's AdConfig(imaCsai, yoSsai, amtSsai), built from the playback API's
// ad units.
internal object AdConfigConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/vesper/sdk/android/source/ad/AdConfig;",
    name = "<init>",
    parameters = listOf(
        "Lcom/diceplatform/doris/entity/ImaCsaiProperties;",
        "Lcom/diceplatform/doris/entity/YoSsaiProperties;",
        "Lcom/diceplatform/doris/entity/AmtSsaiProperties;",
    ),
    returnType = "V",
)

@Suppress("unused")
val skipAdsPatch = bytecodePatch(
    name = "Skip ads (experimental)",
    description = "Skips the ads in videos for plans that have them. Not yet tested on a plan with ads.",
) {
    category("Ads")
    compatibleWith(Constants.COMPATIBILITY)

    // A server-sent JavaScript update could change how playback is set up,
    // so the app stays on the code the patch was written against.
    dependsOn(requireNativeLibrariesPatch, disableOtaUpdatesPatch)

    extendWith("extensions/extension.mpe")

    execute {
        // Register the player once it is fully built. The /range form works
        // whatever register p0 lands in.
        val constructor = ExoDorisConstructorFingerprint.method
        constructor.instructions
            .withIndex()
            .filter { it.value.opcode == Opcode.RETURN_VOID }
            .map { it.index }
            .reversed()
            .forEach {
                constructor.addInstruction(it, "invoke-static/range {p0 .. p0}, $EXTENSION->register(Ljava/lang/Object;)V")
            }

        HandleAdEventFingerprint.method.addInstruction(
            0,
            "invoke-static/range {p0 .. p1}, $EXTENSION->onAdEvent(Ljava/lang/Object;Ljava/lang/Object;)V",
        )

        AdConfigConstructorFingerprint.method.addInstruction(0, "const/4 p1, 0x0")
    }
}
