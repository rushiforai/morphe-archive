package semicoloncolonel.mobilestream.patches.hbomax.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import semicoloncolonel.mobilestream.patches.hbomax.shared.Constants

// HBO Max shows marketing pop-ups from its Mercury inbox
// (/messaging-platform/mercury/v1/checkInbox, and the clientEvent call that
// returns the push-notification primer). Each MercuryMessageNet carries a
// campaign type, a priority, and a marketing route: the CMS page the pop-up
// opens. One mapper turns the inbox into the app's message list, and it skips
// any message whose marketing route is null.
//
// The patch hooks that mapper right after it reads the route. When
// HboUpsellMessageFilter says the campaign type or route path names a plan or
// add-on sale, the route is set to null, so the message is never queued.
// Messages about billing, price changes, consent, the account, or
// notifications always pass. The campaign names come from the server and
// could not be observed, because the test account received no upsell
// messages, so the filter matches words rather than exact names.
//
// Left alone: the Play button's upsell for content the plan does not include
// (ContentAction.upsell), the CMS rows on the home page, the Subscription page
// in Settings, and the beam/paywall and beam/marketing purchase flows.
// Entitlements are decided by the server and do not change.

private const val MERCURY_MESSAGE = "Lbeam/marketing/messaging/data/network/models/MercuryMessageNet;"
private const val MARKETING_ROUTE = "Lbeam/marketing/data/network/models/MarketingRouteNet;"
private const val FILTER = "Lsemicoloncolonel/mobilestream/extension/hbomax/misc/HboUpsellMessageFilter;"

private fun Method.marketingRouteCallIndex(): Int =
    implementation?.instructions?.indexOfFirst { instruction ->
        instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            ((instruction as ReferenceInstruction).reference as? MethodReference)?.let {
                it.definingClass == MERCURY_MESSAGE && it.name == "getMarketingRoute"
            } == true
    } ?: -1

internal object MercuryInboxMapperFingerprint : Fingerprint(
    custom = { method, classDef ->
        classDef.type != MERCURY_MESSAGE && method.marketingRouteCallIndex() >= 0
    },
)

@Suppress("unused")
val hideUpsellMessagesPatch = bytecodePatch(
    name = "Hide upsell messages (experimental)",
    description = "Hides the HBO Max pop-up messages that advertise a plan upgrade or an add-on. " +
        "Experimental and not yet confirmed on a device.",
) {
    category("Interface")
    compatibleWith(Constants.PHONE_COMPATIBILITY, Constants.STREAM_PHONE_COMPATIBILITY)

    extendWith("extensions/extension.mpe")

    execute {
        val method = MercuryInboxMapperFingerprint.method
        val callIndex = method.marketingRouteCallIndex()
        val call = method.getInstruction<Instruction35c>(callIndex)
        val messageRegister = call.registerC

        val moveResult = method.getInstruction(callIndex + 1)
        if (moveResult.opcode != Opcode.MOVE_RESULT_OBJECT) {
            throw PatchException("Mercury mapper: no move-result after getMarketingRoute")
        }
        val routeRegister = (moveResult as OneRegisterInstruction).registerA

        // Scratch registers: the first two arguments of the message entity's
        // constructor (id and campaign type), which takes the route as its
        // last argument. Both are written before they are read on the keep
        // path and on the skip path, so they are free at the hook. In
        // 22.1.0.340 the constructor is invoked on v7 .. v12: these are v8
        // and v9, and the route is v12.
        val constructorRegisters = method.implementation!!.instructions.drop(callIndex + 2).firstNotNullOfOrNull { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            if (reference?.name != "<init>" || reference.parameterTypes.lastOrNull()?.toString() != MARKETING_ROUTE) {
                null
            } else when (instruction) {
                is Instruction3rc -> (instruction.startRegister until instruction.startRegister + instruction.registerCount).toList()
                is Instruction35c -> listOf(instruction.registerC, instruction.registerD, instruction.registerE, instruction.registerF, instruction.registerG)
                    .take(instruction.registerCount)
                else -> null
            }
        } ?: throw PatchException("Mercury mapper: message entity constructor not found")
        // The first register is the new instance itself, so it is skipped.
        val scratch = constructorRegisters.drop(1).filter { it != routeRegister && it != messageRegister }.take(2)
        if (scratch.size < 2 || (scratch + routeRegister + messageRegister).any { it > 15 }) {
            throw PatchException("Mercury mapper: no usable scratch registers in $constructorRegisters")
        }
        val (a, b) = scratch
        val next = method.getInstruction(callIndex + 2)

        method.addInstructionsWithLabels(
            callIndex + 2,
            """
                if-eqz v$routeRegister, :mpp_keep
                invoke-virtual { v$messageRegister }, $MERCURY_MESSAGE->getCampaignType()Ljava/lang/String;
                move-result-object v$a
                invoke-virtual { v$routeRegister }, $MARKETING_ROUTE->getPath()Ljava/lang/String;
                move-result-object v$b
                invoke-static { v$a, v$b }, $FILTER->shouldHide(Ljava/lang/String;Ljava/lang/String;)Z
                move-result v$a
                if-eqz v$a, :mpp_keep
                const/4 v$routeRegister, 0x0
            """.trimIndent(),
            ExternalLabel("mpp_keep", next),
        )
    }
}
