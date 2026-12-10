package app.variablenine.archive.net;

import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Every test of {@link ProfileTest} once more with Android's own JSON code: see {@link OnAndroidPostsTest}. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class OnAndroidProfileTest extends ProfileTest {
}
