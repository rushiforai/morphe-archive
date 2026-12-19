package app.cat.s_patches.patches.protonvpn.misc.upselling

import app.cat.s_patches.patches.shared.compat.AppCompatibilities
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resource.resourceId
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction

internal val upgradeDialogOnCreateFingerprint = fingerprint {
    returns("V")
    parameters("Landroid/os/Bundle;")
    custom { method, classDef ->
        classDef.type == "Lcom/protonvpn/android/ui/planupgrade/comparison_table/UpgradeDialogActivity;" &&
            method.name == "onCreate"
    }
}

internal val homeUpsellCarouselHeadlineFingerprint = fingerprint {
    returns("Ljava/lang/Object;")
    parameters("Ljava/lang/Object;", "Ljava/lang/Object;", "Ljava/lang/Object;")
    custom { method, _ ->
        val headlineId = resourceId(ResourceType.STRING, "home_upsell_carousel_headline").toInt()
        method.implementation?.instructions?.any { inst ->
            (inst as? NarrowLiteralInstruction)?.narrowLiteral == headlineId
        } == true
    }
}

@Suppress("unused")
val hideUpgradePromotionsCompatPatch = patch(
    name = "Hide upgrade promotions (5.22.38+)",
    description = "Hides upgrade comparison dialogs and home upsell carousel banners on Proton VPN 5.22.38.0+.",
) {
    compatibleWith(AppCompatibilities.PROTON_VPN, AppCompatibilities.PROTON_VPN_FDROID)

    execute {
        // 1. UpgradeDialogActivity 진입 즉시 종료
        upgradeDialogOnCreateFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """.trimIndent(),
        )

        // 2. yw7.C(Object, Object, Object) 내에서 home_upsell_carousel_headline 분기 진입 시에만 Unit 반환
        val headlineId = resourceId(ResourceType.STRING, "home_upsell_carousel_headline").toInt()
        val carouselMethod = homeUpsellCarouselHeadlineFingerprint.method
        val instructions = carouselMethod.implementation?.instructions
            ?: throw PatchException("No implementation found in $carouselMethod")

        val constIndex = instructions.indexOfFirst { inst ->
            (inst as? NarrowLiteralInstruction)?.narrowLiteral == headlineId
        }
        if (constIndex < 0) {
            throw PatchException("Could not find home_upsell_carousel_headline in $carouselMethod")
        }

        // const v3, 0x7f1302c3 직전에 안전한 로컬 레지스터(v0)로 Unit.INSTANCE 반환
        carouselMethod.addInstructions(
            constIndex,
            """
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
            """.trimIndent(),
        )
    }
}