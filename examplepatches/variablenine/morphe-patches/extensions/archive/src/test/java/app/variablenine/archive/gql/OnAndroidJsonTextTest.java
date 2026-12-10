package app.variablenine.archive.gql;

import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/** Every test of {@link JsonTextTest} once more with Android's own JSON code. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class OnAndroidJsonTextTest extends JsonTextTest {
}
