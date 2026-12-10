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
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.w3c.dom.Element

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

@Suppress("unused")
val disableTelemetryPatch = patch(
    name = "Disable telemetry & Ad ID",
    description = "Strips Google Advertising ID permissions, disables Firebase Crashlytics telemetry uploads, " +
        "forces Adtima Limit Ad Tracking (LAT), and removes third-party AdMob/DFP/IMA ad networks.",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.DISABLE_TELEMETRY_AD_ID)

        // 1. Manifest hardening: remove AD_ID permissions and disable Crashlytics collection at startup.
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val permissions = manifest.getElementsByTagName("uses-permission")
            val toRemove = (0 until permissions.length)
                .map { permissions.item(it) as Element }
                .filter { it.getAttribute("android:name") in AD_ID_PERMISSIONS }
            toRemove.forEach { it.parentNode.removeChild(it) }

            val application = manifest.getElementsByTagName("application").item(0) as Element
            val metas = application.getElementsByTagName("meta-data")
            val existing = (0 until metas.length)
                .map { metas.item(it) as Element }
                .firstOrNull { it.getAttribute("android:name") == "firebase_crashlytics_collection_enabled" }
            if (existing != null) {
                existing.setAttribute("android:value", "false")
            } else {
                val meta = doc.createElement("meta-data")
                meta.setAttribute("android:name", "firebase_crashlytics_collection_enabled")
                meta.setAttribute("android:value", "false")
                application.appendChild(meta)
            }
        }

        // 2. FirebaseCrashlytics bytecode sinks.
        val crashlytics = mutableClassDefBy(FIREBASE_CRASHLYTICS)
        var crashlyticsPatched = 0
        crashlytics.methods.forEach { method ->
            if (method.implementation == null) return@forEach
            if (method.name in CRASHLYTICS_VOID_SINKS && method.returnType == "V") {
                method.addInstructions(0, "return-void")
                registerTouched(PatchId.DISABLE_TELEMETRY_AD_ID, method)
                crashlyticsPatched++
            } else if (method.name == "isCrashlyticsCollectionEnabled" &&
                method.parameterTypes.isEmpty() && method.returnType == "Z"
            ) {
                method.addInstructions(0, "const/4 v0, 0x0\nreturn v0")
                registerTouched(PatchId.DISABLE_TELEMETRY_AD_ID, method)
                crashlyticsPatched++
            }
        }
        check(crashlyticsPatched >= 6) {
            "Expected >=6 FirebaseCrashlytics telemetry methods, patched $crashlyticsPatched"
        }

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

        // 5. Neutralize AnalyticsRoomDatabase_Impl DAO @Insert transactions structurally (never
        // touching @Delete/@Update cleanup methods or R8 horizontally merged switch methods).
        val analyticsDb = classDefByOrNull(ANALYTICS_ROOM_DB_IMPL)
        if (analyticsDb != null) {
            val analyticsSuper = analyticsDb.superclass?.let { classDefByOrNull(it) }
            val roomDbType = analyticsSuper?.superclass
            val daoTypes = analyticsDb.methods
                .filter {
                    it.parameterTypes.isEmpty() && it.returnType.startsWith("L") &&
                        !it.returnType.startsWith("Ljava/") && !it.returnType.startsWith("Landroid/") &&
                        !it.returnType.startsWith("Landroidx/")
                }
                .map { it.returnType }
                .distinct()
            var daoInsertsPatched = 0
            for (daoType in daoTypes) {
                if (classDefByOrNull(daoType) == null) continue
                val daoClass = mutableClassDefBy(daoType)
                for (method in daoClass.methods) {
                    val insns = method.implementation?.instructions?.toList() ?: continue
                    if (method.name == "<init>" || method.returnType != "V") continue
                    // Reject any R8 horizontally merged method containing switch dispatch.
                    if (insns.any { it.opcode == Opcode.PACKED_SWITCH || it.opcode == Opcode.SPARSE_SWITCH }) continue
                    val refsAnalyticsDb = insns.any { ins ->
                        (ins as? ReferenceInstruction)?.reference?.toString()?.contains(ANALYTICS_ROOM_DB_IMPL) == true
                    }
                    // Strictly match EntityInsertionAdapter insert calls returning rowId (J), NOT @Delete/@Update (I).
                    val invokesEntityInsert = insns.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                        ref != null && ref.parameterTypes.size == 1 &&
                            ref.parameterTypes[0].toString() == "Ljava/lang/Object;" &&
                            ref.returnType == "J"
                    }
                    val commitsRoomTx = insns.any { ins ->
                        val ref = (ins as? ReferenceInstruction)?.reference as? MethodReference
                        ref != null && ref.parameterTypes.isEmpty() && ref.returnType == "V" &&
                            (roomDbType == null || ref.definingClass == roomDbType)
                    }
                    if (!refsAnalyticsDb || !invokesEntityInsert || !commitsRoomTx) continue
                    method.addInstructions(0, "return-void")
                    registerTouched(PatchId.DISABLE_TELEMETRY_AD_ID, method)
                    daoInsertsPatched++
                }
            }
            check(daoInsertsPatched >= 2) {
                "Expected >=2 AnalyticsRoomDatabase DAO @Insert methods, patched $daoInsertsPatched"
            }
        }

        registerHooks(PatchId.DISABLE_TELEMETRY_AD_ID, updateSupport, getIsLat)
    }
}
