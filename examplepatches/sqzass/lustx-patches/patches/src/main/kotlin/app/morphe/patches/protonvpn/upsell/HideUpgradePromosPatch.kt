/*
 * Copyright 2026 sqzass.
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 *
 * Row hiding ported from hxreborn/morphe-patches
 * (protonvpn/misc/upselling/HideUpgradePromotionsPatch.kt).
 */

package app.morphe.patches.protonvpn.upsell

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import app.morphe.patches.protonvpn.shared.PROTON_VPN
import app.morphe.patches.protonvpn.shared.PROTON_VPN_FOSS
import com.android.tools.smali.dexlib2.AccessFlags

private const val UPGRADE_DIALOG_V2 =
    "Lcom/protonvpn/android/ui/planupgrade/comparison_table/UpgradeDialogActivityV2;"

private const val CONGRATS_PLAN =
    "Lcom/protonvpn/android/ui/planupgrade/CongratsPlanActivity;"

private const val PROMO_OFFER =
    "Lcom/protonvpn/android/promooffers/ui/PromoOfferActivity;"

private val KILL_ON_CREATE = """
    invoke-virtual {p0}, Landroid/app/Activity;->finish()V
    return-void
""".trimIndent()

@Suppress("unused")
val hideUpgradePromotionsPatch = patch(
    name = "Hide Upgrade Promotions",
    description = "Kills the upgrade dialog, plan congrats screen, and promo offer activity on launch, and hides Plus-locked settings rows.",
) {
    compatibleWith(PROTON_VPN, PROTON_VPN_FOSS)

    execute {
        var killed = 0

        listOf(UPGRADE_DIALOG_V2, CONGRATS_PLAN, PROMO_OFFER).forEach { classType ->
            val clazz = mutableClassDefBy(classType)

            val onCreate = clazz.methods.singleOrNull { m ->
                m.name == "onCreate" &&
                    m.returnType == "V" &&
                    m.parameterTypes == listOf("Landroid/os/Bundle;")
            } ?: throw PatchException(
                "ProtonVPN: $classType->onCreate(Landroid/os/Bundle;)V not found (version drift?)",
            )

            onCreate.addInstructions(0, KILL_ON_CREATE)
            killed++
        }

        println("[protonvpn] upsell: killed $killed upgrade activities")

        val plusBadgeId = resourceId(ResourceType.DRAWABLE, "vpn_plus_badge")

        settingRowWithIconFingerprint().method.apply {
            addInstructions(
                0,
                """
                    if-eqz p4, :shown
                    invoke-virtual/range { p4 .. p4 }, Ljava/lang/Integer;->intValue()I
                    move-result v0
                    const v1, $plusBadgeId
                    if-ne v0, v1, :shown
                    return-void
                    :shown
                    nop
                """,
            )
        }
        println("[protonvpn] upsell: hiding plus-badge settings rows")

        hideRestrictedSettingsItems()
    }
}

private fun hideRestrictedSettingsItems() {
    val settingsValueItem = SettingsValueItemFingerprint.matchOrNull()
    if (settingsValueItem == null) {
        println("[protonvpn] upsell: skipped hiding restricted settings rows (no settings value item)")
        return
    }
    val settingViewState = settingsValueItem.originalMethod.parameterTypes.first().toString()
    val settingViewStateClass = mutableClassDefBy(settingViewState)
    val isRestrictedGetter = settingViewStateClass.methods.singleOrNull {
        it.returnType == "Z" && it.parameterTypes.isEmpty() && !AccessFlags.STATIC.isSet(it.accessFlags)
    }
    val readIsRestricted = if (isRestrictedGetter != null) {
        """
            invoke-virtual/range { p0 .. p0 }, $settingViewState->${isRestrictedGetter.name}()Z
            move-result v0
        """
    } else {
        val field = settingViewStateClass.instanceFields.single { it.type == "Z" }
        """
            move-object/from16 v0, p0
            iget-boolean v0, v0, $settingViewState->${field.name}:Z
        """
    }
    settingsValueItem.method.apply {
        addInstructions(
            0,
            """
                $readIsRestricted
                if-eqz v0, :shown
                return-void
                :shown
                nop
            """,
        )
    }
    println("[protonvpn] upsell: hiding restricted settings rows")
}
