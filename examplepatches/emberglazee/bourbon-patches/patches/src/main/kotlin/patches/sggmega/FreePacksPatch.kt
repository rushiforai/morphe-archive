package patches.sggmega

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import patches.common.AnchorState
import patches.common.PatchPass
import patches.common.fieldRef
import patches.common.isConst4
import patches.common.methodRef
import patches.common.planPatchPass

/*
 * Coins and tokens are stored in the ca save-state class (`d(i)` reads, `h(i, value)` writes; index 0
 * is "c" coins, index 1 is "t" tokens). The store dialogs call the global billing callback cb.h(String)
 * (e00.h) with product ids built by ca.e(currency, pack):
 *
 *   com.sgg.mega.c.0..3 -> 300 / 1,000 / 2,500 / 5,500 coins
 *   com.sgg.mega.t.0..3 -> 100 / 250 / 500 / 1,500 tokens
 *
 * Stock cb.h drives cw0.b -> Leb.d (Play Billing launch); the async result lands in cb.c(code, product)
 * which on code 0 credits ca.e[currency][pack], sets `hadIAP` and calls the current screen's
 * fv0.c(0) success callback.
 *
 * Replacing cb.h with a direct cb.c(0, mw0{b=productId}) keeps the genuine success path (credit,
 * analytics, hadIAP flag, success dialog and balance refresh) while skipping Play Billing entirely.
 * Every pack button becomes a repeatable instant grant; no billing window opens and the re-signed
 * APK does not need a Play account.
 *
 * Re-patch safety: the exact six-instruction post-patch body is recognized and skipped with a log
 * line, so re-running the bundle on an already patched APK does not replace it again.
 */
private const val PATCH_NAME = "Free coin & token packs (I Love Crosswords)"
private const val BILLING_CALLBACK = "Lcb;"

private fun isFreePacksBody(purchase: MutableMethod): Boolean {
    val insns = purchase.instructions
    if (insns.size != 6) return false

    val newInstance = insns[0]
    val createdType = (newInstance as? ReferenceInstruction)?.reference as? TypeReference
    if (newInstance.opcode != Opcode.NEW_INSTANCE || createdType?.type != "Lmw0;") return false

    val initRef = insns[1].methodRef()
    if (insns[1].opcode != Opcode.INVOKE_DIRECT || initRef == null ||
        initRef.definingClass != "Ljava/lang/Object;" || initRef.name != "<init>" ||
        initRef.parameterTypes.isNotEmpty() || initRef.returnType != "V"
    ) {
        return false
    }

    val putRef = insns[2].fieldRef()
    if (insns[2].opcode != Opcode.IPUT_OBJECT || putRef == null ||
        putRef.definingClass != "Lmw0;" || putRef.name != "b" ||
        putRef.type != "Ljava/lang/String;"
    ) {
        return false
    }

    if (!isConst4(insns[3], 0, register = 1)) return false

    val creditRef = insns[4].methodRef()
    if (insns[4].opcode != Opcode.INVOKE_VIRTUAL || creditRef == null ||
        creditRef.definingClass != "Lcb;" || creditRef.name != "c" ||
        creditRef.parameterTypes != listOf("I", "Lmw0;") || creditRef.returnType != "V"
    ) {
        return false
    }

    return insns[5].opcode == Opcode.RETURN_VOID
}

private fun isStockBillingBody(purchase: MutableMethod): Boolean =
    purchase.instructions.any { it.methodRef()?.definingClass == "Lcw0;" }

@Suppress("unused")
val xwordsFreePacksPatch = patch(
    name = PATCH_NAME,
    description = "Credits coin and token packs instantly without Play Billing.",
) {
    compatibleWith(COMPATIBILITY_XWORDS)

    execute {
        val callback = mutableClassDefBy(BILLING_CALLBACK)
        val purchase = callback.methods.firstOrNull {
            it.name == "h" && it.returnType == "V" && it.parameterTypes == listOf("Ljava/lang/String;")
        } ?: error("I Love Crosswords: billing entry cb.h(String) not found")

        val state = when {
            isFreePacksBody(purchase) -> AnchorState.ALREADY_PATCHED
            isStockBillingBody(purchase) -> AnchorState.STOCK
            else -> AnchorState.UNRECOGNIZED
        }
        if (planPatchPass(PATCH_NAME, mapOf("cb.h(String)" to state)) == PatchPass.ALREADY_APPLIED) {
            return@execute
        }
        check(state == AnchorState.STOCK)

        val oldCount = purchase.instructions.size
        purchase.removeInstructions(0, oldCount)
        purchase.addInstructions(
            0,
            """
                new-instance v0, Lmw0;
                invoke-direct {v0}, Ljava/lang/Object;-><init>()V
                iput-object p1, v0, Lmw0;->b:Ljava/lang/String;
                const/4 v1, 0x0
                invoke-virtual {p0, v1, v0}, Lcb;->c(ILmw0;)V
                return-void
            """.trimIndent(),
        )
    }
}
