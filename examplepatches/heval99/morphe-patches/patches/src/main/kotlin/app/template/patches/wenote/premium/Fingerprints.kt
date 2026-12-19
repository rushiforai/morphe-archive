package app.template.patches.wenote.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// WeNote keeps its purchase state in the options singleton, which Gson stores in the preferences,
// so R8 keeps its field names while class and getter names rotate. Each flag has one getter: a
// non-static ()Z whose whole body is iget-boolean of that field on its own class, then return.
private fun optionGetter(field: String) = Fingerprint(
    isStatic = false,
    returnType = "Z",
    parameters = listOf(),
    custom = { method, classDef ->
        val insns = method.implementation?.instructions?.toList()
        insns != null && insns.size == 2 &&
            insns[0].opcode == Opcode.IGET_BOOLEAN &&
            ((insns[0] as ReferenceInstruction).reference as? FieldReference)?.let {
                it.name == field && it.type == "Z" && it.definingClass == classDef.type
            } == true &&
            insns[1].opcode == Opcode.RETURN
    },
)

// premiumUser: set when any Premium product (one-time, subscriptions, combo) is owned. The central
// feature check asks it first for every feature except Cloud, so it unlocks themes, colours,
// lock, stick icons, recordings, the ad-free state and the rest.
internal val PremiumUserGetterFingerprint = optionGetter("premiumUser")

// paidUser: set when any product at all is owned. It only decides whether the paywall replaces
// the shop and whether onboarding shows the paywall.
internal val PaidUserGetterFingerprint = optionGetter("paidUser")
