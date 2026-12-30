package app.hushmessenger.extension;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * What a row's "?" opens (HushGram's HelpSheet): a sheet from the bottom of the screen with the row's name, a picture of
 * what it changes when it has one, what it does, and Got it across its width. A tap outside it or Back closes it too.
 */
final class HelpSheet {
    /** Tags of its parts, for the tests. */
    static final String TITLE = "help_title", TEXT = "help_text", GOT_IT = "help_got_it";

    private HelpSheet() {}

    static Dialog show(Activity owner, SettingsUi ui, SettingsText text, String key, String title, String words) {
        LinearLayout column = ui.column();
        column.setTag("help_sheet");
        column.setPaddingRelative(ui.dp(24), ui.dp(10), ui.dp(24), ui.dp(20));
        column.setLayoutDirection(text.layoutDirection());
        column.setAccessibilityPaneTitle(title);

        // The grip that says it's a sheet. Decoration only.
        View grip = new View(owner);
        grip.setBackground(ui.shape(ui.divider, 0, 2));
        grip.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams gripSize = new LinearLayout.LayoutParams(ui.dp(36), ui.dp(4));
        gripSize.gravity = Gravity.CENTER_HORIZONTAL;
        gripSize.bottomMargin = ui.dp(18);
        column.addView(grip, gripSize);

        TextView heading = ui.text(title, 20, ui.text, true);
        heading.setTag(TITLE);
        heading.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
        heading.setAccessibilityHeading(true);
        column.addView(heading, new LinearLayout.LayoutParams(-1, -2));

        View picture = Sketches.view(owner, ui, text, key, title);
        if (picture != null) {
            LinearLayout.LayoutParams pictureSpace = new LinearLayout.LayoutParams(-2, -2);
            pictureSpace.gravity = Gravity.CENTER_HORIZONTAL;
            pictureSpace.topMargin = ui.dp(16);
            pictureSpace.bottomMargin = ui.dp(6);
            column.addView(picture, pictureSpace);
        }

        TextView body = ui.text(words, 16, ui.muted, false);
        body.setTag(TEXT);
        body.setLineSpacing(ui.dp(3), 1);
        if (TextUtils.isEmpty(words)) body.setVisibility(View.GONE);
        LinearLayout.LayoutParams bodySpace = new LinearLayout.LayoutParams(-1, -2);
        bodySpace.topMargin = ui.dp(10);
        column.addView(body, bodySpace);

        TextView gotIt = ui.text(text.get("got_it"), 16, ui.onAccent, true);
        gotIt.setTag(GOT_IT);
        gotIt.setGravity(Gravity.CENTER);
        gotIt.setMinHeight(ui.dp(48));
        gotIt.setPaddingRelative(ui.dp(16), ui.dp(12), ui.dp(16), ui.dp(12));
        // The main action's 12 dp corner, like the dialogs' buttons, not a fully rounded pill.
        GradientDrawable fill = ui.shape(ui.accentFill, 0, 12);
        gotIt.setBackground(new RippleDrawable(ColorStateList.valueOf(0x40ffffff), fill, null));
        gotIt.setFocusable(true);
        gotIt.setClickable(true);
        gotIt.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        LinearLayout.LayoutParams gotItSpace = new LinearLayout.LayoutParams(-1, -2);
        gotItSpace.topMargin = ui.dp(24);
        column.addView(gotIt, gotItSpace);

        // A long text, or the largest font, scrolls rather than running off the screen.
        ScrollView scroll = new ScrollView(owner);
        scroll.addView(column);
        Dialog dialog = new Dialog(owner);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(scroll);
        dialog.setCanceledOnTouchOutside(true);
        gotIt.setOnClickListener(tapped -> dialog.dismiss());
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            GradientDrawable sheet = new GradientDrawable();
            sheet.setColor(ui.card);
            float round = ui.dp(20);
            sheet.setCornerRadii(new float[] {round, round, round, round, 0, 0, 0, 0});
            window.setBackgroundDrawable(sheet);
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            window.setWindowAnimations(android.R.style.Animation_InputMethod);
        }
        return dialog;
    }

    /** The part of [dialog] tagged [tag], or null. For the tests. */
    static View part(Dialog dialog, String tag) {
        Window window = dialog.getWindow();
        return window == null ? null : window.getDecorView().findViewWithTag(tag);
    }
}
