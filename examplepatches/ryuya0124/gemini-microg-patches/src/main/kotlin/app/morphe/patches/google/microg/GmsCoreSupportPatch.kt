package app.morphe.patches.google.microg

import app.morphe.patches.google.common.patchLogger
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patches.google.common.editManifest
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.classDefByStrings
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import app.morphe.patcher.StringComparisonType

/**
 * Google アプリ（AGSA）のマニフェスト調整パッチ（Split制約解除、MicroG可視性、クラッシュレシーバー無効化）
 */
val googleAppManifestPatch = rawResourcePatch(
    name = "Google App Manifest Tweaks",
    description = "MicroG可視性を付与し、Split制約解除とクラッシュレシーバー無効化を行います。",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox"))
    dependsOn(microgProviderPatch)

    execute {
        val vendor = microgVendor()
        val vendors = if (microgAuto()) listOf("app.revanced", "app.morphe") else listOf(vendor)
        VersionHookRegistry.requireProfile(packageMetadata)
        val originalSha1 = VersionHookRegistry.target(HookId.GMS_CORE_REDIRECT, packageMetadata).value("originalGoogleSha1")
        editManifest { document ->
            val appNode = document.elements("application").firstOrNull()
            if (appNode != null) {
                // MicroG-RE (7.0.0) 向けの署名偽装用メタデータ
                for ((name, value) in vendors.flatMap { selected -> listOf(
                    "$selected.android.gms.SPOOFED_PACKAGE_NAME" to "com.google.android.googlequicksearchbox",
                    "$selected.android.gms.SPOOFED_PACKAGE_SIGNATURE" to originalSha1,
                    "$selected.MICROG_PACKAGE_NAME" to "$selected.android.gms",
                ) } + ("app.geminipatch.MPP_VERSION" to app.morphe.patches.google.common.MPP_VERSION)) {
                    appNode.addChild("meta-data").apply { setAndroid("name", name); setAndroid("value", value) }
                }
            }

            // Android 11+ Package Visibility 対策: queries に MicroG-RE パッケージを追加
            val queriesNode = document.elements("queries").firstOrNull() ?: document.root.addChild("queries")
            vendors.forEach { queriesNode.addChild("package").setAndroid("name", "$it.android.gms") }
            patchLogger.info("[GoogleAppManifestPatch] Added $vendor.android.gms to <queries>")

            // Exact Alarm パーミッション追加（SecurityException によるクラッシュ防止）
            for (perm in listOf(
                "android.permission.GET_ACCOUNTS",
                *vendors.map { "$it.gms.EXTENDED_ACCESS" }.toTypedArray(),
                "android.permission.SCHEDULE_EXACT_ALARM",
                "android.permission.USE_EXACT_ALARM"
            )) {
                document.root.addChild("uses-permission").setAndroid("name", perm)
            }

            // Split APK のスタンドアロン化（単体インストール時の INSTALL_FAILED_MISSING_SPLIT エラー防止）
            document.root.removeAttribute("requiredSplitTypes")
            document.root.removeAttribute("splitTypes")

            // splits 関連のメタデータを削除
            document.elements("meta-data").filter {
                it.android("name") == "com.android.vending.splits.required" || it.android("name") == "com.android.vending.splits"
            }.forEach { it.remove() }
            VersionHookRegistry.logHook(HookId.SPLIT_RESTRICTION_REMOVAL, "Manifest", "SUCCESS", "Removed split restrictions")

            // クラッシュを引き起こすブート時・更新時のレシーバーを無効化
            var disabledReceivers = 0
            for (recv in document.elements("receiver")) {
                val name = recv.android("name")
                if (name.contains("BootOrUpdateReceiver") || name.contains("GoogleAppProcessBootOrUpdateReceiver")) {
                    recv.setAndroidBoolean("enabled", false)
                    patchLogger.info("[GoogleAppManifestPatch] Disabled crash-prone receiver: $name")
                    disabledReceivers++
                }
            }
            patchLogger.info("[GoogleAppManifestPatch] Total disabled crash-prone receivers: $disabledReceivers")
        }
    }
}

/**
 * Google アプリ（AGSA）内の GMS パッケージ名および Action 名を microG へ包括リダイレクトするバイトコードパッチ
 */
val gmsCoreBytecodePatch = bytecodePatch(
    name = "GmsCore Bytecode Redirect (MicroG RE)",
    description = "Redirects Google service requests to the selected MicroG provider.",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox"))
    dependsOn(microgProviderPatch)
    extendWith(java.util.function.Supplier { checkNotNull(VersionHookRegistry::class.java.classLoader.getResourceAsStream("extensions/auto/provider.bin")) })

    execute {
        VersionHookRegistry.requireProfile(packageMetadata)
        val pkgName = packageMetadata.packageName
        val verName = packageMetadata.versionName
        patchLogger.info("[GmsCoreBytecodePatch] Target App: $pkgName (Version: $verName)")

        val targetPrefix = "com.google.android.gms"
        val replacementPrefix = microgPackage()
        val vendorTarget = "com.google"
        val vendorReplacement = microgVendor()

        // ReVanced の GmsCore support と同じ範囲だけを書き換える。
        // Preserve services that also accept their original GMS actions, including People.
        val exactReplaceMap = mutableMapOf<String, String>()
        exactReplaceMap[targetPrefix] = replacementPrefix
        exactReplaceMap[vendorTarget] = vendorReplacement
        exactReplaceMap["subscribedfeeds"] = "$vendorReplacement.subscribedfeeds"
        val gmsPermissions = setOf(
            "com.google.android.providers.gsf.permission.READ_GSERVICES",
            "com.google.android.c2dm.permission.RECEIVE",
            "com.google.android.c2dm.permission.SEND",
            "com.google.android.gtalkservice.permission.GTALK_SERVICE",
            "com.google.android.googleapps.permission.GOOGLE_AUTH",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.cp",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.local",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.mail",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.writely",
            "com.google.android.gms.permission.ACTIVITY_RECOGNITION",
            "com.google.android.gms.permission.AD_ID",
            "com.google.android.gms.permission.AD_ID_NOTIFICATION",
            "com.google.android.gms.auth.api.phone.permission.SEND",
            "com.google.android.gms.permission.CAR_INFORMATION",
            "com.google.android.gms.permission.CAR_SPEED",
            "com.google.android.gms.permission.CAR_FUEL",
            "com.google.android.gms.permission.CAR_MILEAGE",
            "com.google.android.gms.permission.CAR_VENDOR_EXTENSION",
            "com.google.android.gms.locationsharingreporter.periodic.STATUS_UPDATE",
            "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE"
        )
        for (permission in gmsPermissions) {
            exactReplaceMap[permission] = permission.replace(vendorTarget, vendorReplacement)
        }
        // ContentProviderClient can be acquired by bare authority, without a
        // content:// URI. Redirect both forms to microG's account provider.
        for (authority in GmsConstants.AUTHORITIES) {
            exactReplaceMap[authority] = authority.replace(vendorTarget, vendorReplacement)
        }
        // microG RE 7.6.1 registers only namespaced actions for these two services.
        for (action in listOf(
            "com.google.android.gms.phenotype.service.START",
            "com.google.android.gms.clearcut.service.START",
            "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
            "com.google.android.gms.common.account.CHOOSE_ACCOUNT_USERTILE",
            "com.google.android.gms.auth.GOOGLE_SIGN_IN"
        )) {
            exactReplaceMap[action] = action.replace(vendorTarget, vendorReplacement)
        }
        patchLogger.info("[GmsCoreBytecodePatch] Loaded ${exactReplaceMap.size} safe package/permission mappings")

        fun replacementFor(original: String): String? {
            exactReplaceMap[original]?.let { return it }
            if (!original.startsWith("content://")) return null
            for (auth in GmsConstants.AUTHORITIES) {
                val prefix = "content://$auth"
                if (original.startsWith(prefix)) {
                    val repAuth = auth.replace(vendorTarget, vendorReplacement)
                    return original.replace(prefix, "content://$repAuth")
                }
            }
            return if (original.startsWith("content://subscribedfeeds")) "content://$vendorReplacement.subscribedfeeds" else null
        }

        // 2. One indexed pass over the same strings as before. Classes become mutable
        // only when one of their const-string instructions is actually replaced.
        val filters = exactReplaceMap.keys.map { string(it) } +
            GmsConstants.AUTHORITIES.map { string("content://$it", StringComparisonType.STARTS_WITH) } +
            string("content://subscribedfeeds", StringComparisonType.STARTS_WITH)
        val dynamic = mutableListOf<Pair<com.android.tools.smali.dexlib2.iface.Method, Int>>()
        val totalReplacements = replaceStrings(filters) { method, index, original ->
            val replacement = replacementFor(original)
            if (microgAuto() && replacement?.contains("app.revanced") == true) dynamic += method to index
            replacement
        }
        if (microgAuto()) {
            val applicationType = if (packageMetadata.packageName == "com.google.android.apps.bard")
                "Lcom/google/android/apps/bard/Bard_Application;"
                else listOf(
                    "Lcom/google/android/apps/gsa/binaries/velvet/app/VelvetMultiprocessRoot_Application;",
                    "Lcom/google/android/apps/gsa/binaries/satin/app/SatinMultiprocessRoot_Application;",
                ).single { classDefByOrNull(it) != null }
            var current = applicationType
            while (true) {
                val app = mutableClassDefBy(classDefBy(current))
                val onCreate = app.methods.singleOrNull { it.name == "onCreate" && it.parameterTypes.isEmpty() }
                if (onCreate != null) {
                    onCreate.addInstructions(0, "invoke-static/range {p0 .. p0}, Lapp/geminipatch/extension/MicrogConfig;->install(Landroid/content/Context;)V")
                    break
                }
                current = checkNotNull(app.superclass)
                check(!current.startsWith("Landroid/")) { "Application startup hook not found" }
            }
            for ((originalMethod, locations) in dynamic.groupBy { it.first }.mapValues { it.value.map { pair -> pair.second } }) {
                val cls = mutableClassDefBy(classDefBy(originalMethod.definingClass))
                val method = cls.methods.single { it.name == originalMethod.name &&
                    it.parameterTypes.map(CharSequence::toString) == originalMethod.parameterTypes.map(CharSequence::toString) &&
                    it.returnType == originalMethod.returnType }
                for (index in locations.sortedDescending()) {
                    val instruction = method.implementation!!.instructions.toList()[index] as OneRegisterInstruction
                    val register = instruction.registerA
                    method.addInstructions(index + 1, """
                        invoke-static/range {v$register .. v$register}, Lapp/geminipatch/extension/MicrogConfig;->route(Ljava/lang/String;)Ljava/lang/String;
                        move-result-object v$register
                    """.trimIndent())
                }
            }
        }
        VersionHookRegistry.logHook(
            HookId.GMS_CORE_REDIRECT,
            "DEX-Wide",
            "SUCCESS",
            "Replaced $totalReplacements occurrences of GMS strings"
        )
    }
}

/**
 * GooglePlayServicesUtil および GoogleSignatureVerifier の署名検証・可用性チェックをバイパスするパッチ
 *
 * ReVanced / Morphe クローン環境下では署名が変更されているため、公式 GMS および MicroG に対する
 * 署名検証で SERVICE_INVALID (9) が返され、アカウント切り替えや機能フラグ同期でスタックします。
 * 本パッチは署名検証および可用性チェックを SUCCESS (0) / true に短絡バイパスします。
 */
val gmsSignatureBypassPatch = bytecodePatch(
    name = "GmsCore Signature and Availability Bypass",
    description = "Google Play Services の署名不一致 (SERVICE_INVALID) や可用性チェックを常時成功 (SUCCESS / true) にバイパスします。",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox"))

    execute {
        VersionHookRegistry.requireProfile(packageMetadata)
        val pkgName = packageMetadata.packageName
        val verName = packageMetadata.versionName
        patchLogger.info("[GmsSignatureBypassPatch] Applying signature and availability bypass to $pkgName ($verName)")

        // 1. GooglePlayServicesUtil のバイパス (isGooglePlayServicesAvailable -> 0)
        val availabilitySpec = VersionHookRegistry.target(HookId.GMS_SIGNATURE_BYPASS, packageMetadata)
        val certificateSpec = VersionHookRegistry.target(HookId.GMS_CERTIFICATE_VERIFIER, packageMetadata)
        val playUtilCandidateStrings = availabilitySpec.anchorStrings
        val playUtilClasses = mutableSetOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
        for (cand in playUtilCandidateStrings) {
            playUtilClasses.addAll(classDefByStrings(cand))
        }
        patchLogger.info("[GmsSignatureBypassPatch] Found ${playUtilClasses.size} classes matching GooglePlayServicesUtil candidates")
        var patchedPlayUtilCount = 0
        fun isAvailabilityMethod(method: com.android.tools.smali.dexlib2.iface.Method): Boolean {
            val params = method.parameterTypes
            return availabilitySpec.matches(method) && params.size == 2 &&
                params[0] == "Landroid/content/Context;" && params[1] == "I" && method.returnType == "I"
        }
        for (classDef in playUtilClasses.filter { c -> c.methods.any { it.implementation != null && isAvailabilityMethod(it) } }) {
            val mutableClass = mutableClassDefBy(classDef)
            for (method in mutableClass.methods) {
                if (method.implementation == null) continue
                // isGooglePlayServicesAvailable(Context, int) -> int (0 = SUCCESS)
                val params = method.parameterTypes
                if (availabilitySpec.matches(method) && params.size == 2 &&
                    params[0] == "Landroid/content/Context;" &&
                    params[1] == "I" &&
                    method.returnType == "I") {

                    check(method.implementation!!.registerCount >= 1) { "Availability bypass requires v0" }
                    method.addInstructions(
                        0,
                        """
                            const/4 v0, 0x0
                            return v0
                        """
                    )
                    patchedPlayUtilCount++
                    patchLogger.info("[GmsSignatureBypassPatch] Patched isGooglePlayServicesAvailable in ${mutableClass.type}->${method.name}")
                }
            }
        }

        // 2. GoogleSignatureVerifier のバイパス (c(...) -> true, b(...) -> true)
        val sigVerifierClasses = classDefByStrings(certificateSpec.anchorStrings.single())
        patchLogger.info("[GmsSignatureBypassPatch] Found ${sigVerifierClasses.size} classes matching GoogleSignatureVerifier")
        var patchedSigVerifierCount = 0
        for (classDef in sigVerifierClasses.filter { c -> c.methods.any { it.implementation != null && it.returnType == "Z" } }) {
            val mutableClass = mutableClassDefBy(classDef)
            for (method in mutableClass.methods) {
                if (method.implementation == null) continue
                // boolean を返すメソッド（c(PackageInfo, boolean) や b(String)）を全て true にバイパス
                if (method.returnType == "Z") {
                    check(certificateSpec.matches(method))
                    check("${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}" in certificateSpec.methodSignatures)
                    check(method.implementation!!.registerCount >= 1) { "Certificate bypass requires v0" }
                    method.addInstructions(
                        0,
                        """
                            const/4 v0, 0x1
                            return v0
                        """
                    )
                    patchedSigVerifierCount++
                    patchLogger.info("[GmsSignatureBypassPatch] Patched GoogleSignatureVerifier method ${mutableClass.type}->${method.name}${method.parameterTypes}")
                }
            }
        }

        check(patchedPlayUtilCount == availabilitySpec.expectedMatches)
        check(patchedSigVerifierCount == certificateSpec.expectedMatches)
        VersionHookRegistry.logHook(
            HookId.GMS_SIGNATURE_BYPASS,
            "Bytecode",
            "SUCCESS",
            "Patched $patchedPlayUtilCount GooglePlayServicesUtil methods and $patchedSigVerifierCount GoogleSignatureVerifier methods"
        )
    }
}
