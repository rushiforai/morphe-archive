/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.extension.syncforreddit.subreddit;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Outline;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

import app.mix.extension.syncforreddit.SyncTheme;
import app.mix.extension.syncforreddit.web.WebImages;

/** The label and the equally sized cards of {@link HighlightsRow}. */
final class HighlightCards {
    private static final int MARGIN_DP = 12;
    private static final int GAP_DP = 8;
    private static final int LABEL_DP = 28;
    private static final int CARD_DP = 84;
    private static final int PICTURE_DP = 60;
    /** Leaves part of the next card in view, which shows that the row scrolls. */
    private static final float WIDTH = .74f;
    private static final int FILL_ALPHA = 0x14000000;
    private static final int PRESSED_ALPHA = 0x20000000;

    private HighlightCards() {
    }

    static int height(Context context) {
        return dp(context, LABEL_DP + CARD_DP + GAP_DP);
    }

    static View create(Context context, List<Highlight> highlights) {
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        TextView label = label(context);
        updateLabel(label, highlights);
        column.addView(label, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(context, LABEL_DP)));

        LinearLayout cards = new LinearLayout(context);
        cards.setPadding(dp(context, MARGIN_DP), 0, dp(context, MARGIN_DP - GAP_DP), 0);
        int available = context.getResources().getDisplayMetrics().widthPixels - 2 * dp(context, MARGIN_DP);
        int width = highlights.size() == 1 ? available : Math.min(dp(context, 320), Math.round(available * WIDTH));
        for (Highlight highlight : highlights) {
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, dp(context, CARD_DP));
            params.rightMargin = dp(context, GAP_DP);
            cards.addView(card(context, highlight, () -> updateLabel(label, highlights)), params);
        }
        HorizontalScrollView scroll = new HorizontalScrollView(context) {
            /** As in Sync's chip row, the swipe that closes the screen only works from the first card. */
            @Override
            public boolean onInterceptTouchEvent(MotionEvent event) {
                if (event.getActionMasked() == MotionEvent.ACTION_DOWN && canScrollHorizontally(-1)) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                return super.onInterceptTouchEvent(event);
            }
        };
        scroll.setHorizontalScrollBarEnabled(false);
        scroll.addView(cards);
        column.addView(scroll);
        return column;
    }

    /** Counts the new ones, as some of them may be out of view. */
    private static void updateLabel(TextView label, List<Highlight> highlights) {
        int count = 0;
        for (Highlight highlight : highlights) if (Highlights.isNew(highlight)) count++;
        SpannableStringBuilder text = new SpannableStringBuilder("Highlights");
        if (count > 0) {
            text.append("  •  ");
            int start = text.length();
            text.append(String.valueOf(count)).append(" new");
            text.setSpan(new ForegroundColorSpan(SyncTheme.accent()), start, text.length(), 0);
        }
        label.setText(text);
    }

    private static TextView label(Context context) {
        TextView label = text(context, "", 13, true, 1);
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        label.setGravity(Gravity.CENTER_VERTICAL);
        label.setPadding(dp(context, MARGIN_DP + 2), 0, dp(context, MARGIN_DP), 0);
        return label;
    }

    private static View card(Context context, Highlight highlight, Runnable opened) {
        int color = SyncTheme.text(context, false) & 0xFFFFFF;
        GradientDrawable fill = new GradientDrawable();
        fill.setColor(FILL_ALPHA | color);
        fill.setCornerRadius(dp(context, 12));
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(0xFFFFFFFF);
        mask.setCornerRadius(dp(context, 12));

        LinearLayout card = new LinearLayout(context);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(context, 12), 0, dp(context, 12), 0);
        card.setBackground(new RippleDrawable(ColorStateList.valueOf(PRESSED_ALPHA | color), fill, mask));
        TextView badge = badge(context);
        badge.setVisibility(Highlights.isNew(highlight) ? View.VISIBLE : View.GONE);
        card.setOnClickListener(view -> {
            Highlights.open(highlight);
            badge.setVisibility(View.GONE);
            opened.run();
            open(context, highlight);
        });

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.addView(text(context, highlight.title, 14, false, 2));
        LinearLayout details = new LinearLayout(context);
        details.setGravity(Gravity.CENTER_VERTICAL);
        details.setPadding(0, dp(context, 5), 0, 0);
        LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        badgeParams.rightMargin = dp(context, 6);
        details.addView(badge, badgeParams);
        details.addView(text(context, age(highlight.createdAt), 12, true, 1));
        addCount(details, "ic_keyboard_arrow_up_white_24dp", 16, highlight.score);
        addCount(details, "comment_outline", 12, highlight.comments);
        texts.addView(details);
        card.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));

        if (highlight.thumbnail != null) {
            ImageView picture = new ImageView(context);
            picture.setScaleType(ImageView.ScaleType.CENTER_CROP);
            GradientDrawable empty = new GradientDrawable();
            empty.setColor(FILL_ALPHA | color);
            picture.setBackground(empty);
            picture.setClipToOutline(true);
            picture.setOutlineProvider(new ViewOutlineProvider() {
                @Override
                public void getOutline(View view, Outline outline) {
                    outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), dp(context, 8));
                }
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    dp(context, PICTURE_DP), dp(context, PICTURE_DP));
            params.leftMargin = dp(context, 10);
            card.addView(picture, params);
            WebImages.load(highlight.thumbnail, dp(context, PICTURE_DP), picture);
        }
        return card;
    }

    private static void open(Context context, Highlight highlight) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.reddit.com/comments/" + highlight.id)).setPackage(context.getPackageName()));
        } catch (ActivityNotFoundException error) {
            Log.w("MixSync", "Highlight not opened");
        }
    }

    /** Adds a count behind the icon Sync's own post buttons use for it. */
    private static void addCount(LinearLayout details, String icon, int sizeDp, int value) {
        Context context = details.getContext();
        ImageView image = new ImageView(context);
        image.setImageResource(context.getResources().getIdentifier(
                icon, "drawable", context.getPackageName()));
        image.setColorFilter(SyncTheme.text(context, true));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dp(context, sizeDp), dp(context, sizeDp));
        // The arrow has more empty space around it than the comment icon, which its larger size makes up for.
        int inset = (sizeDp - 12) / 2;
        params.leftMargin = dp(context, 10 - inset);
        params.rightMargin = dp(context, 3 - inset);
        details.addView(image, params);
        details.addView(text(context, count(value), 12, true, 1));
    }

    private static TextView badge(Context context) {
        TextView badge = text(context, "New", 10, false, 1);
        badge.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        badge.setTextColor(SyncTheme.background());
        badge.setPadding(dp(context, 6), dp(context, 1), dp(context, 6), dp(context, 1));
        GradientDrawable pill = new GradientDrawable();
        pill.setColor(SyncTheme.accent());
        pill.setCornerRadius(dp(context, 8));
        badge.setBackground(pill);
        return badge;
    }

    private static String age(long createdAt) {
        long minutes = Math.max(1, (System.currentTimeMillis() - createdAt) / 60_000);
        if (minutes < 60) return minutes + "m";
        if (minutes < 24 * 60) return minutes / 60 + "h";
        long days = minutes / (24 * 60);
        return days < 365 ? days + "d" : days / 365 + "y";
    }

    private static String count(int value) {
        if (Math.abs(value) < 1000) return String.valueOf(value);
        return String.format(Locale.US, "%.1fk", value / 1000f).replace(".0k", "k");
    }

    private static TextView text(Context context, String value, float size, boolean secondary, int lines) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setMaxLines(lines);
        view.setEllipsize(TextUtils.TruncateAt.END);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        view.setTextColor(SyncTheme.text(context, secondary));
        return view;
    }

    private static int dp(Context context, float value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                context.getResources().getDisplayMetrics()));
    }
}
