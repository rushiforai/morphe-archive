package app.morphe.extension.tiktok.settings.preference;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CheckedTextView;
import android.widget.LinearLayout;
import android.widget.ListView;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(manifest = Config.NONE, sdk = 28)
public final class SettingsUiTest {
    private Context context;
    private CheckedTextView row;
    private ColorStateList tint;

    private static final class Indicator extends ColorDrawable {
        ColorStateList applied;
        @Override public boolean isStateful() { return true; }
        @Override public void setTintList(ColorStateList colors) { applied = colors; }
    }

    private static final class Choices extends ListView {
        Choices(Context context, int mode, View item) {
            super(context);
            setChoiceMode(mode);
            addViewInLayout(item, -1, new ListView.LayoutParams(320, 80));
        }
    }

    @Before public void setup() {
        context = RuntimeEnvironment.getApplication();
        row = new CheckedTextView(context);
        row.setCheckMarkDrawable(null);
        row.setCompoundDrawablesRelative(null, null, null, null);
        tint = new ColorStateList(new int[][] { {android.R.attr.state_checked}, {} },
                new int[] { Color.BLUE, Color.GRAY });
    }

    @Test public void nativeMarkIsTintedInPlace() {
        GradientDrawable mark = new GradientDrawable();
        mark.setSize(24, 24);
        row.setCheckMarkDrawable(mark);
        row.setChecked(true);
        SettingsUi.styleChoiceMark(row, tint);
        assertSame(mark, row.getCheckMarkDrawable());
        assertSame(tint, row.getCheckMarkTintList());
        assertTrue(row.isChecked());
    }

    @Test public void statefulStartDrawableDoesNotGetASecondMark() {
        Indicator indicator = new Indicator();
        indicator.setBounds(0, 0, 24, 24);
        row.setCompoundDrawablesRelative(indicator, null, null, null);
        SettingsUi.styleChoiceMark(row, tint);
        row.toggle();
        SettingsUi.styleChoiceMark(row, tint);
        assertSame(indicator, row.getCompoundDrawablesRelative()[0]);
        assertSame(tint, indicator.applied);
        assertNull(row.getCheckMarkDrawable());
    }

    @Test public void fallbackIsReusedAndYieldsToALateIndicator() {
        ColorDrawable icon = new ColorDrawable(Color.RED);
        icon.setBounds(0, 0, 24, 24);
        row.setCompoundDrawables(icon, null, null, null);
        SettingsUi.styleChoiceMark(row, tint);
        Drawable fallback = row.getCheckMarkDrawable();
        assertNotNull(fallback);
        SettingsUi.styleChoiceMark(row, tint);
        assertSame(fallback, row.getCheckMarkDrawable());
        Indicator indicator = new Indicator();
        indicator.setBounds(0, 0, 24, 24);
        row.setCompoundDrawables(icon, null, indicator, null);
        SettingsUi.styleChoiceMark(row, tint);
        assertSame(tint, indicator.applied);
        assertNull(row.getCheckMarkDrawable());
        assertSame(icon, row.getCompoundDrawables()[0]);
    }

    @Test public void radioRowsDoNotReceiveCheckboxes() {
        new Choices(context, ListView.CHOICE_MODE_SINGLE, row);
        SettingsUi.styleChoiceMark(row, tint);
        assertNull(row.getCheckMarkDrawable());
    }

    @Test public void rowWithSeparateCheckboxKeepsOneControl() {
        LinearLayout item = new LinearLayout(context);
        item.addView(new CheckBox(context));
        item.addView(row);
        new Choices(context, ListView.CHOICE_MODE_MULTIPLE, item);
        SettingsUi.styleChoiceMark(row, tint);
        assertNull(row.getCheckMarkDrawable());
    }
}
