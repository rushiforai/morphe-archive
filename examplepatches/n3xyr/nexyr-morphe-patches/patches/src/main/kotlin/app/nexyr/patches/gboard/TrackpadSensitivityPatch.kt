package app.nexyr.patches.gboard

import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.intSliderOption

@Suppress("unused")
val trackpadSensitivityPatch = bytecodePatch(
    name = "Trackpad sensitivity",
    description = "Turns on Gboard's cursor trackpad and tunes it: how fast it moves the cursor, a cursor that " +
        "follows the finger, opening it from a swipe after a set distance, holding ?123 as a trackpad key, and " +
        "keeping the cursor on the first and last lines. The values here are the defaults of the \"nexyr " +
        "patches\" page in Gboard's settings.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    dependsOn(trackpadCorePatch)

    val speed = intSliderOption(
        "speed", 20, 200, 45, 5,
        "Cursor speed",
        "Cursor speed in percent of Gboard's (100). Lower moves the cursor less for the same finger movement.",
    )
    val start = intSliderOption(
        "start", 10, 100, 20, 5,
        "Start distance",
        "Finger travel before the cursor starts moving, in percent of one cursor step (of Gboard's first step " +
            "when linear movement is off).",
    )
    val linear = booleanOption(
        key = "linear",
        default = true,
        title = "Linear movement",
        description = "The cursor follows the finger: the same speed whether the finger moves slowly or fast, no " +
            "movement lost between two cursor steps, diagonal moves kept, no stop at word ends, and the cursor " +
            "scrolls by itself only at the very edge of the screen. Off: Gboard's trackpad as it is.",
    )
    val activation = intSliderOption(
        "activationDistance", 0, 10, 1, 1,
        "Activation distance",
        "Finger travel in mm on the space bar that opens the trackpad, with no waiting time. " +
            "0 keeps Gboard's rule: the finger has to keep moving for about 150 ms.",
    )
    val anyKey = booleanOption(
        key = "anyKey",
        default = false,
        title = "Start from any key",
        description = "A swipe that starts on any key but Shift opens the trackpad, not only one on the space bar, " +
            "the arrows or delete.\n\n" +
            "⚠ Warning: with this on, glide typing (writing words by sliding the finger over the letters) " +
            "no longer works: the slide opens the trackpad instead.",
    )

    val holdSymbols = booleanOption(
        key = "holdSymbols",
        default = true,
        title = "Trackpad while ?123 is held",
        description = "Hold ?123 (ABC on the symbols keyboard): another finger moves the cursor. Lifting that " +
            "finger keeps the trackpad open; lifting ?123 closes it. Sliding the ?123 finger up onto Shift " +
            "selects text. A tap on ?123 still switches keyboards.",
    )
    val edgeLines = booleanOption(
        key = "edgeLines",
        default = true,
        title = "Keep the cursor on the first and last lines",
        description = "Moving up on the first line (down on the last) does not send the cursor to the start (end) " +
            "of the text, unless the finger keeps going that way for about three lines.",
    )

    execute {
        fun Boolean?.flag() = if (this == true) 1 else 0
        setConstant(TUNING, "sensitivityApplied", 1)
        setConstant(TUNING, "speedDefault", speed.value ?: 100)
        setConstant(TUNING, "startDefault", start.value ?: 100)
        setConstant(TUNING, "linearDefault", linear.value.flag())
        setConstant(TUNING, "activationDefault", activation.value ?: 0)
        setConstant(TUNING, "anyKeyDefault", anyKey.value.flag())
        setConstant(TUNING, "holdSymbolsDefault", holdSymbols.value.flag())
        setConstant(TUNING, "edgeLinesDefault", edgeLines.value.flag())
    }
}
