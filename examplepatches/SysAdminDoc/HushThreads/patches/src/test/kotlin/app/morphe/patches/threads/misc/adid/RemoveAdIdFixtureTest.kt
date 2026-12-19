/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.misc.adid

import app.morphe.FixtureResources
import app.morphe.Fixtures
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.shared.compat.AppCompatibilities
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import javax.xml.parsers.DocumentBuilderFactory

/**
 * Remove the advertising ID on every declared build: the decoded manifest asks for the AD_ID
 * permission once, loses that one request and nothing else, and a manifest with no request left
 * is refused, so a build that stopped asking fails the patch instead of shipping it as a no-op.
 */
class RemoveAdIdFixtureTest {
    private val request = "manifest/uses-permission[android:name=$AD_ID_PERMISSION]"

    @Test
    fun everyDeclaredBuildLosesTheAdIdRequestAndNothingElse() {
        val builds = Fixtures.declaredBuilds()
        for (build in builds) FixtureResources.of(build).use { resources ->
            val manifest = resources.document("AndroidManifest.xml")
            val stock = FixtureResources.elements(manifest)
            assertEquals("${build.name}: Threads asks for the advertising ID once",
                listOf(request), stock.filter { "android:name=$AD_ID_PERMISSION" in it })
            val permissions = stock.count { it.startsWith("manifest/uses-permission[") }
            assertTrue("${build.name}: Threads asks for other permissions too ($permissions)", permissions > 10)

            assertEquals("${build.name}: one request goes", 1, removeAdIdPermission(manifest))
            val patched = FixtureResources.elements(manifest)
            assertEquals("${build.name}: nothing is added", emptyList<String>(), patched - stock.toSet())
            assertEquals("${build.name}: only the AD_ID request goes", listOf(request),
                stock.toMutableList().apply { patched.forEach { remove(it) } })

            val again = runCatching { removeAdIdPermission(manifest) }.exceptionOrNull()
            assertTrue("${build.name}: ${again?.message}", again is PatchException && again.message!!.contains(AD_ID_PERMISSION))
        }
        val declaredBuilds = AppCompatibilities.THREADS_TARGET_VERSION_CODES.size
        assertEquals("one build of each declared version and ABI", declaredBuilds, builds.size)
    }

    @Test
    fun aRequestNamedTwiceGoesBothTimes() {
        val manifest = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(("<manifest>" +
            "<uses-permission android:name=\"android.permission.INTERNET\"/>" +
            "<uses-permission android:name=\"$AD_ID_PERMISSION\"/>" +
            "<uses-permission android:name=\"$AD_ID_PERMISSION\" android:maxSdkVersion=\"36\"/>" +
            "</manifest>").byteInputStream())
        assertEquals(2, removeAdIdPermission(manifest))
        assertEquals(listOf("manifest/uses-permission[android:name=android.permission.INTERNET]", "manifest[]"),
            FixtureResources.elements(manifest).sorted())
    }
}
