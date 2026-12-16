package dev.syrup.tekelsilen.patches.vodafone.happy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch

private const val WEB_LISTENERS = "Lcom/vodafone/selfservis/core/ui/components/webview"

/** The web client of the screens that show a website, such as Vodafone Happy. */
internal object WebPageStartedFingerprint : Fingerprint(
    name = "onPageStarted",
    returnType = "V",
    custom = { _, classDef ->
        classDef.superclass == "Landroid/webkit/WebViewClient;" &&
            classDef.fields.map { it.type }.containsAll(
                listOf("$WEB_LISTENERS/WebClientListener;", "$WEB_LISTENERS/UrlLoadingListener;"),
            )
    },
)

@Suppress("unused")
val skipHappyAnimationPatch =
    bytecodePatch(
        name = "Skip Vodafone Happy animation",
        description = "Skips the welcome animation and its sound when opening Vodafone Happy or Hediye Çarkı.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("skip_happy_animation")

            WebPageStartedFingerprint.method.addInstructions(
                0,
                "invoke-static { p1, p2 }, Ldev/syrup/tekelsilen/extension/HappyPage;->" +
                    "onPageStarted(Landroid/webkit/WebView;Ljava/lang/String;)V",
            )
        }
    }
