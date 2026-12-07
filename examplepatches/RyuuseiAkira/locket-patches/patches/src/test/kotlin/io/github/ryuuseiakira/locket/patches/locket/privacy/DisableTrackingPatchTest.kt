// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/DisableTrackingPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for DisableTrackingPatch

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patcher.xml.XmlElement
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.setOrAppendMetaData
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DisableTrackingPatchTest {
    @Test
    fun `patch metadata, compatibility, and spoof dependency are configured properly`() {
        assertEquals("Disable tracking and analytics", disableTrackingPatch.name)
        assertTrue(disableTrackingPatch.default)
        assertEquals(1, disableTrackingPatch.compatibility?.size)
        val compat = disableTrackingPatch.compatibility?.single()
        assertEquals("com.locket.Locket", compat?.packageName)
        assertTrue(compat?.targets?.any { it.version == "1.247.1" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.3" } == true)
        assertTrue(spoofSignaturePatch in disableTrackingPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in disableTrackingPatch.dependencies)
    }

    @Test
    fun `resolveNativeAnalyticsHelperClass resolves helper from setUserId or constructor fallback`() {
        val fromSetUserId = resolveNativeAnalyticsHelperClass(
            setUserIdCalls = sequenceOf(
                MethodCallSite("Ljava/lang/StringBuilder;", "append", listOf("Ljava/lang/String;"), "Ljava/lang/StringBuilder;"),
                MethodCallSite("Ljf/b;", "l", listOf("Ljava/lang/String;"), "V"),
            ),
            analyticsModuleInitCalls = emptySequence(),
        )
        assertEquals("Ljf/b;", fromSetUserId)

        val fromInitFallback = resolveNativeAnalyticsHelperClass(
            setUserIdCalls = emptySequence(),
            analyticsModuleInitCalls = sequenceOf(
                MethodCallSite("Lcom/facebook/react/bridge/ReactContextBaseJavaModule;", "<init>", listOf("Landroid/content/Context;"), "V"),
                MethodCallSite("Lkg/c;", "<init>", listOf("Landroid/content/Context;"), "V"),
            ),
        )
        assertEquals("Lkg/c;", fromInitFallback)

        val absent = resolveNativeAnalyticsHelperClass(
            setUserIdCalls = emptySequence(),
            analyticsModuleInitCalls = emptySequence(),
        )
        assertNull(absent)
    }

    @Test
    fun `manifest metadata overrides cover analytics, adid, consent, and performance flags without duplicates`() {
        val keys = MANIFEST_TRACKING_META_DATA.map { it.first }
        assertEquals(keys.size, keys.distinct().size)

        val byKey = MANIFEST_TRACKING_META_DATA.toMap()
        assertEquals("false", byKey["firebase_analytics_collection_enabled"])
        assertEquals("true", byKey["firebase_analytics_collection_deactivated"])
        assertEquals("false", byKey["google_analytics_adid_collection_enabled"])
        assertEquals("false", byKey["google_analytics_ssaid_collection_enabled"])
        assertEquals("false", byKey["google_analytics_automatic_screen_reporting_enabled"])
        assertEquals("false", byKey["google_analytics_default_allow_analytics_storage"])
        assertEquals("false", byKey["google_analytics_default_allow_ad_storage"])
        assertEquals("false", byKey["google_analytics_default_allow_ad_user_data"])
        assertEquals("false", byKey["google_analytics_default_allow_ad_personalization_signals"])
        assertEquals("false", byKey["firebase_performance_collection_enabled"])
        assertEquals("true", byKey["firebase_performance_collection_deactivated"])
        assertEquals("false", byKey["firebase_crashlytics_collection_enabled"])
        assertEquals("false", byKey["firebase_sessions_enabled"])
    }

    @Test
    fun `setOrAppendMetaData updates existing entries and appends missing tracking flags`() {
        val application = TestXmlElement(tag = "application")
        application.appendChild("meta-data") {
            setAttribute("android:name", "firebase_analytics_collection_enabled")
            setAttribute("android:value", "true")
        }
        application.appendChild("meta-data") {
            setAttribute("android:name", "custom_keep")
            setAttribute("android:value", "keep")
        }

        for ((name, value) in MANIFEST_TRACKING_META_DATA) {
            application.setOrAppendMetaData(name, value)
        }

        val metaByName = application.children("meta-data")
            .associate { it.attribute("android:name")!! to it.attribute("android:value")!! }
        assertEquals("keep", metaByName["custom_keep"])
        for ((name, expectedValue) in MANIFEST_TRACKING_META_DATA) {
            assertEquals(expectedValue, metaByName[name])
        }
        assertEquals(1, application.children("meta-data").count { it.attribute("android:name") == "firebase_analytics_collection_enabled" })
    }

    @Test
    fun `native analytics helper guards init with isActive and null-checks SDK fields on void virtual methods`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val patchSource = File(
            repoRoot,
            "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/DisableTrackingPatch.kt",
        ).readText()

        assertTrue(
            patchSource.contains("->isActive(Ljava/lang/String;)Z") &&
                patchSource.contains(":cond_allow_tracking_init"),
            "helperInitMethod must guard early return behind isActive(DISABLE_TRACKING) to avoid Master Pause cold-start NPE.",
        )
        assertTrue(
            patchSource.contains("if-nez v0, :cond_sdk_ready_") &&
                patchSource.contains("localRegisterCount() in 1..15"),
            "helperClassDef void virtual methods must null-check reference SDK fields before guardVoidEarly.",
        )
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (dir != null) {
                if (File(dir, "patches/src/main/kotlin").isDirectory) {
                    return dir
                }
                val nested = File(dir, "locket-patches")
                if (File(nested, "patches/src/main/kotlin").isDirectory) {
                    return nested
                }
            }
            dir = dir?.parentFile
        }
        return null
    }

    private class TestXmlElement(
        override var tag: String,
        private val attrs: LinkedHashMap<String, String> = linkedMapOf(),
    ) : XmlElement {
        override val parent: XmlElement? = null
        override val children: MutableList<XmlElement> = mutableListOf()
        override var text: String = ""
        override val attributeNames: List<String> get() = attrs.keys.toList()
        override fun attribute(name: String): String? = attrs[name]
        override fun setAttribute(name: String, value: String) { attrs[name] = value }
        override fun removeAttribute(name: String) { attrs.remove(name) }
        override fun elementByAttribute(name: String, value: String): XmlElement =
            elementByAttributeOrNull(name, value) ?: error("Missing $name=$value")
        override fun insertChild(index: Int, tag: String, init: XmlElement.() -> Unit): XmlElement =
            TestXmlElement(tag).apply(init).also { children.add(index, it) }
        override fun insertCopy(index: Int, source: XmlElement): XmlElement =
            insertChild(index, source.tag) { copyAttributesFrom(source) }
        override fun remove() {}
        override fun removeChildren() { children.clear() }
    }
}
