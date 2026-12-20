package app.ayufa.patches.twitch.playback

import app.ayufa.patches.twitch.settings.twitchSettingsPatch
import app.ayufa.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import app.ayufa.patches.twitch.shared.TWITCH_HOLD_SPEED
import app.ayufa.patches.twitch.shared.TWITCH_LANDING_ACTIVITY
import app.ayufa.patches.twitch.shared.addCheckedInstructions
import app.ayufa.patches.twitch.shared.thisParam
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

private const val IVS_PLAYER = "Lcom/amazonaws/ivs/player/CorePlayerImpl;"
private const val MOTION_EVENT = "Landroid/view/MotionEvent;"

internal object IvsPlayFingerprint : Fingerprint(
    definingClass = IVS_PLAYER,
    name = "play",
    returnType = "V",
    parameters = emptyList(),
)

internal object IvsReleaseFingerprint : Fingerprint(
    definingClass = IVS_PLAYER,
    name = "release",
    returnType = "V",
    parameters = emptyList(),
)

internal object ViewerLandingOnCreateFingerprint : Fingerprint(
    definingClass = TWITCH_LANDING_ACTIVITY,
    name = "onCreate",
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;"),
)

@Suppress("unused")
val holdFor2xSpeedPatch = bytecodePatch(
    name = "Hold for 2x speed",
    description = "Plays archived videos (VODs) and clips at 2x speed while holding a finger on the player, restoring the original speed on release.",
    default = true,
) {
    category("Twitch")
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        val playMethod = IvsPlayFingerprint.method
        val playSelf = playMethod.thisParam()
        playMethod.addCheckedInstructions(
            0,
            "invoke-static/range { $playSelf .. $playSelf }, $TWITCH_HOLD_SPEED->onPlay(Ljava/lang/Object;)V",
        )

        val releaseMethod = IvsReleaseFingerprint.method
        val releaseSelf = releaseMethod.thisParam()
        releaseMethod.addCheckedInstructions(
            0,
            "invoke-static/range { $releaseSelf .. $releaseSelf }, $TWITCH_HOLD_SPEED->onRelease(Ljava/lang/Object;)V",
        )

        val activity = ViewerLandingOnCreateFingerprint.classDef
        if (activity.methods.any { it.name == "dispatchTouchEvent" }) {
            throw PatchException("Twitch: ViewerLandingActivity already defines dispatchTouchEvent")
        }
        val superclass = activity.superclass
            ?: throw PatchException("Twitch: ViewerLandingActivity has no superclass")

        activity.methods.add(
            ImmutableMethod(
                activity.type,
                "dispatchTouchEvent",
                listOf(ImmutableMethodParameter(MOTION_EVENT, null, null)),
                "Z",
                AccessFlags.PUBLIC.value,
                null,
                null,
                MutableMethodImplementation(3),
            ).toMutable().apply {
                addCheckedInstructions(
                    0,
                    """
                        invoke-static { p0, p1 }, $TWITCH_HOLD_SPEED->dispatch(Landroid/app/Activity;$MOTION_EVENT)Z
                        move-result v0
                        if-eqz v0, :ayufa_dispatch_super
                        return v0
                        :ayufa_dispatch_super
                        invoke-super { p0, p1 }, $superclass->dispatchTouchEvent($MOTION_EVENT)Z
                        move-result v0
                        return v0
                    """,
                )
            },
        )
    }
}
