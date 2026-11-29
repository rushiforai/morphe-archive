package app.hushmessenger.extension;

import android.content.Context;
import app.hushmessenger.extension.MarkReadButtonTest.Button;
import app.hushmessenger.extension.MarkReadButtonTest.DetailsButton;
import app.hushmessenger.extension.MarkReadButtonTest.Inner;
import app.hushmessenger.extension.MarkReadButtonTest.Wrapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;
import static org.junit.Assert.*;

/** Hide Add friend takes the top bar's Add friend button out of a chat with someone who isn't a friend (#207). */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
@LooperMode(LooperMode.Mode.PAUSED)
public class FriendButtonTest {
    private final Button friend = new Button(FriendButton.TAG);
    private final Button audio = new Button("audio_call_button");
    private final Button details = new DetailsButton();

    @Before public void reset() {
        Context context = RuntimeEnvironment.getApplication();
        Settings.initialize(context);
        Settings.preferences.edit().clear().commit();
        Settings.activeAt.clear();
        Settings.hookErrors.clear();
        CrashGuard.resetForTests();
        CrashGuard.onProcessStart(context);
    }

    private static void on(String key) {
        Settings.preferences.edit().putBoolean(key, true).commit();
    }

    @Test public void offEveryBarKeepsAddFriend() {
        List<Object> older = new ArrayList<>(Arrays.asList(friend, audio, details, null));
        MarkReadButton.add(older, new Object());
        assertEquals(Arrays.asList(friend, audio, details, null), older);
        List<Object> newer = Collections.unmodifiableList(Arrays.asList(friend, audio, details));
        assertSame(newer, MarkReadButton.addTo(newer, new Object(), new Object(), new Object()));
        assertNull(Settings.activeAt.get(FriendButton.KEY));
    }

    @Test public void theOlderBarsAddFriendLeavesAnEmptyPlaceItSkips() {
        on(FriendButton.KEY);
        List<Object> older = new ArrayList<>(Arrays.asList(friend, audio, details, null));
        MarkReadButton.add(older, new Object());
        assertEquals(Arrays.asList(null, audio, details, null), older);
        assertTrue(Settings.lastActive(FriendButton.KEY) > 0);
    }

    @Test public void theNewerBarGetsACopyAndItsOwnListStaysAsItWas() {
        on(FriendButton.KEY);
        List<Object> newer = Collections.unmodifiableList(Arrays.asList(friend, audio, details));
        assertEquals(Arrays.asList(audio, details), MarkReadButton.addTo(newer, new Object(), new Object(), new Object()));
        assertEquals(Arrays.asList(friend, audio, details), newer);
    }

    @Test public void aChatWithAFriendHasNoButtonToTake() {
        on(FriendButton.KEY);
        List<Object> newer = Collections.unmodifiableList(Arrays.asList(audio, details));
        assertSame(newer, FriendButton.without(newer));
        assertSame(newer, MarkReadButton.addTo(newer, new Object(), new Object(), new Object()));
    }

    @Test public void itGoesWithTheCallButtonsWhenBothSwitchesAreOn() {
        on(FriendButton.KEY);
        on(CallButtons.KEY);
        List<Object> newer = Collections.unmodifiableList(Arrays.asList(friend, audio, details));
        assertEquals(Collections.singletonList(details), MarkReadButton.addTo(newer, new Object(), new Object(), new Object()));
        List<Object> older = new ArrayList<>(Arrays.asList(friend, audio, details, null));
        MarkReadButton.add(older, new Object());
        assertEquals(Arrays.asList(null, null, details, null), older);
    }

    @Test public void hideCallButtonsAloneLeavesAddFriend() {
        on(CallButtons.KEY);
        List<Object> newer = Collections.unmodifiableList(Arrays.asList(friend, audio, details));
        assertEquals(Arrays.asList(friend, details), MarkReadButton.addTo(newer, new Object(), new Object(), new Object()));
    }

    @Test public void addFriendWrappedThe586WayGoesToo() throws Exception {
        on(FriendButton.KEY);
        Wrapper wrapped = new Wrapper(new Inner(FriendButton.TAG));
        assertTrue(FriendButton.isAddFriend(wrapped));
        Inner other = new Inner("settings_button");
        assertEquals(Collections.singletonList(other), FriendButton.without(Collections.unmodifiableList(Arrays.asList(wrapped, other))));
    }

    @Test public void buttonsWithOtherTagsStay() {
        on(FriendButton.KEY);
        List<Object> others = Collections.unmodifiableList(Arrays.asList(new Button("friendship_status_button_pending"),
            new Button("ai_voice_audio_button"), new Object(), details));
        assertSame(others, FriendButton.without(others));
    }

    @Test public void aListThatCantChangeLeavesTheBarAsItWasAndTheRowSaysSo() {
        on(FriendButton.KEY);
        List<Object> locked = Collections.unmodifiableList(Arrays.asList(friend, details));
        FriendButton.blank(locked);
        assertEquals(Arrays.asList(friend, details), locked);
        assertNotNull(Settings.hookErrors.get(FriendButton.KEY));
        FriendButton.blank(null);
        assertNull(FriendButton.without(null));
    }
}
