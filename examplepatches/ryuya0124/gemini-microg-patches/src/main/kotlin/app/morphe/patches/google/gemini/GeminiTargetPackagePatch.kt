package app.morphe.patches.google.gemini

import app.morphe.patches.google.common.patchLogger
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patches.google.common.geminiClonePermissionSupport
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.replaceStrings
import app.morphe.patcher.string
import app.morphe.patcher.StringComparisonType
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry

import app.morphe.patches.google.microg.microgPackage
import app.morphe.patches.google.microg.microgProviderPatch
import app.morphe.patches.google.microg.microgAuto
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val STOCK_GMS = "com.google.android.gms"
private const val GOOGLE_CLONE = "com.google.android.googlequicksearchbox.morphe"

/** PackageManager must be allowed to see the same clone targeted by the DEX patch. */
private val geminiPackageVisibilityPatch = app.morphe.patcher.patch.resourcePatch {
    dependsOn(microgProviderPatch)
    execute {
        val profile = VersionHookRegistry.requireProfile(packageMetadata)
        document("AndroidManifest.xml").use { doc ->
            val manifest = doc.documentElement
            val androidNs = "http://schemas.android.com/apk/res/android"
            val application = doc.getElementsByTagName("application").item(0) as org.w3c.dom.Element
            val stamp = doc.createElement("meta-data")
            stamp.setAttributeNS(androidNs, "android:name", "app.geminipatch.MPP_VERSION")
            stamp.setAttributeNS(androidNs, "android:value", app.morphe.patches.google.common.MPP_VERSION)
            application.appendChild(stamp)

            // The launcher finishes after handing off to a separate task in the Google app.
            // Keep the conversation in Recents and discard the empty launcher task.
            val entryName = requireNotNull(profile.hooks.getValue(HookId.GEMINI_TARGET_REDIRECT).className)
                .removePrefix("L").removeSuffix(";").replace('/', '.')
            val activities = application.getElementsByTagName("activity")
            val entry = (0 until activities.length)
                .map { activities.item(it) as org.w3c.dom.Element }
                .single { it.getAttributeNS(androidNs, "name") == entryName }
            entry.setAttributeNS(androidNs, "android:excludeFromRecents", "true")
            entry.setAttributeNS(androidNs, "android:autoRemoveFromRecents", "true")
            val queries = (0 until manifest.childNodes.length)
                .map { manifest.childNodes.item(it) }
                .filterIsInstance<org.w3c.dom.Element>().singleOrNull { it.tagName == "queries" }
                ?: doc.createElement("queries").also { manifest.appendChild(it) }
            val visible = (0 until queries.childNodes.length)
                .map { queries.childNodes.item(it) }
                .filterIsInstance<org.w3c.dom.Element>().filter { it.tagName == "package" }
                .map { it.getAttributeNS(androidNs, "name") }
            for (target in (if (microgAuto()) listOf(GOOGLE_CLONE, "app.revanced.android.gms", "app.morphe.android.gms") else listOf(GOOGLE_CLONE, microgPackage()))) {
                if (target !in visible) {
                    queries.appendChild(doc.createElement("package").also {
                        it.setAttributeNS(androidNs, "android:name", target)
                    })
                }
            }
        }
    }
}

/**
 * Gemini アプリが呼び出す Google アプリのパッケージ名をクローン版（.morphe）へ変更するパッチ
 */
val geminiTargetPackagePatch = bytecodePatch(
    name = "Gemini Redirect to Cloned Google App",
    description = "Gemini アプリからの連携先 Google アプリをクローン版（com.google.android.googlequicksearchbox.morphe）へリダイレクトします。",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.apps.bard"))
    dependsOn(geminiPackageVisibilityPatch, geminiClonePermissionSupport)
    extendWith(java.util.function.Supplier { checkNotNull(VersionHookRegistry::class.java.classLoader.getResourceAsStream("extensions/auto/provider.bin")) })
    extendWith(java.util.function.Supplier {
        checkNotNull(VersionHookRegistry::class.java.classLoader.getResourceAsStream("extensions/patch-pair.bin"))
    })

    execute {
        VersionHookRegistry.requireProfile(packageMetadata)
        val pkgName = packageMetadata.packageName
        val verName = packageMetadata.versionName
        patchLogger.info("[GeminiTargetPatch] Target App: $pkgName (Version: $verName)")

        val targetPackage = "com.google.android.googlequicksearchbox"

        val targetSpec = VersionHookRegistry.getTargetSpec(HookId.GEMINI_TARGET_REDIRECT, pkgName, verName)
        val searchPackage = targetSpec.anchorStrings.single()

        check(searchPackage == targetPackage) { "Unexpected Gemini target anchor: $searchPackage" }

        // One indexed pass; only classes with a matching const-string become mutable.
        // The launcher initializes its own GMS clients before handing off to the Google app.
        // Only route endpoints. Preserve Binder descriptors, extras and config namespace keys.
        val endpoints = listOf(STOCK_GMS, "$STOCK_GMS.phenotype", "$STOCK_GMS.phenotype.service.START",
            "$STOCK_GMS.clearcut.service.START")
        val uri = "content://$STOCK_GMS.phenotype"
        val filters = (endpoints + targetPackage).map { string(it) } +
            string(uri, StringComparisonType.STARTS_WITH)
        var handoffs = 0
        val dynamic = mutableListOf<Pair<com.android.tools.smali.dexlib2.iface.Method, Int>>()
        val totalReplacements = replaceStrings(filters) { method, index, value ->
            val replacement = when {
                value == targetPackage -> {
                    handoffs++
                    GOOGLE_CLONE
                }
                value in endpoints || value == uri || value.startsWith("$uri/") ->
                    value.replaceFirst(STOCK_GMS, microgPackage())
                else -> null
            }
            if (microgAuto() && replacement?.contains("app.revanced") == true) dynamic += method to index
            replacement
        }
        if (microgAuto()) {
            for (method in dynamic.map { it.first }.distinct()) {
                val owner = mutableClassDefBy(classDefBy(method.definingClass))
                val target = owner.methods.single { it.name == method.name && it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString) && it.returnType == method.returnType }
                for (index in dynamic.filter { it.first == method }.map { it.second }.sortedDescending()) {
                    val register = (target.implementation!!.instructions.toList()[index] as OneRegisterInstruction).registerA
                    target.addInstructions(index + 1, "invoke-static/range {v$register .. v$register}, Lapp/geminipatch/extension/MicrogConfig;->route(Ljava/lang/String;)Ljava/lang/String;\nmove-result-object v$register")
                }
            }
            val app = mutableClassDefBy(classDefBy("Lcom/google/android/apps/bard/Bard_Application;"))
            app.methods.single { it.name == "onCreate" && it.parameterTypes.isEmpty() }.addInstructions(0, "invoke-static/range {p0 .. p0}, Lapp/geminipatch/extension/MicrogConfig;->install(Landroid/content/Context;)V")
        }
        check(handoffs == targetSpec.expectedMatches) { "Unexpected Gemini target count: $handoffs" }
        check(totalReplacements > handoffs) { "No Gemini GMS endpoints found" }
        val launcher = mutableClassDefBy(checkNotNull(classDefByOrNull(requireNotNull(targetSpec.className))))
        val onCreate = launcher.methods.single { targetSpec.matches(it) }
        onCreate.addInstructions(0, "invoke-static/range {p0 .. p0}, Lapp/geminipatch/extension/PatchPair;->check(Landroid/app/Activity;)V")
        VersionHookRegistry.logHook(
            HookId.GEMINI_TARGET_REDIRECT,
            "DEX-Wide",
            "SUCCESS",
            "Replaced $totalReplacements occurrences"
        )
    }
}

/**
 * Gemini アプリ（com.google.android.apps.bard）の Split APK 制約を解除しスタンドアロン化するパッチ
 */
val geminiStandalonePatch = app.morphe.patcher.patch.resourcePatch(
    name = "Gemini Standalone Support",
    description = "Geminiのsplit APK制約を除去します。Gemini本体機能には別途クローン版Googleアプリが必要です。",
    default = true
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.apps.bard"))

    execute {
        VersionHookRegistry.requireProfile(packageMetadata)
        val pkgName = packageMetadata.packageName
        val verName = packageMetadata.versionName
        patchLogger.info("[GeminiStandalonePatch] Target App: $pkgName (Version: $verName)")

        // The density split owns the original error-screen logo. A base-only APK
        // must still render genuine missing/outdated-Google errors without crashing.
        VersionHookRegistry.requireProfile(packageMetadata).hooks[HookId.GEMINI_ERROR_LOGO_FALLBACK]?.let { spec ->
            document("res/values/styles.xml").use { doc ->
                val styles = doc.getElementsByTagName("style")
                var changed = 0
                for (i in 0 until styles.length) {
                    val style = styles.item(i) as org.w3c.dom.Element
                    if (style.getAttribute("name") != spec.value("style")) continue
                    val items = style.getElementsByTagName("item")
                    for (j in 0 until items.length) {
                        val item = items.item(j) as org.w3c.dom.Element
                        if (item.getAttribute("name") == spec.value("attribute")) {
                            item.textContent = spec.value("fallback")
                            changed++
                        }
                    }
                }
                check(changed == spec.expectedMatches) { "Unexpected Gemini error-logo count: $changed" }
            }
        }

        document("AndroidManifest.xml").use { document ->
            val manifestElement = document.documentElement
            val androidNs = "http://schemas.android.com/apk/res/android"
            manifestElement.removeAttributeNS(androidNs, "requiredSplitTypes")
            manifestElement.removeAttributeNS(androidNs, "splitTypes")
            manifestElement.removeAttribute("android:requiredSplitTypes")
            manifestElement.removeAttribute("android:splitTypes")
            manifestElement.removeAttribute("requiredSplitTypes")
            manifestElement.removeAttribute("splitTypes")

            val metaDataNodes = document.getElementsByTagName("meta-data")
            val toRemove = mutableListOf<org.w3c.dom.Element>()
            for (i in 0 until metaDataNodes.length) {
                val node = metaDataNodes.item(i) as org.w3c.dom.Element
                val name = node.getAttributeNS(androidNs, "name").ifEmpty { node.getAttribute("android:name") }
                if (name == "com.android.vending.splits.required" || name == "com.android.vending.splits") {
                    toRemove.add(node)
                }
            }
            for (node in toRemove) {
                node.parentNode?.removeChild(node)
            }
            VersionHookRegistry.logHook(HookId.SPLIT_RESTRICTION_REMOVAL, "Manifest", "SUCCESS", "Removed Gemini split restrictions")
        }
    }
}
