package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private object TtlWorkerQueueFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    filters = listOf(string("Queue TTL message with invalid ttl: ")),
    custom = { method, _ ->
        method.parameterTypes.size == 2 &&
            method.parameterTypes[1].toString() == "Z"
    },
)

@Suppress("unused")
val keepDisappearingMessagesPatch = patch(
    name = "Keep disappearing messages",
    description = "Opt-in toggle in Zaxor Settings to stop Zalo's local TTL expiry worker and message-expiry check from deleting disappearing messages on your device.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 26), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.KEEP_DISAPPEARING_MESSAGES)
        check(TtlWorkerQueueFingerprint.matchAll(1..1).size == 1)

        // 1. Short-circuit Z:TTLMessagesWorker enqueue (Lzcq;->c(Lh04;Z)V) when opt-in toggle is ON.
        val queueMethod = TtlWorkerQueueFingerprint.method
        val queueImpl = queueMethod.implementation!!
        // Static 2-param method (obj + boolean): 2 param slots at top, leaving v0..v(registerCount - 3) free.
        check(queueImpl.registerCount - 2 >= 1) {
            "${queueMethod.definingClass}->${queueMethod.name} lacks a free local register (regs=${queueImpl.registerCount})"
        }
        queueMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isDisappearingMessagesKept()Z
                move-result v0
                if-eqz v0, :zaxor_stock_ttl_queue
                return-void
            """.trimIndent(),
            ExternalLabel("zaxor_stock_ttl_queue", queueImpl.instructions.first()),
        )

        // 2. Dynamically resolve the message-expiry predicate (Lh04;->f4()Z) from the worker's sweep method (Lzcq;->b()J).
        val msgClassType = queueMethod.parameterTypes[0].toString()
        val workerClass = mutableClassDefBy(queueMethod.definingClass)
        val sweepMethod = workerClass.methods.single { m ->
            AccessFlags.STATIC.isSet(m.accessFlags) &&
                m.parameterTypes.isEmpty() &&
                m.returnType == "J"
        }
        val expiredRef = sweepMethod.implementation!!.instructions
            .filter { it.opcode == Opcode.INVOKE_VIRTUAL }
            .mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
            .single { ref ->
                ref.definingClass == msgClassType &&
                    ref.parameterTypes.isEmpty() &&
                    ref.returnType == "Z"
            }

        val msgClass = mutableClassDefBy(msgClassType)
        val isExpiredMethod = msgClass.methods.single { m ->
            m.name == expiredRef.name &&
                m.parameterTypes.isEmpty() &&
                m.returnType == "Z"
        }
        val isExpiredImpl = isExpiredMethod.implementation!!
        check(isExpiredImpl.registerCount - 1 >= 1) {
            "${isExpiredMethod.definingClass}->${isExpiredMethod.name} lacks a free local register (regs=${isExpiredImpl.registerCount})"
        }
        isExpiredMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZAXOR_EXTRAS->isDisappearingMessagesKept()Z
                move-result v0
                if-eqz v0, :zaxor_stock_ttl_expired
                const/4 v0, 0x0
                return v0
            """.trimIndent(),
            ExternalLabel("zaxor_stock_ttl_expired", isExpiredImpl.instructions.first()),
        )

        registerHooks(PatchId.KEEP_DISAPPEARING_MESSAGES, queueMethod, isExpiredMethod)
        attachZaxorSettings("attachKeepDisappearingMessages")
    }
}
