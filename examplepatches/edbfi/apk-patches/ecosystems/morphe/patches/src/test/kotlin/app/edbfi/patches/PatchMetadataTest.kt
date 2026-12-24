// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.patches

import java.util.zip.ZipFile
import kotlin.test.Test
import kotlin.test.assertTrue

class PatchMetadataTest {
    @Test
    fun `every patch in the bundle has a name and a description`() {
        // A dependency that isn't internal ends up here without either. The catalog check skips it.
        val incomplete = Bundle.patches.filter { it.name.isNullOrBlank() || it.description.isNullOrBlank() }
        assertTrue(incomplete.isEmpty(), "Patches without a name or description: ${incomplete.map { it.name }}")
    }

    @Test
    fun `every file in the bundle has a name no other bundle uses`() {
        // Bundles loaded together share one class loader, so a file another bundle also has, such as an
        // extensions/rifisfun.mpe, can be read in place of ours.
        val own = listOf("app/edbfi/", "extensions/edbfi/", "edbfi/")
        val shared =
            ZipFile(Bundle.file).use { zip ->
                zip
                    .entries()
                    .asSequence()
                    .filterNot { it.isDirectory }
                    .map { it.name }
                    .filterNot { name ->
                        name.startsWith("META-INF/") || Regex("classes\\d*\\.dex").matches(name) || own.any(name::startsWith)
                    }.toList()
            }
        assertTrue(shared.isEmpty(), "Bundle files outside $own, which another bundle could shadow: $shared")
    }
}
