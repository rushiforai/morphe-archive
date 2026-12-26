// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.messenger

import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue
import org.w3c.dom.Element

class MessengerManifestTest {
    private val read = "android.permission.READ_CONTACTS"
    private val write = "android.permission.WRITE_CONTACTS"

    private fun manifest(extra: String = ""): Element {
        val xml = """<manifest package="com.facebook.orca" xmlns:android="http://schemas.android.com/apk/res/android">
            <uses-permission android:name="$write"/>
            <uses-permission android:name="$read"/>
            $extra
            <queries><provider android:authorities="androidx.car.app.connection"/></queries>
            </manifest>"""
        return DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(ByteArrayInputStream(xml.toByteArray())).documentElement
    }

    @Test fun removesOnlyRequestedPermission() {
        val root = manifest()
        MessengerManifest.remove(root, write, read)
        val uses = root.getElementsByTagName("uses-permission")
        assertEquals(1, uses.length)
        assertEquals(read, (uses.item(0) as Element).getAttribute("android:name"))
        assertFailsWith<IllegalArgumentException> { MessengerManifest.remove(root, write, read) }
    }

    @Test fun rejectsDriftBeforeMutation() {
        val root = manifest("""<uses-permission-sdk-23 android:name="$write"/>""")
        val before = root.cloneNode(true)
        assertFailsWith<IllegalArgumentException> { MessengerManifest.remove(root, write, read) }
        assertFailsWith<IllegalArgumentException> { MessengerManifest.remove(root, read, "missing") }
        assertFailsWith<IllegalArgumentException> { MessengerManifest.isolate(root) }
        assertTrue(root.isEqualNode(before))
    }

    @Test fun scopesOnlyOwnedProvidersAndPermissionReferences() {
        val declarations = (1..7).joinToString("") { """<permission android:name="com.facebook.p$it" android:protectionLevel="signature"/>""" }
        val providers = (1..23).joinToString("") {
            val suffix = if (it == 1) "; com.facebook.orca.extra" else ""
            """<provider android:authorities="com.facebook.orca.p$it$suffix" android:permission="com.facebook.p1"/>"""
        }
        val root = manifest("$declarations<application>$providers</application>")
        MessengerManifest.isolate(root)
        fun providerIn(tag: String) =
            (root.getElementsByTagName(tag).item(0) as Element).getElementsByTagName("provider").item(0) as Element
        assertEquals("androidx.car.app.connection", providerIn("queries").getAttribute("android:authorities"))
        val provider = providerIn("application")
        assertEquals("com.facebook.orca.x0r.p1;com.facebook.orca.x0r.extra", provider.getAttribute("android:authorities"))
        assertEquals("com.facebook.orca.x0r.private.com.facebook.p1", provider.getAttribute("android:permission"))
        assertEquals("signature", (root.getElementsByTagName("permission").item(0) as Element).getAttribute("android:protectionLevel"))
        assertFailsWith<IllegalArgumentException> { MessengerManifest.isolate(root) }
    }

    private fun parse(xml: String): Element = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(ByteArrayInputStream(xml.toByteArray())).documentElement

    private val ns = """xmlns:android="http://schemas.android.com/apk/res/android""""

    @Test fun landscapeUnlocksOnlyPortraitActivities() {
        val root = parse("""<manifest package="com.facebook.orca" $ns><application>
            <activity android:name="a" android:screenOrientation="portrait"/>
            <activity android:name="b" android:screenOrientation="nosensor"/>
            <activity android:name="c" android:screenOrientation="portrait"/></application></manifest>""")
        assertEquals(2, MessengerManifest.allowLandscape(root))
        val acts = root.getElementsByTagName("activity")
        assertEquals("", (acts.item(0) as Element).getAttribute("android:screenOrientation"))
        assertEquals("nosensor", (acts.item(1) as Element).getAttribute("android:screenOrientation"))
        assertFailsWith<IllegalArgumentException> { MessengerManifest.allowLandscape(root) }
    }

    @Test fun disablesByNameAndAction() {
        val root = parse("""<manifest package="com.facebook.orca" $ns><application>
            <receiver android:name="x.quicksnap.appwidget.P"/><service android:name="x.quicksnap.appwidget.T"/>
            <activity android:name="keep"/>
            <receiver android:name="r"><intent-filter><action android:name="com.android.vending.INSTALL_REFERRER"/></intent-filter></receiver>
            </application></manifest>""")
        assertEquals(2, MessengerManifest.disableByName(root, ".quicksnap.appwidget."))
        assertEquals(1, MessengerManifest.disableByAction(root, "com.android.vending.INSTALL_REFERRER"))
        assertEquals("", (root.getElementsByTagName("activity").item(0) as Element).getAttribute("android:enabled"))
        assertFailsWith<IllegalArgumentException> { MessengerManifest.disableByName(root, "missing") }
    }

    @Test fun removeAllIsAtomic() {
        val root = parse("""<manifest package="com.facebook.orca" $ns>
            <uses-permission android:name="p1"/><uses-permission android:name="p2"/></manifest>""")
        val before = root.cloneNode(true)
        assertFailsWith<IllegalArgumentException> { MessengerManifest.removeAll(root, "p1", "p3") }
        assertTrue(root.isEqualNode(before))
        MessengerManifest.removeAll(root, "p1", "p2")
        assertEquals(0, root.getElementsByTagName("uses-permission").length)
    }

    @Test fun spoofVersionValidates() {
        val root = parse("""<manifest package="com.facebook.orca" $ns android:versionCode="1"/>""")
        MessengerManifest.spoofVersion(root, "600.0.0", "348200000")
        assertEquals("348200000", root.getAttribute("android:versionCode"))
        assertFailsWith<IllegalArgumentException> { MessengerManifest.spoofVersion(root, "bad name", "1") }
        assertFailsWith<IllegalArgumentException> { MessengerManifest.spoofVersion(root, "1", "99999999999") }
    }
}
