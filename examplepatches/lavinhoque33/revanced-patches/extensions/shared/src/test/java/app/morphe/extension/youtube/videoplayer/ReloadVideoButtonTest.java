/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0 or later.
 * Modified by lavin33, 2026-12-04
 * Written by lavinhoque33, 2026-12-30.
 */
package app.morphe.extension.youtube.videoplayer;

import static org.junit.Assert.assertEquals;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.content.ContextWrapper;
import android.content.pm.PackageInfo;
import android.content.res.Resources;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.LooperMode;

import java.time.Duration;

import app.morphe.extension.shared.utils.Utils;
import app.morphe.extension.youtube.settings.Settings;
import app.morphe.extension.youtube.shared.PlayerControlsVisibility;
import app.morphe.extension.youtube.shared.RootView;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 34)
@LooperMode(LooperMode.Mode.PAUSED)
public class ReloadVideoButtonTest {
    private ImageView reload;
    private ImageView settings;
    private FrameLayout controls;
    private View stub;

    @Before
    @SuppressWarnings("deprecation")
    public void setUp() {
        var app = RuntimeEnvironment.getApplication();
        var info = new PackageInfo();
        info.packageName = app.getPackageName();
        info.applicationInfo = app.getApplicationInfo();
        info.versionName = "21.49.128";
        shadowOf(app.getPackageManager()).installPackage(info);

        var resources = app.getResources();
        var indexed = new Resources(resources.getAssets(), resources.getDisplayMetrics(),
                resources.getConfiguration()) {
            @Override
            public int getIdentifier(String name, String type, String pkg) {
                // PlayerIcons loads the settings activity's toolbar IDs when resolving the top action style.
                if ("id".equals(type)) {
                    if ("revanced_settings_fragments".equals(name)) return 0x7f010001;
                    if ("revanced_toolbar_parent".equals(name)) return 0x7f010002;
                }
                if ("layout".equals(type) && "revanced_settings_with_toolbar".equals(name)) return 0x7f020001;
                if (name.equals("morphe_reload_video_button")) return android.R.id.button1;
                if (name.equals("player_overflow_button")) return android.R.id.button2;
                if (name.equals("player_overflow_button_container")) return android.R.id.content;
                if (name.equals("player_overflow_button_container_stub")) return android.R.id.text1;
                if (name.equals("new_player_overflow_button")) return android.R.id.button3;
                if (name.startsWith("morphe_reload_video")) return android.R.drawable.ic_menu_rotate;
                if (name.startsWith("fade_duration_")) return android.R.integer.config_longAnimTime;
                if (name.startsWith("shadow_icon_")) return android.R.integer.config_shortAnimTime;
                return super.getIdentifier(name, type, pkg);
            }

            @Override
            public int getInteger(int id) {
                return id == android.R.integer.config_shortAnimTime ? 0 : super.getInteger(id);
            }
        };
        var context = new ContextWrapper(app) {
            @Override
            public Resources getResources() {
                return indexed;
            }
        };
        Utils.setContext(context);
        Settings.RELOAD_VIDEO.save(true);
        reload = new ImageView(context);
        reload.setId(android.R.id.button1);
        settings = new ImageView(context);
        settings.setId(android.R.id.button2);
        controls = new FrameLayout(context);
        controls.addView(settings);
        stub = new View(context);
        stub.setId(android.R.id.text1);
        controls.addView(stub);
        controls.addView(reload);
        ReloadVideoButton.initializeButton(controls);
        Robolectric.buildActivity(Activity.class).setup().get().setContentView(controls);
    }

    private void assertFrame(int visibility, float alpha) {
        controls.getViewTreeObserver().dispatchOnPreDraw();
        assertEquals(visibility, reload.getVisibility());
        if (visibility == View.VISIBLE) assertEquals(alpha, reload.getAlpha(), 0f);
    }

    @Test
    public void portraitFirstFrameNeedsNoFullscreenVisibilityTransition() {
        assertFrame(View.VISIBLE, 1f);
        settings.setVisibility(View.INVISIBLE);
        assertFrame(View.INVISIBLE, 0f);
        settings.setVisibility(View.VISIBLE);
        assertFrame(View.VISIBLE, 1f);
    }

    @Test
    public void earlyHideSignalDoesNotCutOffSettingsFadeOrReviveItAfterReopen() {
        PlayerControlsVisibility.setFromString("PLAYER_CONTROLS_VISIBILITY_SHOWN");
        assertFrame(View.VISIBLE, 1f);
        PlayerControlsVisibility.setFromString("PLAYER_CONTROLS_VISIBILITY_WILL_HIDE");
        PlayerControlsVisibility.setFromString("PLAYER_CONTROLS_VISIBILITY_HIDDEN");
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(200));
        assertFrame(View.VISIBLE, 1f);

        settings.setAlpha(0.4f);
        assertFrame(View.VISIBLE, 0.4f);
        settings.setAlpha(0f);
        assertFrame(View.INVISIBLE, 0f);
        settings.setAlpha(0.7f);
        assertFrame(View.VISIBLE, 0.7f);
        settings.setAlpha(1f);
        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofSeconds(1));
        assertFrame(View.VISIBLE, 1f);
    }

    @Test
    public void disabledAndAdStatesOverrideVisibleSettings() {
        Settings.RELOAD_VIDEO.save(false);
        assertFrame(View.GONE, 0f);
        Settings.RELOAD_VIDEO.save(true);
        RootView.setAdProgressTextVisibility(View.VISIBLE);
        assertFrame(View.GONE, 0f);
        RootView.setAdProgressTextVisibility(View.GONE);
        assertFrame(View.VISIBLE, 1f);
    }

    @Test
    public void followsInflatedSettingsAndStaysHiddenDuringSeekPreview() {
        settings.setVisibility(View.GONE);
        assertFrame(View.INVISIBLE, 0f);

        var container = new FrameLayout(controls.getContext());
        container.setId(android.R.id.content);
        container.setAlpha(0.5f);
        var icon = new ImageView(controls.getContext());
        icon.setId(android.R.id.button3);
        icon.setAlpha(0.5f);
        container.addView(icon);
        controls.removeView(stub);
        controls.addView(container);
        assertFrame(View.VISIBLE, 0.25f);

        icon.setVisibility(View.INVISIBLE);
        assertFrame(View.INVISIBLE, 0f);
    }
}
