package io.github.jibrilfr.truequeue.patches.search

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import io.github.jibrilfr.truequeue.patches.shared.isMessage

private const val OBJECT = "Ljava/lang/Object;"

private object HeaderPresenterFingerprint : Fingerprint(
    name = "<clinit>",
    strings = listOf("com/google/android/apps/youtube/music/ui/presenter/MusicElementHeaderPresenter"),
)

/** Shows the header of a page that the server describes, such as a playlist. Its second parameter is this description. */
internal object ShowHeaderFingerprint : Fingerprint(
    classFingerprint = HeaderPresenterFingerprint,
    parameters = listOf("L", "L"),
    returnType = "V",
    custom = { method, _ ->
        // The class also has a method for any object, that calls this one.
        val (first, second) = method.parameterTypes.map { it.toString() }
        second != OBJECT && !isMessage(first) && isMessage(second)
    },
)

/** Opens a menu at the bottom of the screen. Its first parameter is the menu. */
internal object OpenMenuFingerprint : Fingerprint(
    parameters = listOf("L", OBJECT, "L", "L"),
    returnType = "V",
    strings = listOf("MUSIC_MENU_BOTTOM_SHEET_FRAGMENT_TAG"),
)

/** Closes the keyboard when the user touches the results of the search inside a playlist. */
internal object TouchResultsFingerprint : Fingerprint(
    parameters = listOf("Landroid/support/v7/widget/RecyclerView;", "Landroid/view/MotionEvent;"),
    returnType = "Z",
    filters = listOf(
        methodCall("Landroid/view/MotionEvent;->getAction()I"),
        methodCall(name = "getWindow", location = MatchAfterWithin(12)),
        // The number of the keyboard among the parts of the screen that belong to Android.
        literal(8L, location = MatchAfterWithin(5)),
    ),
)
