/* SPDX-License-Identifier: GPL-3.0-or-later */
package app.zaxor.patches.zalo

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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
}
