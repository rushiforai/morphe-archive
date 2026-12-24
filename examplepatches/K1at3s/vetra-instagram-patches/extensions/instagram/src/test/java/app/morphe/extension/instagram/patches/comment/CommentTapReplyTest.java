package app.morphe.extension.instagram.patches.comment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.morphe.extension.crimera.sharedPreference.SharedPref;
import app.morphe.extension.instagram.settings.Settings;
import app.morphe.extension.instagram.settings.SettingsStatus;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 35}, manifest = Config.NONE)
public class CommentTapReplyTest {
    private boolean previousStatus;

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        previousStatus = SettingsStatus.commentTapNoReply;
        SettingsStatus.commentTapNoReply = true;
        SharedPref.setBooleanPref(Settings.COMMENT_TAP_NO_REPLY.key, false);
    }

    @After
    public void tearDown() {
        SharedPref.setBooleanPref(Settings.COMMENT_TAP_NO_REPLY.key, false);
        SettingsStatus.commentTapNoReply = previousStatus;
    }

    @Test
    public void defaultsOffSoCommentTapStillReplies() {
        assertFalse(Settings.COMMENT_TAP_NO_REPLY.defaultValue);
        assertEquals(0, CommentTapReply.skipReply());
    }

    @Test
    public void enabledSuppressesReplyOnCommentTap() {
        SharedPref.setBooleanPref(Settings.COMMENT_TAP_NO_REPLY.key, true);
        assertEquals(1, CommentTapReply.skipReply());
    }

    @Test
    public void disabledPatchStatusOrThrowingSupplierFailsOpen() {
        SharedPref.setBooleanPref(Settings.COMMENT_TAP_NO_REPLY.key, true);
        SettingsStatus.commentTapNoReply = false;
        assertEquals(0, CommentTapReply.skipReply());

        assertEquals(0, CommentTapReply.skipReplyWhen(() -> {
            throw new IllegalStateException("prefs unavailable");
        }));
    }
}
