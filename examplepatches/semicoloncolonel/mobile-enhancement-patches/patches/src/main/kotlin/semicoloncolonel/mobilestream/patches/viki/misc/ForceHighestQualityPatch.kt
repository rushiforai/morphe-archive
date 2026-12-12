package semicoloncolonel.mobilestream.patches.viki.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import semicoloncolonel.mobilestream.patches.viki.shared.Constants

// Viki 26.23.0 plays through AndroidX media3's ExoPlayer with its default track
// selector; Viki adds no video-quality cap of its own. It reports the real
// device display and performance to Viki's device database, the server returns
// a manifest whose renditions already match that device and the account's Viki
// Pass, and the only thing that then keeps playback below the best rendition in
// that manifest is media3's own bandwidth adaptation.
//
// media3's AdaptiveTrackSelection ranks the renditions of one adaptation set by
// bitrate, highest first (BaseTrackSelection sorts them with a descending
// Format.bitrate comparator), and determineIdealSelectedIndex returns the first
// one whose bitrate fits the bandwidth budget it is given. On a slow or
// fluctuating connection that budget drops below the top rendition, so the
// player settles for a lower one. This patch raises that budget to Long.MAX so
// determineIdealSelectedIndex returns the first rendition it is still allowed to
// pick, which is the highest-bitrate one in the set.
//
// What stays: renditions the player excluded after a load error are still
// skipped (determineIdealSelectedIndex keeps its blacklist check, which this
// does not touch). The renditions themselves come from the server manifest, so
// the Viki Pass entitlement that decides which renditions that manifest
// contains, the device-capability negotiation in the device database, and
// Widevine and HDCP are all untouched. This only stops the client lowering the
// quality of a stream it has already been given to match the measured
// connection speed.

internal object AdaptiveTrackSelectionConstructorFingerprint : Fingerprint(
    custom = { method, _ ->
        // The media3 AdaptiveTrackSelection constructor stores the factory's
        // defaults: minDurationForQualityIncreaseUs 10_000_000,
        // maxDurationForQualityDecreaseUs and minDurationToRetainAfterDiscardUs
        // 25_000_000, and the maxWidthToDiscard 1279 / maxHeightToDiscard 719
        // pair. R8 strips the class's name and strings but keeps these.
        method.name == "<init>" && method.implementation?.instructions
            ?.mapNotNull { (it as? WideLiteralInstruction)?.wideLiteral }
            ?.toSet()
            ?.containsAll(setOf(10000000L, 25000000L, 1279L, 719L)) == true
    },
)

@Suppress("unused")
val forceHighestQualityPatch = bytecodePatch(
    name = "Force highest quality",
    description = "Plays the highest quality your device and plan allow, instead of lowering it to match " +
        "the measured connection speed. Turn it off if videos buffer.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // In the adaptive selection, determineIdealSelectedIndex is the only
        // method that takes two longs (nowMs, effectiveBitrate) and returns the
        // chosen index. Report an unlimited bitrate budget so it returns the
        // highest-bitrate rendition the set still allows.
        val selectionType = AdaptiveTrackSelectionConstructorFingerprint.classDef.type
        val isDetermineIdeal = { method: com.android.tools.smali.dexlib2.iface.Method ->
            method.returnType == "I" &&
                method.parameterTypes.map { it.toString() } == listOf("J", "J")
        }
        val matches = AdaptiveTrackSelectionConstructorFingerprint.classDef.methods.count(isDetermineIdeal)
        if (matches != 1) {
            throw PatchException(
                "Viki force highest quality: expected one (long, long) -> int selection method, found $matches",
            )
        }

        // p0 = this, p1:p2 = nowMs, p3:p4 = the bitrate budget. The method reads
        // the budget only in the bitrate comparison, so overwriting it at entry
        // is safe; the rest of the selection logic runs as before.
        mutableClassDefBy(selectionType).methods.single(isDetermineIdeal).addInstructions(
            0,
            "const-wide p3, 0x7fffffffffffffffL",
        )
    }
}
