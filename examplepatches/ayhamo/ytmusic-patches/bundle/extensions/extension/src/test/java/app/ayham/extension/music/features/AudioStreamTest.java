package app.ayham.extension.music.features;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public class AudioStreamTest {
    @Rule
    public TemporaryFolder tmp = new TemporaryFolder();

    private android.content.Context context() {
        return new android.content.ContextWrapper(null) {
            @Override
            public File getCacheDir() {
                return tmp.getRoot();
            }
        };
    }

    private void save(double loudnessDb, double kbps) {
        AudioStream.Pick p = new AudioStream.Pick(251, "u", "audio/webm", 1);
        p.loudnessDb = loudnessDb;
        p.kbps = kbps;
        AudioStream.saveLoudness(new File(tmp.getRoot(), "automix/dl"), "song", p);
    }

    private String saved() throws Exception {
        return new String(Files.readAllBytes(new File(tmp.getRoot(), "automix/loudness/song").toPath()), StandardCharsets.UTF_8);
    }

    @Test
    public void aSongWithoutALoudnessIsKeptWithItsBitrate() throws Exception {
        save(Double.NaN, 128);
        assertEquals("NaN 128.0", saved());
        // read from the file: there is no player to ask here
        assertEquals(128, AudioStream.kbps(context(), "song"), 0);
        assertEquals(Double.NaN, AudioStream.loudnessDb(context(), "song"), 0);
    }

    @Test
    public void anAnswerWithoutALoudnessKeepsTheKnownOne() throws Exception {
        save(6.5, 128);
        save(Double.NaN, 130);
        assertEquals("6.5 130.0", saved());
        assertEquals(6.5, AudioStream.loudnessDb(context(), "song"), 0);
    }

    private static ProtoWire format(int itag, String mime, String url, long bitrate, long length) {
        ProtoWire f = new ProtoWire().setVarint(1, itag).setString(5, mime).setVarint(6, bitrate);
        if (url != null) f.setString(2, url);
        if (length > 0) f.setVarint(12, length);
        return f;
    }

    private static byte[] response(ProtoWire... formats) {
        ProtoWire streaming = new ProtoWire();
        for (ProtoWire f : formats) streaming.addMessage(3, f);
        return new ProtoWire().setMessage(4, streaming).toBytes();
    }

    @Test
    public void picksTheHighestBitrateAudioWithAUrl() {
        AudioStream.Pick p = AudioStream.best(response(
                format(137, "video/mp4", "v", 4_000_000, 9_000_000),
                format(140, "audio/mp4; codecs=\"mp4a.40.2\"", "a140", 130_000, 3_000_000),
                format(251, "audio/webm; codecs=\"opus\"", "a251", 150_000, 3_200_000),
                format(774, "audio/webm; codecs=\"opus\"", null, 260_000, 6_000_000))); // ciphered: no url
        assertEquals(251, p.itag);
        assertEquals("a251", p.url);
        assertEquals(3_200_000, p.length);
    }

    @Test
    public void anIdDroppedSinceTheRequestIsNotDroppedAgain() {
        assertEquals(false, AudioStream.droppedSince(null, 100));
        assertEquals(false, AudioStream.droppedSince(50L, 100)); // the source has the id that came after
        assertEquals(true, AudioStream.droppedSince(150L, 100));
    }

    @Test
    public void noAudioNoPick() {
        assertNull(AudioStream.best(response(format(137, "video/mp4", "v", 4_000_000, 9_000_000))));
        assertNull(AudioStream.best(response(format(140, "audio/mp4", "a", 130_000, 0)))); // no length
        assertNull(AudioStream.best(new byte[0]));
    }
}
