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
        0xfa8c04 to "c0820091c0035fd6",
        0xfa8c88 to "c0c20091c0035fd6",
        0xfa8a60 to "c0c20091c0035fd6",
        0x10c8e8c to "67d30094",
        0xfcd214 to "5e000014",
    ).mapValues { hex(it.value) }

    private val webFixtures = mapOf(
        0xaa4bcc to "023002b8",
        0xce8908 to "c0820091",
        0x8b4dc0 to "6127409121dc45f9",
        0x869cb4 to "c0820091",
        0x85a934 to "c0820091",
        0x120b978 to "c0820091",
        0xe0d110 to "c0c20091",
        0xe4b074 to "c0820091",
        0xeed238 to "bec50e94",
        0x129e930 to "a0835ff800f040b87033409110ca46f91f00106b61000054c0c20091c0035fd6ce28f417",
        0x126ac80 to "c0820091",
        0xe41ff4 to "5f0800f120010054",
        0x790d6 to "7765626d7367",
        0x823e0 to "7765626d7367",
        0x8dd26 to "7765626d7367",
        0xba73b to "7765626d7367",
        0x11145b to "7765626d7367",
        0x124cd2 to "7765626d7367",
        0x130345 to "7765626d7367",
        0x131abb to "7765626d7367",
        0x13ccb1 to "7765626d7367",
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
        Patch.Refresh in state -> "1cffb30000000000"
        Patch.Messages in state -> "54e9b30000000000"
        else -> "30e9b30000000000"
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
                assertEquals("26.09.02 (G)", build.version)
                assertEquals(1042, build.versionCode)
                assertEquals(SupportedAbi.ARM64_V8A, build.abi)
                assertEquals(29, build.minSdk)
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
        assertContentEquals(ByteArray(36), states.getValue(setOf(Patch.Refresh)).copyOfRange(0x129e930, 0x129e954))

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
        for ((offset, patch) in listOf(0xfa8c04 to Patch.Premium, 0xaa4bcc to Patch.Messages, 0x8792b8 to Patch.Refresh)) {
            val mutated = original.copyOf().also { it[offset] = it[offset].inc() }
            assertFailsWith<PatchException> { patch.apply(mutated) }
        }
        original[0x760000] = original[0x760000].inc()
        for (patch in Patch.entries) assertFailsWith<PatchException> { patch.apply(original) }
    }
}
