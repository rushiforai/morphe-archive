package app.template.patches.ccleaner.ads

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

internal const val TOOLS_PROMO_SECTION = "Lcom/avast/android/cleaner/tools/model/section/ToolsXPromoSection;"

internal const val TOOLBAR_STATE = "Lcom/avast/android/cleaner/dashboard/view/DashboardToolbarUiState;"

// BaseAdService.areAdsAllowed() is the app's own ad switch: it asks the premium boolean first and
// otherwise the remote advertising setting. Method names are obfuscated glyphs, so the anchor is
// the stable log string plus the no-arg boolean call on the PremiumService interface.
internal object AdsAllowedFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    strings = listOf(".areAdsAllowed() - result: false"),
    custom = { method, classDef ->
        classDef.type == "Lcom/avast/android/cleaner/advertisement/BaseAdService;" &&
            method.implementation != null &&
            method.implementation!!.instructions.any { insn ->
                val ref = (insn as? ReferenceInstruction)?.reference as? MethodReference
                ref?.definingClass ==
                    "Lcom/avast/android/cleaner/subscription/premiumService/PremiumService;" &&
                    ref.returnType == "Z" &&
                    ref.parameterTypes.isEmpty()
            }
    },
)

// Builds the sections of the Tools tab. The only code that creates the section with the maker's other apps.
internal object ToolsSectionsFingerprint : Fingerprint(
    name = "invokeSuspend",
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/avast/android/cleaner/tools/ToolsViewModel\$") &&
            method.implementation?.instructions?.any {
                it.opcode == Opcode.NEW_INSTANCE &&
                    ((it as ReferenceInstruction).reference as TypeReference).type == TOOLS_PROMO_SECTION
            } == true
    },
)

// Tells the home toolbar which of its two buttons to show: upgrade (no licence) and upsell (a licence, but not the top one).
internal object ToolbarButtonsFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(
        string("premiumUpsellEnabled"),
        methodCall(definingClass = TOOLBAR_STATE, name = "<init>", parameters = listOf("Z", "Z")),
    ),
)
