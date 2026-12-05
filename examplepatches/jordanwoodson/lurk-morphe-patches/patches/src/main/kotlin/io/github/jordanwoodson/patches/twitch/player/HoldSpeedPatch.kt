package io.github.jordanwoodson.patches.twitch.player

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.addInstructions
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.ivs.IvsPlayFingerprint
import io.github.jordanwoodson.patches.shared.ivs.IvsReleaseFingerprint
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.fold.MainScreenCreateFingerprint
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val HOLD_SPEED = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchHoldSpeed;"
private const val MOTION_EVENT = "Landroid/view/MotionEvent;"

@Suppress("unused")
val holdSpeedPatch = bytecodePatch(
    name = "Hold for 2x speed",
    description = "Plays a video or clip at twice the speed while a finger is held on it.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // Which players there are: every start, native or React Native, reaches IVS play(); release() ends one.
        IvsPlayFingerprint.twitchMatch("IVS play").method.apply {
            addInstructions(0, invokeStatic("$HOLD_SPEED->onPlay(Ljava/lang/Object;)V", parameterRegister(0)))
        }
        IvsReleaseFingerprint.twitchMatch("IVS release").method.apply {
            addInstructions(0, invokeStatic("$HOLD_SPEED->onRelease(Ljava/lang/Object;)V", parameterRegister(0)))
        }

        // The hold is read where a touch enters the app, so every theatre gets it and the player's own controls,
        // which take the touch first, can be told to drop it: the main activity gets a dispatchTouchEvent that
        // asks the extension and otherwise dispatches as its superclass does.
        val activity = MainScreenCreateFingerprint.twitchMatch("main screen onCreate").classDef
        if (activity.methods.any { it.name == "dispatchTouchEvent" }) {
            throw PatchException("Twitch: the main activity has its own dispatchTouchEvent now; hook it instead")
        }
        val superclass = activity.superclass ?: throw PatchException("Twitch: the main activity has no superclass")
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
                // Three registers: v0, then this (v1) and the event (v2).
                addInstructions(
                    0,
                    """
                        ${invokeStatic("$HOLD_SPEED->dispatch(Landroid/app/Activity;$MOTION_EVENT)Z", 1, 2)}
                        move-result v0
                        if-eqz v0, :dispatch
                        return v0
                        :dispatch
                        invoke-super { p0, p1 }, $superclass->dispatchTouchEvent($MOTION_EVENT)Z
                        move-result v0
                        return v0
                    """,
                )
            },
        )
        Locators.record("twitch.hold_speed.activity", activity.type)

        twitchSettings.add(SwitchSetting("hold_speed", "Hold for 2x speed",
            "Hold a finger on a video or clip to play it at 2x until you let go. Live streams are unchanged. " +
                "On videos this takes the place of Refresh stream's long press on the video.",
            Section.PLAYBACK, default = false))
    }
}
