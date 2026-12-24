/*
 * Original work by semicoloncolonel (https://github.com/semicoloncolonel).
 * If you port or adapt this patch, please credit semicoloncolonel.
 */
package semicoloncolonel.mobilestream.patches.espn.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import semicoloncolonel.mobilestream.patches.espn.shared.Constants

private const val MEDIA_PREFERENCES = "Lcom/dss/sdk/media/MediaPreferences;"
private const val VIDEO_RESOLUTION = "Lcom/dss/sdk/media/VideoResolution;"
private const val PIXEL_DIMENSIONS = "Lcom/dss/sdk/media/PixelDimensions;"
private const val HIGHEST = "mspHighestResolution"

// ESPN 8.31.0 and 8.32.1 play through Disney's playback SDK, the same one as
// Disney+. On a Galaxy S25 Ultra, the playback request
// (POST .../v7/playback/dtc-tve/ctr-high) asked for resolution.max 1280x720,
// the server signed every stream r=720, and the phone decoded 1280x720 at most.
//
// The limit is MediaPreferences.preferredResolution, which the app fills from
// its match of the screen against fixed tiers (3840x2160, 1920x1080, 1280x720,
// 720x576). The patch reports the top tier. The SDK still keeps the smaller of
// that and its Widevine capability answer, so the request became 1920x1080 on
// this phone. The server then signed r=1080, and the phone decoded 1920x1080.
//
// Unlike Disney+, ESPN's server follows the request, so the device class
// (handset) does not need to change and the user stays signed in.
//
// Tested with a TV provider sign-in, which plays through the dtc-tve route.
// A direct ESPN subscription uses another route and was not tested.
//
// R8 can leave the getter with a single register, too few to build the value
// in place, so a static helper with two registers is added to the class and
// the getter returns its result.
internal object PreferredResolutionFingerprint : Fingerprint(
    definingClass = MEDIA_PREFERENCES,
    name = "getPreferredResolution",
    returnType = VIDEO_RESOLUTION,
    parameters = listOf(),
)

@Suppress("unused")
val forceHighestQualityPatch = bytecodePatch(
    name = "Force highest quality",
    description = "Plays up to the highest quality your device and plan allow, instead of 720p on phones.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val helper = ImmutableMethod(
            MEDIA_PREFERENCES,
            HIGHEST,
            listOf(),
            VIDEO_RESOLUTION,
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(2),
        ).toMutable()
        helper.addInstructions(
            0,
            """
                sget-object v0, $PIXEL_DIMENSIONS->res3840x2160:$PIXEL_DIMENSIONS
                invoke-static {v0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;
                move-result-object v0
                new-instance v1, $VIDEO_RESOLUTION
                invoke-direct {v1, v0}, $VIDEO_RESOLUTION-><init>(Ljava/util/List;)V
                return-object v1
            """,
        )
        mutableClassDefBy(MEDIA_PREFERENCES).methods.add(helper)

        PreferredResolutionFingerprint.method.addInstructions(
            0,
            """
                invoke-static {}, $MEDIA_PREFERENCES->$HIGHEST()$VIDEO_RESOLUTION
                move-result-object v0
                return-object v0
            """,
        )
    }
}
