package me.toidicakhia.patches.util

import app.morphe.patcher.patch.*

import app.morphe.patcher.patch.PatchException
import java.io.File
import java.nio.file.Files
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*
import org.w3c.dom.Document
import org.w3c.dom.Element

class DocumentExtensionsTest {
    private fun parse(xml: String): Document =
        DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(xml.byteInputStream())

    @Test
    fun `addMetaData does not overwrite nested activity meta-data`() {
        val doc = parse(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application>
                    <activity android:name=".Main">
                        <meta-data android:name="shared_key" android:value="activity_val"/>
                    </activity>
                </application>
            </manifest>
            """.trimIndent(),
        )
        doc.addMetaData("shared_key", "app_val")

        val activityMeta = (doc.getElementsByTagName("activity").item(0) as Element)
            .getElementsByTagName("meta-data").item(0) as Element
        assertEquals("activity_val", activityMeta.getAttribute("android:value"))

        val app = doc.getElementsByTagName("application").item(0) as Element
        val directAppMetas = (0 until app.childNodes.length)
            .mapNotNull { app.childNodes.item(it) as? Element }
            .filter { it.tagName == "meta-data" }
        assertEquals(1, directAppMetas.size)
        assertEquals("app_val", directAppMetas[0].getAttribute("android:value"))
    }

    @Test
    fun `addMetaData updates direct application meta-data and removes android resource`() {
        val doc = parse(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application>
                    <meta-data android:name="shared_key" android:resource="@xml/old_res"/>
                </application>
            </manifest>
            """.trimIndent(),
        )
        doc.addMetaData("shared_key", "new_val")

        val app = doc.getElementsByTagName("application").item(0) as Element
        val directAppMetas = (0 until app.childNodes.length)
            .mapNotNull { app.childNodes.item(it) as? Element }
            .filter { it.tagName == "meta-data" }
        assertEquals(1, directAppMetas.size)
        assertEquals("new_val", directAppMetas[0].getAttribute("android:value"))
        assertFalse(directAppMetas[0].hasAttribute("android:resource"))
    }

    @Test
    fun `addMetaData throws when application element is missing`() {
        val doc = parse("""<manifest xmlns:android="http://schemas.android.com/apk/res/android"/>""")
        assertFailsWith<PatchException> {
            doc.addMetaData("shared_key", "app_val")
        }
    }

    @Test
    fun `addUserTrustAnchors preserves system CAs when creating trust-anchors`() {
        val doc = parse(
            """<network-security-config>
                <base-config cleartextTrafficPermitted="false"/>
            </network-security-config>
            """.trimIndent(),
        )
        doc.addUserTrustAnchors(createIfMissing = true)

        val certs = (0 until doc.getElementsByTagName("certificates").length)
            .map { doc.getElementsByTagName("certificates").item(it) as Element }
        assertTrue(certs.any { it.getAttribute("src") == "system" }, "System CA store must be kept")
        val user = certs.single { it.getAttribute("src") == "user" }
        assertEquals("true", user.getAttribute("overridePins"))
        assertEquals(listOf("system", "user"), certs.map { it.getAttribute("src") })
    }

    @Test
    fun `addUserTrustAnchors handles nested domain-config and existing trust-anchors`() {
        val doc = parse(
            """<network-security-config>
                <base-config>
                    <trust-anchors>
                        <certificates src="system"/>
                        <certificates src="user"/>
                    </trust-anchors>
                </base-config>
                <domain-config>
                    <domain includeSubdomains="true">example.com</domain>
                    <domain-config>
                        <domain includeSubdomains="true">sub.example.com</domain>
                        <trust-anchors>
                            <certificates src="system"/>
                        </trust-anchors>
                    </domain-config>
                </domain-config>
            </network-security-config>
            """.trimIndent(),
        )
        doc.addUserTrustAnchors(createIfMissing = true)

        val baseAnchors = (doc.getElementsByTagName("base-config").item(0) as Element)
            .let { block -> (0 until block.childNodes.length).mapNotNull { block.childNodes.item(it) as? Element } }
            .filter { it.tagName == "trust-anchors" }
        assertEquals(1, baseAnchors.size)
        val baseCerts = (0 until baseAnchors[0].childNodes.length)
            .mapNotNull { baseAnchors[0].childNodes.item(it) as? Element }
            .filter { it.tagName == "certificates" }
        assertEquals(2, baseCerts.size)
        assertEquals("true", baseCerts.single { it.getAttribute("src") == "user" }.getAttribute("overridePins"))

        // Outer domain-config had no direct trust-anchors; nested domain-config's trust-anchors must not mask it.
        val outerDomain = doc.getElementsByTagName("domain-config").item(0) as Element
        val outerDirectAnchors = (0 until outerDomain.childNodes.length)
            .mapNotNull { outerDomain.childNodes.item(it) as? Element }
            .filter { it.tagName == "trust-anchors" }
        assertEquals(1, outerDirectAnchors.size)
        val outerCerts = (0 until outerDirectAnchors[0].childNodes.length)
            .mapNotNull { outerDirectAnchors[0].childNodes.item(it) as? Element }
            .filter { it.tagName == "certificates" }
        assertEquals(listOf("system", "user"), outerCerts.map { it.getAttribute("src") })

        val innerDomain = doc.getElementsByTagName("domain-config").item(1) as Element
        val innerDirectAnchors = (0 until innerDomain.childNodes.length)
            .mapNotNull { innerDomain.childNodes.item(it) as? Element }
            .filter { it.tagName == "trust-anchors" }
        assertEquals(1, innerDirectAnchors.size)
        val innerCerts = (0 until innerDirectAnchors[0].childNodes.length)
            .mapNotNull { innerDirectAnchors[0].childNodes.item(it) as? Element }
            .filter { it.tagName == "certificates" }
        assertEquals(listOf("system", "user"), innerCerts.map { it.getAttribute("src") })
    }

    @Test
    fun `addUserTrustAnchors throws when root or config blocks are missing`() {
        val emptyDoc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument()
        assertFailsWith<PatchException> {
            emptyDoc.addUserTrustAnchors()
        }

        val noConfigsDoc = parse("""<network-security-config><debug-overrides/></network-security-config>""")
        assertFailsWith<PatchException> {
            noConfigsDoc.addUserTrustAnchors()
        }
    }

    @Test
    fun `addUserTrustAnchors with createIfMissing false requires existing trust-anchors`() {
        val missingAnchorsDoc = parse("""<network-security-config><base-config/></network-security-config>""")
        assertFailsWith<PatchException> {
            missingAnchorsDoc.addUserTrustAnchors(createIfMissing = false)
        }

        val partialDoc = parse(
            """<network-security-config>
                <base-config/>
                <domain-config>
                    <domain>example.com</domain>
                    <trust-anchors>
                        <certificates src="system"/>
                    </trust-anchors>
                </domain-config>
            </network-security-config>
            """.trimIndent(),
        )
        partialDoc.addUserTrustAnchors(createIfMissing = false)

        val base = partialDoc.getElementsByTagName("base-config").item(0) as Element
        assertEquals(0, base.getElementsByTagName("trust-anchors").length)
        val domainUser = (partialDoc.getElementsByTagName("domain-config").item(0) as Element)
            .getElementsByTagName("certificates")
        val srcs = (0 until domainUser.length).map { (domainUser.item(it) as Element).getAttribute("src") }
        assertEquals(listOf("system", "user"), srcs)
    }

    @Test
    fun `addUserTrustAnchors adds missing system certificates to existing user-only or empty trust-anchors`() {
        val doc = parse(
            """<network-security-config>
                <base-config>
                    <trust-anchors>
                        <certificates src="user"/>
                    </trust-anchors>
                </base-config>
                <domain-config>
                    <domain includeSubdomains="true">example.com</domain>
                    <trust-anchors/>
                </domain-config>
            </network-security-config>
            """.trimIndent(),
        )
        doc.addUserTrustAnchors(createIfMissing = false)

        for (tag in listOf("base-config", "domain-config")) {
            val block = doc.getElementsByTagName(tag).item(0) as Element
            val anchors = block.getElementsByTagName("trust-anchors").item(0) as Element
            val certs = (0 until anchors.childNodes.length)
                .mapNotNull { anchors.childNodes.item(it) as? Element }
                .filter { it.tagName == "certificates" }
            assertEquals(listOf("system", "user"), certs.map { it.getAttribute("src") })
            assertEquals("true", certs.single { it.getAttribute("src") == "user" }.getAttribute("overridePins"))
        }
    }

    @Test
    fun `addUserTrustAnchors preserves explicit raw trust-anchors without forcing system CAs`() {
        val doc = parse(
            """<network-security-config>
                <base-config>
                    <trust-anchors>
                        <certificates src="@raw/custom_ca"/>
                    </trust-anchors>
                </base-config>
                <domain-config>
                    <domain includeSubdomains="true">pinned.example.com</domain>
                    <trust-anchors>
                        <certificates src="@raw/pinned_ca"/>
                        <certificates src="user"/>
                    </trust-anchors>
                </domain-config>
            </network-security-config>
            """.trimIndent(),
        )
        doc.addUserTrustAnchors(createIfMissing = false)
        // Re-running must remain idempotent and still omit system CAs.
        doc.addUserTrustAnchors(createIfMissing = false)

        val baseAnchors = (doc.getElementsByTagName("base-config").item(0) as Element)
            .getElementsByTagName("trust-anchors").item(0) as Element
        val baseCerts = (0 until baseAnchors.childNodes.length)
            .mapNotNull { baseAnchors.childNodes.item(it) as? Element }
            .filter { it.tagName == "certificates" }
        assertEquals(listOf("@raw/custom_ca", "user"), baseCerts.map { it.getAttribute("src") })
        assertEquals("true", baseCerts.single { it.getAttribute("src") == "user" }.getAttribute("overridePins"))

        val domainAnchors = (doc.getElementsByTagName("domain-config").item(0) as Element)
            .getElementsByTagName("trust-anchors").item(0) as Element
        val domainCerts = (0 until domainAnchors.childNodes.length)
            .mapNotNull { domainAnchors.childNodes.item(it) as? Element }
            .filter { it.tagName == "certificates" }
        assertEquals(listOf("@raw/pinned_ca", "user"), domainCerts.map { it.getAttribute("src") })
        assertEquals("true", domainCerts.single { it.getAttribute("src") == "user" }.getAttribute("overridePins"))
    }

    private fun withResourceContext(
        manifestXml: String,
        extraFiles: Map<String, String> = emptyMap(),
        block: () -> Unit,
    ) {
        val tempRoot = Files.createTempDirectory("doc-ext-test-").toFile()
        try {
            val apkFile = File(tempRoot, "test.apk")
            val binaryManifest = File(tempRoot, "AndroidManifest.xml")
            val resourcesArsc = File(tempRoot, "resources.arsc")
            val workDir = File(tempRoot, "work")

            val tableCls = Class.forName("com.reandroid.arsc.chunk.TableBlock")
            val pkgCls = Class.forName("com.reandroid.arsc.chunk.PackageBlock")
            val table = tableCls.getConstructor().newInstance()
            val pkg = tableCls.getMethod("getOrCreatePackage", Int::class.javaPrimitiveType, String::class.java)
                .invoke(table, 0x7f, "com.example.test")

            val manifestCls = Class.forName("com.reandroid.arsc.chunk.xml.AndroidManifestBlock")
            val manifest = manifestCls.getConstructor().newInstance()
            manifestCls.getMethod("setPackageBlock", pkgCls).invoke(manifest, pkg)
            manifestCls.getMethod("setPackageName", String::class.java)
                .invoke(manifest, "com.example.test")
            manifestCls.getMethod("setVersionCode", Int::class.javaPrimitiveType)
                .invoke(manifest, 1)
            manifestCls.getMethod("setVersionName", String::class.java)
                .invoke(manifest, "1.0")
            manifestCls.getMethod("refreshFull").invoke(manifest)
            manifestCls.getMethod("writeBytes", File::class.java)
                .invoke(manifest, binaryManifest)

            tableCls.getMethod("refreshFull").invoke(table)
            tableCls.getMethod("writeBytes", File::class.java)
                .invoke(table, resourcesArsc)

            ZipOutputStream(apkFile.outputStream()).use { zip ->
                zip.putNextEntry(ZipEntry("AndroidManifest.xml"))
                zip.write(binaryManifest.readBytes())
                zip.closeEntry()
                zip.putNextEntry(ZipEntry("resources.arsc"))
                zip.write(resourcesArsc.readBytes())
                zip.closeEntry()
            }

            openResourceTestContext(apkFile, workDir).use {
                // Seed decoded manifest/resource files in the resource directory as apktool would.
                resourceFile("AndroidManifest.xml").apply {
                    parentFile?.mkdirs()
                    writeText(manifestXml)
                }
                for ((path, content) in extraFiles) {
                    resourceFile(path).apply {
                        parentFile?.mkdirs()
                        writeText(content)
                    }
                }
                block()
            }
        } finally {
            tempRoot.deleteRecursively()
        }
    }

    @Test
    fun `trustUserCertificatesConfig creates config and preserves manifest cleartext setting`() {
        withResourceContext(
            manifestXml = """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application android:usesCleartextTraffic="true"/></manifest>""",
        ) {
            trustUserCertificatesConfig("network_security_config")

            document("AndroidManifest.xml").use { doc ->
                val app = doc.getElementsByTagName("application").item(0) as Element
                assertEquals("@xml/network_security_config", app.getAttribute("android:networkSecurityConfig"))
            }
            val generated = parse(resourceFile("res/xml/network_security_config.xml").readText())
            val baseConfig = generated.getElementsByTagName("base-config").item(0) as Element
            assertEquals("true", baseConfig.getAttribute("cleartextTrafficPermitted"))
            val certs = (0 until generated.getElementsByTagName("certificates").length)
                .map { generated.getElementsByTagName("certificates").item(it) as Element }
            assertEquals(listOf("system", "user"), certs.map { it.getAttribute("src") })
            assertEquals("true", certs.single { it.getAttribute("src") == "user" }.getAttribute("overridePins"))
        }

        withResourceContext(
            manifestXml = """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application/></manifest>""",
        ) {
            trustUserCertificatesConfig("wifikey_network_security_config", fallbackCleartext = true)

            val generated = parse(resourceFile("res/xml/wifikey_network_security_config.xml").readText())
            val baseConfig = generated.getElementsByTagName("base-config").item(0) as Element
            assertEquals("true", baseConfig.getAttribute("cleartextTrafficPermitted"))
        }

        withResourceContext(
            manifestXml = """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application android:usesCleartextTraffic="false"/></manifest>""",
        ) {
            trustUserCertificatesConfig("wifikey_network_security_config", fallbackCleartext = true)

            val generated = parse(resourceFile("res/xml/wifikey_network_security_config.xml").readText())
            val baseConfig = generated.getElementsByTagName("base-config").item(0) as Element
            assertEquals("false", baseConfig.getAttribute("cleartextTrafficPermitted"))
        }
    }

    @Test
    fun `trustUserCertificatesConfig updates existing referenced config without replacing attribute`() {
        withResourceContext(
            manifestXml = """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application android:networkSecurityConfig="@xml/custom_nsc"/></manifest>""",
            extraFiles = mapOf(
                "res/xml/custom_nsc.xml" to
                    """<network-security-config><base-config cleartextTrafficPermitted="false"/></network-security-config>""",
            ),
        ) {
            trustUserCertificatesConfig("network_security_config")

            document("AndroidManifest.xml").use { doc ->
                val app = doc.getElementsByTagName("application").item(0) as Element
                assertEquals("@xml/custom_nsc", app.getAttribute("android:networkSecurityConfig"))
            }
            assertFalse(resourceFile("res/xml/network_security_config.xml").exists())
            document("res/xml/custom_nsc.xml").use { config ->
                val certs = (0 until config.getElementsByTagName("certificates").length)
                    .map { config.getElementsByTagName("certificates").item(it) as Element }
                assertEquals(listOf("system", "user"), certs.map { it.getAttribute("src") })
                assertEquals("true", certs.single { it.getAttribute("src") == "user" }.getAttribute("overridePins"))
            }
        }
    }

    @Test
    fun `trustUserCertificatesConfig falls back when referenced xml is missing and fails without application`() {
        withResourceContext(
            manifestXml = """<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application android:networkSecurityConfig="@xml/missing"/></manifest>""",
        ) {
            trustUserCertificatesConfig("fallback_nsc")

            document("AndroidManifest.xml").use { doc ->
                val app = doc.getElementsByTagName("application").item(0) as Element
                assertEquals("@xml/fallback_nsc", app.getAttribute("android:networkSecurityConfig"))
            }
            assertTrue(resourceFile("res/xml/fallback_nsc.xml").exists())
        }

        withResourceContext(
            manifestXml = """<manifest xmlns:android="http://schemas.android.com/apk/res/android"/>""",
        ) {
            assertFailsWith<PatchException> {
                trustUserCertificatesConfig("network_security_config")
            }
        }
    }

    @Test
    fun `addActivity adds activity with optional attributes and is idempotent`() {
        val doc = parse(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android">
                <application/>
            </manifest>
            """.trimIndent(),
        )
        doc.addActivity(
            name = "com.example.ExtraActivity",
            exported = false,
            label = "Example Extra",
            screenOrientation = "sensorPortrait",
            theme = "@style/AppTheme.Settings",
        )
        doc.addActivity(name = "com.example.ExtraActivity", theme = "@style/Other")

        val app = doc.getElementsByTagName("application").item(0) as Element
        val activities = (0 until app.childNodes.length)
            .mapNotNull { app.childNodes.item(it) as? Element }
            .filter { it.tagName == "activity" }
        assertEquals(1, activities.size)
        val activity = activities.single()
        assertEquals("com.example.ExtraActivity", activity.getAttribute("android:name"))
        assertEquals("false", activity.getAttribute("android:exported"))
        assertEquals("Example Extra", activity.getAttribute("android:label"))
        assertEquals("sensorPortrait", activity.getAttribute("android:screenOrientation"))
        assertEquals("@style/AppTheme.Settings", activity.getAttribute("android:theme"))
    }

    @Test
    fun `addActivity throws when application element is missing`() {
        val doc = parse("""<manifest xmlns:android="http://schemas.android.com/apk/res/android"/>""")
        assertFailsWith<PatchException> {
            doc.addActivity(name = "com.example.ExtraActivity")
        }
    }
}
