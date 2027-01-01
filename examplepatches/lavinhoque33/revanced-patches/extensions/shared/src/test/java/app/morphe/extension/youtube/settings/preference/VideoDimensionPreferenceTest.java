/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0 or later.
 * Written by lavin33, 2026-12-30
 * Modified by lavin33, 2026-12-04
 */

package app.morphe.extension.youtube.settings.preference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import static app.morphe.extension.shared.utils.StringRef.str;
import static app.morphe.extension.youtube.settings.Settings.FULLSCREEN_VIDEO_SCALE_WIDTH;

import android.app.Activity;
import android.app.Dialog;
import android.content.pm.PackageInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowDialog;

import app.morphe.extension.shared.settings.Setting;
import app.morphe.extension.shared.settings.preference.SliderPreference;
import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.patches.VideoShapePreview;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch;
import app.morphe.extension.youtube.patches.FullscreenVideoScalePatch.CustomScaleTarget;
import app.morphe.extension.youtube.settings.Settings;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class VideoDimensionPreferenceTest {
    private ActivityController<Activity> activity;
    private VideoDimensionPreference preference;

    @Before
    public void setUp() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.45.90";
        Shadows.shadowOf(app.getPackageManager()).installPackage(info);
        Utils.setContext(app);
        activity = Robolectric.buildActivity(Activity.class).setup().visible();
        Utils.setActivity(activity.get());
        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.PERCENT);
        FullscreenVideoScalePatch.setVideoSize(4, 3);
        FULLSCREEN_VIDEO_SCALE_WIDTH.save(40);
        preference = new VideoDimensionPreference(activity.get(), null);
        preference.setTitle("Width");
        preference.setKey(FULLSCREEN_VIDEO_SCALE_WIDTH.key);
    }

    @After
    public void tearDown() {
        FullscreenVideoScalePatch.setVideoSize(16, 9);
        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.resetToDefault();
        FULLSCREEN_VIDEO_SCALE_WIDTH.resetToDefault();
        Utils.setActivity(null);
        activity.close();
    }

    @Test
    public void searchSliderRedrawsOnChangeAndRecyclesWithoutLeakingThePreview() {
        Activity context = activity.get();
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        LinearLayout endpoints = new LinearLayout(context);
        TextView min = new TextView(context);
        TextView max = new TextView(context);
        endpoints.addView(min);
        endpoints.addView(max);
        row.addView(endpoints);
        var slider = new SliderPreference.SliderSeekBar(context);
        row.addView(slider);
        TextView value = new TextView(context);
        row.addView(value);
        context.setContentView(row);

        preference.bindInlineSlider(slider, min, max, value);
        VideoShapePreview preview = find(row, VideoShapePreview.class, null);
        Bitmap before = render(preview);
        slider.setKeyProgressIncrement(60);
        slider.onKeyDown(KeyEvent.KEYCODE_DPAD_RIGHT,
                new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT));
        assertEquals(100, FULLSCREEN_VIDEO_SCALE_WIDTH.get().intValue());
        assertFalse(before.sameAs(render(preview)));

        preference.bindInlineSlider(slider, min, max, value);
        assertSame(preview, find(row, VideoShapePreview.class, null));
        SliderPreference ordinary = new SliderPreference(context, null);
        ordinary.setKey(Settings.CUSTOM_PLAYER_OVERLAY_OPACITY.key);
        ordinary.bindInlineSlider(slider, min, max, value);
        assertNull(find(row, VideoShapePreview.class, null));
        assertNull(preview.getParent());
    }

    @Test
    public void targetDialogRendersSelectionAndResetWithoutCommittingOnCancel() {
        Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.save(CustomScaleTarget.RATIO_3_2);
        var shape = new VideoShapePreference(activity.get(), null);
        shape.setKey(Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.key);
        shape.setTitle("Shape");
        shape.setEntries(new String[]{"Width and height", "16:10", "3:2"});
        shape.setEntryValues(new String[]{"PERCENT", "RATIO_16_10", "RATIO_3_2"});
        shape.setValue("RATIO_3_2");
        shape.showDialog(null);

        Dialog dialog = ShadowDialog.getLatestDialog();
        View root = dialog.getWindow().getDecorView();
        VideoShapePreview preview = find(root, VideoShapePreview.class, null);
        ListView list = dialog.findViewById(android.R.id.list);
        assertEquals(2, list.getCheckedItemPosition());
        Bitmap original = render(preview);
        list.performItemClick(null, 1, list.getItemIdAtPosition(1));
        Bitmap selected = render(preview);
        assertFalse(original.sameAs(selected));
        assertEquals(1, list.getCheckedItemPosition());

        find(root, Button.class, str("revanced_settings_reset")).performClick();
        assertEquals(0, list.getCheckedItemPosition());
        assertFalse(selected.sameAs(render(preview)));
        dialog.cancel();
        assertEquals("RATIO_3_2", shape.getValue());
        assertEquals(CustomScaleTarget.RATIO_3_2, Settings.FULLSCREEN_VIDEO_SCALE_CUSTOM_TARGET.get());
    }

    private static Bitmap render(VideoShapePreview preview) {
        preview.layout(0, 0, 600, 300);
        Bitmap image = Bitmap.createBitmap(600, 300, Bitmap.Config.ARGB_8888);
        preview.draw(new Canvas(image));
        return image;
    }

    @Test
    public void invalidEditCannotReplaceSavedWidthAndResetIsOnlyADraft() {
        preference.showDialog(null);
        Dialog dialog = ShadowDialog.getLatestDialog();
        View root = dialog.getWindow().getDecorView();
        EditText input = find(root, EditText.class, null);
        VideoShapePreview preview = find(root, VideoShapePreview.class, null);
        Button ok = find(root, Button.class, activity.get().getString(android.R.string.ok));
        assertEquals("40", input.getText().toString());

        for (String invalid : new String[]{"", "101", "999999999999999999"}) {
            input.setText(invalid);
            assertEquals(View.INVISIBLE, preview.getVisibility());
            ok.performClick();
            assertNotNull(input.getError());
            assertTrue(dialog.isShowing());
            assertEquals(40, FULLSCREEN_VIDEO_SCALE_WIDTH.get().intValue());
        }

        find(root, Button.class, str("revanced_settings_reset")).performClick();
        assertEquals("0", input.getText().toString());
        assertEquals(View.VISIBLE, preview.getVisibility());
        dialog.cancel();
        assertEquals(40, FULLSCREEN_VIDEO_SCALE_WIDTH.get().intValue());

        preference.showDialog(null);
        dialog = ShadowDialog.getLatestDialog();
        root = dialog.getWindow().getDecorView();
        input = find(root, EditText.class, null);
        assertEquals("40", input.getText().toString());
        input.setText("100");
        find(root, Button.class, activity.get().getString(android.R.string.ok)).performClick();
        assertFalse(dialog.isShowing());
        assertEquals(100, FULLSCREEN_VIDEO_SCALE_WIDTH.get().intValue());
        assertEquals("100", Setting.preferences.preferences.getString(FULLSCREEN_VIDEO_SCALE_WIDTH.key, null));
    }

    private static <T extends View> T find(View view, Class<T> type, String label) {
        if (type.isInstance(view) && (label == null || label.contentEquals(((Button) view).getText()))) {
            return type.cast(view);
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                T child = find(group.getChildAt(i), type, label);
                if (child != null) return child;
            }
        }
        return null;
    }
}
