package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.util.Map;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class ManagerSettingsTest {
    private static final String MANAGER = "tw.pamogug.manager";
    private final Context context = RuntimeEnvironment.getApplication();

    public static class Provider extends ContentProvider {
        static String[][] rows;

        @Override public boolean onCreate() { return true; }
        @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) {
            if (rows == null) return null;
            MatrixCursor c = new MatrixCursor(new String[] {"key", "value"});
            for (String[] row : rows) c.addRow(row);
            return c;
        }
        @Override public String getType(Uri u) { return null; }
        @Override public Uri insert(Uri u, ContentValues v) { return null; }
        @Override public int delete(Uri u, String s, String[] a) { return 0; }
        @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
    }

    @Before public void setUp() {
        Robolectric.setupContentProvider(Provider.class, "tw.pamogug.manager.settings");
        PackageInfo info = new PackageInfo();
        info.packageName = MANAGER;
        Shadows.shadowOf(context.getPackageManager()).installPackage(info);
        Provider.rows = new String[][] {{"vehicle_class", "large"}, {"speed_cameras", "true"}};
        ManagerSettings.read(context);
    }

    /** Other test classes share this process and expect no manager. */
    @After public void forget() { ManagerSettings.values = null; }

    private Map<String, ?> saved() {
        return context.getSharedPreferences(ManagerSettings.PREFS, Context.MODE_PRIVATE).getAll();
    }

    @Test public void valuesAreRead() {
        assertEquals("large", saved().get("vehicle_class"));
        assertTrue(ManagerSettings.largeMotorcycle(context));
        assertTrue(ManagerSettings.speedCameras(context));
    }

    @Test public void anUnansweredReadKeepsThem() {
        Provider.rows = null;
        ManagerSettings.read(context);
        assertEquals("large", saved().get("vehicle_class"));
    }

    /** The alerts must not fall silent, and a vehicle nobody can change must not lead onto roads it may not use. */
    @Test public void withoutTheManagerTheAlertsStayAndTheVehicleDoesNot() {
        Provider.rows = null;
        Shadows.shadowOf(context.getPackageManager()).removePackage(MANAGER);
        ManagerSettings.read(context);
        assertEquals(java.util.Collections.singleton("speed_cameras"), saved().keySet());
        assertTrue(ManagerSettings.speedCameras(context));
        org.junit.Assert.assertFalse(ManagerSettings.largeMotorcycle(context));
    }
}
