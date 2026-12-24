package dev.rea.morphe.patches.store

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dev.rea.morphe.patches.common.StoreSpec
import dev.rea.morphe.patches.common.StoreSpecLoader
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

internal class StoreSpecLoaderTest {
    @Test
    fun `load parses synthetic spec with optional raw certificate offset`() {
        val spec = load(baseSpec())

        assertEquals(1, spec.schemaVersion)
        assertEquals("com.example.demo", spec.packageName)
        assertEquals("1.0.0", spec.versionName)
        assertEquals("classes.dex", spec.targetDex)
        assertEquals("a".repeat(40), spec.defaultCertificateSha1)

        assertEquals(1, spec.dexTargets.size)
        val target = spec.dexTargets.single()
        assertEquals("demo_target", target.id)
        assertEquals("Lx/A;", target.classDescriptor)
        assertEquals("m", target.methodName)
        assertEquals("()V", target.prototype)
        assertEquals(17, target.instructionsSize)
        assertEquals(1, target.registersSize)
        assertEquals(2, target.sites.size)
        assertEquals(0, target.sites[0].relativeOffset)
        assertNull(target.sites[0].certificateSha1ByteOffset)
        assertEquals(12, target.sites[1].certificateSha1ByteOffset)

        assertEquals(1, spec.nativePatches.size)
        val nativePatch = spec.nativePatches.single()
        assertEquals("lib/arm64-v8a/libdemo.so", nativePatch.entry)
        assertEquals("demo_symbol", nativePatch.sites.single().symbol)
        assertEquals(0x1234L, nativePatch.sites.single().offset)

        assertEquals(2, spec.expectedDexSites)
        assertEquals(1, spec.expectedNativeSites)
    }

    @Test
    fun `bundled Store 1_26_0 spec loads with expected counts and certificate site`() {
        val stream = StoreSpecLoader::class.java.classLoader
            ?.getResourceAsStream("store/v1_26_0.json")
        assertNotNull(stream, "store/v1_26_0.json must be bundled")
        val spec = stream!!.use { StoreSpecLoader.load(it) }

        assertEquals(1, spec.schemaVersion)
        assertEquals("com.skhy.store", spec.packageName)
        assertEquals("1.26.0", spec.versionName)
        assertEquals("classes.dex", spec.targetDex)
        assertEquals("e8404b806937b690b087fecca7845f7dfa34371e", spec.defaultCertificateSha1)
        assertEquals(16, spec.expectedDexSites)
        assertEquals(24, spec.expectedNativeSites)
        assertEquals(16, spec.dexTargets.sumOf { it.sites.size })
        assertEquals(24, spec.nativePatches.sumOf { it.sites.size })
        assertEquals(5, spec.nativePatches.size)

        val certificateSites = spec.dexTargets.flatMap { target ->
            target.sites.filter { it.certificateSha1ByteOffset != null }
        }
        assertEquals(1, certificateSites.size)
        assertEquals(12, certificateSites.single().certificateSha1ByteOffset)
    }

    @Test
    fun `load rejects wrong schemaVersion`() {
        val json = baseSpec()
        json.addProperty("schemaVersion", 2)
        assertThrows(IllegalArgumentException::class.java) {
            load(json)
        }
    }

    private fun load(json: JsonObject): StoreSpec =
        StoreSpecLoader.load(json.toString().byteInputStream(Charsets.UTF_8))

    private fun baseSpec(): JsonObject = JsonParser.parseString(
        """
        {
          "schemaVersion": 1,
          "packageName": "com.example.demo",
          "versionName": "1.0.0",
          "targetDex": "classes.dex",
          "defaultCertificateSha1": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
          "dexTargets": [
            {
              "id": "demo_target",
              "classDescriptor": "Lx/A;",
              "methodName": "m",
              "prototype": "()V",
              "instructionsSize": 17,
              "registersSize": 1,
              "sites": [
                {
                  "relativeOffset": 0,
                  "originalHex": "0100",
                  "replacementHex": "aabb"
                },
                $SYNTHETIC_CERTIFICATE_SITE
              ]
            }
          ],
          "nativePatches": [
            {
              "entry": "lib/arm64-v8a/libdemo.so",
              "sites": [
                {
                  "symbol": "demo_symbol",
                  "offset": 4660,
                  "originalHex": "c0035fd6",
                  "replacementHex": "00008052"
                }
              ]
            }
          ],
          "counts": {
            "dexSites": 2,
            "nativeSites": 1
          }
        }
        """.trimIndent(),
    ).asJsonObject
}

internal val SYNTHETIC_CERTIFICATE_SITE = """
    {"relativeOffset":2,"originalHex":"0200${"00".repeat(30)}",
     "replacementHex":"cccc${"00".repeat(30)}","certificateSha1ByteOffset":12}
""".trimIndent()
