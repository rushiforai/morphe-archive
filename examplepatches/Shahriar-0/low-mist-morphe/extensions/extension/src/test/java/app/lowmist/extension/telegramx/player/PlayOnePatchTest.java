package app.lowmist.extension.telegramx.player;

import static org.junit.Assert.assertEquals;

import org.drinkless.tdlib.TdApi;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import app.lowmist.extension.telegramx.TestContext;
import app.lowmist.extension.telegramx.settings.Settings;

public class PlayOnePatchTest {

    private final TdApi.Message message = new TdApi.Message();

    @Before
    public void setUp() {
        TestContext.install();
        Settings.PLAY_ONE_VOICE_MESSAGE.save(true);
    }

    @After
    public void tearDown() {
        Settings.PLAY_ONE_VOICE_MESSAGE.resetToDefault();
    }

    @Test
    public void stopsAfterARecordingButNotAfterMusic() {
        message.content = new TdApi.MessageVoiceNote();
        assertEquals(-1, PlayOnePatch.getCurrentIndex(3, false, message));
        message.content = new TdApi.MessageAudio();
        assertEquals(3, PlayOnePatch.getCurrentIndex(3, false, message));
    }

    @Test
    public void theUserCanStillSkip() {
        message.content = new TdApi.MessageVoiceNote();
        assertEquals(3, PlayOnePatch.getCurrentIndex(3, true, message));
    }
}
