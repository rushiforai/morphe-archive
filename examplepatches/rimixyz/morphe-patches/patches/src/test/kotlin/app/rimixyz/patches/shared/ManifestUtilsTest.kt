package app.rimixyz.patches.shared

import app.morphe.patcher.xml.ResourceXml
import app.morphe.patcher.xml.XmlElement
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory

class ManifestUtilsTest {

    @Test
    fun `upserts metadata removes tracking permissions and strips telemetry components`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.example.app">
                <uses-permission android:name="android.permission.INTERNET" />
                <uses-permission android:name="$PERM_GMS_AD_ID" />
                <uses-permission android:name="$PERM_ADSERVICES_TOPICS" />
                <application android:name=".App">
                    <meta-data android:name="$FIREBASE_ANALYTICS_ENABLED_KEY" android:value="true" />
                    <provider android:name="com.example.KeepProvider" />
                    <provider android:name="com.google.firebase.provider.FirebaseInitProvider" />
                    <service android:name="com.google.android.gms.measurement.AppMeasurementService" />
                    <service android:name="com.example.KeepService" />
                </application>
            </manifest>
        """.trimIndent()

        parseManifest(xml).use { manifest ->
            hardenManifestPrivacy(
                manifest = manifest,
                patchLabel = "TestPatch",
                metaData = mapOf(
                    FIREBASE_ANALYTICS_ENABLED_KEY to "false",
                    FIREBASE_ANALYTICS_DEACTIVATED_KEY to "true",
                ),
                removePermissions = setOf(PERM_GMS_AD_ID, PERM_ADSERVICES_TOPICS),
                removeComponents = setOf(
                    "com.google.firebase.provider.FirebaseInitProvider",
                    "com.google.android.gms.measurement.AppMeasurementService",
                ),
                requireAllPermissionsPresent = true,
            )

            val remainingPerms = manifest.root.children("uses-permission")
                .map { it.attribute(ANDROID_ATTR_NAME) }
            assertEquals(listOf("android.permission.INTERNET"), remainingPerms)

            val app = manifest.elements("application").single()
            val metaValues = app.children("meta-data")
                .associate { it.attribute(ANDROID_ATTR_NAME) to it.attribute(ANDROID_ATTR_VALUE) }
            assertEquals("false", metaValues[FIREBASE_ANALYTICS_ENABLED_KEY])
            assertEquals("true", metaValues[FIREBASE_ANALYTICS_DEACTIVATED_KEY])

            val remainingProviders = app.children("provider").map { it.attribute(ANDROID_ATTR_NAME) }
            val remainingServices = app.children("service").map { it.attribute(ANDROID_ATTR_NAME) }
            assertEquals(listOf("com.example.KeepProvider"), remainingProviders)
            assertEquals(listOf("com.example.KeepService"), remainingServices)
        }
    }

    @Test
    fun `rejects duplicate metadata unless allowMultipleMetaData is enabled`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.example.app">
                <application>
                    <meta-data android:name="$FIREBASE_ANALYTICS_ENABLED_KEY" android:value="true" />
                    <meta-data android:name="$FIREBASE_ANALYTICS_ENABLED_KEY" android:value="true" />
                </application>
            </manifest>
        """.trimIndent()

        parseManifest(xml).use { manifest ->
            assertThrows(IllegalStateException::class.java) {
                hardenManifestPrivacy(
                    manifest = manifest,
                    patchLabel = "StrictPatch",
                    metaData = mapOf(FIREBASE_ANALYTICS_ENABLED_KEY to "false"),
                    allowMultipleMetaData = false,
                )
            }
        }

        parseManifest(xml).use { manifest ->
            hardenManifestPrivacy(
                manifest = manifest,
                patchLabel = "MultiMetaPatch",
                metaData = mapOf(FIREBASE_ANALYTICS_ENABLED_KEY to "false"),
                allowMultipleMetaData = true,
            )

            val values = manifest.elements("application").single()
                .children("meta-data")
                .map { it.attribute(ANDROID_ATTR_VALUE) }
            assertEquals(listOf("false", "false"), values)
        }
    }

    @Test
    fun `enforces strict permission presence guards`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.example.app">
                <uses-permission android:name="$PERM_GMS_AD_ID" />
                <application />
            </manifest>
        """.trimIndent()

        parseManifest(xml).use { manifest ->
            val missingOneError = assertThrows(IllegalStateException::class.java) {
                hardenManifestPrivacy(
                    manifest = manifest,
                    patchLabel = "RequireAllPatch",
                    removePermissions = setOf(PERM_GMS_AD_ID, PERM_ADSERVICES_AD_ID),
                    requireAllPermissionsPresent = true,
                )
            }
            assertTrue(missingOneError.message!!.contains("RequireAllPatch"))
        }

        parseManifest(xml).use { manifest ->
            val missingAnyError = assertThrows(IllegalStateException::class.java) {
                hardenManifestPrivacy(
                    manifest = manifest,
                    patchLabel = "RequireAnyPatch",
                    removePermissions = setOf(PERM_ADSERVICES_AD_ID),
                    requireAnyPermissionPresent = true,
                )
            }
            assertTrue(missingAnyError.message!!.contains("RequireAnyPatch"))
        }
    }

    @Test
    fun `fails cleanly when application element is missing`() {
        val xml = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.example.app" />
        """.trimIndent()

        parseManifest(xml).use { manifest ->
            val error = assertThrows(IllegalStateException::class.java) {
                hardenManifestPrivacy(
                    manifest = manifest,
                    patchLabel = "NoAppPatch",
                    metaData = mapOf(FIREBASE_ANALYTICS_ENABLED_KEY to "false"),
                )
            }
            assertTrue(error.message!!.contains("esperado 1 elemento application"))
        }
    }

    private fun parseManifest(xml: String): ResourceXml {
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = false }
        val doc = factory.newDocumentBuilder().parse(InputSource(StringReader(xml)))
        return InMemoryResourceXml(fromDomElement(doc.documentElement, parent = null))
    }

    private fun fromDomElement(element: Element, parent: InMemoryXmlElement?): InMemoryXmlElement {
        val node = InMemoryXmlElement(tag = element.tagName, parent = parent)
        val attrs = element.attributes
        for (i in 0 until attrs.length) {
            val attr = attrs.item(i)
            node.setAttribute(attr.nodeName, attr.nodeValue)
        }
        val childNodes = element.childNodes
        for (i in 0 until childNodes.length) {
            val child = childNodes.item(i)
            if (child.nodeType == Node.ELEMENT_NODE) {
                node.mutableChildren.add(fromDomElement(child as Element, parent = node))
            }
        }
        return node
    }

    private class InMemoryResourceXml(override val root: XmlElement) : ResourceXml {
        override fun close() = Unit
    }

    private class InMemoryXmlElement(
        override var tag: String,
        override var parent: InMemoryXmlElement? = null,
    ) : XmlElement {
        val mutableChildren = mutableListOf<InMemoryXmlElement>()
        private val attrs = linkedMapOf<String, String>()

        override val children: List<XmlElement>
            get() = mutableChildren.toList()

        override var text: String = ""

        override val attributeNames: List<String>
            get() = attrs.keys.toList()

        override fun attribute(name: String): String? = attrs[name]

        override fun setAttribute(name: String, value: String) {
            attrs[name] = value
        }

        override fun removeAttribute(name: String) {
            attrs.remove(name)
        }

        override fun elementByAttribute(name: String, value: String): XmlElement =
            elements(null).first { it.attribute(name) == value }

        override fun insertChild(
            index: Int,
            tag: String,
            init: XmlElement.() -> Unit,
        ): XmlElement {
            val child = InMemoryXmlElement(tag = tag, parent = this)
            mutableChildren.add(index, child)
            child.init()
            return child
        }

        override fun insertCopy(index: Int, source: XmlElement): XmlElement {
            val copy = InMemoryXmlElement(tag = source.tag, parent = this)
            copy.text = source.text
            for (attrName in source.attributeNames) {
                source.attribute(attrName)?.let { copy.setAttribute(attrName, it) }
            }
            for (child in source.children) {
                copy.insertCopy(copy.mutableChildren.size, child)
            }
            mutableChildren.add(index, copy)
            return copy
        }

        override fun remove() {
            parent?.mutableChildren?.remove(this)
            parent = null
        }

        override fun removeChildren() {
            mutableChildren.forEach { it.parent = null }
            mutableChildren.clear()
        }
    }
}
