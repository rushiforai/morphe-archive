package io.github.jordanwoodson.extension.shared.twitch;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import io.github.jordanwoodson.extension.shared.Guarded;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.settings.Settings;

/**
 * Favorite emotes (switch {@code emotes_favorites}) in the card Twitch opens for one of its own emotes in chat: a row
 * under Twitch's last one that adds the emote to the favorites or removes it. An emote that needs a subscription the
 * viewer doesn't have gets no row, because the picker couldn't send it, unless it is a favorite already.
 */
@SuppressWarnings({"unused", "rawtypes"})
public final class TwitchEmoteCard {
    private static final String ROW = "lurk_emote_card_favorite";

    private TwitchEmoteCard() { }

    /** Injection point: the card is about to draw {@code state} (loading, failed or an emote) in {@code content}'s parent. */
    public static void shown(View content, Object state) {
        Guarded.run("emote card", () -> show(content, state));
    }

    private static void show(View content, Object state) {
        if (content == null || !(content.getParent() instanceof FrameLayout)) return;
        FrameLayout card = (FrameLayout) content.getParent();
        TextView row = card.findViewWithTag(ROW);
        Object emote = Settings.isEnabled(TwitchEmoteFavorites.KEY) ? emote(state) : null;
        String id = emote == null ? null : id(emote);
        String code = emote == null ? null : code(emote);
        Object asset = emote == null ? null : asset(emote);
        if (id == null || id.isEmpty() || code == null || code.isEmpty() || !(asset instanceof Enum)
                || !TwitchEmoteFavorites.contains(id) && needsSubscription(emote) && !subscribed(state)) {
            if (row != null) {
                card.removeView(row);
                bottomMargin(content, 0);
            }
            return;
        }
        if (row == null) {
            row = row(content);
            card.addView(row, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM));
            // The card is as tall as its content with the margin, which is where the row goes.
            row.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED);
            bottomMargin(content, row.getMeasuredHeight());
        }
        TextView button = row;
        String assetName = ((Enum) asset).name();
        label(button, id);
        button.setOnClickListener(view -> Guarded.run("emote card: favorite", () -> {
            TwitchEmoteFavorites.change(view.getContext(), id, code, assetName, "OTHER");
            label(button, id);
        }));
    }

    /** A row that looks like Twitch's Report row: its text size, font, paddings and icon size, in the emote name's color. */
    private static TextView row(View content) {
        Context context = content.getContext();
        TextView row = new TextView(context);
        row.setTag(ROW);
        row.setSingleLine();
        row.setEllipsize(TextUtils.TruncateAt.END);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        View name = find(content, "emote_name");
        if (name instanceof TextView) row.setTextColor(((TextView) name).getCurrentTextColor());
        View text = find(content, "report_text");
        if (text instanceof TextView) {
            row.setTextSize(TypedValue.COMPLEX_UNIT_PX, ((TextView) text).getTextSize());
            row.setTypeface(((TextView) text).getTypeface());
        } else {
            row.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        }
        View icon = find(content, "report_icon");
        View report = find(content, "report_button");
        int vertical = report == null ? dp(context, 12) : report.getPaddingTop();
        row.setPaddingRelative(icon == null ? dp(context, 16) : start(icon), vertical, dp(context, 16), vertical);
        row.setCompoundDrawablePadding(text == null ? dp(context, 32) : start(text));
        TypedValue pressed = new TypedValue();
        if (context.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, pressed, true) && pressed.resourceId != 0) {
            row.setBackgroundResource(pressed.resourceId);
        }
        Drawable drawn = icon instanceof ImageView ? ((ImageView) icon).getDrawable() : null;
        int size = drawn == null || drawn.getIntrinsicWidth() <= 0 ? dp(context, 24) : drawn.getIntrinsicWidth();
        row.setCompoundDrawablesRelative(star(row, size, false), null, null, null);
        return row;
    }

    private static void label(TextView row, String id) {
        boolean favorite = TwitchEmoteFavorites.contains(id);
        row.setText(favorite ? Strings.t("Remove from favorites") : Strings.t("Add to favorites"));
        Drawable old = row.getCompoundDrawablesRelative()[0];
        row.setCompoundDrawablesRelative(star(row, old == null ? dp(row.getContext(), 24) : old.getBounds().width(), favorite),
                null, null, null);
    }

    private static Drawable star(TextView row, int size, boolean filled) {
        Drawable star = new TwitchChatInfo.StarIcon(row.getCurrentTextColor(), dp(row.getContext(), 2), filled);
        star.setBounds(0, 0, size, size);
        return star;
    }

    private static void bottomMargin(View content, int margin) {
        ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) content.getLayoutParams();
        params.bottomMargin = margin;
        content.setLayoutParams(params);
    }

    private static int start(View view) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        return params instanceof ViewGroup.MarginLayoutParams ? ((ViewGroup.MarginLayoutParams) params).getMarginStart() : 0;
    }

    private static View find(View root, String name) {
        int id = root.getResources().getIdentifier(name, "id", root.getContext().getPackageName());
        return id == 0 ? null : root.findViewById(id);
    }

    private static int dp(Context context, int value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    // ---------------------------------------------------------------------------------------------
    // Bridges, filled at patch time

    /** Replaced at patch time: the emote of a loaded card's state, or null while it loads and when it failed. */
    static Object emote(Object state) {
        return null;
    }

    /** Replaced at patch time: a card emote's ID. */
    static String id(Object emote) {
        return null;
    }

    /** Replaced at patch time: a card emote's code. */
    static String code(Object emote) {
        return null;
    }

    /** Replaced at patch time: a card emote's asset type (an enum: STATIC, ANIMATED). */
    static Object asset(Object emote) {
        return null;
    }

    /** Replaced at patch time: whether a card emote is a channel's subscriber emote. */
    static boolean needsSubscription(Object emote) {
        return false;
    }

    /** Replaced at patch time: whether a loaded card's viewer has the subscription the emote needs. */
    static boolean subscribed(Object state) {
        return false;
    }
}
