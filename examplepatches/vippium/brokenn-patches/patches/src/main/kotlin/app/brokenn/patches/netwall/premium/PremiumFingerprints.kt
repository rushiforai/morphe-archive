package app.brokenn.patches.netwall.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal object PremiumRowClickFingerprint : Fingerprint(
    custom = { method, _ ->
        val references = method.implementation?.instructions
            ?.filterIsInstance<ReferenceInstruction>()
            ?.map { it.reference.toString() }
            .orEmpty()

        references.any { it == "Lq9/a;->P(Landroid/app/Activity;Ljava/lang/String;)V" } &&
            references.any { it.startsWith("Lp8/w;-><init>(Ljava/lang/Boolean;)V") } &&
            references.any { it.startsWith("Lb1/b3;->getValue()") }
    },
)
