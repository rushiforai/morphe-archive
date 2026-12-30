package app.southstar21.patches.youtubemusic.layout.player

import app.morphe.patcher.Fingerprint
import app.southstar21.patches.youtubemusic.misc.notification.CustomActionsFingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val WATCH_WHILE_LAYOUT = "Lcom/google/android/apps/youtube/music/watchpage/ui/WatchWhileLayout;"
internal const val TIME_BAR = "Lcom/google/android/apps/youtube/music/watchpage/MusicPlaybackControlsTimeBar;"

/** The time bar's setup of one of its time text paints: (paint, color, alignRight). Private in 9.35.54. */
internal object TimeBarTextPaintFingerprint : Fingerprint(
    definingClass = TIME_BAR,
    returnType = "V",
    parameters = listOf("Landroid/graphics/Paint;", "I", "Z"),
)

/** The time bar's height animator's constructor: (time bar, resting height, dragging height). */
internal fun isTimeBarHeightsInit(instruction: Instruction): Boolean {
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return instruction.opcode == Opcode.INVOKE_DIRECT && reference.name == "<init>" &&
        reference.parameterTypes.map { it.toString() } == listOf(TIME_BAR, "I", "I")
}

/**
 * The player controls' setup of the time bar once they're inflated: the one place that builds the
 * seek bar's height animator in 9.51.51.
 */
internal object TimeBarHeightsFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/apps/youtube/music/watchpage/MusicPlaybackControls;",
    name = "onFinishInflate",
    returnType = "V",
    parameters = listOf(),
    custom = { method, _ -> method.implementation?.instructions?.any(::isTimeBarHeightsInit) == true },
)

/**
 * The same constructor in 9.35.54, with how long the bar takes to grow last: (time bar, resting
 * height, dragging height, duration).
 */
internal fun isStyledTimeBarHeightsInit(instruction: Instruction): Boolean {
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return instruction.opcode == Opcode.INVOKE_DIRECT && reference.name == "<init>" &&
        reference.parameterTypes.map { it.toString() } == listOf(TIME_BAR, "I", "I", "I")
}

/**
 * The time bar's own setup of its height animator in 9.35.54, which draws the seek bar in one of
 * two styles: growing while dragged, as in 9.51.51, or plain, 2 dp high with a round handle (the
 * heights are the handle's then).
 */
internal object StyledTimeBarHeightsFingerprint : Fingerprint(
    definingClass = TIME_BAR,
    returnType = "V",
    parameters = listOf(),
    custom = { method, _ -> method.implementation?.instructions?.any(::isStyledTimeBarHeightsInit) == true },
)

/** The time bar's onMeasure, which lays out 9.35.54's plain seek bar 2 dp high. */
internal object TimeBarMeasureFingerprint : Fingerprint(
    definingClass = TIME_BAR,
    name = "onMeasure",
    returnType = "V",
    parameters = listOf("I", "I"),
)

/**
 * WatchWhileLayout's method that moves the player to a new state (an enum: DISMISSED,
 * MINIMIZED, MAXIMIZED_NOW_PLAYING...). Its only public method taking just one object, the state.
 */
internal object PlayerStateFingerprint : Fingerprint(
    definingClass = WATCH_WHILE_LAYOUT,
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "V",
    custom = { method, _ ->
        val parameters = method.parameterTypes.map { it.toString() }
        parameters.size == 1 && parameters[0].startsWith("L") &&
            !parameters[0].startsWith("Landroid/") && !parameters[0].startsWith("Ljava/")
    },
)

/** WatchWhileLayout's own dispatchTouchEvent, which 9.35.54 doesn't have. */
internal object WatchWhileLayoutTouchFingerprint : Fingerprint(
    definingClass = WATCH_WHILE_LAYOUT,
    name = "dispatchTouchEvent",
    returnType = "Z",
    parameters = listOf("Landroid/view/MotionEvent;"),
)

/**
 * The Litho text component: its constructor names it. Its methods build the text it shows
 * with one static call, given the conversion context (which holds the component's path).
 */
internal object TextComponentFingerprint : Fingerprint(
    name = "<init>",
    strings = listOf("TextComponent"),
)

/**
 * The Elements converter that applies a component's layout style from YouTube Music's server
 * data (sizes, minimum sizes, margins, padding, flex): (component context, conversion context,
 * String, ?, style, node holder, ?), without the fourth in 9.35.54. The style is the only Object.
 */
internal object LayoutStyleFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, classDef ->
        val parameters = method.parameterTypes.map { it.toString() }
        parameters.size in 6..7 && parameters[2] == "Ljava/lang/String;" &&
            parameters.indexOf("Ljava/lang/Object;") == parameters.size - 3 &&
            classDef.methods.any { it.parameterTypes.size == 2 && it.parameterTypes[0] == "F" && it.parameterTypes[1] == "Landroid/util/DisplayMetrics;" }
    },
)

/**
 * A call setting a track's volume: AudioTrack.setVolume, or the static (AudioTrack, float) call
 * Morphe Patches' Sonos Cast puts in its place.
 */
internal fun isTrackVolumeCall(instruction: Instruction): Boolean {
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return when (instruction.opcode) {
        Opcode.INVOKE_VIRTUAL ->
            reference.definingClass == "Landroid/media/AudioTrack;" && reference.name == "setVolume"

        Opcode.INVOKE_STATIC ->
            reference.name == "setVolume" &&
                reference.parameterTypes.map { it.toString() } == listOf("Landroid/media/AudioTrack;", "F")

        else -> false
    }
}

/**
 * Media3's audio sink setting its track's volume (setVolumeInternal): the one method of the app
 * with no parameters that sets an AudioTrack's volume. Extension classes (ours and Morphe
 * Patches') are left out: some set a track's volume too.
 */
internal object AudioSinkVolumeFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(),
    custom = { method, classDef ->
        !classDef.type.startsWith("Lapp/") &&
            method.implementation?.instructions?.any(::isTrackVolumeCall) == true
    },
)

/**
 * The Elements step that converts an element's children (for every kind of component, lists
 * included), one child by index: private, returning the list, with the children list and a
 * flag last. It shuffles the order it converts them in, so it calls Collections.shuffle, and
 * starts its result with Collections.nCopies.
 */
internal object ChildrenConverterFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Ljava/util/List;",
    custom = { method, _ ->
        val parameters = method.parameterTypes.map { it.toString() }
        val calls = method.implementation?.instructions?.mapNotNull {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)
        }.orEmpty()
        parameters.size == 6 && parameters[4] == "Ljava/util/List;" && parameters[5] == "Z" &&
            calls.any { it.definingClass == "Ljava/util/Collections;" && it.name == "shuffle" } &&
            calls.any { it.definingClass == "Ljava/util/Collections;" && it.name == "nCopies" }
    },
)

/** A paint's setColor. */
internal fun isSetColor(instruction: Instruction): Boolean {
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return instruction.opcode == Opcode.INVOKE_VIRTUAL && reference.name == "setColor" &&
        reference.definingClass == "Landroid/graphics/Paint;" && reference.parameterTypes.map { it.toString() } == listOf("I")
}

/** A paint's setShader. */
internal fun isSetShader(instruction: Instruction): Boolean {
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return reference.name == "setShader" && reference.definingClass == "Landroid/graphics/Paint;"
}

/** PlaybackStateCompat.Builder's setState: (state, position, speed). */
internal fun isSetPlaybackState(instruction: Instruction): Boolean {
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return false
    return instruction.opcode == Opcode.INVOKE_VIRTUAL && reference.returnType == "V" &&
        reference.parameterTypes.map { it.toString() } == listOf("I", "J", "F")
}

/**
 * The media session controller's method that makes up the session's playback state when something
 * changed (which, as bits, is its one parameter). It's run right away; the session gets the state
 * up to a second later.
 */
internal object PlaybackStateFingerprint : Fingerprint(
    classFingerprint = CustomActionsFingerprint,
    returnType = "V",
    parameters = listOf("I"),
    custom = { method, _ -> method.implementation?.instructions?.any(::isSetPlaybackState) == true },
)

/** The server flag of the album art across the whole top of the full player. */
internal const val FULL_SCREEN_ART_FLAG = 45762151L

/** The method a flag's value is read through, called by [instruction]: one of an object's, (..., id, default) -> value. */
internal fun flagGetter(instruction: Instruction): MethodReference? {
    val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference ?: return null
    val parameters = reference.parameterTypes.map { it.toString() }
    val instance = instruction.opcode == Opcode.INVOKE_VIRTUAL || instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE
    return reference.takeIf { instance && it.returnType == "Z" && parameters.takeLast(2) == listOf("J", "Z") }
}

/**
 * What a tap on the full player's title opens, if anything: the first link in the title of the song
 * that's on. The player page's only method without parameters that gives an Optional, and asked too
 * for whether the title can be tapped.
 */
internal object TitleCommandFingerprint : Fingerprint(
    returnType = "Lj\$/util/Optional;",
    parameters = listOf(),
    custom = { method, classDef ->
        classDef.methods.any { it.name == "<init>" && it.parameterTypes.firstOrNull()?.toString() == WATCH_WHILE_LAYOUT } &&
            method.implementation?.instructions?.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "findFirst"
            } == true
    },
)

/** The number of a menu item that opens something, in YouTube's messages. */
private const val MENU_NAVIGATION_ITEM = 66441108L

/** Gives the command of a menu's item, its one parameter, null for an item without one. */
internal fun isMenuItemCommand(method: Method, command: String): Boolean {
    if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.parameterTypes.size != 1) return false
    return method.returnType == command &&
        method.implementation?.instructions?.any { (it as? WideLiteralInstruction)?.wideLiteral == MENU_NAVIGATION_ITEM } == true
}

/** Gives the text of a menu's item, its one parameter. In the same class as [isMenuItemCommand]'s. */
internal fun isMenuItemText(method: Method, menuItem: String): Boolean {
    if (!AccessFlags.STATIC.isSet(method.accessFlags) || method.returnType != "Ljava/lang/CharSequence;") return false
    return method.parameterTypes.map { it.toString() } == listOf(menuItem) &&
        method.implementation?.instructions?.any { (it as? WideLiteralInstruction)?.wideLiteral == MENU_NAVIGATION_ITEM } == true
}
