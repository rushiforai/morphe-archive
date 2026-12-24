package io.github.wunderwungiel.patches.eduvulcan

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import io.github.wunderwungiel.patches.shared.native.NativePatcher
import io.github.wunderwungiel.patches.shared.native.hex
import kotlin.test.*

class EduVulcanCompositionTest {
    private enum class Patch(val apply: (ByteArray) -> ByteArray) {
        Premium(PremiumEdits::apply),
        Messages(MessageEdits::apply),
        Refresh(RefreshEdits::apply),
    }

    private val premiumFixtures = mapOf(
        0xfb1f04 to "c0820091c0035fd6",
        0xfb1f8c to "c0c20091c0035fd6",
        0xfb1d5c to "c0c20091c0035fd6",
        0xf3caf8 to "44ff0694",
        0xfd6f20 to "5e000014",
    ).mapValues { hex(it.value) }

    private val webFixtures = mapOf(
        0xa08d60 to "023002b8",
        0xc2e608 to "c0820091",
        0x8b838c to "6127409121dc45f9",
        0x86d354 to "c0820091",
        0x85dfd4 to "c0820091",
        0x120c574 to "c0820091",
        0xe0b2cc to "c0c20091",
        0xe491dc to "c0820091",
        0xeeb050 to "d4cc0e94",
        0x129e3a0 to "a0835ff800f040b87033409110ca46f91f00106b61000054c0c20091c0035fd6f34ef417",
        0x126cb1c to "c0820091",
        0xe40164 to "5f0800f120010054",
        0x7907e to "7765626d7367",
        0x82347 to "7765626d7367",
        0x8dc9d to "7765626d7367",
        0xba3d2 to "7765626d7367",
        0x111015 to "7765626d7367",
        0x124856 to "7765626d7367",
        0x12fe8b to "7765626d7367",
        0x1315e8 to "7765626d7367",
        0x13c8c8 to "7765626d7367",
    ).mapValues { hex(it.value) }

    // The recorded output hashes pin these bytes.
    private val refreshFixtures = RefreshCode.hooks.mapValues { it.value.bytes } + (RefreshCode.PAYLOAD to RefreshCode.payload)

    private val digests = mapOf(
        emptySet<Patch>() to EduVulcanBuild.nativeSha256,
        setOf(Patch.Premium) to EduVulcanBuild.premiumSha256,
        setOf(Patch.Messages) to EduVulcanBuild.messagesSha256,
        setOf(Patch.Refresh) to EduVulcanBuild.refreshSha256,
        setOf(Patch.Premium, Patch.Messages) to EduVulcanBuild.premiumMessagesSha256,
        setOf(Patch.Premium, Patch.Refresh) to EduVulcanBuild.premiumRefreshSha256,
        setOf(Patch.Messages, Patch.Refresh) to EduVulcanBuild.messagesRefreshSha256,
        setOf(Patch.Premium, Patch.Messages, Patch.Refresh) to EduVulcanBuild.allPatchesSha256,
    )

    private fun sizeFor(state: Set<Patch>) = when {
        Patch.Refresh in state -> "8cf9b30000000000"
        Patch.Messages in state -> "c4e3b30000000000"
        else -> "a0e3b30000000000"
    }

    @Test
    fun `profiles accept exactly the recorded transitions and resize only when needed`() {
        assertEquals(8, digests.values.toSet().size)
        val profiles = mapOf(
            Patch.Premium to EduVulcanBuild.premiumBuilds(emptyList()),
            Patch.Messages to EduVulcanBuild.messagesBuilds(emptyList()),
            Patch.Refresh to EduVulcanBuild.refreshBuilds(emptyList()),
        )
        for ((patch, builds) in profiles) {
            val sources = digests.filterKeys { patch !in it }
            assertEquals(sources.size, builds.sumOf { 1 + it.compatibleInputs.size })
            for ((state, input) in sources) {
                val build = builds.single { it.originalSha256 == input || input in it.compatibleInputs }
                val output = build.compatibleInputs[input] ?: build.patchedSha256
                assertEquals(digests.getValue(state + patch), output)
                assertEquals(sizeFor(state) != sizeFor(state + patch), build.edits.isNotEmpty())
                assertEquals("26.09.01 (G)", build.version)
                assertEquals(1037, build.versionCode)
                assertEquals(SupportedAbi.ARM64_V8A, build.abi)
                assertEquals(32, build.minSdk)
            }
        }
    }

    private fun fixtureState(original: ByteArray, state: Set<Patch>): ByteArray {
        val data = original.copyOf()
        for (patch in state) {
            val fixtures = when (patch) {
                Patch.Premium -> premiumFixtures
                Patch.Messages -> webFixtures
                Patch.Refresh -> refreshFixtures
            }
            for ((offset, replacement) in fixtures) replacement.copyInto(data, offset)
        }
        for (offset in listOf(0xd0, 0xd8, 0x12a02f8)) hex(sizeFor(state)).copyInto(data, offset)
        return data
    }

    @Test
    fun `integration - every patch order matches the recorded bytes and rejects reapplication`() {
        val original = EduVulcanArchive.read(EduVulcanBuild.nativePath)
        assertEquals(EduVulcanBuild.nativeSha256, NativePatcher.sha256(original))
        val states = digests.keys.associateWith { fixtureState(original, it) }
        assertEquals(digests, states.mapValues { NativePatcher.sha256(it.value) })
        assertContentEquals(ByteArray(36), states.getValue(setOf(Patch.Refresh)).copyOfRange(0x129e3a0, 0x129e3c4))

        fun checkOrders(input: ByteArray, order: List<Patch>) {
            for (patch in Patch.entries) {
                if (patch in order) {
                    assertFailsWith<PatchException> { patch.apply(input) }
                    continue
                }
                val next = order + patch
                val result = patch.apply(input)
                assertContentEquals(states.getValue(next.toSet()), result, next.toString())
                checkOrders(result, next)
            }
        }
        checkOrders(original, emptyList())
    }

    @Test
    fun `integration - reject mutations inside and outside patch locations`() {
        val original = EduVulcanArchive.read(EduVulcanBuild.nativePath)
        for ((offset, patch) in listOf(0xfb1f04 to Patch.Premium, 0xa08d60 to Patch.Messages, 0x87c95c to Patch.Refresh)) {
            val mutated = original.copyOf().also { it[offset] = it[offset].inc() }
            assertFailsWith<PatchException> { patch.apply(mutated) }
        }
        original[0x760000] = original[0x760000].inc()
        for (patch in Patch.entries) assertFailsWith<PatchException> { patch.apply(original) }
    }
}
