package app.zdrgon.patches.beautyframe.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

internal object EntitlementInfoIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfo;",
    name = "isActive",
    returnType = "Z",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object EntitlementInfosGetActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfos;",
    name = "getActive",
    returnType = "Ljava/util/Map;",
    parameters = listOf(),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
)

internal object ProfileUiStateConstructorFingerprint : Fingerprint(
    definingClass = "Lfa4;",
    name = "<init>",
    returnType = "V",
    parameters = listOf("Z", "Z", "Li54;"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.CONSTRUCTOR),
)

internal object CatalogExportAccessFingerprint : Fingerprint(
    definingClass = "Lsb2;",
    name = "f",
    returnType = "Ljava/util/ArrayList;",
    parameters = listOf("Ljava/util/List;", "Ljava/util/Set;", "Z"),
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
)
