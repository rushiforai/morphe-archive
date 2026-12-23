package app.template.patches.wps

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.Constants.COMPATIBILITY_WPS_OFFICE
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private const val USER_PROMOTION_DATA =
    "Lcn/wps/moffice/main/local/home/me/feature/UserPromotionData;"

private object WpsMePromotionVisibilityFingerprint : Fingerprint(
    definingClass = USER_PROMOTION_DATA,
    name = "a",
    returnType = "Z",
    parameters = emptyList(),
)

private object WpsMeVipCardVisibilityFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/local/home/me/feature/UserVipFeatureData;",
    name = "b",
    returnType = "Z",
    parameters = emptyList(),
)

private object WpsAccountPanelPromoBannerFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/local/home/accountpanel/AccountPanel;",
    name = "i",
    returnType = "V",
    parameters = listOf("Lcn/wps/moffice/main/local/home/accountpanel/company/BannerInfo;"),
)

private val suppressServerAdsOption = booleanOption(
    key = "suppressServerAds",
    default = false,
    title = "Block ads",
    description = "Blocks WPS ads. Does not change membership or sign-in.",
)

private val hideUpgradeTipsOption = booleanOption(
    key = "hideUpgradeTipsBar",
    default = false,
    title = "Hide storage and export prompts",
    description = "Hides storage and export upgrade prompts. Premium checks and other editor tips stay unchanged.",
)

private val hideMeCampaignsOption = booleanOption(
    key = "hideMeCampaigns",
    default = false,
    title = "Hide Me-tab campaigns",
    description = "Hides campaign cards on the Me tab. The membership card and other Me-tab features stay visible."
)

private val hideProUpgradeCardsOption = booleanOption(
    key = "hideProUpgradeCards",
    default = false,
    title = "Hide Pro+ promotions",
    description = "Hides the Pro+ card on the Me page and the promo banner in the account drawer. Other account details stay visible.",
)

@Suppress("unused")
val wpsPromoClutterPatch = bytecodePatch(
    name = "Reduce WPS ad and promo clutter",
    description = "Optional controls to block ads and hide upgrade promotions in WPS Office 26.12.1. Sign-in and premium access remain separate.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_WPS_OFFICE)

    val suppressServerAds by suppressServerAdsOption()
    val hideUpgradeTipsBar by hideUpgradeTipsOption()
    val hideMeCampaigns by hideMeCampaignsOption()
    val hideProUpgradeCards by hideProUpgradeCardsOption()

    execute {
        check(
            packageMetadata.packageName == "cn.wps.moffice_eng" &&
                packageMetadata.versionName == "26.12.1" &&
                packageMetadata.versionCode == "1661",
        ) {
            "WPS promo-clutter patch supports only cn.wps.moffice_eng 26.12.1 (1661); " +
                "found ${packageMetadata.packageName} ${packageMetadata.versionName} (${packageMetadata.versionCode})"
        }

        // Resolve every selected anchor before editing any method. Replacements
        // are body-only and deterministic, so a second application is a no-op
        // at the intended-method level rather than a second injected hook.
        val adPrivilegeMethod = if (suppressServerAds == true) {
            WpsAdPrivilegeFingerprint.methodOrNull
                ?: throw PatchException("WPS promo-clutter: MofficeDelegateImpl.isAdPrivilege()Z not found")
        } else null
        val remoteAdGateMethod = if (suppressServerAds == true) {
            WpsAdOnlineGateFingerprint.methodOrNull
                ?: throw PatchException("WPS promo-clutter: ADUtil.l()Z not found")
        } else null
        val upgradeTipsMethod = if (hideUpgradeTipsBar == true) {
            WpsUpgradeTipsBarFingerprint.methodOrNull
                ?: throw PatchException("WPS promo-clutter: UpgradeOrExpandTipsBarProcessor.e(...)V not found")
        } else null
        val meCampaignVisibilityMethod = if (hideMeCampaigns == true) {
            WpsMePromotionVisibilityFingerprint.methodOrNull
                ?: throw PatchException("WPS promo-clutter: UserPromotionData.a()Z not found")
        } else null
        val meVipCardVisibilityMethod = if (hideProUpgradeCards == true) {
            WpsMeVipCardVisibilityFingerprint.methodOrNull
                ?: throw PatchException("WPS promo-clutter: UserVipFeatureData.b()Z not found")
        } else null
        val accountPanelPromoBannerMethod = if (hideProUpgradeCards == true) {
            WpsAccountPanelPromoBannerFingerprint.methodOrNull
                ?: throw PatchException("WPS promo-clutter: AccountPanel.i(BannerInfo)V not found")
        } else null


        adPrivilegeMethod?.let { method ->
            replaceMethodBody(
                WpsAdPrivilegeFingerprint.classDef,
                method,
                registers = 1,
                body = """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
        remoteAdGateMethod?.let { method ->
            replaceMethodBody(
                WpsAdOnlineGateFingerprint.classDef,
                method,
                registers = 1,
                body = """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
        upgradeTipsMethod?.let { method ->
            replaceMethodBody(
                WpsUpgradeTipsBarFingerprint.classDef,
                method,
                registers = 3,
                body = """
                    const/4 v0, 0x0
                    invoke-interface {p2, v0}, Lcn/wps/moffice/common/tooltip/CheckShowCallback;->onResult(Z)V
                    return-void
                """,
            )
        }
        meCampaignVisibilityMethod?.let { method ->
            // This visibility bit is read by both the dedicated renderer and
            // its click lambda (verified as the only two DEX callsites). The
            // renderer then invokes the stock ViewEtKt helper with false, which
            // sets only this campaign container to GONE and returns before
            // binding its TianCe config. The account/member feature flow is not
            // modified because it carries other Me-page data as well.
            replaceMethodBody(
                WpsMePromotionVisibilityFingerprint.classDef,
                method,
                registers = 1,
                body = """
                    const/4 v0, 0x0
                    return v0
                """,
            )
        }
        meVipCardVisibilityMethod?.let { method ->
            // The Me-page renderer uses this boolean as its dedicated card
            // container visibility signal. Returning false follows the stock
            // GONE path while leaving the rest of the profile feature stream alone.
            replaceMethodBody(
                WpsMeVipCardVisibilityFingerprint.classDef,
                method,
                registers = 1,
                body = """
                    const/4 v0, 0x0
                    return v0
                """,
            )
        }
        accountPanelPromoBannerMethod?.let { method ->
            // The visible Pro+ tile is the remote BannerInfo image in
            // account_panel_group_banner (field W), not ll_card_root. The stock
            // callback makes W visible and loads the image into iv_banner (X).
            // Replace that callback so it cannot reveal the banner; leave the
            // separate AccountPanelCardBean member card and drawer rows alone.
            replaceMethodBody(
                WpsAccountPanelPromoBannerFingerprint.classDef,
                method,
                registers = 3,
                body = """
                    iget-object v0, p0, Lcn/wps/moffice/main/local/home/accountpanel/AccountPanel;->W:Landroid/view/View;
                    if-eqz v0, :account_panel_promo_banner_hidden
                    const/16 v1, 0x8
                    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V
                    :account_panel_promo_banner_hidden
                    return-void
                """,
            )
        }


    }
}

private fun replaceMethodBody(
    owner: MutableClass,
    method: MutableMethod,
    registers: Int,
    body: String,
) {
    val parameterRegisters = method.parameterTypes.size + if ((method.accessFlags and 0x8) == 0) 1 else 0
    if (registers < parameterRegisters) {
        throw PatchException(
            "WPS promo-clutter: register count $registers is below $parameterRegisters " +
                "parameter registers for ${method.definingClass}->${method.name}",
        )
    }

    val replacement = ImmutableMethod(
        method.definingClass,
        method.name,
        method.parameters,
        method.returnType,
        method.accessFlags,
        method.annotations,
        method.hiddenApiRestrictions,
        MutableMethodImplementation(registers),
    ).toMutable()
    replacement.addInstructions(0, body.trimIndent())
    if (!owner.methods.remove(method)) {
        throw PatchException("WPS promo-clutter: could not replace ${method.definingClass}->${method.name}")
    }
    if (!owner.methods.add(replacement)) {
        throw PatchException("WPS promo-clutter: could not install ${method.definingClass}->${method.name}")
    }
}
