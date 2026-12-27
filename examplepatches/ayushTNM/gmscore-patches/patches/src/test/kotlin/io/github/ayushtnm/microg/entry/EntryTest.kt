package io.github.ayushtnm.microg.entry

import app.morphe.patcher.patch.ApkArchitecture
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.FormFactor
import app.morphe.patcher.patch.InstallerType
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchAvailability
import app.morphe.patcher.patch.patch
import io.github.ayushtnm.microg.core.MANIFEST
import io.github.ayushtnm.microg.core.StandardInput
import io.github.ayushtnm.microg.core.addHuaweiDefaults
import io.github.ayushtnm.microg.core.elementsAt
import io.github.ayushtnm.microg.core.readDocument
import io.github.ayushtnm.microg.core.validateInput
import io.github.ayushtnm.microg.core.validateResources
import io.github.ayushtnm.microg.dex.DexHarness
import io.github.ayushtnm.microg.dex.isolateCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EntryTest {
    @Test
    fun `every stage of the companion runs once, and the other patches finish after it`() {
        val executed = mutableListOf<Patch>()
        val results = StandardInput.run(accounts, microgCompanion) { executed.add(it) }
        results.forEach { assertNull(it.exception) }
        assertEquals(setOf(accounts, microgCompanion), results.map { it.patch }.toSet())
        // The patcher names a patch again when it finalizes it.
        assertEquals(listOf(validateInput, accounts, validateResources, isolateCode, companion, microgCompanion, accounts), executed)
    }

    @Test
    fun `without the companion the accounts patch changes nothing`() {
        val output = DexHarness.run(accounts)
        assertEquals(emptyList<String>(), output.dexNames)
    }

    @Test
    fun `huawei sign-in adds two defaults to the finished manifest once, with and without the companion`() {
        for (others in listOf(emptyList(), listOf(microgCompanion))) {
            // An unnamed patch runs first, so its finalize runs last.
            val probe =
                patch {
                    finalize {
                        val manifest = readDocument(MANIFEST)
                        val renamed = if (others.isEmpty()) "com.google.android.gms" else "app.revanced.android.gms"
                        assertEquals(renamed, manifest.documentElement.getAttribute("package"))
                        val added = manifest.elementsAt("manifest/application/meta-data").takeLast(2)
                        assertEquals(
                            listOf(
                                "org.microg.gms.settings.auth_include_android_id" to "false",
                                "org.microg.gms.settings.auth_strip_device_name" to "true",
                            ),
                            added.map { it.getAttribute("android:name") to it.getAttribute("android:value") },
                        )
                        assertTrue(runCatching { addHuaweiDefaults(manifest) }.exceptionOrNull() is IllegalArgumentException)
                    }
                }
            StandardInput.run(probe, huaweiSignIn, *others.toTypedArray()).forEach { assertNull(it.exception) }
        }
    }

    @Test
    fun `the companion is a linear chain of unnamed stages`() {
        val chain = mutableListOf<Patch>()
        var current: Patch = microgCompanion
        while (current.dependencies.isNotEmpty()) {
            assertEquals("Dependencies of ${chain.size}", 1, current.dependencies.size)
            current = current.dependencies.single()
            chain += current
        }
        assertEquals(listOf(companion, isolateCode, validateResources, validateInput), chain)
        chain.forEach { stage ->
            assertNull(stage.name)
            assertNull(stage.description)
            assertNull(stage.compatibility)
            assertTrue(stage.options.isEmpty())
        }
    }

    @Test
    fun `users see four choices, one with an option`() {
        assertEquals("microG companion", microgCompanion.name)
        assertEquals("Accounts in YouTube and YouTube Music", accounts.name)
        for (architecture in ApkArchitecture.entries) {
            val expected = mapOf(InstallerType.MOUNT to PatchAvailability.UNAVAILABLE).withDefault { PatchAvailability.ENABLED }
            for (patch in listOf(microgCompanion, accounts, signInTheme)) {
                InstallerType.entries.forEach { assertEquals(expected.getValue(it), patch.availability!!.resolve(it, architecture)) }
            }
        }
        assertEquals("Huawei sign-in", huaweiSignIn.name)
        assertEquals("Sign-in page theme", signInTheme.name)
        val extras = listOf(huaweiSignIn, signInTheme)
        assertEquals(false, signInTheme.options[DARK_PAGE].default)
        for (patch in extras + accounts) {
            assertEquals(PatchAvailability.UNAVAILABLE, patch.availability!!.resolve(InstallerType.MOUNT, ApkArchitecture.entries.first()))
            assertEquals(setOf<Patch>(validateInput), patch.dependencies)
        }
        for (patch in extras + microgCompanion + accounts) {
            assertEquals(patch != huaweiSignIn, patch.default)
            assertEquals(if (patch == signInTheme) setOf(DARK_PAGE) else emptySet(), patch.options.keys)
            assertEquals(
                listOf(
                    Compatibility(
                        packageName = "com.google.android.gms",
                        name = "microG Services",
                        apkFileType = ApkFileType.APK_REQUIRED,
                        signatures = setOf("9bd06727e62796c0130eb6dab39b73157451582cbd138e86c468acc395d14165"),
                        targets =
                        listOf(
                            AppTarget("0.3.19.252432", 252432038),
                            AppTarget(
                                "0.3.18.252432",
                                252432036,
                                description = "Misses the security fixes of 0.3.19. Use 0.3.19 unless it does not work for you.",
                            ),
                        ),
                        formFactor = FormFactor.MOBILE,
                    ),
                ),
                patch.compatibility,
            )
        }
    }
}
