package dev.abotmaker.ramblerenhancements.patches

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class RamblerSpoofVersionPatchTest {
    @Test
    fun `patch metadata defaults off with validated versionCode option`() {
        val patch = ramblerSpoofVersionPatch
        assertEquals(SPOOF_VERSION_PATCH_NAME, patch.name)
        assertFalse(patch.default)
        assertTrue(patch.description.orEmpty().contains("18.5.4"))
        val opt = patch.options[SPOOF_VERSION_CODE_OPTION_KEY]
        assertNotNull(opt)
        assertEquals(SPOOF_VERSION_CODE_DEFAULT, opt.default)
        assertEquals(SPOOF_VERSION_CODE_DEFAULT, opt.value)
        assertTrue(opt.required)
        assertEquals(SPOOF_VERSION_CODE_PRESETS, opt.values)
        assertEquals(2100000000, parseValidSpoofVersionCode("2100000000"))
        assertEquals(2147483647, parseValidSpoofVersionCode("2147483647"))
        assertEquals(999999999, parseValidSpoofVersionCode("999999999"))
        assertEquals(1, parseValidSpoofVersionCode("1"))
        listOf(null, "", " ", "0", "-1", "0123", " 2100000000", "2100000000 ", "2147483648", "9999999999", "18.5.4", "abc")
            .forEach { assertNull("Expected invalid: $it", parseValidSpoofVersionCode(it)) }
    }

    @Test
    fun `applySpoofVersionCode updates namespace-aware manifest without altering versionName or package`() {
        val doc = parseTestXml(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android"
                package="com.google.android.inputmethod.latin"
                android:versionCode="176049702"
                android:versionCodeMajor="5"
                android:versionName="18.5.4.993608717-release-arm64-v8a">
              <application />
            </manifest>
            """,
            namespaceAware = true,
        )
        applySpoofVersionCode(doc, 2100000000)
        applySpoofVersionCode(doc, 2100000000)
        val root = doc.documentElement
        assertEquals("2100000000", root.getAttributeNS(ANDROID_NS, "versionCode"))
        assertEquals("18.5.4.993608717-release-arm64-v8a", root.getAttributeNS(ANDROID_NS, "versionName"))
        assertEquals("com.google.android.inputmethod.latin", root.getAttribute("package"))
        assertNull(root.getAttributeNodeNS(ANDROID_NS, "versionCodeMajor"))
        assertEquals(1, (0 until root.attributes.length).count {
            val a = root.attributes.item(it)
            a.localName == "versionCode" || a.nodeName == "android:versionCode"
        })
    }

    @Test
    fun `applySpoofVersionCode updates namespace-unaware manifest and removes versionCodeMajor`() {
        val doc = parseTestXml(
            """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android"
                package="com.google.android.inputmethod.latin"
                android:versionCode="176049702"
                android:versionCodeMajor="1"
                android:versionName="18.5.4.993608717-release-arm64-v8a">
              <application />
            </manifest>
            """,
            namespaceAware = false,
        )
        applySpoofVersionCode(doc, 999999999)
        val root = doc.documentElement
        assertEquals("999999999", root.getAttribute("android:versionCode"))
        assertEquals("18.5.4.993608717-release-arm64-v8a", root.getAttribute("android:versionName"))
        assertEquals("com.google.android.inputmethod.latin", root.getAttribute("package"))
        assertNull(root.getAttributeNode("android:versionCodeMajor"))
        assertEquals(1, (0 until root.attributes.length).count { root.attributes.item(it).nodeName == "android:versionCode" })
    }

    @Test
    fun `applySpoofVersionCode fails closed on missing versionCode or non-manifest root`() {
        val missing = parseTestXml(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.inputmethod.latin" />""",
            namespaceAware = true,
        )
        assertThrows(IllegalStateException::class.java) { applySpoofVersionCode(missing, 2100000000) }
        val wrongRoot = parseTestXml("""<application />""", namespaceAware = true)
        assertThrows(IllegalStateException::class.java) { applySpoofVersionCode(wrongRoot, 2100000000) }
        assertThrows(IllegalArgumentException::class.java) { applySpoofVersionCode(missing, 0) }
    }
}
