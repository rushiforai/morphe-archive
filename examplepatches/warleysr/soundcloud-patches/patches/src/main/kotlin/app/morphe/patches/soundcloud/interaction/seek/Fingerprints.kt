/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.patches.soundcloud.interaction.seek

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.checkCast
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.Opcode

internal const val TRACK_PAGE_PRESENTER_CLASS =
    "Lcom/soundcloud/android/playback/ui/TrackPagePresenter;"

internal const val PLAY_SESSION_CONTROLLER_CLASS =
    "Lcom/soundcloud/android/playback/session/PlaySessionController;"

internal const val PLAY_STATE_CLASS =
    "Lcom/soundcloud/android/playback/session/PlayState;"

internal const val PLAY_STATE_WRAPPER_CLASS =
    "Lcom/soundcloud/android/playback/session/PlayStateCompatWrapper;"

internal const val DEFAULT_PLAY_SESSION_STATE_PROVIDER_CLASS =
    "Lcom/soundcloud/android/playback/DefaultPlaySessionStateProvider;"

internal const val TRACK_PAGE_EXTENSIONS_CLASS =
    "Lcom/soundcloud/android/playback/ui/TrackPageExtensionsKt;"

/**
 * Matches the seek lambda (e.g. vw.a.invoke) that reads TrackPagePresenter's PlaySessionController
 * field and invokes PlaySessionController.seekTo(long).
 */
internal object TrackPageSeekLambdaFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    filters = listOf(
        fieldAccess(
            opcode = Opcode.IGET_OBJECT,
            definingClass = TRACK_PAGE_PRESENTER_CLASS,
            type = PLAY_SESSION_CONTROLLER_CLASS
        ),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            definingClass = PLAY_SESSION_CONTROLLER_CLASS,
            parameters = listOf("J"),
            returnType = "V"
        )
    )
)

/**
 * Matches TrackPagePresenter.i(View, PlayerItem) where clickable views from TrackPageViewHolder.E()
 * (including PlayerTrackArtworkView) have setOnClickListener(this) called in a loop.
 */
internal object TrackPagePresenterBindViewFingerprint : Fingerprint(
    definingClass = TRACK_PAGE_PRESENTER_CLASS,
    returnType = "V",
    parameters = listOf("Landroid/view/View;", "Lcom/soundcloud/android/playback/ui/PlayerItem;"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            smali = "Ljava/util/Iterator;->next()Ljava/lang/Object;"
        ),
        checkCast("Landroid/view/View;"),
        methodCall(
            opcode = Opcode.INVOKE_VIRTUAL,
            smali = "Landroid/view/View;->setOnClickListener(Landroid/view/View\$OnClickListener;)V"
        )
    )
)

/**
 * Matches TrackPagePresenter.c(View, PlayState, boolean) which updates the active track page state.
 */
internal object TrackPagePresenterUpdatePlayStateFingerprint : Fingerprint(
    definingClass = TRACK_PAGE_PRESENTER_CLASS,
    returnType = "V",
    parameters = listOf("Landroid/view/View;", PLAY_STATE_CLASS, "Z")
)

/**
 * Matches DefaultPlaySessionStateProvider.g(PlayStateCompatWrapper) which receives every global
 * playback state update.
 */
internal object DefaultPlaySessionStateUpdateFingerprint : Fingerprint(
    definingClass = DEFAULT_PLAY_SESSION_STATE_PROVIDER_CLASS,
    returnType = "V",
    parameters = listOf(PLAY_STATE_WRAPPER_CLASS)
)

/**
 * Matches TrackPageExtensionsKt.a(PlayState, long, long, long) to resolve PlayState.isPlaying()
 * (the second boolean getter invoked on PlayState, i.e. c()Z).
 */
internal object TrackPageExtensionsToPlaybackStateInputFingerprint : Fingerprint(
    definingClass = TRACK_PAGE_EXTENSIONS_CLASS,
    parameters = listOf(PLAY_STATE_CLASS, "J", "J", "J"),
    filters = listOf(
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            definingClass = PLAY_STATE_CLASS,
            parameters = listOf(),
            returnType = "Z"
        ),
        methodCall(
            opcode = Opcode.INVOKE_INTERFACE,
            definingClass = PLAY_STATE_CLASS,
            parameters = listOf(),
            returnType = "Z"
        )
    )
)

/**
 * Matches PlayState's playback speed getter (the sole ()F method on PlayState).
 */
internal object PlayStateSpeedMethodFingerprint : Fingerprint(
    definingClass = PLAY_STATE_CLASS,
    parameters = listOf(),
    returnType = "F"
)
