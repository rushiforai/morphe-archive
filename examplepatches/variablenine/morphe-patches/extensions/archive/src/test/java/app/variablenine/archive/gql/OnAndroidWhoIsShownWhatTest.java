package app.variablenine.archive.gql;

import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

/**
 * Every test of {@link WhoIsShownWhatTest} once more with Android's own JSON code, which
 * is what reads Reddit's and the archive's answers on a phone.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class OnAndroidWhoIsShownWhatTest extends WhoIsShownWhatTest {
}
