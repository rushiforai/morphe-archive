package app.ghostknow.patches.ljdownloader

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXmlOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_LJVIDEO
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val MAX_AD_VIEW = "Lcom/applovin/mediation/ads/MaxAdView;"
private const val APPLOVIN_SDK = "Lcom/applovin/sdk/AppLovinSdk;"
private const val APPLOVIN_INIT_CONFIG = "Lcom/applovin/sdk/AppLovinSdkInitializationConfiguration;"

/**
 * Remove every ad from Lj Video Downloader.
 *
 * The app (an m3u8/mp4 downloader) shows ads through the AppLovin MAX SDK:
 * a banner at the top of the two list pages and an interstitial that pops
 * ~600 ms after every download start. There is no paid tier — the ads are
 * the only gate — so removing them unlocks the whole app.
 *
 * 1. **Interstitial** — `MainActivity.h()` creates and loads the
 *    `MaxInterstitialAd` shown after a download starts. It is made to
 *    return immediately, so the ad field stays null and the display path
 *    (a null-checked `isReady()`/`showAd()`) never fires.
 *
 * 2. **Banners** — the static helper that attaches a listener and calls
 *    `MaxAdView.loadAd()` is replaced by `setVisibility(GONE)` + return, so
 *    neither list page ever loads a banner and the banner slot collapses.
 *    Both fragment layouts also mark their `MaxAdView` as gone, so no blank
 *    gap is left even before the helper runs.
 *
 * 3. **AppLovin SDK initialization** — the `AppLovinSdk.initialize(...)`
 *    block in `MainActivity.onCreate` is jumped over, so the SDK never
 *    fetches its remote config or phones home at startup.
 *
 * 4. **Manifest** — the AppLovin init provider and every ad-SDK component
 *    (AppLovin, IronSource/LevelPlay, Mintegral, Unity ad activities and
 *    services), the ad-only permissions (`AD_ID`, `ACCESS_ADSERVICES_*`)
 *    and the now-dead "Enable interstitial ads" debug switch are removed.
 *
 * All bytecode targets are located by stable string constants and
 * instruction shapes (the app is R8-obfuscated), and the patch fails fast
 * with a clear error if a shape changes.
 */
@Suppress("unused")
val disableAdsPatch = patch(
    name = "Disable ads",
    description = "Removes all ads: the download-start interstitial never loads, the list-page banners are hidden instead of loaded, the AppLovin SDK is never initialized, and the ad SDK components and permissions are dropped from the manifest.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_LJVIDEO)
    execute {
        noopInterstitialLoader()
        hideBannerInsteadOfLoading()
        skipAppLovinInitialization()
        stripAdComponentsFromManifest()
        hideBannerAdViews()
        removeInterstitialDebugSwitch()
    }
}

/**
 * 1. Make `MainActivity.h()` (create + load the download-start interstitial)
 * return immediately.
 */
private fun noopInterstitialLoader() {
    val mutableMainActivity = mutableClassDefBy("Lcom/leavjenn/m3u8downloader/MainActivity;")
    val loader = findMutableMethod(
        mutableMainActivity.methods,
        findMethod(mutableMainActivity.methods) { method ->
            method.returnType == "V" &&
                method.parameterTypes.isEmpty() &&
                method.referencesMethod("<init>", "Lcom/applovin/mediation/ads/MaxInterstitialAd;")
        },
    )
    loader.addInstructions(0, "return-void")
}

/**
 * 2. Replace the banner loader (static void method taking a `MaxAdView` and
 * calling `MaxAdView.loadAd()`) with `setVisibility(GONE)` + return.
 */
private fun hideBannerInsteadOfLoading() {
    val (classDef, method) = findClassAndMethod { candidate ->
        (candidate.second.accessFlags and AccessFlags.STATIC.value) != 0 &&
            candidate.second.returnType == "V" &&
            candidate.second.parameterTypes == listOf(MAX_AD_VIEW) &&
            candidate.second.referencesMethod("loadAd", MAX_AD_VIEW)
    } ?: throw PatchException("Could not locate the banner loader method.")
    val mutableMethod = findMutableMethod(mutableClassDefBy(classDef).methods, method)
    mutableMethod.addInstructions(
        0,
        """
        const/16 v0, 0x8
        invoke-virtual {p0, v0}, Landroid/view/View;->setVisibility(I)V
        return-void
        """.trimIndent(),
    )
}

/**
 * 3. Jump over the `AppLovinSdk.initialize(...)` block in
 * `MainActivity.onCreate` so the SDK stays dormant.
 */
private fun skipAppLovinInitialization() {
    val mutableMainActivity = mutableClassDefBy("Lcom/leavjenn/m3u8downloader/MainActivity;")
    val onCreate = mutableMainActivity.methods.firstOrNull { it.name == "onCreate" }
        ?: throw PatchException("MainActivity.onCreate not found.")
    val instructions = onCreate.instructions

    val initIndex = instructions.indexOfFirst { instruction ->
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
            (instruction.reference as? MethodReference)?.let { reference ->
                reference.definingClass == APPLOVIN_SDK && reference.name == "initialize"
            } == true
    }
    // The block starts at the `AppLovinSdkInitializationConfiguration.builder(...)`
    // call that builds the initialization configuration.
    val builderIndex = if (initIndex < 0) -1 else (initIndex downTo 0).firstOrNull { index ->
        val instruction = instructions[index]
        instruction is ReferenceInstruction &&
            instruction.opcode == Opcode.INVOKE_STATIC &&
            (instruction.reference as? MethodReference)?.let { reference ->
                reference.definingClass == APPLOVIN_INIT_CONFIG && reference.name == "builder"
            } == true
    } ?: -1
    if (initIndex < 0 || builderIndex < 0) {
        throw PatchException("Could not locate the AppLovin initialization block in MainActivity.onCreate.")
    }
    onCreate.addInstructionsWithLabels(
        builderIndex,
        "goto :ljdownloader_no_applovin",
        ExternalLabel("ljdownloader_no_applovin", instructions[initIndex + 1]),
    )
}

/**
 * 4. Remove the ad SDK components, the ad-only permissions and the
 * ad-services library from the manifest.
 */
private fun stripAdComponentsFromManifest() {
    val manifest = resourceXmlOrNull("AndroidManifest.xml")
        ?: throw PatchException("AndroidManifest.xml not found.")
    manifest.use { document ->
        val removedPrefixes = listOf(
            "com.applovin.",
            "com.ironsource.",
            "com.unity3d.ironsourceads.",
            "com.mbridge.",
            "com.unity3d.ads.adplayer.",
        )
        val removedExact = setOf(
            "com.google.android.gms.permission.AD_ID",
            "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
            "android.permission.ACCESS_ADSERVICES_AD_ID",
            "android.permission.ACCESS_ADSERVICES_TOPICS",
            "android.ext.adservices",
            "com.unity3d.services.core.configuration.AdsSdkInitializer",
        )
        // The ad-only permissions and libraries sit directly under <manifest>.
        for (element in document.elements("uses-permission").toList()) {
            if (removedExact.contains(element.attribute("android:name"))) element.remove()
        }
        for (element in document.elements("uses-library").toList()) {
            if (removedExact.contains(element.attribute("android:name"))) element.remove()
        }
        // The Unity ad SDK startup initializer is nested inside the startup provider.
        document.elementByAttributeOrNull("android:name", "com.unity3d.services.core.configuration.AdsSdkInitializer")
            ?.remove()
        val application = document.elements("application").firstOrNull()
            ?: throw PatchException("No <application> element in AndroidManifest.xml.")
        for (child in application.children.toList()) {
            val name = child.attribute("android:name") ?: continue
            if (removedExact.contains(name) || removedPrefixes.any { name.startsWith(it) }) {
                child.remove()
            }
        }
    }
}

/**
 * Mark the `MaxAdView` of both list pages as gone so no blank banner gap
 * remains.
 */
private fun hideBannerAdViews() {
    for (path in listOf("res/layout/fragment_download.xml", "res/layout/fragment_video.xml")) {
        val layout = resourceXmlOrNull(path) ?: throw PatchException("$path not found.")
        layout.use {
            val adView = it.elements("com.applovin.mediation.ads.MaxAdView").firstOrNull()
                ?: run {
                    println("debug tags in $path: " + it.root.children.joinToString { child -> child.tag })
                    throw PatchException("No MaxAdView element in $path.")
                }
            adView.setAttribute("android:visibility", "gone")
        }
    }
}

/**
 * Drop the now-dead "Enable interstitial ads" debug switch: interstitials
 * never load anymore, and the switch is not read anywhere in the app.
 */
private fun removeInterstitialDebugSwitch() {
    val settings = resourceXmlOrNull("res/xml/pref_settings.xml")
        ?: throw PatchException("res/xml/pref_settings.xml not found.")
    settings.use {
        val switch = it.elements("SwitchPreference").firstOrNull { element ->
            element.attribute("android:key") == "@string/pref_key_debug_enable_interstitial_ads"
        } ?: throw PatchException("No interstitial-ads switch in pref_settings.xml.")
        switch.remove()
    }
}

private fun findMethod(methods: Iterable<Method>, predicate: (Method) -> Boolean): Method =
    methods.firstOrNull(predicate) ?: throw PatchException("Could not locate the ad loader method.")

private fun findClassAndMethod(
    predicate: (Pair<ClassDef, Method>) -> Boolean,
): Pair<ClassDef, Method>? {
    var found: Pair<ClassDef, Method>? = null
    classDefForEach { classDef ->
        if (found != null) return@classDefForEach
        for (method in classDef.methods) {
            if (predicate(classDef to method)) {
                found = classDef to method
                return@classDefForEach
            }
        }
    }
    return found
}

private fun findMutableMethod(methods: Iterable<MutableMethod>, source: Method): MutableMethod =
    methods.firstOrNull {
        it.name == source.name &&
            it.parameterTypes == source.parameterTypes &&
            it.returnType == source.returnType
    } ?: throw PatchException("Could not re-find the matched method for patching.")

private fun Method.referencesMethod(name: String, definingClass: String): Boolean =
    implementation?.instructions
        ?.mapNotNull { instruction ->
            (instruction as? ReferenceInstruction)?.reference as? MethodReference
        }
        ?.any { it.name == name && it.definingClass == definingClass }
        ?: false
