package tw.pamogug.manager

import tw.pamogug.core.PatchInfo
import tw.pamogug.core.Packages
import tw.pamogug.manager.flow.MICROG_PATCH
import tw.pamogug.manager.flow.chosenOf
import tw.pamogug.manager.health.Fix
import tw.pamogug.manager.health.HealthFacts
import tw.pamogug.manager.health.LINK_ARGUMENTS
import tw.pamogug.manager.health.LINK_COMMAND
import tw.pamogug.manager.health.LinksNow
import tw.pamogug.manager.health.LinkTarget
import tw.pamogug.manager.health.LocationAccess
import tw.pamogug.manager.health.Message
import tw.pamogug.manager.microg.MICROG
import tw.pamogug.manager.microg.MICROG_7
import tw.pamogug.manager.microg.Microg
import tw.pamogug.manager.microg.installable
import tw.pamogug.manager.microg.microgOf
import tw.pamogug.manager.microg.needed
import tw.pamogug.manager.health.Status
import tw.pamogug.manager.health.checks
import tw.pamogug.manager.health.holds
import tw.pamogug.manager.install.AppRecord
import tw.pamogug.manager.install.InstallConflict
import tw.pamogug.manager.install.InstallSource
import tw.pamogug.manager.install.conflictOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val PLAY = "com.android.vending"
private const val GOOGLE = "com.google.android.packageinstaller"

class InstallSourceTest {
    private fun accepted(initiating: String?, installing: String?) = InstallSource(initiating, installing).acceptedByAndroidAuto

    @Test fun `Play as initiator is accepted whoever installed`() {
        for (installing in listOf(PLAY, null, "com.example")) assertEquals(true, accepted(PLAY, installing))
    }

    @Test fun `Google's installer is accepted only on behalf of Play`() {
        assertEquals(true, accepted(GOOGLE, PLAY))
        for (installing in listOf(null, GOOGLE, "tw.pamogug.app")) assertEquals(false, accepted(GOOGLE, installing))
    }

    @Test fun `look-alike installers that KingInstaller lets pass are refused`() {
        for (other in listOf("com.android.packageinstaller", "com.miui.packageinstaller", "com.samsung.android.packageinstaller"))
            assertEquals(false, accepted(other, PLAY), other)
    }

    @Test fun `adb and unknown are refused even with Play as installer`() {
        assertEquals(false, accepted("com.android.shell", PLAY))
        assertEquals(false, accepted(null, PLAY))
        assertEquals(false, accepted(null, null))
    }
}

class ChosenPatchesTest {
    private val patches = listOf(PatchInfo("a", null, true), PatchInfo("b", null, false), PatchInfo(MICROG_PATCH, null, false))

    @Test fun `the defaults and microG, nothing else`() = assertEquals(setOf("a", MICROG_PATCH), chosenOf(patches))

    @Test fun `a bundle without the microG patch is refused`() {
        assertFailsWith<IllegalStateException> { chosenOf(patches.dropLast(1)) }
    }
}

class ConflictTest {
    private val app = AppRecord(Packages.PATCHED_MAPS, "1", 10, setOf("a"))

    @Test fun `the same key updates in place`() {
        assertNull(conflictOf(null, app))
        assertNull(conflictOf(app, app))
        assertNull(conflictOf(app, app.copy(versionCode = 11)))
        assertNull(conflictOf(app.copy(packageName = "other", signers = setOf("b")), app))
    }

    @Test fun `another key or an older version does not`() {
        assertEquals(InstallConflict.SIGNATURE, conflictOf(app, app.copy(signers = setOf("b"))))
        assertEquals(InstallConflict.SIGNATURE, conflictOf(app, app.copy(signers = setOf("b"), versionCode = 9)))
        assertEquals(InstallConflict.DOWNGRADE, conflictOf(app, app.copy(versionCode = 9)))
    }
}

class HealthTest {
    private fun app(name: String, version: String = "1", enabled: Boolean = true) =
        AppRecord(name, version, 1, setOf("a"), enabled = enabled)
    private val maps = LinkTarget.App(Packages.PATCHED_MAPS, "Maps")
    private val good = HealthFacts(
        app(Packages.PATCHED_MAPS), InstallSource(GOOGLE, PLAY), false, Microg.Current(app(MICROG.packageName)), LocationAccess.PRECISE,
        maps, maps, app(Packages.ANDROID_AUTO, "18.3.665004"),
    )

    private fun status(facts: HealthFacts, title: Int) = checks(facts).single { it.title == title }.status

    @Test fun `a Maps with the patches of an earlier version is to be patched again`() {
        val check = checks(good.copy(outdated = true)).single { it.title == R.string.check_maps }
        assertEquals(Status.WARNING to Fix.PATCH, check.status to check.fix)
    }

    @Test fun `all green needs no fix`() {
        assertEquals(7, checks(good).size)
        // MicroG always offers its settings.
        assertTrue(checks(good).all { it.status == Status.OK && (it.fix == null || it.fix == Fix.MICROG) })
    }

    @Test fun `without Maps nothing about Maps is green`() {
        val found = checks(good.copy(maps = null, source = null, location = null)).associateBy { it.title }
        assertEquals(Status.PROBLEM, found[R.string.check_maps]!!.status)
        assertEquals(Fix.PATCH, found[R.string.check_maps]!!.fix)
        for (title in listOf(R.string.check_source, R.string.check_location, R.string.check_link_short, R.string.check_link_maps))
            assertEquals(Status.UNKNOWN, found[title]!!.status)
    }

    @Test fun `what Android does not tell is unknown`() {
        val dark = good.copy(source = null, location = null, shortLink = LinkTarget.Unknown, mapsLink = LinkTarget.Unknown)
        for (title in listOf(R.string.check_source, R.string.check_location, R.string.check_link_short, R.string.check_link_maps))
            assertEquals(Status.UNKNOWN, status(dark, title))
    }

    @Test fun `each fault shows`() {
        assertEquals(Status.PROBLEM, status(good.copy(source = InstallSource("com.android.shell", null)), R.string.check_source))
        assertEquals(Status.PROBLEM, status(good.copy(location = LocationAccess.NONE), R.string.check_location))
        assertEquals(Status.WARNING, status(good.copy(location = LocationAccess.APPROXIMATE), R.string.check_location))
        assertEquals(Status.PROBLEM, status(good.copy(shortLink = LinkTarget.App("com.android.chrome", "Chrome")), R.string.check_link_short))
        assertEquals(Status.WARNING, status(good.copy(mapsLink = LinkTarget.Asks), R.string.check_link_maps))
        assertEquals(Status.PROBLEM, status(good.copy(maps = app(Packages.PATCHED_MAPS, enabled = false)), R.string.check_maps))
    }

    @Test fun `a new installation is not advised where it cannot help`() {
        val adb = good.copy(source = InstallSource("com.android.shell", null))
        val ignored = good.copy(source = InstallSource(GOOGLE, GOOGLE), sourceIgnored = true)
        fun fix(facts: HealthFacts) = checks(facts).single { it.title == R.string.check_source }.fix
        assertEquals(Fix.REINSTALL, fix(adb))
        assertNull(fix(ignored))
        assertEquals(Status.PROBLEM, status(ignored, R.string.check_source))
    }

    private val chrome = LinkTarget.App("com.android.chrome", "Chrome", browser = true)
    private val services = LinkTarget.App("com.google.android.gms", "Google Play services")
    private fun check(facts: HealthFacts, title: Int) = checks(facts).single { it.title == title }

    @Test fun `www google com held by others is not said to be fixable by hand`() {
        val google = LinkTarget.App("com.google.android.googlequicksearchbox", "Google")
        val calendar = LinkTarget.App("com.google.android.calendar", "Calendar")
        // Whoever opens it now: Android refuses the choice either way.
        for (target in listOf(chrome, google, LinkTarget.Asks)) {
            val found = check(good.copy(mapsLink = target, mapsLinkHolders = listOf(calendar, google)), R.string.check_link_maps)
            assertEquals(Message(R.string.check_link_held, "Calendar / Google"), found.detail)
            assertNull(found.fix)
            assertTrue(found.linkOwners.isEmpty())
            assertEquals(LINK_COMMAND, found.command)
        }
    }

    @Test fun `the short link has a way without a computer`() {
        val found = check(good.copy(shortLink = services, shortLinkHolders = listOf(services)), R.string.check_link_short)
        assertEquals(Message(R.string.check_link_held_short, services.label), found.detail)
        assertEquals(listOf(services), found.linkOwners)
        assertEquals(Fix.LINKS, found.fix)
        assertEquals(LINK_COMMAND, found.command)
    }

    @Test fun `a link nobody holds can be set by hand`() {
        for (title in listOf(R.string.check_link_short, R.string.check_link_maps)) {
            val found = check(good.copy(shortLink = chrome, mapsLink = chrome), title)
            assertEquals(Message(R.string.check_link_free, "Chrome"), found.detail)
            assertEquals(Fix.LINKS, found.fix)
            assertTrue(found.linkOwners.isEmpty())
            // In case one holds it that this app cannot see.
            assertEquals(LINK_COMMAND, found.command)
        }
    }

    @Test fun `a link the patched Maps opens needs nothing though others hold it`() {
        val found = check(good.copy(mapsLinkHolders = listOf(services)), R.string.check_link_maps)
        assertEquals(Status.OK, found.status)
        assertNull(found.command)
        assertNull(found.fix)
    }

    @Test fun `the command is this and nothing else`() {
        val command = "pm set-app-links --package org.ungoogled.android.apps.maps.microg STATE_APPROVED www.google.com google.com goo.gl maps.app.goo.gl"
        assertEquals(command.split(" "), LINK_ARGUMENTS)
        assertEquals("adb shell $command", LINK_COMMAND)
    }

    @Test fun `what came of it is read from the phone`() {
        assertEquals(LinksNow.ALL, LinksNow.of(setOf("www.google.com", "google.com", "goo.gl", "maps.app.goo.gl", "maps.google.com")))
        assertEquals(LinksNow.NOT_SHORT, LinksNow.of(setOf("www.google.com", "google.com", "goo.gl")))
        assertEquals(LinksNow.NONE, LinksNow.of(setOf("maps.app.goo.gl")))
        assertEquals(LinksNow.NONE, LinksNow.of(emptySet()))
    }

    @Test fun `verified hosts with a wildcard`() {
        assertTrue(holds(listOf("*.app.goo.gl"), "maps.app.goo.gl"))
        assertTrue(holds(listOf("www.google.com"), "www.google.com"))
        assertFalse(holds(listOf("*.app.goo.gl", "app.goo.gl"), "goo.gl"))
        assertFalse(holds(listOf("google.com"), "www.google.com"))
        assertFalse(holds(emptyList(), "www.google.com"))
    }

    @Test fun `each state of MicroG`() {
        fun microg(found: Microg) = status(good.copy(microg = found), R.string.check_microg)
        val app = app(MICROG.packageName)
        assertEquals(Status.OK, microg(Microg.Older(app)))
        assertEquals(Status.WARNING, microg(Microg.Both(app, app)))
        assertEquals(Status.WARNING, microg(Microg.Outdated(app)))
        assertEquals(Status.WARNING, microg(Microg.Foreign(app)))
        assertEquals(Status.PROBLEM, microg(Microg.Disabled(app)))
        assertEquals(Status.PROBLEM, microg(Microg.Missing))
    }

    @Test fun `the factory placeholder is not Android Auto`() {
        assertEquals(Status.PROBLEM, status(good.copy(androidAuto = null), R.string.check_android_auto))
        assertEquals(Status.PROBLEM, status(good.copy(androidAuto = app(Packages.ANDROID_AUTO, "1.2.562600-stub")), R.string.check_android_auto))
    }
}

class MicrogTest {
    private val official = AppRecord(MICROG.packageName, MICROG.versionName, MICROG.versionCode, setOf(MICROG.signer))
    private val seven = AppRecord(MICROG_7, "7.3.0", 1, setOf("anybody"))

    @Test fun `the official one is judged by its version code`() {
        assertEquals(Microg.Current(official), microgOf(null, official))
        val newer = official.copy(versionCode = MICROG.versionCode + 1)
        assertEquals(Microg.Current(newer), microgOf(null, newer))
        val older = official.copy(versionCode = MICROG.versionCode - 1)
        assertEquals(Microg.Outdated(older), microgOf(null, older))
        assertTrue(microgOf(null, older).installable && microgOf(null, older).needed)
    }

    @Test fun `another signer is never updated, whatever its version`() {
        for (code in listOf(1, MICROG.versionCode, MICROG.versionCode + 1)) {
            val foreign = official.copy(versionCode = code, signers = setOf("other"))
            for (beside in listOf(null, seven)) {
                assertEquals(Microg.Foreign(foreign), microgOf(beside, foreign))
                assertFalse(microgOf(beside, foreign).installable)
            }
        }
    }

    @Test fun `the older package goes on working, and the official one can come beside it`() {
        assertEquals(Microg.Older(seven), microgOf(seven, null))
        assertTrue(microgOf(seven, null).installable)
        assertFalse(microgOf(seven, null).needed)
        assertEquals(Microg.Both(official, seven), microgOf(seven, official))
        assertFalse(microgOf(seven, official).installable)
    }

    @Test fun `a disabled one does not hide the other`() {
        val off = official.copy(enabled = false)
        assertEquals(Microg.Current(official), microgOf(seven.copy(enabled = false), official))
        assertEquals(Microg.Older(seven), microgOf(seven, off))
        assertEquals(Microg.Disabled(off), microgOf(null, off))
        assertEquals(Microg.Disabled(seven.copy(enabled = false)), microgOf(seven.copy(enabled = false), null))
        assertTrue(microgOf(null, null).installable && microgOf(null, null).needed)
    }
}
