package io.github.ayushtnm.microg.core

import app.morphe.patcher.apk.ApkSignatureScheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.security.cert.CertificateFactory
import java.security.cert.X509Certificate

class InputTest {
    private val standard = StandardInput.observation()
    private val certificate = standard.signingCertificates.getValue(ApkSignatureScheme.V2).single()

    @Test
    fun `validateInput accepts the standard input in the patcher`() {
        val results = StandardInput.run(validateInput)
        assertEquals(1, results.size)
        assertNull(results.single().exception)
    }

    @Test
    fun `the claimed signing records hold one v2 signer and two empty records that are not signers`() {
        val records = standard.signingCertificates.mapKeys { it.key.id }.mapValues { it.value.size }
        // v2, dependency metadata and padding blocks of the pinned signing block.
        assertEquals(mapOf(0x7109871a to 1, 0x504b4453 to 0, 0x42726577 to 0), records)
        assertEquals(Release.SIGNER_SHA256, sha256(certificate.encoded))
        checkInput(standard)
    }

    @Test
    fun `a wrong package fails`() = assertInput("package", 1, 0) { observation(packageName = "test.invalid.gms") }

    @Test
    fun `a wrong version name fails`() = assertInput("version-name", 1, 0) { observation(versionName = "0.3.18.252433") }

    @Test
    fun `the version code of another supported release fails`() {
        val other = Version.entries.single { it != StandardInput.release }
        assertInput("version-code", 1, 0) { observation(versionCode = other.code.toString()) }
    }

    @Test
    fun `the name of another supported release does not relax the checks`() {
        val other = Version.entries.single { it != StandardInput.release }
        try {
            assertInput("components", other.expect { Release.ACTIVITY_COUNT }, Release.ACTIVITY_COUNT) {
                observation(versionName = other.versionName, versionCode = other.code.toString())
            }
        } finally {
            selectVersion(StandardInput.release.versionName)
        }
    }

    /** What the tables hold while this release is in force. */
    private fun <T> Version.expect(read: () -> T): T {
        val current = version
        selectVersion(versionName)
        return read().also { selectVersion(current.versionName) }
    }

    @Test
    fun `a wrong version code fails`() = assertInput("version-code", 1, 0) { observation(versionCode = "252432037") }

    @Test
    fun `the package is checked before the version and the signer`() = assertInput("package", 1, 0) {
        observation(packageName = "test.invalid.gms", versionCode = "1", signingCertificates = emptyMap())
    }

    @Test
    fun `an unsigned input fails`() = assertInput("signer-count", 1, 0) { observation(signingCertificates = emptyMap()) }

    @Test
    fun `only records that are not signers fail`() = assertInput("signer-count", 1, 0) {
        observation(signingCertificates = standard.signingCertificates - ApkSignatureScheme.V2)
    }

    @Test
    fun `a signer under another scheme only fails`() = assertInput("signer-count", 1, 0) {
        observation(signingCertificates = mapOf(ApkSignatureScheme.V3 to listOf(certificate)))
    }

    @Test
    fun `a second signing certificate fails`() = assertInput("signer-count", 1, 2) {
        observation(signingCertificates = standard.signingCertificates + (ApkSignatureScheme.V3 to listOf(certificate)))
    }

    @Test
    fun `two v2 certificates fail`() = assertInput("signer-count", 1, 2) {
        observation(signingCertificates = standard.signingCertificates + (ApkSignatureScheme.V2 to listOf(certificate, certificate)))
    }

    @Test
    fun `a different claimed certificate fails`() = assertInput("signer-pin", 1, 0) {
        observation(signingCertificates = standard.signingCertificates + (ApkSignatureScheme.V2 to listOf(otherCertificate())))
    }

    @Test
    fun `a wrong minimum SDK fails`() = assertInput("sdk", 1, 0) {
        manifestWith { usesSdk().setAttribute("android:minSdkVersion", "21") }
    }

    @Test
    fun `a wrong target SDK fails`() = assertInput("sdk", 1, 0) {
        manifestWith { usesSdk().setAttribute("android:targetSdkVersion", "30") }
    }

    @Test
    fun `a missing alias fails on the alias count`() = assertInput("components", 5, 4) {
        manifestWith { remove(component("activity-alias", "com.google.android.gms.pay.main.PayActivity")) }
    }

    @Test
    fun `a missing service fails on the service count`() = assertInput("components", 122, 121) {
        manifestWith { remove(component("service", "org.microg.gms.provision.ProvisionService")) }
    }

    @Test
    fun `an extra provider fails on the provider count`() = assertInput("components", 13, 14) {
        manifestWith {
            val provider = component("provider", "org.microg.gms.fonts.FontsProvider")
            provider.parentNode.appendChild(provider.cloneNode(true))
        }
    }

    @Test
    fun `a renamed receiver fails on the receiver set`() = assertInput("components", 1, 0) {
        manifestWith {
            component("receiver", "org.microg.gms.gcm.TriggerReceiver").setAttribute("android:name", "test.invalid.Receiver")
        }
    }

    @Test
    fun `a replaced application class fails`() = assertInput("components", 1, 0) {
        manifestWith { application().setAttribute("android:name", "test.invalid.StockLike") }
    }

    @Test
    fun `a stock-like structure fails on the alias count first`() = assertInput("components", 5, 4) {
        manifestWith {
            application().setAttribute("android:name", "test.invalid.StockLike")
            remove(component("activity-alias", Release.LAUNCHER_ALIAS))
        }
    }

    @Test
    fun `a launcher alias with another target fails`() = assertInput("launcher", 1, 0) {
        manifestWith {
            component("activity-alias", Release.LAUNCHER_ALIAS)
                .setAttribute("android:targetActivity", "org.microg.gms.ui.SettingsDashboardActivity")
        }
    }

    @Test
    fun `a second launcher fails`() = assertInput("launcher", 1, 2) {
        manifestWith {
            val launcherFilter =
                component("activity-alias", Release.LAUNCHER_ALIAS).childElements("intent-filter").single()
            component("activity", "org.microg.gms.ui.SettingsDashboardActivity").appendChild(launcherFilter.cloneNode(true))
        }
    }

    @Test
    fun `a missing settings contract class fails`() = assertInput("anchors", 1, 0) { observation(anchorClasses = 0) }

    @Test
    fun `a missing source package key fails`() = assertInput("anchors", 1, 0) { observation(sourcePackageKeyLoads = 0) }

    @Test
    fun `a second source package key load fails`() = assertInput("anchors", 1, 2) { observation(sourcePackageKeyLoads = 2) }

    @Test
    fun `failures have the MG1 format`() {
        assertEquals("MG1 stage=input reason=package expected=1 observed=0", failure("input", "package", 1, 0).message)
    }

    private fun observation(
        packageName: String = standard.packageName,
        versionName: String = standard.versionName,
        versionCode: String = standard.versionCode,
        signingCertificates: Map<ApkSignatureScheme, List<X509Certificate>> = standard.signingCertificates,
        anchorClasses: Int = standard.anchorClasses,
        sourcePackageKeyLoads: Int = standard.sourcePackageKeyLoads,
    ) = StandardInput.observation(
        packageName = packageName,
        versionName = versionName,
        versionCode = versionCode,
        signingCertificates = signingCertificates,
        anchorClasses = anchorClasses,
        sourcePackageKeyLoads = sourcePackageKeyLoads,
    )

    /** The standard observation with its manifest changed by [change]. */
    private fun manifestWith(change: Document.() -> Unit) = StandardInput.observation().also { it.manifest.change() }

    private fun assertInput(
        reason: String,
        expected: Int,
        observed: Int,
        input: () -> InputObservation,
    ) = assertFailure("MG1 stage=input reason=$reason expected=$expected observed=$observed") { checkInput(input()) }

    /** The pinned certificate with one byte of its signature changed: a different claimed certificate. */
    private fun otherCertificate(): X509Certificate {
        val encoded = certificate.encoded.clone()
        encoded[encoded.size - 1] = (encoded[encoded.size - 1].toInt() xor 1).toByte()
        val other = CertificateFactory.getInstance("X.509").generateCertificate(encoded.inputStream()) as X509Certificate
        check(sha256(other.encoded) != Release.SIGNER_SHA256)
        return other
    }
}

internal fun Document.application(): Element = documentElement.childElements("application").single()

internal fun Document.usesSdk(): Element = documentElement.childElements("uses-sdk").single()

internal fun Document.component(
    tag: String,
    name: String,
): Element = application().childElements(tag).single { it.attributeOrNull("android:name") == name }

/** The elements named [tag] at any depth, for tests that find an element by tag alone. */
internal fun Document.elementsNamed(tag: String): List<Element> = allElements().filter { it.tagName == tag }

/** Removes [element] from its parent and returns it. */
internal fun remove(element: Element): Element {
    element.parentNode.removeChild(element)
    return element
}
