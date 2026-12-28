package app.template.patches.appkiller

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.string
import app.template.patches.shared.Constants.COMPATIBILITY_APP_KILLER
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private var menuRateUsId: Long? = null

private val removeAdsResourcePatch = resourcePatch(default = false) {
    compatibleWith(COMPATIBILITY_APP_KILLER)

    execute {
        menuRateUsId = resourceIds.getOrNull(ResourceType.ID, "menu_rate_us")
            ?: throw IllegalStateException("Required resource id @id/menu_rate_us was not found.")

        document("res/layout/activity_result.xml").use { resultLayout ->
            listOf("cv_ad_container", "fl_ad_container").forEach { id ->
                val container = resultLayout.findViewByAndroidId(id)
                container.setAttribute("android:visibility", "gone")
                container.setAttribute("android:layout_width", "0dp")
                container.setAttribute("android:layout_height", "0dp")
            }
        }

        document("res/menu/toolbar_home.xml").use { menu ->
            val rateItem = menu.getElementsByTagName("item").let { items ->
                (0 until items.length)
                    .mapNotNull { items.item(it) as? org.w3c.dom.Element }
                    .firstOrNull { it.getAttribute("android:id") == "@id/menu_rate_us" }
            } ?: throw IllegalStateException("Required toolbar menu item @id/menu_rate_us was not found.")
            rateItem.setAttribute("android:visible", "false")
        }

        listOf(
            "res/layout/view_admob_ad_unified1.xml",
            "res/layout/view_admob_ad_unified_big.xml",
        ).forEach { path ->
            document(path).use { layout ->
                layout.documentElement.setAttribute("android:visibility", "gone")
                layout.documentElement.setAttribute("android:layout_width", "0dp")
                layout.documentElement.setAttribute("android:layout_height", "0dp")
            }
        }
    }
}

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Strip all ads",
    description = "Disables App Killer ads, cross-promotion, and upgrade and rating prompts.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APP_KILLER)
    dependsOn(removeAdsResourcePatch)

    execute {
        listOf(
            mobileAdsInitializeFingerprint(),
            mobileAdsInitializeWithCallbackFingerprint(),
            bannerAndNativeAdLoaderFingerprint(),
            nativeAdRequestFingerprint(),
            *interstitialLoaderFingerprints().toTypedArray(),
        ).forEach { fingerprint ->
            fingerprint.method.addInstructions(0, "return-void")
        }

        cleanPhoneClickFingerprint().method.addInstructions(0, "return-void")
        cleanPromoUpdaterFingerprint().method.addInstructions(0, "return-void")
        premiumDialogFingerprint().method.addInstructions(0, "return-void")

        val appOpenAdLoadMethod = appOpenAdLoadFingerprint().method
        val appOpenAdLoadIndexes = appOpenAdLoadMethod.implementation?.instructions
            ?.mapIndexedNotNull { index, instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference
                if (reference is MethodReference &&
                    reference.definingClass == "Lcom/google/android/gms/ads/appopen/AppOpenAd;" &&
                    reference.name == "load"
                ) {
                    index
                } else {
                    null
                }
            }
            .orEmpty()
        check(appOpenAdLoadIndexes.size == 1) {
            "Expected one Google App Open ad load call, found ${appOpenAdLoadIndexes.size}."
        }
        appOpenAdLoadMethod.addInstructions(appOpenAdLoadIndexes.single(), "return-void")

        resultFeedbackDialogFingerprint().method.addInstructions(0, "return-void")

        val rateUsMenuMethod = rateUsMenuClickFingerprint().method
        val rateUsInstructions = rateUsMenuMethod.implementation?.instructions?.toList()
            ?: throw IllegalStateException("MainA menu click handler has no implementation.")
        val rateUsFieldMatches = rateUsInstructions.indices.filter { index ->
            val reference = (rateUsInstructions[index] as? ReferenceInstruction)?.reference
            reference is FieldReference && reference.name == "menu_rate_us"
        }
        val rateUsLoadIndex = when (rateUsFieldMatches.size) {
            1 -> rateUsFieldMatches.single()
            0 -> {
                val resolvedMenuRateUsId = menuRateUsId
                    ?: throw IllegalStateException("menu_rate_us resource id was not resolved before bytecode patching.")
                rateUsInstructions.indices.singleOrNull { index ->
                    (rateUsInstructions[index] as? WideLiteralInstruction)?.wideLiteral == resolvedMenuRateUsId
                } ?: throw IllegalStateException(
                    "Could not uniquely locate the inlined Rate us menu item id ($resolvedMenuRateUsId) in MainA.onMenuItemClick.",
                )
            }
            else -> throw IllegalStateException(
                "Expected one menu_rate_us field reference in MainA.onMenuItemClick, found ${rateUsFieldMatches.size}.",
            )
        }
        val rateUsBranchIndex = (rateUsLoadIndex + 1..minOf(rateUsLoadIndex + 2, rateUsInstructions.lastIndex))
            .firstOrNull { index ->
                val opcode = rateUsInstructions[index].opcode
                if (opcode == Opcode.IF_NE) return@firstOrNull true
                check(
                    opcode == Opcode.CONST_4 ||
                        opcode == Opcode.MOVE ||
                        opcode == Opcode.MOVE_FROM16 ||
                        opcode == Opcode.MOVE_16,
                ) {
                    "Unexpected instruction $opcode between menu_rate_us load and IF_NE in MainA.onMenuItemClick."
                }
                false
            }
            ?: throw IllegalStateException("Could not locate the Rate us menu IF_NE branch immediately after the id load.")
        rateUsMenuMethod.addInstructions(
            rateUsBranchIndex + 1,
            "const/4 v0, 0x1\nreturn v0",
        )

        val menuMethod = homeMenuFingerprint().method
        val inflateIndex = menuMethod.implementation?.instructions?.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is MethodReference &&
                reference.definingClass == "Landroid/view/MenuInflater;" &&
                reference.name == "inflate"
        } ?: -1
        check(inflateIndex >= 0) {
            "Could not locate toolbar menu inflation in MainA.onCreateOptionsMenu."
        }
        menuMethod.addInstructions(inflateIndex + 1, "const/4 v0, 0x1\nreturn v0")

        val splashMethod = splashStartupFingerprint().method
        val splashInstructions = splashMethod.implementation?.instructions?.toList()
            ?: throw IllegalStateException("Splash startup method has no implementation.")
        val timeoutIndex = splashInstructions.indices.singleOrNull { index ->
            (splashInstructions[index] as? WideLiteralInstruction)?.wideLiteral == 0x19bcL
        } ?: throw IllegalStateException("Could not uniquely locate the splash ad timeout.")
        val timeoutRegister = (splashInstructions[timeoutIndex] as? OneRegisterInstruction)?.registerA
            ?: throw IllegalStateException("Splash timeout does not write a single register.")
        check(timeoutRegister < 16) {
            "Splash timeout register v$timeoutRegister cannot be encoded with const-wide/16."
        }
        val consentRequestIndex = splashInstructions.indexOfFirst { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is MethodReference && isSplashConsentCall(reference)
        }
        check(consentRequestIndex >= 0) {
            "Could not locate the splash consent-info request."
        }
        val consentSetupIndex = splashInstructions.subList(0, consentRequestIndex)
            .indexOfLast { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference
                reference is MethodReference &&
                    reference.definingClass == "Landroid/content/Context;" &&
                    reference.name == "getApplicationContext"
            }
        check(consentSetupIndex >= 0) {
            "Could not locate the start of splash consent initialization."
        }
        check(timeoutIndex < consentSetupIndex) {
            "Expected splash ad timeout (index $timeoutIndex) before consent initialization (index $consentSetupIndex)."
        }
        val afterTimeout = splashInstructions.getOrNull(timeoutIndex + 1) as? BuilderInstruction
        check(afterTimeout == null || afterTimeout.location.labels.isEmpty()) {
            "Cannot safely replace splash ad timeout because a branch targets the next instruction."
        }
        splashMethod.addInstructions(consentSetupIndex, "return-void")
        splashMethod.replaceInstruction(
            timeoutIndex,
            "const-wide/16 v$timeoutRegister, 0x32",
        )

        val splashFallbackMethod = splashFallbackFingerprint().method
        val fallbackInstructions = splashFallbackMethod.implementation?.instructions?.toList()
            ?: throw IllegalStateException("Splash fallback callback has no implementation.")
        val splashRouteBranchIndexes = fallbackInstructions.indices.filter { branchIndex ->
            if (fallbackInstructions[branchIndex].opcode != Opcode.IF_EQZ) {
                return@filter false
            }

            var instructionIndex = branchIndex + 1
            var routeFound = false
            while (instructionIndex < fallbackInstructions.size &&
                instructionIndex <= branchIndex + 5
            ) {
                val instruction = fallbackInstructions[instructionIndex]
                val reference = (instruction as? ReferenceInstruction)?.reference
                if (reference is MethodReference &&
                    reference.definingClass == splashActivity &&
                    reference.returnType == "V" &&
                    reference.parameterTypes == listOf("Z")
                ) {
                    routeFound = true
                    break
                }

                val opcode = instruction.opcode
                if (opcode == Opcode.IF_EQ ||
                    opcode == Opcode.IF_NE ||
                    opcode == Opcode.IF_LT ||
                    opcode == Opcode.IF_GE ||
                    opcode == Opcode.IF_GT ||
                    opcode == Opcode.IF_LE ||
                    opcode == Opcode.IF_NEZ ||
                    opcode == Opcode.IF_LTZ ||
                    opcode == Opcode.IF_GEZ ||
                    opcode == Opcode.IF_GTZ ||
                    opcode == Opcode.IF_LEZ ||
                    opcode == Opcode.GOTO ||
                    opcode == Opcode.GOTO_16 ||
                    opcode == Opcode.GOTO_32 ||
                    opcode == Opcode.RETURN ||
                    opcode == Opcode.RETURN_WIDE ||
                    opcode == Opcode.RETURN_OBJECT ||
                    opcode == Opcode.RETURN_VOID
                ) {
                    break
                }
                instructionIndex++
            }

            routeFound
        }
        check(splashRouteBranchIndexes.size == 2) {
            "Expected two splash ad-readiness fallback branches, found ${splashRouteBranchIndexes.size}."
        }
        splashRouteBranchIndexes.sortedDescending().forEach { branchIndex ->
            val branchRegister = (fallbackInstructions[branchIndex] as? OneRegisterInstruction)?.registerA
                ?: throw IllegalStateException("Splash ad-readiness branch has no condition register.")
            check(branchRegister < 16) {
                "Splash branch register v$branchRegister cannot be encoded with const/4."
            }
            splashFallbackMethod.addInstructions(
                branchIndex,
                "const/4 v$branchRegister, 0x1",
            )
        }
    }
}

private const val mainActivity = "Lcom/killapps/closeapps/closerunningapps/main/MainA;"
private const val resultActivity = "Lcom/killapps/closeapps/closerunningapps/main/ResultA;"
private const val splashActivity = "Lcom/killapps/closeapps/closerunningapps/main/SplashA;"

private fun isSplashConsentCall(reference: MethodReference): Boolean =
    (reference.definingClass == "Lcom/google/android/ump/ConsentInformation;" &&
        reference.name == "requestConsentInfoUpdate") ||
        (reference.definingClass == "Lcom/wifi/adsdk/GoogleMobileAdsConsentManager;" &&
            reference.name == "gatherConsent")

private fun mobileAdsInitializeFingerprint() = Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "initialize",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

private fun mobileAdsInitializeWithCallbackFingerprint() = Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "initialize",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/google/android/gms/ads/initialization/OnInitializationCompleteListener;",
    ),
)

private fun bannerAndNativeAdLoaderFingerprint() = Fingerprint(
    returnType = "V",
    custom = { method, _ ->
        val params = method.parameterTypes
        if (params.size < 4 ||
            params[0].toString() != "Landroid/app/Activity;" ||
            params[1].toString() != "Landroid/widget/FrameLayout;" ||
            params[2].toString() != "Ljava/lang/String;" ||
            !params.drop(3).all { it.toString().startsWith("L") }
        ) {
            false
        } else {
            val methodCalls = method.implementation?.instructions
                ?.mapNotNull { (it as? ReferenceInstruction)?.reference as? MethodReference }
                .orEmpty()
            val delegatesToAdManager = methodCalls.any {
                it.definingClass == "Lcom/wifi/adsdk/WiFiADManager;" && it.name == "loadAd"
            }
            val hasInlinedConfigLookup =
                methodCalls.any { it.definingClass == "Landroid/text/TextUtils;" && it.name == "isEmpty" } &&
                    methodCalls.any { it.definingClass == "Ljava/util/ArrayList;" && it.name == "get" } &&
                    methodCalls.any { it.definingClass == "Ljava/lang/String;" && it.name == "equals" }
            delegatesToAdManager || hasInlinedConfigLookup
        }
    },
)

private fun nativeAdRequestFingerprint() = Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/AdLoader\$Builder;",
            name = "forNativeAd",
        ),
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/AdLoader\$Builder;",
            name = "withNativeAdOptions",
        ),
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/AdLoader\$Builder;",
            name = "withAdListener",
        ),
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/AdLoader;",
            name = "loadAd",
        ),
    ),
)

private fun interstitialLoaderFingerprints() = listOf(
    "ca-app-pub-8364346218942106/3337780982",
    "ca-app-pub-8364346218942106/5633585881",
    "ca-app-pub-8364346218942106/8259749224",
    "ca-app-pub-8364346218942106/3853636367",
    "ca-app-pub-8364346218942106/7293671008",
).map { adUnitId ->
    Fingerprint(
        returnType = "V",
        parameters = emptyList(),
        filters = listOf(
            string(adUnitId),
            methodCall(
                definingClass = "Lcom/google/android/gms/ads/interstitial/InterstitialAd;",
                name = "load",
            ),
        ),
    )
}

private fun appOpenAdLoadFingerprint() = Fingerprint(
    returnType = "V",
    filters = listOf(
        string("ca-app-pub-8364346218942106/6545572255"),
        methodCall(
            definingClass = "Lcom/google/android/gms/ads/appopen/AppOpenAd;",
            name = "load",
        ),
    ),
)

private fun cleanPhoneClickFingerprint() = Fingerprint(
    definingClass = mainActivity,
    name = "onCleanPhoneClick",
    returnType = "V",
    parameters = listOf("Landroid/view/View;"),
)

private fun cleanPromoUpdaterFingerprint() = Fingerprint(
    returnType = "V",
    filters = listOf(
        string("com.cleanmyphone.cleanmyandroid.freeupspace"),
        string("pro_num"),
    ),
)

private fun premiumDialogFingerprint() = Fingerprint(
    definingClass = mainActivity,
    returnType = "V",
    filters = listOf(
        string("close_apps_premium"),
        string("close_apps_pro"),
    ),
)

private fun resultFeedbackDialogFingerprint() = Fingerprint(
    definingClass = resultActivity,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        string("restore_times"),
        methodCall(
            definingClass = "Landroid/view/LayoutInflater;",
            name = "inflate",
        ),
        methodCall(
            definingClass = "Landroid/app/Dialog;",
            name = "show",
        ),
    ),
)

private fun rateUsMenuClickFingerprint() = Fingerprint(
    definingClass = mainActivity,
    name = "onMenuItemClick",
    returnType = "Z",
    parameters = listOf("Landroid/view/MenuItem;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/MenuItem;",
            name = "getItemId",
        ),
    ),
)

private fun homeMenuFingerprint() = Fingerprint(
    definingClass = mainActivity,
    name = "onCreateOptionsMenu",
    returnType = "Z",
    parameters = listOf("Landroid/view/Menu;"),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/view/MenuInflater;",
            name = "inflate",
        ),
    ),
)

private fun splashStartupFingerprint() = Fingerprint(
    definingClass = splashActivity,
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Landroid/os/Handler;",
            name = "postDelayed",
        ),
        methodCall(
            definingClass = "Ljava/lang/System;",
            name = "currentTimeMillis",
        ),
    ),
    custom = { method, _ ->
        method.implementation?.instructions?.any { instruction ->
            val reference = (instruction as? ReferenceInstruction)?.reference
            reference is MethodReference && isSplashConsentCall(reference)
        } == true
    },
)

private fun splashFallbackFingerprint() = Fingerprint(
    name = "run",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(
        methodCall(
            definingClass = "Ljava/util/concurrent/atomic/AtomicBoolean;",
            name = "get",
        ),
        methodCall(
            definingClass = "Landroid/app/Activity;",
            name = "getApplication",
        ),
        methodCall(
            definingClass = "Landroid/os/Handler;",
            name = "postDelayed",
        ),
    ),
    custom = { method, _ ->
        method.parameterTypes.isEmpty() &&
            method.implementation?.instructions?.any { instruction ->
                val reference = (instruction as? ReferenceInstruction)?.reference
                reference is MethodReference &&
                    reference.definingClass == splashActivity &&
                    reference.returnType == "V" &&
                    reference.parameterTypes == listOf("Z")
            } == true
    },
)

private fun org.w3c.dom.Document.findViewByAndroidId(id: String): org.w3c.dom.Element {
    val elements = getElementsByTagName("*")
    for (index in 0 until elements.length) {
        val element = elements.item(index) as? org.w3c.dom.Element ?: continue
        if (element.getAttribute("android:id") == "@+id/$id" ||
            element.getAttribute("android:id") == "@id/$id"
        ) {
            return element
        }
    }

    throw IllegalStateException("Required ad container @id/$id was not found.")
}
