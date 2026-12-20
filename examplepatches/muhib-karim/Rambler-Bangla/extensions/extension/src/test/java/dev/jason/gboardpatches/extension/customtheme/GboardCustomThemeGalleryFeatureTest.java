package dev.jason.gboardpatches.extension.customtheme;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.TestHost;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) public final class GboardCustomThemeGalleryFeatureTest {
    @Test public void backgroundScreenBuildDefersGalleryUntilUiFactoryAndHiddenClosesIt() throws Exception {
        Context context = RuntimeEnvironment.getApplication(); GboardCustomThemeGalleryFeature feature = new GboardCustomThemeGalleryFeature(context);
        TestHost host = new TestHost(context); ExecutorService executor = Executors.newSingleThreadExecutor(); GboardPatchesSettingsContract.Screen screen;
        try {
            Future<GboardPatchesSettingsContract.Screen> future = executor.submit(() -> feature.buildScreen(host)); screen = future.get();
        } finally { executor.shutdownNow(); }
        assertNull(activeGallery(feature));
        GboardPatchesSettingsContract.CustomViewRow row = (GboardPatchesSettingsContract.CustomViewRow) screen.getRows().get(0);
        View galleryView = row.getViewFactory().create(host); GboardCustomThemeGalleryView gallery = activeGallery(feature);
        ViewGroup grid = (ViewGroup) objectField(gallery, "grid"); grid.addView(new View(context)); assertNotNull(galleryView); assertNotNull(gallery);
        assertSame(gallery.getView(), galleryView); assertEquals(1, grid.getChildCount()); feature.onHidden(host); assertNull(activeGallery(feature));
        assertTrue(booleanField(gallery, "closed")); assertEquals(0, grid.getChildCount());
    }
    private static GboardCustomThemeGalleryView activeGallery(GboardCustomThemeGalleryFeature feature) throws Exception {
        Field field = GboardCustomThemeGalleryFeature.class.getDeclaredField("activeGallery"); field.setAccessible(true);
        return (GboardCustomThemeGalleryView) field.get(feature);
    }
    private static boolean booleanField(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name); field.setAccessible(true); return field.getBoolean(owner);
    }
    private static Object objectField(Object owner, String name) throws Exception {
        Field field = owner.getClass().getDeclaredField(name); field.setAccessible(true); return field.get(owner);
    }
}
