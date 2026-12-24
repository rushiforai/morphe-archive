package app.hushmessenger.patches.coexist

import app.hushmessenger.patches.MessengerTarget
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.SupportedAbi
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

/** Every supported 591 build as a failure names them, in VERSIONS order. */
internal val CODES_591 = MessengerTarget.VERSIONS.getValue("591.1.0.72.94").joinToString(" or ")

/** The supported sites with every load one instruction later, standing in for another build's. */
private val otherSites = expectedDexSites.mapKeys { (site, _) ->
    "${site.substringBeforeLast('@')}@${site.substringAfterLast('@').toInt() + 1}"
}

class DexSiteContractTest {
    private fun assertActionable(failure: PatchException) {
        assertContains(failure.message.orEmpty(), "Use an unmodified Messenger 591.1.0.72.94 APK")
        assertContains(failure.message.orEmpty(), "version code $CODES_591)")
    }

    @Test
    fun acceptsTheSupportedInstructionSites() {
        validateDexSites(expectedDexSites.toList())
    }

    @Test
    fun eachBuildAcceptsOnlyItsOwnInstructionSites() {
        assertEquals(MessengerTarget.VERSION_CODES.toSet(), expectedDexSitesByBuild.keys)
        // 591's arm64 builds load the permissions at the same sites, and so do its armv7 builds at theirs.
        for ((code, abi) in MessengerTarget.ABIS) {
            val own = if (abi == SupportedAbi.ARM64_V8A) expectedDexSites348119500 else expectedDexSites348119478
            val others = if (abi == SupportedAbi.ARM64_V8A) expectedDexSites348119478 else expectedDexSites348119500
            validateDexSites(own.toList(), expectedDexSitesFor("$code"))
            assertFailsWith<PatchException> { validateDexSites(others.toList(), expectedDexSitesFor("$code")) }
        }
        assertEquals(3, expectedDexSites348119500.size)
        assertEquals(3, expectedDexSites348119478.size)
        val sites = expectedDexSitesByBuild + (348023505 to otherSites)
        validateDexSites(otherSites.toList(), expectedDexSitesFor("348023505", sites))
        assertFailsWith<PatchException> { validateDexSites(otherSites.toList(), expectedDexSitesFor("348119500", sites)) }
        assertFailsWith<PatchException> { validateDexSites(expectedDexSites.toList(), expectedDexSitesFor("348023505", sites)) }
    }

    @Test
    fun aSecondVersionNameUsesItsOwnBuildsSitesAndIsNamedInFailures() {
        val versions = MessengerTarget.VERSIONS + ("590.0.0.1.91" to listOf(348000001))
        val sites = expectedDexSitesByBuild + (348000001 to otherSites)
        validateVersionCode("348000001", versions)
        assertFailsWith<PatchException> { validateVersionCode("348000001") }
        validateDexSites(otherSites.toList(), expectedDexSitesFor("348000001", sites), versions)
        val failure = assertFailsWith<PatchException> {
            validateDexSites(expectedDexSites.toList(), expectedDexSitesFor("348000001", sites), versions)
        }
        assertContains(failure.message.orEmpty(),
            "Use an unmodified Messenger ${MessengerTarget.supportedApks()} or 590.0.0.1.91 APK (version code 348000001).")
    }

    @Test
    fun rejectsALoadAboveV255BeforeAnySiteIsRenamed() {
        val sites = expectedDexSites.toList()
        validateDexSites(sites, registers = sites.associate { it.first to 255 })
        val wide = sites.last().first
        val failure = assertFailsWith<PatchException> {
            validateDexSites(sites, registers = sites.associate { it.first to 0 } + (wide to 256))
        }
        assertContains(failure.message.orEmpty(), "$wide uses v256 for a permission")
        assertActionable(failure)
    }

    @Test
    fun rejectsAMissingInstructionSite() {
        val failure = assertFailsWith<PatchException> {
            validateDexSites(expectedDexSites.toList().dropLast(1))
        }
        assertContains(failure.message.orEmpty(), "expected 3 permission loads")
        assertActionable(failure)
    }

    @Test
    fun rejectsAChangedLiteralWithTheSameLoadCount() {
        val changed = expectedDexSites.toList().toMutableList()
        changed[0] = changed[0].first to "com.facebook.receiver.permission.ACCESS"

        val failure = assertFailsWith<PatchException> { validateDexSites(changed) }
        assertContains(failure.message.orEmpty(), "instruction sites differ")
        assertActionable(failure)
    }

    @Test
    fun rejectsAChangedMethodWithTheSameLiteral() {
        val changed = expectedDexSites.toList().toMutableList()
        changed[0] = changed[0].first.let { "${it.substringBeforeLast('@')}@${it.substringAfterLast('@').toInt() + 1}" } to changed[0].second

        val failure = assertFailsWith<PatchException> { validateDexSites(changed) }
        assertContains(failure.message.orEmpty(), "instruction sites differ")
        assertActionable(failure)
    }
}
