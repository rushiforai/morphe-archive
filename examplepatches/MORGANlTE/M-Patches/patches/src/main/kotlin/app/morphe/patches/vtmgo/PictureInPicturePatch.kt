package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.bytecodeContext
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableField
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableField
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x

private const val BASE_PLAYER = "Lnet/persgroep/popcorn/player/BasePlayer;"
private const val PLAYER_SCREEN_FRAGMENT = "Lbe/persgroep/lfvp/videoplayer/presentation/LfvpVideoPlayerFragment;"
private const val MAIN_ACTIVITY = "Lbe/persgroep/vtmgo/VtmGoMainActivity;"
private const val IS_PLAYING_FLAG = "morpheIsPlaying"
private const val SCREEN_ACTIVE_FLAG = "morphePlayerScreenActive"

@Suppress("unused")
val pictureInPicturePatch = patch(
    name = "Picture-in-picture",
    description = "Minimize the app while watching and the video keeps playing in a small " +
            "floating window. Only works while a video is actually playing on the player " +
            "screen, so small preview videos elsewhere in the app never trigger it. " +
            "Closing the floating window keeps the sound playing."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)

    execute {
        // 1) Static state flags on BasePlayer / the player screen fragment.
        val basePlayer = bytecodeContext.mutableClassDefBy(BASE_PLAYER)
        basePlayer.staticFields.add(
            MutableField(
                ImmutableField(
                    BASE_PLAYER, IS_PLAYING_FLAG, "Z",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null, emptySet(), emptySet()
                )
            )
        )

        val playerScreenFragment = bytecodeContext.mutableClassDefBy(PLAYER_SCREEN_FRAGMENT)
        playerScreenFragment.staticFields.add(
            MutableField(
                ImmutableField(
                    PLAYER_SCREEN_FRAGMENT, SCREEN_ACTIVE_FLAG, "Z",
                    AccessFlags.PUBLIC.value or AccessFlags.STATIC.value,
                    null, emptySet(), emptySet()
                )
            )
        )

        // 2) Maintain the flags. play/pause and onResume/onPause all have free
        //    registers at entry (v0 is written before it is ever read), so the
        //    prepended const/sput pairs cannot clobber live values.
        BasePlayerPlayFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                sput-boolean v0, $BASE_PLAYER->$IS_PLAYING_FLAG:Z
            """
        )
        BasePlayerPauseFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                sput-boolean v0, $BASE_PLAYER->$IS_PLAYING_FLAG:Z
            """
        )
        LfvpVideoPlayerFragmentOnResumeFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x1
                sput-boolean v0, $PLAYER_SCREEN_FRAGMENT->$SCREEN_ACTIVE_FLAG:Z
            """
        )
        LfvpVideoPlayerFragmentOnPauseFingerprint.method.addInstructions(
            0,
            """
                const/4 v0, 0x0
                sput-boolean v0, $PLAYER_SCREEN_FRAGMENT->$SCREEN_ACTIVE_FLAG:Z
            """
        )

        // 3) Add an onUserLeaveHint() override to the main activity that enters PiP
        //    when the player screen is visible and playing. The class hierarchy has
        //    no onUserLeaveHint anywhere before android.app.Activity, so
        //    invoke-super targets Activity directly. The trailing return-void of the
        //    stub serves as the branch target for both guards.
        val mainActivity = bytecodeContext.mutableClassDefBy(MAIN_ACTIVITY)
        val stub = ImmutableMethod(
            MAIN_ACTIVITY,
            "onUserLeaveHint",
            emptyList(),
            "V",
            AccessFlags.PUBLIC.value,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(
                5,
                listOf(ImmutableInstruction10x(Opcode.RETURN_VOID)),
                emptyList(),
                emptyList()
            )
        )
        mainActivity.virtualMethods.add(MutableMethod(stub))
        val onUserLeaveHint = mainActivity.virtualMethods.first { it.name == "onUserLeaveHint" }
        val stubReturn = onUserLeaveHint.implementation!!.instructions.first()

        onUserLeaveHint.addInstructionsWithLabels(
            0,
            """
                invoke-super {p0}, Landroid/app/Activity;->onUserLeaveHint()V
                sget-boolean v0, $PLAYER_SCREEN_FRAGMENT->$SCREEN_ACTIVE_FLAG:Z
                if-eqz v0, :skip
                sget-boolean v0, $BASE_PLAYER->$IS_PLAYING_FLAG:Z
                if-eqz v0, :skip
                new-instance v0, Landroid/app/PictureInPictureParams${'$'}Builder;
                invoke-direct {v0}, Landroid/app/PictureInPictureParams${'$'}Builder;-><init>()V
                new-instance v1, Landroid/util/Rational;
                const/16 v2, 0x10
                const/16 v3, 0x9
                invoke-direct {v1, v2, v3}, Landroid/util/Rational;-><init>(II)V
                invoke-virtual {v0, v1}, Landroid/app/PictureInPictureParams${'$'}Builder;->setAspectRatio(Landroid/util/Rational;)Landroid/app/PictureInPictureParams${'$'}Builder;
                move-result-object v0
                invoke-virtual {v0}, Landroid/app/PictureInPictureParams${'$'}Builder;->build()Landroid/app/PictureInPictureParams;
                move-result-object v0
                invoke-virtual {p0, v0}, Landroid/app/Activity;->enterPictureInPictureMode(Landroid/app/PictureInPictureParams;)Z
                move-result v0
            """,
            ExternalLabel("skip", stubReturn)
        )

        // 4) Manifest: opt both player-hosting activities into PiP. configChanges on
        //    VtmGoMainActivity already covers screenSize/smallestScreenSize, so PiP
        //    resizes do not recreate the activity.
        val androidNs = "http://schemas.android.com/apk/res/android"
        document("AndroidManifest.xml").use { manifest ->
            val activities = manifest.getElementsByTagName("activity")
            for (i in 0 until activities.length) {
                val el = activities.item(i) as org.w3c.dom.Element
                when (el.getAttributeNS(androidNs, "name")) {
                    "be.persgroep.vtmgo.VtmGoMainActivity",
                    "net.persgroep.popcorn.VideoPlayerActivity" ->
                        el.setAttributeNS(androidNs, "android:supportsPictureInPicture", "true")
                }
            }
        }
    }
}
