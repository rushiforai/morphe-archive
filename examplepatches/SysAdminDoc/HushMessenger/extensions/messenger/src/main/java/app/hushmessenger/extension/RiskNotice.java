/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushMessenger (Messenger), 2026.
 */
package app.hushmessenger.extension;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * What a changed Messenger means for an account, after HushGram's RiskNotice, MetaSees and suspended section: the card
 * at the top of the main page with See them and Got it, the whole warning under About, the red ! on switches Meta can
 * see, and the "If your account gets suspended" row that opens in place. The words claim only what's been seen: no
 * reports of Messenger accounts banned for these patches so far, so the warning says that, and a red ! says only that
 * Meta can see the switch.
 */
final class RiskNotice {
    /** Set once Got it is tapped: the notice never shows again. */
    static final String DISMISSED = "hushmessenger_risk_notice_dismissed";
    static final String TAG = "risk_notice", GOT_IT = "risk_notice_got_it", SEE_THEM = "risk_notice_see_them";
    /** The whole warning, under About, whether or not Got it was tapped. */
    static final String FULL = "risk_full";
    static final String SUSPENDED = "suspended", SUSPENDED_STEPS = "suspended_steps", SUSPENDED_LINK = "suspended_help_link";
    /** Facebook's help page for a suspended account, which a Messenger account is. */
    static final String HELP_PAGE = "https://www.facebook.com/help/103873106370583";
    /** The red on the dark looks: Material's error tone 60, which reads on the black page and the raised cards. */
    static final int DARK_RED = 0xffff5449;

    private RiskNotice() { }

    static boolean dismissed(SharedPreferences prefs) { return prefs.getBoolean(DISMISSED, false); }

    static void dismiss(SharedPreferences prefs) { prefs.edit().putBoolean(DISMISSED, true).apply(); }

    /** The red for [ui]: its own error red on the light look, a brighter one on the dark looks. */
    static int red(SettingsUi ui) { return ui.light ? ui.error : DARK_RED; }

    /**
     * The card, after HushGram's 2026-12-28 notice: a red ! at the start, the title and one plain-words sentence, and See
     * them and Got it at the bottom end. See them is left off when [seeThem] is null, for a build with no red ! switch.
     * The whole warning moved under About (full).
     */
    static LinearLayout create(Context context, SettingsUi ui, SettingsText text, Runnable seeThem, Runnable gotIt) {
        LinearLayout card = ui.column();
        card.setTag(TAG);
        card.setBackground(ui.cardShape());
        card.setPaddingRelative(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(4));
        LinearLayout top = ui.row();
        ImageView bang = new ImageView(context);
        bang.setImageDrawable(new Bang(red(ui), ui.dp(24)));
        bang.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams bangSpace = new LinearLayout.LayoutParams(ui.dp(24), ui.dp(24));
        bangSpace.setMarginEnd(ui.dp(16));
        top.addView(bang, bangSpace);
        LinearLayout words = ui.column();
        TextView title = ui.text(text.get("risk_title"), 17, ui.text, true);
        title.setTag("risk_notice_title");
        title.setAccessibilityHeading(true);
        words.addView(title, new LinearLayout.LayoutParams(-1, -2));
        TextView summary = ui.text(text.get("risk_short"), 14, ui.muted, false);
        summary.setTag("risk_notice_summary");
        LinearLayout.LayoutParams summarySpace = new LinearLayout.LayoutParams(-1, -2);
        summarySpace.topMargin = ui.dp(4);
        words.addView(summary, summarySpace);
        top.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        card.addView(top, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout buttons = ui.row();
        buttons.setTag("risk_notice_buttons");
        if (seeThem != null) {
            TextView see = link(context, ui, text.get("see_them"));
            see.setTag(SEE_THEM);
            see.setOnClickListener(view -> seeThem.run());
            buttons.addView(see, new LinearLayout.LayoutParams(-2, -2));
        }
        TextView button = link(context, ui, text.get("got_it"));
        button.setTag(GOT_IT);
        button.setOnClickListener(view -> gotIt.run());
        buttons.addView(button, new LinearLayout.LayoutParams(-2, -2));
        LinearLayout.LayoutParams buttonSpace = new LinearLayout.LayoutParams(-2, -2);
        buttonSpace.gravity = Gravity.END;
        buttonSpace.topMargin = ui.dp(4);
        card.addView(buttons, buttonSpace);
        return card;
    }

    /** The whole warning for About: the notice's title over what it once said in full. */
    static LinearLayout full(SettingsUi ui, SettingsText text) {
        LinearLayout block = ui.column();
        block.setTag(FULL);
        TextView title = ui.text(text.get("risk_title"), 15, ui.text, true);
        title.setAccessibilityHeading(true);
        block.addView(title, new LinearLayout.LayoutParams(-1, -2));
        TextView words = ui.text(text.get("risk_summary"), 14, ui.muted, false);
        LinearLayout.LayoutParams wordsSpace = new LinearLayout.LayoutParams(-1, -2);
        wordsSpace.topMargin = ui.dp(4);
        block.addView(words, wordsSpace);
        return block;
    }

    /**
     * HushGram's PageHero.link: a text button in the accent, 15 sp medium, 48 dp each way at least, with a ripple and a
     * rounded focus ring, read as a Button by TalkBack.
     */
    static TextView link(Context context, SettingsUi ui, String label) {
        TextView link = new TextView(context);
        link.setText(label);
        link.setTextSize(15);
        link.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        link.setTextColor(SettingsUi.dimmedWhenDisabled(ui.accent));
        link.setGravity(Gravity.CENTER);
        link.setMinHeight(ui.dp(48));
        link.setMinimumHeight(ui.dp(48));
        // A short word in some language still leaves a whole fingertip to tap.
        link.setMinWidth(ui.dp(48));
        link.setMinimumWidth(ui.dp(48));
        link.setBackground(ui.interactive(0, 0, 12));
        // After the background, which would otherwise set the padding.
        link.setPadding(ui.dp(16), 0, ui.dp(16), 0);
        link.setClickable(true);
        link.setFocusable(true);
        link.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override public void onInitializeAccessibilityNodeInfo(View host, AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                info.setClassName(Button.class.getName());
            }
        });
        return link;
    }

    /** HushGram's steps, each with an icon in the rows' tile column, in the order a suspended person needs them. */
    static final String[][] STEPS = {
        {"suspended_step_appeal", SettingsIcons.PHONE},
        {"suspended_step_check", SettingsIcons.PERSON},
        {"suspended_step_wait", SettingsIcons.BLOCK},
        {"suspended_step_switches", SettingsIcons.SETTINGS},
    };

    /** The steps under "If your account gets suspended", then the link to Facebook's help page. Shown once it's opened. */
    static LinearLayout steps(SettingsUi ui, SettingsText text, Runnable openHelp) {
        LinearLayout steps = ui.column();
        steps.setTag(SUSPENDED_STEPS);
        steps.setPaddingRelative(0, 0, 0, ui.dp(4));
        for (String[] step : STEPS) {
            LinearLayout row = ui.row();
            row.setTag(step[0]);
            // Margins rather than relative padding, which set before the row is attached stays put in a mirrored layout.
            row.setPadding(0, ui.dp(10), 0, ui.dp(10));
            ImageView icon = new ImageView(ui.context);
            icon.setImageDrawable(SettingsIcons.icon(ui.context, step[1], ui.muted));
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconSpace = new LinearLayout.LayoutParams(ui.dp(CategoryRows.GLYPH_DP), ui.dp(CategoryRows.GLYPH_DP));
            iconSpace.setMarginStart(ui.dp(CategoryRows.GLYPH_START_DP));
            row.addView(icon, iconSpace);
            TextView words = ui.text(text.get(step[0]), 14, ui.text, false);
            LinearLayout.LayoutParams wordsSpace = new LinearLayout.LayoutParams(0, -2, 1);
            wordsSpace.setMarginStart(ui.dp(CategoryRows.TITLE_START_DP));
            wordsSpace.setMarginEnd(ui.dp(CategoryRows.END_DP));
            row.addView(words, wordsSpace);
            steps.addView(row, new LinearLayout.LayoutParams(-1, -2));
        }
        TextView link = link(ui.context, ui, text.get(SUSPENDED_LINK));
        link.setTag(SUSPENDED_LINK);
        link.setOnClickListener(view -> openHelp.run());
        LinearLayout.LayoutParams linkSpace = new LinearLayout.LayoutParams(-2, -2);
        // The link pads 16 dp itself, so its words start on the titles' line.
        linkSpace.setMarginStart(ui.dp(CategoryRows.TITLE_INSET_DP - 16));
        steps.addView(link, linkSpace);
        return steps;
    }

    /** Material's error outline: a ring with an "!" in it, in one color. */
    static final class Bang extends Drawable {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int size;

        Bang(int color, int size) {
            this.size = size;
            paint.setColor(color);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }

        int color() { return paint.getColor(); }

        @Override public int getIntrinsicWidth() { return size; }

        @Override public int getIntrinsicHeight() { return size; }

        @Override public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            // In the 24 by 24 grid Material draws it on: a ring 2 wide at radius 9, a bar from 7 to 13 and a dot at 16.
            float unit = Math.min(bounds.width(), bounds.height()) / 24f;
            float x = bounds.exactCenterX(), y = bounds.exactCenterY();
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * unit);
            canvas.drawCircle(x, y, 9 * unit, paint);
            canvas.drawLine(x, y - 4 * unit, x, y, paint);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(x, y + 4 * unit, 1.2f * unit, paint);
        }

        @Override public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
