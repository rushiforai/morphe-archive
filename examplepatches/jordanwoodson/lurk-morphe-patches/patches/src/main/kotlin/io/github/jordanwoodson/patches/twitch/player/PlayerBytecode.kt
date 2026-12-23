package io.github.jordanwoodson.patches.twitch.player

import io.github.jordanwoodson.patches.twitch.shared.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import io.github.jordanwoodson.patches.shared.bridge
import io.github.jordanwoodson.patches.shared.invokeStatic
import io.github.jordanwoodson.patches.shared.parameterRegister
import io.github.jordanwoodson.patches.shared.requireLowRegisters
import io.github.jordanwoodson.patches.twitch.shared.requireNotBranchTarget
import io.github.jordanwoodson.patches.twitch.shared.TWITCH_CODE
import io.github.jordanwoodson.patches.twitch.shared.twitchMatch
import io.github.jordanwoodson.patches.shared.requireUnwritten as sharedRequireUnwritten

/** Smali descriptor of the extension's player class. */
internal const val PLAYER = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchPlayer;"

/** The base class of Twitch's native player presenters (live, VOD, clips, vertical). */
context(context: BytecodePatchContext)
internal fun playerPresenterClass(): ClassDef =
    PlayerPresenterFingerprint.twitchMatch("player presenter base class").originalClassDef

/**
 * The player presenter method the error screen's Retry calls, with (0, true): a new access token and playlist
 * for live streams, the same position for videos. An interface method of the presenter base class.
 */
context(context: BytecodePatchContext)
internal fun playerRetry(): MethodReference {
    val presenter = playerPresenterClass()
    val errorScreen = PlayerErrorRetryFingerprint.twitchMatch("player error screen").originalMethod
    val action = context.classDefBy(errorScreen.parameterTypes.last().toString())
    val retry = action.methods.flatMap { method -> method.implementation?.instructions?.toList().orEmpty() }
        .filter { it.opcode == Opcode.INVOKE_INTERFACE }
        .mapNotNull { (it as ReferenceInstruction).reference as? MethodReference }
        .filter { it.returnType == "V" && it.parameterTypes.map { type -> type.toString() } == listOf("Ljava/lang/Integer;", "Z") }
        .distinct().singleOrNull()
        ?: throw PatchException("Twitch: the player error screen's Retry changed")
    if (retry.definingClass !in presenter.interfaces) throw PatchException("Twitch: Retry is not a player presenter call")
    return retry
}

private const val VIEW_DELEGATE = "Ltv/twitch/android/core/mvp/viewdelegate/BaseViewDelegate;"
private const val PLAYER_VIEWS = "Lio/github/jordanwoodson/extension/shared/twitch/TwitchPlayerViews;"
private const val ATTACHED = "$PLAYER_VIEWS->attached(Ljava/lang/Object;Landroid/view/View;)V"

/**
 * Every native player presenter (live, VOD, clip) attaching its player view, so a long-press or a tapped
 * overlay resolves to the presenter under it rather than to a preloaded neighbour. Refresh stream and VOD
 * chapters both need it; the first to run inserts the one call, which TwitchPlayerViews passes on to
 * whichever of them is included.
 */
context(context: BytecodePatchContext)
internal fun hookPlayerViewAttach() {
    val match = Fingerprint(
        definingClass = playerPresenterClass().type, returnType = "V", parameters = listOf("L"),
        filters = listOf(
            fieldAccess(definingClass = VIEW_DELEGATE, type = "Landroid/view/View;", opcode = Opcode.IGET_OBJECT),
            methodCall(definingClass = "Landroid/view/View;", name = "addOnLayoutChangeListener"),
        ),
    ).twitchMatch("player view attach")
    val method = match.method
    if (method.implementation!!.instructions.any { (it as? ReferenceInstruction)?.reference?.toString() == ATTACHED }) return
    val read = match.instructionMatches.first()
    val view = (read.instruction as TwoRegisterInstruction).registerA
    val self = method.parameterRegister(0)
    method.requireUnwritten(self, read.index, "player presenter")
    method.requireNotBranchTarget(read.index + 1, "player view attach")
    // Mid-method, with no register proven free: fail rather than emit a call that would be dropped.
    method.requireLowRegisters("player view attach", self, view)
    method.addInstructions(read.index + 1, invokeStatic(ATTACHED, self, view))
}

/** Fails if an instruction before [end] writes [register], so it still holds the parameter there. */
internal fun MutableMethod.requireUnwritten(register: Int, end: Int, what: String) =
    sharedRequireUnwritten(TWITCH_CODE, register, 0, end, what)

/** The shared bridge() for a stub of [PLAYER] that returns nothing. */
context(context: BytecodePatchContext)
internal fun bridge(name: String, smali: String) = context.bridge(PLAYER, name, "${smali.trimIndent()}\nreturn-void")

/**
 * Calls [hook] with the settings gear of a classic overlay ([what] player), right after the overlay looks the view up
 * by its settings_button ID, moves the result into a register and casts it to ImageView.
 */
context(context: BytecodePatchContext)
internal fun hookSettingsGear(overlay: Fingerprint, what: String, hook: String) {
    val match = overlay.twitchMatch("$what player overlay")
    val method = match.method
    val code = method.implementation!!.instructions
    val id = match.instructionMatches[1]
    val idRegister = (id.instruction as OneRegisterInstruction).registerA
    val lookup = code[id.index + 1] as? FiveRegisterInstruction
    val cast = (id.index + 2..id.index + 5).firstOrNull { index ->
        code[index].opcode == Opcode.CHECK_CAST &&
            ((code[index] as ReferenceInstruction).reference as TypeReference).type == "Landroid/widget/ImageView;"
    }
    val arguments = lookup?.let {
        listOf(it.registerC, it.registerD, it.registerE, it.registerF, it.registerG).take(it.registerCount)
    }.orEmpty()
    if (idRegister !in arguments || code[id.index + 2].opcode != Opcode.MOVE_RESULT_OBJECT || cast == null) {
        throw PatchException("Twitch: the $what player's settings button lookup changed")
    }
    val gear = (code[cast] as OneRegisterInstruction).registerA
    method.requireNotBranchTarget(cast + 1, "the $what player's settings button")
    method.addInstructions(cast + 1, "invoke-static/range { v$gear .. v$gear }, $hook(Landroid/view/View;)V")
}
