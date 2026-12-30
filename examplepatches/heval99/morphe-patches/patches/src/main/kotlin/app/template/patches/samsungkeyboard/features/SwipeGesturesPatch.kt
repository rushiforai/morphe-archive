package app.template.patches.samsungkeyboard.features

import app.morphe.patcher.patch.PatchException
import app.template.patches.samsungkeyboard.controls.SAMSUNG_CONTROLS_PACKAGE
import app.template.patches.samsungkeyboard.controls.SamsungKeyboardControlsCategory
import app.template.patches.samsungkeyboard.controls.keyboardServiceHookPatch
import app.template.patches.samsungkeyboard.controls.requireLocal
import app.template.patches.samsungkeyboard.controls.samsungKeyboardControls
import app.template.patches.shared.addInstructionsChecked
import app.template.patches.shared.hevalcontrols.HevalFeature
import app.template.patches.shared.hevalcontrols.HevalPageFeature
import app.template.patches.shared.hevalcontrols.featurePatch
import app.template.patches.shared.requireNoBranchTargetAt
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val log = java.util.logging.Logger.getLogger("SamsungKeyboard")

/** The Patch settings id; `controls/SwipeGestures.java` reads the same one. */
internal const val SWIPE_GESTURES = "samsungkeyboard.swipe_gestures"

/** The page with an action for each swipe; it keeps its own values (`controls/SwipeGestures.java`). */
internal const val SWIPE_GESTURES_PAGE_CLASS = "app.template.extension.samsungkeyboard.controls.SwipeGesturesPage"

internal val SWIPE_GESTURES_PAGE = HevalPageFeature(
    id = "samsungkeyboard.swipe_gestures_page",
    name = "Swipes and their actions",
    description = "Choose what a swipe with two or three fingers does.",
    category = SamsungKeyboardControlsCategory.TYPING,
    page = SWIPE_GESTURES_PAGE_CLASS,
    dependencies = listOf(SWIPE_GESTURES),
    icon = "list",
)

/** One gesture as Samsung's Keys Cafe hands it over; a plug-in interface, so its names are kept. */
private const val GESTURE_PACKAGE = "Lcom/samsung/android/honeyboard/plugins/keyscafe/oreoshake/"
internal const val GESTURE_INFO = "${GESTURE_PACKAGE}OreoShakeInfo;"
internal const val GESTURE_TYPE = "${GESTURE_PACKAGE}constants/OreoShakeType;"
internal const val GESTURE_DIRECTION = "${GESTURE_PACKAGE}constants/OreoShakeDirection;"

/** The names `controls/SwipeGestures.java` uses; the page offers exactly these actions. */
internal val GESTURE_FINGERS = listOf("TWO_FINGER", "THREE_FINGER")
internal val GESTURE_DIRECTIONS = listOf("LEFT", "RIGHT", "UP", "DOWN")
internal val GESTURE_ACTIONS = listOf(
    "UNDO", "REDO", "SELECT_ALL", "COPY", "COPY_ALL", "CUT", "PASTE", "MOVE_CURSOR_BEFORE", "MOVE_CURSOR_AFTER",
    "MOVE_CURSOR_BEFORE_BY_WORD", "MOVE_CURSOR_AFTER_BY_WORD", "MOVE_CURSOR_TO_FRONT", "MOVE_CURSOR_TO_BACK",
    "CHANGE_LANGUAGE", "EMOJI",
)

private const val GESTURES = "${SAMSUNG_CONTROLS_PACKAGE}SwipeGestures;"
private const val LIST = "Ljava/util/List;"
private const val STRING = "Ljava/lang/String;"

private fun Instruction.call() = (this as? ReferenceInstruction)?.reference as? MethodReference
private fun Instruction.fieldRef() = (this as? ReferenceInstruction)?.reference as? FieldReference
private fun Instruction.string() = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string
private fun Instruction.register() = (this as OneRegisterInstruction).registerA
private fun Method.code() = implementation?.instructions?.toList().orEmpty()
private fun Method.sig() = "$definingClass->$name"

@Suppress("unused")
val ownSwipeGesturesPatch = samsungKeyboardControls.featurePatch(
    HevalFeature(
        id = SWIPE_GESTURES,
        name = "Swipes with two or three fingers",
        description = "Uses the actions you pick under \"Swipes and their actions\" for these swipes over the keys.",
        category = SamsungKeyboardControlsCategory.TYPING,
        default = false,
        // The keyboard reads its gestures when it builds its view.
        restartRequired = true,
        icon = "sliders",
    ),
    // The Manager name stays; saved selections go by it.
    name = "Own swipe gestures",
    description = "Lets you pick what a swipe with two or three fingers over the keys does. Turn it on in Patch settings.",
    default = true,
    dependencies = setOf(keyboardServiceHookPatch),
) {
    val what = "Own swipe gestures"

    // Validate every site first, then edit.
    // 1. The keyboard makes its list from the one of Keys Cafe, or else from its own two gestures when a check allows it.
    val make = GestureListFingerprint.method
    make.requireLocal()
    val code = make.code()
    val owner = classDefBy(make.definingClass)
    val own = code.indexOfFirst { it.string() == DEFAULT_GESTURES_LOG }
    val allowed = (own downTo 2).firstOrNull { code[it].opcode == Opcode.IF_EQZ }
        ?.takeIf { code[it - 1].opcode == Opcode.MOVE_RESULT && code[it - 1].register() == code[it].register() }
        ?.let { code[it - 2].call() }
        ?.takeIf { it.definingClass == owner.type && it.parameterTypes.isEmpty() && it.returnType == "Z" }
        ?: throw PatchException("$what: ${make.sig()} does not ask whether its own gestures are allowed")
    // It then remembers that it was given a list, and does not make its own any more.
    val given = code.singleOrNull { it.opcode == Opcode.SPUT_BOOLEAN }?.fieldRef()?.takeIf { it.definingClass == owner.type }
        ?: throw PatchException("$what: ${make.sig()} does not remember a given list")
    val readers = owner.methods.filter { m -> m.returnType == LIST && m.parameterTypes.isEmpty() && m.code().any { it.opcode == Opcode.SGET_BOOLEAN && it.fieldRef()?.toString() == given.toString() } }
    val read = readers.singleOrNull()?.let { mutableOf(it) } ?: throw PatchException("$what: expected one method that hands the gestures out, found ${readers.map { it.sig() }}")
    val readCode = read.code()
    val flag = readCode.indices.single { readCode[it].opcode == Opcode.SGET_BOOLEAN }
    val kept = readCode[flag].register()
    val test = readCode.indices.firstOrNull { it > flag && readCode[it].opcode == Opcode.IF_NEZ && readCode[it].register() == kept }
    if (test == null || kept > 15 || readCode.subList(flag + 1, test).any { it.opcode.setsRegister() && it.register() == kept }) {
        throw PatchException("$what: ${read.sig()} does not test the remembered list")
    }
    read.requireNoBranchTargetAt(flag + 1, what)

    // 2. The objects the list is made of.
    val constructor = "<init>($GESTURE_TYPE$GESTURE_DIRECTION$GESTURE_ACTION)V"
    (classDefByOrNull(GESTURE_INFO) ?: throw PatchException("$what: $GESTURE_INFO not found")).requirePublic(what, methods = listOf(constructor))
    requireGestureNames(GESTURE_TYPE, GESTURE_FINGERS, what)
    requireGestureNames(GESTURE_DIRECTION, GESTURE_DIRECTIONS, what)
    requireGestureNames(GESTURE_ACTION, GESTURE_ACTIONS, what)
    classDefBy("L${SWIPE_GESTURES_PAGE_CLASS.replace('.', '/')};")

    finishStub(
        GESTURES, "info($STRING$STRING$STRING)Ljava/lang/Object;", 1,
        """
            invoke-static {p0}, $GESTURE_TYPE->valueOf($STRING)$GESTURE_TYPE
            move-result-object p0
            invoke-static {p1}, $GESTURE_DIRECTION->valueOf($STRING)$GESTURE_DIRECTION
            move-result-object p1
            invoke-static {p2}, $GESTURE_ACTION->valueOf($STRING)$GESTURE_ACTION
            move-result-object p2
            new-instance v0, $GESTURE_INFO
            invoke-direct {v0, p0, p1, p2}, $GESTURE_INFO->$constructor
            return-object v0
        """,
    )
    // p0 is the keyboard's gesture list, p1 the list of Keys Cafe or null.
    make.addInstructionsChecked(
        0,
        """
            invoke-virtual {p0}, $allowed
            move-result v0
            invoke-static {p1, v0}, $GESTURES->list(${LIST}Z)$LIST
            move-result-object p1
        """,
    )
    read.addInstructionsChecked(
        flag + 1,
        """
            invoke-static {v$kept}, $GESTURES->keep(Z)Z
            move-result v$kept
        """,
    )
    samsungKeyboardControls.register(SWIPE_GESTURES_PAGE)
    log.info("$what: list made in ${make.sig()} (own gestures: ${allowed.name}), handed out by ${read.sig()}")
}
