package app.morphe.patches.google.microg

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction31c
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference
import app.morphe.patcher.StringComparisonType
import org.w3c.dom.Element

/**
 * Google アプリ（AGSA）のマニフェスト調整パッチ（表示名、Split制約解除、MicroG可視性、クラッシュレシーバー無効化）
 */
val googleAppManifestPatch = resourcePatch(
    name = "Google App Manifest Tweaks",
    description = "アプリ表示名を 'Google (Morphe)' に変更し、MicroG可視性を付与し、Split制約解除とクラッシュレシーバー無効化を行います。",
    default = true
) {
    compatibleWith("com.google.android.googlequicksearchbox")

    execute {
        VersionHookRegistry.requireProfile(packageMetadata)
        document("AndroidManifest.xml").use { document ->
            val appNode = document.getElementsByTagName("application").item(0) as? Element
            if (appNode != null) {
                // MicroG-RE (7.0.0) 向けの署名偽装用メタデータ
                val metaName = document.createElement("meta-data")
                metaName.setAttribute("android:name", "app.revanced.android.gms.SPOOFED_PACKAGE_NAME")
                metaName.setAttribute("android:value", "com.google.android.googlequicksearchbox")
                appNode.appendChild(metaName)

                val metaSig = document.createElement("meta-data")
                metaSig.setAttribute("android:name", "app.revanced.android.gms.SPOOFED_PACKAGE_SIGNATURE")
                // MicroG-RE 7.5.0 (PR #392) checks lowercase GMS_PACKAGE_SIGNATURE_SHA1.equals(appSignature)
                // and overwrites app=com.google.android.gms, breaking Google/Gemini OAuth scopes with
                // RESTRICTED_CLIENT. Uppercase hex bypasses that check while hex byte parsing stays identical.
                val spoofedSha1 = VersionHookRegistry.target(HookId.GMS_CORE_REDIRECT, packageMetadata)
                    .value("originalGoogleSha1")
                    .uppercase(java.util.Locale.ROOT)
                metaSig.setAttribute("android:value", spoofedSha1)
                appNode.appendChild(metaSig)

                val metaPkg = document.createElement("meta-data")
                metaPkg.setAttribute("android:name", "app.revanced.MICROG_PACKAGE_NAME")
                metaPkg.setAttribute("android:value", "app.revanced.android.gms")
                appNode.appendChild(metaPkg)

                // Hybrid Google Drive file picker activity (stock Drive bridge + microG fallback)
                val drivePickerActivity = document.createElement("activity")
                drivePickerActivity.setAttribute("android:name", "app.geminipatch.extension.DriveFilePickerActivity")
                drivePickerActivity.setAttribute("android:exported", "false")
                drivePickerActivity.setAttribute("android:theme", "@android:style/Theme.Translucent.NoTitleBar")
                val driveIntentFilter = document.createElement("intent-filter")
                val driveAction = document.createElement("action")
                driveAction.setAttribute("android:name", "com.google.android.apps.docs.GET_METADATA")
                val driveCategory = document.createElement("category")
                driveCategory.setAttribute("android:name", "android.intent.category.DEFAULT")
                driveIntentFilter.appendChild(driveAction)
                driveIntentFilter.appendChild(driveCategory)
                drivePickerActivity.appendChild(driveIntentFilter)
                appNode.appendChild(drivePickerActivity)
                println("[GoogleAppManifestPatch] Registered hybrid DriveFilePickerActivity for GET_METADATA")
            }

            // Android 11+ Package Visibility 対策: queries に MicroG-RE パッケージを追加
            val queriesNodes = document.getElementsByTagName("queries")
            val queriesNode = if (queriesNodes.length > 0) {
                queriesNodes.item(0) as Element
            } else {
                val q = document.createElement("queries")
                document.documentElement.appendChild(q)
                q
            }
            val pkgElem = document.createElement("package")
            pkgElem.setAttribute("android:name", "app.revanced.android.gms")
            queriesNode.appendChild(pkgElem)
            val docsPkgElem = document.createElement("package")
            docsPkgElem.setAttribute("android:name", "com.google.android.apps.docs")
            queriesNode.appendChild(docsPkgElem)
            println("[GoogleAppManifestPatch] Added app.revanced.android.gms and com.google.android.apps.docs to <queries>")

            // Exact Alarm パーミッション追加（SecurityException によるクラッシュ防止）
            val alarmPermissions = listOf(
                "android.permission.GET_ACCOUNTS",
                "app.revanced.gms.EXTENDED_ACCESS",
                "android.permission.SCHEDULE_EXACT_ALARM",
                "android.permission.USE_EXACT_ALARM"
            )
            for (perm in alarmPermissions) {
                val pElem = document.createElement("uses-permission")
                pElem.setAttribute("android:name", perm)
                document.documentElement.appendChild(pElem)
            }

            // Split APK のスタンドアロン化（単体インストール時の INSTALL_FAILED_MISSING_SPLIT エラー防止）
            val manifestElement = document.documentElement
            val androidNs = "http://schemas.android.com/apk/res/android"
            manifestElement.removeAttributeNS(androidNs, "requiredSplitTypes")
            manifestElement.removeAttributeNS(androidNs, "splitTypes")
            manifestElement.removeAttribute("android:requiredSplitTypes")
            manifestElement.removeAttribute("android:splitTypes")
            manifestElement.removeAttribute("requiredSplitTypes")
            manifestElement.removeAttribute("splitTypes")

            // splits 関連のメタデータを削除
            val metaDataNodes = document.getElementsByTagName("meta-data")
            val toRemove = mutableListOf<Element>()
            for (i in 0 until metaDataNodes.length) {
                val node = metaDataNodes.item(i) as Element
                val name = node.getAttributeNS(androidNs, "name").ifEmpty { node.getAttribute("android:name") }
                if (name == "com.android.vending.splits.required" || name == "com.android.vending.splits") {
                    toRemove.add(node)
                }
            }
            for (node in toRemove) {
                node.parentNode?.removeChild(node)
            }
            VersionHookRegistry.logHook(HookId.SPLIT_RESTRICTION_REMOVAL, "Manifest", "SUCCESS", "Removed split restrictions")

            // アプリ表示名を "Google (Morphe)" に変更
            appNode?.setAttribute("android:label", "Google (Morphe)")

            val activityNodes = document.getElementsByTagName("activity")
            for (i in 0 until activityNodes.length) {
                val act = activityNodes.item(i) as Element
                val name = act.getAttribute("android:name")
                if (name.contains("RobinEntryPointActivity")) {
                    act.setAttribute("android:label", "Gemini (Morphe)")
                }
            }

            // activity-alias のラベル更新（特に SearchActivity 等のメインランチャーアイコン）
            val aliasNodes = document.getElementsByTagName("activity-alias")
            for (i in 0 until aliasNodes.length) {
                val alias = aliasNodes.item(i) as Element
                val name = alias.getAttribute("android:name")
                if (name.contains("Robin") || name.contains("bard")) {
                    alias.setAttribute("android:label", "Gemini (Morphe)")
                } else {
                    alias.setAttribute("android:label", "Google (Morphe)")
                }
            }
            VersionHookRegistry.logHook(HookId.APP_LABEL_UPDATE, "Manifest", "SUCCESS", "Updated app and alias labels to 'Google (Morphe)'")

            // クラッシュを引き起こすブート時・更新時のレシーバーを無効化
            val receiverNodes = document.getElementsByTagName("receiver")
            var disabledReceivers = 0
            for (i in 0 until receiverNodes.length) {
                val recv = receiverNodes.item(i) as Element
                val name = recv.getAttribute("android:name")
                if (name.contains("BootOrUpdateReceiver") || name.contains("GoogleAppProcessBootOrUpdateReceiver")) {
                    recv.setAttribute("android:enabled", "false")
                    println("[GoogleAppManifestPatch] Disabled crash-prone receiver: $name")
                    disabledReceivers++
                }
            }
            println("[GoogleAppManifestPatch] Total disabled crash-prone receivers: $disabledReceivers")
        }
    }
}

/**
 * Google アプリ（AGSA）内の GMS パッケージ名および Action 名を MicroG-RE (app.revanced.android.gms) へ包括リダイレクトするバイトコードパッチ
 */
val gmsCoreBytecodePatch = bytecodePatch(
    name = "GmsCore Bytecode Redirect (MicroG RE)",
    description = "Redirects GMS package/permissions/provider references to app.revanced.android.gms. Tested with microG RE 7.3.0; the previous 7.0.0 title was not a version requirement.",
    default = true
) {
    compatibleWith("com.google.android.googlequicksearchbox")

    execute {
        VersionHookRegistry.requireProfile(packageMetadata)
        val pkgName = packageMetadata.packageName
        val verName = packageMetadata.versionName
        println("[GmsCoreBytecodePatch] Target App: $pkgName (Version: $verName)")

        val targetPrefix = "com.google.android.gms"
        val replacementPrefix = "app.revanced.android.gms"
        val vendorTarget = "com.google"
        val vendorReplacement = "app.revanced"

        // ReVanced の GmsCore support と同じ範囲だけを書き換える。
        // GMS の service action は MicroG が互換名のまま受け取るため、変更してはいけない。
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
        // These activities use namespaced actions in the installed microG
        // manifest. Binder service actions remain the original GMS names.
        for (action in listOf(
            "com.google.android.gms.common.account.CHOOSE_ACCOUNT",
            "com.google.android.gms.common.account.CHOOSE_ACCOUNT_USERTILE",
            "com.google.android.gms.auth.GOOGLE_SIGN_IN"
        )) {
            exactReplaceMap[action] = action.replace(vendorTarget, vendorReplacement)
        }
        println("[GmsCoreBytecodePatch] Loaded ${exactReplaceMap.size} safe package/permission mappings")

        // 2. 対象となる全クラスの収集 (完全一致検索)
        val targetClasses = LinkedHashSet<ClassDef>()
        for ((orig, _) in exactReplaceMap) {
            targetClasses.addAll(classDefByStrings(orig, StringComparisonType.EQUALS))
        }
        for (auth in GmsConstants.AUTHORITIES) {
            targetClasses.addAll(classDefByStrings("content://$auth", StringComparisonType.STARTS_WITH))
        }
        targetClasses.addAll(classDefByStrings("content://subscribedfeeds", StringComparisonType.STARTS_WITH))
        println("[GmsCoreBytecodePatch] Collected ${targetClasses.size} classes referencing targeted GMS strings")

        var totalReplacements = 0
        for (classDef in targetClasses) {
            val mutableClass = mutableClassDefBy(classDef)
            for (method in mutableClass.methods) {
                if (method.implementation == null) continue
                val insList = method.instructions
                for (idx in insList.indices) {
                    val ins = insList[idx]
                    if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
                        val ref = (ins as ReferenceInstruction).reference
                        if (ref is StringReference) {
                            val original = ref.string
                            var replaced: String? = exactReplaceMap[original]
                            if (replaced == null && original.startsWith("content://")) {
                                for (auth in GmsConstants.AUTHORITIES) {
                                    val prefix = "content://$auth"
                                    if (original.startsWith(prefix)) {
                                        val repAuth = auth.replace(vendorTarget, vendorReplacement)
                                        replaced = original.replace(prefix, "content://$repAuth")
                                        break
                                    }
                                }
                                if (replaced == null && original.startsWith("content://subscribedfeeds")) {
                                    replaced = "content://app.revanced.subscribedfeeds"
                                }
                            }
                            if (replaced != null && original != replaced) {
                                val reg = (ins as OneRegisterInstruction).registerA
                                val newIns = if (ins.opcode == Opcode.CONST_STRING_JUMBO) {
                                    BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, reg, ImmutableStringReference(replaced))
                                } else {
                                    BuilderInstruction21c(Opcode.CONST_STRING, reg, ImmutableStringReference(replaced))
                                }
                                method.replaceInstruction(idx, newIns)
                                totalReplacements++
                            }
                        }
                    }
                }
            }
        }
        VersionHookRegistry.logHook(
            HookId.GMS_CORE_REDIRECT,
            "DEX-Wide",
            "SUCCESS",
            "Replaced $totalReplacements occurrences of GMS strings across ${targetClasses.size} classes"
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
    compatibleWith("com.google.android.googlequicksearchbox")
    extendWith(java.util.function.Supplier {
        checkNotNull(VersionHookRegistry::class.java.classLoader.getResourceAsStream("extensions/location-fallback.bin")) {
            "Missing LocationFallback runtime extension"
        }
    })

    execute {
        VersionHookRegistry.requireProfile(packageMetadata)
        val pkgName = packageMetadata.packageName
        val verName = packageMetadata.versionName
        println("[GmsSignatureBypassPatch] Applying signature and availability bypass to $pkgName ($verName)")

        // 1. GooglePlayServicesUtil のバイパス (isGooglePlayServicesAvailable -> 0)
        val availabilitySpec = VersionHookRegistry.target(HookId.GMS_SIGNATURE_BYPASS, packageMetadata)
        val certificateSpec = VersionHookRegistry.target(HookId.GMS_CERTIFICATE_VERIFIER, packageMetadata)
        val playUtilCandidateStrings = availabilitySpec.anchorStrings
        val playUtilClasses = mutableSetOf<com.android.tools.smali.dexlib2.iface.ClassDef>()
        for (cand in playUtilCandidateStrings) {
            playUtilClasses.addAll(getAllClassesWithString(cand))
        }
        println("[GmsSignatureBypassPatch] Found ${playUtilClasses.size} classes matching GooglePlayServicesUtil candidates")
        var patchedPlayUtilCount = 0
        for (classDef in playUtilClasses) {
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
                    println("[GmsSignatureBypassPatch] Patched isGooglePlayServicesAvailable in ${mutableClass.type}->${method.name}")
                }
            }
        }

        // 2. GoogleSignatureVerifier のバイパス (c(...) -> true, b(...) -> true)
        val sigVerifierClasses = getAllClassesWithString(certificateSpec.anchorStrings.single())
        println("[GmsSignatureBypassPatch] Found ${sigVerifierClasses.size} classes matching GoogleSignatureVerifier")
        var patchedSigVerifierCount = 0
        for (classDef in sigVerifierClasses) {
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
                    println("[GmsSignatureBypassPatch] Patched GoogleSignatureVerifier method ${mutableClass.type}->${method.name}${method.parameterTypes}")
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

        // 3. GMS LocationServices (FusedLocationProviderClient) fallback for microG RE
        val locationSpec = VersionHookRegistry.requireProfile(packageMetadata).hooks[HookId.GMS_LOCATION_FALLBACK]
        if (locationSpec != null && locationSpec.enabled) {
            val locClass = getAllClassesWithString(locationSpec.anchorStrings.single()).single()
            check(locClass.type == locationSpec.className) {
                "Unexpected LocationServices client class: ${locClass.type}"
            }
            val googleApiClass = locationSpec.value("googleApiClass")
            val contextField = locationSpec.value("contextField")
            val taskImplClass = locationSpec.value("taskImplClass")
            val taskSetResultMethod = locationSpec.value("taskSetResultMethod")

            check(locClass.superclass == googleApiClass) {
                "Unexpected superclass for ${locClass.type}: ${locClass.superclass}, expected $googleApiClass"
            }
            val googleApiDef = checkNotNull(classDefByOrNull(googleApiClass)) {
                "Missing GoogleApi superclass: $googleApiClass"
            }
            check(googleApiDef.fields.any { it.name == contextField && it.type == "Landroid/content/Context;" }) {
                "Missing Context field $googleApiClass->$contextField:Landroid/content/Context;"
            }
            val taskImplDef = checkNotNull(classDefByOrNull(taskImplClass)) {
                "Missing TaskImpl class: $taskImplClass"
            }
            check(taskImplDef.methods.any { it.name == "<init>" && it.parameterTypes.isEmpty() && it.returnType == "V" }) {
                "Missing default constructor $taskImplClass-><init>()V"
            }
            check(taskImplDef.methods.any {
                it.name == taskSetResultMethod &&
                    it.parameterTypes.toList() == listOf("Ljava/lang/Object;") &&
                    it.returnType == "V"
            }) {
                "Missing setResult method $taskImplClass->$taskSetResultMethod(Ljava/lang/Object;)V"
            }

            var patchedLocationCount = 0
            val mutableLocClass = mutableClassDefBy(locClass)
            for (method in mutableLocClass.methods) {
                val impl = method.implementation ?: continue
                val sig = "${method.name}(${method.parameterTypes.joinToString("")})${method.returnType}"
                if (sig !in locationSpec.methodSignatures) continue

                val params = method.parameterTypes.toList()
                check(params.none { it == "J" || it == "D" }) {
                    "Unexpected wide parameter in ${mutableLocClass.type}->$sig"
                }
                val paramRegs = 1 + params.size
                val localRegs = impl.registerCount - paramRegs
                val isLocationRead = params.isEmpty() ||
                    params == listOf("Lcom/google/android/gms/location/LastLocationRequest;") ||
                    params == listOf("Lcom/google/android/gms/location/CurrentLocationRequest;")

                if (isLocationRead) {
                    check(localRegs in 2..15) {
                        "Unexpected local register count ($localRegs) in ${mutableLocClass.type}->$sig"
                    }
                    method.addInstructions(
                        0,
                        """
                            iget-object v1, p0, $googleApiClass->$contextField:Landroid/content/Context;
                            invoke-static {v1}, Lapp/geminipatch/extension/LocationFallback;->getLastKnownLocation(Landroid/content/Context;)Landroid/location/Location;
                            move-result-object v1
                            new-instance v0, $taskImplClass
                            invoke-direct {v0}, $taskImplClass-><init>()V
                            invoke-virtual {v0, v1}, $taskImplClass->$taskSetResultMethod(Ljava/lang/Object;)V
                            return-object v0
                        """
                    )
                } else {
                    check(localRegs >= 2) {
                        "Location update stub requires v0..v1 in ${mutableLocClass.type}->$sig"
                    }
                    method.addInstructions(
                        0,
                        """
                            new-instance v0, $taskImplClass
                            invoke-direct {v0}, $taskImplClass-><init>()V
                            const/4 v1, 0x0
                            invoke-virtual {v0, v1}, $taskImplClass->$taskSetResultMethod(Ljava/lang/Object;)V
                            return-object v0
                        """
                    )
                }
                patchedLocationCount++
                println("[GmsSignatureBypassPatch] Patched LocationServices method ${mutableLocClass.type}->$sig")
            }
            check(patchedLocationCount == locationSpec.expectedMatches) {
                "Expected ${locationSpec.expectedMatches} LocationServices methods in ${mutableLocClass.type}; patched $patchedLocationCount"
            }
            VersionHookRegistry.logHook(
                HookId.GMS_LOCATION_FALLBACK,
                "Bytecode",
                "SUCCESS",
                "Patched $patchedLocationCount FusedLocationProviderClient methods in ${mutableLocClass.type} with LocationFallback"
            )
        }

        // 4. In-app Google Drive file picker redirect (stock Drive GetMetadataActivity rejects re-signed callers)
        val drivePickerClasses = getAllClassesWithString("com.google.android.apps.docs.GET_METADATA")
        if (drivePickerClasses.isNotEmpty()) {
            check(drivePickerClasses.size == 1) {
                "Expected 1 Drive picker helper class, found ${drivePickerClasses.map { it.type }}"
            }
            val driveClass = mutableClassDefBy(drivePickerClasses.single())
            val clonePackage = "${packageMetadata.packageName}.morphe"
            var patchedAvailability = 0
            var patchedIntentPkg = 0
            for (method in driveClass.methods) {
                val impl = method.implementation ?: continue
                val params = method.parameterTypes.toList()
                if (params == listOf("Landroid/content/Context;") && method.returnType == "I") {
                    check(impl.registerCount >= 1) {
                        "Drive availability bypass requires v0 in ${driveClass.type}->${method.name}"
                    }
                    method.addInstructions(
                        0,
                        """
                            const/4 v0, 0x4
                            return v0
                        """
                    )
                    patchedAvailability++
                    println("[GmsSignatureBypassPatch] Patched Drive availability check ${driveClass.type}->${method.name}")
                    continue
                }
                val insList = method.instructions
                val hasGetMetadata = insList.any { ins ->
                    (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) &&
                        ((ins as? ReferenceInstruction)?.reference as? StringReference)?.string == "com.google.android.apps.docs.GET_METADATA"
                }
                if (hasGetMetadata) {
                    for (idx in insList.indices) {
                        val ins = insList[idx]
                        if (ins.opcode == Opcode.CONST_STRING || ins.opcode == Opcode.CONST_STRING_JUMBO) {
                            val ref = (ins as ReferenceInstruction).reference
                            if (ref is StringReference && ref.string == "com.google.android.apps.docs") {
                                val reg = (ins as OneRegisterInstruction).registerA
                                val newRef = ImmutableStringReference(clonePackage)
                                val newIns = if (ins.opcode == Opcode.CONST_STRING_JUMBO) {
                                    BuilderInstruction31c(Opcode.CONST_STRING_JUMBO, reg, newRef)
                                } else {
                                    BuilderInstruction21c(Opcode.CONST_STRING, reg, newRef)
                                }
                                method.replaceInstruction(idx, newIns)
                                patchedIntentPkg++
                                println("[GmsSignatureBypassPatch] Redirected Drive picker package in ${driveClass.type}->${method.name} to $clonePackage")
                            }
                        }
                    }
                }
            }
            check(patchedAvailability == 1) {
                "Expected 1 Drive availability method in ${driveClass.type}; patched $patchedAvailability"
            }
            check(patchedIntentPkg == 1) {
                "Expected 1 Drive picker package string in ${driveClass.type}; patched $patchedIntentPkg"
            }
        }
    }
}
