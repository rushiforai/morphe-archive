/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 * Original implementation for discussion #46. No app bytecode is bundled.
 */
package app.morphe.patches.threads.misc.analytics

import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction3rc
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.*
import com.android.tools.smali.dexlib2.iface.reference.*
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference

/** Insert after the existing scheduled-bit read. Never write that bit ourselves. */
internal object BatchAlarmSite {
    const val ACTION = "action_batch_upload"
    const val LABEL = "AnalyticsUploadAlarm"
    const val RECEIVER = "Lcom/instagram/analytics/uploadscheduler/AnalyticsUploadAlarmReceiver;"
    const val HELPER = "Lapp/morphe/extension/hushthreads/misc/Analytics;"
    const val NAME = "skipBatchAlarm"
    private const val SET = "Landroid/app/AlarmManager;->set(IJLandroid/app/PendingIntent;)V"
    private const val CLOCK = "Landroid/os/SystemClock;->elapsedRealtime()J"
    private const val FACTORY = "(Landroid/content/Context;II)Landroid/app/PendingIntent;"
    private const val BROADCAST =
        "Landroid/app/PendingIntent;->getBroadcast(Landroid/content/Context;ILandroid/content/Intent;I)Landroid/app/PendingIntent;"

    data class Site(val insert: Int, val register: Int, val factory: String)
    private fun Instruction.ref() = (this as? ReferenceInstruction)?.reference
    private fun Instruction.text() = (ref() as? StringReference)?.string
    private fun Instruction.reg() = (this as? OneRegisterInstruction)?.registerA
    private fun Instruction.number() = (this as? WideLiteralInstruction)?.wideLiteral

    // A helper that merely mentions getBroadcast may return a different token.
    fun returnsBroadcast(method: Method): Boolean {
        val code = method.implementation?.instructions?.toList() ?: return false
        val call = code.indices.singleOrNull { code[it].ref()?.toString() == BROADCAST } ?: return false
        return call + 3 == code.size && code.none { it is OffsetInstruction } &&
            code[call].opcode == Opcode.INVOKE_STATIC && code[call + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
            code.last().opcode == Opcode.RETURN_OBJECT && code.last().reg() == code[call + 1].reg() &&
            code.count { it.opcode == Opcode.RETURN_OBJECT } == 1
    }

    // Require the factory to get its Intent from this same builder and pass it to getBroadcast.
    fun broadcasts(method: Method): Boolean {
        if (!returnsBroadcast(method)) return false
        val impl = method.implementation ?: return false
        val code = impl.instructions.toList()
        if (code.size != 7) return false
        val intent = code[0] as? FiveRegisterInstruction ?: return false
        val flags = code[2] as? FiveRegisterInstruction ?: return false
        val send = code[4] as? FiveRegisterInstruction ?: return false
        val self = impl.registerCount - 4
        return intent.opcode == Opcode.INVOKE_VIRTUAL && intent.registerC == self &&
            intent.registerD == self + 1 && intent.ref().toString().endsWith("(Landroid/content/Context;)Landroid/content/Intent;") &&
            code[1].opcode == Opcode.MOVE_RESULT_OBJECT && code[1].reg() == send.registerE &&
            flags.opcode == Opcode.INVOKE_VIRTUAL && flags.registerC == self && flags.registerD == self + 3 &&
            flags.ref().toString().endsWith("(I)I") && code[3].opcode == Opcode.MOVE_RESULT &&
            code[3].reg() == send.registerF && send.registerF != send.registerE &&
            send.registerC == self + 1 && send.registerD == self + 2
    }

    fun locate(method: Method): Site? {
        if (method.returnType != "V" || method.parameterTypes.size != 3 ||
            method.parameterTypes.last().toString() != "I") return null
        val code = method.implementation?.instructions?.toList() ?: return null
        val label = code.indices.singleOrNull { code[it].text() == LABEL } ?: return null
        val action = code.indices.singleOrNull { code[it].text() == ACTION } ?: return null
        if (code.any { it.text() == "action_upload_retry" || it.text() == "WarmHeartbeat" }) return null
        val receiver = code.indices.singleOrNull { code[it].opcode == Opcode.CONST_CLASS &&
            (code[it].ref() as? TypeReference)?.type == RECEIVER } ?: return null
        val gate = label + 2
        if (gate + 3 != receiver || receiver + 3 != action || action + 1 >= code.size) return null
        // The same explicit Intent must get the receiver class and the batch action.
        val init = code[receiver + 2] as? FiveRegisterInstruction ?: return null
        val setter = code[action + 1] as? FiveRegisterInstruction ?: return null
        if (init.ref()?.toString() != "Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V" ||
            init.registerE != code[receiver].reg() || init.registerC != code[receiver + 1].reg() ||
            setter.ref()?.toString() != "Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;" ||
            setter.registerC != init.registerC || setter.registerD != code[action].reg()) return null
        val flag = code[gate - 1] as? TwoRegisterInstruction ?: return null
        if (flag.opcode != Opcode.IGET_BOOLEAN || code[gate].opcode != Opcode.IF_NEZ ||
            code[gate].reg() != flag.registerA) return null
        val field = flag.ref() as? FieldReference ?: return null
        val pc = IntArray(code.size + 1)
        for (i in code.indices) pc[i + 1] = pc[i] + code[i].codeUnits
        fun dest(i: Int): Int = pc.binarySearch(pc[i] + (code[i] as OffsetInstruction).codeOffset)
        val end = dest(gate)
        if (end !in code.indices || code[end].opcode != Opcode.RETURN_VOID) return null
        // No jump may enter the guard between the flag read and its consumer.
        if (code.indices.any { code[it] is OffsetInstruction && dest(it) == gate }) return null
        val write = code.indices.singleOrNull { code[it].opcode == Opcode.IPUT_BOOLEAN &&
            code[it].ref() == field } ?: return null
        val saved = code[write] as TwoRegisterInstruction
        if (saved.registerB != flag.registerB || code.first().opcode != Opcode.CONST_4 ||
            code.first().number() != 1L || code.first().reg() != saved.registerA) return null
        if ((1 until write).any {
                val ins = code[it]
                ins.opcode.setsRegister() && (ins.reg() == saved.registerA ||
                    (ins.opcode.setsWideRegister() && ins.reg() == saved.registerA - 1))
            }) return null
        val set = code.indices.singleOrNull { code[it].ref()?.toString() == SET } ?: return null
        val invoke = code[set] as? FiveRegisterInstruction ?: return null
        if (invoke.opcode != Opcode.INVOKE_VIRTUAL || invoke.registerCount != 5 ||
            !(action < set && set < write && write < end)) return null
        if (set + 1 >= write || code[set + 1].opcode != Opcode.GOTO || dest(set + 1) != write ||
            write + 1 >= end || code[write + 1].opcode != Opcode.RETURN_VOID) return null
        val factory = (action + 1 until set).singleOrNull {
            code[it].ref()?.toString()?.endsWith(FACTORY) == true
        } ?: return null
        // Follow the action-bearing Intent into the builder that creates the token.
        if (factory != action + 8) return null
        val ctor = code[action + 3] as? FiveRegisterInstruction ?: return null
        val loader = code[action + 4] as? FiveRegisterInstruction ?: return null
        val bind = code[action + 6] as? FiveRegisterInstruction ?: return null
        val create = code[factory] as? FiveRegisterInstruction ?: return null
        if (code[action + 2].opcode != Opcode.NEW_INSTANCE || code[action + 2].reg() != create.registerC ||
            ctor.opcode != Opcode.INVOKE_DIRECT || ctor.registerC != create.registerC ||
            ctor.ref().toString() != code[action + 2].ref().toString() + "-><init>()V" ||
            loader.ref().toString() != "Landroid/content/Context;->getClassLoader()Ljava/lang/ClassLoader;" ||
            loader.registerC != init.registerD || code[action + 5].opcode != Opcode.MOVE_RESULT_OBJECT ||
            bind.opcode != Opcode.INVOKE_VIRTUAL || bind.registerC != create.registerC ||
            bind.registerD != init.registerC || bind.registerE != code[action + 5].reg() ||
            setOf(bind.registerC, bind.registerD, bind.registerE).size != 3 ||
            !bind.ref().toString().endsWith("(Landroid/content/Intent;Ljava/lang/ClassLoader;)V") ||
            code[action + 7].number() != 134217728L || code[action + 7].reg() != create.registerF ||
            create.opcode != Opcode.INVOKE_VIRTUAL || create.registerC == create.registerF ||
            create.registerD != init.registerD) return null
        val clock = (factory + 1 until set).singleOrNull { code[it].ref()?.toString() == CLOCK } ?: return null
        // Both the cached and freshly created token must reach the same null check.
        if (clock + 5 >= set || factory + 4 != clock) return null
        val load = code[gate + 1] as? TwoRegisterInstruction ?: return null
        val store = code[factory + 2] as? TwoRegisterInstruction ?: return null
        if (load.opcode != Opcode.IGET_OBJECT || store.opcode != Opcode.IPUT_OBJECT ||
            load.ref() != store.ref() || load.registerB != flag.registerB || store.registerB != flag.registerB ||
            load.registerA != invoke.registerG || store.registerA != invoke.registerG ||
            code[gate + 2].opcode != Opcode.IF_NEZ || code[gate + 2].reg() != invoke.registerG ||
            dest(gate + 2) != clock - 1 || code[clock - 1].opcode != Opcode.IF_EQZ ||
            code[clock - 1].reg() != invoke.registerG || dest(clock - 1) != end) return null
        val sum = code[clock + 3] as? TwoRegisterInstruction ?: return null
        if (code[factory + 1].opcode != Opcode.MOVE_RESULT_OBJECT || code[factory + 1].reg() != invoke.registerG ||
            code[clock + 1].opcode != Opcode.MOVE_RESULT_WIDE || code[clock + 1].reg() != invoke.registerE ||
            code[clock + 2].number() != 300000L || code[clock + 2].reg() != sum.registerB ||
            sum.opcode != Opcode.ADD_LONG_2ADDR || sum.registerA != invoke.registerE ||
            invoke.registerF != invoke.registerE + 1 ||
            code[clock + 4].number() != 2L || code[clock + 4].reg() != invoke.registerD ||
            code[clock + 5].opcode != Opcode.GOTO || dest(clock + 5) != set) return null
        if (code.subList(gate, end).any { it.opcode == Opcode.MONITOR_ENTER || it.opcode == Opcode.MONITOR_EXIT }) return null
        return Site(gate, flag.registerA, code[factory].ref().toString())
    }

    fun insert(impl: MutableMethodImplementation, site: Site) {
        val helper = ImmutableMethodReference(HELPER, NAME, listOf("Z"), "Z")
        impl.addInstruction(site.insert, BuilderInstruction3rc(Opcode.INVOKE_STATIC_RANGE, site.register, 1, helper))
        impl.addInstruction(site.insert + 1, BuilderInstruction11x(Opcode.MOVE_RESULT, site.register))
    }
}
