package arpit.morphe.patches.targapp.premium

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private val CUSTOMER_INFO_KEYS = listOf(
    "entitlements",
    "activeSubscriptions",
    "allPurchasedProductIdentifiers",
)

private fun Method.referencesString(value: String) =
    implementation?.instructions?.any { insn ->
        insn.opcode.let { it == Opcode.CONST_STRING || it == Opcode.CONST_STRING_JUMBO } &&
            (insn as ReferenceInstruction).reference.let { it is StringReference && it.string == value }
    } == true

/**
 * Matches `EntitlementInfosMapperKt.map(EntitlementInfos)` of RevenueCat's
 * `hybridcommon` module — the one conversion step between the native
 * `CustomerInfo` object and the map handed to the Dart bridge.
 *
 * Targapp is Flutter: `PurchasesFlutterPlugin.getCustomerInfo()` calls
 * `CustomerInfoMapperKt.mapAsync()`, which builds the bridge payload and delegates
 * the entitlement subtree to this method. Flutter never touches the native
 * `EntitlementInfos` object, so replacing this method's result is enough for every
 * `customerInfo.entitlements.active[...]` check in the Dart code.
 *
 * Matches 4.10.0–4.10.2, where RevenueCat's class and method names are unminified.
 */
object EntitlementsMapperFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/hybridcommon/mappers/EntitlementInfosMapperKt;",
    name = "map",
    parameters = listOf("Lcom/revenuecat/purchases/EntitlementInfos;"),
    returnType = "Ljava/util/Map;",
)

/**
 * Matches `CustomerInfoMapperKt.map(CustomerInfo)` in builds where R8 renamed and
 * inlined the `hybridcommon` mappers (Targapp 4.10.3+, versionCode 113).
 *
 * Since 4.10.3 the whole dex is name-obfuscated (`r8-map-id-…`) and
 * `EntitlementInfosMapperKt.map` is inlined into `CustomerInfoMapperKt.map`, which
 * becomes a single static `Map` method receiving the CustomerInfo and referencing
 * the bridge keys below (`fv8.E` in 4.10.3, `dxc.c` in 4.11.0). Anchored on the key
 * strings so R8 renaming does not matter; the patch finds the entitlements map
 * register dynamically.
 */
object CustomerInfoMapFingerprint : Fingerprint(
    custom = { method, _ ->
        AccessFlags.STATIC.isSet(method.accessFlags) &&
            method.returnType == "Ljava/util/Map;" &&
            method.parameterTypes.size == 1 &&
            CUSTOMER_INFO_KEYS.all { method.referencesString(it) }
    },
)
