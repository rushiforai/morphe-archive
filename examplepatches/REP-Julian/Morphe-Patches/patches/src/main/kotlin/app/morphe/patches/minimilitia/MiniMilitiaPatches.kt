package app.morphe.patches.minimilitia

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.rawResourcePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private val MINI_MILITIA_COMPATIBILITY = Compatibility(
    name = "Mini Militia",
    packageName = "com.appsomniacs.da2",
    description = "Download: https://apkcube.com/mini-militia-war-io/com.appsomniacs.da2",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0x4E5D3B,
    targets = listOf(
        AppTarget(version = "5.6.0", isExperimental = false),
    ),
)

private const val LIB_COCOS2DCPP = "lib/arm64-v8a/libcocos2dcpp.so"
private const val LIB_MODMENU = "lib/arm64-v8a/libmodmenu.so"

private val miniMilitiaExtractNativeLibsPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val application = document.getElementsByTagName("application").item(0) as? Element
            application?.setAttribute("android:extractNativeLibs", "true")
        }
    }
}

private val miniMilitiaOverlayNativeLibPatch = rawResourcePatch {
    execute {
        val resourceStream = object {}.javaClass.getResourceAsStream("/minimilitia/libmodmenu.so")
            ?: throw IllegalStateException("Missing bundled resource: /minimilitia/libmodmenu.so")

        val targetFile = get(LIB_MODMENU, copy = false)
        targetFile.parentFile?.mkdirs()
        resourceStream.use { input ->
            targetFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
    }
}

@Suppress("unused")
val miniMilitiaLevelOneUnlocksPatch = rawResourcePatch(
    name = "Mini Militia | Level 1 Unlocks",
    description = "Unlocks Avatar, Armory, Store, Custom Games, Rewards, and Friends at level 1.",
) {
    compatibleWith(MINI_MILITIA_COMPATIBILITY)
    dependsOn(miniMilitiaExtractNativeLibsPatch)

    execute {
        MiniMilitiaNativeEditor.applyPatches(
            get(LIB_COCOS2DCPP),
            listOf(
                NativeBinaryPatch(
                    offset = 0x01dd16c8L,
                    expectedOriginalHex = "f4 37 9f 1a",
                    replacementHex = "34 00 80 52",
                    description = "Level 1 unlocks gate #1",
                ),
                NativeBinaryPatch(
                    offset = 0x01dda1c0L,
                    expectedOriginalHex = "f4 37 9f 1a",
                    replacementHex = "34 00 80 52",
                    description = "Level 1 unlocks gate #2",
                ),
                NativeBinaryPatch(
                    offset = 0x01dda5d8L,
                    expectedOriginalHex = "02 04 00 54",
                    replacementHex = "20 00 00 14",
                    description = "Level 1 unlocks branch bypass",
                ),
                NativeBinaryPatch(
                    offset = 0x01bfdad8L,
                    expectedOriginalHex = "e0 37 9f 1a",
                    replacementHex = "20 00 80 52",
                    description = "Feature unlock helper",
                ),
            ),
        )
    }
}

@Suppress("unused")
val miniMilitiaOverlayMenuPatch = bytecodePatch(
    name = "Mini Militia | Overlay Mod Menu (Experimental)",
    description = "Experimental: injects the interactive Mini Militia overlay mod menu (combat, movement, speed presets, and drone zoom).",
    default = false,
) {
    compatibleWith(MINI_MILITIA_COMPATIBILITY)
    dependsOn(miniMilitiaExtractNativeLibsPatch, miniMilitiaOverlayNativeLibPatch)
    extendWith("minimilitia/classes.dex")

    execute {
        val activityClass = mutableClassDefBy("Lcom/appsomniacs/da2/DA2Activity;")
        val onCreateMethod = activityClass.methods.first {
            it.name == "onCreate" && it.parameterTypes == listOf("Landroid/os/Bundle;")
        }
        onCreateMethod.addInstructions(
            1,
            "invoke-static {p0}, Lcom/modmenu/ModMenuOverlay;->attach(Landroid/app/Activity;)V",
        )
    }
}

@Suppress("unused")
val miniMilitiaRemoveAdsPatch = rawResourcePatch(
    name = "Mini Militia | Remove Ads",
    description = "Blocks forced interstitial ads while keeping rewarded video callbacks safe.",
) {
    compatibleWith(MINI_MILITIA_COMPATIBILITY)
    dependsOn(miniMilitiaExtractNativeLibsPatch)

    execute {
        MiniMilitiaNativeEditor.applyPatches(
            get(LIB_COCOS2DCPP),
            listOf(
                NativeBinaryPatch(
                    offset = 0x01b927a8L,
                    expectedOriginalHex = "ff 03 02 d1",
                    replacementHex = "c0 03 5f d6",
                    description = "AdsService::setupInterstitials",
                ),
                NativeBinaryPatch(
                    offset = 0x01b93448L,
                    expectedOriginalHex = "fd 7b be a9 f3 0b 00 f9",
                    replacementHex = "00 00 80 52 c0 03 5f d6",
                    description = "AdsService::isTimeForInterstitial",
                ),
                NativeBinaryPatch(
                    offset = 0x02266c40L,
                    expectedOriginalHex = "09 20 41 a9 1f 01 09 eb",
                    replacementHex = "00 00 80 52 c0 03 5f d6",
                    description = "ULAMInterstitialManager::hasLoadedInterstitials",
                ),
            ),
        )
    }
}

@Suppress("unused")
val miniMilitiaFixFacebookAndMicroGPatch = bytecodePatch(
    name = "Mini Militia | Fix Facebook Login & MicroG Support (Experimental)",
    description = "Experimental: forces CustomTab/WebView OAuth (WEB_ONLY) for Facebook login and bypasses Google Play Services signature/availability checks for MicroG/GmsCore.",
    default = false,
) {
    compatibleWith(MINI_MILITIA_COMPATIBILITY)

    execute {
        val loginBehavior = mutableClassDefBy("Lcom/facebook/login/LoginBehavior;")
        val disabledBehaviors = setOf(
            "allowsFacebookLiteAuth",
            "allowsGetTokenAuth",
            "allowsInstagramAppAuth",
            "allowsKatanaAuth",
        )
        val enabledBehaviors = setOf(
            "allowsCustomTabAuth",
            "allowsWebViewAuth",
        )
        loginBehavior.methods
            .filter { it.name in disabledBehaviors }
            .forEach { method ->
                method.addInstructions(
                    0,
                    """
                        const/4 v0, 0x0
                        return v0
                    """,
                )
            }
        loginBehavior.methods
            .filter { it.name in enabledBehaviors }
            .forEach { method ->
                method.addInstructions(
                    0,
                    """
                        const/4 v0, 0x1
                        return v0
                    """,
                )
            }

        val loginRequest = mutableClassDefByOrNull("Lcom/facebook/login/LoginClient\$Request;")
        loginRequest?.methods
            ?.firstOrNull { it.name == "getLoginBehavior" }
            ?.addInstructions(
                0,
                """
                    sget-object v0, Lcom/facebook/login/LoginBehavior;->WEB_ONLY:Lcom/facebook/login/LoginBehavior;
                    return-object v0
                """,
            )

        val fbSigValidator = mutableClassDefByOrNull("Lcom/facebook/internal/FacebookSignatureValidator;")
        fbSigValidator?.methods
            ?.firstOrNull { it.name == "validateSignature" }
            ?.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )

        val googleSignatureVerifier = mutableClassDefByOrNull(
            "Lcom/google/android/gms/common/GoogleSignatureVerifier;",
        )
        val signatureBypassMethods = setOf(
            "isGooglePublicSignedPackage",
            "isPackageGoogleSigned",
            "isUidGoogleSigned",
            "zzb",
        )
        googleSignatureVerifier?.methods
            ?.filter { it.name in signatureBypassMethods && it.returnType == "Z" }
            ?.forEach { method ->
                method.addInstructions(
                    0,
                    """
                        const/4 v0, 0x1
                        return v0
                    """,
                )
            }

        val gmsUtilLight = mutableClassDefByOrNull(
            "Lcom/google/android/gms/common/GooglePlayServicesUtilLight;",
        )
        gmsUtilLight?.methods
            ?.firstOrNull { it.name == "honorsDebugCertificates" && it.returnType == "Z" }
            ?.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        gmsUtilLight?.methods
            ?.filter { it.name == "isGooglePlayServicesAvailable" && it.returnType == "I" }
            ?.forEach { method ->
                method.addInstructions(
                    0,
                    """
                        const/4 v0, 0x0
                        return v0
                    """,
                )
            }
    }
}
