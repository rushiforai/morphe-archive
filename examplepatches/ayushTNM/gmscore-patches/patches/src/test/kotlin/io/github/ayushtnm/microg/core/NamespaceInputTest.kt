package io.github.ayushtnm.microg.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * The namespace against a literal table written from the contract, independent of how Namespace
 * builds its targets.
 */
class NamespaceInputTest {
    private val authorities =
        mapOf(
            "com.google.android.gsf.gservices" to "app.revanced.android.gsf.gservices",
            "com.google.settings" to "app.revanced.settings",
            "subscribedfeeds" to "app.revanced.android.gsf.subscribedfeeds",
            "com.google.android.gms.fileprovider" to "app.revanced.android.gms.fileprovider",
            "com.google.android.gms.auth.accounts" to "app.revanced.android.gms.auth.accounts",
            "com.google.android.gms.chimera" to "app.revanced.android.gms.chimera",
            "com.google.android.gms.fonts" to "app.revanced.android.gms.fonts",
            "com.google.android.gms.phenotype" to "app.revanced.android.gms.phenotype",
            "com.google.android.gms.microg.location.export" to "app.revanced.android.gms.microg.location.export",
            "com.google.android.gms.microg.profile" to "app.revanced.android.gms.microg.profile",
            "com.google.android.gms.microg.exposure.export" to "app.revanced.android.gms.microg.exposure.export",
            "com.google.android.gms.microg.settings" to "app.revanced.android.gms.microg.settings",
            "com.google.android.gms.androidx-startup" to "app.revanced.android.gms.androidx-startup",
        )

    private val permissions =
        mapOf(
            "com.google.android.providers.gsf.permission.READ_GSERVICES" to "app.revanced.android.providers.gsf.permission.READ_GSERVICES",
            "com.google.android.c2dm.permission.RECEIVE" to "app.revanced.android.c2dm.permission.RECEIVE",
            "com.google.android.c2dm.permission.SEND" to "app.revanced.android.c2dm.permission.SEND",
            "com.google.android.gtalkservice.permission.GTALK_SERVICE" to "app.revanced.android.gtalkservice.permission.GTALK_SERVICE",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.cp" to "app.revanced.android.googleapps.permission.GOOGLE_AUTH.cp",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.local" to "app.revanced.android.googleapps.permission.GOOGLE_AUTH.local",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.mail" to "app.revanced.android.googleapps.permission.GOOGLE_AUTH.mail",
            "com.google.android.googleapps.permission.GOOGLE_AUTH.writely" to
                "app.revanced.android.googleapps.permission.GOOGLE_AUTH.writely",
            "com.google.android.gms.permission.ACTIVITY_RECOGNITION" to "app.revanced.android.gms.permission.ACTIVITY_RECOGNITION",
            "com.google.android.gms.permission.AD_ID" to "app.revanced.android.gms.permission.AD_ID",
            "com.google.android.gms.permission.AD_ID_NOTIFICATION" to "app.revanced.android.gms.permission.AD_ID_NOTIFICATION",
            "com.google.android.gms.auth.api.phone.permission.SEND" to "app.revanced.android.gms.auth.api.phone.permission.SEND",
            "org.microg.gms.STATUS_BROADCAST" to "app.revanced.gms.STATUS_BROADCAST",
            "org.microg.gms.EXTENDED_ACCESS" to "app.revanced.gms.EXTENDED_ACCESS",
            "org.microg.gms.PROVISION" to "app.revanced.gms.PROVISION",
            "com.google.android.gms.permission.CAR_SPEED" to "app.revanced.android.gms.permission.CAR_SPEED",
            "com.google.android.gms.permission.CAR_FUEL" to "app.revanced.android.gms.permission.CAR_FUEL",
            "com.google.android.gms.permission.CAR_MILEAGE" to "app.revanced.android.gms.permission.CAR_MILEAGE",
            "com.google.android.gms.permission.CAR_VENDOR_EXTENSION" to "app.revanced.android.gms.permission.CAR_VENDOR_EXTENSION",
            "com.google.android.gms.locationsharingreporter.periodic.STATUS_UPDATE" to
                "app.revanced.android.gms.locationsharingreporter.periodic.STATUS_UPDATE",
            "com.google.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE" to "app.revanced.android.gms.auth.permission.GOOGLE_ACCOUNT_CHANGE",
            "com.google.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK" to
                "app.revanced.android.gms.nearby.exposurenotification.EXPOSURE_CALLBACK",
            "com.google.android.gms.permission.READ_SETTINGS" to "app.revanced.android.gms.permission.READ_SETTINGS",
            "com.google.android.gms.permission.WRITE_SETTINGS" to "app.revanced.android.gms.permission.WRITE_SETTINGS",
            "com.google.android.gms.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" to
                "app.revanced.android.gms.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION",
        )

    @Test
    fun `the constants are the contract names`() {
        assertEquals("app.revanced", Namespace.BASE)
        assertEquals("app.revanced.android.gms", Namespace.PACKAGE)
        assertEquals("app.revanced.work", Namespace.WORK)
        assertEquals("app.revanced.unstable", Namespace.UNSTABLE)
        assertEquals("app.revanced.android.googleapps.permission.GOOGLE_AUTH", Namespace.TREE)
        assertEquals("app.revanced.android.gsf.gservices", Namespace.GSERVICES)
    }

    @Test
    fun `every map has exactly the contract keys and targets`() {
        assertEquals(mapOf("com.google.android.gms" to "app.revanced.android.gms"), Namespace.packages)
        assertEquals(mapOf("com.google" to "app.revanced", "com.google.work" to "app.revanced.work"), Namespace.accounts)
        assertEquals(authorities, Namespace.authorities)
        assertEquals(13, Namespace.authorities.size)
        assertEquals(permissions, Namespace.permissions)
        assertEquals(25, Namespace.permissions.size)
        assertEquals(
            mapOf("com.google.android.gms.permission.CAR_INFORMATION" to "app.revanced.android.gms.permission.CAR_INFORMATION"),
            Namespace.groups,
        )
        assertEquals(
            mapOf("com.google.android.googleapps.permission.GOOGLE_AUTH" to "app.revanced.android.googleapps.permission.GOOGLE_AUTH"),
            Namespace.trees,
        )
        assertEquals(mapOf("com.google.android.gms.unstable" to "app.revanced.unstable"), Namespace.processes)
        assertEquals(mapOf("com.google.android.gms" to "app.revanced.android.gms"), Namespace.libraries)
    }

    @Test
    fun `dexTargets is the union with the tree base, the gservices URIs and the conditional self aliases`() {
        val expected =
            mapOf("com.google.android.gms" to "app.revanced.android.gms") +
                mapOf("com.google" to "app.revanced", "com.google.work" to "app.revanced.work") +
                authorities +
                permissions +
                mapOf("com.google.android.gms.permission.CAR_INFORMATION" to "app.revanced.android.gms.permission.CAR_INFORMATION") +
                mapOf("com.google.android.googleapps.permission.GOOGLE_AUTH" to "app.revanced.android.googleapps.permission.GOOGLE_AUTH") +
                mapOf("com.google.android.gms.unstable" to "app.revanced.unstable") +
                mapOf("com.google.android.googleapps.permission.GOOGLE_AUTH." to "app.revanced.android.googleapps.permission.GOOGLE_AUTH.") +
                mapOf("com.google." to "app.revanced.") +
                mapOf(
                    "content://com.google.android.gsf.gservices" to "content://app.revanced.android.gsf.gservices",
                    "content://com.google.android.gsf.gservices/" to "content://app.revanced.android.gsf.gservices/",
                    "content://com.google.android.gsf.gservices/main" to "content://app.revanced.android.gsf.gservices/main",
                    "content://com.google.android.gsf.gservices/override" to "content://app.revanced.android.gsf.gservices/override",
                ) +
                mapOf("com.google.android.gsf" to "app.revanced.android.gms", "org.microg.gms" to "app.revanced.android.gms")
        assertEquals(expected, Namespace.dexTargets)
        // 1 package (also the library) + 2 accounts + 13 + 25 + 1 + 1 + 1 + tree base + account-type prefix + 4 URIs + 2 aliases.
        assertEquals(52, Namespace.dexTargets.size)
        assertEquals("app.revanced.", Namespace.dexTargets.getValue("com.google."))
        assertEquals("app.revanced.gms.EXTENDED_ACCESS", Namespace.dexTargets.getValue("org.microg.gms.EXTENDED_ACCESS"))
    }

    @Test
    fun `the maps cannot be changed`() {
        listOf(
            Namespace.packages,
            Namespace.accounts,
            Namespace.authorities,
            Namespace.permissions,
            Namespace.groups,
            Namespace.trees,
            Namespace.processes,
            Namespace.libraries,
            Namespace.dexTargets,
        ).forEach { map ->
            @Suppress("UNCHECKED_CAST")
            assertThrows(UnsupportedOperationException::class.java) { (map as MutableMap<String, String>)["x"] = "y" }
        }
    }

    @Test
    fun `a duplicate source key fails construction`() {
        assertThrows(IllegalArgumentException::class.java) { frozenMap(listOf("a" to "b", "a" to "b")) }
        assertThrows(IllegalArgumentException::class.java) { frozenList("a", "a") }
    }

    @Test
    fun `a map has no fallback for an unknown key`() {
        assertThrows(NoSuchElementException::class.java) { Namespace.authorities.getValue("com.google.android.gms.unknown") }
    }
}
