// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.capcut

import app.morphe.patcher.patch.PatchException
import org.junit.jupiter.api.Test
import org.w3c.dom.Element
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class CapCutPatchesTest {
    @Test fun cloneSeparatesProvidersWithoutRedirectingExternalQueries() {
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(
            """<manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.lemon.lvoverseas">
              <permission android:name="cc.private"/>
              <uses-permission android:name="cc.private"/>
              <uses-permission android:name="android.permission.INTERNET"/>
              <permission android:name="com.lemon.lvoverseas.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"/>
              <uses-permission android:name="com.lemon.lvoverseas.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"/>
              <queries><provider android:authorities="external"/></queries>
              <application android:name=".App">
                <activity-alias android:name="Alias" android:targetActivity=".Main"/>
                <provider android:name="other.Provider" android:permission="cc.private"
                  android:authorities="com.lemon.lvoverseas.provider;other.provider"/>
              </application></manifest>""".byteInputStream(),
        )
        isolateCapCut(doc)
        fun attr(tag: String, key: String, index: Int = 0) =
            (doc.getElementsByTagName(tag).item(index) as Element).getAttribute("android:$key")
        assertEquals("com.lemon.lvoverseas.x0r", doc.documentElement.getAttribute("package"))
        assertEquals("com.lemon.lvoverseas.Main", attr("activity-alias", "targetActivity"))
        assertEquals("external", attr("provider", "authorities"))
        assertEquals("com.lemon.lvoverseas.x0r.provider;other.provider.x0r", attr("provider", "authorities", 1))
        assertEquals("cc.private.x0r", attr("provider", "permission", 1))
        assertEquals("cc.private.x0r", attr("uses-permission", "name"))
        assertEquals("android.permission.INTERNET", attr("uses-permission", "name", 1))
        val receiverPermission = doc.documentElement.getAttribute("package") + ".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"
        assertEquals(receiverPermission, attr("permission", "name", 1))
        assertEquals(receiverPermission, attr("uses-permission", "name", 2))
        assertFailsWith<PatchException> { isolateCapCut(doc) }
    }
}
