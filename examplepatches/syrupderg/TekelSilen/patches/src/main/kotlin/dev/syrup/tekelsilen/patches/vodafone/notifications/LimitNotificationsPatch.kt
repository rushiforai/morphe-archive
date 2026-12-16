package dev.syrup.tekelsilen.patches.vodafone.notifications

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.FILTERS
import dev.syrup.tekelsilen.patches.vodafone.shared.addFirstIfOn
import dev.syrup.tekelsilen.patches.vodafone.shared.addInstructionsBeforeReturnObject
import dev.syrup.tekelsilen.patches.vodafone.shared.disable
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch

private const val PUSH = "Lcom/netmera/NetmeraPushObject;"

private const val TAB = "Lcom/vodafone/selfservis/feature/squad/care/model/notification/NotificationTab;"

/**
 * Turns the categories into the tabs of the "Bildirimlerim" page. There are two copies of this code,
 * for opening the page and for returning to it. One of them is in a class that kept its package.
 */
internal open class NotificationTabsFingerprint(inVodafonePackage: Boolean) : Fingerprint(
    name = "onSuccess",
    returnType = "V",
    parameters = listOf("Ljava/util/List;"),
    strings = listOf("categoryPreferenceList"),
    custom = { method, classDef ->
        classDef.type.startsWith("Lcom/vodafone/") == inVodafonePackage &&
            method.implementation!!.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? TypeReference)?.type == TAB
            }
    },
)

internal object OpenNotificationTabsFingerprint : NotificationTabsFingerprint(inVodafonePackage = true)

internal object ResumeNotificationTabsFingerprint : NotificationTabsFingerprint(inVodafonePackage = false)

@Suppress("unused")
val limitNotificationsPatch =
    bytecodePatch(
        name = "Only tariff notifications",
        description = "Only keeps notifications of the \"Tarife ve paketler\" category, both on the phone and on the " +
            "notifications page of the app. Reminders and information in other categories are hidden too.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("tariff_notifications")

            methodOf("Lcom/netmera/NMNotificationHelper;", "notifyNotification").addInstructions(
                0,
                """
                    invoke-static { p1 }, $FILTERS->isTariffNotification($PUSH)Z
                    move-result v0
                    if-nez v0, :show
                    return-void
                    :show
                    nop
                """,
            )

            // Messages sent around Vodafone's push service have no category at all.
            methodOf("Lcom/google/firebase/messaging/DisplayNotification;", "showNotification").disable("tariff_notifications")

            methodOf("Lcom/netmera/NetmeraInbox;", "pushObjects").addInstructionsBeforeReturnObject { result ->
                """
                    invoke-static { $result }, $FILTERS->tariffNotifications(Ljava/util/List;)Ljava/util/List;
                    move-result-object $result
                """
            }

            listOf(OpenNotificationTabsFingerprint, ResumeNotificationTabsFingerprint).forEach {
                it.method.addInstructions(
                    0,
                    """
                        invoke-static/range { p1 .. p1 }, $FILTERS->tariffCategory(Ljava/util/List;)Ljava/util/List;
                        move-result-object p1
                    """,
                )
            }

            // The number of unread notifications in the account menu.
            methodOf("Lcom/netmera/data/NMInboxStatusCountFilter;", "getCategoryList").addFirstIfOn(
                "tariff_notifications",
                """
                    invoke-static { }, $FILTERS->tariffCategoryIds()[Ljava/lang/Integer;
                    move-result-object v0
                    return-object v0
                """,
            )
        }
    }
