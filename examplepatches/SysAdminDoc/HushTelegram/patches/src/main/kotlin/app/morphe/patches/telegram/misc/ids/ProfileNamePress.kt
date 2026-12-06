/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.ids

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.liveAcrossInjection
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.extension.requireThisIntact
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlShape
import app.morphe.util.addInstructionsAtControlFlowLabel
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val PROFILE_NAMES = "$EXTENSION_PACKAGE/misc/ProfileNames;"
internal const val PROFILE_NAME_BIND = "$PROFILE_NAMES->bindName(Landroid/view/View;JJ)V"

/**
 * Copy a profile's name with a long press (#145): as the profile's createView returns, the name
 * at the top of the profile goes to the extension with the IDs the profile shows.
 */
internal class ProfileNamePress(
    val method: MutableMethod, val index: Int, val first: Int, val name: FieldReference,
    val user: FieldReference, val chat: FieldReference,
) {
    fun applyTo(target: MutableMethod = method) = target.addInstructionsAtControlFlowLabel(index, """
        move-object/from16 v$first, p0
        iget-wide v${first + 1}, v$first, $user
        iget-wide v${first + 3}, v$first, $chat
        iget-object v$first, v$first, $name
        invoke-static/range {v$first .. v${first + 4}}, $PROFILE_NAME_BIND
    """)
}

/** The long press on a profile's name, or why it can't go in. Nothing changes here: a copy takes the rehearsal. */
internal fun BytecodePatchContext.resolveProfileNamePress(plan: LocalIdsPlan): Pair<ProfileNamePress?, String?> = try {
    Pair(profileNamePress(plan), null)
} catch (missing: PatchException) {
    Pair(null, missing.message)
}

private fun BytecodePatchContext.profileNamePress(plan: LocalIdsPlan): ProfileNamePress {
    requireStatusMethod("profileNamePress")
    controlHook(PROFILE_NAMES, "bindName", listOf("Landroid/view/View;", "J", "J"), "V")
    val profile = tgMutableClassDefBy(PROFILE)
    val create = profile.methods.filter { it.origName == "createView" }.profileNameSingle("the profile's view")
    val body = create.controlBody()
    // The name at the top is the one view the profile lets scroll a name too long to fit, and then
    // makes focusable through View, which proves to the verifier it's a view.
    val scroll = body.indices.filter { at ->
        body[at].call()?.let { it.origName == "setScrollNonFitText" && it.controlShape(listOf("Z"), "V") } == true
    }.profileNameSingle("the profile name's scrolling setup")
    val receiver = body[scroll].namedRegisters().firstOrNull()
    fun nameAt(at: Int) = body.getOrNull(at)?.takeIf { it.opcode == Opcode.IGET_OBJECT }?.controlField()
        ?.takeIf { it.origDefiningClass == PROFILE }
    val read = (scroll - 1 downTo maxOf(0, scroll - 2)).firstOrNull { body[it].opcode == Opcode.IGET_OBJECT && body[it].namedRegisters().firstOrNull() == receiver }
    val name = read?.let(::nameAt)
    profileNameShape(read != null && name != null && (read + 1 until scroll).none { body[it].namedRegisters().firstOrNull() == receiver },
        "the profile's name is no longer read from the profile where it learns to scroll")
    val focus = body.getOrNull(scroll + 2)
    profileNameShape(nameAt(scroll + 1)?.toString() == name.toString() && focus != null && focus.call()?.toString() == "Landroid/view/View;->setFocusable(Z)V" &&
        focus.namedRegisters().firstOrNull() == body[scroll + 1].namedRegisters().firstOrNull(), "the profile's name is no longer made focusable as a view")
    val declared = profile.fields.filter { it.toString() == name.toString() }.profileNameSingle("the profile's name field")
    profileNameShape(!AccessFlags.STATIC.isSet(declared.accessFlags), "the profile's name isn't kept per profile")
    val end = body.indices.filter { body[it].opcode == Opcode.RETURN_OBJECT }.profileNameSingle("the profile view's return")
    create.requireThisIntact("Copy a profile's name", listOf(end))
    val live = create.liveAcrossInjection(end)
    val first = (0..11).firstOrNull { start -> start + 4 < create.localRegisterCount() && (start..start + 4).none { it in live } }
    profileNameShape(first != null, "the profile's view has no five free registers in a row where it returns")
    val press = ProfileNamePress(create, end, first!!, name!!, plan.user, plan.chat)
    press.applyTo(MutableMethod(ImmutableMethod.of(create)))
    return press
}

/** Throws [why] as it stands, which the patch's warning quotes. */
private fun profileNameShape(ok: Boolean, why: String) {
    if (!ok) throw PatchException(why)
}

private fun <T> List<T>.profileNameSingle(why: String): T {
    profileNameShape(size == 1, "$why is missing or ambiguous")
    return single()
}
