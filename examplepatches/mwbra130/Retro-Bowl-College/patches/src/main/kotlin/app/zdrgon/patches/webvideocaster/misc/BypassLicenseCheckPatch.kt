package app.zdrgon.patches.webvideocaster.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.zdrgon.patches.webvideocaster.shared.Constants.COMPATIBILITY_WEB_VIDEO_CASTER
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.util.function.Supplier
import java.util.logging.Logger
import org.w3c.dom.Element

@Suppress("unused")
val disableLicenseActivityPatch = resourcePatch {
    compatibleWith(COMPATIBILITY_WEB_VIDEO_CASTER)

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        document("AndroidManifest.xml").use { document ->
            val activities = document.getElementsByTagName("activity")
            var removed = 0

            val targets = mutableListOf<Element>()
            for (i in 0 until activities.length) {
                val element = activities.item(i) as Element
                if (element.getAttribute("android:name") == "com.pairip.licensecheck.LicenseActivity") {
                    targets.add(element)
                }
            }
            for (element in targets) {
                element.parentNode.removeChild(element)
                removed++
            }
            if (removed == 0) {

                logger.warning("Web Video Caster: LicenseActivity not found in the manifest; leaving the manifest unchanged (the bytecode patch neutralizes the activity in dex).")
            } else {
                logger.info("Web Video Caster: PairIP LicenseActivity removed from the manifest ($removed element(s)).")
            }
        }
    }
}

@Suppress("unused")
val bypassLicenseCheckPatch = bytecodePatch(
    name = "Disable PairIP license check",
    description = "Disables PairIP license verification, VM checks, and repeated background checks. Works with the Play Store and APKPure builds of 6.1.0.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WEB_VIDEO_CASTER)

    dependsOn(
        disableLicenseActivityPatch,
        resourcePatch(
            name = "Disable PairIP license check (runtime files)",
            description = "Supplies the extracted lifecycle classes and the " +
                "vault fill class that 'Disable PairIP license check' " +
                "merges into the app. Enable both together. " +
                "Web Video Caster 6.1.0 only.",
            default = true,
        ) {
            compatibleWith(COMPATIBILITY_WEB_VIDEO_CASTER)

            execute {

                if (wvcRuntimeDex.isEmpty()) {
                    val buildAMarker = "Landroidx/core/app/ixt/BUyLcSocAx;"
                    val buildBMarker = "Landroidx/appcompat/resources/HbE/YnvECjDfHByF;"
                    var foundA = false
                    var foundB = false
                    for (i in 1..24) {
                        val dexName = if (i == 1) "classes.dex" else "classes$i.dex"
                        val dexFile = get(dexName, true)
                        if (!dexFile.exists()) {
                            if (i > 1) break else continue
                        }
                        val dexText = String(dexFile.readBytes(), Charsets.ISO_8859_1)
                        if (dexText.contains(buildAMarker)) foundA = true
                        if (dexText.contains(buildBMarker)) foundB = true
                        if (foundA && foundB) break
                    }
                    if (foundA == foundB) {
                        throw PatchException(
                            "Wrong app build. This patch only works with known builds of Web Video Caster 6.1.0. The Play Store build and the APKPure XAPK build are supported; this file matches neither and would crash. Get the XAPK from APKPure and patch that file instead."
                        )
                    }
                    val fillResource =
                        if (foundA) "/webvideocaster/wvc_vault_fill.dex"
                        else "/webvideocaster/wvc_vault_fill_b.dex"
                    wvcRuntimeDex += Supplier {
                        WvcRuntimeFilesPatchAnchor::class.java
                            .getResourceAsStream("/webvideocaster/oz9_embedded.dex")
                            ?: throw PatchException(
                                "Patch payload missing from the patch bundle: /webvideocaster/oz9_embedded.dex"
                            )
                    }
                    wvcRuntimeDex += Supplier {
                        WvcRuntimeFilesPatchAnchor::class.java
                            .getResourceAsStream(fillResource)
                            ?: throw PatchException(
                                "Patch payload missing from the patch bundle: $fillResource"
                            )
                    }
                }
            }
        },
    )
    extendWithAll { wvcRuntimeDex }

    execute {
        val logger = Logger.getLogger(this::class.java.name)

        fun replaceBody(method: MutableMethod, body: String) {
            val stockImpl = method.implementation
                ?: throw PatchException(
                    "Web Video Caster: cannot replace the body of " +
                        "${method.definingClass}->${method.name}: method has no implementation",
                )
            val replacement = ImmutableMethod(
                method.definingClass,
                method.name,
                method.parameters,
                method.returnType,
                method.accessFlags,
                method.annotations,
                method.hiddenApiRestrictions,
                MutableMethodImplementation(stockImpl.registerCount),
            ).toMutable()
            replacement.addInstructions(0, body)
            val owner = mutableClassDefBy(method.definingClass)
            val removed = owner.methods.removeIf {
                it.name == method.name &&
                    it.parameterTypes == method.parameterTypes &&
                    it.returnType == method.returnType
            }
            if (!removed) {
                throw PatchException(
                    "Web Video Caster: could not remove the stock method " +
                        "${method.definingClass}->${method.name} for wholesale replacement",
                )
            }
            owner.methods.add(replacement)
        }

        replaceBody(
            StartupLauncherFingerprint.method,
            """
                invoke-static {}, Lcom/instantbits/cast/webvideo/VaultInit;->fill()V
                return-void
            """.trimIndent(),
        )
        logger.info("Web Video Caster: PairIP VM startup program replaced (StartupLauncher.launch is now exactly VaultInit.fill + return; VMRunner.invoke no longer exists in the method; lifecycle shells dispatch directly to their extracted bodies).")

        val okioField = mutableClassDefBy("Lcom/applovin/shadow/okio/-SegmentedByteString;")
            .fields.first { it.name == "DEFAULT__ByteString_size" && it.type == "I" }
        okioField.setAccessFlags(
            (okioField.accessFlags and
                (AccessFlags.PRIVATE.value or AccessFlags.FINAL.value).inv()) or
                AccessFlags.PUBLIC.value,
        )
        logger.info("Web Video Caster: okio -SegmentedByteString.DEFAULT__ByteString_size is now public static (was private static final) so VaultInit.fill can assign its harvested sentinel value.")

        val shellDispatches = listOf(
            ShellDispatch(AppOnCreateShellFingerprint,
                "Lcom/instantbits/cast/webvideo/WebVideoCasterApplication\$c2020060317;",
                "onCreate",
                "(Lcom/instantbits/cast/webvideo/WebVideoCasterApplication;)V",
                "{p0}", false,
                preInvoke = "invoke-static {}, Lcom/instantbits/cast/webvideo/VaultInit;->fillDeferred()V"),
            ShellDispatch(SplashOnCreateShellFingerprint,
                "Lcom/instantbits/cast/webvideo/SplashActivity\$c2020060317;",
                "onCreate",
                "(Lcom/instantbits/cast/webvideo/SplashActivity;Landroid/os/Bundle;)V",
                "{p0, p1}", false),
            ShellDispatch(WebBrowserOnCreateShellFingerprint,
                "Lcom/instantbits/cast/webvideo/WebBrowser\$c2020060317;",
                "onCreate",
                "(Lcom/instantbits/cast/webvideo/WebBrowser;Landroid/os/Bundle;)V",
                "{p0, p1}", false),
            ShellDispatch(WebBrowserOnDestroyShellFingerprint,
                "Lcom/instantbits/cast/webvideo/WebBrowser\$c2020060318;",
                "onDestroy",
                "(Lcom/instantbits/cast/webvideo/WebBrowser;)V",
                "{p0}", false),
            ShellDispatch(WebBrowserOnPauseShellFingerprint,
                "Lcom/instantbits/cast/webvideo/WebBrowser\$c2020060319;",
                "onPause",
                "(Lcom/instantbits/cast/webvideo/WebBrowser;)V",
                "{p0}", false),
            ShellDispatch(WebBrowserOnResumeShellFingerprint,
                "Lcom/instantbits/cast/webvideo/WebBrowser\$c2020060320;",
                "onResume",
                "(Lcom/instantbits/cast/webvideo/WebBrowser;)V",
                "{p0}", false),
            ShellDispatch(WebBrowserOnStopShellFingerprint,
                "Lcom/instantbits/cast/webvideo/WebBrowser\$c2020060321;",
                "onStop",
                "(Lcom/instantbits/cast/webvideo/WebBrowser;)V",
                "{p0}", false),
            ShellDispatch(PremiumOAuthOnCreateShellFingerprint,
                "Lcom/instantbits/cast/webvideo/premium/PremiumOAuthActivity\$c2020060317;",
                "onCreate",
                "(Lcom/instantbits/cast/webvideo/premium/PremiumOAuthActivity;Landroid/os/Bundle;)V",
                "{p0, p1}", false),
            ShellDispatch(ComponentActivityOnCreateShellFingerprint,
                "Landroidx/activity/ComponentActivity\$c2020060317;",
                "onCreate",
                "(Landroidx/activity/ComponentActivity;Landroid/os/Bundle;)V",
                "{p0, p1}", false),
            ShellDispatch(BluetoothValidationOnCreateShellFingerprint,
                "Landroidx/media3/session/BluetoothValidationActivity\$c2020060317;",
                "onCreate",
                "(Landroidx/media3/session/BluetoothValidationActivity;Landroid/os/Bundle;)V",
                "{p0, p1}", false),
            ShellDispatch(RevocationBoundServiceOnBindShellFingerprint,
                "Lcom/google/android/gms/auth/api/signin/RevocationBoundService\$c2020060317;",
                "onBind",
                "(Lcom/google/android/gms/auth/api/signin/RevocationBoundService;Landroid/content/Intent;)Landroid/os/IBinder;",
                "{p0, p1}", true),
            ShellDispatch(RedirectUriReceiverOnCreateShellFingerprint,
                "Lnet/openid/appauth/RedirectUriReceiverActivity\$c2020060317;",
                "onCreate",
                "(Lnet/openid/appauth/RedirectUriReceiverActivity;Landroid/os/Bundle;)V",
                "{p0, p1}", false),
            ShellDispatch(DtbOnCreateShellFingerprint,
                "Lcom/amazon/device/ads/DTBInterstitialActivity\$c2020060317;",
                "onCreate",
                "(Lcom/amazon/device/ads/DTBInterstitialActivity;Landroid/os/Bundle;)V",
                "{p0, p1}", false),
            ShellDispatch(DtbOnDestroyShellFingerprint,
                "Lcom/amazon/device/ads/DTBInterstitialActivity\$c2020060318;",
                "onDestroy",
                "(Lcom/amazon/device/ads/DTBInterstitialActivity;)V",
                "{p0}", false),
            ShellDispatch(ApsOnCreateShellFingerprint,
                "Lcom/amazon/aps/ads/activity/ApsInterstitialActivity\$c2020060317;",
                "onCreate",
                "(Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;Landroid/os/Bundle;)V",
                "{p0, p1}", false),
            ShellDispatch(ApsOnDestroyShellFingerprint,
                "Lcom/amazon/aps/ads/activity/ApsInterstitialActivity\$c2020060318;",
                "onDestroy",
                "(Lcom/amazon/aps/ads/activity/ApsInterstitialActivity;)V",
                "{p0}", false),
        )
        for (dispatch in shellDispatches) {
            val invoke =
                "invoke-static ${dispatch.registers}, " +
                    "${dispatch.bodyClass}->${dispatch.bodyName}${dispatch.bodyProto}"
            var body = if (dispatch.returnsObject) {
                "$invoke\nmove-result-object v0\nreturn-object v0"
            } else {
                "$invoke\nreturn-void"
            }

            if (dispatch.preInvoke != null) {
                body = "${dispatch.preInvoke}\n$body"
            }
            replaceBody(dispatch.fingerprint.method, body)
        }
        logger.info("Web Video Caster: 16 lifecycle shells rewritten to invoke their extracted bodies directly (no Method handles, no reflection, no startup fill).")

        val setLicensedAndReturn =
            """
                sget-object v0, Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;->FULL_CHECK_OK:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                sput-object v0, Lcom/pairip/licensecheck/LicenseClient;->licenseCheckState:Lcom/pairip/licensecheck/LicenseClient${'$'}LicenseCheckState;
                return-void
            """.trimIndent()

        LicenseCheckFingerprint.method.addInstructions(0, setLicensedAndReturn)
        logger.info("Web Video Caster: PairIP license check disabled (LicenseClient.checkLicense records FULL_CHECK_OK and returns).")

        InitializeLicenseCheckFingerprint.method.addInstructions(0, setLicensedAndReturn)
        logger.info("Web Video Caster: PairIP license check disabled (LicenseClient.initializeLicenseCheck records FULL_CHECK_OK and returns).")

        HandleTrialEndFingerprint.method.addInstructions(0, "return-void")
        logger.info("Web Video Caster: PairIP trial-end re-check disabled (LicenseClient.handleTrialEnd returns immediately).")

        ProcessResponseFingerprint.method.addInstructions(0, "return-void")
        logger.info("Web Video Caster: PairIP license verdict handler disabled (LicenseClient.processResponse returns immediately).")

        StartPaywallActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info("Web Video Caster: PairIP paywall launcher disabled (LicenseClient.startPaywallActivity returns immediately).")

        StartErrorDialogActivityFingerprint.method.addInstructions(0, "return-void")
        logger.info("Web Video Caster: PairIP error-dialog launcher disabled (LicenseClient.startErrorDialogActivity returns immediately).")

        ScheduleAppShutdownFingerprint.method.addInstructions(0, "return-void")
        logger.info("Web Video Caster: PairIP delayed shutdown disabled (LicenseClient.scheduleAppShutdown returns immediately).")

        ExitActionFingerprint.method.addInstructions(0, "return-void")
        logger.info("Web Video Caster: PairIP exit action emptied (LicenseClient\$1.run returns immediately).")

        LicenseActivityOnStartFingerprint.method.addInstructions(
            0,
            """
                invoke-virtual {p0}, Landroid/app/Activity;->finish()V
                return-void
            """.trimIndent(),
        )
        logger.info("Web Video Caster: PairIP license activity neutralized (LicenseActivity.onStart finishes immediately).")

        ShowPaywallAndCloseAppFingerprint.method.addInstructions(0, "return-void")
        logger.info("Web Video Caster: PairIP paywall display disabled (LicenseActivity.showPaywallAndCloseApp returns immediately).")

        PaywallSendFingerprint.method.addInstructions(0, "return-void")
        logger.info("Web Video Caster: PairIP paywall intent send disabled (LicenseActivity.lambda\$showPaywallAndCloseApp\$0 returns immediately).")

        ShowErrorDialogFingerprint.method.addInstructions(0, "return-void")
        logger.info("Web Video Caster: PairIP error dialog display disabled (LicenseActivity.showErrorDialog returns immediately).")

        LicenseActivityExitAppFingerprint.method.addInstructions(0, "return-void")
        logger.info("Web Video Caster: PairIP license activity exit disabled (LicenseActivity.exitApp returns immediately).")

        SignatureCheckFingerprint.method.addInstructions(0, "return-void")
        logger.info("Web Video Caster: PairIP signature check disabled (SignatureCheck.verifyIntegrity returns immediately).")

        PairipApplicationAttachFingerprint.method.addInstructions(
            1,
            """
                invoke-super {p0, p1}, Lcom/pairip/application/Application;->attachBaseContext(Landroid/content/Context;)V
                return-void
            """.trimIndent(),
        )
        logger.info("Web Video Caster: PairIP Application.attachBaseContext now only sets the VM context and calls super; verifyIntegrity/checkLicense are never invoked.")
    }
}

private data class ShellDispatch(
    val fingerprint: Fingerprint,
    val bodyClass: String,
    val bodyName: String,
    val bodyProto: String,
    val registers: String,
    val returnsObject: Boolean,
    val preInvoke: String? = null,
)
