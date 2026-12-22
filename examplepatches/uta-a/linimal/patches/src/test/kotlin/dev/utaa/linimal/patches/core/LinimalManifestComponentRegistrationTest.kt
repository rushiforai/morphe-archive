package dev.utaa.linimal.patches.core

import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LinimalManifestComponentRegistrationTest {
    @Test
    fun `Settings Activity is registered with internal attributes`() {
        val document = manifestDocument("<application />")

        LinimalManifestComponentRegistration.register(document)

        val application = document.getElementsByTagName("application").item(0) as org.w3c.dom.Element
        val activity = application.getElementsByTagName("activity").item(0) as org.w3c.dom.Element
        assertEquals(
            "dev.utaa.linimal.extension.settings.LinimalSettingsActivity",
            activity.getAttribute("android:name"),
        )
        assertEquals("false", activity.getAttribute("android:exported"))
        assertEquals("true", activity.getAttribute("android:excludeFromRecents"))
        assertEquals("Linimal", activity.getAttribute("android:label"))
        assertEquals(
            "@android:style/Theme.DeviceDefault.Light.NoActionBar",
            activity.getAttribute("android:theme"),
        )
    }

    @Test
    fun `Restart Activity runs in its own process and task without external entry`() {
        val document = manifestDocument("<application />")

        LinimalManifestComponentRegistration.register(document)

        val activities = document.getElementsByTagName("activity")
        val restart = (0 until activities.length).map { activities.item(it) as org.w3c.dom.Element }
            .single { it.getAttribute("android:name") == LinimalManifestComponentRegistration.RESTART_ACTIVITY }
        assertEquals("false", restart.getAttribute("android:exported"))
        assertEquals(LinimalManifestComponentRegistration.RESTART_PROCESS, restart.getAttribute("android:process"))
        assertEquals("dev.utaa.linimal.restart", restart.getAttribute("android:taskAffinity"))
        assertEquals("true", restart.getAttribute("android:noHistory"))
        assertEquals(0, restart.getElementsByTagName("intent-filter").length)
    }

    @Test
    fun `Tutorial Activity is registered with internal attributes and no ActionBar`() {
        val document = manifestDocument("<application />")

        LinimalManifestComponentRegistration.register(document)

        val activities = document.getElementsByTagName("activity")
        val tutorial = (0 until activities.length).map { activities.item(it) as org.w3c.dom.Element }
            .single { it.getAttribute("android:name") == LinimalManifestComponentRegistration.TUTORIAL_ACTIVITY }
        assertEquals("false", tutorial.getAttribute("android:exported"))
        assertEquals("true", tutorial.getAttribute("android:excludeFromRecents"))
        assertEquals("Linimal", tutorial.getAttribute("android:label"))
        assertEquals(
            "@android:style/Theme.DeviceDefault.Light.NoActionBar",
            tutorial.getAttribute("android:theme"),
        )
        assertEquals(0, tutorial.getElementsByTagName("intent-filter").length)
    }

    @Test
    fun `更新案内だけを非公開のダイアログとして登録する`() {
        val document = manifestDocument("<application />")
        LinimalManifestComponentRegistration.register(document)
        val activities = document.getElementsByTagName("activity")
        val modal = (0 until activities.length).map { activities.item(it) as org.w3c.dom.Element }
            .single { it.getAttribute("android:theme").contains(".Dialog.") }
        assertEquals("dev.utaa.linimal.extension.settings.LinimalUpdateActivity", modal.getAttribute("android:name"))
        assertEquals("@android:style/Theme.Material.Light.Dialog.NoActionBar", modal.getAttribute("android:theme"))
        assertEquals("false", modal.getAttribute("android:exported"))
        assertEquals("true", modal.getAttribute("android:excludeFromRecents"))
        assertEquals(0, modal.getElementsByTagName("intent-filter").length)
    }

    @Test
    fun `更新案内が登録済みならほかの Activity を追加する前に止める`() {
        val document = manifestDocument(
            """<application><activity android:name="dev.utaa.linimal.extension.settings.LinimalUpdateActivity" /></application>""",
        )
        assertFailsWith<ManifestComponentRegistrationException> {
            LinimalManifestComponentRegistration.register(document)
        }
        assertEquals(1, document.getElementsByTagName("activity").length)
    }

    @Test
    fun `already registered Tutorial Activity is rejected without duplication`() {
        val document = manifestDocument(
            """
            <application>
                <activity android:name="dev.utaa.linimal.extension.settings.LinimalTutorialActivity" />
            </application>
            """.trimIndent(),
        )

        assertFailsWith<ManifestComponentRegistrationException> {
            LinimalManifestComponentRegistration.register(document)
        }

        assertEquals(1, document.getElementsByTagName("activity").length)
    }

    @Test
    fun `Settings Activity theme has no system ActionBar`() {
        val document = manifestDocument("<application />")

        LinimalManifestComponentRegistration.register(document)

        // ActionBar 付きのテーマだと android:label が自前ヘッダーへ重なるため、NoActionBar を必須にします。
        val activity = document.getElementsByTagName("activity").item(0) as org.w3c.dom.Element
        assertTrue(activity.getAttribute("android:theme").endsWith(".NoActionBar"))
    }

    @Test
    fun `Settings Activity has no external intent filter`() {
        val document = manifestDocument("<application />")

        LinimalManifestComponentRegistration.register(document)

        val activity = document.getElementsByTagName("activity").item(0) as org.w3c.dom.Element
        assertEquals(0, activity.getElementsByTagName("intent-filter").length)
        assertFalse(activity.hasAttribute("intent-filter"))
    }

    @Test
    fun `中継プロセスを LINE と共有する場合は登録しない`() {
        for (process in listOf(":linimal_restart", "jp.naver.line.android:linimal_restart")) {
            val document = manifestDocument("""<application><service android:process="$process" /></application>""")
            val error = assertFailsWith<ManifestComponentRegistrationException> {
                LinimalManifestComponentRegistration.register(document)
            }
            assertEquals("RestartProcessAlreadyUsed", error.message)
            assertEquals(0, document.getElementsByTagName("activity").length)
        }
    }

    @Test
    fun `アプリ全体のプロセスを中継に転用しない`() {
        val document = manifestDocument("""<application android:process=":linimal_restart" />""")
        val error = assertFailsWith<ManifestComponentRegistrationException> {
            LinimalManifestComponentRegistration.register(document)
        }
        assertEquals("RestartProcessAlreadyUsed", error.message)
        assertEquals(0, document.getElementsByTagName("activity").length)
    }

    @Test
    fun `中継用の Application を分離できない場合は登録しない`() {
        for (attribute in listOf("android:name", "android:appComponentFactory")) {
            val document = manifestDocument("<application />")
            (document.getElementsByTagName("application").item(0) as org.w3c.dom.Element).removeAttribute(attribute)
            val error = assertFailsWith<ManifestComponentRegistrationException> {
                LinimalManifestComponentRegistration.register(document)
            }
            assertEquals("RestartApplicationFactoryMismatch", error.message)
            assertEquals(0, document.getElementsByTagName("activity").length)
        }
    }

    @Test
    fun `missing application is rejected`() {
        val document = manifestDocument("")

        assertFailsWith<ManifestComponentRegistrationException> {
            LinimalManifestComponentRegistration.register(document)
        }
    }

    @Test
    fun `multiple applications are rejected`() {
        val document = manifestDocument("<application /><application />")

        assertFailsWith<ManifestComponentRegistrationException> {
            LinimalManifestComponentRegistration.register(document)
        }
    }

    @Test
    fun `already registered Settings Activity is rejected without duplication`() {
        val document = manifestDocument(
            """
            <application>
                <activity android:name="dev.utaa.linimal.extension.settings.LinimalSettingsActivity" />
            </application>
            """.trimIndent(),
        )

        assertFailsWith<ManifestComponentRegistrationException> {
            LinimalManifestComponentRegistration.register(document)
        }

        assertEquals(1, document.getElementsByTagName("activity").length)
    }

    @Test
    fun `android namespace is required for safe registration`() {
        val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument()
        document.appendChild(document.createElement("manifest"))
        document.documentElement.appendChild(document.createElement("application"))

        val error = assertFailsWith<ManifestComponentRegistrationException> {
            LinimalManifestComponentRegistration.register(document)
        }

        assertTrue(error.message!!.contains("AndroidNamespaceMissing"))
    }

    private fun manifestDocument(applicationContents: String) =
        DocumentBuilderFactory.newInstance().run {
            newDocumentBuilder().parse(
                """
                <manifest xmlns:android="$ANDROID_NAMESPACE">
                    ${applicationContents.replace("<application", APPLICATION_START)}
                </manifest>
                """.trimIndent().byteInputStream(),
            )
        }

    private companion object {
        const val APPLICATION_START = "<application android:name=\"jp.naver.line.android.LineApplication\" " +
            "android:appComponentFactory=\"androidx.core.app.CoreComponentFactory\""
        const val ANDROID_NAMESPACE = "http://schemas.android.com/apk/res/android"
    }
}
