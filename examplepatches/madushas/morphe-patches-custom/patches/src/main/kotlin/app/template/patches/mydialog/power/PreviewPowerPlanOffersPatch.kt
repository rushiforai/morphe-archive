package app.template.patches.mydialog.power

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.mydialog.isRebuiltNative
import app.template.patches.shared.Constants.MYDIALOG_COMPATIBILITY
import app.template.patches.shared.indexOfFirstInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal const val POWER_PLAN_REQUEST_FALSE = "\"powerPlanUser\":false"
internal const val POWER_PLAN_REQUEST_TRUE = "\"powerPlanUser\":true"

internal fun powerPlanPreviewSmali(): String = """
    const-string v2, "\"powerPlanUser\":false"
    const-string v3, "\"powerPlanUser\":true"
    invoke-virtual {v6, v2, v3}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;
    move-result-object v6
""".trimIndent()

/**
 * Quick Add-on includes a `powerPlanUser` boolean in its JSON request. It is
 * normally true only for postpaid mobile connections whose Power Plan sharing
 * configuration has members. This opt-in preview changes that request flag to
 * true so the returned catalogue can be browsed.
 *
 * This does not change the account's sharing configuration and does not imply
 * eligibility. The server remains authoritative for activation and redemption.
 *
 * 18.7.x bridge (`a/ID0.b`): v6 contains the isolated JSON body immediately
 * before RequestBody.create. v2/v3 are dead there; v5 (media type), v0/v1
 * (builder/method), and p0-p2 remain untouched. No register-count bump is
 * needed, and the insertion point is not a branch label.
 */
@Suppress("unused")
val myDialogPreviewPowerPlanOffersPatch = bytecodePatch(
    name = "Preview Power Plan offers",
    description = "Requests the Power Plan catalogue in Quick Add-on for browsing. " +
        "Does not unlock eligibility, activation, or redemption. Experimental; 18.7.x only.",
    default = false,
) {
    category("Utility")
    compatibleWith(MYDIALOG_COMPATIBILITY)

    execute {
        if (!isRebuiltNative()) {
            throw PatchException("Preview Power Plan offers supports MyDialog 18.7.x only")
        }

        val requestBuilder = mutableClassDefBy("La/ID0;").methods.first {
            it.name == "b" && it.parameterTypes == listOf(
                "Landroid/content/Context;",
                "Lcom/facebook/react/bridge/ReadableMap;",
                "Ljava/lang/String;",
            )
        }
        val createBody = requestBuilder.indexOfFirstInstruction {
            (this as? ReferenceInstruction)?.reference.let { it as? MethodReference }
                ?.let { ref ->
                    ref.definingClass == "Lokhttp3/RequestBody;" &&
                        ref.name == "create" &&
                        ref.parameterTypes == listOf("Lokhttp3/MediaType;", "Ljava/lang/String;") &&
                        ref.returnType == "Lokhttp3/RequestBody;"
                } == true
        }
        if (createBody < 0) {
            throw PatchException("MyDialog 18.7.x: JSON RequestBody.create anchor not found")
        }

        requestBuilder.addInstructions(createBody, powerPlanPreviewSmali())
    }
}
