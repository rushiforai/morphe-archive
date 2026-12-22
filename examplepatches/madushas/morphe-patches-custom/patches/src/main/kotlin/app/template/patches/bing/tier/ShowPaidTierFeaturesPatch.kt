package app.template.patches.bing.tier

import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.template.patches.shared.Constants.BING_COMPATIBILITY
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private val BING_TIER_FIELDS = mapOf(
    "Pro" to "Pro",
    "M365Personal" to "M365Personal",
    "M365Premium" to "M365Premium",
)

/** Changes only the local account-tier mapping; server entitlements and quotas are untouched. */
@Suppress("unused")
val bingShowPaidTierFeaturesPatch = patch(
    name = "Show paid-tier features (UI only)",
    description = "Changes the local account tier used by Bing's user-settings mapper and " +
        "client feature gates. Choose Copilot Pro, Microsoft 365 Personal or Microsoft 365 " +
        "Premium. This does not create a subscription and does not bypass server-side " +
        "entitlements, generation limits or quotas. Off by default.",
    default = false,
) {
    compatibleWith(BING_COMPATIBILITY)

    val tier by stringOption(
        key = "accountTier",
        title = "Displayed account tier",
        description = "Local UI tier only; the server can still reject paid features.",
        default = "Pro",
        values = mapOf(
            "Copilot Pro" to "Pro",
            "Microsoft 365 Personal" to "M365Personal",
            "Microsoft 365 Premium" to "M365Premium",
        ),
        required = true,
    ) { it in BING_TIER_FIELDS }

    execute {
        val tierField = resolveBingTier(tier)
        val method = userSettingsSuccessMapper.method
        val readIndex = findBingTierRead(method)
        val read = method.getInstruction<OneRegisterInstruction>(readIndex)
        method.replaceInstruction(
            readIndex,
            "sget-object v${read.registerA}, $tierField",
        )
    }
}

internal fun resolveBingTier(tier: String?): String {
    val enumName = BING_TIER_FIELDS[tier]
        ?: throw PatchException("Show paid-tier features: unsupported account tier '$tier'")
    return "$ACCOUNT_TIER->$enumName:$ACCOUNT_TIER"
}

internal fun findBingTierRead(method: Method): Int {
    val instructions = method.implementation?.instructions?.toList() ?: emptyList()
    val matches = instructions.mapIndexedNotNull { index, instruction ->
        if (instruction.opcode != Opcode.IGET_OBJECT) return@mapIndexedNotNull null
        val field = (instruction as? ReferenceInstruction)?.reference as? FieldReference
        if (field?.definingClass == USER_RESPONSE && field.name == "p" && field.type == ACCOUNT_TIER) {
            index
        } else {
            null
        }
    }
    return matches.singleOrNull()
        ?: throw PatchException(
            "Show paid-tier features: expected one UserResponse.accountTier read, found ${matches.size}",
        )
}
