/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.privacy

import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction10x
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction31i
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipFile
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * #15: microG-RE refuses Google sign-in when androidx Credential Manager sends `GetGoogleIdOption`
 * through `identitycredentials` (MicroG-RE #346). Pinterest's androidx credentials 1.5.0 doesn't
 * take that route, and nothing in its code asks for GmsCore 25.24.00 (252400000), the version a
 * newer androidx checks before it does. These pins fail the first time a retarget moves either, so
 * the sign-in check happens before a release instead of after a report.
 */
class IdentityCredentialsWatchTest {
    @Test
    @Category(FixtureTests::class)
    fun `androidx credentials stay at the version that keeps Google sign-in off identitycredentials`() {
        for (build in Fixtures.declaredBuilds()) {
            val versions = credentialsVersions(Fixtures.baseApk(build))
            for (file in VERSION_FILES) {
                val found = versions[file]
                if (found != PINNED_VERSION) fail("${build.name}: $file reads ${found ?: "nothing (the file is gone)"}, not $PINNED_VERSION. $WHAT_TO_DO")
            }
        }
    }

    @Test
    @Category(FixtureTests::class)
    fun `no code asks for the GmsCore version that turns on the identitycredentials route`() {
        for (build in Fixtures.declaredBuilds()) {
            val found = mutableListOf<String>()
            FixtureDex.forEach(build) { dex -> dex.classes.forEach { found += thresholdReads(it) } }
            if (found.isNotEmpty()) {
                fail("${build.name} loads $THRESHOLD in ${found.take(5).joinToString()}" +
                    (if (found.size > 5) " and ${found.size - 5} more" else "") + ". $WHAT_TO_DO")
            }
        }
    }

    @Test
    fun `a moved version file is read as moved`() {
        val apk = File.createTempFile("credentials-", ".apk").apply { deleteOnExit() }
        ZipOutputStream(apk.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry(VERSION_FILES[0]))
            zip.write("1.6.0\n".toByteArray())
            zip.closeEntry()
        }
        val versions = credentialsVersions(apk)
        assertEquals("1.6.0", versions[VERSION_FILES[0]])
        assertEquals(null, versions[VERSION_FILES[1]])
    }

    @Test
    fun `a planted threshold load is found and other literals are not`() {
        val reads = ImmutableMethod("Lplanted/Check;", "gate", null, "V", 0, null, null,
            ImmutableMethodImplementation(1, listOf(
                ImmutableInstruction31i(Opcode.CONST, 0, THRESHOLD),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ), null, null))
        val other = ImmutableMethod("Lplanted/Check;", "other", null, "V", 0, null, null,
            ImmutableMethodImplementation(1, listOf(
                ImmutableInstruction31i(Opcode.CONST, 0, THRESHOLD - 1),
                ImmutableInstruction10x(Opcode.RETURN_VOID),
            ), null, null))
        val planted = ImmutableClassDef("Lplanted/Check;", 0, "Ljava/lang/Object;", null, null, null, null, listOf(reads, other))
        val found = thresholdReads(planted)
        assertEquals(1, found.size)
        assertTrue(found.single(), found.single().contains("gate"))
    }

    private companion object {
        const val PINNED_VERSION = "1.5.0"
        const val THRESHOLD = 252400000
        val VERSION_FILES = listOf(
            "META-INF/androidx.credentials_credentials.version",
            "META-INF/androidx.credentials_credentials-play-services-auth.version",
        )
        const val WHAT_TO_DO = "A newer androidx credentials can send Google sign-in through identitycredentials, " +
            "which microG-RE refuses (MicroG-RE #346, HushPinterest #15). Before moving this pin, sign in with " +
            "Google on the GmsCore AVD (HushPinterest_GmsCore_API36) with microG-RE's current stable. If the " +
            "account chooser doesn't come up, keep androidx on BeginSignIn or rewrite the credential type to " +
            "microG-RE's in GmsCoreSupportPatch, with a fixture test for that edit, as the #15 roadmap entry says."

        /** Each version file the APK holds, by entry name, read as its first line. */
        fun credentialsVersions(apk: File): Map<String, String> = ZipFile(apk).use { zip ->
            VERSION_FILES.mapNotNull { name ->
                val entry = zip.getEntry(name) ?: return@mapNotNull null
                name to zip.getInputStream(entry).use { it.readBytes().toString(Charsets.UTF_8) }.trim()
            }.toMap()
        }

        /** The methods of [classDef] that load [THRESHOLD] as a literal. */
        fun thresholdReads(classDef: ClassDef): List<String> = classDef.methods.filter { method ->
            // Every const form is a WideLiteralInstruction, whose wideLiteral is the value it loads.
            method.implementation?.instructions?.any { instruction ->
                (instruction as? WideLiteralInstruction)?.wideLiteral == THRESHOLD.toLong()
            } == true
        }.map { "${it.definingClass}->${it.name}" }
    }
}
