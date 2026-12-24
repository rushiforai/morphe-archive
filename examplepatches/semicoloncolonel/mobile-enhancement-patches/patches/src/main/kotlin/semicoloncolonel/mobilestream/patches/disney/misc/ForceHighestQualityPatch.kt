/*
 * Original work by semicoloncolonel (https://github.com/semicoloncolonel):
 * finding that Disney+ caps phones at 720p by the device class at sign-in,
 * signing in as an Android TV while the app stays a phone, the phone
 * navigation rebuild, and the offline license fallback.
 * If you port or adapt this patch, please credit semicoloncolonel.
 */
package semicoloncolonel.mobilestream.patches.disney.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import semicoloncolonel.mobilestream.patches.disney.shared.Constants

private const val MEDIA_PREFERENCES = "Lcom/dss/sdk/media/MediaPreferences;"
private const val VIDEO_RESOLUTION = "Lcom/dss/sdk/media/VideoResolution;"
private const val PIXEL_DIMENSIONS = "Lcom/dss/sdk/media/PixelDimensions;"
private const val MEDIA_QUALITY = "Lcom/dss/sdk/media/MediaQuality;"
private const val DEVICE = "Lcom/dss/sdk/internal/device/Device;"
private const val GLOBAL_NAV = "Lcom/bamtechmedia/dominguez/globalnav/data/GlobalNav;"
private const val PHONE_NAV = "Lsemicoloncolonel/mobilestream/extension/disney/misc/DisneyPhoneNav;"
private const val HIGHEST = "mspHighestResolution"
private const val ALL_CODECS = "mspAllCodecs"

// Disney+ 26.22.0 on a Galaxy S25 Ultra with the Premium plan played at 720p.
// Every playback response was signed r=720 in its manifest URL, and the
// rendition list stopped at 1280x720, even though the Widevine capability check
// came back from the server as "capability-uhd".
//
// The cap is the device class. The app registers and signs in as an Android
// handset, and the server limits handsets to 720p whatever the request asks
// for. Rewriting the request (resolution, codecs, scenario) or only the
// x-bamsdk-platform header and user agent did not change it. Registering as an
// Android TV did: the same phone and the same account got r=1080 and r=2160,
// and the phone decoded 1920x1080 (the title's top rendition).
//
// The SDK's Device describes the device to the server with three values, all
// derived from the detected device type: the form factor ("handset", which also
// picks the remote config google/handset and the x-bamsdk-platform header), the
// token exchange platform ("android"), and the socket platform
// ("android:handset"). The patch answers "tv", "android-tv", and "android:tv".
// The device type itself stays PHONE, so every check the app makes for itself
// (downloads, layout, settings) keeps the phone behavior. A sign-in made before
// the patch keeps its handset class. Clearing the app's storage and signing in
// again registers the TV class (signing out was not tested).
//
// With that, the server sent the phone navigation bar, and downloads worked at
// 1080p. Disney sends no Verts item to a TV sign-in, so that tab is missing.
//
// An earlier version answered TV to the remote config value
// sdk.sdkDeviceTypeOverride, which makes the whole SDK a TV. It also lifted the
// cap, but the server sent the TV navigation bar and the SDK refused offline
// licenses. Two fallbacks from it stay in case the server or the SDK treats
// this sign-in as a TV again: the TV bar is rebuilt into the phone layout in
// the GlobalNav constructor (DisneyPhoneNav), and the SDK's TV check before an
// offline license answers false.
//
// The request is also raised to the top of what the app can ask for:
// - MediaPreferences.preferredResolution reports 3840x2160 instead of the
//   app's match of the screen against fixed tiers. R8 left the getter one
//   register, so a static helper builds the value.
// - The remote config list playbackCapabilities.supportedCodecs (H.264 and VP9
//   for this phone) is replaced with H.265, H.264, and VP9. The device check
//   before it still drops any codec the phone cannot decode securely.
// - MediaPreferences.preferredMediaQuality returns high, the ctr-high scenario
//   the app uses on TVs.
// The plan, the Widevine level, and the server's rendition list still decide
// the real ceiling.
internal object PreferredResolutionFingerprint : Fingerprint(
    definingClass = MEDIA_PREFERENCES,
    name = "getPreferredResolution",
    returnType = VIDEO_RESOLUTION,
    parameters = listOf(),
)

internal object SupportedCodecsFilterFingerprint : Fingerprint(
    name = "getSupportedCodecs",
    returnType = "Ljava/util/List;",
    parameters = listOf(),
    strings = listOf("playbackCapabilities", "supportedCodecs"),
)

internal object PreferredMediaQualityFingerprint : Fingerprint(
    definingClass = MEDIA_PREFERENCES,
    name = "getPreferredMediaQuality",
    returnType = MEDIA_QUALITY,
    parameters = listOf(),
)

// The SDK refuses offline (download) licenses when the device type is TV, with
// "Offline licenses are not supported on Android TV", which the app shows as
// error 83. The check is DefaultWidevineDrmProvider.isTv(). Fallback only: the
// device type stays PHONE.
internal object WidevineIsTvFingerprint : Fingerprint(
    definingClass = "Lcom/dss/sdk/internal/media/drm/DefaultWidevineDrmProvider;",
    name = "isTv",
    returnType = "Z",
    parameters = listOf(),
)

@Suppress("unused")
val forceHighestQualityPatch = bytecodePatch(
    name = "Force highest quality",
    description = "Plays up to the highest quality your plan allows. Disney+ limits phones to 720p, so the app " +
        "signs in to Disney+ as an Android TV. The app keeps its phone layout and downloads. If you add this " +
        "patch to an app that is already signed in, clear the app's storage and sign in again. Your account " +
        "may list this phone as a TV, and the Verts tab is not shown.",
    default = false,
) {
    category("Playback")
    compatibleWith(Constants.COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        val getter = PreferredResolutionFingerprint.method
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

        getter.addInstructions(
            0,
            """
                invoke-static {}, $MEDIA_PREFERENCES->$HIGHEST()$VIDEO_RESOLUTION
                move-result-object v0
                return-object v0
            """,
        )

        PreferredMediaQualityFingerprint.method.addInstructions(
            0,
            """
                sget-object v0, $MEDIA_QUALITY->high:$MEDIA_QUALITY
                return-object v0
            """,
        )

        // Describe the device to the server as an Android TV.
        val device = mutableClassDefBy(DEVICE)
        mapOf(
            "getFormFactor" to "tv",
            "getTokenExchangePlatform" to "android-tv",
            "getSocketPlatform" to "android:tv",
        ).forEach { (name, value) ->
            val getter = device.methods.firstOrNull {
                it.name == name && it.parameterTypes.isEmpty() && it.returnType == "Ljava/lang/String;"
            } ?: throw PatchException("Device.$name not found")
            getter.addInstructions(
                0,
                """
                    const-string v0, "$value"
                    return-object v0
                """,
            )
        }

        // Fallback: the phone still downloads, so answer "not a TV" here.
        WidevineIsTvFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                return v0
            """,
        )

        // Fallback: if the server sends the TV navigation bar, rebuild the
        // phone layout before GlobalNav stores its children (constructor p2).
        val globalNavInit = mutableClassDefBy(GLOBAL_NAV).methods.firstOrNull {
            it.name == "<init>" && it.parameterTypes.size == 5 &&
                it.parameterTypes[1].toString() == "Ljava/util/List;"
        } ?: throw PatchException("GlobalNav constructor not found")
        globalNavInit.addInstructions(
            0,
            """
                invoke-static { p2 }, $PHONE_NAV->reshape(Ljava/util/List;)Ljava/util/List;
                move-result-object p2
            """,
        )

        val filter = SupportedCodecsFilterFingerprint.method
        val provider = SupportedCodecsFilterFingerprint.classDef.type
        val codecs = ImmutableMethod(
            provider,
            ALL_CODECS,
            listOf(),
            "Ljava/util/List;",
            AccessFlags.PRIVATE.value or AccessFlags.STATIC.value,
            null,
            null,
            MutableMethodImplementation(3),
        ).toMutable()
        codecs.addInstructions(
            0,
            """
                const-string v0, "h265"
                const-string v1, "h264"
                const-string v2, "vp9"
                filled-new-array {v0, v1, v2}, [Ljava/lang/String;
                move-result-object v0
                invoke-static {v0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;
                move-result-object v0
                return-object v0
            """,
        )
        mutableClassDefBy(provider).methods.add(codecs)

        // The config read is the first call after the "playbackCapabilities" string.
        val instructions = filter.instructions.toList()
        val key = instructions.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "playbackCapabilities"
        }
        val result = (key until instructions.size).firstOrNull {
            instructions[it].opcode == Opcode.MOVE_RESULT_OBJECT
        } ?: throw PatchException("supportedCodecs config read not found")
        val register = (instructions[result] as OneRegisterInstruction).registerA
        filter.addInstructions(
            result + 1,
            """
                invoke-static {}, $provider->$ALL_CODECS()Ljava/util/List;
                move-result-object v$register
            """,
        )
    }
}
