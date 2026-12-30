package app.template.patches.mlbb.privacy

import app.morphe.patcher.Fingerprint

/*
 * Device identifier getters in NativeLogin and DeviceInformationSettingsImpl.
 * Both are plain Java wrappers around Android identifiers and can be pinned by
 * class, name and signature.
 */
object NativeLoginAdvertisingIdFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getAdvertisingID",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object NativeLoginAndroidIdFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getAndroidID",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object NativeLoginAppSetIdFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getAppSetID",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object NativeLoginAppSetIdArgFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getAppSetID",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Z"),
)

object NativeLoginDrmIdFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getDRMID",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object NativeLoginDrmIdArgFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getDRMID",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Z"),
)

object NativeLoginDeviceUniqueIdFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getDeviceUniqueID",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object NativeLoginDeviceUniqueIdArgFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getDeviceUniqueID",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Z"),
)

object NativeLoginDeviceUniqueIdentifierFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getDeviceUniqueIdentifier",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object NativeLoginMacAddressFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getMacAddress",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object NativeLoginMacAddressArgFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getMacAddress",
    returnType = "Ljava/lang/String;",
    parameters = listOf("Z"),
)

object NativeLoginOaidFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getOAID",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object NativeLoginDeviceIdFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/NativeLogin;",
    name = "getDeviceID",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object DeviceInfoGetAppSetIdFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/DeviceInformationSettingsImpl;",
    name = "getAppSetID",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object DeviceInfoGetDrmIdFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/DeviceInformationSettingsImpl;",
    name = "getDRMID",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)

object DeviceInfoGetMacAddressFingerprint : Fingerprint(
    definingClass = "Lcom/moba/unityplugin/DeviceInformationSettingsImpl;",
    name = "getMacAddress",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)
