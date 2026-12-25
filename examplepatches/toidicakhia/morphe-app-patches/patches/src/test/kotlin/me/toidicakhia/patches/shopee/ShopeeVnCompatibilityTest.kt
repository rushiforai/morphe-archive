/*
 * Copyright (C) 2026 Nityanantan (https://github.com/nityanantan23/nity-mods)
 * Copyright (C) 2026 toidicakhia
 * Modified 2026-12-20 by toidicakhia for Shopee VN (com.shopee.vn) Farm compatibility and AGPL-3.0 attribution checks.
 * SPDX-License-Identifier: AGPL-3.0-or-later
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published
 * by the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.shopee

import app.morphe.patcher.patch.*

import me.toidicakhia.patches.shared.Constants
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ShopeeVnCompatibilityTest {
    @Test
    fun `SHOPEE_COMPATIBILITY pins verified com shopee vn 3 88 15 APKM build`() {
        val compat = Constants.SHOPEE_COMPATIBILITY
        assertEquals("com.shopee.vn", compat.packageName)
        assertEquals("Shopee VN", compat.name)
        assertEquals(ApkFileType.APKM, compat.apkFileType)
        assertEquals(0xFC3810, compat.appIconColor)
        assertEquals(
            setOf("621c7b228d3e8f84278a445b228b82a9acfca7e45ef7a0fadb1cada7d87e1a02"),
            compat.signatures
        )
        assertEquals(1, compat.targets.size)
        val target = compat.targets.single()
        assertEquals("3.88.15", target.version)
        assertEquals(23, target.minSdk)
        assertTrue(assertNotNull(target.versionCodes).values.all { it == 38815 })
    }

    @Test
    fun `verbatim AGPL-3 0 license and NOTICE attribution for Nity Mods exist`() {
        val repoRoot = locateRepoRoot()
        assertNotNull(repoRoot, "Could not locate repository root from user.dir=${System.getProperty("user.dir")}")
        val agpl = File(repoRoot, "LICENSES/AGPL-3.0-or-later.txt")
        assertTrue(agpl.isFile, "Missing LICENSES/AGPL-3.0-or-later.txt")
        val agplText = agpl.readText()
        assertTrue(agplText.contains("GNU AFFERO GENERAL PUBLIC LICENSE"))
        assertTrue(agplText.contains("13. Remote Network Interaction; Use with the GNU General Public License."))
        val notice = File(repoRoot, "NOTICE").readText()
        assertTrue(notice.contains("nityanantan23/nity-mods"))
        assertTrue(notice.contains("AGPL-3.0-or-later"))
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (dir != null &&
                File(dir, "patches/src/main/kotlin").isDirectory &&
                File(dir, "extensions/extension/src/main/java").isDirectory
            ) {
                return dir
            }
            dir = dir?.parentFile
        }
        return null
    }
}
