package app.yydarlinker.aicaptions.appearance;

import static org.junit.Assert.*;
import static org.robolectric.Shadows.shadowOf;

import android.os.Looper;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Queue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 33})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class CaptionFontLoaderTest {
    @Test public void importedFontFallsBackAndReloadsAcrossFileChanges() throws Exception {
        Queue<Runnable> background = new ArrayDeque<>();
        var app = RuntimeEnvironment.getApplication();
        var loader = new CaptionFontLoader(app, background::add);
        Path dir = Files.createDirectories(app.getFilesDir().toPath().resolve("caption_fonts"));
        Path file = dir.resolve("1024_first.ttf");
        Path second = dir.resolve("1024_earlier.ttf");
        int[] changes = {0};
        Runnable changed = () -> changes[0]++;
        for (int i = 0; i <= 3; i++) assertSame(CaptionFontLoader.builtIn(i), loader.resolve(i, 0, changed));

        var base = CaptionFontLoader.builtIn(0);
        assertSame(base, loader.resolve(1024, 0, changed));
        run(background);
        assertEquals(0, changes[0]);
        Files.write(file, new byte[32]);
        loader.resolve(1024, 1000, changed);
        run(background);
        assertEquals(0, changes[0]);
        Files.delete(file);
        try (InputStream font = getClass().getResourceAsStream("/fonts/Arvo-Regular.ttf")) {
            assertNotNull(font);
            Files.copy(font, file);
        }
        loader.resolve(1024, 2000, changed);
        run(background);
        assertEquals(1, changes[0]);
        String identity = loader.resolve(1024, 2001, changed).identity();
        assertTrue(identity.contains("1024_first.ttf"));
        Files.copy(file, second);
        loader.resolve(1024, 3000, changed);
        run(background);
        assertEquals(2, changes[0]);
        assertTrue(loader.resolve(1024, 3001, changed).identity().contains("1024_earlier.ttf"));
        Files.write(dir.resolve("1024_corrupt.ttf"), new byte[32]);
        loader.resolve(1024, 4000, changed);
        run(background);
        assertEquals(3, changes[0]);
        assertSame(base, loader.resolve(1024, 4001, changed));
    }

    private static void run(Queue<Runnable> jobs) {
        jobs.remove().run();
        shadowOf(Looper.getMainLooper()).idle();
    }
}
