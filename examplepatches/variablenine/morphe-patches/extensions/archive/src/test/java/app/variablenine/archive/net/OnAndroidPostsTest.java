package app.variablenine.archive.net;

import static org.junit.Assert.assertEquals;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * Every test of {@link PostsTest} once more, inside a simulated Android.
 *
 * <p>What changes is the code that reads and writes JSON. The other tests run with a
 * JSON library from the build, since a plain Java machine has none. On a phone the
 * extension uses Android's own, and the two differ in small ways: Android's writes
 * {@code /} as {@code \/}, keeps the members of an object in the order they were put,
 * reads sloppier text, and turns some numbers into other types. An answer that is right
 * with one and wrong with the other would only show on a phone.</p>
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class OnAndroidPostsTest extends PostsTest {

    /** If this fails, the tests here no longer test what their name says. */
    @Test
    public void theJsonCodeIsAndroidsOwn() throws Exception {
        assertEquals("{\"a\":\"\\/\"}", new JSONObject().put("a", "/").toString());
    }
}
