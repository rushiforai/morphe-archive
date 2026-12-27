package app.twoeno.extension.spotify;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.os.Looper;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowApplication;

import java.lang.reflect.Field;

/**
 * Tests the sender check of the exported Spotify broadcast receiver.
 * <p>
 * On API 33+ the receiver is registered as {@code RECEIVER_EXPORTED}, so any app can
 * send the Spotify broadcast actions. Everything that does not come from
 * {@code com.spotify.music} must be ignored; on older API levels the receiver is
 * not exported and the previous behavior is kept.
 */
@RunWith(RobolectricTestRunner.class)
public class MuteAudioAdsPatchBroadcastTest {

    @Before
    public void resetPatchInstance() throws Exception {
        setInstance(null);
    }

    @Test
    @Config(sdk = 33)
    public void spoofedMetadataChanged_isIgnored() throws Exception {
        MuteAudioAdsPatch patch = initialize();
        dispatch(
                new Intent("com.spotify.music.metadatachanged")
                        .putExtra("id", "spotify:ad")
                        .setPackage("com.evil.app"),
                patch
        );

        assertFalse(readBoolean(patch, "isAdPlaying"));
        assertFalse(readBoolean(patch, "isMuted"));
    }

    @Test
    @Config(sdk = 33)
    public void spoofedPlaybackStateChanged_isIgnored() throws Exception {
        MuteAudioAdsPatch patch = initialize();
        writeBoolean(patch, "isMuted", true);
        dispatch(
                new Intent("com.spotify.music.playbackstatechanged")
                        .putExtra("playing", false)
                        .setPackage("com.evil.app"),
                patch
        );

        assertTrue(readBoolean(patch, "isMuted"));
    }

    @Test
    @Config(sdk = 33)
    public void spotifyMetadataChanged_mutes() throws Exception {
        MuteAudioAdsPatch patch = initialize();
        dispatch(
                new Intent("com.spotify.music.metadatachanged")
                        .putExtra("id", "spotify:ad")
                        .setPackage("com.spotify.music"),
                patch
        );

        assertTrue(readBoolean(patch, "isAdPlaying"));
        assertTrue(readBoolean(patch, "isMuted"));
    }

    @Test
    @Config(sdk = 33)
    public void spotifyPlaybackStateChanged_unmutes() throws Exception {
        MuteAudioAdsPatch patch = initialize();
        writeBoolean(patch, "isMuted", true);
        dispatch(
                new Intent("com.spotify.music.playbackstatechanged")
                        .putExtra("playing", false)
                        .setPackage("com.spotify.music"),
                patch
        );

        assertFalse(readBoolean(patch, "isMuted"));
    }

    @Test
    @Config(sdk = 28)
    public void belowApi33_broadcastWithoutSender_isStillProcessed() throws Exception {
        MuteAudioAdsPatch patch = initialize();
        dispatch(
                new Intent("com.spotify.music.metadatachanged")
                        .putExtra("id", "spotify:ad"),
                patch
        );

        assertTrue(readBoolean(patch, "isAdPlaying"));
    }

    @Test
    @Config(sdk = 33)
    public void noSender_broadcastOnApi33_isIgnored() throws Exception {
        MuteAudioAdsPatch patch = initialize();
        dispatch(
                new Intent("com.spotify.music.metadatachanged")
                        .putExtra("id", "spotify:ad"),
                patch
        );

        assertFalse(readBoolean(patch, "isAdPlaying"));
        assertFalse(readBoolean(patch, "isMuted"));
    }

    @Test
    @Config(sdk = 33)
    public void registrationFlags_api33_exported() throws Exception {
        initialize();

        assertTrue(
                "receiver must be registered as RECEIVER_EXPORTED on API 33+",
                (receiverFlags() & Context.RECEIVER_EXPORTED) != 0
        );
    }

    @Test
    @Config(sdk = 28)
    public void registrationFlags_api28_notExported() throws Exception {
        initialize();

        assertFalse(
                "receiver must not be exported on API levels below 33",
                (receiverFlags() & Context.RECEIVER_EXPORTED) != 0
        );
    }

    private static MuteAudioAdsPatch initialize() throws Exception {
        MuteAudioAdsPatch.initialize(RuntimeEnvironment.getApplication());
        Field instanceField = MuteAudioAdsPatch.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        return (MuteAudioAdsPatch) instanceField.get(null);
    }

    private static void dispatch(Intent intent, MuteAudioAdsPatch patch) {
        for (ShadowApplication.Wrapper wrapper
                : Shadows.shadowOf(RuntimeEnvironment.getApplication()).getRegisteredReceivers()) {
            if (wrapper.intentFilter.hasAction("com.spotify.music.metadatachanged")) {
                wrapper.broadcastReceiver.onReceive(RuntimeEnvironment.getApplication(), intent);
                Shadows.shadowOf(Looper.getMainLooper()).idle();
                return;
            }
        }
        throw new AssertionError("MuteAudioAdsPatch broadcast receiver was not registered");
    }

    private static int receiverFlags() {
        for (ShadowApplication.Wrapper wrapper
                : Shadows.shadowOf(RuntimeEnvironment.getApplication()).getRegisteredReceivers()) {
            if (wrapper.intentFilter.hasAction("com.spotify.music.metadatachanged")) {
                return wrapper.flags;
            }
        }
        throw new AssertionError("MuteAudioAdsPatch broadcast receiver was not registered");
    }

    private static void setInstance(Object value) throws Exception {
        Field instanceField = MuteAudioAdsPatch.class.getDeclaredField("instance");
        instanceField.setAccessible(true);
        instanceField.set(null, value);
    }

    private static boolean readBoolean(Object target, String fieldName) throws Exception {
        Field field = MuteAudioAdsPatch.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        return field.getBoolean(target);
    }

    private static void writeBoolean(Object target, String fieldName, boolean value) throws Exception {
        Field field = MuteAudioAdsPatch.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.setBoolean(target, value);
    }
}
