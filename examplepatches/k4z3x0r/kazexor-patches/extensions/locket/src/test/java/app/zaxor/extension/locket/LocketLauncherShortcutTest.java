/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.extension.locket;

import android.app.Activity;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.Bitmap;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowDialog;
import org.robolectric.shadows.ShadowPackageManager;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {32, 35})
public class LocketLauncherShortcutTest {
    @Test @GraphicsMode(GraphicsMode.Mode.NATIVE)
    public void allThirtyFiveOriginalIconsAreDistinct() {
        HashSet<Integer> hashes = new HashSet<>();
        for (int palette = 0; palette < 7; palette++) for (int shape = 0; shape < 5; shape++) {
            Bitmap art = LocketLauncherShortcut.artwork(palette, shape);
            assertEquals(108, art.getWidth());
            assertEquals(108, art.getHeight());
            ByteBuffer bytes = ByteBuffer.allocate(art.getByteCount());
            art.copyPixelsToBuffer(bytes);
            assertTrue(hashes.add(java.util.Arrays.hashCode(bytes.array())));
            art.recycle();
        }
    }

    @Test public void pinAndUpdateUseOneShortcutWithoutChangingLauncherComponents() {
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            Activity activity = controller.get();
            LocketSettings.init(activity);
            LocketSettings.resetAllForTests();
            ShortcutManager manager = activity.getSystemService(ShortcutManager.class);
            Shadows.shadowOf(manager).setIsRequestPinShortcutSupported(true);
            PackageManager pm = activity.getPackageManager();
            ShadowPackageManager shadow = Shadows.shadowOf(pm);
            ComponentName main = new ComponentName(activity, "app.test.Main");
            ComponentName alias = new ComponentName(activity, "app.test.EnabledAlias");
            ActivityInfo mainInfo = shadow.addActivityIfNotPresent(main);
            mainInfo.enabled = true;
            mainInfo.exported = true;
            shadow.addOrUpdateActivity(mainInfo);
            ActivityInfo aliasInfo = shadow.addActivityIfNotPresent(alias);
            aliasInfo.enabled = true;
            aliasInfo.exported = true;
            aliasInfo.targetActivity = main.getClassName();
            shadow.addOrUpdateActivity(aliasInfo);
            IntentFilter launcher = new IntentFilter(Intent.ACTION_MAIN);
            launcher.addCategory(Intent.CATEGORY_LAUNCHER);
            shadow.addIntentFilterForActivity(alias, launcher);
            int initialAlias = pm.getComponentEnabledSetting(alias);
            int initialMain = pm.getComponentEnabledSetting(main);
            assertFalse(LocketLauncherShortcut.available(activity));
            LocketSettings.markApplied(LocketPatchFeature.AURORA_HUB.id);
            assertTrue(LocketLauncherShortcut.available(activity));
            assertEquals(main, LocketLauncherShortcut.launchIntent(activity).getComponent());
            try {
                clickStyle(activity, 0);
                clickStyle(activity, 34);
                List<ShortcutInfo> pinned = manager.getPinnedShortcuts();
                assertEquals(1, pinned.size());
                assertEquals(LocketLauncherShortcut.ID, pinned.get(0).getId());
                assertEquals(main, pinned.get(0).getIntent().getComponent());
                assertEquals(initialAlias, pm.getComponentEnabledSetting(alias));
                assertEquals(initialMain, pm.getComponentEnabledSetting(main));
                LocketSettings.setMasterPaused(true);
                assertFalse(LocketLauncherShortcut.available(activity));
                LocketSettings.setMasterPaused(false);
                Shadows.shadowOf(manager).setIsRequestPinShortcutSupported(false);
                assertFalse(LocketLauncherShortcut.available(activity));
            } finally {
                LocketSettings.resetAllForTests();
            }
        }
    }

    private static void clickStyle(Activity activity, int index) {
        LocketLauncherShortcut.show(activity);
        Dialog picker = ShadowDialog.getLatestDialog();
        List<ImageButton> buttons = new ArrayList<>();
        collect(picker.getWindow().getDecorView(), buttons);
        assertEquals(35, buttons.size());
        assertTrue(buttons.get(index).performClick());
    }

    private static void collect(View view, List<ImageButton> into) {
        if (view instanceof ImageButton) into.add((ImageButton) view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), into);
        }
    }
}
