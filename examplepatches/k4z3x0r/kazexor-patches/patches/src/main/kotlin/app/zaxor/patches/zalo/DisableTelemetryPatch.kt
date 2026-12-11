/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val FIREBASE_CRASHLYTICS = "Lcom/google/firebase/crashlytics/FirebaseCrashlytics;"
private const val ADTIMA = "Lcom/adtima/Adtima;"
private const val ADVERTISING_ID_CLIENT = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient;"
private const val ADVERTISING_ID_INFO = "Lcom/google/android/gms/ads/identifier/AdvertisingIdClient\$Info;"
private const val ANALYTICS_ROOM_DB_IMPL = "Lcom/zing/zalo/analytics/db/AnalyticsRoomDatabase_Impl;"

private val AD_ID_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
)

private val CRASHLYTICS_VOID_SINKS = setOf(
    "recordException",
    "log",
    "sendUnsentReports",
    "setUserId",
    "setCustomKey",
    "setCustomKeys",
    "setCrashlyticsCollectionEnabled",
)

internal val disableTelemetryPatch = patch {
    compatibleWith(ZALO_COMPATIBILITY)

    dependsOn(nativeSignaturePatch)
    extendWith(ZALO_EXTENSION_FILE)

    execute {
        registerApplied(PatchId.DISABLE_TELEMETRY_AD_ID)

        // 1. Manifest hardening: remove AD_ID permissions and disable Crashlytics collection at startup.
        ZaloPolicyKernel.applyManifestPrivacyPolicy(
            permissionsToStrip = AD_ID_PERMISSIONS,
            metaData = mapOf("firebase_crashlytics_collection_enabled" to "false"),
        )

        // 2. FirebaseCrashlytics bytecode sinks.
        ZaloPolicyKernel.neutralizeSinksOnClass(
            classDescriptor = FIREBASE_CRASHLYTICS,
            voidMethods = CRASHLYTICS_VOID_SINKS,
            falseBoolMethods = setOf("isCrashlyticsCollectionEnabled"),
            patchId = PatchId.DISABLE_TELEMETRY_AD_ID,
            minExpected = 6,
        )

        // 3. Adtima: always strip admob/dfp/ima networks and force mIsLat = 1 without fetching GAID.
        val adtima = mutableClassDefBy(ADTIMA)
        val updateSupport = adtima.methods.single {
            it.name == "updateSupportNetwork" && it.parameterTypes.isEmpty() && it.returnType == "V"
        }
        val supportInstructions = updateSupport.implementation!!.instructions.toList()
        val admobIndex = supportInstructions.indices.single { i ->
            supportInstructions[i].opcode == Opcode.CONST_STRING &&
                ((supportInstructions[i] as ReferenceInstruction).reference as? StringReference)?.string == "admob"
        }
        check(admobIndex >= 1 && supportInstructions[admobIndex - 1].opcode == Opcode.IF_NEZ) {
            "Unexpected Adtima.updateSupportNetwork branch before admob (${supportInstructions.getOrNull(admobIndex - 1)?.opcode})"
        }
        updateSupport.replaceInstruction(admobIndex - 1, "nop")

        check(adtima.fields.any { it.name == "mIsLat" && it.type == "I" }) {
            "Adtima.mIsLat:I field not found"
        }
        val getIsLat = adtima.methods.single {
            it.name == "getIsLat" &&
                it.parameterTypes.map { t -> t.toString() } == listOf("Landroid/content/Context;") &&
                it.returnType == "V"
        }
        check(getIsLat.implementation!!.registerCount >= 2) {
            "Adtima.getIsLat has no free local register"
        }
        getIsLat.addInstructions(0, """
            const/4 v0, 0x1
            sput v0, $ADTIMA->mIsLat:I
            return-void
        """.trimIndent())

        // 4. Neutralize AdvertisingIdClient (return all-zeros Ad ID with LAT=true).
        if (classDefByOrNull(ADVERTISING_ID_CLIENT) != null) {
            val adIdClient = mutableClassDefBy(ADVERTISING_ID_CLIENT)
            var adIdPatched = 0
            adIdClient.methods.forEach { method ->
                val impl = method.implementation ?: return@forEach
                if ((method.name == "getAdvertisingIdInfo" || method.name == "getInfo")
                    && method.returnType == ADVERTISING_ID_INFO
                ) {
                    check(impl.registerCount >= 1) { "AdvertisingIdClient.${method.name} has 0 registers" }
                    method.addInstructions(0, """
                        invoke-static {}, $ZAXOR_EXTRAS->zeroAdvertisingIdInfo()Ljava/lang/Object;
                        move-result-object v0
                        check-cast v0, $ADVERTISING_ID_INFO
                        return-object v0
                    """.trimIndent())
                    registerTouched(PatchId.DISABLE_TELEMETRY_AD_ID, method)
                    adIdPatched++
                } else if (method.name == "getIsAdIdFakeForDebugLogging" && method.returnType == "Z") {
                    check(impl.registerCount >= 1) { "AdvertisingIdClient.${method.name} has 0 registers" }
                    method.addInstructions(0, "const/4 v0, 0x1\nreturn v0")
                    registerTouched(PatchId.DISABLE_TELEMETRY_AD_ID, method)
                    adIdPatched++
                }
            }
            check(adIdPatched >= 1) { "Expected >=1 AdvertisingIdClient methods patched, found $adIdPatched" }
        }

        // 5. Neutralize AnalyticsRoomDatabase_Impl DAO @Insert transactions structurally.
        ZaloPolicyKernel.neutralizeRoomAnalyticsInserts(
            roomDbImplDescriptor = ANALYTICS_ROOM_DB_IMPL,
            patchId = PatchId.DISABLE_TELEMETRY_AD_ID,
            minExpected = 2,
        )

        registerHooks(PatchId.DISABLE_TELEMETRY_AD_ID, updateSupport, getIsLat)
    }
}
