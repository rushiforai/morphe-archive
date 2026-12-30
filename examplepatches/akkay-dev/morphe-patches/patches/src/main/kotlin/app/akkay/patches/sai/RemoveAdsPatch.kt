package app.akkay.patches.sai

import app.akkay.patches.shared.Constants.COMPATIBILITY_SAI
import app.morphe.patcher.Fingerprint
import app.morphe.patcher.newInstance
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.AccessFlags
import org.w3c.dom.Element

private val adPermissions = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION"
)

internal val removeAdsManifestPatch = patch {
    execute {
        document("AndroidManifest.xml").use { document ->
            fun elements(tagName: String): List<Element> {
                val nodes = document.getElementsByTagName(tagName)
                return (0 until nodes.length).map { nodes.item(it) as Element }
            }

            elements("meta-data")
                .filter { it.getAttribute("android:name") == "com.google.android.gms.ads.APPLICATION_ID" }
                .forEach { it.parentNode.removeChild(it) }

            elements("activity")
                .filter {
                    it.getAttribute("android:name") ==
                        "com.google.android.libraries.ads.mobile.sdk.common.AdActivity"
                }
                .forEach { it.parentNode.removeChild(it) }

            elements("uses-library")
                .filter { it.getAttribute("android:name") == "android.ext.adservices" }
                .forEach { it.parentNode.removeChild(it) }

            listOf("uses-permission", "uses-permission-sdk-23")
                .flatMap(::elements)
                .filter { it.getAttribute("android:name") in adPermissions }
                .forEach { it.parentNode.removeChild(it) }
        }
    }
}

@Suppress("unused")
val removeAdsPatch = patch(
    name = "Remove Ads",
    description = "Removes banner, native, and rewarded ads, disables Google Mobile Ads SDK initialization, and suppresses UMP consent prompts.",
    default = true
) {
    compatibleWith(COMPATIBILITY_SAI)

    dependsOn(removeAdsManifestPatch)

    execute {
        val adsConsentStateType = AdsConsentStateToStringFingerprint.originalClassDef.type

        // Keep AdsConsentState permanently at (canRequestAds=false, privacyOptionsRequired=false, ...).
        val adsConsentUpdateStateFingerprint = Fingerprint(
            accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
            returnType = "V",
            parameters = listOf("Z"),
            filters = listOf(newInstance(adsConsentStateType))
        )
        adsConsentUpdateStateFingerprint.method.returnEarly()

        // Skip Google Mobile Ads Next-Gen SDK initialization.
        AdsSdkInitFingerprint.method.returnEarly()

        // Ensure UMP ConsentInformation.canRequestAds() always returns false.
        UmpCanRequestAdsFingerprint.method.returnEarly(false)

        // Prevent UMP consent form from building or displaying.
        UmpShowConsentFormFingerprint.method.returnEarly()
    }
}
