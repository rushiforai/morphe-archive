/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.patches.shopee

import me.toidicakhia.patches.shared.Constants
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ShopeeDarkThemePatchTest {
    @Test
    fun `patch metadata is opt-in and targets both Shopee VN and PH`() {
        assertEquals("Dark mode / AMOLED theme", shopeeDarkThemePatch.name)
        assertFalse(shopeeDarkThemePatch.default)
        val packages = shopeeDarkThemePatch.compatibility.orEmpty().map { it.packageName }.toSet()
        assertTrue("com.shopee.vn" in packages)
        assertTrue("com.shopee.ph" in packages)
        assertTrue(shopeeDarkThemePatch.description!!.contains("AMOLED"))
        assertTrue(shopeeDarkThemePatch.description!!.contains("WebView"))
        assertTrue(shopeeDarkThemeResourcesPatch in shopeeDarkThemePatch.dependencies)

        val resourcesPackages = shopeeDarkThemeResourcesPatch.compatibility.orEmpty()
            .map { it.packageName }.toSet()
        assertTrue("com.shopee.vn" in resourcesPackages)
        assertTrue("com.shopee.ph" in resourcesPackages)
    }

    @Test
    fun `dialog root matcher covers framework dialog subclasses and skips library roots`() {
        assertTrue(isShopeeDialogRootClass("Lcom/shopee/ui/component/dialog/e;", "Landroid/app/Dialog;"))
        assertTrue(isShopeeDialogRootClass("Lcom/shopee/bke/lib/commonui/widget/CommonDialog;", "Landroid/app/Dialog;"))
        assertTrue(isShopeeDialogRootClass("Landroidx/activity/d0;", "Landroid/app/Dialog;"))
        assertTrue(isShopeeDialogRootClass("Lcom/shopee/foo/Bar;", "Landroid/app/AlertDialog;"))
        assertFalse(isShopeeDialogRootClass("Lcom/shopee/foo/Sub;", "Landroidx/activity/d0;"))
        assertFalse(isShopeeDialogRootClass("Lcom/shopee/foo/Sub;", "Lcom/shopee/ui/component/dialog/e;"))
        assertFalse(isShopeeDialogRootClass("Lcom/shopee/foo/Activity;", "Landroid/app/Activity;"))
        assertFalse(isShopeeDialogRootClass("Lme/toidicakhia/extension/shopee/Dialog;", "Landroid/app/Dialog;"))
        assertFalse(isShopeeDialogRootClass("Lcom/shopee/foo/Sub;", null))
    }
}
