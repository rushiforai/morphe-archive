package app.hushmessenger.extension;

import static org.junit.Assert.*;

import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import java.util.Set;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowToast;

/** #182: how often Auto reply answers a chat, picked right under Edit replies, and carried by a backup. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class AutoReplyWaitTest {
    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        Settings.hookErrors.clear();
        Settings.activeAt.clear();
        CrashGuard.resetForTests();
    }

    @Test public void theWaitsSitUnderEditRepliesAndATapSavesOne() {
        try (var page = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = page.get().getWindow().getDecorView();
            RadioGroup group = root.findViewWithTag("auto_reply_wait_choices");
            assertNotNull(group);
            View edit = root.findViewWithTag("auto_reply_edit");
            assertSame("in the switch's block, under Edit replies", ((View) edit.getParent()).getParent(), group.getParent());
            assertEquals(AutoReply.WAITS.length, group.getChildCount());
            RadioButton standard = root.findViewWithTag(AutoReply.WAIT + "_5");
            assertTrue("five minutes shows until one is picked", standard.isChecked());
            RadioButton every = root.findViewWithTag(AutoReply.WAIT + "_0");
            assertEquals("Every message", every.getText().toString());
            every.performClick();
            assertEquals("0", Settings.preferences.getString(AutoReply.WAIT, null));
            assertTrue(every.isChecked());
            assertFalse(standard.isChecked());
            assertEquals("Auto reply: Every message", ShadowToast.getTextOfLatestToast());
            assertEquals(0, AutoReply.waitMs(Settings.preferences));
            RadioButton hour = root.findViewWithTag(AutoReply.WAIT + "_60");
            assertEquals("Once an hour", hour.getText().toString());
            hour.performClick();
            assertEquals(60L * 60 * 1000, AutoReply.waitMs(Settings.preferences));
        }
    }

    @Test public void aBackupCarriesTheWaitOnlyWithTheSwitchAndDropsOneItDoesntOffer() {
        Settings.preferences.edit().putBoolean(AutoReply.KEY, true).putString(AutoReply.WAIT, "15").commit();
        String backup = ChoiceCodec.encode(Settings.preferences, Set.of(AutoReply.KEY));
        assertEquals("15", ChoiceCodec.parse(backup).get(AutoReply.WAIT));
        assertFalse(ChoiceCodec.encode(Settings.preferences, Set.of("stories")).contains(AutoReply.WAIT));
        ChoiceCodec.Value spec = ChoiceCodec.value(AutoReply.WAIT);
        assertNotNull(spec);
        assertEquals("0", ChoiceCodec.clean(spec, "0"));
        assertNull("a wait this build doesn't offer", ChoiceCodec.clean(spec, "7"));
    }
}
