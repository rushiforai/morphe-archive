package dev.rea.morphe.patches.ssm

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dev.rea.morphe.patches.common.DiagnosticCode
import dev.rea.morphe.patches.common.PatchDiagnosticException
import dev.rea.morphe.patches.common.SsmSpec
import dev.rea.morphe.patches.common.SsmSpecLoader
import dev.rea.morphe.patches.store.SYNTHETIC_CERTIFICATE_SITE
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

internal class SsmSpecLoaderTest {
    @Test
    fun `load parses minimal synthetic spec`() {
        val spec = load(baseSpec())

        assertEquals(1, spec.schemaVersion)
        assertEquals("com.example.demo", spec.packageName)
        assertEquals("1.0.0", spec.versionName)

        assertEquals("assets/db.dat", spec.dbDat.entry)
        assertEquals("lib/arm64-v8a/libpacker.so", spec.dbDat.packerLibrary)
        assertEquals(4, spec.dbDat.blowfishOffset)
        assertEquals(4168, spec.dbDat.blowfishLength)
        assertEquals(40, spec.dbDat.blockHeaderSize)
        assertEquals("HmacSHA1", spec.dbDat.hmacAlgorithm)
        assertEquals("00112233445566778899aabbccddeeff", spec.dbDat.maskHex)
        assertEquals("0f1e2d3c4b5a69788796a5b4c3d2e1f0", spec.dbDat.keySeedHex)
        assertEquals("0102030405060708090a0b0c0d0e0f10", spec.dbDat.hmacMessageHex)
        assertEquals(listOf("classes.dex", "classes2.dex"), spec.dbDat.innerDexNames)

        assertEquals("classes.dex", spec.targetDex)
        assertEquals(1, spec.dexTargets.size)
        val target = spec.dexTargets.single()
        assertEquals("demo_target", target.id)
        assertEquals("Lx/A;", target.classDescriptor)
        assertEquals("m", target.methodName)
        assertEquals("()V", target.prototype)
        assertEquals(4, target.instructionsSize)
        assertEquals(1, target.registersSize)
        assertEquals(1, target.sites.size)
        assertEquals(2, target.sites.single().relativeOffset)
        assertEquals("0100", target.sites.single().originalHex)
        assertEquals("aabb", target.sites.single().replacementHex)

        assertEquals("demo_target", spec.certificateReference.targetId)
        assertEquals(0, spec.certificateReference.relativeOffset)
        assertEquals("1a01", spec.certificateReference.shortOpcodeHex)
        assertEquals("1b01", spec.certificateReference.longOpcodeHex)
        assertEquals("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", spec.certificateReference.defaultCertificateSha1)

        assertEquals("ssm/addon.dex", spec.addonDex.resource)
        assertEquals("classes3.dex", spec.addonDex.outputName)

        assertEquals(1, spec.nativePatches.size)
        val nativePatch = spec.nativePatches.single()
        assertEquals("lib/arm64-v8a/libdemo.so", nativePatch.entry)
        assertEquals(1, nativePatch.sites.size)
        assertEquals("demo_symbol", nativePatch.sites.single().symbol)
        assertEquals(0x1234L, nativePatch.sites.single().offset)
        assertEquals("c0035fd6", nativePatch.sites.single().originalHex)
        assertEquals("00008052", nativePatch.sites.single().replacementHex)

        val manifest = spec.manifest
        assertEquals("com.example.demo.OldApp", manifest.applicationClassFrom)
        assertEquals("com.example.demo.NewApp", manifest.applicationClassTo)
        assertEquals("decoyAttr", manifest.decoyAttributeName)
        assertEquals(":decoyAttr", manifest.decoyLookupKey)
        assertEquals(setOf("android.permission.DEMO_A"), manifest.removedPermissions)
        assertEquals(setOf("com.example.demo.RemovedService"), manifest.removedServices)
        assertEquals(setOf("demo_scrub"), manifest.scrubStrings)
        assertEquals(34, manifest.compileSdkVersion)
        assertEquals("R", manifest.compileSdkVersionCodename)
        assertEquals(340000, manifest.platformBuildVersionCode)
        assertEquals(34, manifest.platformBuildVersionName)
        assertEquals(33, manifest.targetSdkVersion)
        assertEquals(100, manifest.inPlaceVersionCode)

        assertEquals(listOf("lib/arm64-v8a/libpacker.so"), spec.deletedEntries)
        assertEquals(1, spec.expectedDexSites)
        assertEquals(1, spec.expectedNativeSites)
    }

    @Test
    fun `load rejects wrong schemaVersion`() {
        val json = baseSpec()
        json.addProperty("schemaVersion", 2)
        assertRejected(json)
    }

    @Test
    fun `legacy SSM rejects the raw certificate site accepted by Store`() {
        val json = baseSpec()
        val target = json.getAsJsonObject("dexPatches").getAsJsonArray("targets")[0].asJsonObject
        target.addProperty("instructionsSize", 17)
        target.add("sites", JsonParser.parseString("[$SYNTHETIC_CERTIFICATE_SITE]"))
        val error = assertThrows(PatchDiagnosticException::class.java) { load(json) }
        assertEquals(DiagnosticCode.UNKNOWN_FIELD, error.diagnostic.code)
        assertEquals("demo_target", error.diagnostic.targetId)
    }

    @Test
    fun `load rejects duplicate deletedEntries`() {
        val json = baseSpec()
        json.add("deletedEntries", JsonParser.parseString("""["a.dex", "b.dex", "a.dex"]"""))
        assertRejected(json)
    }

    @Test
    fun `load rejects decoy lookupKey that is not colon-prefixed attribute name`() {
        val json = baseSpec()
        val decoy = json.getAsJsonObject("manifest").getAsJsonObject("decoyAttribute")
        decoy.addProperty("lookupKey", ":otherAttr")
        assertRejected(json)
    }

    @Test
    fun `load rejects missing top-level and nested fields`() {
        val missingTopLevel = baseSpec()
        missingTopLevel.remove("packageName")
        assertRejected(missingTopLevel)

        val missingNested = baseSpec()
        missingNested.getAsJsonObject("db").remove("entry")
        assertRejected(missingNested)

        val missingManifest = baseSpec()
        missingManifest.getAsJsonObject("manifest").remove("targetSdkVersion")
        assertRejected(missingManifest)
    }

    private fun assertRejected(json: JsonObject) {
        assertThrows(IllegalArgumentException::class.java) {
            load(json)
        }
    }

    private fun load(json: JsonObject): SsmSpec =
        SsmSpecLoader.load(json.toString().byteInputStream(Charsets.UTF_8))

    private fun baseSpec(): JsonObject = JsonParser.parseString(
        """
        {
          "schemaVersion": 1,
          "packageName": "com.example.demo",
          "versionName": "1.0.0",
          "db": {
            "entry": "assets/db.dat",
            "packerLibrary": "lib/arm64-v8a/libpacker.so",
            "blowfishOffset": 4,
            "blowfishLength": 4168,
            "blockHeaderSize": 40,
            "hmacAlgorithm": "HmacSHA1",
            "maskHex": "00112233445566778899aabbccddeeff",
            "keySeedHex": "0f1e2d3c4b5a69788796a5b4c3d2e1f0",
            "hmacMessageHex": "0102030405060708090a0b0c0d0e0f10",
            "innerDexNames": ["classes.dex", "classes2.dex"]
          },
          "dexPatches": {
            "targetDex": "classes.dex",
            "targets": [
              {
                "id": "demo_target",
                "classDescriptor": "Lx/A;",
                "methodName": "m",
                "prototype": "()V",
                "instructionsSize": 4,
                "registersSize": 1,
                "sites": [
                  {
                    "relativeOffset": 2,
                    "originalHex": "0100",
                    "replacementHex": "aabb"
                  }
                ]
              }
            ],
            "certificateReference": {
              "targetId": "demo_target",
              "relativeOffset": 0,
              "originalHex": "0000000000000000000000000000",
              "shortOpcodeHex": "1a01",
              "longOpcodeHex": "1b01",
              "defaultCertificateSha1": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
            }
          },
          "addonDex": {
            "resource": "ssm/addon.dex",
            "outputName": "classes3.dex"
          },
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
          "manifest": {
            "applicationClassName": {
              "from": "com.example.demo.OldApp",
              "to": "com.example.demo.NewApp"
            },
            "decoyAttribute": {
              "name": "decoyAttr",
              "lookupKey": ":decoyAttr"
            },
            "removedPermissions": ["android.permission.DEMO_A"],
            "removedServices": ["com.example.demo.RemovedService"],
            "scrubStrings": ["demo_scrub"],
            "compileSdkVersion": 34,
            "compileSdkVersionCodename": "R",
            "platformBuildVersionCode": 340000,
            "platformBuildVersionName": 34,
            "targetSdkVersion": 33,
            "inPlaceVersionCode": 100
          },
          "deletedEntries": ["lib/arm64-v8a/libpacker.so"],
          "counts": {
            "dexSites": 1,
            "nativeSites": 1
          }
        }
        """.trimIndent(),
    ).asJsonObject
}
