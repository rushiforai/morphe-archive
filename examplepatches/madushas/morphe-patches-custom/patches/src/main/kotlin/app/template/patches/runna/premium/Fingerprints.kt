package app.template.patches.runna.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Matches `EntitlementInfosMapperKt.map(EntitlementInfos)` of RevenueCat's
 * `hybridcommon` module — the conversion step between the native `CustomerInfo`
 * object and the map handed to the React Native bridge.
 *
 * Runna is a React Native app, so its JavaScript bundle never touches the native
 * `EntitlementInfos` object directly: `CustomerInfoMapperKt.map(customerInfo)`
 * builds the bridge payload and delegates the entitlement subtree to this method,
 * whose result is exposed to JS as `customerInfo.entitlements`. Returning a
 * synthetic map here is enough for every `entitlements.active.premium` and
 * `entitlements.all.premium` check performed by the bundle (verified present in
 * the decompiled Hermes bundle of 8.63.0).
 *
 * The RevenueCat SDK keeps its class and method names in release builds (only the
 * host app is minified), so this fingerprint is name-stable across app versions.
 */
object EntitlementInfosMapperFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/hybridcommon/mappers/EntitlementInfosMapperKt;",
    name = "map",
    parameters = listOf("Lcom/revenuecat/purchases/EntitlementInfos;"),
    returnType = "Ljava/util/Map;",
)

/**
 * Matches Expo's `fetch` response callback that decodes the collected body bytes
 * into a `String` and resolves the JS promise with it.
 *
 * Expo SDK 57 installs `expo/fetch` as the global `fetch` polyfill, so Apollo's
 * `HttpLink` never reaches React Native's `NetworkingModule`. The callback is an
 * R8-renamed Kotlin lambda (`Vi/e$c.a(Vi/q)V` in 8.63.0, resolver `Lkj/s;`), so
 * it is matched by its behaviour rather than by name: it decodes a byte array as
 * UTF-8 and resolves a `String` promise. That combination is unique in the app.
 *
 * The resolver interface name is R8-owned and will change between app builds —
 * re-verify on every app update (8.61.0 used `Lfj/s;`, 8.63.0 `Lkj/s;`,
 * 9.0.0 `LOj/s;` and the lambda class moved `Vi/e$c` → `zj/e$c`; 9.1.0 is
 * unchanged from 9.0.0 — `Lzj/e$c;` with resolver `LOj/s;`, verified 2026-12-18).
 * Everything
 * else the custom match keys on — one parameter, the `String([B, Charset)`
 * decode, the `resolve(String)` interface call — is behaviour, not naming.
 */
object ExpoFetchTextResponseFingerprint : Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        val instructions = method.implementation?.instructions
        method.parameterTypes.size == 1 && instructions != null &&
            instructions.any { instruction ->
                instruction.opcode == Opcode.INVOKE_DIRECT &&
                    instruction.getReference<MethodReference>()?.let { reference ->
                        reference.definingClass == "Ljava/lang/String;" &&
                            reference.name == "<init>" &&
                            reference.parameterTypes == listOf("[B", "Ljava/nio/charset/Charset;")
                    } == true
            } &&
            instructions.any { instruction ->
                instruction.opcode == Opcode.INVOKE_INTERFACE &&
                    instruction.getReference<MethodReference>()?.let { reference ->
                        reference.definingClass == "LOj/s;" &&
                            reference.name == "resolve" &&
                            reference.parameterTypes == listOf("Ljava/lang/String;")
                    } == true
            }
    },
)
