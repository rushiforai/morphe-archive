package hooman.morphe.extension.swiftkey.gigaam;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class GigaAmVoiceMicMatchTest {

    @Test
    public void rejectsMicrosoftToolbarChevronAndOtherNonMicSubstrings() {
        assertFalse(GigaAmVoiceHook.isVoiceMicDescription("Закрыть панель инструментов Microsoft SwiftKey"));
        assertFalse(GigaAmVoiceHook.isVoiceMicDescription("Открыть панель инструментов Microsoft SwiftKey"));
        assertFalse(GigaAmVoiceHook.isVoiceMicDescription("Open Microsoft SwiftKey Toolbar"));
        assertFalse(GigaAmVoiceHook.isVoiceMicDescription("Close Microsoft SwiftKey Toolbar"));
        assertFalse(GigaAmVoiceHook.isVoiceMicDescription("Microsoft Copilot"));
        assertFalse(GigaAmVoiceHook.isVoiceMicDescription("Microsoft Translator"));
        assertFalse(GigaAmVoiceHook.isVoiceMicDescription("Dynamic stickers"));
        assertFalse(GigaAmVoiceHook.isVoiceMicDescription(""));
        assertFalse(GigaAmVoiceHook.isVoiceMicDescription(null));
    }

    @Test
    public void matchesRealVoiceAndMicrophoneDescriptions() {
        assertTrue(GigaAmVoiceHook.isVoiceMicDescription("Голосовой ввод"));
        assertTrue(GigaAmVoiceHook.isVoiceMicDescription("Голосове введення"));
        assertTrue(GigaAmVoiceHook.isVoiceMicDescription("Микрофон"));
        assertTrue(GigaAmVoiceHook.isVoiceMicDescription("Voice typing"));
        assertTrue(GigaAmVoiceHook.isVoiceMicDescription("Microphone"));
        assertTrue(GigaAmVoiceHook.isVoiceMicDescription("Mic"));
        assertTrue(GigaAmVoiceHook.isVoiceMicDescription("Tap mic to speak"));
        assertTrue(GigaAmVoiceHook.isVoiceMicDescription("mic_button"));
        assertTrue(GigaAmVoiceHook.isVoiceMicDescription("Dictado por voz"));
    }
}
