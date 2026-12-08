package app.morphe.patches.vtmgo

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideUpsellsPatch = patch(
    name = "Hide VTM GO+ upsells & paywalled rows",
    description = "Hides the large VTM GO+ top promo banner, mid-page banners, and marketing " +
            "billboards from storefront screens (while keeping proper top spacing below the " +
            "status bar), and optionally hides paywalled catalog rows."
) {
    compatibleWith(Constants.COMPATIBILITY_VTM_GO)
    dependsOn(vtmGoSettingsPatch)

    execute {
        // StorefrontViewState.<init>(String, String, Z, Editing, HeroContent, List, TopOfScreen)
        // Parameter registers: p0=this, p1=id, p2=title, p3=isLoading, p4=editing, p5=hero, p6=swimlanes, p7=topOfScreen
        StorefrontViewStateInitFingerprint.method.addInstructions(
            0,
            """
                invoke-static {p6}, $VTMGO_EXTENSION_UI->filterSwimlanes(Ljava/util/List;)Ljava/util/List;
                move-result-object p6
            """
        )

        // Add clean top clearance to storefront_pager when TopBanner is removed so content
        // starts right below the Alles tonen / Categorieën / Zoeken top bar.
        StorefrontContainerOnViewCreatedFingerprint.method.addInstruction(
            0,
            "invoke-static {p1}, $VTMGO_EXTENSION_UI->onStorefrontContainerViewCreated(Landroid/view/View;)V"
        )
    }
}
