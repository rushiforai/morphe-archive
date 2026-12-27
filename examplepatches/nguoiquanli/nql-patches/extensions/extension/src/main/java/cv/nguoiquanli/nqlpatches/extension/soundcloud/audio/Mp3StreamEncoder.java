package cv.nguoiquanli.nqlpatches.extension.soundcloud.audio;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Method;

/**
 * Pure-Java MP3 encoder wrapper around de.sciss:jump3r:1.0.5 (LAME port).
 * Uses Main.run(String[]) via reflection so it has zero javax.sound.sampled dependency on Android.
 */
final class Mp3StreamEncoder {

    private static final String[] MAIN_CANDIDATES = {
            "de.sciss.jump3r.mp3.Main",
            "de.sciss.jump3r.Main",
            "mp3.Main"
    };

    private Mp3StreamEncoder() {
    }

    static void encodeWavToMp3(File wavInput, File mp3Output, int bitrateKbps, int channels) throws IOException {
        Throwable lastErr = null;
        String mode = channels == 1 ? "m" : "j";
        String[] args = {
                "--cbr",
                "-b", String.valueOf(bitrateKbps),
                "-q", "2",
                "-m", mode,
                "--nohist",
                wavInput.getAbsolutePath(),
                mp3Output.getAbsolutePath()
        };

        for (String clsName : MAIN_CANDIDATES) {
            Class<?> cls;
            try {
                cls = Class.forName(clsName);
            } catch (ClassNotFoundException ignored) {
                continue;
            }
            try {
                Object instance = cls.getDeclaredConstructor().newInstance();
                Method runMethod = cls.getMethod("run", String[].class);
                runMethod.invoke(instance, (Object) args);
                if (mp3Output.isFile() && mp3Output.length() > 0L) {
                    return;
                }
            } catch (Throwable t) {
                lastErr = t;
                // jump3r occasionally throws on stream close after flushing the entire MP3 file.
                if (mp3Output.isFile() && mp3Output.length() > 1024L) {
                    return;
                }
            }
        }
        throw new IOException("MP3 encoder (jump3r) failed"
                + (lastErr != null ? ": " + lastErr.getMessage() : ""));
    }
}
