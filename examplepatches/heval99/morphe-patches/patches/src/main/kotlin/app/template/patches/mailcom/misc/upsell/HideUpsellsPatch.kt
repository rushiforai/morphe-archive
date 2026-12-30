package app.template.patches.mailcom.misc.upsell

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.StringComparisonType
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.template.patches.mailcom.shared.toStringFingerprint
import app.template.patches.shared.Constants.COMPATIBILITY_MAILCOM
import app.template.patches.shared.addInstructionsWithLabelsChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PCL_RESPONSE = "Lcom/unitedinternet/android/pcl/model/Response;"

/** The tag the app itself gives the server's upgrade card in the mail list. */
internal const val MAIL_UPSELL_TAG = "mailUpsell"

// Swipe2UpsellFeature.isEnabledByConfig (9.18.3): the SWIPE_2_UPSELL feature toggle. Its only
// reader is SwipeToUpsellHelper, the upgrade bottom sheet shown once the user has swiped away
// enough ads (mail list and shopping list). Every Feature has an isEnabledByConfig, so this one
// is told apart by the preference key it reads (9.21.2: the old Swipe2UpsellDebugPreferences
// helper it called is gone). Its isEnabledByOverride is a constant false. 9.23.4 renames the
// method, so it is matched by the key and its no-arg boolean shape alone (the key's only other
// reader is the void setter).
//
// IapUpsellingFeature (IAP_UPSELLING) is deliberately not touched: it is the master switch for
// every in-app purchase entry point, including the Settings "Upgrade" row
// (AccountSettingsFragment.onUpgradeClicked returns early without it) and the drawer's Premium
// item, so turning it off would break the user's own way to buy. 9.19.0 replaced that toggle with
// the per-account suspend check UpsellFeatureImpl.isIapUpsellEnabled(Account, Continuation), which
// stays untouched as well.
internal object Swipe2UpsellEnabledByConfigFingerprint : Fingerprint(
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(string("feature.swipe2upsell.enabled")),
    custom = { method, _ -> method.implementation != null },
)

// Turns one server card for the mail list into the app's message and stores it (9.23.4: t0d.I).
internal object StoreServerCardFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(PCL_RESPONSE),
    filters = listOf(string("Could not build PCL Message from response")),
)

// Makes the message of a card from the newer campaign service (9.23.4: dml.a, a coroutine). A null answer means
// "no message", which its caller already handles.
internal object CreateCampaignCardFingerprint : Fingerprint(
    returnType = "Ljava/lang/Object;",
    filters = listOf(string("Failed to create PCL message for UCL: ", StringComparisonType.STARTS_WITH)),
    custom = { method, _ -> method.parameterTypes.size == 2 },
)

internal val UpsellCardFingerprint = toStringFingerprint("UpsellPcl(corePcl=")

@Suppress("unused")
val hideUpsellsPatch = bytecodePatch(
    name = "Hide upsells",
    description = "Hides the upgrade offers in the mail list. Upgrade in Settings stays.",
) {
    compatibleWith(COMPATIBILITY_MAILCOM)

    execute {
        // 1. The sheet after swiping away ads.
        Swipe2UpsellEnabledByConfigFingerprint.method.returnEarly(false)

        // 2. The upgrade card in the mail list. Only cards the app itself names an upsell go: sync and storage
        //    notices, and every card of another or unknown kind, stay.
        StoreServerCardFingerprint.method.apply {
            addInstructionsWithLabelsChecked(
                0,
                """
                    invoke-virtual { p1 }, $PCL_RESPONSE->getTag()Ljava/lang/String;
                    move-result-object v0
                    const-string v1, "$MAIL_UPSELL_TAG"
                    invoke-virtual { v1, v0 }, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z
                    move-result v0
                    if-eqz v0, :stock
                    return-void
                """.trimIndent(),
                ExternalLabel("stock", getInstruction(0)),
            )
        }

        // 3. The same card from the newer campaign service. p1 is null when the coroutine resumes.
        val upsell = UpsellCardFingerprint.classDef
        CreateCampaignCardFingerprint.method.apply {
            val campaign = parameterTypes[0].toString()
            val card = implementation!!.instructions.filter { it.opcode == Opcode.IGET_OBJECT }
                .map { (it as ReferenceInstruction).reference as FieldReference }
                .filter { it.definingClass == campaign }.distinctBy { it.name }.singleOrNull()
                ?: throw PatchException("Hide upsells: $definingClass->$name does not read one field of $campaign")
            if (card.type !in upsell.interfaces) throw PatchException("Hide upsells: ${upsell.type} is no ${card.type}")
            addInstructionsWithLabelsChecked(
                0,
                """
                    if-eqz p1, :stock
                    iget-object v0, p1, $campaign->${card.name}:${card.type}
                    instance-of v0, v0, ${upsell.type}
                    if-eqz v0, :stock
                    const/4 v0, 0x0
                    return-object v0
                """.trimIndent(),
                ExternalLabel("stock", getInstruction(0)),
            )
        }
    }
}
