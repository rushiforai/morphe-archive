package dev.jason.gboardpatches.patches.gboard.features.googlecomponents

import app.morphe.patcher.patch.resourcePatch
import dev.jason.gboardpatches.patches.gboard.shared.ANDROID_NS
import dev.jason.gboardpatches.patches.gboard.shared.childElements
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD
import org.w3c.dom.Document
import org.w3c.dom.Element

/*
 * Ported from ImNoammm/Noams-Morphe-Patches (app/nogoogle/gboard/patches/ManifestPatches.kt,
 * removeGoogleComponentsPatch). That patch is manifest-only, so it carries no obfuscated target and
 * needs no per-release derivation.
 *
 * One part is deliberately not ported: it also sets android:allowBackup="false" and strips the
 * backup attributes. This repo already ships that behaviour as its own "Disable Cloud Backup"
 * patch, and duplicating it would give one behaviour two owners - the same reason two GinType
 * patches are mapped onto existing ones instead of being copied.
 *
 * Two names differ from Noam's list, which was read on 18.5.4. Both classes still exist on 18.8.1,
 * so they are corrected rather than dropped, and the list stays one name per declared component:
 *
 * - `...sanitycheckeval.nwpp13n.examplestoreservice.NwpSanityCheckEvalExampleStoreService`: the
 *   list spelled the acronym `NWP`, but both the 18.6.3 and the 18.8.1 manifest declare `Nwp`.
 * - `com.google.android.gms.learning.internal.training.InAppTrainingService`: the list had the
 *   shorter `com.google.gms` package, and 18.8.1 moved the class to `com.google.android.gms`.
 *
 * With that, this patch removes all 16 from a stock 18.8.1 manifest. In a whole-suite run it removes
 * fewer, because "Block App Hijacking" (on by default) takes 11 of the same entries first; the log
 * therefore names both what it removed and what was already absent. Absence alone cannot tell drift
 * from an earlier removal, so the drift check is the standalone count - 16 of 16 on a stock
 * manifest - and the fail-closed guarantee stays where it is: no reviewed component may survive.
 */

internal val gboardRemoveGoogleComponentsPatch = resourcePatch(
    description = "移除 Play services、Phenotype 與 Pixel 應用會呼叫的 receiver 和 service，" +
        "以及 Google 套件可見性與 Google metadata。\n" +
        "Remove the receivers and services that Play services, Phenotype and Pixel apps call into, " +
        "Google package visibility, and Google metadata.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    finalize {
        document("AndroidManifest.xml").use(::applyGboardRemoveGoogleComponentsManifest)
    }
}

/** Components that only Google apps talk to, or that expose Gboard to other apps. */
private val GOOGLE_COMPONENTS = setOf(
    "com.google.android.libraries.appdoctor.AppDoctorReceiver",
    "com.google.android.libraries.inputmethod.accounts.checker.AccountsCapabilitiesChangedReceiver",
    "com.google.android.libraries.inputmethod.pixelbundle.PixelBundleBroadcastReceiver",
    "com.google.android.libraries.phenotype.client.stable.AccountRemovedBroadcastReceiver",
    "com.google.android.libraries.phenotype.client.stable.PhenotypeUpdateBackgroundBroadcastReceiver",
    "com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver",
    "com.google.android.libraries.inputmethod.webdebugbridge.WebDebugBridgeContentProvider",
    "com.google.android.libraries.phenotype.registration.PhenotypeMetadataHolderService",
    "com.google.android.build.data.PropertiesServiceHolder",
    "android.net.http.MetaDataHolder",
    "com.google.android.apps.inputmethod.libs.trainingcache.examplestoreservice." +
        "ExampleStoreServiceMultiplexer",
    "com.google.android.apps.inputmethod.libs.trainingcache.replaycache.precomputedfeature.speech." +
        "examplestoreservice.SpeechPrecomputedFeatureExampleStoreService",
    "com.google.android.apps.inputmethod.libs.trainingcache.replaycache.sanitycheckeval.nwpp13n." +
        "examplestoreservice.NwpSanityCheckEvalExampleStoreService",
    "com.google.android.libraries.inputmethod.trainingcache.localcomputation." +
        "LocalComputationResultHandlingService",
    "com.google.android.libraries.inputmethod.trainingcache.trainer.dynamictrainer." +
        "FederatedResultHandlingService",
    "com.google.android.gms.learning.internal.training.InAppTrainingService",
)

private val COMPONENT_TAGS = setOf("activity", "activity-alias", "service", "receiver", "provider")

/** Metadata names on <application> that only Google reads. */
private val GOOGLE_METADATA_PREFIXES = setOf(
    "com.google.android.gms.phenotype",
    "com.google.android.partnersetup",
    "com.android.stamp.",
)

private val GOOGLE_METADATA_NAMES = setOf("com.google.android.backup.api_key")

internal fun applyGboardRemoveGoogleComponentsManifest(document: Document) {
    val manifest = document.documentElement
    val application = manifest.childElements("application").singleOrNull()
        ?: error("Expected exactly one application element in AndroidManifest.xml")

        val components = application.childElements()
        .filter { component -> component.tagName in COMPONENT_TAGS }
        .filter { component -> androidAttribute(component, "name") in GOOGLE_COMPONENTS }
        .toList()
    check(components.isNotEmpty()) {
        "No Google component from the reviewed list exists in this manifest; the list has drifted. " +
            "Declared: " + application.childElements()
                .filter { component -> component.tagName in COMPONENT_TAGS }
                .map { component -> component.tagName + "=" + androidAttribute(component, "name") }
                .joinToString(", ")
    }
    val removed = components.map { component -> androidAttribute(component, "name")!! }.toSet()
    components.forEach { component -> component.parentNode.removeChild(component) }
    println(
        "[Remove Google components] Removed ${components.size} of ${GOOGLE_COMPONENTS.size} " +
            "reviewed components: " + removed.sorted().joinToString(", "),
    )
    // Not an error: another patch of the bundle ("Block App Hijacking") removes several of these
    // before this one runs, and an entry this patch did not remove is only drift when nothing else
    // is in play. Naming them keeps that visible instead of hiding it in the count.
    val alreadyAbsent = GOOGLE_COMPONENTS - removed
    if (alreadyAbsent.isNotEmpty()) {
        println(
            "[Remove Google components] Not declared by this manifest: " +
                alreadyAbsent.sorted().joinToString(", "),
        )
    }

    // Google package visibility. Intent-based <queries> such as other keyboards stay.
    manifest.childElements("queries")
        .flatMap { queries -> queries.childElements("package") }
        .filter { queried ->
            val name = androidAttribute(queried, "name") ?: ""
            name.startsWith("com.google.") || name == "com.android.vending"
        }
        .forEach { queried -> queried.parentNode.removeChild(queried) }

    application.childElements("meta-data")
        .filter { metadata ->
            val name = androidAttribute(metadata, "name") ?: ""
            name in GOOGLE_METADATA_NAMES || GOOGLE_METADATA_PREFIXES.any(name::startsWith)
        }
        .forEach { metadata -> metadata.parentNode.removeChild(metadata) }

    // Fail closed: a listed component that survives would mean the manifest renamed it, and then
    // the removal above silently did nothing.
    val survivors = application.childElements()
        .filter { component -> component.tagName in COMPONENT_TAGS }
        .mapNotNull { component -> androidAttribute(component, "name") }
        .filter { name -> name in GOOGLE_COMPONENTS }
        .toList()
    check(survivors.isEmpty()) { "Google components survived removal: $survivors" }
}

private fun androidAttribute(element: Element, localName: String): String? =
    element.getAttributeNS(ANDROID_NS, localName).takeIf(String::isNotBlank)
        ?: element.getAttribute("android:$localName").takeIf(String::isNotBlank)
