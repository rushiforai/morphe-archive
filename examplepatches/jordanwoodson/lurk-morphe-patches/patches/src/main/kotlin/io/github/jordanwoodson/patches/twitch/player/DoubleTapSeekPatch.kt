package io.github.jordanwoodson.patches.twitch.player

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.jordanwoodson.patches.shared.Locators
import io.github.jordanwoodson.patches.shared.argumentRegister
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.settings.Section
import io.github.jordanwoodson.patches.shared.settings.SwitchSetting
import io.github.jordanwoodson.patches.twitch.settings.twitchSettings
import io.github.jordanwoodson.patches.twitch.settings.twitchSettingsPatch
import io.github.jordanwoodson.patches.twitch.shared.Constants.COMPATIBILITY_TWITCH
import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import io.github.jordanwoodson.patches.twitch.shared.replaceInstruction
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch

private const val DOUBLE_TAP = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchDoubleTap;"
private const val LEFT_PART = 0x3eb33333L // 0.35f
private const val RIGHT_PART = 0x3f266666L // 0.65f

@Suppress("unused")
val doubleTapSeekPatch = bytecodePatch(
    name = "Double tap to seek",
    description = "Double tap the left or right side of a past broadcast to skip back or forward.",
) {
    compatibleWith(COMPATIBILITY_TWITCH)
    dependsOn(twitchSettingsPatch)

    execute {
        // The classic presenter for videos. Its constructor names the two members its gesture handler gets.
        val presenter = VodGesturesFingerprint.twitchMatch("VOD gestures").classDef
        fun Method.isPresenterCall(reference: Any?) = reference is MethodReference && reference.definingClass == presenter.type &&
            reference.name == name && reference.parameterTypes.size == parameterTypes.size && reference.returnType == returnType

        // Whether the gestures apply: Twitch's experiment first, then the state of the player.
        val gestures = Fingerprint(
            definingClass = presenter.type, returnType = "Z", parameters = emptyList(),
            filters = listOf(methodCall(definingClass = "Landroid/view/accessibility/AccessibilityManager;", name = "isTouchExplorationEnabled")),
        ).twitchMatch("VOD gestures enabled").method
        val experiment = (gestures.instruction(0) as? ReferenceInstruction)?.reference as? MethodReference
        if (experiment?.definingClass != presenter.type || experiment.returnType != "Z" || experiment.parameterTypes.isNotEmpty() ||
            gestures.instruction(1).opcode != Opcode.MOVE_RESULT || gestures.instruction(2).opcode != Opcode.IF_EQZ) {
            throw PatchException("Twitch: the VOD gestures no longer ask for their experiment first")
        }

        // The double tap (its place on the view, the view's width), and a further tap while one is being counted.
        val doubleTap = Fingerprint(
            definingClass = presenter.type, returnType = "Z", parameters = listOf("F", "I"),
            filters = listOf(gate(), literal(LEFT_PART), literal(RIGHT_PART)),
        ).twitchMatch("VOD double tap")
        val furtherTap = Fingerprint(
            definingClass = presenter.type, returnType = "V", parameters = listOf("Ljava/lang/Float;"),
            filters = listOf(gate(), literal(LEFT_PART), literal(RIGHT_PART)),
        ).twitchMatch("VOD further tap")
        // Whether a single tap has to wait for a second one: a method that only returns the answer.
        val wait = presenter.methods.filter { method ->
            val code = method.implementation?.instructions?.toList().orEmpty()
            method.returnType == "Z" && method.parameterTypes.isEmpty() && code.size == 3 &&
                gestures.isPresenterCall((code[0] as? ReferenceInstruction)?.reference)
        }.singleOrNull() ?: throw PatchException("Twitch: no single method that makes a tap on a video wait")

        // The seconds a tap adds, before the count is stored.
        val handler = doubleTap.method.instructions().mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .singleOrNull { it.returnType == "V" && it.parameterTypes.size == 1 }
            ?: throw PatchException("Twitch: the VOD double tap changed")
        val tap = mutableClassDefBy(handler.definingClass).methods.single {
            it.name == handler.name && it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == handler.parameterTypes.map(CharSequence::toString)
        }
        Locators.record("twitch.double_tap_seek.tap", tap)
        val sides = classDefBy(handler.parameterTypes[0].toString()).fields.map { it.name }
        if ("LEFT" !in sides || "RIGHT" !in sides) throw PatchException("Twitch: the sides of a VOD double tap changed")
        val add = tap.instructions().withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.ADD_INT_LIT8 && (instruction as NarrowLiteralInstruction).narrowLiteral == 10
        }.singleOrNull() ?: throw PatchException("Twitch: a VOD double tap no longer adds 10 seconds")
        val seconds = (add.value as TwoRegisterInstruction).registerA
        val before = tap.instruction(add.index - 1)
        val stored = tap.instruction(add.index + 1)
        if ((add.value as TwoRegisterInstruction).registerB != seconds || before.opcode != Opcode.IGET || stored.opcode != Opcode.IPUT ||
            (before as TwoRegisterInstruction).registerA != seconds || (stored as TwoRegisterInstruction).registerA != seconds ||
            ((before as ReferenceInstruction).reference as FieldReference) != ((stored as ReferenceInstruction).reference as FieldReference)) {
            throw PatchException("Twitch: the count of a VOD double tap changed")
        }
        val side = tap.argumentRegister(0)
        tap.requireUnwritten(side, add.index, "VOD double tap")
        tap.requireNotBranchTarget(add.index + 1, "VOD double tap")
        tap.replaceInstruction(add.index, invokeStatic("$DOUBLE_TAP->total(ILjava/lang/Object;)I", seconds, side))
        tap.addInstructions(add.index + 1, "move-result v$seconds")

        val answer = (gestures.instruction(1) as OneRegisterInstruction).registerA
        gestures.addInstructions(2, """
            ${invokeStatic("$DOUBLE_TAP->gestures(Z)Z", answer)}
            move-result v$answer
        """)
        listOf(doubleTap, furtherTap).forEach { match ->
            val index = match.instructionMatches.first().index
            match.method.requireNotBranchTarget(index, "VOD double tap")
            match.method.addInstructions(index, invokeStatic("$DOUBLE_TAP->ask()V"))
        }
        wait.addInstructions(0, invokeStatic("$DOUBLE_TAP->ask()V"))

        twitchSettings.add(SwitchSetting("double_tap_seek", "Double tap to seek",
            "Double tap the left or right side of a past broadcast to skip by the VOD skip interval. Keep tapping to " +
                "skip further. In the middle, and on live streams, a double tap still changes the chat mode.",
            Section.PLAYBACK, default = false))
    }
}

/** The presenter asking its gesture handler's switch, a function that returns a Boolean. */
private fun gate() = methodCall(name = "invoke", parameters = emptyList(), returnType = "Ljava/lang/Object;")

private fun MutableMethod.instructions() = implementation!!.instructions
private fun MutableMethod.instruction(index: Int) = implementation!!.instructions[index]
