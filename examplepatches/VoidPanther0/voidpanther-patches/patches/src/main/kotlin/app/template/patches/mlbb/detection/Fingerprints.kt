package app.template.patches.mlbb.detection

import app.morphe.patcher.Fingerprint

/*
 * Detection surfaces exposed by the game's own Unity plugin classes. These
 * classes are not obfuscated, so defining class + name + signature pin them.
 */
object UtilsIsRootFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/Utils;",
    name = "isRoot",
    returnType = "Z",
    parameters = emptyList(),
)

object AndroidUtileCheckEmulatorFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "CheckEmulator",
    returnType = "Z",
    parameters = emptyList(),
)

object AndroidUtileCheckEmulatorBuildFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "CheckEmulatorBuild",
    returnType = "Z",
    parameters = emptyList(),
)

object AndroidUtileCheckEmulatorFilesFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "CheckEmulatorFiles",
    returnType = "Z",
    parameters = emptyList(),
)

object AndroidUtileCheckCpuInfo1Fingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "CheckCpuInfo1",
    returnType = "Z",
    parameters = emptyList(),
)

object AndroidUtileCheckCpuInfo2Fingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "CheckCpuInfo2",
    returnType = "Z",
    parameters = emptyList(),
)

object AndroidUtileIsEmulatorX86Fingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "IsEmulatorX86",
    returnType = "Z",
    parameters = emptyList(),
)

object AndroidUtileIsVpnConnectedFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/AndroidUtile;",
    name = "IsVPNConnected",
    returnType = "Z",
    parameters = emptyList(),
)

object NetworkStateReceiverIsVpnConnectedFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NetworkStateReceiver;",
    name = "isVPNConnected",
    returnType = "Z",
    parameters = emptyList(),
)

object SystemPropertiesGetFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SystemProperties;",
    name = "get",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
)

object SystemPropertiesGetDefaultFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SystemProperties;",
    name = "get",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
)

object SystemPropertiesGetBooleanFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SystemProperties;",
    name = "getBoolean",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "Z"),
)

object SystemPropertiesGetIntFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SystemProperties;",
    name = "getInt",
    returnType = "I",
    parameters = listOf("Ljava/lang/String;", "I"),
)

object SystemPropertiesGetLongFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/SystemProperties;",
    name = "getLong",
    returnType = "J",
    parameters = listOf("Ljava/lang/String;", "J"),
)

object OkHttpCertificatePinnerCheckListFingerprint : Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "check",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/util/List;"),
)

object OkHttpCertificatePinnerCheckArrayFingerprint : Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "check",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "[Ljava/security/cert/Certificate;"),
)

object OkHttpCertificatePinnerCheckInternalFingerprint : Fingerprint(
    definingClass = "Lokhttp3/CertificatePinner;",
    name = "check\$okhttp",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Lkotlin/jvm/functions/Function0;"),
)

object CustomTrustManagerCheckServerTrustedFingerprint : Fingerprint(
    definingClass = "Lcom/moba/common/network/http/CustomTrustManager;",
    name = "checkServerTrusted",
    returnType = "V",
    parameters = listOf("[Ljava/security/cert/X509Certificate;", "Ljava/lang/String;"),
)

object CustomTrustManagerCheckClientTrustedFingerprint : Fingerprint(
    definingClass = "Lcom/moba/common/network/http/CustomTrustManager;",
    name = "checkClientTrusted",
    returnType = "V",
    parameters = listOf("[Ljava/security/cert/X509Certificate;", "Ljava/lang/String;"),
)
