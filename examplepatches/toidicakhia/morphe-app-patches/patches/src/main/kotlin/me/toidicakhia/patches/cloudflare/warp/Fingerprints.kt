package me.toidicakhia.patches.cloudflare.warp

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

val AccountDataConstructorFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/cloudflare/app/data/warpapi/WarpPlusState;",
        "Ljava/lang/Long;",
        "Ljava/lang/Long;",
        "Lorg/threeten/bp/LocalDateTime;",
        "Ljava/lang/Integer;",
        "Ljava/lang/String;",
        "Lcom/cloudflare/app/data/warpapi/Managed;",
        "Lcom/cloudflare/app/data/warpapi/AccountRole;",
    ),
    custom = { _, classDef ->
        classDef.type == "Lcom/cloudflare/app/data/warpapi/AccountData;"
    },
)

val AnalyticsServiceDispatchFingerprint = Fingerprint(
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "V",
    parameters = listOf(
        "Lcom/cloudflare/app/domain/analytics/AnalyticsService;",
        "Landroid/os/Bundle;",
    ),
    custom = { _, classDef ->
        classDef.type == "Lcom/cloudflare/app/domain/analytics/AnalyticsService;"
    },
)

val WarpCertificatePinnerCheckFingerprint = Fingerprint(definingClass = "Lokhttp3/CertificatePinner;", name = "check",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

val WarpCertificatePinnerCheckOkHttpFingerprint = Fingerprint(definingClass = "Lokhttp3/CertificatePinner;",
    name = "check\$okhttp", parameters = listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
    returnType = "V", accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL))

// Primary AppConfiguration constructor: 26 parameters, all fields assigned in order.
// The synthetic default constructor has 28 parameters, so the size check picks the primary one.
val AppConfigurationConstructorFingerprint = Fingerprint(
    definingClass = "Lcom/cloudflare/app/data/warpapi/AppConfiguration;",
    name = "<init>",
    returnType = "V",
    custom = { method, _ -> method.parameterTypes.size == 26 },
)
