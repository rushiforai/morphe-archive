package app.variablenine.patches.archive

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction10x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction35c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil

/*
 * The switches of these patches, in the settings screen of the Morphe patches for Reddit
 * (SettingsScreen.java).
 *
 * That screen is not part of Reddit. It comes into the app with the official Morphe
 * patches for it, as a class of their extension, and is built by one method of that
 * class. There is no place in it where another bundle could enter its settings, so one
 * call is added to that method, which hands the screen to this bundle's extension.
 *
 * The class is in the app only after the patches that bring it have run, and patches
 * run in the order of their names, whichever bundle they are from. So this is done at
 * the very end, when every patch has run (the patcher calls that step "finalize").
 *
 * The call stands in front of the step in which that screen goes over its pages to give
 * each one its top bar, so that the page added here gets one as well. Where that step is
 * not found, the call stands at the end of the method.
 *
 * Nothing depends on it. An app without that screen, or with one that is not built as
 * described here, is patched without the switches, and everything these patches do is
 * then on.
 */

/** The fragment of Morphe's settings screen for Reddit, and the method that puts its entries together. */
private const val SCREEN = "Lapp/morphe/extension/reddit/settings/preference/RedditPreferenceFragment;"
private const val BUILDS = "initialize"

/** A call the screen makes when its own entries are in and its pages are about to be gone over. */
private const val GOES_OVER_ITS_PAGES = "isModernStyle"

private const val SETTINGS = "Lapp/variablenine/archive/core/SettingsScreen;"
private val ADD = ImmutableMethodReference(SETTINGS, "add", listOf("Ljava/lang/Object;"), "V")

/** What became of the attempt to add the switches to the settings screen. */
internal enum class InSettings {
    /** The call was added. */
    ADDED,

    /** It was there already: an app that was patched before, or another patch of this bundle did it. */
    THERE,

    /** The app has no such screen: the official patches for Reddit were not applied to it. */
    NO_SCREEN,

    /** The screen is not built the way this was written for. Nothing was changed. */
    UNKNOWN,
}

private fun call(instruction: Instruction): MethodReference? =
    (instruction as? ReferenceInstruction)?.reference as? MethodReference

internal fun addSwitchesToTheSettingsScreen(): InSettings {
    val screen = classDefByOrNull(SCREEN) ?: return InSettings.NO_SCREEN
    val builds = screen.methods.singleOrNull {
        it.name == BUILDS && it.parameterTypes.isEmpty() && it.returnType == "V" &&
            !AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: return InSettings.UNKNOWN
    val code = builds.implementation ?: return InSettings.UNKNOWN
    val instructions = code.instructions.toList()
    if (instructions.any { call(it)?.definingClass == SETTINGS }) return InSettings.THERE

    // The screen is handed over from the register it arrived in. It has to be in there still.
    val self = thisRegister(builds)
    if (self < 0 || instructions.any { writes(it, self) }) return InSettings.UNKNOWN
    val hand = { BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, self, 1, ADD) }

    val method = mutableClassDefBy(screen).methods.first { MethodUtil.methodSignaturesMatch(it, builds) }
    val before = instructions.indexOfFirst { call(it)?.name == GOES_OVER_ITS_PAGES }
    val asks = instructions.getOrNull(before)
    if (asks is Instruction35c && asks.opcode == Opcode.INVOKE_STATIC && asks.registerCount == 0) {
        // In place of that call, which follows again right after it: whatever jumps to it arrives here first.
        method.replaceInstruction(before, hand())
        method.addInstruction(before + 1, BuilderInstruction35c(Opcode.INVOKE_STATIC, 0, 0, 0, 0, 0, 0, asks.reference))
        return InSettings.ADDED
    }

    val returns = instructions.withIndex().filter { it.value.opcode == Opcode.RETURN_VOID }.map { it.index }
    if (returns.isEmpty()) return InSettings.UNKNOWN
    // From the last one, so that the ones before it stay where they were counted.
    for (index in returns.asReversed()) {
        method.replaceInstruction(index, hand())
        method.addInstruction(index + 1, BuilderInstruction10x(Opcode.RETURN_VOID))
    }
    return InSettings.ADDED
}
