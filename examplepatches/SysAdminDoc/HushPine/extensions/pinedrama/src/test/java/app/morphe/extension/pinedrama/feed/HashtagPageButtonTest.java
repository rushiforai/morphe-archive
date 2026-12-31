/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.feed;

import static org.junit.Assert.assertEquals;

import android.app.Activity;
import android.os.Bundle;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import app.morphe.extension.pinedrama.SettingsContextRule;
import app.morphe.extension.pinedrama.settings.Settings;
import app.morphe.extension.pinedrama.settings.SettingsStatus;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.Shadows;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;

import java.time.Duration;

/**
 * The hashtag page's camera button: hidden while the switch is on, hidden again when PineDrama
 * shows it or swaps in another copy with the same id, and back when the switch goes off. A view
 * with that id inside the list of videos is never touched.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 28)
public class HashtagPageButtonTest {
    @Rule public final SettingsContextRule settingsContext = new SettingsContextRule();

    public static class HashtagPage extends Activity {
        FrameLayout root;
        ListView list;

        @Override
        protected void onCreate(Bundle state) {
            super.onCreate(state);
            root = new FrameLayout(this);
            list = new ListView(this);
            root.addView(list);
            setContentView(root);
        }
    }

    private boolean patchWas;
    private ActivityController<HashtagPage> controller;

    @Before public void setup() {
        patchWas = SettingsStatus.hideHashtagButtonEnabled;
        SettingsStatus.hideHashtagButtonEnabled = true;
    }

    @After public void cleanup() {
        if (controller != null) controller.pause().stop().destroy();
        SettingsStatus.hideHashtagButtonEnabled = patchWas;
        Settings.HIDE_HASHTAG_BUTTON.resetToDefault();
    }

    private static void idle() {
        Shadows.shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(300));
    }

    @Test public void theButtonStaysHiddenAcrossCopiesUntilTheSwitchGoesOff() {
        Settings.HIDE_HASHTAG_BUTTON.save(true);
        controller = Robolectric.buildActivity(HashtagPage.class).setup().visible();
        HashtagPage page = controller.get();
        int shoot = View.generateViewId();
        View old = new FrameLayout(page);
        old.setId(shoot);
        old.setVisibility(View.GONE);
        page.root.addView(old);
        RelativeLayout holder = new RelativeLayout(page);
        page.root.addView(holder);
        FrameLayout button = new FrameLayout(page);
        button.setId(shoot);
        button.addView(new TextView(page));
        holder.addView(button);
        TextView inList = new TextView(page);
        inList.setId(shoot);
        page.list.addHeaderView(inList);
        idle();

        HashtagPageButton.watch(page, shoot);
        idle();
        assertEquals(View.GONE, button.getVisibility());
        assertEquals(View.VISIBLE, inList.getVisibility());

        button.setVisibility(View.VISIBLE);
        idle();
        assertEquals("PineDrama showing it again doesn't bring it back", View.GONE, button.getVisibility());

        Settings.HIDE_HASHTAG_BUTTON.save(false);
        HashtagPageButton.watch(page, shoot);
        idle();
        assertEquals(View.VISIBLE, button.getVisibility());
        assertEquals("a copy PineDrama hid itself stays hidden", View.GONE, old.getVisibility());
    }
}
