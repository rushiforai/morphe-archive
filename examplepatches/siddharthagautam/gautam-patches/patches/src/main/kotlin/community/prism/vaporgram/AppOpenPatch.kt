package community.prism.vaporgram

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.literal
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string

private const val OPEN = "${ADS}appopen/AppOpenAd"

private object AppOpenRequest : Fingerprint(
    isStatic = false,
    parameters = emptyList(),
    returnType = "V",
    filters = listOf(
        methodCall(smali = "Ljava/lang/System;->currentTimeMillis()J"),
        literal(0x7f100001), // ADMOB_APP_OPEN in code 200
        methodCall(smali = "$OPEN;->load(Landroid/content/Context;Ljava/lang/String;" +
            "${ADS}AdRequest;$OPEN\$AppOpenAdLoadCallback;)V"),
        string("AppOpenManager"),
        string("failed to load")
    )
)

@Suppress("unused")
val skipAppOpen = patch(
    name = "Skip app-open ads",
    description = "Prevent Vaporgram from preloading a fullscreen ad for launch or return to the app.",
    default = false
) {
    compatibleWith(vaporgram)
    execute {
        requireSupportedVersion()
        val loader = AppOpenRequest.matchAll(1..1).single().method
        // Verify that this loader belongs to the process observer that displays the cached ad.
        val observer = object : Fingerprint(
            definingClass = loader.definingClass,
            isStatic = false,
            parameters = listOf("Landroidx/lifecycle/LifecycleOwner;"),
            returnType = "V",
            filters = listOf(
                // The DEX places the cache-miss block after the display block.
                methodCall(smali = "$OPEN;->show(Landroid/app/Activity;)V"),
                methodCall(definingClass = loader.definingClass, name = loader.name,
                    parameters = emptyList(), returnType = "V")
            )
        ) {}
        observer.matchAll(1..1).single()
        // Return before setting the in-flight flag. The cache starts empty in each process.
        loader.addInstructions(0, "return-void")
    }
}
