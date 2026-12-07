package io.github.sabopura.violatv.install

import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.patch.stringOption
import io.github.sabopura.violatv.TWITCH
import io.github.sabopura.violatv.hooks.Injection
import io.github.sabopura.violatv.hooks.Ledger
import io.github.sabopura.violatv.ledgerPatch
import io.github.sabopura.violatv.registry.Group
import io.github.sabopura.violatv.registry.Registry
import org.w3c.dom.Element
import org.w3c.dom.NodeList

private val PACKAGE_NAME = Regex("[a-z][a-z0-9_]*(\\.[a-z][a-z0-9_]*)+")

/** Android refuses to install a package whose name is longer than this (INSTALL_PARSE_FAILED_BAD_PACKAGE_NAME). */
private const val LONGEST_PACKAGE = 223

/**
 * Whether [value] can be the separate app's package name: a package name Android installs, other than Twitch's. A
 * longer one patched fine and then failed to install, with Android's message only (QA 1.1.0, R1a-10).
 */
internal fun packageNameFits(value: String?): Boolean =
    value != null && value != TWITCH.packageName && value.length <= LONGEST_PACKAGE && PACKAGE_NAME.matches(value)

/** Twitch's package as a whole dot-separated part of a value, as in `tv.twitch.android.app.fileprovider`. */
private val TWITCH_PART = Regex("(?<=^|\\.)${Regex.escape(TWITCH.packageName!!)}(?=\\.|$)")

private fun NodeList.elements(): List<Element> = (0 until length).map { item(it) as Element }

/**
 * Feature B6. Android tells apps apart by package name, so the manifest's package, the permissions
 * Twitch declares, its content providers' authorities and Login with Amazon's return address
 * (amzn://<package>) take the new name. Class names stay: the classes keep theirs. Twitch builds
 * these names from the package at run time, so its code needs no change (checked on 32.2.0: its
 * dex holds the package only as an id sent with ad and analytics requests).
 */
@Suppress("unused")
val separateAppPatch = resourcePatch(
    name = Group.SEPARATE_APP.patchName,
    description = Group.SEPARATE_APP.description,
    default = Registry.separateApp.defaultOn,
) {
    compatibleWith(TWITCH)
    dependsOn(ledgerPatch)

    val packageName by stringOption(
        key = "packageName",
        default = "tv.twitch.android.app.violatv",
        title = "Package name",
        description = "The package name of ViolaTV. It must differ from Twitch's.",
        required = true,
    ) { value -> packageNameFits(value) }

    // After every other patch, so none of them sees the new name.
    finalize {
        val name = packageName!!
        document("AndroidManifest.xml").use { manifest ->
            fun rename(element: Element, attribute: String, separator: String? = null) {
                val old = element.getAttribute(attribute)
                val new = if (separator == null) TWITCH_PART.replace(old, name)
                else old.split(separator).joinToString(separator) { TWITCH_PART.replace(it, name) }
                if (new == old) return
                element.setAttribute(attribute, new)
                Ledger.record(Injection(Registry.separateApp.id, "Manifest", "${element.tagName}@$attribute: $old -> $new"))
            }
            rename(manifest.documentElement, "package")
            for (tag in listOf("permission", "uses-permission")) {
                manifest.getElementsByTagName(tag).elements().forEach { rename(it, "android:name") }
            }
            manifest.getElementsByTagName("provider").elements().forEach { rename(it, "android:authorities", ";") }
            manifest.getElementsByTagName("data").elements()
                .filter { it.getAttribute("android:scheme") == "amzn" }
                .forEach { rename(it, "android:host") }
        }
    }
}
