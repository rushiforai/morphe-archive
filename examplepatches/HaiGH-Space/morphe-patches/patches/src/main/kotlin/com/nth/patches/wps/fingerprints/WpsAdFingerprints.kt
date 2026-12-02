package com.nth.patches.wps.fingerprints

import app.morphe.patcher.Fingerprint

/**
 * Target fingerprints for WPS Office advertisement gates, promotional banners, popups, and Tiance SDK promotion engines.
 */

object WpsAdPrivilegeFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/MofficeDelegateImpl;",
    name = "isAdPrivilege",
    returnType = "Z",
    parameters = emptyList()
)

object WpsAdOnlineGateFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/common/ADUtil;",
    name = "l",
    returnType = "Z",
    parameters = emptyList()
)

object WpsPromotionRuleFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/vas/tiancesdk/promotion/engine/PromotionRuleEngine;",
    name = "a",
    returnType = "Z",
    parameters = emptyList()
)

object WpsCloudServiceBannerMgrFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/cloud/drive/cloudservice/headbanner/mgr/CloudServiceBannerMgr;",
    name = "g",
    returnType = "V",
    parameters = emptyList()
)

object WpsPopupBannerFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/common/beans/banner/PopupBanner;",
    name = "show",
    returnType = "V",
    parameters = emptyList()
)

object WpsRomPopupBannerFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/common/rom/banner/widget/PopupBanner;",
    name = "c",
    returnType = "V",
    parameters = listOf("Landroid/view/View;")
)

object WpsBottomBannerMgrFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/common/rom/banner/BottomBannerManager;",
    name = "b",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "I", "Ljava/lang/String;")
)

object WpsCountdownPromotion1Fingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/local/home/me/core/CountdownPromotionHelper;",
    name = "e",
    returnType = "V"
)

object WpsCountdownPromotion2Fingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/local/home/me/core/CountdownPromotionHelper;",
    name = "f",
    returnType = "V"
)

object WpsCloudSpaceOperateBannerFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/cloud/drive/view/CloudSpaceOperateBanner;",
    name = "a",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;", "Lcn/wps/moffice/main/cloud/drive/bean/AbsDriveData;")
)

object WpsFuncPromotionStepFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/cloud/drive/cloudservice/headbanner/FuncPromotionChainStep;",
    name = "isNeedStepIn",
    returnType = "Z",
    parameters = emptyList()
)

object WpsPromotionControlProviderFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/vas/tiancesdk/init/PromotionControlProviderImpl;",
    name = "a",
    returnType = "Z",
    parameters = emptyList()
)

object WpsUserPromotionConfigFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/user/card/data/UserPromotionTianCeConfig;",
    name = "l",
    returnType = "Ljava/lang/Boolean;",
    parameters = emptyList()
)

object WpsUserPromotionDataFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/local/home/me/feature/UserPromotionData;",
    name = "a",
    returnType = "Z",
    parameters = emptyList()
)

object WpsCardPromotionConfigFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/main/user/card/data/CardPromotionTianCeConfig;",
    name = "l",
    returnType = "I",
    parameters = emptyList()
)
