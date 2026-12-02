package app.bbcpatches.patches.privacy

import app.bbcpatches.shared.bbcCompatibility
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private val advertisingResourcesPatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { xml ->
            val providers = xml.getElementsByTagName("provider")
            val provider = (0 until providers.length).map { providers.item(it) as Element }.single {
                it.getAttributeNS(ANDROID, "name") == "com.google.android.gms.ads.MobileAdsInitProvider"
            }
            provider.parentNode.removeChild(provider)
        }
    }
}

@Suppress("unused")
val disableAdvertisingSdkInitializationPatch = bytecodePatch(
    name = "Disable advertising SDK initialization",
    description = "Skips Prebid and Google Mobile Ads startup and removes the Mobile Ads startup provider. Pair with Remove ads to suppress ad requests.",
    default = false,
) {
    category("Privacy")
    compatibleWith(bbcCompatibility)
    dependsOn(advertisingResourcesPatch)
    execute {
        mutableClassDefBy("Lcom/mobile/MainApplication;").methods.single {
            it.name == "initPrebid" && it.parameterTypes == listOf("Landroid/content/Context;") &&
                it.returnType == "V"
        }.addInstructions(0, "return-void")
    }
}
