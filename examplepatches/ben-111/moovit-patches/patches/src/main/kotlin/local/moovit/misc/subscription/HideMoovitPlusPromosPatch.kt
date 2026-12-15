package local.moovit.misc.subscription

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import local.moovit.MOOVIT_COMPATIBILITY
import local.moovit.childElementsSequence
import local.moovit.getNode

private val hideMoovitPlusPromosResourcePatch = patch {
    compatibleWith(MOOVIT_COMPATIBILITY)

    execute {
        document("res/layout/drawer_fragment_menu.xml").use { document ->
            val root = document.getNode("LinearLayout")

            root.childElementsSequence()
                .filter { node ->
                    val fragmentClass = node.attributes.getNamedItem("android:name")?.nodeValue

                    fragmentClass == "com.moovit.app.plus.MoovitPlusMenuItemFragment" ||
                        fragmentClass == "com.moovit.app.plus.MoovitPlusHelpCenterMenuItemFragment"
                }
                .toList()
                .forEach(root::removeChild)
        }
    }
}

@Suppress("unused")
val hideMoovitPlusPromosPatch = patch(
    name = "Hide Moovit+ promos",
    description = "Hides Moovit+ promotional banners, drawer entries, home tab, and automatic onboarding prompts.",
    default = true,
) {
    dependsOn(hideMoovitPlusPromosResourcePatch)

    compatibleWith(MOOVIT_COMPATIBILITY)

    execute {
        BlockPaywallUserAcquisitionMethod.method.returnEarly(false)
        SubscriptionPromoCellFactoryMethod.method.returnEarly(null)
        SubscriptionPromoCellOnCreateViewMethod.method.returnEarly(null)

        DashboardContentCardPromotionMapperMethod.method.addInstructions(
            0,
            """
                sget-object v0, Lkotlin/Unit;->a:Lkotlin/Unit;
                return-object v0
            """,
        )

        BrazeInAppMessageDisplayMethod.method.addInstructions(
            0,
            """
                sget-object v0, Lcom/braze/ui/inappmessage/InAppMessageOperation;->DISCARD:Lcom/braze/ui/inappmessage/InAppMessageOperation;
                return-object v0
            """,
        )

        HomeTabMapperMethod.method.addInstructions(
            0,
            """
                iget v0, p0, Lag0;->d:I
                const/16 v1, 0x8
                if-ne v0, v1, :map_original_home_tab
                sget-object v0, Lcom/tranzmate/moovit/protocol/conf/MVHomeTab;->MOOVIT_PLUS:Lcom/tranzmate/moovit/protocol/conf/MVHomeTab;
                if-ne p1, v0, :map_original_home_tab
                const/4 v0, 0x0
                return-object v0
            """,
            ExternalLabel("map_original_home_tab", HomeTabMapperMethod.method.getInstruction(0)),
        )

        SubscriptionPromoCellUiStateMethod.method.addInstructions(
            0,
            """
                sget-object v0, Ldcf;->a:Ldcf;
                return-object v0
            """,
        )

        MoovitPlusPostOnboardingIntentMethod.method.addInstructions(
            0,
            """
                iget v0, p0, Lnc2;->a:I
                const/4 v1, 0x2
                if-ne v0, v1, :show_original_prompt_flow
                const/4 v0, 0x0
                return-object v0
            """,
            ExternalLabel("show_original_prompt_flow", MoovitPlusPostOnboardingIntentMethod.method.getInstruction(0)),
        )
    }
}
