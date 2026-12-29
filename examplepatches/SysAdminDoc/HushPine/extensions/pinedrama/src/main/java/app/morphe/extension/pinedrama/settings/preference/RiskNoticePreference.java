/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 *
 * The card follows HushGram's risk notice (SysAdminDoc/HushGram, SettingsDialog.riskNotice), the
 * shared settings look of the Hush packages.
 */
package app.morphe.extension.pinedrama.settings.preference;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.preference.Preference;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.morphe.extension.pinedrama.settings.L10n;

/**
 * The card at the top of the main page that says plainly where your PineDrama account stands: a red
 * "!", "About your PineDrama account" and one sentence (HushGram's 2026-12-28 redesign cut the card
 * to one). See them lists the switches with the red "!", and Got it takes the card off for good. The
 * whole why stays under About. It never shows on a category's page.
 */
@SuppressWarnings("deprecation")
public final class RiskNoticePreference extends Preference {
    public static final String KEY = "hushpine_risk_notice";
    static final String TITLE = "About your PineDrama account";
    // Only what reports show: no HushPine user has reported a ban (issues, discussions and the
    // community log, checked 2026-12-05 and again 2026-12-28), so neither the card nor the dialog
    // makes HushGram's ban claim. The few switches whose red line says they might get an account
    // banned keep saying so on their own rows (the owner's call, 2026-12-08).
    static final String SENTENCE = "TikTok can see the switches with a red !, so leave those off if you'd "
            + "rather play it safe.";
    /** The whole why, in the dialog About opens again: the terms, the reports and the red ! switches. */
    static final String SUMMARY = "TikTok, the company behind PineDrama, doesn't allow changed versions of its "
            + "apps like this one. So far we haven't seen any reports of PineDrama accounts being banned for "
            + "using HushPine. Switches with a red ! change what the app tells TikTok, so TikTok can see when "
            + "they're on, and the ones that say so might get your account banned. Leave those off if "
            + "you'd rather play it safe.";
    static final String GOT_IT = "Got it";
    static final String SEE_THEM = "See them";
    /** Tags the Got it button, for a test to find. */
    static final String BUTTON_TAG = "hushpine_risk_notice_got_it";
    /** Tags the card's See them, for a test to find. */
    static final String SEE_TAG = "hushpine_risk_notice_see_them";
    /** The About row that shows the notice again. */
    static final String AGAIN_KEY = "hushpine_risk_notice_again";
    static final String AGAIN_SUMMARY = "Read the warning from the top of these settings again";

    /** The card's padding at its end, short of the other side's by the button's own padding. */
    private static final int END_PADDING_DP = ScreenColors.CARD_SIDE_DP + 4;

    private final Runnable dismiss;
    private final Runnable see;

    /**
     * The last row of About HushPine: the notice again, for whoever tapped Got it without reading
     * it, since Got it takes the card off the top for good. It changes no setting, so the card
     * stays off. The same row HushGram's About has (SysAdminDoc/HushGram, AboutCategory).
     */
    static Preference againRow(Context context) {
        Preference row = new Preference(context);
        row.setKey(AGAIN_KEY);
        row.setPersistent(false);
        row.setTitle(L10n.t(context, TITLE));
        row.setSummary(L10n.t(context, AGAIN_SUMMARY));
        row.setOnPreferenceClickListener(preference -> {
            showAgain(context);
            return true;
        });
        return row;
    }

    /** The whole warning in a dialog, as HushGram's showRiskNotice puts it. */
    static void showAgain(Context context) {
        if (SettingsUi.dialogOpen(AGAIN_KEY, context)) return;
        AlertDialog dialog = new AlertDialog.Builder(context)
                .setTitle(L10n.t(context, TITLE))
                .setMessage(L10n.t(context, SUMMARY))
                .setPositiveButton(L10n.t(context, "OK"), (target, which) -> target.dismiss())
                .create();
        dialog.show();
        SettingsUi.dialogOpened(AGAIN_KEY, context, dialog);
        SettingsUi.styleStandardAlertDialog(dialog);
    }

    /**
     * The card. Got it runs [dismiss]; See them before it runs [see], which lists the switches
     * TikTok can see. A null [see] has no button, for a build with none of those switches.
     */
    public RiskNoticePreference(Context context, Runnable dismiss, Runnable see) {
        super(context);
        this.dismiss = dismiss;
        this.see = see;
        setKey(KEY);
        setPersistent(false);
        setSelectable(false);
        setTitle(L10n.t(context, TITLE));
        setSummary(L10n.t(context, SENTENCE));
        // Over the search (-900), under the header (-1000).
        setOrder(-950);
    }

    @Override
    protected View onCreateView(ViewGroup parent) {
        Context context = getContext();
        LinearLayout card = new LinearLayout(context);
        card.setOrientation(LinearLayout.VERTICAL);

        LinearLayout head = new LinearLayout(context);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        ImageView bang = new ImageView(context);
        bang.setId(android.R.id.icon);
        bang.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int size = SettingsUi.dp(context, 24);
        LinearLayout.LayoutParams bangRoom = new LinearLayout.LayoutParams(size, size);
        bangRoom.setMarginEnd(SettingsUi.dp(context, 12));
        head.addView(bang, bangRoom);
        TextView title = new TextView(context);
        title.setId(android.R.id.title);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        // The card's end padding leaves room for the button's own, so the words keep the rest of it.
        int rest = SettingsUi.dp(context, SettingsHeader.SIDE_DP - END_PADDING_DP);
        LinearLayout.LayoutParams titleRoom =
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        titleRoom.setMarginEnd(rest);
        head.addView(title, titleRoom);
        card.addView(head);

        TextView summary = new TextView(context);
        summary.setId(android.R.id.summary);
        summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        summary.setLineSpacing(0, 1.15f);
        LinearLayout.LayoutParams summaryRoom = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        summaryRoom.topMargin = SettingsUi.dp(context, 6);
        summaryRoom.setMarginEnd(rest);
        card.addView(summary, summaryRoom);

        // See them and Got it share a line at the card's end, so the card stays short enough for
        // the main page's first screen; a language too long for one line moves Got it down
        // instead of cutting it.
        ActionRow actions = new ActionRow(context);
        if (see != null) actions.addView(textButton(context, SEE_TAG, see));
        actions.addView(textButton(context, BUTTON_TAG, () -> {
            if (dismiss != null) dismiss.run();
        }));
        LinearLayout.LayoutParams actionsRoom = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        actionsRoom.topMargin = SettingsUi.dp(context, 2);
        card.addView(actions, actionsRoom);
        return card;
    }

    /**
     * The card's buttons at its end, a line at a time: a button that doesn't fit after the ones
     * before it starts the next line, and each line sits against the card's end, as HushGram's two
     * notice buttons do. Mirrors for right-to-left languages. After Hushfeed's ActionRow.
     */
    static final class ActionRow extends ViewGroup {
        ActionRow(Context context) {
            super(context);
        }

        @Override
        protected void onMeasure(int widthSpec, int heightSpec) {
            boolean bounded = MeasureSpec.getMode(widthSpec) != MeasureSpec.UNSPECIFIED;
            int room = MeasureSpec.getSize(widthSpec);
            int childWidth = bounded
                    ? MeasureSpec.makeMeasureSpec(room, MeasureSpec.AT_MOST)
                    : MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
            int childHeight = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED);
            int x = 0;
            int lineHeight = 0;
            int height = 0;
            int widest = 0;
            for (int i = 0; i < getChildCount(); i++) {
                View child = getChildAt(i);
                if (child.getVisibility() == GONE) continue;
                child.measure(childWidth, childHeight);
                int width = child.getMeasuredWidth();
                if (x > 0 && bounded && x + width > room) {
                    height += lineHeight;
                    x = 0;
                    lineHeight = 0;
                }
                x += width;
                widest = Math.max(widest, x);
                lineHeight = Math.max(lineHeight, child.getMeasuredHeight());
            }
            setMeasuredDimension(resolveSize(widest, widthSpec), resolveSize(height + lineHeight, heightSpec));
        }

        @Override
        protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
            int room = right - left;
            boolean rtl = getLayoutDirection() == LAYOUT_DIRECTION_RTL;
            int first = 0;
            int y = 0;
            while (first < getChildCount()) {
                // The buttons that fit on this line, then the line laid against the end.
                int used = 0;
                int lineHeight = 0;
                int end = first;
                while (end < getChildCount()) {
                    View child = getChildAt(end);
                    if (child.getVisibility() != GONE) {
                        int width = child.getMeasuredWidth();
                        if (used > 0 && used + width > room) break;
                        used += width;
                        lineHeight = Math.max(lineHeight, child.getMeasuredHeight());
                    }
                    end++;
                }
                int start = Math.max(0, room - used);
                for (int i = first; i < end; i++) {
                    View child = getChildAt(i);
                    if (child.getVisibility() == GONE) continue;
                    int width = child.getMeasuredWidth();
                    int childLeft = rtl ? room - start - width : start;
                    child.layout(childLeft, y, childLeft + width, y + child.getMeasuredHeight());
                    start += width;
                }
                y += lineHeight;
                first = end;
            }
        }
    }

    /** A text button on the card, as tall as a touch target, read out as a button. */
    private static Button textButton(Context context, String tag, Runnable action) {
        Button button = new Button(context);
        button.setTag(tag);
        button.setAllCaps(false);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setMinHeight(SettingsUi.dp(context, 48));
        button.setMinimumHeight(SettingsUi.dp(context, 48));
        button.setMinWidth(SettingsUi.dp(context, 64));
        button.setMinimumWidth(SettingsUi.dp(context, 64));
        button.setPadding(SettingsUi.dp(context, 12), 0, SettingsUi.dp(context, 12), 0);
        button.setStateListAnimator(null);
        button.setOnClickListener(view -> action.run());
        return button;
    }

    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        Context context = getContext();
        ScreenColors colors = ScreenColors.current();
        int side = SettingsUi.dp(context, ScreenColors.CARD_SIDE_DP);
        // A card like the groups under it: the raised grey, no outline of its own.
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(colors.card);
        surface.setCornerRadius(SettingsUi.dp(context, ScreenColors.CARD_RADIUS_DP));
        view.setBackground(new InsetDrawable(surface, side, SettingsUi.dp(context, 4), side, SettingsUi.dp(context, 8)));
        int inside = SettingsUi.dp(context, SettingsHeader.SIDE_DP);
        view.setPaddingRelative(inside, SettingsUi.dp(context, 18), SettingsUi.dp(context, END_PADDING_DP),
                SettingsUi.dp(context, 10));
        int red = RowMarks.red(colors);
        ImageView bang = view.findViewById(android.R.id.icon);
        if (bang != null) {
            bang.setImageDrawable(new RowMarks.Bang(red, SettingsUi.dp(context, 24)));
            // Preference's own bind hides android.R.id.icon when the row has no icon of its own,
            // which left the card without its red ! on the S22.
            bang.setVisibility(View.VISIBLE);
        }
        TextView title = view.findViewById(android.R.id.title);
        if (title != null) {
            title.setText(getTitle());
            title.setTextColor(colors.title);
            if (android.os.Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
        }
        TextView summary = view.findViewById(android.R.id.summary);
        if (summary != null) {
            summary.setText(redMarks(getSummary(), red));
            summary.setTextColor(colors.summary);
            summary.setVisibility(TextUtils.isEmpty(getSummary()) ? View.GONE : View.VISIBLE);
        }
        paint(view.findViewWithTag(SEE_TAG), L10n.t(context, SEE_THEM), colors);
        paint(view.findViewWithTag(BUTTON_TAG), L10n.t(context, GOT_IT), colors);
    }

    /** A card button's words in the accent, pressed in a rounded ripple. */
    private static void paint(View found, String text, ScreenColors colors) {
        if (!(found instanceof Button)) return;
        Button button = (Button) found;
        button.setText(text);
        button.setTextColor(colors.accent);
        GradientDrawable press = new GradientDrawable();
        press.setColor(0xFFFFFFFF);
        press.setCornerRadius(SettingsUi.dp(button.getContext(), 12));
        button.setBackground(new RippleDrawable(ScreenColors.interactionRipple(colors.accent), null, press));
    }

    /**
     * [text] with each "!" in it red and bold, the way the switches show it, so "Switches with a
     * red !" points at a mark the reader can see. Every translation keeps the "!" as the mark.
     */
    static CharSequence redMarks(CharSequence text, int red) {
        if (text == null) return null;
        android.text.SpannableString marked = new android.text.SpannableString(text);
        for (int at = 0; at < text.length(); at++) {
            if (text.charAt(at) != '!') continue;
            marked.setSpan(new android.text.style.ForegroundColorSpan(red), at, at + 1,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            marked.setSpan(new android.text.style.StyleSpan(Typeface.BOLD), at, at + 1,
                    android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return marked;
    }
}
