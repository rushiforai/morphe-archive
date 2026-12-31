package io.github.jibrilfr.truequeue.patches.swipe

import app.morphe.patcher.Fingerprint

/** The main screen of the app receives a touch before its views. */
internal object TouchScreenFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/music/activities/MusicActivity;",
    name = "dispatchTouchEvent",
    parameters = listOf("Landroid/view/MotionEvent;"),
    returnType = "Z",
)
