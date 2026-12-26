/* SPDX-License-Identifier: GPL-3.0-or-later */
package app.zaxor.patches.zalo

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import javax.xml.parsers.DocumentBuilderFactory

class PhotosPickerPackageTest {
    @Test fun acceptsStockAndCustomPackageNames() {
        assertTrue(validPhotosPickerPackage("com.google.android.apps.photos"))
        assertTrue(validPhotosPickerPackage(" app.morphe.android.apps.photos "))
        assertTrue(validPhotosPickerPackage("org.example.photos_2"))
    }

    @Test fun rejectsUrisAuthoritiesAndMalformedPackages() {
        for (candidate in listOf(
            null, "", "photos", "a..photos", "com.123photos", "test.foo-bar",
            "com.google.android.apps.photos.contentprovider",
            "content://org.example.photos.contentprovider", "org.example.\nphotos",
        )) {
            assertFalse(validPhotosPickerPackage(candidate), "Should reject: $candidate")
        }
    }

    @Test fun addsOneTargetQueryWithoutEditingAuthoritiesOrPermissions() {
        val ns = "http://schemas.android.com/apk/res/android"
        val doc = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }.newDocumentBuilder()
            .parse("""
                <manifest xmlns:android="$ns">
                    <uses-permission android:name="sample.permission"/>
                    <queries><package android:name="sample.other"/></queries>
                    <application><provider android:authorities="sample.authority"/></application>
                </manifest>
            """.trimIndent().byteInputStream())
        val manifest = doc.documentElement
        repeat(2) { addPhotosPickerQuery(manifest, "sample.photos") }
        addPhotosPickerQuery(manifest, "com.google.android.apps.photos")
        val packages = manifest.getElementsByTagName("package")
        assertEquals(2, packages.length)
        assertEquals("sample.photos", (packages.item(1) as org.w3c.dom.Element).getAttributeNS(ns, "name"))
        assertEquals("sample.authority", (manifest.getElementsByTagName("provider").item(0)
            as org.w3c.dom.Element).getAttributeNS(ns, "authorities"))
        assertEquals(1, manifest.getElementsByTagName("uses-permission").length)
    }
}
