package dev.rea.morphe.patches.common

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class LocatorSpecTest {
    @Test
    fun `portable v2 decodes the design example`() {
        val spec = decode(spec())
        val key = DexKey(DexMethodKey("Lui/Export;", "isEnabled"), "()Z")
        val target = PortableDexTarget(
            "enable-export", key, 3L..20L, 1..4,
            ReturnLiteralSite("allow-literal", 0, 1, ConstEncoding.FOUR_BIT),
        )
        assertEquals(
            LocatorSpecV2(2, "dev.example.reader", "release-a", SpecMode.PORTABLE, setOf("2.0"),
                listOf(DexSpecEntry("classes.dex", listOf(target)))),
            spec,
        )
    }

    @Test
    fun `pinned v2 preserves explicit ids and optional certificate offsets`() {
        val decoded = decode(pinnedSpec())
        assertEquals(SpecMode.PINNED, decoded.mode)
        assertEquals(
            PinnedDexTarget(
                "enable-export", DexKey(DexMethodKey("Lui/Export;", "isEnabled"), "()Z"), 13, 1,
                listOf(
                    PinnedDexSite(4, "00".repeat(21), "ab".repeat(21), 1, "cert"),
                    PinnedDexSite(2, "00ff", "ABcd", id = "raw"),
                ),
            ),
            decoded.dex.single().targets.single(),
        )
    }

    @Test
    fun `portable v2 also decodes string sites`() {
        val decoded = decode(spec(target(site = stringSite)))
        val target = decoded.dex.single().targets.single() as PortableDexTarget
        assertEquals(ReturnStringSite("allow-string", "old", "new", ConstEncoding.JUMBO), target.site)
    }

    @Test
    fun `unsupported schema and form have distinct diagnostic codes`() {
        reject(spec().replace("\"schemaVersion\":2", "\"schemaVersion\":3"), DiagnosticCode.UNSUPPORTED_SCHEMA)
        reject(spec().replace("\"schemaVersion\":2", "\"schemaVersion\":2147483648"), DiagnosticCode.UNSUPPORTED_SCHEMA)
        reject(spec().replace("returnLiteral", "unknownForm"), DiagnosticCode.UNSUPPORTED_FORM)
    }

    @Test
    fun `diagnostic rendering omits certificate material and untrusted detail`() {
        val summary = PatchDiagnostic(
            ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_VALUE,
            node = "classes.dex", targetId = "export\nforged", siteId = List(20) { "ab" }.joinToString(":"),
            detail = "underlying error: private input",
        ).render()
        assertEquals(
            "STRUCTURAL_DECODING/INVALID_VALUE node=classes.dex targetId=[redacted] siteId=[redacted]",
            summary,
        )
    }

    @Test
    fun `unknown fields are rejected at every object level without echoing the key`() {
        val secret = "private-input-not-a-schema-field"
        for (objectStart in listOf(
            """{"schemaVersion"""", """{"entry"""", """{"id":"enable-export"""",
            """{"owner"""", """{"id":"allow-literal"""",
        )) {
            val invalid = spec().replace(objectStart, """{"$secret":true,${objectStart.drop(1)}""")
            assertFalse(reject(invalid, DiagnosticCode.UNKNOWN_FIELD).message.orEmpty().contains(secret))
        }
        reject(pinnedSpec().replace("""{"id":"raw"""", """{"encoding":"SHORT","id":"raw""""), DiagnosticCode.UNKNOWN_FIELD)
    }

    @Test
    fun `invalid envelope and duplicate identities are rejected`() {
        val base = spec()
        for ((old, new) in listOf(
            "\"schemaVersion\":2," to "",
            "\"schemaVersion\":2" to "\"schemaVersion\":\"2\"",
            "\"mode\":\"PORTABLE\"" to "\"mode\":\"portable\"",
            "\"packageName\":\"dev.example.reader\"" to "\"packageName\":\" \"",
            "\"signerPolicyId\":\"release-a\"" to "\"signerPolicyId\":null",
            "[\"2.0\"]" to "[\"2.0\",\"2.0\"]",
            "[\"2.0\"]" to "[]",
            "[\"2.0\"]" to "[\" \"]",
            "\"classes.dex\"" to "\" \"",
            "[${target()}]" to "[]",
            "[${entry(target())}]" to "[]",
        )) reject(base.replace(old, new))
        reject(spec(entries = "${entry(target())},${entry(target(id = "other"))}"))
        reject(spec(entries = "${entry(target())},${entry(target(), "classes2.dex")}"))
        reject(pinnedSpec().replace("\"id\":\"cert\"", "\"id\":\"raw\""))
    }

    @Test
    fun `target shape must agree with mode and contain one site field`() {
        reject(spec(target().replace("\"site\":", "\"sites\":[],\"site\":")))
        reject(spec(target().replace(",\"site\":$literalSite", "")))
        reject(pinnedSpec().replace("\"codeUnits\":13", "\"codeUnits\":[3,20]"))
        reject(spec(target(registers = "1")))
        reject(pinnedSpec(mode = "PORTABLE"))
        reject(spec(mode = "PINNED"))
    }

    @Test
    fun `method identity and range shapes are checked`() {
        for (codeUnits in listOf("[-1,20]", "[20,3]", "[1,2,3]", "[1,\"2\"]", "[1,4294967296]")) {
            reject(spec(target(codeUnits = codeUnits)))
        }
        assertEquals(1L..4294967295L, (decode(spec(target(codeUnits = "[1,4294967295]")))
            .dex.single().targets.single() as PortableDexTarget).codeUnits)
        reject(spec().replace(",\"name\":\"isEnabled\"", ""))
        reject(spec().replace("\"owner\":\"Lui/Export;\",", ""))
        reject(spec().replace("\"()Z\"", "\"(Z\""))
        reject(spec().replace("\"()Z\"", "\"Z()\""))
        reject(spec().replace("\"()Z\"", "\"()\""))
        reject(spec().replace("\"()Z\"", "\"([V)Z\""))
        reject(spec().replace("Lui/Export;", "Lui//Export;"))
        reject(spec(target(registers = "[1,65536]")))
        reject(pinnedSpec().replace("\"registers\":1", "\"registers\":65536"))
    }

    @Test
    fun `invalid targets have identical diagnostics after permutation including missing ids`() {
        val first = target(id = "a").replace("\"()Z\"", "\"()\"")
        val last = target(id = "z", registers = "[1,65536]")
        val expected = PatchDiagnostic(ValidationPhase.STRUCTURAL_DECODING, DiagnosticCode.INVALID_VALUE,
            "locator-test", "a", detail = "prototype")
        assertEquals(expected, reject(spec("$first,$last")).diagnostic)
        assertEquals(expected, reject(spec("$last,$first")).diagnostic)
        val noId = target().replace("\"id\":\"enable-export\",", "")
        val badId = target().replace("\"id\":\"enable-export\"", "\"id\":null")
        assertEquals(reject(spec("$noId,$badId")).diagnostic, reject(spec("$badId,$noId")).diagnostic)
    }

    @Test
    fun `portable values must agree with form and encoding`() {
        reject(spec().replace("\"FOUR_BIT\"", "\"SHORT\""))
        reject(spec().replace("\"replacement\":1", "\"replacement\":8"))
        reject(spec().replace("\"FOUR_BIT\"", "\"SIXTEEN_BIT\"").replace("\"original\":0", "\"original\":32768"))
        reject(spec(target(site = stringSite.replace("\"JUMBO\"", "\"FOUR_BIT\""))))
        reject(spec(target(site = stringSite.replace("\"old\"", "\"\""))))
        reject(spec(target(site = literalSite.replace("\"form\":", "\"relativeOffset\":2,\"form\":"))),
            DiagnosticCode.UNKNOWN_FIELD)
    }

    @Test
    fun `pinned windows must contain equal widths of hex and fit the certificate placeholder`() {
        val secret = "not-hex-material"
        val invalid = reject(pinnedSpec().replace("\"00ff\"", "\"$secret\""))
        assertFalse(invalid.message.orEmpty().contains(secret))
        reject(pinnedSpec().replace("\"00ff\"", "\"0ff\""))
        reject(pinnedSpec().replace("\"00ff\"", "\"\""))
        reject(pinnedSpec().replace("\"00ff\"", "\"00\""))
        reject(pinnedSpec().replace("\"relativeOffset\":2", "\"relativeOffset\":-1"))
        reject(pinnedSpec().replace("\"certificateSha1ByteOffset\":1", "\"certificateSha1ByteOffset\":2"))
        reject(pinnedSpec().replace("\"certificateSha1ByteOffset\":1", "\"certificateSha1ByteOffset\":-1"))
        reject(pinnedSpec().replace("\"codeUnits\":13", "\"codeUnits\":12"))
        reject(pinnedSpec().replace("\"relativeOffset\":4", "\"relativeOffset\":2147483647"))
        val duplicate = """{"id":"raw-copy","relativeOffset":2,"originalHex":"0102","replacementHex":"0304"}"""
        assertEquals("raw-copy", reject(pinnedSpec().replace(pinnedSites, pinnedSites.dropLast(1) + ",$duplicate]"))
            .diagnostic.siteId)
    }

    @Test
    fun `legacy targets normalize without site ids and reject invalid or unknown site fields`() {
        val legacy = """
            {"id":"old","classDescriptor":"Lx/A;","methodName":"m","prototype":"()V",
             "instructionsSize":4,"registersSize":1,
             "sites":[{"relativeOffset":2,"originalHex":"0100","replacementHex":"aabb"}]}
        """.trimIndent()
        assertEquals(
            PinnedDexTarget("old", DexKey(DexMethodKey("Lx/A;", "m"), "()V"), 4, 1,
                listOf(PinnedDexSite(2, "0100", "aabb", id = null))),
            parseLegacyDexTarget(json(legacy), "loader", false),
        )
        for ((text, code) in listOf(
            legacy.replace("\"relativeOffset\":", "\"id\":\"unexpected\",\"relativeOffset\":") to DiagnosticCode.UNKNOWN_FIELD,
            legacy.replace("\"0100\"", "\"GG00\"") to DiagnosticCode.INVALID_VALUE,
        )) {
            val error = assertThrows(PatchDiagnosticException::class.java) {
                parseLegacyDexTarget(json(text), "loader", false)
            }
            assertEquals(ValidationPhase.STRUCTURAL_DECODING, error.diagnostic.phase)
            assertEquals(code, error.diagnostic.code)
        }
    }

    @Test
    fun `native-only v2 decodes with empty dex and maps to elf patch jobs`() {
        val decoded = decode(nativeSpec())
        assertEquals(emptyList<DexSpecEntry>(), decoded.dex)
        assertEquals(
            listOf(
                NativeSpecEntry(
                    "lib/arm64-v8a/libdemo.so",
                    listOf(
                        NativePortableSiteSpec(
                            "arm64-y-cs", "Java_Y_cs", "ff4305d1", "c0035fd6", "returnImmediate",
                        ),
                    ),
                ),
            ),
            decoded.native,
        )
        assertEquals(
            listOf(
                ElfPatchJob(
                    "lib/arm64-v8a/libdemo.so",
                    listOf(
                        ElfSymbolSiteSpec(
                            "arm64-y-cs", "Java_Y_cs", "ff4305d1", "c0035fd6", "returnImmediate",
                        ),
                    ),
                ),
            ),
            decoded.toPatchJobs(),
        )
    }

    @Test
    fun `mixed dex and native v2 decode and map to both job kinds`() {
        val text = """{"schemaVersion":2,"packageName":"dev.example.reader","signerPolicyId":"release-a",""" +
            """"mode":"PORTABLE","knownVersions":["2.0"],"dex":[${entry(target())}],""" +
            """"native":[${nativeEntry(nativeSite(id = "native-site"))}]}"""
        val decoded = decode(text)
        assertEquals(1, decoded.dex.size)
        assertEquals(1, decoded.native.size)
        val jobs = decoded.toPatchJobs()
        assertEquals(2, jobs.size)
        assertTrue(jobs[0] is DexPatchJob)
        assertEquals(
            ElfPatchJob(
                "lib/arm64-v8a/libdemo.so",
                listOf(
                    ElfSymbolSiteSpec(
                        "native-site", "Java_Y_cs", "ff4305d1", "c0035fd6", "returnImmediate",
                    ),
                ),
            ),
            jobs[1],
        )
    }

    @Test
    fun `native absent defaults to empty and empty overall work rejects`() {
        assertEquals(emptyList<NativeSpecEntry>(), decode(spec()).native)
        reject(nativeSpec(native = null, dex = ""))
        reject(nativeSpec(native = "", dex = ""))
    }

    @Test
    fun `native decode rejects invalid shapes fields ids and pinned mode`() {
        for (text in listOf(
            nativeSpec(native = "\"bad\""),
            nativeSpec(native = "null"),
            nativeSpec(native = "{}"),
            nativeSpec(native = """{"entry":" ","sites":[${nativeSite()}]}"""),
            nativeSpec(native = """{"entry":"lib/x.so","sites":[]}"""),
            nativeSpec(native = """{"entry":"lib/x.so"}"""),
            nativeSpec(native = """{"sites":[${nativeSite()}]}"""),
            nativeSpec(native = """{"entry":"lib/a.so","sites":[${nativeSite(id = "a")}]},""" +
                """{"entry":"lib/a.so","sites":[${nativeSite(id = "b")}]}"""),
            nativeSpec(dex = entry(target()), native = nativeEntry(entry = "classes.dex")),
            nativeSpec(native = nativeEntry(sites = nativeSite(id = " "))),
            nativeSpec(native = nativeEntry(sites = nativeSite(symbol = " "))),
            nativeSpec(native = nativeEntry(sites = nativeSite(originalHex = ""))),
            nativeSpec(native = nativeEntry(sites = nativeSite(replacementHex = ""))),
            nativeSpec(native = nativeEntry(sites = nativeSite(originalHex = "5"))),
            nativeSpec(native = nativeEntry(sites = nativeSite(originalHex = "zz"))),
            nativeSpec(native = nativeEntry(sites = nativeSite(originalHex = "55", replacementHex = "c3c3"))),
            nativeSpec(native = nativeEntry(
                sites = """{"id":"s","symbol":"Java_Y_cs","originalHex":"55","replacementHex":"c3"}""",
            )),
            nativeSpec(native = nativeEntry(
                sites = """{"symbol":"Java_Y_cs","originalHex":"55","replacementHex":"c3","form":"returnImmediate"}""",
            )),
        )) {
            reject(text)
        }

        val pinnedNative = reject(nativeSpec(native = nativeEntry(), mode = "PINNED"))
        assertEquals("portable native under pinned mode", pinnedNative.diagnostic.detail)
        reject(
            nativeSpec(
                dex = entry(target(codeUnits = "13", registers = "1", siteField = "sites", site = pinnedSites)),
                native = nativeEntry(),
                mode = "PINNED",
            ),
        )

        reject(
            nativeSpec(native = nativeEntry(sites = nativeSite(form = "returnLiteral"))),
            DiagnosticCode.UNSUPPORTED_FORM,
        )
    }

    @Test
    fun `native decode rejects unknown fields without echoing keys`() {
        val secret = "private-native-field"
        val base = nativeSpec()
        for (objectStart in listOf(
            """{"entry":"lib/arm64-v8a/libdemo.so"""", """{"id":"arm64-y-cs"""",
        )) {
            val invalid = base.replace(objectStart, """{"$secret":true,${objectStart.drop(1)}""")
            assertFalse(reject(invalid, DiagnosticCode.UNKNOWN_FIELD).message.orEmpty().contains(secret))
        }
    }

    @Test
    fun `dex and native share one global identifier namespace`() {
        val dexPinned = entry(target(codeUnits = "13", registers = "1", siteField = "sites", site = pinnedSites))
        val collisions = listOf(
            nativeSpec(dex = entry(target(id = "shared")), native = nativeEntry(nativeSite(id = "shared"))),
            nativeSpec(dex = entry(target()), native = nativeEntry(nativeSite(id = "allow-literal"))),
            nativeSpec(dex = dexPinned, native = nativeEntry(nativeSite(id = "raw"))),
            nativeSpec(dex = dexPinned, native = nativeEntry(nativeSite(id = "enable-export"))),
            nativeSpec(native = nativeEntry(
                sites = "${nativeSite(id = "a")},${nativeSite(id = "a", symbol = "Other")}",
            )),
            nativeSpec(
                native = "${nativeEntry(nativeSite(id = "dup"))},${nativeEntry(nativeSite(id = "dup"), "lib/b.so")}",
            ),
        )
        for (text in collisions) {
            val error = reject(text)
            assertEquals(ValidationPhase.STRUCTURAL_DECODING, error.diagnostic.phase)
            assertEquals(DiagnosticCode.INVALID_VALUE, error.diagnostic.code)
        }
        val duplicateDexSite = spec(entries = "${entry(target())},${entry(target(id = "other"))}")
        reject(duplicateDexSite)
    }

    @Test
    fun `native site ids and missing details are redacted in diagnostics`() {
        val hexId = "ab".repeat(20)
        val error = reject(nativeSpec(native = nativeEntry(sites = nativeSite(id = hexId, symbol = " "))))
        assertEquals(ValidationPhase.STRUCTURAL_DECODING, error.diagnostic.phase)
        assertEquals(DiagnosticCode.INVALID_VALUE, error.diagnostic.code)
        assertFalse(error.message.orEmpty().contains(hexId))
    }

    private fun reject(text: String, code: DiagnosticCode = DiagnosticCode.INVALID_VALUE): PatchDiagnosticException {
        val error = assertThrows(PatchDiagnosticException::class.java, { decode(text) }, text)
        assertEquals(ValidationPhase.STRUCTURAL_DECODING, error.diagnostic.phase)
        assertEquals(code, error.diagnostic.code)
        return error
    }

    private fun decode(text: String): LocatorSpecV2 = decodeLocatorV2(json(text), "locator-test")

    private fun json(text: String): JsonObject = parseJsonSpecObject(text.byteInputStream(), "locator-test")

    private fun spec(
        target: String = target(),
        mode: String = "PORTABLE",
        entries: String = entry(target),
    ): String = """{"schemaVersion":2,"packageName":"dev.example.reader","signerPolicyId":"release-a",""" +
        """"mode":"$mode","knownVersions":["2.0"],"dex":[$entries]}"""

    private fun entry(target: String, name: String = "classes.dex"): String =
        """{"entry":"$name","targets":[$target]}"""

    private fun target(
        id: String = "enable-export",
        codeUnits: String = "[3,20]",
        registers: String = "[1,4]",
        siteField: String = "site",
        site: String = literalSite,
    ): String = """{"id":"$id","key":{"owner":"Lui/Export;","name":"isEnabled"},"prototype":"()Z",""" +
        """"codeUnits":$codeUnits,"registers":$registers,"$siteField":$site}"""

    private fun pinnedSpec(mode: String = "PINNED"): String = spec(
        target(codeUnits = "13", registers = "1", siteField = "sites", site = pinnedSites), mode,
    )

    private fun nativeSpec(
        native: String? = nativeEntry(),
        dex: String = "",
        mode: String = "PORTABLE",
    ): String {
        val nativePart = if (native == null) "" else ""","native":[$native]"""
        return """{"schemaVersion":2,"packageName":"dev.example.reader","signerPolicyId":"release-a",""" +
            """"mode":"$mode","knownVersions":["2.0"],"dex":[$dex]$nativePart}"""
    }

    private fun nativeEntry(
        sites: String = nativeSite(),
        entry: String = "lib/arm64-v8a/libdemo.so",
    ): String = """{"entry":"$entry","sites":[$sites]}"""

    private fun nativeSite(
        id: String = "arm64-y-cs",
        symbol: String = "Java_Y_cs",
        originalHex: String = "ff4305d1",
        replacementHex: String = "c0035fd6",
        form: String = "returnImmediate",
    ): String = """{"id":"$id","symbol":"$symbol","originalHex":"$originalHex",""" +
        """"replacementHex":"$replacementHex","form":"$form"}"""

    private companion object {
        const val literalSite = """{"id":"allow-literal","form":"returnLiteral","original":0,"replacement":1,"encoding":"FOUR_BIT"}"""
        const val stringSite = """{"id":"allow-string","form":"returnString","original":"old","replacement":"new","encoding":"JUMBO"}"""
        val pinnedSites = """[{"id":"raw","relativeOffset":2,"originalHex":"00ff","replacementHex":"ABcd"},""" +
            """{"id":"cert","relativeOffset":4,"originalHex":"${"00".repeat(21)}",""" +
            """"replacementHex":"${"ab".repeat(21)}","certificateSha1ByteOffset":1}]"""
    }
}
