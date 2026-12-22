/*
 * Copyright (C) 2026 toidicakhia
 *
 * This file is part of morphe-app-patches.
 *
 * morphe-app-patches is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * morphe-app-patches is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with morphe-app-patches.  If not, see <https://www.gnu.org/licenses/>.
 */
package me.toidicakhia.extension.azota;

import android.app.Activity;
import android.app.Application;
import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.webkit.WebView;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AzotaSettingsDialogTest {

    @BeforeEach
    void setUp() {
        AzotaSettings.resetForTest();
        AzotaRuntime.resetForTest();
    }

    @AfterEach
    void tearDown() {
        AzotaSettings.resetForTest();
        AzotaRuntime.resetForTest();
    }

    @Test
    void lightAndDarkPalettesMeetWcagAaContrast() {
        for (boolean dark : new boolean[]{false, true}) {
            AzotaTheme t = AzotaTheme.of(dark);
            assertTrue(AzotaTheme.contrastRatio(t.textPrimary, t.surface) >= 4.5,
                    "dark=" + dark + " textPrimary/surface");
            assertTrue(AzotaTheme.contrastRatio(t.textPrimary, t.surfaceCard) >= 4.5,
                    "dark=" + dark + " textPrimary/surfaceCard");
            assertTrue(AzotaTheme.contrastRatio(t.textSecondary, t.surface) >= 4.5,
                    "dark=" + dark + " textSecondary/surface");
            assertTrue(AzotaTheme.contrastRatio(t.textSecondary, t.surfaceCard) >= 4.5,
                    "dark=" + dark + " textSecondary/surfaceCard");
            assertTrue(AzotaTheme.contrastRatio(t.accent, t.surface) >= 4.5,
                    "dark=" + dark + " accent/surface");
            assertTrue(AzotaTheme.contrastRatio(t.accent, t.surfaceCard) >= 4.5,
                    "dark=" + dark + " accent/surfaceCard");
            assertTrue(AzotaTheme.contrastRatio(t.accentOnFill, t.accentFill) >= 4.5,
                    "dark=" + dark + " accentOnFill/accentFill");
            assertTrue(AzotaTheme.contrastRatio(t.accentTintText, t.accentTint) >= 4.5,
                    "dark=" + dark + " accentTintText/accentTint");
            assertTrue(AzotaTheme.contrastRatio(t.success, t.surfaceCard) >= 4.5,
                    "dark=" + dark + " success/surfaceCard");
            assertTrue(AzotaTheme.contrastRatio(t.warning, t.surfaceCard) >= 4.5,
                    "dark=" + dark + " warning/surfaceCard");
            assertTrue(AzotaTheme.contrastRatio(t.danger, t.surfaceCard) >= 4.5,
                    "dark=" + dark + " danger/surfaceCard");
            assertTrue(AzotaTheme.contrastRatio(0xFFFFFFFF, t.dangerFill) >= 4.5,
                    "dark=" + dark + " white/dangerFill");
            assertTrue(AzotaTheme.contrastRatio(t.success, t.successTint) >= 4.5,
                    "dark=" + dark + " success/successTint");
            assertTrue(AzotaTheme.contrastRatio(t.warning, t.warningTint) >= 4.5,
                    "dark=" + dark + " warning/warningTint");
            assertTrue(AzotaTheme.contrastRatio(t.danger, t.dangerTint) >= 4.5,
                    "dark=" + dark + " danger/dangerTint");
            assertTrue(AzotaTheme.contrastRatio(t.switchOffTrack, t.surfaceCard) >= 3.0,
                    "dark=" + dark + " switchOffTrack/surfaceCard (WCAG 1.4.11)");
            assertTrue(AzotaTheme.contrastRatio(t.switchThumb, t.switchOffTrack) >= 3.0,
                    "dark=" + dark + " switchThumb/switchOffTrack (WCAG 1.4.11)");
        }
        assertEquals(21.0, AzotaTheme.contrastRatio(0xFFFFFFFF, 0xFF000000), 0.01);
        assertEquals(1.0, AzotaTheme.contrastRatio(0xFF2262AE, 0xFF2262AE), 0.001);
    }

    @Test
    void allAzotaClassesHaveZeroStrongStaticActivityWebViewPluginOrDialogFields() {
        Class<?>[] classes = {
                AzotaSettings.class, AzotaRuntime.class, AzotaScreenshotController.class,
                AzotaStrings.class, AzotaWebViewBridge.class, AzotaTheme.class,
                AzotaToggleView.class, AzotaSettingsDialog.class
        };
        for (Class<?> cls : classes) {
            for (Field f : cls.getDeclaredFields()) {
                if (!Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                Class<?> type = f.getType();
                assertFalse(Activity.class.isAssignableFrom(type), cls + "." + f.getName());
                assertFalse(Dialog.class.isAssignableFrom(type), cls + "." + f.getName());
                assertFalse(WebView.class.isAssignableFrom(type), cls + "." + f.getName());
                assertFalse(View.class.isAssignableFrom(type), cls + "." + f.getName());
                if (cls == AzotaScreenshotController.class) {
                    assertTrue(
                            type.isPrimitive() || type == String.class || type == WeakReference.class,
                            "Unexpected strong static ref in AzotaScreenshotController: " + f.getName()
                    );
                }
            }
        }
    }

    @Test
    void azotaSourcesImportNoLocketAndroidXMaterialOrWebViewPlugin() throws Exception {
        Path dir = Path.of("src/main/java/me/toidicakhia/extension/azota");
        try (Stream<Path> files = Files.list(dir)) {
            List<Path> javaFiles = files.filter(p -> p.toString().endsWith(".java")).toList();
            assertFalse(javaFiles.isEmpty());
            for (Path file : javaFiles) {
                String src = Files.readString(file);
                assertFalse(src.contains("import me.toidicakhia.extension.locket."), file.toString());
                assertFalse(src.contains("import androidx."), file.toString());
                assertFalse(src.contains("import com.google.android.material."), file.toString());
                assertFalse(src.contains("import com.pichillilorenzo."), file.toString());
            }
        }
    }

    @Test
    void onActivityDestroyedAutoDismissesTrackedDialog() throws Exception {
        StubApplication app = allocate(StubApplication.class);
        Activity activityA = allocate(Activity.class);
        Activity activityB = allocate(Activity.class);
        TrackingDialog dialogA = allocate(TrackingDialog.class);
        TrackingDialog dialogB = allocate(TrackingDialog.class);
        dialogA.showing = true;
        dialogB.showing = true;

        AzotaRuntime.init(app);
        assertNotNull(app.lastCallbacks);
        AzotaRuntime.registerActiveDialog(activityA, dialogA);
        AzotaRuntime.registerActiveDialog(activityB, dialogB);

        app.lastCallbacks.onActivityDestroyed(activityA);
        assertEquals(1, dialogA.dismissCount);
        assertEquals(0, dialogB.dismissCount);

        app.lastCallbacks.onActivityDestroyed(activityA);
        assertEquals(1, dialogA.dismissCount);
    }

    @Test
    void enableMessageAddsOptionHintOnlyWhenNoOptionsAreSelected() {
        assertEnableMessage("en", "Use these patches only with permission.",
                "Choose at least one option below for this patch to take effect.");
        assertEnableMessage("vi", "Chỉ sử dụng các bản vá này khi được phép.",
                "Chọn ít nhất một tùy chọn bên dưới để bản vá này có hiệu lực.");
    }

    private static void assertEnableMessage(String language, String warning, String optionHint) {
        AzotaStrings strings = AzotaStrings.forLanguage(language);
        String withSelection = strings.enableMessage(true);
        assertTrue(withSelection.startsWith(warning));
        assertFalse(withSelection.contains(optionHint));
        assertEquals(withSelection + "\n\n" + optionHint, strings.enableMessage(false));
    }

    @Test
    void reloadBannerVisibilityTracksEffectiveWebAntiWatcherDelta() {
        assertFalse(AzotaSettingsDialog.shouldShowReloadBanner(true, true));
        assertFalse(AzotaSettingsDialog.shouldShowReloadBanner(false, false));
        assertTrue(AzotaSettingsDialog.shouldShowReloadBanner(true, false));
        assertTrue(AzotaSettingsDialog.shouldShowReloadBanner(false, true));
    }

    @Test
    void badgeVisibilityHidesEmptyTextAndShowsCount() {
        assertFalse(AzotaSettingsDialog.shouldShowHeaderBadge(null));
        assertFalse(AzotaSettingsDialog.shouldShowHeaderBadge(""));
        assertTrue(AzotaSettingsDialog.shouldShowHeaderBadge("2/2"));
        assertTrue(AzotaSettingsDialog.shouldShowHeaderBadge("0/1"));
    }

    static class StubApplication extends Application {
        ActivityLifecycleCallbacks lastCallbacks;

        @Override
        public Context getApplicationContext() {
            return this;
        }

        @Override
        public void registerActivityLifecycleCallbacks(ActivityLifecycleCallbacks callback) {
            this.lastCallbacks = callback;
        }
    }

    static class TrackingDialog extends Dialog {
        boolean showing;
        int dismissCount;

        TrackingDialog(Context context) {
            super(context);
        }

        @Override
        public boolean isShowing() {
            return showing;
        }

        @Override
        public void dismiss() {
            dismissCount++;
            showing = false;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> T allocate(Class<T> type) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Method allocate = unsafeClass.getMethod("allocateInstance", Class.class);
        return (T) allocate.invoke(unsafe, type);
    }
}
