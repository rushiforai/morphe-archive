/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.api

import app.morphe.util.names.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.telegram.misc.extension.patchLog
import app.morphe.patches.telegram.misc.extension.telegramExtensionPatch
import app.morphe.patches.telegram.misc.extension.writeStub
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.patches.telegram.misc.localcontrols.requireReachable
import app.morphe.util.ControlFlow
import app.morphe.util.RegisterLiveness
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefBy

internal const val SUPPORTS_PASSKEYS = "Lorg/telegram/messenger/BuildVars;->SUPPORTS_PASSKEYS:Z"
internal const val PASSKEYS_WORK = "$SIGN_IN_HELP->passkeysWork(I)Z"
internal const val PASSKEYS_LISTED = "$SIGN_IN_HELP->passkeysListed(ILjava/lang/Object;)Z"
internal const val PASSKEYS_TAPPED = "$SIGN_IN_HELP->passkeysTapped(ILjava/lang/Object;)Z"
internal const val PASSKEYS_ADDABLE = "$SIGN_IN_HELP->passkeysAddable()Z"
internal const val PRIVACY_PAGE = "Lorg/telegram/ui/PrivacySettingsActivity;"
internal const val PASSKEY = "Lorg/telegram/tgnet/tl/TL_account\$Passkey;"
internal const val ADD_PASSKEY_ROW = "Lorg/telegram/ui/PasskeysActivity;->addPasskeyRow:I"
internal const val SETUP_PASSKEY = "SETUP_PASSKEY"
private const val SET_CONTAINS = "Ljava/util/Set;->contains(Ljava/lang/Object;)Z"

/**
 * Where Telegram decides to offer a passkey in [method]: each read of BuildVars.SUPPORTS_PASSKEYS, and
 * the result of a `contains("SETUP_PASSKEY")` check on a set (the chat list's "set up a passkey"
 * banner). Each index is the instruction that puts the answer in a register.
 */
internal fun passkeyGates(method: Method): List<Int> {
    val body = method.controlBody()
    return body.indices.filter { index ->
        val instruction = body[index]
        if (instruction.opcode == Opcode.SGET_BOOLEAN) return@filter instruction.controlRef() == SUPPORTS_PASSKEYS
        if (instruction.opcode != Opcode.MOVE_RESULT || index < 2) return@filter false
        val call = body[index - 1]
        val key = body[index - 2]
        call.opcode == Opcode.INVOKE_INTERFACE && call.controlRef() == SET_CONTAINS && key.controlString() == SETUP_PASSKEY &&
            (call as FiveRegisterInstruction).registerD == (key as OneRegisterInstruction).registerA
    }
}

/**
 * The page's field read that follows the check at [gate] on the privacy page, or null when the code
 * after it isn't `if-eqz answer; iget from the page`. It names the page's register: the row reads its
 * row count there and the row's tap reads the list of passkeys.
 */
internal fun privacyPageRead(body: List<Instruction>, gate: Int): TwoRegisterInstruction? {
    if (gate + 2 >= body.size) return null
    val answer = (body[gate] as OneRegisterInstruction).registerA
    val test = body[gate + 1]
    val read = body[gate + 2]
    if (test.opcode != Opcode.IF_EQZ || (test as OneRegisterInstruction).registerA != answer) return null
    if (read.opcode != Opcode.IGET && read.opcode != Opcode.IGET_OBJECT) return null
    if (read.controlRef()?.startsWith("$PRIVACY_PAGE->") != true) return null
    // Both go in one 35c call, which reaches v15.
    return (read as TwoRegisterInstruction).takeIf { answer <= 15 && it.registerB <= 15 }
}

/** The end of the Passkeys page's list of passkeys at [index], with a register free there and the method's return. */
internal class PasskeyListEnd(val index: Int, val free: Int, val done: Int)

/**
 * Where [method], the Passkeys page's row filler, has put in the account's passkeys and goes on to its
 * Add button and the text about making one, or null. That's the way out of the loop over the list,
 * whose counter nothing reads any more.
 */
internal fun passkeyListEnd(method: Method): PasskeyListEnd? {
    val body = method.controlBody()
    if (body.none { it.opcode == Opcode.IPUT && it.controlRef() == ADD_PASSKEY_ROW }) return null
    val flow = ControlFlow.of(method)
    val loop = body.indices.filter { at ->
        body[at].opcode == Opcode.IF_GE && at + 3 < body.size && body[at + 3].opcode == Opcode.CHECK_CAST && body[at + 3].controlRef() == PASSKEY
    }.singleOrNull() ?: return null
    val end = flow.normal[loop].singleOrNull { it != loop + 1 } ?: return null
    val counter = (body[loop] as TwoRegisterInstruction).registerA
    val done = body.indices.lastOrNull { body[it].opcode == Opcode.RETURN_VOID } ?: return null
    if (end <= loop || done <= end || counter > 255 || counter in RegisterLiveness.of(method).liveInto(end)) return null
    return PasskeyListEnd(end, counter, done)
}

private fun Method.signature() = name + parameterTypes.joinToString("", "(", ")") + returnType

/** Whether anything but [previous] falling through, a branch or a handler included, reaches [next]. */
private fun ControlFlow.hasOtherEntry(next: Int, previous: Int): Boolean =
    normal.indices.any { it != previous && next in normal[it] } || exceptional.any { next in it }

private fun BytecodePatchContext.reachable(field: String) = try {
    requireReachable(field, static = false)
    true
} catch (_: PatchException) {
    false
}

/**
 * Hides passkeys where they can't work. Telegram gates passkey setup, its settings row and the
 * passkey step at sign-in on BuildVars.SUPPORTS_PASSKEYS, which upstream says to turn off on forks,
 * and shows a "set up a passkey" banner whenever the server suggests one. Each of those answers now
 * goes through SignInHelp.passkeysWork, which keeps it only when the install carries Telegram's own
 * package name and signature, the pair telegram.org lets use its passkeys. Part of HushTelegram
 * settings, which every feature family carries; Telegram's code and password sign-in routes, saved
 * sessions and 2FA are untouched, and a build that moves any of the checks patches on with a warning.
 *
 * Passkeys the account already has are Telegram's own list: it asks its server for them and deletes
 * one with a plain request, so Android's passkey service has no part in it. On the privacy page the
 * two checks therefore also say yes when that list has something in it, and the Passkeys page then
 * stops after the passkeys, since what follows is about making one (issue #114).
 */
internal val passkeyGatePatch = bytecodePatch {
    dependsOn(telegramExtensionPatch)

    execute {
        controlHook(SIGN_IN_HELP, "passkeysWork", listOf("I"), "Z")
        controlHook(SIGN_IN_HELP, "passkeysListed", listOf("I", "Ljava/lang/Object;"), "Z")
        controlHook(SIGN_IN_HELP, "passkeysTapped", listOf("I", "Ljava/lang/Object;"), "Z")
        controlHook(SIGN_IN_HELP, "passkeysAddable", emptyList(), "Z")
        val hosts = mutableListOf<Pair<String, String>>()
        val fillers = mutableListOf<Pair<String, String>>()
        val pageReads = mutableListOf<String?>()
        forEachClassMentioning(
            Mention.reference(SUPPORTS_PASSKEYS) or Mention.string(SETUP_PASSKEY) or Mention.reference(ADD_PASSKEY_ROW),
        ) { cls ->
            if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
            for (method in cls.methods) {
                val gates = passkeyGates(method)
                if (gates.isNotEmpty()) hosts += cls.type to method.signature()
                if (passkeyListEnd(method) != null) fillers += cls.type to method.signature()
                if (gates.isEmpty() || cls.origType != PRIVACY_PAGE) continue
                val body = method.controlBody()
                val flow = ControlFlow.of(method)
                gates.mapTo(pageReads) { gate ->
                    privacyPageRead(body, gate)?.takeUnless { flow.hasOtherEntry(gate + 1, gate) }?.let { (it as Instruction).controlRef() }
                }
            }
        }
        // The row and its tap, one of them reading the list, and the one place the Passkeys page is
        // done with the passkeys. Short of all of it, the privacy page keeps the plain check.
        val list = pageReads.filterNotNull().singleOrNull { it.endsWith(":Ljava/util/ArrayList;") }
        val listed = pageReads.size == 2 && null !in pageReads && list != null && fillers.size == 1 && reachable(list)
        if (listed) {
            writeStub(SIGN_IN_HELP, "savedPasskeys", 1, """
                check-cast p0, $PRIVACY_PAGE
                iget-object p0, p0, $list
                return-object p0
            """)
        }
        var hooked = 0
        var skipped = 0
        var reads = 0
        var banners = 0
        for ((type, signature) in hosts) {
            val method = tgMutableClassDefBy(type).methods.single { it.signature() == signature }
            val flow = ControlFlow.of(method)
            // Last first, so the indexes still to come stay where they were.
            for (gate in passkeyGates(method).asReversed()) {
                if (method.getInstruction(gate).opcode == Opcode.SGET_BOOLEAN) reads++ else banners++
                if (flow.hasOtherEntry(gate + 1, gate)) {
                    skipped++
                    continue
                }
                val register = (method.getInstruction(gate) as OneRegisterInstruction).registerA
                val pageRead = if (listed && method.origDefiningClass == PRIVACY_PAGE) privacyPageRead(method.controlBody(), gate) else null
                if (pageRead != null) {
                    val hook = if ((pageRead as Instruction).controlRef() == list) PASSKEYS_TAPPED else PASSKEYS_LISTED
                    method.addInstructions(
                        gate + 1,
                        """
                            invoke-static { v$register, v${pageRead.registerB} }, $hook
                            move-result v$register
                        """,
                    )
                    hooked++
                    continue
                }
                method.addInstructions(
                    gate + 1,
                    """
                        invoke-static/range { v$register .. v$register }, $PASSKEYS_WORK
                        move-result v$register
                    """,
                )
                hooked++
            }
        }
        if (listed) {
            val (type, signature) = fillers.single()
            val method = tgMutableClassDefBy(type).methods.single { it.signature() == signature }
            val end = passkeyListEnd(method)!!
            // The loop's way out lands here, so the insert has to take that landing over.
            method.addInstructionsAtControlFlowLabel(
                end.index,
                """
                    invoke-static {}, $PASSKEYS_ADDABLE
                    move-result v${end.free}
                    if-eqz v${end.free}, :hush_done
                """,
                ExternalLabel("hush_done", method.getInstruction(end.done)),
            )
        }
        if (hooked + skipped == 0) {
            patchLog.warning("Passkeys: Telegram's passkey checks weren't found, so a re-signed install still offers " +
                "passkeys that can't work.")
            return@execute
        }
        if (reads == 0) {
            patchLog.warning("Passkeys: Telegram's passkey switch wasn't read anywhere, so a re-signed install still " +
                "offers passkey setup and the passkey step at sign-in.")
        }
        if (banners == 0) {
            patchLog.warning("Passkeys: the chat list's check for the set up a passkey banner wasn't found, so the " +
                "banner can still show on a re-signed install.")
        }
        if (!listed) {
            patchLog.warning("Passkeys: the privacy page's list of passkeys wasn't found where it's expected, so " +
                "passkeys already on the account stay out of sight on a re-signed install.")
        }
        if (skipped > 0) {
            patchLog.warning("Passkeys: $skipped of ${hooked + skipped} passkey checks have another way in, so those " +
                "still offer passkeys on a re-signed install.")
        }
    }
}
