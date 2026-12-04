package app.ru_apps.yandex.install

import app.shared.childrenNamed
import org.w3c.dom.Element
import org.xml.sax.InputSource
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.*

class CredentialPermissionConflictPatchTest {
    private val androidNamespace = "http://schemas.android.com/apk/res/android"

    private fun manifest(protection: String = "signature"): Element {
        val xml = """
            <manifest xmlns:android="$androidNamespace" package="fixture.yandex">
                <permission android:name="$YANDEX_CREDENTIAL_PERMISSION" android:protectionLevel="$protection" />
                <permission android:name="fixture.yandex.PRIVATE" android:protectionLevel="signature" />
                <uses-permission android:name="$YANDEX_CREDENTIAL_PERMISSION" />
                <uses-permission-sdk-23 android:name="$YANDEX_CREDENTIAL_PERMISSION" />
                <application android:name="fixture.Application">
                    <provider android:name="fixture.Credentials" android:authorities="fixture.credentials"
                        android:permission="$YANDEX_CREDENTIAL_PERMISSION" android:exported="true" />
                    <service android:name="fixture.PrivateService" android:permission="fixture.yandex.PRIVATE" />
                </application>
            </manifest>
        """.trimIndent()
        return DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
            .newDocumentBuilder().parse(InputSource(StringReader(xml))).documentElement
    }

    @Test
    fun `only the duplicate definition is removed and every request and component gate survives`() {
        listOf("signature", "2", "0x00000002", "0X2").forEach { level ->
            val root = manifest(level)
            val retained = root.childrenNamed("permission", "uses-permission", "uses-permission-sdk-23", "application")
                .filterNot { it.nodeName == "permission" && it.getAttributeNS(androidNamespace, "name") == YANDEX_CREDENTIAL_PERMISSION }
                .map { it to it.cloneNode(true) }
            root.removeYandexCredentialDeclaration()
            assertEquals(1, root.childrenNamed("permission").size)
            retained.forEach { (node, before) ->
                assertSame(root, node.parentNode)
                assertTrue(before.isEqualNode(node), "Retained manifest node changed: ${node.nodeName}")
            }
            assertEquals(YANDEX_CREDENTIAL_PERMISSION,
                root.childrenNamed("application").single().childrenNamed("provider").single()
                    .getAttributeNS(androidNamespace, "permission"))
        }
    }

    @Test
    fun `changed protection and ambiguous declarations fail before any mutation`() {
        val changed = listOf("normal", "dangerous", "signature|privileged", "0x12", "0", "", "unknown")
            .map(::manifest) + listOf(
            manifest().also { root -> root.appendChild(root.childrenNamed("permission").first().cloneNode(true)) },
            manifest().also { root -> root.removeChild(root.childrenNamed("permission").first()) },
        )
        changed.forEach { root ->
            val before = root.cloneNode(true)
            assertFailsWith<IllegalArgumentException> { root.removeYandexCredentialDeclaration() }
            assertTrue(before.isEqualNode(root))
        }
    }
}
