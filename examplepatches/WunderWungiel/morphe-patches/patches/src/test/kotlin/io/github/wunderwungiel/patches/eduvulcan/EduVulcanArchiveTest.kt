package io.github.wunderwungiel.patches.eduvulcan

import com.reandroid.arsc.chunk.xml.AndroidManifestBlock
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import java.io.ByteArrayInputStream
import java.util.zip.ZipFile
import kotlin.test.*

class EduVulcanArchiveTest {
    @Test
    fun `integration - the build profile matches the original archive`() {
        ZipFile(EduVulcanArchive.path).use { xapk ->
            // Downloads differ in language, density and extra ABI splits; the hashes below pin what the patches use.
            val modules = xapk.entries().asSequence().map { it.name }.filter { it.endsWith(".apk") }.toSet()
            for (module in listOf("base.apk", "split_config.arm64_v8a.apk")) assertContains(modules, module)
        }
        val manifest = AndroidManifestBlock.load(ByteArrayInputStream(EduVulcanArchive.read("AndroidManifest.xml")))
        assertEquals(EduVulcanBuild.packageName, manifest.packageName)
        assertEquals(EduVulcanBuild.version, manifest.versionName)
        assertEquals(EduVulcanBuild.versionCode, manifest.versionCode)
        assertEquals(EduVulcanBuild.compatibility.targets.single().minSdk, manifest.minSdkVersion)
        assertEquals("base__abi,base__density", manifest.manifestElement.searchAttributeByName("requiredSplitTypes").valueAsString)
        for ((path, hash) in EduVulcanBuild.dexSha256 + (EduVulcanBuild.nativePath to EduVulcanBuild.nativeSha256)) {
            assertEquals(hash, NativePatcher.sha256(EduVulcanArchive.read(path)), path)
        }
    }
}
