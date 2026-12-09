package app.hushtumblr.extension.tumblr.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.preference.Preference;
import android.preference.SwitchPreference;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import app.hushtumblr.extension.shared.SettingsContextRule;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;
import org.robolectric.shadows.ShadowDialog;

import java.util.EnumSet;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {26, 30, 36, 37}, qualifiers = "en-rUS-w390dp-h844dp-xhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@SuppressWarnings("deprecation")
public class SettingsWidgetRenderingTest {
    @Rule public final SettingsContextRule context = new SettingsContextRule();

    @After public void restore() {
        PatchFamily.inBuildForTests = null;
    }

    /**
     * HushGram's switch drawn whole: a 52 by 32 pill with the round 24 knob inside it, 4 in from
     * the pill's end, so the pill shows past the knob's end and above and below it. On slides the
     * knob to the end, which is the left in a right-to-left language.
     */
    @Test public void drawnSwitchIsTheWholePillWithItsKnobInsideInBothDirections() {
        android.content.Context activity = RuntimeEnvironment.getApplication();
        float density = activity.getResources().getDisplayMetrics().density;
        int target = Math.round(48 * density);
        ScreenColors colors = ScreenColors.DEFAULT;
        Switch toggle = new Switch(activity);
        toggle.setId(android.R.id.switch_widget);
        toggle.setShowText(false);
        LinearLayout row = new LinearLayout(activity);
        row.addView(toggle);
        colors.paintRow(row, new SwitchPreference(activity));

        for (int direction : new int[]{View.LAYOUT_DIRECTION_LTR, View.LAYOUT_DIRECTION_RTL}) {
            toggle.setLayoutDirection(direction);
            for (boolean checked : new boolean[]{false, true}) {
                toggle.setChecked(checked);
                toggle.jumpDrawablesToCurrentState();
                toggle.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
                toggle.layout(0, 0, toggle.getMeasuredWidth(), toggle.getMeasuredHeight());
                Bitmap image = Bitmap.createBitmap(toggle.getWidth(), toggle.getHeight(), Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(image);
                canvas.drawColor(colors.background);
                toggle.draw(canvas);

                String state = (direction == View.LAYOUT_DIRECTION_RTL ? "right to left" : "left to right")
                        + (checked ? ", on" : ", off");
                Rect pill = toggle.getTrackDrawable().getBounds();
                assertEquals(state + ": the pill's whole 52", Math.round(52 * density), pill.width());
                assertEquals(state + ": and its whole 32", Math.round(32 * density), pill.height());
                boolean right = checked != (direction == View.LAYOUT_DIRECTION_RTL);
                int track = checked ? colors.switchOn : colors.switchOff;
                int knob = checked ? Color.WHITE : colors.offThumb();
                int middle = pill.centerY();
                // The knob is 24 across and 4 in from the pill's end, so its centre is 16 in.
                int knobX = right ? pill.right - Math.round(16 * density) : pill.left + Math.round(16 * density);
                int two = Math.round(2 * density);
                assertColor(state + ": the knob", knob, image.getPixel(knobX, middle));
                assertColor(state + ": the pill past the knob's end", track,
                        image.getPixel(right ? pill.right - two - 1 : pill.left + two, middle));
                assertColor(state + ": the pill above the knob", track, image.getPixel(knobX, pill.top + two));
                assertColor(state + ": the pill below the knob", track, image.getPixel(knobX, pill.bottom - two - 1));
                int ten = Math.round(10 * density);
                assertColor(state + ": the pill's far end", track,
                        image.getPixel(right ? pill.left + ten : pill.right - ten - 1, middle));
                assertTrue(state + ": a 48 touch target", toggle.getWidth() >= target && toggle.getHeight() >= target);
                image.recycle();
            }
        }
    }

    private static void assertColor(String what, int expected, int actual) {
        int off = Math.max(Math.abs(Color.red(expected) - Color.red(actual)),
                Math.max(Math.abs(Color.green(expected) - Color.green(actual)),
                        Math.abs(Color.blue(expected) - Color.blue(actual))));
        assertTrue(what + String.format(": expected %08X, drew %08X", expected, actual), off <= 3);
    }

    @Test public void tabMoveGlyphsDrawUpwardInBothDirections() {
        PatchFamily.inBuildForTests = EnumSet.allOf(PatchFamily.class);
        TextSettings.TAB_ORDER.resetToDefault();
        try (ActivityController<Activity> controller = Robolectric.buildActivity(Activity.class).setup()) {
            SettingsDialog settings = SettingsL10nTest.show(controller.get());
            HushTumblrPreferenceFragment page = (HushTumblrPreferenceFragment)
                    settings.getChildFragmentManager().findFragmentById(SettingsDialog.CONTAINER_ID);
            page.navigation.navigate("Interface");
            Preference preference = page.findPreference(HushTumblrPreferenceFragment.TAB_ORDER_ROW);
            preference.getOnPreferenceClickListener().onPreferenceClick(preference);
            AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
            ListView list = dialog.getListView();
            for (int direction : new int[]{View.LAYOUT_DIRECTION_LTR, View.LAYOUT_DIRECTION_RTL}) {
                for (int position = 0; position < list.getAdapter().getCount(); position++) {
                    TextView label = (TextView) list.getAdapter().getView(position, null, list);
                    label.setLayoutDirection(direction);
                    Drawable arrow = label.getCompoundDrawablesRelative()[2];
                    assertNotNull(arrow);
                    int size = arrow.getBounds().width();
                    Bitmap actual = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
                    arrow.draw(new Canvas(actual));
                    Drawable back = SettingsIcons.icon(label.getContext(), SettingsIcons.BACK,
                            position == 0 ? ScreenColors.DEFAULT.summary : ScreenColors.DEFAULT.accent);
                    back.setAutoMirrored(false);
                    back.setState(label.getDrawableState());
                    back.setBounds(0, 0, size, size);
                    Bitmap expected = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
                    Canvas canvas = new Canvas(expected);
                    canvas.rotate(90, size / 2f, size / 2f);
                    back.draw(canvas);
                    assertTrue("move action must draw upward at position " + position,
                            actual.sameAs(expected));
                    actual.recycle();
                    expected.recycle();
                }
            }
            dialog.dismiss();
        }
    }
}
