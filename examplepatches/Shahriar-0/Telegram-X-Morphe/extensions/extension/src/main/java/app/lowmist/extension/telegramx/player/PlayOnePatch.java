package app.lowmist.extension.telegramx.player;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import app.lowmist.extension.telegramx.settings.Settings;

@SuppressWarnings("unused")
public final class PlayOnePatch {

    private static final int NOTHING_IS_PLAYING = -1;

    private PlayOnePatch() {
    }

    /**
     * Injection point. Called when the app is about to play the next message of the list.
     *
     * @param index    Of the current message in the list.
     * @param isByUser If the user pressed a button for it, and the current message did not just end.
     * @return The index to go on from. Without one the player stops, as it does at the end of the list.
     */
    public static int getCurrentIndex(int index, boolean isByUser, @Nullable TdApi.Message message) {
        if (isByUser || message == null || !Settings.PLAY_ONE_VOICE_MESSAGE.get()) return index;

        boolean isRecording = message.content instanceof TdApi.MessageVoiceNote
                || message.content instanceof TdApi.MessageVideoNote;
        return isRecording ? NOTHING_IS_PLAYING : index;
    }
}
