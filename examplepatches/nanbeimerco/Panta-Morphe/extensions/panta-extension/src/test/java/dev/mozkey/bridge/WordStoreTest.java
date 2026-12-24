package dev.mozkey.bridge;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class WordStoreTest {
    @Test public void closedOnceTwiceAndBack() throws Exception {
        Context ctx = RuntimeEnvironment.getApplication();
        File f = new File(ctx.getFilesDir(), "mozkey_profile/panta_words.tsv");
        f.getParentFile().mkdirs();
        // An earlier version's: left alone once, closed.
        Files.write(f.toPath(), "W\tかましき\t釜式\t1\nN\t一度\t1\nN\t東科大\t2\n".getBytes(StandardCharsets.UTF_8));
        assertEquals(Collections.singletonList("東科大"), WordStore.hidden(ctx));
        assertEquals(0, WordStore.closed(ctx, "一度"));
        assertFalse(WordStore.offers(ctx, "釜式"));
        assertFalse(WordStore.offers(ctx, "東科大"));
        WordStore.close(ctx, "東科学");
        assertTrue(WordStore.offers(ctx, "東科学"));
        WordStore.close(ctx, "東科学");
        assertFalse(WordStore.offers(ctx, "東科学"));
        assertEquals(Arrays.asList("東科学", "東科大"), WordStore.hidden(ctx));
        assertEquals("W\tかましき\t釜式\t1\nX\t東科大\t2\nX\t東科学\t2\n",
            new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
        assertTrue(WordStore.offerAgain(ctx, "東科大"));
        assertTrue(WordStore.offers(ctx, "東科大"));
        assertEquals(0, WordStore.closed(ctx, "東科大"));
        assertEquals(1, WordStore.list(ctx).size());
    }
}
