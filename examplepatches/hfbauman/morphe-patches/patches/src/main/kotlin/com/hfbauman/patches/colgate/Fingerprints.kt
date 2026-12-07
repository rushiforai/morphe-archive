package com.hfbauman.patches.colgate

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.methodCall
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.AccessFlags

internal object DecommissionDateClinitFingerprint : Fingerprint(
    definingClass = "Lv00/c;",
    name = "<clinit>",
    filters = listOf(
        string("2026-12-12")
    )
)

internal object DecommissionDateCheckFingerprint : Fingerprint(
    classFingerprint = DecommissionDateClinitFingerprint,
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf()
)

internal object DecommissionFlagFingerprint : Fingerprint(
    definingClass = "Lv00/k;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf()
)

internal object DecommissionDataCleanerFingerprint : Fingerprint(
    definingClass = "Lv00/b;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf(),
    filters = listOf(
        string("Clearing the data of the decommissioned app")
    )
)

internal object RetirementPopupShouldShowFingerprint : Fingerprint(
    definingClass = "Ll30/e;",
    name = "j5",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf(),
    filters = listOf(
        string("app_retirement_permanently_dismissed_v3")
    )
)

internal object OkHttpClientCreateFingerprint : Fingerprint(
    definingClass = "Lcom/kolibree/android/network/retrofit/n;",
    name = "c",
    accessFlags = listOf(AccessFlags.STATIC),
    returnType = "Lmb1/z;",
    parameters = listOf(
        "Lmb1/z\$a;",
        "Lcom/kolibree/android/network/retrofit/a;",
        "Lcom/kolibree/android/network/retrofit/g;",
        "Lcom/kolibree/android/network/retrofit/i;",
        "Lcom/kolibree/android/network/retrofit/u;",
        "Lfm0/a;"
    ),
    filters = listOf(
        methodCall(
            definingClass = "Lmb1/z\$a;",
            name = "a",
            parameters = listOf("Lmb1/w;")
        )
    )
)

internal object TokenAuthenticatorFingerprint : Fingerprint(
    definingClass = "Lcom/kolibree/android/network/retrofit/u;",
    name = "e",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Lmb1/b0;",
    parameters = listOf("Lmb1/d0;"),
    filters = listOf(
        string("TokenAuthenticator onError isAccessTokenError %s, should refresh %s")
    )
)

internal object AppDelegateOnCreateFingerprint : Fingerprint(
    definingClass = "Lcom/kolibree/android/app/b;",
    name = "o",
    accessFlags = listOf(AccessFlags.PUBLIC),
    returnType = "V",
    parameters = listOf()
)

internal object SettingsGetMyDataClickFingerprint : Fingerprint(
    definingClass = "Lcom/kolibree/android/app/ui/settings/SettingsViewModel;",
    name = "n8",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf()
)

internal object SettingsShowGetMyDataDialogFingerprint : Fingerprint(
    definingClass = "Lcom/kolibree/android/app/ui/settings/SettingsActivity;",
    name = "q2",
    accessFlags = listOf(AccessFlags.PRIVATE, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf("Ljava/lang/String;")
)

internal object DefaultForceOfflineFingerprint : Fingerprint(
    definingClass = "Lcom/hfbauman/morphe/extension/colgate/OfflineConfig;",
    name = "defaultForceOffline",
    returnType = "Z",
    parameters = listOf()
)

internal object DefaultAccountIdFingerprint : Fingerprint(
    definingClass = "Lcom/hfbauman/morphe/extension/colgate/OfflineConfig;",
    name = "defaultAccountId",
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)

internal object DefaultProfileIdFingerprint : Fingerprint(
    definingClass = "Lcom/hfbauman/morphe/extension/colgate/OfflineConfig;",
    name = "defaultProfileId",
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)

internal object DefaultEmailFingerprint : Fingerprint(
    definingClass = "Lcom/hfbauman/morphe/extension/colgate/OfflineConfig;",
    name = "defaultEmail",
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)

internal object DefaultFirstNameFingerprint : Fingerprint(
    definingClass = "Lcom/hfbauman/morphe/extension/colgate/OfflineConfig;",
    name = "defaultFirstName",
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)

internal object DefaultGoalTimeFingerprint : Fingerprint(
    definingClass = "Lcom/hfbauman/morphe/extension/colgate/OfflineConfig;",
    name = "defaultGoalTime",
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)

internal object DefaultHandednessFingerprint : Fingerprint(
    definingClass = "Lcom/hfbauman/morphe/extension/colgate/OfflineConfig;",
    name = "defaultHandedness",
    returnType = "Ljava/lang/String;",
    parameters = listOf()
)
