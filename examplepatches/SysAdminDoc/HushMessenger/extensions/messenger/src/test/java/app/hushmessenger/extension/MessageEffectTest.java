package app.hushmessenger.extension;

import android.app.Application;
import java.util.Collections;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** Send every message with an effect (#438): the SDK text binder's params pick up the effect chosen in settings. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36)
public class MessageEffectTest {
    /** Mailbox's SendTextMessageOptionalParams, with the two public fields the extension reads, as 591's dex names them. */
    public static final class SendTextMessageOptionalParams {
        public Number powerUpStyle;
        public String threadType;
        public Number senderId;
    }

    private Application app;

    @Before public void reset() {
        app = RuntimeEnvironment.getApplication();
        on(true, "", null);
    }

    @After public void tidy() {
        Settings.preferences.edit().clear().commit();
    }

    /** The switch on or off with [pick] saved (null for none), in [state]: "", "paused", "safe" or "missing". */
    private void on(boolean on, String state, String pick) {
        Settings.initialize(app);
        Settings.preferences.edit().clear().putBoolean(MessageEffect.KEY, on).putString(MessageEffect.PICK, pick)
            .putBoolean("paused", state.equals("paused")).putBoolean("safe_mode", state.equals("safe")).commit();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(app);
        if (state.equals("missing")) Settings.installed = Collections.emptySet();
    }

    private static SendTextMessageOptionalParams params(String chat, Number own) {
        SendTextMessageOptionalParams params = new SendTextMessageOptionalParams();
        params.threadType = chat;
        params.powerUpStyle = own;
        params.senderId = 42L;
        return params;
    }

    private static Number sent(String chat, Number own) {
        SendTextMessageOptionalParams params = params(chat, own);
        MessageEffect.dress(params);
        assertEquals(42L, params.senderId);
        return params.powerUpStyle;
    }

    @Test public void aMessageWithNoEffectGoesWithLoveUntilAnotherIsPicked() {
        assertEquals(1, sent("ONE_TO_ONE", null));
        assertEquals(1, sent("GROUP", 0));
        on(true, "", "4");
        assertEquals(4, sent("OCCAMADILLO_ONE_TO_ONE", null));
        on(true, "", "2");
        assertEquals(2, sent("ADVANCED_CRYPTO_GROUP", null));
        assertTrue(Settings.hookErrors.isEmpty());
    }

    @Test public void anEffectPickedInMessengerKeepsIt() {
        on(true, "", "4");
        assertEquals(3, sent("ONE_TO_ONE", 3));
    }

    @Test public void noneASavedValueFromNowhereAndOtherChatsSendMessengersOwn() {
        on(true, "", MessageEffect.NONE);
        assertNull(sent("ONE_TO_ONE", null));
        on(true, "", "1000");
        assertEquals(1, sent("ONE_TO_ONE", null));
        for (String chat : new String[] {"COMMUNITY_CHANNEL", "BROADCAST_CHANNEL", "AI_BOT", "MARKETPLACE", "INTEROP_ONE_TO_ONE",
                "PENDING_THREAD", "OPTIMISTIC_GROUP_THREAD", null})
            assertNull(String.valueOf(chat), sent(chat, null));
    }

    @Test public void offPauseSafeModeAndAMissingControlSendMessengersOwn() {
        for (String state : new String[] {"off", "paused", "safe", "missing"}) {
            on(!state.equals("off"), state.equals("off") ? "" : state, "4");
            assertNull(state, sent("ONE_TO_ONE", null));
        }
    }

    @Test public void paramsOfAnotherShapeAreLeftAloneAndLogged() {
        MessageEffect.dress(new Object());
        MessageEffect.dress(null);
        assertTrue(Settings.hookErrors.containsKey(MessageEffect.KEY));
    }

    @Test public void everyEffectHasANameAndTheDefaultIsAnEffect() {
        assertEquals(MessageEffect.EFFECTS.length, MessageEffect.NAMES.length);
        assertTrue(java.util.Arrays.asList(MessageEffect.EFFECTS).contains(MessageEffect.STANDARD));
        SettingsText words = new SettingsText(java.util.Locale.US);
        for (String name : MessageEffect.NAMES) assertNotEquals(name, words.get(name));
    }
}
