/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at 837bac40e (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * The 52 by 32 dp pill switch follows HushGram's settings screen
 * (https://github.com/SysAdminDoc/HushGram).
 */
package app.morphe.extension.hushthreads.settings;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Build;
import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceGroup;
import android.preference.TwoStatePreference;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import app.morphe.extension.shared.L10n;

import app.morphe.extension.shared.settings.preference.ImmediateAction;

/**
 * The colours of the HushThreads screen, its rows and its dialogs: a black page with the neutral
 * grey cards Threads draws its own dark screens in, and the logo's blue for section titles,
 * switches and actions, whatever the host activity's theme is. Every pair meets WCAG 2.2 AA, which
 * ScreenColorsTest works out.
 */
final class ScreenColors {
    /** The page, behind the title bar and every row. */
    final int background;
    /** A dialog's surface. */
    final int dialog;
    /** Row and dialog titles, the title bar and its back arrow. */
    final int title;
    /** Row summaries and a dialog's message. */
    final int summary;
    /** The placeholder of an empty field, quieter than a summary and still 4.5:1 on every surface. */
    final int hint;
    /** Section titles, row icons and the edge of whatever has the focus. */
    final int heading;
    /** A switch that's on, and the filled button of a dialog. */
    final int accent;
    /** A switch that's off: its track, which its lighter knob reads on at 3:1. */
    final int switchOff;
    /** The track of a switch that's on: a green the white knob reads on at 3.4:1. */
    final int switchOn;
    /** The hairline between two rows of one card, and the pinned chips' lower edge. */
    final int divider;
    /** The red of the ! a switch Meta can see wears, and its line. */
    final int danger;
    /** Rows, the search box and choice cards, and their edge. */
    final int card;
    final int outline;
    /** Text on the filled primary dialog action. */
    final int onAccent;

    /** The one palette the screen is drawn in. */
    static final ScreenColors DEFAULT = new ScreenColors();

    /** The framework theme rows and dialogs are built with, so what this class doesn't paint still reads. */
    static final int THEME = android.R.style.Theme_Material_NoActionBar;

    /**
     * Corner radii in dp: a small mark inside a control, a button or field, and a dialog or a card
     * that holds others.
     */
    static final int INNER_RADIUS = 4;
    static final int ELEMENT_RADIUS = 8;
    static final int CONTAINER_RADIUS = 12;

    private ScreenColors() {
        // WCAG 2.2 ratios on the black page, its card and the dialog, measured 2026-12-28.
        background = Color.BLACK;
        // The 2026-12-28 redesign's neutral greys: cards just raised enough off the black page
        // to show the groups, and a dialog one step above them.
        card = 0xFF121214;
        dialog = 0xFF18181B;
        // 19.29 on the page, 17.18 on the card, 16.27 on the dialog.
        title = 0xFFF5F5F7;
        // 8.16, 7.27, 6.89.
        summary = 0xFFA1A1A6;
        // 5.74 on the card, 5.43 on the dialog.
        hint = 0xFF8E8E93;
        // 8.58 on the page, 7.65 on the card, 7.24 on the dialog.
        heading = 0xFF6AA7FF;
        // 3.86 on the card, 3.65 on the dialog; white reads on it at 4.85.
        accent = 0xFF236BE7;
        // 3.97 on the card, 4.46 on the page; the light grey knob reads on it at 3.4.
        switchOff = 0xFF737379;
        // 5.45 on the card; the white knob reads on it at 3.4.
        switchOn = 0xFF2E9E4C;
        divider = 0xFF2A2A2D;
        // 5.90 on the card, 6.62 on the page.
        danger = 0xFFFF5449;
        // 1.34 on the card: an edge, not a control's boundary. A focused row's outline is the
        // heading, 7.65.
        outline = 0xFF2C2C2E;
        onAccent = Color.WHITE;
    }

    /**
     * The thumb of a switch that's off, read against its track: the white that fills the on thumb
     * clears the 3:1 a control's state needs there.
     */
    int offThumb() {
        return 0xFFD9D9DE;
    }

    /**
     * [color], at Material's 38% on a disabled row. A plain colour replaced the theme's own
     * disabled state, so a row that ignored taps, such as Import while an export runs, looked
     * the same as one that would take them.
     */
    static ColorStateList dimmedWhenDisabled(int color) {
        int dimmed = (color & 0x00FFFFFF) | 0x61000000;
        return new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}}, new int[]{dimmed, color});
    }

    /**
     * [color] for a disabled row's title, at 60% (the 2026-12-28 redesign): at 38% the title read
     * dimmer than the line under it, so a resting row's order turned upside down.
     */
    static ColorStateList titleWhenDisabled(int color) {
        int dimmed = (color & 0x00FFFFFF) | 0x99000000;
        return new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}}, new int[]{dimmed, color});
    }

    /**
     * [color] for a disabled row's summary, at 75%: that line is where a greyed-out row says what
     * to turn on first, and at 38% it read at about 2:1 on the card.
     */
    static ColorStateList summaryWhenDisabled(int color) {
        int dimmed = (color & 0x00FFFFFF) | 0xBF000000;
        return new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}}, new int[]{dimmed, color});
    }

    /**
     * The text of a dialog's outlined actions, such as Cancel. The accent reads at 3.1:1 on the
     * dialog, under the 4.5:1 text needs, so these take the heading colour.
     */
    int secondaryActionText() {
        return heading;
    }

    /** A row's title and summary, its switch if it has one, and its chevron if a tap opens something. */
    void paintRow(View row, Preference preference) {
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) {
            title.setTextColor(titleWhenDisabled(this.title));
            // Reset to defaults is the page's own action: its name alone, in the heading blue.
            if (SettingsNavigation.RESET.equals(preference.getKey())) title.setTextColor(dimmedWhenDisabled(heading));
            // Every row's name in one regular weight, on the main page and a category's alike.
            title.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            if (title.getParent() instanceof View) {
                View text = (View) title.getParent();
                text.setPadding(0, 0, 0, 0);
                text.setMinimumHeight(0);
            }
        }
        TextView summary = row.findViewById(android.R.id.summary);
        if (summary != null) {
            summary.setTextColor(summaryWhenDisabled(this.summary));
            summary.setLineSpacing(0, 1);
            summary.setPaddingRelative(0, dp(row, 2), 0, 0);
            // A greyed-out switch names the one to turn on first in place of its description, which
            // stays behind its "?".
            if (!preference.isEnabled()) {
                CharSequence line = restingLine(preference);
                if (line != null && line != preference.getSummary()) summary.setText(line);
            }
            // Greyed-out rows in a card that rest for the same reason say it once, on the first. A row
            // of choices among them shows its value instead, which valueAtEnd puts at the end.
            if (!preference.isEnabled() && sameReasonAsAbove(preference)) {
                CharSequence value = restingValue(preference);
                if (TextUtils.isEmpty(value)) summary.setVisibility(View.GONE);
                else summary.setText(value);
            }
        }
        View widget = row.findViewById(android.R.id.switch_widget);
        if (widget instanceof Switch) {
            int[][] states = {{-android.R.attr.state_enabled, android.R.attr.state_checked},
                    {-android.R.attr.state_enabled}, {android.R.attr.state_checked}, {}};
            Switch toggle = (Switch) widget;
            // A round knob in a 52 by 32 pill: green under a white knob while on, grey under a
            // lighter one while off.
            toggle.setThumbDrawable(pillThumb(row));
            toggle.setTrackDrawable(pillTrack(row));
            toggle.setSwitchMinWidth(dp(row, TRACK_WIDTH_DP));
            toggle.setSplitTrack(false);
            toggle.setThumbTintList(new ColorStateList(states, new int[]{half(onAccent), half(offThumb()), onAccent, offThumb()}));
            toggle.setTrackTintList(new ColorStateList(states, new int[]{half(switchOn), half(switchOff), switchOn, switchOff}));
            // Long titles use the whole column, with the switch beside the line under them, or at
            // the end of the name's line when nothing shows under it (placeSwitch).
            ViewGroup frame = row.findViewById(android.R.id.widget_frame);
            if (title != null && summary != null && title.getParent() instanceof android.widget.RelativeLayout
                    && frame != null && frame.getParent() != title.getParent()) {
                android.widget.RelativeLayout column = (android.widget.RelativeLayout) title.getParent();
                ((ViewGroup) frame.getParent()).removeView(frame);
                android.widget.RelativeLayout.LayoutParams place = new android.widget.RelativeLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                place.addRule(android.widget.RelativeLayout.ALIGN_PARENT_END);
                place.addRule(android.widget.RelativeLayout.BELOW, android.R.id.title);
                place.topMargin = dp(row, 4);
                column.addView(frame, place);
                android.widget.RelativeLayout.LayoutParams description =
                        (android.widget.RelativeLayout.LayoutParams) summary.getLayoutParams();
                // The pill and the same gap a name keeps from it (SWITCH_ROOM_DP): a long greyed-out
                // reason ran right up to the switch with the pill's width alone.
                description.setMarginEnd(dp(row, SWITCH_ROOM_DP));
                summary.setLayoutParams(description);
            }
        }
        paintChevron(row, preference);
        ImageView icon = row.findViewById(android.R.id.icon);
        // Decoration: the row's title already says what it is, so a screen reader skips the icon.
        if (icon != null) icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        View iconFrame = icon != null && icon.getParent() instanceof ViewGroup && icon.getParent() != row
                ? (View) icon.getParent() : null;
        if (icon != null && preference.getIcon() != null && leadsWithGlyph(preference)) {
            // The main page's rows lead with their glyph alone, in the summary's grey: the colored
            // tiles they wore made a column of badges down the page. The grid view keeps its tiles.
            ViewGroup.LayoutParams imageSize = icon.getLayoutParams();
            imageSize.width = dp(row, GLYPH_DP);
            imageSize.height = dp(row, GLYPH_DP);
            icon.setLayoutParams(imageSize);
            icon.setPadding(0, 0, 0, 0);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setImageTintList(dimmedWhenDisabled(this.summary));
            icon.setBackground(null);
            icon.setImageAlpha(0xFF);
            if (iconFrame != null) {
                iconFrame.setPaddingRelative(0, 0, dp(row, 16), 0);
                iconFrame.setMinimumWidth(0);
                ViewGroup.LayoutParams frameSize = iconFrame.getLayoutParams();
                frameSize.width = dp(row, GLYPH_DP + 16);
                iconFrame.setLayoutParams(frameSize);
            }
        } else if (iconFrame != null && iconFrame.getId() == android.R.id.icon_frame) {
            // A category's rows start with their names. Gone, not invisible, so the text takes the
            // room; Preference shows the frame again when it binds a row with an icon.
            iconFrame.setVisibility(View.GONE);
        } else if (icon != null) {
            icon.setVisibility(View.GONE);
        }
        paintSurface(row, preference);
        // Last, once the reason has settled what the summary holds.
        valueAtEnd(row, preference);
    }

    /**
     * The card a row stands on, first or last of its section's card as the preference model has
     * it. A page that hides some of a section's rows paints them again with the rows it shows.
     */
    void paintSurface(View row, Preference preference) {
        PreferenceGroup parent = preference.getParent();
        boolean grouped = parent instanceof PreferenceCategory;
        boolean first = !grouped || parent.getPreference(0) == preference;
        boolean last = !grouped || parent.getPreference(parent.getPreferenceCount() - 1) == preference;
        paintSurface(row, preference, first, last);
    }

    /** {@link #paintSurface(View, Preference, boolean, boolean, boolean)} for a row a section doesn't hold, on the page itself. */
    void paintSurface(View row, Preference preference, boolean first, boolean last) {
        paintSurface(row, preference, first, last, !(preference.getParent() instanceof PreferenceCategory));
    }

    /**
     * Group boundaries follow the visible rows, including a filtered search result. A row on the
     * page itself ([overview]) runs edge to edge with square corners and its side and top strokes
     * pushed a dp off its bounds, so the page has no hairline down either edge and one between
     * rows. A section's rows share one card, inset 16 dp, rounded at its top and bottom, with
     * 6 dp more room above its first row and below its last. The card's height is the row's: its
     * text wraps at any font size and the row grows to fit.
     */
    void paintSurface(View row, Preference preference, boolean first, boolean last, boolean overview) {
        float top = dp(row, first ? CARD_RADIUS_DP : JOIN_RADIUS_DP);
        float bottom = dp(row, last ? CARD_RADIUS_DP : JOIN_RADIUS_DP);
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(card);
        // The card's own color until focus outlines the row. Dimmed with a greyed-out row, the
        // half of the stroke outside the fill let the black page through as a seam.
        surface.setStroke(dp(row, 1), preference.isSelectable() ? rowOutline() : ColorStateList.valueOf(card));
        surface.setCornerRadii(new float[]{top, top, top, top, bottom, bottom, bottom, bottom});
        // Cards keep clear of both screen edges, so no stroke runs along one.
        int side = dp(row, CARD_SIDE_DP);
        int above = first ? 6 : 0;
        int below = last ? 6 : 0;
        Drawable inset = new InsetDrawable(surface, side, dp(row, above), side, dp(row, below));
        row.setBackground(preference.isSelectable()
                ? new RippleDrawable(interactionRipple(heading), inset, null).mutate() : inset);
        // Explicit padding after the inset background prevents its padding from moving the text.
        int horizontal = CARD_SIDE_DP + CARD_TEXT_DP;
        int vertical = overview ? 8 : 10;
        row.setPaddingRelative(dp(row, horizontal), dp(row, vertical + above),
                dp(row, horizontal), dp(row, vertical + below));
        if (row instanceof LinearLayout && ((LinearLayout) row).getOrientation() == LinearLayout.HORIZONTAL) {
            ViewGroup parts = (ViewGroup) row;
            for (int index = 0; index < parts.getChildCount(); index++) {
                ViewGroup.LayoutParams place = parts.getChildAt(index).getLayoutParams();
                if (!(place instanceof ViewGroup.MarginLayoutParams)) continue;
                ((ViewGroup.MarginLayoutParams) place).topMargin = 0;
                ((ViewGroup.MarginLayoutParams) place).bottomMargin = 0;
                parts.getChildAt(index).setLayoutParams(place);
            }
        }
        row.setMinimumHeight(dp(row, ROW_MIN_DP + above + below));
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) title.setTextSize(TypedValue.COMPLEX_UNIT_SP, TITLE_SP);
        TextView summary = row.findViewById(android.R.id.summary);
        if (summary != null) summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, SUMMARY_SP);
        // Two rows of one card meet at a hairline that starts where the text does.
        if (first) {
            row.setForeground(null);
        } else {
            int lead = 0;
            View icon = row.findViewById(android.R.id.icon);
            if (icon != null && icon.getParent() instanceof View) {
                View frame = (View) icon.getParent();
                ViewGroup.LayoutParams size = frame.getLayoutParams();
                if (frame.getVisibility() == View.VISIBLE && size != null && size.width > 0) lead = size.width;
            }
            // It stops as far in from the card's other edge, so it never runs into the card's side.
            row.setForeground(new Hairline(divider, row.getPaddingStart() + lead,
                    dp(row, CARD_SIDE_DP + CARD_TEXT_DP), Math.max(1, dp(row, 1) / 2)));
        }
    }

    /**
     * A card row's edge: the card's own color until focus outlines it. A greyed-out row keeps that
     * color too, so it meets its neighbors without a seam.
     */
    ColorStateList rowOutline() {
        return interactionOutline(card, heading, card);
    }

    /** A section label's size, and how far it keeps from the screen's side: just in from the card's edge. */
    static final int LABEL_SP = 15;
    static final int LABEL_SIDE_DP = ScreenColors.CARD_SIDE_DP + 4;
    /** A label's room over it and under it, before the card's own 6 dp edge. */
    static final int LABEL_ABOVE_DP = 14;
    static final int LABEL_BELOW_DP = 4;

    /**
     * A group's name over its card: a quiet grey label in sentence case outside any card (the
     * 2026-12-28 redesign; small capitals before that).
     */
    void paintGroupLabel(View row) {
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) paintLabelText(title);
        row.setBackground(null);
        row.setForeground(null);
        row.setPaddingRelative(dp(row, LABEL_SIDE_DP), dp(row, LABEL_ABOVE_DP), dp(row, LABEL_SIDE_DP),
                dp(row, LABEL_BELOW_DP));
        row.setMinimumHeight(0);
    }

    private void paintLabelText(TextView title) {
        title.setTextColor(summary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_SP);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setLetterSpacing(0);
        title.setAllCaps(false);
    }

    /** The main page's glyphs, drawn in the summary grey with no tile behind them. */
    static final int GLYPH_DP = 22;

    /**
     * Whether [preference]'s row starts with a glyph: the main page's own rows do, and the ones the
     * grid view draws as colored tiles. A category's rows start with their names (2026-12-28).
     */
    static boolean leadsWithGlyph(Preference preference) {
        return CategoryTiles.color(preference) != 0 || !(preference.getParent() instanceof PreferenceCategory);
    }

    /**
     * What a greyed-out switch says under its title: "Turn on X first." for the switch it waits on
     * (the 2026-12-28 review: a resting row showed its whole description and never said why it
     * rested). The summary itself, the same object, for a row that's on or waits on no switch found.
     */
    @Nullable
    static CharSequence restingLine(Preference preference) {
        CharSequence summary = preference.getSummary();
        if (preference.isEnabled() || !(preference instanceof TwoStatePreference)) return summary;
        CharSequence waitsOn = offSwitchAbove(preference, 0);
        return waitsOn == null ? summary : L10n.f("Turn on %s first.", L10n.isolate(waitsOn));
    }

    /** The title of the switch [preference] waits on that is off, looking up past one that rests itself. */
    @Nullable
    private static CharSequence offSwitchAbove(Preference preference, int depth) {
        String key = preference.getDependency();
        if (depth > 4 || key == null || preference.getPreferenceManager() == null) return null;
        Preference parent = preference.getPreferenceManager().findPreference(key);
        if (!(parent instanceof TwoStatePreference) || TextUtils.isEmpty(parent.getTitle())) return null;
        if (!((TwoStatePreference) parent).isChecked()) return parent.getTitle();
        return parent.isEnabled() ? null : offSwitchAbove(parent, depth + 1);
    }

    /** The value a greyed-out row of choices still holds, or null for any other row. */
    @Nullable
    static CharSequence restingValue(Preference preference) {
        return preference instanceof ListPreference ? ((ListPreference) preference).getEntry() : null;
    }

    /**
     * Whether a greyed-out row above [preference] in its card already gives the same reason, as
     * Save replies with a video and its two choices do in a build without Filter comments. Rows
     * greyed for another reason in between don't make it say it again; a heading starts a new card.
     */
    static boolean sameReasonAsAbove(Preference preference) {
        PreferenceGroup parent = preference.getParent();
        CharSequence line = restingLine(preference);
        if (parent == null || TextUtils.isEmpty(line)) return false;
        String reason = reason(line);
        int at = parent.getPreferenceCount() - 1;
        while (at >= 0 && parent.getPreference(at) != preference) at--;
        for (at--; at >= 0; at--) {
            Preference above = parent.getPreference(at);
            if (above instanceof HushThreadsPreferenceFragment.Subheading) return false;
            CharSequence aboveLine = above.isEnabled() ? null : restingLine(above);
            if (!TextUtils.isEmpty(aboveLine) && reason(aboveLine).equals(reason)) return true;
        }
        return false;
    }

    /**
     * [line] without the marks that keep a name's direction apart from the words around it, so a
     * name isolated in one line equals the same name typed plainly in another.
     */
    static String reason(CharSequence line) {
        StringBuilder text = new StringBuilder(line.length());
        for (int at = 0; at < line.length(); at++) {
            char letter = line.charAt(at);
            boolean mark = letter == 0x200E || letter == 0x200F || (letter >= 0x202A && letter <= 0x202E)
                    || (letter >= 0x2066 && letter <= 0x2069);
            if (!mark) text.append(letter);
        }
        return text.toString();
    }

    /** The room a switch beside its name keeps from the name: the pill and a gap. */
    static final int SWITCH_ROOM_DP = ScreenColors.TRACK_WIDTH_DP + 8;

    /**
     * A switch with nothing in sight under its name (the description behind its "?") sits at the
     * end of the name's line, so the row is one line tall (2026-12-28). With a line under the name,
     * a reason or a red line, it stays beside that line, under the name. Call after the row has
     * settled its summary.
     */
    static void placeSwitch(View row) {
        TextView title = row.findViewById(android.R.id.title);
        TextView summary = row.findViewById(android.R.id.summary);
        View frame = row.findViewById(android.R.id.widget_frame);
        if (title == null || summary == null || frame == null || frame.getParent() != title.getParent()
                || !(frame.getLayoutParams() instanceof RelativeLayout.LayoutParams)
                || !(title.getLayoutParams() instanceof RelativeLayout.LayoutParams)) {
            return;
        }
        boolean alone = summary.getVisibility() != View.VISIBLE || TextUtils.isEmpty(summary.getText());
        RelativeLayout.LayoutParams place = (RelativeLayout.LayoutParams) frame.getLayoutParams();
        RelativeLayout.LayoutParams name = (RelativeLayout.LayoutParams) title.getLayoutParams();
        if (alone) {
            place.removeRule(RelativeLayout.BELOW);
            place.addRule(RelativeLayout.CENTER_VERTICAL);
            place.topMargin = 0;
            name.addRule(RelativeLayout.CENTER_VERTICAL);
            name.setMarginEnd(dp(row, SWITCH_ROOM_DP));
        } else {
            place.removeRule(RelativeLayout.CENTER_VERTICAL);
            place.addRule(RelativeLayout.BELOW, android.R.id.title);
            place.topMargin = dp(row, 4);
            name.removeRule(RelativeLayout.CENTER_VERTICAL);
            // A name with a "?" keeps the switch's room, so its ? stays in the column the others make.
            name.setMarginEnd(DescriptionInfo.marked(row) ? dp(row, SWITCH_ROOM_DP) : 0);
        }
        frame.setLayoutParams(place);
        title.setLayoutParams(name);
    }

    /** A value this short sits at the end of its title's line; a longer one stays under the title. */
    static final int VALUE_AT_END_CHARS = 24;

    /**
     * A row of choices shows what's picked at the end of the title's line, before the chevron, as
     * the redesign draws them (2026-12-28). Only a short one-line value: a greyed-out row's reason or
     * a long choice stays under the title, as on every other row. A recycled row moved here is put
     * back. True when [row]'s summary now sits at the end.
     */
    static boolean valueAtEnd(View row, Preference preference) {
        TextView title = row.findViewById(android.R.id.title);
        TextView summary = row.findViewById(android.R.id.summary);
        if (title == null || summary == null || !(title.getParent() instanceof RelativeLayout)
                || summary.getParent() != title.getParent()
                || !(title.getLayoutParams() instanceof RelativeLayout.LayoutParams)
                || !(summary.getLayoutParams() instanceof RelativeLayout.LayoutParams)) {
            return false;
        }
        CharSequence text = summary.getText();
        boolean wanted = preference instanceof ListPreference && summary.getVisibility() == View.VISIBLE
                && !TextUtils.isEmpty(text) && text.length() <= VALUE_AT_END_CHARS && TextUtils.indexOf(text, '\n') < 0;
        RelativeLayout.LayoutParams titleAt = (RelativeLayout.LayoutParams) title.getLayoutParams();
        RelativeLayout.LayoutParams summaryAt = (RelativeLayout.LayoutParams) summary.getLayoutParams();
        if (wanted) {
            // Held at the start too: with only START_OF, the name slides over to sit against the value.
            titleAt.addRule(RelativeLayout.ALIGN_PARENT_START);
            titleAt.addRule(RelativeLayout.START_OF, android.R.id.summary);
            summaryAt.removeRule(RelativeLayout.BELOW);
            summaryAt.removeRule(RelativeLayout.ALIGN_START);
            summaryAt.removeRule(RelativeLayout.ALIGN_LEFT);
            summaryAt.addRule(RelativeLayout.ALIGN_BASELINE, android.R.id.title);
            summaryAt.addRule(RelativeLayout.ALIGN_PARENT_END);
            summaryAt.setMarginStart(dp(row, 12));
        } else if (atEnd(summary)) {
            // Android's own layout: the summary under the title, lined up with its start.
            titleAt.removeRule(RelativeLayout.ALIGN_PARENT_START);
            titleAt.removeRule(RelativeLayout.START_OF);
            summaryAt.removeRule(RelativeLayout.ALIGN_BASELINE);
            summaryAt.removeRule(RelativeLayout.ALIGN_PARENT_END);
            summaryAt.addRule(RelativeLayout.BELOW, android.R.id.title);
            summaryAt.addRule(RelativeLayout.ALIGN_START, android.R.id.title);
            summaryAt.setMarginStart(0);
        } else {
            return false;
        }
        title.setLayoutParams(titleAt);
        summary.setLayoutParams(summaryAt);
        summary.setTextAlignment(wanted ? View.TEXT_ALIGNMENT_VIEW_END : View.TEXT_ALIGNMENT_VIEW_START);
        return wanted;
    }

    /** Whether [summary] sits at the end of its title's line, put there by {@link #valueAtEnd}. */
    static boolean atEnd(TextView summary) {
        return summary.getLayoutParams() instanceof RelativeLayout.LayoutParams
                && ((RelativeLayout.LayoutParams) summary.getLayoutParams()).getRule(RelativeLayout.ALIGN_BASELINE)
                == android.R.id.title;
    }

    /** Every row's name, on the main page and a category's alike: one size, one weight. */
    static final int TITLE_SP = 17;
    /** The line under a name. */
    static final int SUMMARY_SP = 14;

    /** A card's outer corners. The rows inside one meet square, with a hairline between them. */
    static final int CARD_RADIUS_DP = 12;
    static final int JOIN_RADIUS_DP = 0;
    /** How far a card keeps from either side of the screen. */
    static final int CARD_SIDE_DP = 16;
    /** How far a row's text keeps from its card's edge. */
    static final int CARD_TEXT_DP = 16;
    /** The least a row inside a card is tall, on the main page and a category's alike. */
    static final int ROW_MIN_DP = 52;
    /** A switch: a 52 by 32 pill with a round 24 dp knob 4 dp in from its ends. */
    static final int TRACK_WIDTH_DP = 52;
    static final int TRACK_HEIGHT_DP = 32;
    static final int KNOB_DP = 24;
    /**
     * The knob's side padding. Switch slides a thumb its width less this padding, so the knob
     * counts as 20 wide: two of them and the track's padding fill the 52 pill, and it travels 20.
     */
    private static final int KNOB_SIDE_DP = 2;

    /**
     * The round knob, kept at its own size in the middle of the pill's height so the pill shows
     * around it. A layer of a set size reports no optical insets, which Switch would trim its track by.
     */
    private static Drawable pillThumb(View row) {
        GradientDrawable knob = new GradientDrawable();
        knob.setShape(GradientDrawable.OVAL);
        knob.setColor(Color.WHITE);
        LayerDrawable thumb = new LayerDrawable(new Drawable[]{knob});
        int size = dp(row, KNOB_DP);
        thumb.setLayerSize(0, size, size);
        thumb.setLayerGravity(0, android.view.Gravity.CENTER);
        int side = dp(row, KNOB_SIDE_DP);
        thumb.setPadding(side, 0, side, 0);
        return thumb;
    }

    /** The pill, with side padding that makes the knob stop 4 dp short of either end. */
    private static Drawable pillTrack(View row) {
        GradientDrawable pill = new GradientDrawable();
        pill.setCornerRadius(dp(row, TRACK_HEIGHT_DP / 2));
        int width = dp(row, TRACK_WIDTH_DP);
        pill.setSize(width, dp(row, TRACK_HEIGHT_DP));
        pill.setColor(Color.WHITE);
        LayerDrawable track = new LayerDrawable(new Drawable[]{pill});
        int slid = dp(row, KNOB_DP) - 2 * dp(row, KNOB_SIDE_DP);
        int side = (width - 2 * slid) / 2;
        track.setPadding(side, 0, side, 0);
        return track;
    }

    /**
     * The line across the top of a row that shares a card with the one above, from [start] in from
     * the reading start to [end] in from the other side, so it never touches the card's edge.
     */
    static final class Hairline extends Drawable {
        private final Paint paint = new Paint();
        private final int start;
        private final int end;
        private final int height;

        Hairline(int color, int start, int end, int height) {
            paint.setColor(color);
            this.start = start;
            this.end = end;
            this.height = height;
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            boolean rtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            int left = bounds.left + (rtl ? end : start);
            int right = bounds.right - (rtl ? start : end);
            if (right > left) canvas.drawRect(left, bounds.top, right, bounds.top + height, paint);
        }

        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); }
        @Override public void setColorFilter(@Nullable ColorFilter filter) { paint.setColorFilter(filter); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Keep keyboard selection visible after replacing a framework background. */
    Drawable controlSurface(View view, int fill, int radius, int border) {
        return controlSurface(view, fill, radius, border, heading);
    }

    private Drawable controlSurface(View view, int fill, int radius, int border, int focus) {
        StateListDrawable states = new StateListDrawable();
        states.addState(new int[]{-android.R.attr.state_enabled}, surface(view, fill, radius, border, 1));
        for (int state : new int[]{android.R.attr.state_focused, android.R.attr.state_selected}) {
            states.addState(new int[]{state}, surface(view, fill, radius, focus, 2));
        }
        states.addState(new int[]{android.R.attr.state_hovered}, surface(view, fill, radius, focus, 1));
        states.addState(new int[]{}, surface(view, fill, radius, border, 1));
        return states;
    }

    private GradientDrawable surface(View view, int fill, int radius, int border, int width) {
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(fill);
        surface.setCornerRadius(dp(view, radius));
        surface.setStroke(dp(view, width), border);
        return surface;
    }

    void paintInlineAction(View action) {
        action.setBackground(new RippleDrawable(ColorStateList.valueOf(half(accent)),
                controlSurface(action, Color.TRANSPARENT, ELEMENT_RADIUS, Color.TRANSPARENT), null));
    }

    /** A section title over the cards it names: the same quiet grey label as a group's name. */
    void paintHeading(View row) {
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) paintLabelText(title);
        row.setPaddingRelative(dp(row, LABEL_SIDE_DP), dp(row, LABEL_ABOVE_DP), dp(row, LABEL_SIDE_DP),
                dp(row, LABEL_BELOW_DP));
    }

    /** Marks the chevron a row was given, so a recycled row's can be found and taken off. */
    static final String CHEVRON = "hushthreads_chevron";

    /**
     * Whether a tap on [preference] opens something: a dialog, a file picker, the browser. A
     * switch says what a tap does with its switch, and a row that acts the moment it's tapped
     * goes without a chevron, as the shared ImmediateAction asks, so the chevron keeps one meaning.
     */
    static boolean opensSomething(Preference preference) {
        return preference.isSelectable() && !(preference instanceof TwoStatePreference)
                && !(preference instanceof ImmediateAction && ((ImmediateAction) preference).actsOnTap());
    }

    /**
     * The chevron at the end of every row a tap opens something from. Only its title's colour set
     * such a row apart before, which is how "Licenses" and "Version" looked alike (WCAG 1.4.1). It
     * sits in the row's widget frame, where a switch row keeps its switch. Rows are recycled, and
     * one Row class draws plain lines too, so a row that shouldn't have one has it taken off.
     */
    private void paintChevron(View row, Preference preference) {
        View found = row.findViewById(android.R.id.widget_frame);
        if (!(found instanceof ViewGroup)) return;
        ViewGroup frame = (ViewGroup) found;
        View chevron = frame.findViewWithTag(CHEVRON);
        if (!opensSomething(preference)) {
            if (chevron != null) {
                frame.removeView(chevron);
                // Preference hides an empty frame only when it builds the row, which a recycled row
                // skips, and an empty frame still takes its padding's width from the text.
                if (frame.getChildCount() == 0) frame.setVisibility(View.GONE);
            }
            return;
        }
        ImageView image;
        if (chevron instanceof ImageView) {
            image = (ImageView) chevron;
        } else {
            image = new ImageView(row.getContext());
            image.setTag(CHEVRON);
            // The row already tells a screen reader it's a button; the shape adds nothing to hear.
            image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            frame.addView(image, new LinearLayout.LayoutParams(dp(row, 16), dp(row, 24)));
        }
        Drawable drawn = image.getDrawable();
        if (!(drawn instanceof Chevron) || ((Chevron) drawn).color != summary) {
            image.setImageDrawable(new Chevron(summary, dp(row, 2)));
        }
        image.setEnabled(preference.isEnabled());
        frame.setVisibility(View.VISIBLE);
    }

    /**
     * A chevron drawn in code, since Threads' APK has no resource for one. It points the way
     * the row reads, so it mirrors in a right-to-left layout, and it dims with its row.
     */
    static final class Chevron extends Drawable {
        /** The colour it's drawn in on a row that can be tapped now. */
        final int color;
        private final ColorStateList colors;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Chevron(int color, float stroke) {
            this.color = color;
            colors = dimmedWhenDisabled(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(stroke);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setColor(color);
        }

        /**
         * One arm's end, the tip and the other arm's end, as x and y pairs. The tip is at the end
         * the row reads towards: the right, or the left in a right-to-left layout. Material's own
         * chevron is 4.6 dp wide and 9.2 dp tall in a 24 dp icon, and this keeps that shape.
         */
        float[] points() {
            Rect bounds = getBounds();
            float half = bounds.height() * 0.19f;
            float reach = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL ? -half / 2 : half / 2;
            float x = bounds.exactCenterX();
            float y = bounds.exactCenterY();
            return new float[]{x - reach, y - half, x + reach, y, x - reach, y + half};
        }

        /** The colour it draws in now, which follows its row's state. */
        int currentColor() {
            return paint.getColor();
        }

        @Override
        public void draw(Canvas canvas) {
            float[] at = points();
            path.rewind();
            path.moveTo(at[0], at[1]);
            path.lineTo(at[2], at[3]);
            path.lineTo(at[4], at[5]);
            canvas.drawPath(path, paint);
        }

        @Override
        public boolean isAutoMirrored() {
            return true;
        }

        @Override
        public boolean onLayoutDirectionChanged(int layoutDirection) {
            invalidateSelf();
            return true;
        }

        @Override
        public boolean isStateful() {
            return true;
        }

        @Override
        protected boolean onStateChange(int[] state) {
            int now = colors.getColorForState(state, color);
            if (now == paint.getColor()) return false;
            paint.setColor(now);
            invalidateSelf();
            return true;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
            invalidateSelf();
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter filter) {
            paint.setColorFilter(filter);
            invalidateSelf();
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** Recovery is a choice, not another pair of settings rows. */
    private void paintRecoveryAction(View row, boolean primary) {
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) {
            title.setTextColor(primary ? onAccent : secondaryActionText());
            title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setGravity(android.view.Gravity.CENTER);
            ViewGroup.LayoutParams size = title.getLayoutParams();
            size.width = ViewGroup.LayoutParams.MATCH_PARENT;
            title.setLayoutParams(size);
        }
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(primary ? accent : Color.TRANSPARENT);
        surface.setCornerRadius(dp(row, ELEMENT_RADIUS));
        // The secondary action keeps an edge only while a keyboard is on it.
        surface.setStroke(dp(row, primary ? 1 : 2), primary ? interactionOutline(accent, onAccent)
                : focusStroke(heading, Color.TRANSPARENT));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(half(primary ? onAccent : accent)),
                new InsetDrawable(surface, dp(row, 20), dp(row, 4), dp(row, 20), dp(row, 4)), null));
        row.setMinimumHeight(dp(row, 56));
        row.setPadding(dp(row, 36), dp(row, 8), dp(row, 36), dp(row, 8));
    }

    static void recoveryMessage(View row) {
        ScreenColors palette = DEFAULT;
        HushThreadsPreferenceFragment.showAllText(row);
        TextView title = row.findViewById(android.R.id.title);
        TextView summary = row.findViewById(android.R.id.summary);
        // Centred across the row: text wrapped to its own width has nothing to centre in.
        if (title != null) {
            fillWidth(title);
            title.setGravity(android.view.Gravity.CENTER);
            title.setTextSize(22);
            ShimmerTitle.wear(title, palette.background);
            title.setTypeface(Typeface.create("sans-serif-medium", 0));
            Drawable icon = SettingsIcons.icon(row.getContext(), SettingsIcons.ABOUT, palette.heading);
            icon.setBounds(0, 0, dp(row, 56), dp(row, 56));
            title.setCompoundDrawablesRelative(null, icon, null, null);
            title.setCompoundDrawablePadding(dp(row, 24));
        }
        if (summary != null) {
            fillWidth(summary);
            summary.setGravity(android.view.Gravity.CENTER);
            summary.setTextColor(palette.summary);
            summary.setTextSize(16);
            summary.setPadding(0, dp(row, 12), 0, 0);
        }
        // A short or landscape screen, or the largest text, leaves Retry and Back in sight.
        int height = row.getResources().getConfiguration().screenHeightDp;
        boolean largeText = row.getResources().getConfiguration().fontScale >= 1.5f;
        int top = largeText ? 32 : Math.max(24, Math.min(100, height / 8));
        int bottom = largeText ? 24 : Math.max(16, Math.min(56, height / 16));
        row.setPadding(dp(row, 32), dp(row, top), dp(row, 32), dp(row, bottom));
    }

    private static void fillWidth(View text) {
        ViewGroup.LayoutParams size = text.getLayoutParams();
        if (size == null) return;
        size.width = ViewGroup.LayoutParams.MATCH_PARENT;
        text.setLayoutParams(size);
    }

    /**
     * A dialog on show: its surface, title, message, list rows, buttons and text field. Every list's
     * rows take the screen's colours through {@link DialogChoices}, with their picks kept.
     */
    void paint(@Nullable AlertDialog dialog) {
        if (dialog == null) return;
        Window window = dialog.getWindow();
        if (window != null) {
            GradientDrawable panel = new GradientDrawable();
            panel.setColor(this.dialog);
            panel.setCornerRadius(dp(window.getDecorView(), CONTAINER_RADIUS));
            panel.setStroke(dp(window.getDecorView(), 1), outline);
            window.setBackgroundDrawable(panel);
            int width = Math.min(dialog.getContext().getResources().getDisplayMetrics().widthPixels
                    - dp(window.getDecorView(), 32), dp(window.getDecorView(), 560));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        @SuppressWarnings("DiscouragedApi")
        int titleId = dialog.getContext().getResources().getIdentifier("alertTitle", "id", "android");
        TextView title = titleId == 0 ? null : dialog.findViewById(titleId);
        if (title != null) {
            ShimmerTitle.wear(title, this.dialog);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            title.setSingleLine(false);
            title.setMaxLines(Integer.MAX_VALUE);
        }
        // AlertDialog's own message, and the one a preference's dialog layout brings, which is the
        // one on show there: AlertDialog's own sits GONE above it, and findViewById finds that first.
        if (window != null) paintMessages(window.getDecorView());
        android.widget.ListView choices = dialog.getListView();
        if (choices != null && choices.getAdapter() != null && !(choices.getAdapter() instanceof DialogChoices)
                && !(choices.getAdapter() instanceof ChoiceCards)) {
            DialogChoices.swap(choices, new DialogChoices(choices.getAdapter(), this));
            choices.setDivider(null);
        }
        for (int which : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL}) {
            Button button = dialog.getButton(which);
            if (button == null) continue;
            paintAction(button, which == AlertDialog.BUTTON_POSITIVE);
            // The framework button's own insets: the 48dp touch height keeps a 36dp fill, clear of
            // the dialog's edge like every Material button.
            ((RippleDrawable) button.getBackground()).setLayerInsetRelative(
                    0, dp(button, 4), dp(button, 6), dp(button, 4), dp(button, 6));
        }
        View field = dialog.findViewById(android.R.id.edit);
        if (field instanceof EditText) paintField((EditText) field);
    }

    /**
     * A dialog's button as a card: the primary one filled in the accent, the others on the card
     * colour, each outlined, at least 48 dp tall and 64 wide, wrapping a long word rather than
     * cutting it off.
     */
    private void paintAction(TextView action, boolean primary) {
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(dimmedWhenDisabled(primary ? accent : card));
        surface.setCornerRadius(dp(action, ELEMENT_RADIUS));
        surface.setStroke(dp(action, 2), interactionOutline(primary ? accent : outline,
                primary ? onAccent : heading));
        action.setBackgroundTintList(null);
        // View's tint pass mutates the background after setting its state. Mutate first so
        // that pass can't replace enabled children with fresh, empty-state copies.
        action.setBackground(new RippleDrawable(
                interactionRipple(primary ? onAccent : heading), surface, null).mutate());
        action.setTextColor(dimmedWhenDisabled(primary ? onAccent : secondaryActionText()));
        action.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        action.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        action.setAllCaps(false);
        action.setSingleLine(false);
        action.setMaxLines(Integer.MAX_VALUE);
        action.setEllipsize(null);
        action.setHorizontallyScrolling(false);
        action.setGravity(android.view.Gravity.CENTER);
        action.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);
        action.setMinHeight(dp(action, 48));
        action.setMinimumHeight(dp(action, 48));
        action.setMinWidth(dp(action, 64));
        action.setMinimumWidth(dp(action, 64));
        action.setPaddingRelative(dp(action, 16), dp(action, 12), dp(action, 16), dp(action, 12));
    }

    /** A list row's fill: [normal] at rest, the accent at 13% once it's picked. */
    ColorStateList choiceFill(int normal) {
        return new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{(accent & 0x00FFFFFF) | 0x22000000, normal});
    }

    /**
     * A dialog's text field. The framework theme draws its underline, cursor and selection in its
     * own teal, so they take the accent the buttons have.
     */
    void paintField(EditText field) {
        field.setHintTextColor(hint);
        GradientDrawable outline = new GradientDrawable();
        outline.setColor(dialog);
        outline.setCornerRadius(dp(field, CONTAINER_RADIUS));
        outline.setStroke(dp(field, 2), interactionOutline(switchOff));
        field.setBackgroundTintList(null);
        field.setBackground(outline);
        field.setPaddingRelative(dp(field, 12), dp(field, 10), dp(field, 12), dp(field, 10));
        field.setTextColor(dimmedWhenDisabled(title));
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        field.setMinHeight(dp(field, 48));
        paintTextEditing(field);
    }

    /** Search and dialog fields use the same selection, cursor and handle colors. */
    void paintTextEditing(EditText field) {
        field.setHighlightColor(half(accent));
        // Android 9 has no way to set the cursor or the handles from code, so they keep the teal.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) paintCursorAndHandles(field);
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    private void paintCursorAndHandles(EditText field) {
        Drawable cursor = field.getTextCursorDrawable();
        if (cursor != null) {
            cursor = cursor.mutate();
            cursor.setTint(accent);
            field.setTextCursorDrawable(cursor);
        }
        Drawable handle = field.getTextSelectHandle();
        if (handle != null) {
            handle = handle.mutate();
            handle.setTint(accent);
            field.setTextSelectHandle(handle);
        }
        Drawable left = field.getTextSelectHandleLeft();
        if (left != null) {
            left = left.mutate();
            left.setTint(accent);
            field.setTextSelectHandleLeft(left);
        }
        Drawable right = field.getTextSelectHandleRight();
        if (right != null) {
            right = right.mutate();
            right.setTint(accent);
            field.setTextSelectHandleRight(right);
        }
    }

    private void paintMessages(View view) {
        if (view instanceof TextView && view.getId() == android.R.id.message) {
            TextView message = (TextView) view;
            message.setTextColor(dimmedWhenDisabled(summary));
            message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            message.setLineSpacing(dp(view, 2), 1);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) paintMessages(group.getChildAt(index));
        }
    }

    /** Paints a row in the screen's colours. */
    static void row(View row, Preference preference) {
        DEFAULT.paintRow(row, preference);
    }

    /** Paints a section title in the screen's colours. */
    static void heading(View row) {
        DEFAULT.paintHeading(row);
    }

    /** Paints both recovery actions even if the ordinary settings page failed to initialize. */
    static void recoveryAction(View row, boolean primary) {
        DEFAULT.paintRecoveryAction(row, primary);
    }

    /** Paints a dialog in the screen's colours. */
    static void dialog(@Nullable AlertDialog dialog) {
        DEFAULT.paint(dialog);
    }

    private static int dp(View view, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                view.getResources().getDisplayMetrics()));
    }

    /** A switch's track: the thumb's colour at half strength, as Material's own switch draws it. */
    static int half(int color) {
        return (color & 0x00FFFFFF) | 0x80000000;
    }

    /**
     * The press ripple of a button drawn straight on the page, with no surface of its own: Material's
     * borderless button, in [color] at half strength and kept inside the button's bounds, a small
     * rounded rectangle for an icon button when [round]. A plain transparent background showed
     * nothing when tapped.
     */
    static void pressFeedback(View button, int color, boolean round) {
        GradientDrawable mask = new GradientDrawable();
        mask.setCornerRadius(dp(button, round ? ELEMENT_RADIUS : INNER_RADIUS));
        mask.setColor(Color.WHITE);
        GradientDrawable focus = new GradientDrawable();
        focus.setCornerRadius(dp(button, round ? ELEMENT_RADIUS : INNER_RADIUS));
        focus.setColor(Color.TRANSPARENT);
        focus.setStroke(dp(button, 2), focusStroke(color, Color.TRANSPARENT));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(half(color)), focus, mask));
    }

    /** A focused control has an explicit boundary even when no press ripple is running. */
    static ColorStateList focusStroke(int focused, int resting) {
        return new ColorStateList(new int[][]{{android.R.attr.state_enabled, android.R.attr.state_focused},
                {android.R.attr.state_enabled, android.R.attr.state_selected}, {}},
                new int[]{focused, focused, resting});
    }

    /**
     * A row's or a field's edge: [normal] at rest, at 38% when it's disabled, and in the heading
     * colour while a keyboard, a mouse or a list's own selection is on it (focused, hovered,
     * selected, activated or checked), so each of those stays visible.
     */
    ColorStateList interactionOutline(int normal) {
        return interactionOutline(normal, heading);
    }

    private static ColorStateList interactionOutline(int normal, int focused) {
        return interactionOutline(normal, focused,
                (normal & 0x00FFFFFF) | (Math.round(Color.alpha(normal) * 0.38f) << 24));
    }

    private static ColorStateList interactionOutline(int normal, int focused, int disabled) {
        return new ColorStateList(new int[][]{
                {-android.R.attr.state_enabled}, {android.R.attr.state_focused},
                {android.R.attr.state_hovered}, {android.R.attr.state_selected},
                {android.R.attr.state_activated}, {android.R.attr.state_checked}, {}},
                new int[]{disabled, focused, focused, focused, focused, focused, normal});
    }

    /** A press ripple in [color] at 20%, and none on a disabled control. */
    static ColorStateList interactionRipple(int color) {
        return new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}},
                new int[]{Color.TRANSPARENT, (color & 0x00FFFFFF) | 0x33000000});
    }

    /** A quiet outlined action with the same touch target as the dialog buttons. */
    void outlineAction(Button button) {
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(card);
        surface.setCornerRadius(dp(button, ELEMENT_RADIUS));
        surface.setStroke(dp(button, 2), focusStroke(title, heading));
        RippleDrawable background = new RippleDrawable(ColorStateList.valueOf(half(heading)), surface, null);
        background.setLayerInsetRelative(0, 0, dp(button, 6), 0, dp(button, 6));
        button.setBackground(background);
        button.setTextColor(dimmedWhenDisabled(heading));
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setPaddingRelative(dp(button, 14), 0, dp(button, 14), 0);
    }
}
