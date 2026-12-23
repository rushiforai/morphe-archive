/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.screentime

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.pinedrama.interaction.blockauthor.PlayerPlayFingerprint
import app.morphe.patches.pinedrama.interaction.blockauthor.awemeParameterRegister
import app.morphe.patches.pinedrama.interaction.blockauthor.currentVideoPatch
import app.morphe.patches.pinedrama.interaction.blockauthor.implementationResume
import app.morphe.patches.pinedrama.interaction.blockauthor.resolveNativePlayback
import app.morphe.patches.pinedrama.interaction.blockauthor.sessionPlaybackBridgePatch
import app.morphe.patches.pinedrama.interaction.feedmute.feedFocusPatch
import app.morphe.patches.pinedrama.interaction.resume.FeedPlayCompletedFingerprint
import app.morphe.patches.pinedrama.misc.extension.HostApplicationAttachBaseContextFingerprint
import app.morphe.patches.pinedrama.misc.extension.MainActivityOnCreateFingerprint
import app.morphe.patches.pinedrama.misc.extension.afterHostAttach
import app.morphe.patches.pinedrama.misc.extension.sharedExtensionPatch
import app.morphe.patches.pinedrama.misc.navigation.MainNewIntentFingerprint
import app.morphe.patches.pinedrama.misc.settings.SettingsStatusLoadFingerprint
import app.morphe.patches.pinedrama.misc.settings.configurableBytecodePatch as bytecodePatch
import app.morphe.patches.pinedrama.misc.settings.settingsPatch
import app.morphe.patches.pinedrama.shared.guardAtEntry
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method

private const val PATCH_NAME = "Screen time"
private const val WELLBEING = "Lapp/morphe/extension/pinedrama/wellbeing"
private const val KEEP_PAUSED = "Lapp/morphe/extension/pinedrama/playback/KeepPaused;"
private const val FEED_PAGER = "Lcom/ss/android/ugc/aweme/common/widget/VerticalViewPager;"

/** PineDrama's own daily screen time reminder, coming up over the feed. */
internal object DailyScreenTimeReminderFingerprint : Fingerprint(
    definingClass = "Lcom/ss/android/ugc/aweme/compliance/protection/timelock/ui/assem/STMDailyScreenTimeAssem;",
    name = "onViewCreated",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
)

/**
 * Right after the reminder's super call. The method opens with an early return for a missing
 * context, and past the super call the reminder is really attached.
 */
internal fun Method.reminderAttachedAt(): Int? =
    implementation?.instructions?.indexOfFirst { it.opcode == Opcode.INVOKE_SUPER }?.takeIf { it >= 0 }?.plus(1)

/** The feed pager's two touch methods, which PineDrama's own setDisableScroll answers false for. */
internal val PAGER_TOUCH = listOf("onInterceptTouchEvent", "onTouchEvent")

internal fun <M : Method> Iterable<M>.pagerTouch(name: String): M? = singleOrNull {
    it.name == name && it.returnType == "Z" && it.implementation != null &&
        it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;")
}

@Suppress("unused")
val screenTimePatch = bytecodePatch(
    name = "Screen time",
    description = "Adds limits you set for yourself, like a number of videos or minutes a day, " +
        "hours for the feed and a first video that waits for a tap. Starts off. Turn it on in " +
        "HushPine settings > Screen time.",
    default = true,
) {
    category("Feed")
    // Which video plays, and the player's own pause and resume, come from the next two. The last
    // keeps PineDrama from taking the sound while the first video waits for its tap.
    dependsOn(settingsPatch, sharedExtensionPatch, currentVideoPatch, sessionPlaybackBridgePatch, feedFocusPatch)
    compatibleWith(*AppCompatibilities.pineDrama())

    execute {
        // Everything is found before the first write.
        val pager = mutableClassDefBy(FEED_PAGER).methods
        val touches = PAGER_TOUCH.map { name ->
            pager.pagerTouch(name) ?: throw PatchException("$PATCH_NAME: VerticalViewPager no longer declares $name(MotionEvent).")
        }
        val reminder = DailyScreenTimeReminderFingerprint.method
        val reminderAt = reminder.reminderAttachedAt()
            ?: throw PatchException("$PATCH_NAME: the daily reminder's onViewCreated has no super call.")
        val attach = HostApplicationAttachBaseContextFingerprint.method
        val attachedAt = attach.afterHostAttach(PATCH_NAME)
        val nativeResume = resolveNativePlayback().let { mutableClassDefBy(it.implementation).methods.implementationResume(it) }

        // PineDrama starting: its screens are followed from here. After Android closes PineDrama in
        // the background, an episode comes back without the main activity under it.
        attach.addInstruction(
            attachedAt,
            "invoke-static/range { p0 .. p0 }, $WELLBEING/ScreenTime;->onApplication(Landroid/content/Context;)V",
        )
        // The main activity starting: the feed's first start is told apart here, and a link it was
        // opened with may play its video through a locked feed.
        MainActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, " +
                "$WELLBEING/ScreenTime;->onMainActivityCreate(Landroid/app/Activity;Landroid/os/Bundle;)V",
        )
        MainNewIntentFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $WELLBEING/FeedLock;->onNewIntent(Landroid/content/Intent;)V",
        )

        // While the daily hold waits for the last video, both touch methods answer false before
        // they look at the event, the way PineDrama's own setDisableScroll makes them, so the
        // pager never takes the swipe and everything inside it still gets its touches.
        touches.forEach { touch ->
            touch.guardAtEntry(
                PATCH_NAME,
                "invoke-static/range { p0 .. p0 }, $WELLBEING/FinishLastVideo;->holdsSwipe(Landroid/view/View;)Z",
                "const/4 v0, 0x0\nreturn v0",
            )
        }
        // The video ending is what ends that wait.
        FeedPlayCompletedFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $WELLBEING/FinishLastVideo;->onPlayCompleted(Ljava/lang/String;)V",
        )

        reminder.addInstruction(reminderAt, "invoke-static {}, $WELLBEING/RestReminder;->reminderShown()V")

        // A video paused by hand stays paused when the app comes back. PineDrama plays it again
        // through PlayerController's play method and through the player manager's own resume, so
        // both are asked first.
        PlayerPlayFingerprint.method.keepPausedOnPlay()
        nativeResume.keepPausedOnResume()

        SettingsStatusLoadFingerprint.method.addInstruction(
            0,
            "invoke-static {}, Lapp/morphe/extension/pinedrama/settings/SettingsStatus;->enableScreenTime()V",
        )
    }
}

/** A refused play answers the way the method's own casting check does: an empty string. */
internal fun MutableMethod.keepPausedOnPlay() {
    val aweme = awemeParameterRegister()
    guardAtEntry(
        PATCH_NAME,
        "invoke-static/range { p$aweme .. p$aweme }, $KEEP_PAUSED->refusePlay(Ljava/lang/Object;)Z",
        "const-string v0, \"\"\nreturn-object v0",
    )
}

internal fun MutableMethod.keepPausedOnResume() = guardAtEntry(
    PATCH_NAME,
    "invoke-static/range { p0 .. p0 }, $KEEP_PAUSED->refuseResume(Ljava/lang/Object;)Z",
    "return-void",
)
