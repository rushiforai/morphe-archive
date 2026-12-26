package app.morphe.util

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.util.addInstructionsWithLabels
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/** `View.GONE`. */
private const val VIEW_GONE = "0x8"

/**
 * Keeps every instance of this `View` subclass hidden.
 *
 * Hiding only the constructor a fingerprint matched is not enough:
 *
 * - Views inflated from XML are built with `(Context, AttributeSet)`, while views built in code
 *   usually use `(Context)`, and most of these classes do not chain their constructors. So every
 *   constructor is patched.
 * - The app shows its components again later with `setVisibility(VISIBLE)`. So visibility changes
 *   made after construction are forced to `GONE` as well.
 *
 * The constructors call the superclass `setVisibility` with `invoke-super`. A virtual call would run
 * the class's own `setVisibility` override, which can read fields that are only set after
 * construction (for example `AdCountdownView.setVisibility` dereferences a field assigned later in
 * `a()`), and crash with a `NullPointerException` while the view is inflated.
 */
private const val PATCHLAB_PREFS_TYPE = "Lapp/patchlab/settings/PatchLabPrefs;"

internal fun MutableClass.keepViewHidden() {
    keepViewHiddenInternal(null, null)
}

/**
 * Keeps every instance of this `View` subclass hidden whenever `PatchLabPrefs.$isEnabledMethod()`
 * returns `true` at runtime, using `PatchLabPrefs.$visFilterMethod(I)I` on visibility changes.
 */
internal fun MutableClass.keepViewHiddenIf(isEnabledMethod: String, visFilterMethod: String) {
    keepViewHiddenInternal(isEnabledMethod, visFilterMethod)
}

private fun MutableClass.keepViewHiddenInternal(isEnabledMethod: String?, visFilterMethod: String?) {
    val superType = superclass ?: throw PatchException("$type has no superclass; it is not a View subclass")

    // Copy the list before methods are added to the class below.
    val constructors = methods.filter { it.name == "<init>" && it.implementation != null }
    if (constructors.isEmpty()) throw PatchException("$type declares no constructor with code")
    constructors.forEach { it.hideAtEveryReturn(superType, isEnabledMethod) }

    forceGoneOnVisibilityChanges(superType, visFilterMethod)
}

/**
 * Sets `View.GONE` with `invoke-super` right before each `return-void` of this constructor.
 *
 * The `return-void` is replaced in place, so branches that target it run the inserted code too.
 * The first parameter register (`p1`, the `Context` of a view constructor) is no longer needed at
 * that point and holds the visibility value, so no local register is required.
 */
private fun MutableMethod.hideAtEveryReturn(superType: String, isEnabledMethod: String?) {
    val code = implementation ?: throw PatchException("$definingClass->$name has no code")
    val firstParameter = parameters.firstOrNull()?.type
        ?: throw PatchException("$definingClass->$name has no parameter register to hold the visibility value")
    if (firstParameter == "J" || firstParameter == "D") {
        throw PatchException("$definingClass->$name starts with a wide parameter; cannot hold the visibility value in p1")
    }

    // `this`, one register per parameter, and a second one for each long or double.
    val parameterRegisters = 1 + parameters.size + parameters.count { it.type == "J" || it.type == "D" }
    val thisRegister = code.registerCount - parameterRegisters
    val writesThis = instructions.any { instruction ->
        val register = (instruction as? OneRegisterInstruction)?.registerA ?: return@any false
        (instruction.opcode.setsRegister() && register == thisRegister) ||
            (instruction.opcode.setsWideRegister() && register + 1 == thisRegister)
    }
    if (writesThis) {
        throw PatchException("$definingClass->$name reuses the register of `this`; the view cannot be hidden safely")
    }

    val returnIndices = instructions.withIndex()
        .filter { (_, instruction) -> instruction.opcode == Opcode.RETURN_VOID }
        .map { (index, _) -> index }
    if (returnIndices.isEmpty()) {
        throw PatchException("$definingClass->$name has no return-void; expected a void constructor")
    }

    // From the last return backwards, so earlier indices stay valid.
    returnIndices.asReversed().forEach { index ->
        if (isEnabledMethod == null) {
            replaceInstruction(index, "const/16 p1, $VIEW_GONE")
            addInstructions(
                index + 1,
                """
                    invoke-super/range { p0 .. p1 }, $superType->setVisibility(I)V
                    return-void
                """.trimIndent(),
            )
        } else {
            val lbl = "patchlab_keep_vis_$index"
            replaceInstruction(index, "nop")
            addInstructionsWithLabels(
                index + 1,
                """
                    invoke-static {}, $PATCHLAB_PREFS_TYPE->$isEnabledMethod()Z
                    move-result p1
                    if-eqz p1, :$lbl
                    const/16 p1, $VIEW_GONE
                    invoke-super/range { p0 .. p1 }, $superType->setVisibility(I)V
                    :$lbl
                    return-void
                """.trimIndent(),
            )
        }
    }
}

/**
 * Forces `GONE` whenever the app changes the visibility of this class after construction.
 *
 * - If the class declares `setVisibility(I)V` itself, its argument is replaced at the start.
 * - Otherwise an override is added that forwards `GONE` to the superclass.
 * - If an app superclass declares `setVisibility(I)V` as `final` (for example AndroidX
 *   `MediaRouteButton` or `CoordinatorLayout`), it cannot be overridden. That method is guarded with
 *   an `instance-of` check instead, so only instances of this class are affected.
 */
private fun MutableClass.forceGoneOnVisibilityChanges(superType: String, visFilterMethod: String?) {
    methods.firstOrNull { it.isSetVisibility() }?.let { own ->
        if (own.implementation == null) throw PatchException("$type->setVisibility(I)V has no code")
        if (visFilterMethod == null) {
            own.addInstruction(0, "const/16 p1, $VIEW_GONE")
        } else {
            own.addInstructions(
                0,
                """
                    invoke-static/range { p1 .. p1 }, $PATCHLAB_PREFS_TYPE->$visFilterMethod(I)I
                    move-result p1
                """.trimIndent(),
            )
        }
        return
    }

    var ancestorType: String? = superType
    while (ancestorType != null) {
        // Framework classes are not in the APK. View.setVisibility and its framework overrides are not final.
        val ancestor = classDefByOrNull(ancestorType) ?: break
        val declared = ancestor.methods.firstOrNull { it.isSetVisibility() }
        if (declared != null) {
            if (AccessFlags.FINAL.isSet(declared.accessFlags)) {
                guardFinalSetVisibility(mutableClassDefBy(ancestor), visFilterMethod)
                return
            }
            break
        }
        ancestorType = ancestor.superclass
    }

    val override = ImmutableMethod(
        type,
        "setVisibility",
        listOf(ImmutableMethodParameter("I", null, null)),
        "V",
        AccessFlags.PUBLIC.value,
        null,
        null,
        MutableMethodImplementation(if (visFilterMethod == null) 2 else 3),
    ).toMutable()
    val setArg = if (visFilterMethod == null) {
        "const/16 p1, $VIEW_GONE"
    } else {
        """
            invoke-static/range { p1 .. p1 }, $PATCHLAB_PREFS_TYPE->$visFilterMethod(I)I
            move-result p1
        """.trimIndent()
    }
    override.addInstructions(
        0,
        """
            $setArg
            invoke-super { p0, p1 }, $superType->setVisibility(I)V
            return-void
        """.trimIndent(),
    )
    methods.add(override)
}

private fun MutableClass.guardFinalSetVisibility(ancestor: MutableClass, visFilterMethod: String?) {
    val method = ancestor.methods.first { it.isSetVisibility() }
    val registerCount = method.implementation?.registerCount
        ?: throw PatchException("${ancestor.type}->setVisibility(I)V has no code")
    // `this` and the int argument are the last two registers.
    val thisRegister = registerCount - 2
    if (thisRegister < 1) {
        throw PatchException(
            "Cannot keep $type hidden: the final ${ancestor.type}->setVisibility(I)V has no free local register",
        )
    }
    if (thisRegister > 15) {
        throw PatchException("Cannot keep $type hidden: ${ancestor.type}->setVisibility(I)V uses registers above v15")
    }

    val setArg = if (visFilterMethod == null) {
        "const/16 p1, $VIEW_GONE"
    } else {
        """
            invoke-static/range { p1 .. p1 }, $PATCHLAB_PREFS_TYPE->$visFilterMethod(I)I
            move-result p1
        """.trimIndent()
    }
    method.addInstructionsWithLabels(
        0,
        """
            instance-of v0, p0, $type
            if-eqz v0, :keep_visibility
            $setArg
            :keep_visibility
            nop
        """.trimIndent(),
    )
}

private fun Method.isSetVisibility() =
    name == "setVisibility" &&
        returnType == "V" &&
        parameterTypes.size == 1 &&
        parameterTypes[0].toString() == "I"
