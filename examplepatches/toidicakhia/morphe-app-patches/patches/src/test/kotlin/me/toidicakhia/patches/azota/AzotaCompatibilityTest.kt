package me.toidicakhia.patches.azota

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants
import me.toidicakhia.patches.shared.gms.CERT_SHA1_HEX
import me.toidicakhia.patches.shared.gms.isValidSha1Hex
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class AzotaCompatibilityTest {
    @Test
    fun `AZOTA_COMPATIBILITY matches verified Azota Student 9_7_3 and 9_7_2 XAPK metadata`() {
        val compat = Constants.AZOTA_COMPATIBILITY

        assertEquals("Azota Student", compat.name)
        assertEquals("azt.azt", compat.packageName)
        assertEquals(ApkFileType.XAPK, compat.apkFileType)
        assertEquals(0x2361AE, compat.appIconColor)
        assertEquals(
            setOf("5b2c91bbb6d1fa90f754c834cfa35a3baa03ac720100bdcfa18bb44c999034da"),
            compat.signatures,
        )

        assertEquals(listOf("9.7.3", "9.7.2"), compat.targets.map { it.version })

        val target973 = compat.targets[0]
        assertEquals(27, target973.minSdk)
        assertEquals("Requires Android 8.1+.", target973.description)
        assertFalse(target973.isExperimental)
        assertTrue(assertNotNull(target973.versionCodes).values.contains(125))

        val target972 = compat.targets[1]
        assertEquals(27, target972.minSdk)
        assertEquals("Requires Android 8.1+.", target972.description)
        assertFalse(target972.isExperimental)
        assertTrue(assertNotNull(target972.versionCodes).values.contains(124))
    }

    @Test
    fun `AzotaConstants stays aligned with Constants AZOTA_COMPATIBILITY`() {
        val compat = Constants.AZOTA_COMPATIBILITY
        assertSame(compat, AzotaConstants.COMPATIBILITY)
        assertEquals(compat.packageName, AzotaConstants.PACKAGE_NAME)
    }

    @Test
    fun `ORIGINAL_CERT_SHA1 is valid lowercase 40-char SHA-1 hex`() {
        assertEquals("4dd44e7559fee08dbee6be77f2c1348bd0c33c26", AzotaConstants.ORIGINAL_CERT_SHA1)
        assertEquals(40, AzotaConstants.ORIGINAL_CERT_SHA1.length)
        assertEquals(AzotaConstants.ORIGINAL_CERT_SHA1.lowercase(), AzotaConstants.ORIGINAL_CERT_SHA1)
        assertTrue(CERT_SHA1_HEX.matches(AzotaConstants.ORIGINAL_CERT_SHA1))
        assertTrue(isValidSha1Hex(AzotaConstants.ORIGINAL_CERT_SHA1))
    }
}
