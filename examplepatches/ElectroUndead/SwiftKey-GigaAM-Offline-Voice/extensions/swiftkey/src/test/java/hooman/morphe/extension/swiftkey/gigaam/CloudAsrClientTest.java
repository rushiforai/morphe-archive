package hooman.morphe.extension.swiftkey.gigaam;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class CloudAsrClientTest {

    @Test
    public void encodeWavFromPcmBytesProducesValid16kMonoHeader() {
        byte[] pcm = new byte[] { 0x01, 0x02, 0x03, 0x04, 0x05, 0x06 };
        byte[] wav = CloudAsrClient.encodeWav16kMono(pcm);
        assertEquals(44 + 6, wav.length);
        assertEquals('R', wav[0]);
        assertEquals('I', wav[1]);
        assertEquals('F', wav[2]);
        assertEquals('F', wav[3]);
        assertEquals('W', wav[8]);
        assertEquals('A', wav[9]);
        assertEquals('V', wav[10]);
        assertEquals('E', wav[11]);
        assertEquals(16000, readIntLE(wav, 24));
        assertEquals(32000, readIntLE(wav, 28));
        assertEquals(6, readIntLE(wav, 40));
        assertEquals(0x01, wav[44]);
        assertEquals(0x06, wav[49]);
    }

    @Test
    public void encodeWavFromFloatsClampsAndScales() {
        float[] pcm = new float[] { 0.0f, 1.5f, -1.5f };
        byte[] wav = CloudAsrClient.encodeWav16kMono(pcm);
        assertEquals(44 + 6, wav.length);
        assertEquals(0, readShortLE(wav, 44));
        assertEquals(32767, readShortLE(wav, 46));
        assertEquals(-32767, readShortLE(wav, 48));
    }

    @Test
    public void emptyApiKeysThrowImmediately() {
        byte[] pcm = new byte[32];
        assertThrows(IllegalStateException.class, () -> CloudAsrClient.transcribeDeepgram(" ", pcm, "auto"));
        assertThrows(IllegalStateException.class, () -> CloudAsrClient.transcribeGroq("", pcm, "en"));
        assertThrows(IllegalStateException.class, () -> CloudAsrClient.transcribeElevenLabs(null, pcm, "ru"));
    }

    @Test
    public void pingEmptyKeyFailsImmediatelyWithoutNetwork() {
        CloudAsrClient.PingResult res = CloudAsrClient.ping(GigaAmVoiceConfig.ENGINE_GROQ, "   ");
        assertEquals(false, res.ok);
        assertEquals(0, res.httpCode);
    }

    @Test
    public void classifyPingStatusHandlesOkScoped403Invalid401AndRateLimit() {
        CloudAsrClient.PingResult ok = CloudAsrClient.classifyPingStatus(200, 142L, false);
        assertEquals(true, ok.ok);
        assertEquals(200, ok.httpCode);

        CloudAsrClient.PingResult scoped = CloudAsrClient.classifyPingStatus(403, 120L, true);
        assertEquals(true, scoped.ok);

        CloudAsrClient.PingResult forbidden = CloudAsrClient.classifyPingStatus(403, 120L, false);
        assertEquals(false, forbidden.ok);

        CloudAsrClient.PingResult unauth = CloudAsrClient.classifyPingStatus(401, 95L, true);
        assertEquals(false, unauth.ok);

        CloudAsrClient.PingResult rate = CloudAsrClient.classifyPingStatus(429, 210L, false);
        assertEquals(false, rate.ok);
    }

    @Test
    public void parseGroqChatCompletionExtractsTrimmedContent() throws Exception {
        String json = "{\"choices\":[{\"message\":{\"role\":\"assistant\",\"content\":\"<think>reasoning</think>  Привет, мир!  \"}}]}";
        assertEquals("Привет, мир!", CloudAsrClient.parseGroqChatCompletion(json));
        assertEquals("", CloudAsrClient.parseGroqChatCompletion("{\"choices\":[]}"));
        assertThrows(IllegalStateException.class, () -> CloudAsrClient.refineTextWithGroq("", "привет"));
    }

    @Test
    public void pickGroqChatModelSkipsAudioAndGuardAndPicksFastestActive() throws Exception {
        String modelsJson = "{\"data\":["
                + "{\"id\":\"whisper-large-v3-turbo\",\"active\":true},"
                + "{\"id\":\"meta-llama/llama-prompt-guard-2-86m\",\"active\":true},"
                + "{\"id\":\"llama-3.1-8b-instant\",\"active\":false},"
                + "{\"id\":\"openai/gpt-oss-20b\",\"active\":true},"
                + "{\"id\":\"qwen/qwen3-32b\",\"active\":true}"
                + "]}";
        assertEquals("openai/gpt-oss-20b", CloudAsrClient.pickGroqChatModel(modelsJson));

        String fallbackJson = "{\"data\":["
                + "{\"id\":\"canopylabs/orpheus-v1-english\",\"active\":true},"
                + "{\"id\":\"custom-fast-chat-8b\",\"active\":true}"
                + "]}";
        assertEquals("custom-fast-chat-8b", CloudAsrClient.pickGroqChatModel(fallbackJson));
    }

    private static int readIntLE(byte[] b, int off) {
        return (b[off] & 0xFF)
                | ((b[off + 1] & 0xFF) << 8)
                | ((b[off + 2] & 0xFF) << 16)
                | ((b[off + 3] & 0xFF) << 24);
    }

    private static short readShortLE(byte[] b, int off) {
        return (short) ((b[off] & 0xFF) | ((b[off + 1] & 0xFF) << 8));
    }
}
