package org.local.x2;

import android.app.Application;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioGroup;
import android.widget.Switch;
import java.io.InputStream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.Implementation;
import org.robolectric.annotation.Implements;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {26, 36}, shadows = FeaturePolicyTest.Selected.class,
        instrumentedPackages = "org.local.x2")
public class FeaturePolicyTest {
    @Implements(AppliedFeatures.class)
    public static class Selected {
        static int mask;
        @Implementation public static boolean updates() { return (mask & 1) != 0; }
        @Implementation public static boolean catalogues() { return (mask & 2) != 0; }
        @Implementation public static boolean lighting() { return (mask & 4) != 0; }
        @Implementation public static boolean backup() { return (mask & 8) != 0; }
    }

    private Application app;
    private SharedPreferences store;

    @Before public void setUp() {
        app = RuntimeEnvironment.getApplication();
        store = app.getSharedPreferences("org.local.x2.preferences", 0);
        store.edit().clear().commit();
        Selected.mask = 15;
    }

    @Test public void defaultsAndIndependentControls() {
        FeaturePolicy.init(app);
        assertEquals(9, store.getAll().size());
        assertEquals(1, store.getInt("schema_version", 0));
        for (String key : new String[]{"ir", "bt", "app", "firmware", "backup"})
            assertTrue(key, FeaturePolicy.enabled(key));
        for (String key : new String[]{"hue", "govee", "lifx", "telemetry", "support", null})
            assertFalse(key, FeaturePolicy.enabled(key));
        for (int bits = 0; bits < 4; bits++) {
            FeaturePolicy.set(FeaturePolicy.Feature.IR, (bits & 1) != 0);
            FeaturePolicy.set(FeaturePolicy.Feature.BT, (bits & 2) != 0);
            FeaturePolicy.init(app);
            assertEquals((bits & 1) != 0, FeaturePolicy.enabled("ir"));
            assertEquals((bits & 2) != 0, FeaturePolicy.enabled("bt"));
        }
        store.edit().putInt("schema_version", 0).putString("ir", "false").putInt("hue", 1)
                .remove("backup").putBoolean("telemetry", true).commit();
        FeaturePolicy.init(app);
        assertTrue(FeaturePolicy.enabled("ir"));
        assertFalse(FeaturePolicy.enabled("hue"));
        assertTrue(FeaturePolicy.enabled("backup"));
        assertFalse(FeaturePolicy.enabled("telemetry"));
        assertEquals(1, store.getInt("schema_version", 0));
    }

    @Test public void upgradeOmitResetAndReinstall() throws Exception {
        try (InputStream input = getClass().getResourceAsStream("/org.local.x2.preferences.xml")) {
            NodeList values = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                    .parse(input).getElementsByTagName("boolean");
            for (int i = 0; i < values.getLength(); i++) {
                Element entry = (Element) values.item(i);
                store.edit().putBoolean(entry.getAttribute("name"),
                        Boolean.parseBoolean(entry.getAttribute("value"))).commit();
            }
        }
        store.edit().putString("other", "keep").commit();
        FeaturePolicy.init(app);
        assertFalse(FeaturePolicy.enabled("ir"));
        assertTrue(FeaturePolicy.enabled("hue"));
        assertFalse(FeaturePolicy.enabled("firmware"));
        Selected.mask = 1;
        FeaturePolicy.init(app);
        assertFalse(FeaturePolicy.enabled("hue"));
        FeaturePolicy.reset();
        assertTrue(FeaturePolicy.enabled("firmware"));
        Selected.mask = 15;
        FeaturePolicy.init(app);
        assertTrue(FeaturePolicy.enabled("hue"));
        assertFalse(FeaturePolicy.enabled("ir"));
        assertFalse(FeaturePolicy.enabled("backup"));
        assertEquals("keep", store.getString("other", null));
    }

    @Test public void renderOnlySelectedGroups() {
        for (int mask = 1; mask <= 15; mask++) {
            Selected.mask = mask;
            try (var screen = Robolectric.buildActivity(PreferencesActivity.class).setup()) {
                View root = screen.get().findViewById(android.R.id.content);
                assertEquals("Privacy Preferences", screen.get().getTitle());
                assertEquals((mask & 1) == 0 ? 0 : 2, count(root, RadioGroup.class));
                assertEquals(((mask & 2) == 0 ? 0 : 2) + ((mask & 4) == 0 ? 0 : 3)
                        + ((mask & 8) == 0 ? 0 : 1), count(root, Switch.class));
            }
        }
    }

    private static int count(View view, Class<?> type) {
        int n = type.isInstance(view) ? 1 : 0;
        if (view instanceof ViewGroup group)
            for (int i = 0; i < group.getChildCount(); i++) n += count(group.getChildAt(i), type);
        return n;
    }
}
