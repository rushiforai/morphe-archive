package semicoloncolonel.mobilestream.patches.scmp.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import semicoloncolonel.mobilestream.patches.scmp.shared.Constants

// SCMP 7.2.9 and 7.2.10.
//
//  - Onboarding: checkShowPageCondition picks each page of the first-run
//    walkthrough. Asked for the free-trial page ("Next, unlock 7 days free
//    access", and its "Are you sure? This is a limited-time offer" dialog),
//    it now goes on to the next page, as it does for a subscriber.
//  - Articles: the SUBSCRIBE button in the toolbar is not built. Litho skips
//    a missing child, so the other toolbar buttons keep their places.
//  - SCMP Plus: the "Try for free" bar pinned above the tab bar is not added.
//  - Articles: the subscribe card at the end of a locked article, such as
//    "Black Friday Sale Now Live" with SUBSCRIBE and "Already a subscriber?
//    Sign in or Restore Purchase", is not drawn. The article list draws each
//    node through one dispatcher; asked for the subscribe card's model, it now
//    falls through to the empty row it draws for an unknown node. The article
//    text is not changed: a locked article still ends where the server ends it.
//
// The card's builder is also used by the subscription page in the menu and
// the SCMP Plus intro, which call it directly and still show it. Sign-in is
// unchanged.

private const val ONBOARDING = "Lcom/scmp/scmpapp/onboarding/view/activity/OnboardingActivity;"

internal object CheckShowPageConditionFingerprint : Fingerprint(
    definingClass = ONBOARDING,
    name = "checkShowPageCondition",
    returnType = "V",
)

internal object SubscribeButtonFingerprint : Fingerprint(
    definingClass = "Lcom/scmp/scmpapp/article/view/lithography/ArticleToolBarSpec;",
    name = "getSubscribeButton",
    returnType = "Lcom/facebook/litho/Component\$Builder;",
)

private const val IAP_NODE = "Lcom/scmp/scmpapp/view/lithography/component/InAppPurchaseNode;"
private const val THREE_MONTHS_WALL = "Lcom/scmp/scmpapp/view/lithography/component/ThreeMonthsPaywall;"

private fun Method.calls(definingClass: String, name: String) = implementation?.instructions?.any {
    ((it as? ReferenceInstruction)?.reference as? MethodReference)?.let { reference ->
        reference.definingClass == definingClass && reference.name == name
    } == true
} == true

// Builds the subscribe card: ThreeMonthsPaywall for the three-month offer,
// InAppPurchaseNode for every other one. Its second parameter is the card's
// model, and its class also holds the article node dispatcher.
internal object SubscribeCardBuilderFingerprint : Fingerprint(
    returnType = "Lcom/facebook/litho/Component\$Builder;",
    custom = { method, _ -> method.calls(IAP_NODE, "create") && method.calls(THREE_MONTHS_WALL, "create") },
)

internal object PlusTrialBarFingerprint : Fingerprint(
    definingClass = "Lcom/scmp/scmpapp/home/view/activity/HomeActivity;",
    name = "addPlusTrailBarView",
    returnType = "V",
)

@Suppress("unused")
val hideSubscriptionPromptsPatch = bytecodePatch(
    name = "Hide subscription prompts",
    description = "Removes the free-trial page from the first-run walkthrough, the Subscribe button and " +
        "the subscribe card in articles, and the free-trial bar on SCMP Plus.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        CheckShowPageConditionFingerprint.method.apply {
            val page = parameterTypes.first().toString()
            addInstructions(
                0,
                """
                    sget-object v0, $page->FreeTrail:$page
                    if-ne p1, v0, :msp_keep
                    sget-object p1, $page->ChooseNews:$page
                    :msp_keep
                    nop
                """,
            )
        }

        SubscribeButtonFingerprint.method.addInstructions(0, "const/4 v0, 0x0\nreturn-object v0")

        PlusTrialBarFingerprint.method.apply {
            val index = implementation!!.instructions.indexOfFirst { instruction ->
                instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                    ((instruction as ReferenceInstruction).reference as MethodReference).let {
                        it.definingClass == "Landroid/view/ViewGroup;" && it.name == "addView"
                    }
            }
            if (index < 0) throw PatchException("SCMP Plus free-trial bar: addView not found")
            removeInstruction(index)
        }

        val cardBuilder = SubscribeCardBuilderFingerprint.method
        val cardModel = cardBuilder.parameterTypes[1].toString()
        var dispatchers = 0
        mutableClassDefBy(cardBuilder.definingClass).methods.forEach { method ->
            if (method.returnType != "Lcom/facebook/litho/Component\$Builder;") return@forEach
            val instructions = method.implementation?.instructions?.toList() ?: return@forEach
            instructions.forEachIndexed { index, instruction ->
                if (instruction.opcode != Opcode.INSTANCE_OF) return@forEachIndexed
                if (((instruction as ReferenceInstruction).reference as TypeReference).type != cardModel) return@forEachIndexed
                val register = (instruction as OneRegisterInstruction).registerA
                method.replaceInstruction(index, "const/4 v$register, 0x0")
                dispatchers++
            }
        }
        if (dispatchers == 0) throw PatchException("SCMP article subscribe card: node dispatcher not found")
    }
}
