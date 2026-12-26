package app.zaxor.extension.zalo.update;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Dialog;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.shadows.ShadowDialog;

@RunWith(RobolectricTestRunner.class)
public class UpdateCheckerTest {
    @Test public void onlyZaloOrCoreChangesPrompt() {
        Version installed = Version.parse("1.1.0");
        String other = "{\"zalo\":\"1.0.0\",\"core\":\"1.1.0\",\"locket\":\"1.2.0\"}";
        assertFalse(UpdateChecker.changedFor(other, installed));
        assertTrue(UpdateChecker.changedFor("{\"zalo\":\"1.2.0\",\"core\":\"1.0.0\"}", installed));
        assertTrue(UpdateChecker.changedFor("{\"zalo\":\"1.0.0\",\"core\":\"1.2.0\"}", installed));
        assertTrue(UpdateChecker.changedFor(null, installed));
        assertTrue(UpdateChecker.changedFor("not json", installed));
    }

    @Test public void dialogShowsVietnameseBeforeEnglish() {
        Activity activity = Robolectric.buildActivity(Activity.class).setup().get();
        String notes = "### Bug Fixes\n\n* **zalo:** fix the mic\n\n### Tiếng Việt\n\n* **zalo:** sửa nút mic\n";
        UpdateDialog.show(activity, "1.0.0",
            new UpdateChecker.Release("1.1.0", Version.parse("1.1.0"), notes));
        Dialog dialog = ShadowDialog.getLatestDialog();
        StringBuilder text = new StringBuilder();
        collect(dialog.getWindow().getDecorView(), text);
        int vi = text.indexOf("sửa nút mic");
        int en = text.indexOf("fix the mic");
        assertTrue(text.toString(), vi >= 0 && en > vi && text.indexOf("Tiếng Việt") < text.indexOf("English"));
    }

    private static void collect(View view, StringBuilder out) {
        if (view instanceof TextView) out.append(((TextView) view).getText()).append('\n');
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), out);
        }
    }
}
