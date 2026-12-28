// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.booking

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.SupportedAbi
import java.lang.reflect.Modifier
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class BookingSelectionTest {
    @Test fun selectionGraphMatchesStockAndContainsNoArchivedDependency() {
        val expected = mapOf(
            bookingHub to "Booking Travel Controls",
            bookingClone to "Booking Isolated Travel Profile",
            stayPrivacy to "Booking Stay Details Privacy",
            attractionPrivacy to "Booking Attraction Schedule Privacy",
            recentLimit to "Booking Recent Search Limit",
            flightLink to "Booking Flight Link Only",
            reducedMotion to "Booking Reduced Press Motion",
            loadingReadable to "Booking Readable Loading Status",
            summarySpacing to "Booking Summary Spacing",
        )
        val exposed = Class.forName("app.zaxor.patches.booking.BookingPatchesKt").declaredMethods
            .filter { Modifier.isPublic(it.modifiers) && Modifier.isStatic(it.modifiers) &&
                !it.isSynthetic && it.parameterCount == 0 && Patch::class.java.isAssignableFrom(it.returnType) }
            .map { it.invoke(null) as Patch }
        assertEquals(expected.size, exposed.size)
        assertEquals(expected.keys, exposed.toSet())
        for ((patch, name) in expected) {
            assertEquals(name, patch.name)
            assertEquals(patch !== bookingClone, patch.default, name)
            val dependencies = if (patch === bookingHub || patch === bookingClone) emptySet() else setOf(bookingHub)
            assertEquals(dependencies, patch.dependencies.toSet(), name)
            val compat = assertNotNull(patch.compatibility?.singleOrNull(), name)
            assertEquals("com.booking", compat.packageName)
            assertEquals(ApkFileType.APKS, compat.apkFileType)
            assertEquals(setOf("6ac8c8a9e6f36e14e52a0a0515a36b7066e720a1b0c8a1b059e0781750a87199"), compat.signatures)
            val target = assertNotNull(compat.targets.singleOrNull())
            assertEquals("71.8.1", target.version)
            assertEquals(32, target.minSdk)
            assertTrue(target.versionCodes == mapOf(SupportedAbi.ARM64_V8A to 32257), name)
        }
    }

    @Test fun registerBoundsAndAliases() {
        assertTrue(validRegisters(16, 0, 1, 14, 15))
        assertTrue(!validRegisters(16, 0, 0))
        assertTrue(!validRegisters(32, 16))
        assertTrue(!validRegisters(3, 3))
        assertTrue(!validRegisters(2, -1))
    }
}
