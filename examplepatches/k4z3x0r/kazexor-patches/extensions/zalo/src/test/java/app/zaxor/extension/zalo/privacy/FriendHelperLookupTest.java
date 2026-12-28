package app.zaxor.extension.zalo.privacy;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import android.database.sqlite.SQLiteOpenHelper;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

/** Zalo renames its database helper per release, and the old names stay taken by other classes. */
@RunWith(RobolectricTestRunner.class)
public class FriendHelperLookupTest {
    public static final class Unrelated {
        public static Unrelated I4() { return null; }
    }

    public abstract static class Helper extends SQLiteOpenHelper {
        Helper() { super(null, null, null, 1); }
        public static Helper H4() { return null; }
    }

    @Test
    public void skipsAReusedNameThatIsNotADatabaseHelper() {
        assertEquals("H4", UnfriendDetector.helperGetter(
            name -> name.equals("wa7") ? Unrelated.class : name.equals("n27") ? Helper.class : null).getName());
        assertNull(UnfriendDetector.helperGetter(name -> Unrelated.class));
    }
}
