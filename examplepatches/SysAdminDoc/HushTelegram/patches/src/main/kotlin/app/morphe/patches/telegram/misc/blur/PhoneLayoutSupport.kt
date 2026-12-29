/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.blur

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.telegram.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.telegram.misc.extension.requireStatusMethod
import app.morphe.patches.telegram.misc.localcontrols.Mention
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlHook
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.forEachClassMentioning
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.addInstructions
import app.morphe.util.names.origString
import app.morphe.util.names.origType
import app.morphe.util.names.tgMutableClassDefByOrNull
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

internal const val PHONE_LAYOUT = "$EXTENSION_PACKAGE/misc/PhoneLayout;"
internal const val IS_TABLET = "$ANDROID_UTILITIES->isTablet()Z"
internal const val TABLET_MODE_OFF = "$SHARED_CONFIG->forceDisableTabletMode:Z"

/** Telegram's tablet answer and where in it the Disable tablet mode flag is read. */
internal class PhoneLayoutPlan(val method: MutableMethod?, val read: Int, val missing: String?) {
    /** The flag goes past the extension right after it's read, in the register it was read into. */
    fun apply(into: (MutableMethod) -> MutableMethod = { it }) {
        val target = into(method!!)
        val flag = target.getInstruction(read).namedRegisters().single()
        target.addInstructions(read + 1, """
            invoke-static/range {v$flag .. v$flag}, $PHONE_LAYOUT->forced(I)I
            move-result v$flag
        """)
    }

    fun rehearse() = apply { MutableMethod(ImmutableMethod.of(it)) }

    companion object {
        fun missing(why: String) = PhoneLayoutPlan(null, -1, why)
    }
}

/**
 * AndroidUtilities.isTablet, which every tablet layout choice in Telegram asks: a tablet's screen,
 * unless SharedConfig.forceDisableTabletMode, the Disable tablet mode flag in Telegram's debug
 * menu, is set. It reads the flag once, and nothing lands right after the read. Anything else that
 * reads the flag must be a toggle that writes it back (the debug menu) or Telegram's settings load,
 * so no copy of the answer elsewhere misses the switch.
 */
internal fun BytecodePatchContext.resolvePhoneLayout(): PhoneLayoutPlan {
    requireStatusMethod("phoneLayout")
    controlHook(PHONE_LAYOUT, "forced", listOf("I"), "I")
    val utilities = tgMutableClassDefByOrNull(ANDROID_UTILITIES) ?: return PhoneLayoutPlan.missing("AndroidUtilities is missing")
    val answers = utilities.methods.filter { it.origString() == IS_TABLET && AccessFlags.STATIC.isSet(it.accessFlags) }
    if (answers.size != 1) return PhoneLayoutPlan.missing("Telegram's tablet answer changed (${answers.size} found)")
    val method = answers.single()
    val body = method.controlBody()
    val reads = body.indices.filter { body[it].opcode == Opcode.SGET_BOOLEAN && body[it].controlRef() == TABLET_MODE_OFF }
    if (reads.size != 1) return PhoneLayoutPlan.missing("Telegram's tablet answer no longer reads Disable tablet mode once (${reads.size})")
    val read = reads.single()
    if (read + 1 >= body.size) return PhoneLayoutPlan.missing("Telegram's tablet answer ends at its Disable tablet mode read")
    val flow = ControlFlow.of(method)
    if (flow.normal.indices.any { from -> from != read && read + 1 in flow.normal[from] } || flow.exceptional.any { read + 1 in it }) {
        return PhoneLayoutPlan.missing("Telegram's tablet answer jumps in right after its Disable tablet mode read")
    }
    var elsewhere = 0
    forEachClassMentioning(Mention.reference(TABLET_MODE_OFF)) { cls ->
        if (cls.origType.startsWith("Lapp/hushtelegram/")) return@forEachClassMentioning
        for (other in cls.methods) {
            if (other.toString() == method.toString()) continue
            val refs = other.controlBody().filter { it.controlRef() == TABLET_MODE_OFF }.map { it.opcode }
            if (Opcode.SGET_BOOLEAN in refs && Opcode.SPUT_BOOLEAN !in refs) elsewhere++
        }
    }
    if (elsewhere != 0) return PhoneLayoutPlan.missing("Telegram reads Disable tablet mode outside its tablet answer ($elsewhere)")
    return PhoneLayoutPlan(method, read, null)
}
