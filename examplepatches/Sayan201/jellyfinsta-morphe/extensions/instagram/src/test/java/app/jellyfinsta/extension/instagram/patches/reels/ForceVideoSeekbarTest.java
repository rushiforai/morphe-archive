package app.jellyfinsta.extension.instagram.patches.reels;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.widget.FrameLayout;
import android.widget.SeekBar;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import app.jellyfinsta.extension.instagram.settings.Settings;
import app.jellyfinsta.extension.instagram.settings.SettingsStatus;
import app.jellyfinsta.extension.instagram.settings.SharedPref;
import app.morphe.extension.shared.Utils;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 30, manifest = Config.NONE)
public class ForceVideoSeekbarTest {
    private static final class RecordingCanvas extends Canvas {
        float lastTranslateX;
        float lastTranslateY;
        int circleCount;

        @Override
        public void translate(float dx, float dy) {
            lastTranslateX = dx;
            lastTranslateY = dy;
        }

        @Override
        public void drawCircle(float cx, float cy, float radius, Paint paint) {
            circleCount++;
        }
    }

    @Before
    public void setUp() {
        Utils.setContext(RuntimeEnvironment.getApplication());
        SettingsStatus.seekbarGlowDot = true;
        SharedPref.setBooleanPref(Settings.SEEKBAR_GLOW_DOT.key, true);
    }

    @Test
    public void drawSeekbarGlowDotDrawsCoreAndHaloAtPlayPositionAndDisablesParentClip() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        FrameLayout parent = new FrameLayout(activity);
        parent.setClipChildren(true);
        parent.setClipToPadding(true);

        SeekBar bar = new SeekBar(activity);
        ColorDrawable bg = new ColorDrawable(0x44FFFFFF);
        bg.setBounds(0, 10, 200, 14);
        ColorDrawable prog = new ColorDrawable(0xFFFFFFFF);
        prog.setBounds(0, 10, 200, 14);
        LayerDrawable ld = new LayerDrawable(new Drawable[]{bg, prog});
        ld.setId(0, android.R.id.background);
        ld.setId(1, android.R.id.progress);
        bar.setProgressDrawable(ld);
        bar.setMax(100);
        bar.setProgress(50);
        bar.layout(0, 0, 200, 24);
        parent.addView(bar);

        RecordingCanvas canvas = new RecordingCanvas();
        ForceVideoSeekbar.drawSeekbarGlowDot(bar, canvas);

        assertFalse(parent.getClipChildren());
        assertFalse(parent.getClipToPadding());
        assertEquals(100f, canvas.lastTranslateX, 0.01f);
        assertEquals(12f, canvas.lastTranslateY, 0.01f);
        assertTrue(canvas.circleCount >= 2);
    }

    @Test
    public void drawSeekbarGlowDotSkipsWhenDisabled() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        SeekBar bar = new SeekBar(activity);
        bar.setMax(100);
        bar.setProgress(25);
        bar.layout(0, 0, 200, 24);

        SharedPref.setBooleanPref(Settings.SEEKBAR_GLOW_DOT.key, false);
        RecordingCanvas canvas = new RecordingCanvas();
        ForceVideoSeekbar.drawSeekbarGlowDot(bar, canvas);

        assertEquals(25, bar.getProgress());
        assertEquals(0, canvas.circleCount);
    }
}
