package dev.vortexnode.sbrowserx.patches.webapk

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.vortexnode.sbrowserx.patches.core.sbrowserXCorePatch
import dev.vortexnode.sbrowserx.shared.Constants.COMPATIBILITY_SBROWSER
import dev.vortexnode.sbrowserx.shared.findMethodOrThrow

private const val WEB_APK_HELPER_CLASS =
    "Lcom/sec/android/app/sbrowser/webapp/WebApkHelper;"
private const val TIN_APK_SIGNATURE_CHECKER_CLASS =
    "Lcom/sec/terrace/browser/webapps/installer/TinApkSignatureChecker;"
private const val TAB_CLASS =
    "Lcom/sec/android/app/sbrowser/tab/Tab;"
private const val TAB_EVENT_HANDLER_CLASS =
    "Lcom/sec/android/app/sbrowser/sbrowser_tab/TabEventHandler;"
private const val WEBAPP_ACTIVITY_CLASS =
    "Lcom/sec/android/app/sbrowser/webapp/WebappActivity;"
private const val WEBAPP_SPLASH_CONTROLLER_CLASS =
    "Lcom/sec/android/app/sbrowser/webapp/WebappSplashController;"
private const val ADD_TO_MENU_CLASS =
    "Lcom/sec/android/app/sbrowser/main_view/menu/AddToMenu;"
private const val BITMAP_HELPER_CLASS =
    "Lorg/chromium/ui/gfx/BitmapHelper;"
private const val WEB_APK_UPDATE_MANAGER_JNI_CLASS =
    "Lcom/sec/terrace/browser/webapps/TerraceWebApkUpdateManagerJni;"
private const val WEBAPP_MANAGER_CLASS =
    "Lcom/sec/android/app/sbrowser/webapp/WebappManager;"
private const val TERRACE_WEB_APK_VALIDATOR_CLASS =
    "Lcom/sec/terrace/browser/webapps/TerraceWebApkValidator;"

@Suppress("unused")
val unlockWebApkPatch = bytecodePatch(
    name = "Install Web Apps (WebAPK)",
    description = "Enables installing websites as standalone Android WebAPK apps locally without Samsung signature or Samsung WebAPK servers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SBROWSER)
    dependsOn(sbrowserXCorePatch)

    execute {
        // 1. Always report WebAPK support regardless of GlobalConfig / signature
        val isSupportedMethod = findMethodOrThrow(
            classType = WEB_APK_HELPER_CLASS,
            methodName = "isSupported",
            parameterTypes = listOf("Landroid/content/Context;"),
            returnType = "Z",
        )
        isSupportedMethod.addInstructions(
            0,
            """
                const/4 p0, 0x1
                return p0
            """.trimIndent(),
        )

        // 2. Accept SBrowserX's local WebAPK signing certificate in TinApkSignatureChecker.validate(Context, byte[])
        val validateSigMethod = findMethodOrThrow(
            classType = TIN_APK_SIGNATURE_CHECKER_CLASS,
            methodName = "validate",
            parameterTypes = listOf("Landroid/content/Context;", "[B"),
            returnType = "Z",
        )
        validateSigMethod.addInstructionsWithLabels(
            0,
            """
                invoke-static {p1}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->isSBrowserXWebApkSignature([B)Z
                move-result v0
                if-eqz v0, :orig
                const/4 v0, 0x1
                return v0
                :orig
                nop
            """.trimIndent(),
        )

        // 3. Track active TabEventHandler so PWAStatus updates immediately after install
        val tabEventAddShortcut = findMethodOrThrow(
            classType = TAB_EVENT_HANDLER_CLASS,
            methodName = "addShortcut",
            parameterTypes = listOf("I", "I", "Landroid/view/View;", "Z"),
            returnType = "V",
        )
        tabEventAddShortcut.addInstructions(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->onWebApkTabEventHandler(Ljava/lang/Object;)V
            """.trimIndent(),
        )

        // 4. Intercept Tab.addShortcut(type=5, source) and build/install local WebAPK
        val tabAddShortcut = findMethodOrThrow(
            classType = TAB_CLASS,
            methodName = "addShortcut",
            parameterTypes = listOf("I", "I"),
            returnType = "V",
        )
        tabAddShortcut.addInstructionsWithLabels(
            0,
            """
                invoke-static {p0, p1, p2}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->tryInstallLocalWebApk(Ljava/lang/Object;II)Z
                move-result v0
                if-eqz v0, :orig
                return-void
                :orig
                nop
            """.trimIndent(),
        )

        // 5. Eliminate white cold-start & splash flash in WebappActivity when dark/AMOLED mode is active
        val webappOnCreate = findMethodOrThrow(
            classType = WEBAPP_ACTIVITY_CLASS,
            methodName = "onCreate",
            parameterTypes = listOf("Landroid/os/Bundle;"),
            returnType = "V",
        )
        webappOnCreate.addInstructions(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->applyWebappDarkWindowBackground(Landroid/app/Activity;)V
            """.trimIndent(),
        )

        val buildSplash = findMethodOrThrow(
            classType = WEBAPP_SPLASH_CONTROLLER_CLASS,
            methodName = "buildSplashScreen",
            parameterTypes = listOf(
                "Landroid/app/Activity;",
                "Lcom/sec/terrace/browser/browserservices/intents/TerraceBrowserServicesIntentDataProvider;",
            ),
            returnType = "V",
        )
        val splashInsns = buildSplash.implementation?.instructions
            ?: error("Missing instructions in WebappSplashController.buildSplashScreen")
        var splashPatched = false
        for (i in 0 until splashInsns.size - 1) {
            val mRef = (splashInsns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (mRef.name != "getOpaqueColor") continue
            val move = splashInsns[i + 1]
            if (move.opcode != Opcode.MOVE_RESULT) continue
            val reg = (move as OneRegisterInstruction).registerA
            buildSplash.addInstructions(
                i + 2,
                """
                    invoke-static {p1, v$reg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->adjustWebappSplashBackground(Landroid/app/Activity;I)I
                    move-result v$reg
                """.trimIndent(),
            )
            splashPatched = true
            break
        }
        check(splashPatched) { "Failed to patch WebappUtil.getOpaqueColor in WebappSplashController.buildSplashScreen" }
        // 6. Always show "Install app" in Add To menu for any website (even without PWA manifest)
        val getAddToAvailable = findMethodOrThrow(
            classType = ADD_TO_MENU_CLASS,
            methodName = "getAddToAvailable",
            parameterTypes = emptyList(),
            returnType = "Ljava/util/ArrayList;",
        )
        val addToInsns = getAddToAvailable.implementation?.instructions
            ?: error("Missing instructions in AddToMenu.getAddToAvailable")
        var addToPatched = false
        for (i in 0 until addToInsns.size - 1) {
            val mRef = (addToInsns[i] as? ReferenceInstruction)?.reference as? MethodReference ?: continue
            if (mRef.name != "getPwaType") continue
            val move = addToInsns[i + 1]
            if (move.opcode != Opcode.MOVE_RESULT) continue
            val reg = (move as OneRegisterInstruction).registerA
            getAddToAvailable.addInstructions(
                i + 2,
                """
                    invoke-static {v$reg}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->forceAddToMenuWebApk(I)I
                    move-result v$reg
                """.trimIndent(),
            )
            addToPatched = true
            break
        }
        check(addToPatched) { "Failed to patch getPwaType in AddToMenu.getAddToAvailable" }

        // 7. Guard Chromium JNI BitmapHelper.getByteCount(null) against fatal NPE on WebAPK updates
        val getByteCountMethod = findMethodOrThrow(
            classType = BITMAP_HELPER_CLASS,
            methodName = "getByteCount",
            parameterTypes = listOf("Landroid/graphics/Bitmap;"),
            returnType = "I",
        )
        getByteCountMethod.addInstructionsWithLabels(
            0,
            """
                if-nez p0, :nonnull
                const/4 p0, 0x0
                return p0
                :nonnull
                nop
            """.trimIndent(),
        )

        // 8. Disable background WebAPK update requests (prevents nightly "Patches - download failed" on locally signed WebAPKs)
        val storeUpdateReqMethod = findMethodOrThrow(
            classType = WEB_APK_UPDATE_MANAGER_JNI_CLASS,
            methodName = "storeWebApkUpdateRequestToFile",
            parameterTypes = listOf(
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Landroid/graphics/Bitmap;",
                "Z",
                "[Ljava/lang/String;",
                "[Ljava/lang/String;",
                "I",
                "I",
                "J",
                "J",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "Z",
                "Z",
                "[Ljava/lang/String;",
                "[Ljava/lang/Object;",
                "[[Ljava/lang/String;",
                "[[B",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
                "I",
                "Z",
                "I",
                "Lorg/chromium/base/Callback;",
            ),
            returnType = "V",
        )
        storeUpdateReqMethod.addInstructions(
            0,
            """
                return-void
            """.trimIndent(),
        )

        // 9. Log WebappManager launch & validation state at INFO level to diagnose silent exits
        val webappMgrOnCreate = findMethodOrThrow(
            classType = WEBAPP_MANAGER_CLASS,
            methodName = "onCreate",
            parameterTypes = listOf("Landroid/os/Bundle;"),
            returnType = "V",
        )
        webappMgrOnCreate.addInstructions(
            0,
            """
                invoke-static {p0}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->logWebappManagerLaunch(Landroid/app/Activity;)V
            """.trimIndent(),
        )

        // 10. Allow valid SBrowserX-signed WebAPKs to handle redirected URLs on the same host
        // TerraceWebApkValidator.canWebApkHandleUrl(Context, String, String)Z has .registers 3 (p0..p2),
        // so we replace the single invoke-static call in-place without adding any registers.
        val terraceCanHandle = findMethodOrThrow(
            classType = TERRACE_WEB_APK_VALIDATOR_CLASS,
            methodName = "canWebApkHandleUrl",
            parameterTypes = listOf(
                "Landroid/content/Context;",
                "Ljava/lang/String;",
                "Ljava/lang/String;",
            ),
            returnType = "Z",
        )
        val terraceImpl = terraceCanHandle.implementation
            ?: error("TerraceWebApkValidator.canWebApkHandleUrl has no implementation")
        val terraceInsns = terraceImpl.instructions.toList()
        var replacedCanHandle = false
        for (i in terraceInsns.indices) {
            val insn = terraceInsns[i]
            val ref = (insn as? com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction)?.reference
            if (ref is com.android.tools.smali.dexlib2.iface.reference.MethodReference &&
                ref.name == "canWebApkHandleUrl" &&
                ref.definingClass == "Lcom/sec/terrace/browser/webapps/TinWebApkValidator;"
            ) {
                terraceCanHandle.replaceInstruction(
                    i,
                    "invoke-static {p0, p1, p2}, Ldev/vortexnode/sbrowserx/extension/SBrowserXHooks;->canWebApkHandleUrlOrSameHost(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;)Z",
                )
                replacedCanHandle = true
                break
            }
        }
        check(replacedCanHandle) { "Failed to patch TinWebApkValidator.canWebApkHandleUrl call" }
    }
}
