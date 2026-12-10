package app.sjshb57.patches.pixelstudio.ads

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

private const val casHelper = $$"Lcom/google/common/util/concurrent/AbstractFuture$UnsafeAtomicHelper$2;"
private const val casSignature = "m(Lsun/misc/Unsafe;Ljava/lang/Object;JLjava/lang/Object;Ljava/lang/Object;)Z"
private const val notificationOutline = "Lcom/google/android/gms/ads/internal/util/zzv\$\$ExternalSyntheticApiModelOutline"
private const val sslOutline = "Lcom/yandex/mobile/ads/impl/i80\$\$ExternalSyntheticApiModelOutline"
private const val socketOutline = "Lcom/yandex/mobile/ads/impl/o9\$\$ExternalSyntheticApiModelOutline"

private data class Forwarder(val target: String, val count: Int, val opcode: String = "invoke-virtual")

private val forwarders = mapOf(
    "${notificationOutline}0;->m(Landroid/app/NotificationChannel;Z)V" to
        Forwarder("Landroid/app/NotificationChannel;->setShowBadge(Z)V", 1),
    "${notificationOutline}1;->m(Landroid/app/NotificationManager;Landroid/app/NotificationChannel;)V" to
        Forwarder("Landroid/app/NotificationManager;->createNotificationChannel(Landroid/app/NotificationChannel;)V", 4),
    "${notificationOutline}2;->m(Landroid/app/NotificationManager;Ljava/lang/String;)Landroid/app/NotificationChannel;" to
        Forwarder("Landroid/app/NotificationManager;->getNotificationChannel(Ljava/lang/String;)Landroid/app/NotificationChannel;", 4),
    "${notificationOutline}3;->m(Landroid/app/NotificationChannel;)I" to
        Forwarder("Landroid/app/NotificationChannel;->getImportance()I", 1),
    "${sslOutline}0;->m(Ljavax/net/ssl/SSLSocket;)Ljava/lang/String;" to
        Forwarder("Ljavax/net/ssl/SSLSocket;->getApplicationProtocol()Ljava/lang/String;", 2),
    "${sslOutline}1;->m(Ljavax/net/ssl/SSLParameters;[Ljava/lang/String;)V" to
        Forwarder("Ljavax/net/ssl/SSLParameters;->setApplicationProtocols([Ljava/lang/String;)V", 2),
    "${socketOutline}0;->m(Ljavax/net/ssl/SSLSocket;)Z" to
        Forwarder("Landroid/net/ssl/SSLSockets;->isSupportedSocket(Ljavax/net/ssl/SSLSocket;)Z", 1, "invoke-static"),
    "${socketOutline}1;->m(Ljavax/net/ssl/SSLSocket;Z)V" to
        Forwarder("Landroid/net/ssl/SSLSockets;->setUseSessionTickets(Ljavax/net/ssl/SSLSocket;Z)V", 1, "invoke-static"),
    ("Lcom/google/android/gms/internal/ads/zzgaz\$\$ExternalSyntheticBackportWithForwarding0;->" + casSignature) to
        Forwarder("$casHelper->$casSignature", 4, "invoke-static"),
)

internal fun rewriteForwarders(removedTypes: Set<String>) {
    val counts = mutableMapOf<String, Int>()
    classDefForEach { classDef ->
        if (classDef.type in removedTypes) return@classDefForEach
        classDef.methods.toList().forEach { method ->
            val edits = method.implementation?.instructions?.mapIndexedNotNull { index, instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
                    ?: return@mapIndexedNotNull null
                val key = reference.toString()
                val forwarder = forwarders[key] ?: return@mapIndexedNotNull null
                val replacement = when (instruction.opcode) {
                    Opcode.INVOKE_STATIC -> {
                        val registers = instruction as FiveRegisterInstruction
                        val args = listOf(registers.registerC, registers.registerD, registers.registerE,
                            registers.registerF, registers.registerG).take(registers.registerCount)
                            .joinToString(", ") { "v$it" }
                        "${forwarder.opcode} {$args}, ${forwarder.target}"
                    }
                    Opcode.INVOKE_STATIC_RANGE -> {
                        val registers = instruction as RegisterRangeInstruction
                        check(registers.registerCount > 0)
                        val end = registers.startRegister + registers.registerCount - 1
                        "${forwarder.opcode}/range {v${registers.startRegister} .. v$end}, ${forwarder.target}"
                    }
                    else -> error("Unexpected forwarding instruction: $reference")
                }
                counts[key] = (counts[key] ?: 0) + 1
                index to replacement
            }.orEmpty()
            if (edits.isNotEmpty()) {
                val mutable = mutableClassDefBy(classDef.type).methods.single { it == method }
                edits.forEach { (index, replacement) -> mutable.replaceInstruction(index, replacement) }
            }
        }
    }
    forwarders.forEach { (reference, forwarder) ->
        check(counts[reference] == forwarder.count) {
            "Unexpected Pixel Studio forwarding count for $reference: ${counts[reference]}"
        }
    }
}

private fun MutableClass.replaceBody(name: String, parameter: String, registerCount: Int, smali: String) {
    val original = methods.single { it.name == name && it.parameterTypes.map { p -> p.toString() } == listOf(parameter) }
    check(original.implementation != null)
    val replacement = ImmutableMethod(
        type, original.name, original.parameters, original.returnType, original.accessFlags,
        original.annotations, original.hiddenApiRestrictions,
        ImmutableMethodImplementation(registerCount, emptyList(), emptyList(), emptyList()),
    ).toMutable()
    replacement.addInstructions(0, smali.trimIndent())
    methods.remove(original)
    methods.add(replacement)
}

internal fun removeTransportLogging() {
    val transformer = mutableClassDefBy("Lcom/android/billingclient/api/zzcm;")
    check(transformer.interfaces.remove("Lcom/google/android/datatransport/Transformer;"))

    val logger = mutableClassDefBy("Lcom/android/billingclient/api/zzcn;")
    val transport = logger.fields.single {
        it.name == "zzb" && it.type == "Lcom/google/android/datatransport/Transport;"
    }
    check(logger.fields.remove(transport))
    logger.replaceBody("<init>", "Landroid/content/Context;", 6, """
        invoke-direct {p0}, Ljava/lang/Object;-><init>()V
        const/4 p1, 0x1
        iput-boolean p1, p0, Lcom/android/billingclient/api/zzcn;->zza:Z
        return-void
    """)
    logger.replaceBody("zza", "Lcom/google/android/gms/internal/play_billing/zzji;", 4, """
        iget-boolean v0, p0, Lcom/android/billingclient/api/zzcn;->zza:Z
        const-string v1, "BillingLogger"
        if-eqz v0, :logging_failed
        const-string p1, "Skipping logging since initialization failed."
        invoke-static {v1, p1}, Lcom/google/android/gms/internal/play_billing/zzc;->zzn(Ljava/lang/String;Ljava/lang/String;)V
        return-void
        :logging_failed
        const-string p1, "logging failed."
        invoke-static {v1, p1}, Lcom/google/android/gms/internal/play_billing/zzc;->zzn(Ljava/lang/String;Ljava/lang/String;)V
        return-void
    """)
}
