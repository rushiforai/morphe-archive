package com.nth.patches.wps.fingerprints

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Target fingerprints for WPS Office Premium and VIP unlock.
 */

object WpsPremiumFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/common/premium/PremiumUtil;",
    name = "e",
    returnType = "Z",
    parameters = emptyList()
)

object WpsPremiumAFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/common/premium/PremiumUtil;",
    name = "a",
    returnType = "Z",
    parameters = emptyList()
)

object WpsPremiumBFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/common/premium/PremiumUtil;",
    name = "b",
    returnType = "I",
    parameters = emptyList()
)

object WpsEnVasPremiumFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/privilege/EnVasPrivilegeUtil;",
    name = "d",
    returnType = "Z",
    parameters = emptyList()
)

object WpsEnVasProFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/privilege/EnVasPrivilegeUtil;",
    name = "f",
    returnType = "Z",
    parameters = emptyList()
)

object WpsEnVasPackFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/privilege/EnVasPrivilegeUtil;",
    name = "e",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;")
)

object WpsKEnVasPremiumFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/KEnVasAssembly;",
    name = "isPremiumVipMember",
    returnType = "Z",
    parameters = emptyList()
)

object WpsKEnVasProFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/KEnVasAssembly;",
    name = "isProVipMember",
    returnType = "Z",
    parameters = emptyList()
)

object WpsKEnVasHasPremiumFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/KEnVasAssembly;",
    name = "hasPremiumVipPrivilege",
    returnType = "Z",
    parameters = emptyList()
)

object WpsKEnVasHasProOrPremiumFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/KEnVasAssembly;",
    name = "hasProOrPremiumVipPrivilege",
    returnType = "Z",
    parameters = emptyList()
)

object WpsKEnVasHasPrivilegePackFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/KEnVasAssembly;",
    name = "hasPrivilegePack",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;")
)

object WpsMofficeDelegateIsPremiumFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/MofficeDelegateImpl;",
    name = "isPremiumVipMember",
    returnType = "Z",
    parameters = emptyList()
)

object WpsMofficeDelegateIsProOrPremiumFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/MofficeDelegateImpl;",
    name = "isProOrPremiumVipMember",
    returnType = "Z",
    parameters = emptyList()
)

object WpsMemberListFingerprint : Fingerprint(
    definingClass = "Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;",
    name = "getAllMemberList",
    returnType = "Ljava/util/ArrayList;",
    parameters = emptyList()
)

object WpsMemberLevelFingerprint : Fingerprint(
    definingClass = "Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;",
    name = "getMemberLevel",
    returnType = "Ljava/lang/String;",
    parameters = emptyList()
)

object WpsBasicVipFingerprint : Fingerprint(
    definingClass = "Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;",
    name = "isBasicVip",
    returnType = "Z",
    parameters = emptyList()
)

object WpsSeniorVipFingerprint : Fingerprint(
    definingClass = "Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;",
    name = "isSeniorVip",
    returnType = "Z",
    parameters = emptyList()
)

object WpsCheckFromCacheFingerprint : Fingerprint(
    definingClass = "Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;",
    name = "checkFromCache",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;")
)

object WpsUpgradeTipsBarFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/common/upgradetipsbar/UpgradeOrExpandTipsBarProcessor;",
    name = "e",
    returnType = "V",
    parameters = listOf(
        "Landroid/os/Bundle;",
        "Lcn/wps/moffice/common/tooltip/CheckShowCallback;"
    )
)

object WpsSignatureUtilsFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/firebase/SignatureUtils;",
    name = "a",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;")
)

object WpsPrivilegeInterceptorFingerprint : Fingerprint(
    definingClass = "Lcn/wps/moffice/vas/privilege/biz/interceptor/PrivilegeInterceptor;",
    name = "a",
    returnType = "Ljava/lang/Object;",
    parameters = listOf(
        "Lcn/wps/moffice/vas/privilege/intercept/InterceptorChain;",
        "Lkotlin/coroutines/Continuation;"
    )
)

object WpsOwnedPrivilegeDialogFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    custom = { method, _ ->
        if (method.name != "run") {
            false
        } else {
            val instructions = try {
                method.implementation?.instructions?.toList().orEmpty()
            } catch (t: Throwable) {
                emptyList()
            }
            instructions.any { instruction ->
                val str = ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string
                str == "owned_privilege_dialog"
            }
        }
    }
)

object WpsPrivilegeCheckFingerprint : Fingerprint(
    definingClass = "Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;",
    name = "check",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "Lcn/wpsx/module/communication/vas/service/IPrivilegeAssembly${'$'}Callback;"
    )
)

object WpsPrivilegeCheckListFingerprint : Fingerprint(
    definingClass = "Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;",
    name = "check",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "[Ljava/lang/String;",
        "Lcn/wpsx/module/communication/vas/service/IPrivilegeAssembly${'$'}ListCallback;"
    )
)

object WpsPrivilegeCheckExFingerprint : Fingerprint(
    definingClass = "Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;",
    name = "checkEx",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "Ljava/lang/String;",
        "Lcn/wpsx/module/communication/vas/service/IPrivilegeAssembly${'$'}CallbackEx;"
    )
)

object WpsPrivilegeCheckListExFingerprint : Fingerprint(
    definingClass = "Lcn/wpsx/module/communication/vas/service/impl/PrivilegeAssembly;",
    name = "checkEx",
    returnType = "V",
    parameters = listOf(
        "Landroid/app/Activity;",
        "[Ljava/lang/String;",
        "Lcn/wpsx/module/communication/vas/service/IPrivilegeAssembly${'$'}ListCallbackEx;"
    )
)

