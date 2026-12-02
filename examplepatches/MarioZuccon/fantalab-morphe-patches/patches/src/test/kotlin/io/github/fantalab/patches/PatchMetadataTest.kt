/*
 * Copyright 2026 MarioZuccon.
 *
 * Licensed under the GNU General Public License v3.0.
 */

package io.github.fantalab.patches

import io.github.fantalab.patches.analytics.disableAnalyticsPatch
import io.github.fantalab.patches.codepush.disableCodePushPatch
import io.github.fantalab.patches.home.cleanHomePatch
import io.github.fantalab.patches.nav.hideManagerButtonPatch
import io.github.fantalab.patches.popups.blockPromoPopupsPatch
import io.github.fantalab.patches.premium.unlockPremiumPatch
import io.github.fantalab.patches.rename.changePackageNamePatch
import io.github.fantalab.patches.rename.fixPackageName
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Checks the metadata every patch in this bundle must declare. The patches themselves are
 * checked by `validatePatches` against the real APK.
 */
class PatchMetadataTest {

    private val patches = listOf(
        unlockPremiumPatch,
        blockPromoPopupsPatch,
        disableCodePushPatch,
        changePackageNamePatch,
        hideManagerButtonPatch,
        disableAnalyticsPatch,
        cleanHomePatch,
    )

    @Test
    fun `every patch declares a name, a description and the app compatibility`() {
        patches.forEach { patch ->
            assertNotNull(patch.name, "patch has no name")
            assertTrue(patch.name!!.isNotBlank(), "patch name is blank")
            assertNotNull(patch.description, "${patch.name} has no description")
            assertTrue(patch.description!!.isNotBlank(), "${patch.name} has a blank description")

            val packageNames = patch.compatibility.orEmpty().mapNotNull { it.packageName }.toSet()
            assertEquals(setOf("com.fantalab.app"), packageNames, "${patch.name} compatibility")
        }
    }

    @Test
    fun `the rename patch defaults to the documented clone package name`() {
        assertEquals(
            "com.fantalab.app.morphe",
            changePackageNamePatch.options["packageName"].value,
        )
    }

    @Test
    fun `invalid package names are fixed`() {
        assertEquals("com.fantalab.app.morphe", fixPackageName("com.fantalab.app.morphe"))
        assertEquals("com.fantalab.app.app1clone.fixedname", fixPackageName("com.fantalab.app.1clone"))
        assertEquals("com.fantalab.app.my_clone", fixPackageName("com.fantalab.app.my clone"))
    }

    @Test
    fun `the popup families default to blocking the marketing popups`() {
        assertEquals(true, blockPromoPopupsPatch.options["blockUpsellPopups"].value)
        assertEquals(true, blockPromoPopupsPatch.options["blockLivePromos"].value)
        assertEquals(false, blockPromoPopupsPatch.options["blockDynamicPopups"].value)
    }

    @Test
    fun `the analytics patch is opt-in`() {
        assertEquals("Disable analytics", disableAnalyticsPatch.name)
        assertEquals(false, disableAnalyticsPatch.default)
    }

    @Test
    fun `the home cleanup patch is opt-in and hides every card by default`() {
        assertEquals("Clean home screen", cleanHomePatch.name)
        assertEquals(false, cleanHomePatch.default)
        assertEquals(true, cleanHomePatch.options["hideMagicAuctionCard"].value)
        assertEquals(true, cleanHomePatch.options["hideLiveAuctionsCard"].value)
        assertEquals(true, cleanHomePatch.options["hideNewsCards"].value)
    }

    @Test
    fun `the supported version is declared with its minimum sdk`() {
        val compatibility = requireNotNull(unlockPremiumPatch.compatibility).single()

        assertEquals("FantaLab Manager", compatibility.name)
        assertEquals(listOf("2.11.6"), compatibility.targets.map { it.version })
        assertEquals(listOf(24), compatibility.targets.map { it.minSdk })
        assertEquals(
            setOf("62839b49d5c56f48a6f086f42fa31920922dc66e9f084ea6028c55327ddfd81b"),
            compatibility.signatures,
        )
    }
}
