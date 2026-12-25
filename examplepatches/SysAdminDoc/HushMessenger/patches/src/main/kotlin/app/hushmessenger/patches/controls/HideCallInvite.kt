package app.hushmessenger.patches.controls

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

/**
 * #304: Hide Add people in calls. Once a call connects, the call screen shows one button at the top right, the call
 * controls' header button, and 591 only ever fills it with Add people. The call screen's render reads whether the call
 * shows that button and sets the button's visibility from it:
 *
 *     iget-boolean v1, v13, LX/ATd;->A0T:Z                          (the call shows the header button)
 *     iget-object v0, v12, ActiveCallControls;->A0K:FbImageButton
 *     if-eqz v0, :set
 *     if-nez v1, :shown
 *     const/16 v5, 0x8                                               (GONE)
 *     :shown
 *     invoke-virtual {v0, v5}, Landroid/view/View;->setVisibility(I)V
 *     :set
 *     if-eqz v1, :done                                               (no button: its icon and tap are left alone)
 *     ...the same button's setImageDrawable, setContentDescription and setOnClickListener
 *
 * The switch answers that read right after it's made, so the button goes and the rest is skipped, the way it is while a
 * call is still ringing. Nothing else on the call screen reads it.
 */
internal const val HIDE_CALL_INVITE = "hide_call_invite"

internal const val CALL_INVITE_HELPER = "$SETTINGS->callInviteShown(I)Z"
internal const val ACTIVE_CALL_CONTROLS = "Lcom/facebook/messaging/rtc/incall/impl/active/ActiveCallControls;"
private const val CALL_HEADER_BUTTON = "Lcom/facebook/resources/ui/FbImageButton;"
private const val CALL_SET_VISIBILITY = "Landroid/view/View;->setVisibility(I)V"
private const val CALL_SET_IMAGE = "Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V"
private const val CALL_VIEW_GONE = 8L

/** Where the call screen reads the header button's flag, and the flag's register. */
internal class CallInviteSite(val at: Int, val shown: Int)

private fun Instruction.callRef() = (this as? ReferenceInstruction)?.reference

private fun Instruction.headerButtonField(): FieldReference? = (callRef() as? FieldReference)
    ?.takeIf { opcode == Opcode.IGET_OBJECT && it.definingClass == ACTIVE_CALL_CONTROLS && it.type == CALL_HEADER_BUTTON }

/** The flag read that decides the header button's visibility, as the render above writes it, or null. */
internal fun Method.callInviteSite(): CallInviteSite? {
    if (definingClass != ACTIVE_CALL_CONTROLS || AccessFlags.STATIC.isSet(accessFlags)) return null
    val code = implementation?.instructions?.toList() ?: return null
    val sites = code.indices.mapNotNull { at ->
        if (at + 6 >= code.size || code[at].opcode != Opcode.IGET_BOOLEAN) return@mapNotNull null
        val shown = (code[at] as TwoRegisterInstruction).registerA
        val field = code[at + 1].headerButtonField() ?: return@mapNotNull null
        val button = (code[at + 1] as TwoRegisterInstruction).registerA
        if (code[at + 2].opcode != Opcode.IF_EQZ || (code[at + 2] as OneRegisterInstruction).registerA != button) return@mapNotNull null
        if (code[at + 3].opcode != Opcode.IF_NEZ || (code[at + 3] as OneRegisterInstruction).registerA != shown) return@mapNotNull null
        val gone = code[at + 4]
        if (gone.opcode !in CALL_LITERALS || (gone as NarrowLiteralInstruction).wideLiteral != CALL_VIEW_GONE) return@mapNotNull null
        val visibility = code[at + 5]
        if (visibility.opcode != Opcode.INVOKE_VIRTUAL || visibility.callRef()?.toString() != CALL_SET_VISIBILITY) return@mapNotNull null
        val call = visibility as FiveRegisterInstruction
        if (call.registerC != button || call.registerD != (gone as OneRegisterInstruction).registerA) return@mapNotNull null
        if (code[at + 6].opcode != Opcode.IF_EQZ || (code[at + 6] as OneRegisterInstruction).registerA != shown) return@mapNotNull null
        // The same button takes the header's icon further on: this is the header button and not another one.
        val icon = code.indices.any { read ->
            code[read].headerButtonField() == field && code.subList(read + 1, minOf(code.size, read + 4)).any {
                it.opcode == Opcode.INVOKE_VIRTUAL && it.callRef()?.toString() == CALL_SET_IMAGE &&
                    (it as FiveRegisterInstruction).registerC == (code[read] as TwoRegisterInstruction).registerA
            }
        }
        if (icon) CallInviteSite(at, shown) else null
    }
    return sites.singleOrNull()
}

private val CALL_LITERALS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)

/** The call screen's render, the one method that sets the header button's visibility. Exactly one on each supported build. */
internal fun findHideCallInvite(classes: Iterable<ClassDef>): List<Method> {
    val found = classes.filter { it.type == ACTIVE_CALL_CONTROLS }.flatMap { cls -> cls.methods.filter { it.callInviteSite() != null } }
    return if (found.size == 1) found else emptyList()
}

private fun inviteRequire(condition: Boolean, detail: String) {
    if (!condition) throw PatchException("Messenger controls: the call screen's Add people button changed ($detail)")
}

/** The read, with a four-bit flag register and nothing jumping in between it and the hook. */
internal fun MutableMethod.validateHideCallInvite(): CallInviteSite {
    val site = callInviteSite()
    inviteRequire(site != null, "no single header button visibility read in ${hookId()}")
    site!!
    inviteRequire(site.shown <= 15, "the flag sits in v${site.shown}")
    inviteRequire(site.at + 1 !in jumpTargets(), "a branch lands right after the flag read")
    return site
}

/** Hands the flag to the switch right after it's read; off, the button shows as Messenger decided. */
internal fun MutableMethod.injectHideCallInvite() {
    val site = validateHideCallInvite()
    addInstructions(site.at + 1, """
        invoke-static {v${site.shown}}, $CALL_INVITE_HELPER
        move-result v${site.shown}
    """.trimIndent())
}
