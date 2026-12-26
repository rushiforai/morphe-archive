package app.hushmessenger.patches

import app.hushmessenger.patches.controls.BASE_PROFILE
import app.hushmessenger.patches.controls.QUIET_LOG_PUSH
import app.hushmessenger.patches.controls.SYNTHETIC_PROFILE
import app.hushmessenger.patches.controls.SYNTHETIC_PUSH_REGISTRATION
import app.hushmessenger.patches.controls.activeProfile
import app.hushmessenger.patches.controls.hookId
import app.hushmessenger.patches.controls.messageTextGetterName
import app.hushmessenger.patches.controls.quietPushFixture
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ControlsMemoTest {
    @AfterTest fun reset() {
        activeProfile = SYNTHETIC_PROFILE
        messageTextGetterName = ""
    }

    private fun Map<String, List<com.android.tools.smali.dexlib2.iface.Method>>.ids() = mapValues { it.value.map { m -> m.hookId() } }

    @Test fun aSecondCallPutsBackWhatItsWalkLeft() {
        activeProfile = SYNTHETIC_PROFILE
        val runs = HashMap<Any, ControlsRun>()
        messageTextGetterName = "before the walk"
        val walked = ControlsMemo.controls(runs, "build", quietPushFixture())
        // The walk names the message getters afresh, and this fixture has none.
        assertEquals("", messageTextGetterName)
        messageTextGetterName = "another build's"
        val again = ControlsMemo.controls(runs, "build", quietPushFixture())
        assertEquals("", messageTextGetterName)
        assertEquals(walked.ids(), again.ids())
        assertEquals(listOf(SYNTHETIC_PUSH_REGISTRATION), again.getValue(QUIET_LOG_PUSH).map { it.hookId() })
    }

    @Test fun aVarNoWalkChangesStaysAsTheCallerSetIt() {
        activeProfile = SYNTHETIC_PROFILE
        val runs = HashMap<Any, ControlsRun>()
        ControlsMemo.controls(runs, "build", quietPushFixture())
        activeProfile = BASE_PROFILE
        ControlsMemo.controls(runs, "build", quietPushFixture())
        assertSame(BASE_PROFILE, activeProfile)
    }

    @Test fun whatACallerDoesToItsAnswerStaysOutOfTheNextOne() {
        activeProfile = SYNTHETIC_PROFILE
        val runs = HashMap<Any, ControlsRun>()
        (ControlsMemo.controls(runs, "build", quietPushFixture()).getValue(QUIET_LOG_PUSH) as MutableList).clear()
        (ControlsMemo.controls(runs, "build", quietPushFixture()).getValue(QUIET_LOG_PUSH) as MutableList).clear()
        assertEquals(1, ControlsMemo.controls(runs, "build", quietPushFixture()).getValue(QUIET_LOG_PUSH).size)
    }

    @Test fun everyTopLevelVarOfThePatchIsWatched() {
        val names = patchVars.map { "${it.declaringClass.simpleName}.${it.name}" }
        for (name in listOf("ControlHooksKt.messageTextGetterName", "ControlProfilesKt.activeProfile", "MarkReadButtonKt.markReadRecipe",
            "GmsCoreSupportPatchKt.plannedGmsCore")) assertTrue(name in names, "$name isn't watched: $names")
    }
}
