/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 */
package app.hushtelegram.extension.telegram.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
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
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.FrameLayout;
import android.widget.RelativeLayout;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;

import app.hushtelegram.extension.shared.L10n;
import app.hushtelegram.extension.shared.settings.Setting;
import app.hushtelegram.extension.shared.settings.preference.ImmediateAction;
import app.hushtelegram.extension.shared.ui.ShimmerTitle;

/**
 * The colours of the HushTelegram screen, its rows and its dialogs: a black page with dark Material
 * rows, whatever the host activity's theme is. Every pair meets WCAG 2.2 AA, which ScreenColorsTest
 * works out.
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
    /** A field's hint and a row's "?" mark: a step quieter than a summary. */
    final int hint;
    /** Section titles. */
    final int heading;
    /** A switch that's on, and the buttons of a dialog. */
    final int accent;
    /** A switch that's off: its track, which its lighter knob reads on at 3:1. */
    final int switchOff;
    /** The track of a switch that's on: a green the white knob reads on at 3.4:1. */
    final int switchOn;
    /** The line between two rows of one card, and the pinned chips' lower edge. */
    final int divider;
    /** The red of the ! a switch Telegram can see wears, and its line. */
    final int danger;
    /** Grouped preference rows and their edge. */
    final int card;
    final int outline;
    /** Text on the filled primary dialog action. */
    final int onAccent;
    /** Low-emphasis fill behind navigation glyphs. */
    final int iconTile;
    final int fieldBorder;
    final int selection;
    final int error;
    final int ripple;
    /** A card's outer corners. The rows inside one meet square, with a hairline between them. */
    static final int CARD_RADIUS = 12;
    /** The widest a dialog or a sheet gets. A line of text runs on too long past it on a tablet or an unfolded phone. */
    static final int WIDEST = 560;
    /** How far a card sits in from the screen's sides. */
    static final int CARD_INSET = 16;
    /** How far a row's text keeps from its card's edge. */
    static final int CARD_TEXT = 16;
    /** The least a row inside a card is tall, on the main page and a category's alike. */
    static final int ROW_MIN_DP = 52;
    /** Every row's name, on the main page and a category's alike: one size, one weight. */
    static final int TITLE_SP = 17;
    /** The line under a name. */
    static final int SUMMARY_SP = 14;
    /** The main page's glyphs, drawn in the summary grey with no tile behind them. */
    static final int GLYPH_DP = 22;

    /**
     * Whether [preference]'s row may start with a glyph: the main page's own rows do, and the ones
     * the grid view draws as colored tiles. A category's rows start with their names (2026-12-28).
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
        String key = preference.getKey();
        Setting<?> setting = key == null ? null : Setting.getSettingFromPath(key);
        CharSequence waitsOn = setting == null ? null : offParentTitle(preference, setting, 0);
        return waitsOn == null ? summary : L10n.f("Turn on %s first.", L10n.isolate(waitsOn));
    }

    /** The title of the switch [setting] waits on that is off, looking up past ones that are on but resting. */
    @Nullable
    private static CharSequence offParentTitle(Preference preference, Setting<?> setting, int depth) {
        if (depth > 4 || preference.getPreferenceManager() == null) return null;
        for (Setting<?> parent : setting.getParentSettings()) {
            // A choice it waits on has no "on" to name.
            if (!(parent.defaultValue instanceof Boolean)) continue;
            if (Boolean.TRUE.equals(parent.savedValue())) {
                if (parent.isAvailable()) continue;
                CharSequence higher = offParentTitle(preference, parent, depth + 1);
                if (higher != null) return higher;
                continue;
            }
            Preference row = preference.getPreferenceManager().findPreference(parent.key);
            if (row != null && !TextUtils.isEmpty(row.getTitle())) return row.getTitle();
        }
        return null;
    }

    /**
     * Whether [preference]'s line is the choice it holds: a row of choices, which shows its value at
     * the end of its title's line when it's short ({@link #valueAtEnd}).
     */
    static boolean holdsValue(Preference preference) {
        return preference instanceof ListPreference || preference instanceof HushTelegramPreferenceFragment.Row
                && ((HushTelegramPreferenceFragment.Row) preference).holdsValue;
    }

    /** The value a greyed-out row of choices still holds, or null for any other row. */
    @Nullable
    static CharSequence restingValue(Preference preference) {
        if (preference instanceof ListPreference) return ((ListPreference) preference).getEntry();
        return holdsValue(preference) ? preference.getSummary() : null;
    }

    /**
     * Whether a greyed-out row above [preference] in its card already gives the same reason, as the
     * ghost mode switches under an off Ghost mode do. Rows greyed for another reason in between
     * don't make it say it again; a heading starts a new card.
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
            if (above instanceof PreferenceCategory) return false;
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
        boolean wanted = holdsValue(preference) && summary.getVisibility() == View.VISIBLE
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
    /** A section label's size, and how far it keeps from the screen's side: just in from the card's edge. */
    static final int LABEL_SP = 15;
    static final int LABEL_SIDE_DP = ScreenColors.CARD_INSET + 4;
    /** A label's room over it and under it, before the card's own 6 dp edge. */
    static final int LABEL_ABOVE_DP = 14;
    static final int LABEL_BELOW_DP = 4;
    /** A switch: a 52 by 32 pill with a round 24 dp knob 4 dp in from its ends. */
    static final int TRACK_WIDTH_DP = 52;
    static final int TRACK_HEIGHT_DP = 32;
    static final int KNOB_DP = 24;
    /**
     * The knob's side padding. Switch slides a thumb its width less this padding, so the knob
     * counts as 20 wide: two of them and the track's padding fill the 52 pill, and it travels 20.
     */
    private static final int KNOB_SIDE_DP = 2;
    /** A row icon's tile, and the column it sits in with the gap before the text. */
    static final int ICON_SIZE = 36;
    static final int ICON_COLUMN = 48;
    static final int BUTTON_RADIUS = 12;
    static final int FIELD_RADIUS = 12;
    static final int ICON_RADIUS = 12;
    /** A chevron, an icon or a dialog button out of reach: 5.74 on the card, 5.43 on the dialog. */
    static final int DISABLED_TEXT = 0xFF8E8E93;

    /** The one palette the screen is drawn in. */
    static final ScreenColors DEFAULT = new ScreenColors();

    /** The framework theme rows and dialogs are built with, so what this class doesn't paint still reads. */
    static final int THEME = android.R.style.Theme_Material_NoActionBar;

    private ScreenColors() {
        // WCAG 2.2 ratios on the black page, its card and the dialog, measured 2026-12-28.
        background = Color.BLACK;
        // The 2026-12-28 redesign's neutral greys: cards just raised enough off the black page
        // to show the groups. A dialog stays near black, as it was, so every stop of the blue
        // its title wears still reads at 7:1 (7.17 for the darkest). Telegram's blue stays the accent.
        card = 0xFF121214;
        dialog = 0xFF0E0E10;
        // 19.29 on the page, 17.18 on the card, 17.71 on the dialog.
        title = 0xFFF5F5F7;
        // 8.16, 7.27, 7.50.
        summary = 0xFFA1A1A6;
        // 5.74 on the card, 5.91 on the dialog.
        hint = 0xFF8E8E93;
        // 8.16 on the page, 7.27 on the card, 7.49 on the dialog.
        heading = 0xFF2AABEE;
        accent = 0xFF2AABEE;
        // 3.97 on the card, 4.46 on the page; the light grey knob reads on it at 3.35.
        switchOff = 0xFF737379;
        // 5.45 on the card; the white knob reads on it at 3.4.
        switchOn = 0xFF2E9E4C;
        // 5.90 on the card, 6.62 on the page.
        danger = 0xFFFF5449;
        // 1.34 on the card: an edge, not a control's boundary. A focused row's ring is the accent.
        outline = 0xFF2C2C2E;
        divider = 0xFF2A2A2D;
        onAccent = 0xFF03141F;
        iconTile = 0xFF1C1C1F;
        // 4.09 on the dialog, past the 3:1 a field's edge needs.
        fieldBorder = 0xFF737379;
        selection = 0xFF17344A;
        error = 0xFFFFB4A8;
        ripple = 0x332AABEE;
    }

    /**
     * The knob of a switch that's off, a lighter grey than the white knob of one that's on, read
     * against its track at the 3:1 a control's state needs.
     */
    int offThumb() {
        return 0xFFD9D9DE;
    }

    /**
     * Disabled explanations stay readable while the unavailable control and its status explain why.
     */
    static ColorStateList dimmedWhenDisabled(int color) {
        return new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}}, new int[]{DISABLED_TEXT, color});
    }

    /**
     * [color] for a disabled row's title, at 60% (the 2026-12-28 redesign): a flat grey read the
     * same as the line under it, so a resting row's order turned upside down.
     */
    static ColorStateList titleWhenDisabled(int color) {
        int dimmed = (color & 0x00FFFFFF) | 0x99000000;
        return new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}}, new int[]{dimmed, color});
    }

    /**
     * [color] for a disabled row's summary, at 75%: that line is where a greyed-out row says what
     * to turn on first, so it still reads at 4.56 on the card.
     */
    static ColorStateList summaryWhenDisabled(int color) {
        int dimmed = (color & 0x00FFFFFF) | 0xBF000000;
        return new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}}, new int[]{dimmed, color});
    }

    /**
     * The text of a dialog's outlined actions, such as Cancel, uses the same Telegram blue as headings.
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
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, TITLE_SP);
            // Every row's name in one regular weight, on the main page and a category's alike.
            title.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            // A name starts where the page does, at the right in a right-to-left language, even in
            // English: going by its own letters, an untranslated switch name sat at the left while
            // the rows around it sat at the right (device pass, 2026-12-31, Arabic).
            title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            if (title.getParent() instanceof View) {
                View text = (View) title.getParent();
                text.setPadding(0, 0, 0, 0);
                text.setMinimumHeight(0);
            }
        }
        TextView summary = row.findViewById(android.R.id.summary);
        if (summary != null) {
            summary.setTextColor(summaryWhenDisabled(this.summary));
            summary.setTextSize(TypedValue.COMPLEX_UNIT_SP, SUMMARY_SP);
            summary.setLineSpacing(dp(row, 1), 1);
            // The line under it too; a short value valueAtEnd puts at the end aligns there instead.
            summary.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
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
            toggle.setThumbTintList(new ColorStateList(states,
                    new int[]{half(Color.WHITE), half(offThumb()), Color.WHITE, offThumb()}));
            toggle.setTrackTintList(new ColorStateList(states, new int[]{half(switchOn), half(switchOff), switchOn, switchOff}));
        }
        paintChevron(row, preference);
        ImageView icon = row.findViewById(android.R.id.icon);
        int tile = CategoryTiles.color(preference);
        if (icon != null && preference.getIcon() != null && tile != 0) {
            // The main page's rows lead with their glyph alone, in the summary's grey: the colored
            // tiles they wore made a column of badges down the page (the 2026-12-28 redesign). The
            // grid view keeps its tiles.
            ViewGroup.LayoutParams imageSize = icon.getLayoutParams();
            imageSize.width = dp(row, GLYPH_DP);
            imageSize.height = dp(row, GLYPH_DP);
            icon.setLayoutParams(imageSize);
            icon.setPadding(0, 0, 0, 0);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setColorFilter(this.summary);
            icon.setBackground(null);
            icon.setImageAlpha(preference.isEnabled() ? 0xFF : 0x80);
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            if (icon.getParent() instanceof ViewGroup) {
                ViewGroup frame = (ViewGroup) icon.getParent();
                frame.setPaddingRelative(0, 0, dp(row, 16), 0);
                frame.setMinimumWidth(0);
                ViewGroup.LayoutParams size = frame.getLayoutParams();
                size.width = dp(row, GLYPH_DP + 16);
                if (size instanceof LinearLayout.LayoutParams) ((LinearLayout.LayoutParams) size).gravity = Gravity.CENTER_VERTICAL;
                frame.setLayoutParams(size);
                View line = frame;
                while (line.getParent() instanceof View && line.getParent() != row) line = (View) line.getParent();
                if (line.getParent() == row) {
                    startMargin(frame, 0);
                    startMargin(line, 0);
                }
            }
        } else if (icon != null && !leadsWithGlyph(preference)) {
            // A category's rows start with their names (the 2026-12-28 redesign): an icon before
            // each made a column of badges down the page. Gone, not invisible, so the text takes
            // the room; the row's next bind shows the frame again where it should.
            ViewGroup frame = icon.getParent() instanceof ViewGroup && icon.getParent() != row
                    ? (ViewGroup) icon.getParent() : null;
            if (frame != null && frame.getChildCount() == 1) frame.setVisibility(View.GONE);
            else icon.setVisibility(View.GONE);
        } else if (icon != null && preference.getIcon() != null) {
            ViewGroup.LayoutParams imageSize = icon.getLayoutParams();
            // Replace the platform's icon padding and margins, including Samsung's large-text
            // template, with one consistent tile and a full-size glyph.
            icon.setColorFilter(heading);
            icon.setImageAlpha(0xFF);
            icon.setBackground(rounded(iconTile, dp(row, ICON_RADIUS)));
            icon.setPadding(dp(row, 7), dp(row, 7), dp(row, 7), dp(row, 7));
            imageSize.width = dp(row, ICON_SIZE);
            imageSize.height = dp(row, ICON_SIZE);
            icon.setLayoutParams(imageSize);
            if (icon.getParent() instanceof ViewGroup) {
                ViewGroup frame = (ViewGroup) icon.getParent();
                frame.setPaddingRelative(0, 0, dp(row, ICON_COLUMN - ICON_SIZE), 0);
                ViewGroup.LayoutParams size = frame.getLayoutParams();
                size.width = dp(row, ICON_COLUMN);
                if (!(preference instanceof android.preference.SwitchPreference)
                        && size instanceof LinearLayout.LayoutParams) {
                    ((LinearLayout.LayoutParams) size).gravity = Gravity.TOP;
                }
                frame.setLayoutParams(size);
                // A nested Samsung frame must not move its glyph past its clipping parent.
                View line = frame;
                while (line.getParent() instanceof View && line.getParent() != row) line = (View) line.getParent();
                if (line.getParent() == row) {
                    startMargin(frame, 0);
                    startMargin(line, 0);
                }
            }
        }
        PreferenceGroup parent = preference.getParent();
        boolean grouped = parent instanceof PreferenceCategory;
        boolean first = !grouped || parent.getPreference(0) == preference;
        boolean last = !grouped || parent.getPreference(parent.getPreferenceCount() - 1) == preference;
        paintSurface(row, preference, first, last);
        valueAtEnd(row, preference);
    }

    /** Group boundaries follow the visible rows, including a filtered search result. */
    void paintSurface(View row, Preference preference, boolean first, boolean last) {
        paintSurface(row, preference, first, last, false, false);
    }

    void paintSurface(View row, Preference preference, boolean first, boolean last,
                      boolean emphasized, boolean transparent) {
        // The status and restart rows stay cards in either look, as panels apart from the rows.
        if (plainRows() && !emphasized) {
            paintPlain(row, preference, last);
            return;
        }
        if (!emphasized && note(preference, first, last)) {
            paintNote(row);
            return;
        }
        float radius = dp(row, CARD_RADIUS);
        float[] corners = {
                first ? radius : 0, first ? radius : 0,
                first ? radius : 0, first ? radius : 0,
                last ? radius : 0, last ? radius : 0,
                last ? radius : 0, last ? radius : 0};
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(transparent ? Color.TRANSPARENT : card);
        // No outline (the 2026-12-28 redesign): the card's own color, so a greyed-out row meets
        // its neighbors without a seam. The status row keeps its blue edge.
        surface.setStroke(transparent ? 0 : dp(row, 1),
                emphasized ? ColorStateList.valueOf(heading) : rowOutline());
        surface.setCornerRadii(corners);
        // 6 dp above a group and below it, so two cards in a row sit 12 dp apart.
        int above = first ? 6 : 0;
        int below = last ? 6 : 0;
        int top = dp(row, above);
        int bottom = dp(row, below);
        // Outside touch mode the list marks the row a keyboard is on as selected. Its selector
        // draws under this opaque surface, so the row shows the ring itself.
        GradientDrawable ring = new GradientDrawable();
        ring.setColor(android.graphics.Color.TRANSPARENT);
        ring.setStroke(dp(row, 2), accent);
        ring.setCornerRadii(corners);
        android.graphics.drawable.StateListDrawable keyboard = new android.graphics.drawable.StateListDrawable();
        int inset = dp(row, CARD_INSET);
        keyboard.addState(new int[]{android.R.attr.state_focused},
                new InsetDrawable(ring, inset, top, inset, bottom));
        keyboard.addState(new int[]{android.R.attr.state_selected},
                new InsetDrawable(ring, inset, top, inset, bottom));
        android.graphics.drawable.LayerDrawable layers = new android.graphics.drawable.LayerDrawable(new Drawable[]{
                new InsetDrawable(surface, inset, top, inset, bottom), keyboard});
        // Stacked, so the ring isn't inset a second time by the surface's padding.
        layers.setPaddingMode(android.graphics.drawable.LayerDrawable.PADDING_MODE_STACK);
        row.setBackground(preference.isSelectable()
                ? new RippleDrawable(ColorStateList.valueOf(ripple), layers, null) : layers);
        // Explicit padding after the inset background prevents its padding from moving the text.
        int vertical = preference.getSummary() == null ? 8 : 10;
        // A card keeps its text clear of the card's edge, even among plain rows.
        int side = dp(row, CARD_INSET + CARD_TEXT);
        row.setPaddingRelative(side, dp(row, vertical + above), side, dp(row, vertical + below));
        row.setMinimumHeight(dp(row, ROW_MIN_DP + above + below));
        // Two rows of one card meet at a hairline that starts where the text does, past an icon,
        // and stops as far in from the card's other edge, so it never runs into the card's side.
        if (first || transparent) {
            row.setForeground(null);
        } else {
            int lead = 0;
            View icon = row.findViewById(android.R.id.icon);
            if (icon != null && icon.getParent() instanceof View) {
                View frame = (View) icon.getParent();
                ViewGroup.LayoutParams size = frame.getLayoutParams();
                if (frame.getVisibility() == View.VISIBLE && size != null && size.width > 0) lead = size.width;
            }
            row.setForeground(new Hairline(divider, side + lead, side, Math.max(1, dp(row, 1) / 2)));
        }
    }

    /**
     * A plain line a card would hold alone on a category's page, like a note that a part of a patch
     * isn't in this build, is a note on the page instead of a box of its own (the 2026-12-28 review:
     * too many boxes). A row a tap does something with, a switch or a row of its own kind keeps its
     * card.
     */
    static boolean note(Preference preference, boolean first, boolean last) {
        return first && last && !preference.isSelectable()
                && preference.getClass() == HushTelegramPreferenceFragment.Row.class
                && preference.getParent() instanceof PreferenceCategory;
    }

    /** No card: the title in a section label's grey type, the line under it in the summary grey. */
    private void paintNote(View row) {
        row.setBackground(null);
        row.setForeground(null);
        row.setPaddingRelative(dp(row, LABEL_SIDE_DP), dp(row, LABEL_ABOVE_DP), dp(row, LABEL_SIDE_DP),
                dp(row, LABEL_BELOW_DP));
        row.setMinimumHeight(0);
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) paintLabelText(title, summary);
        TextView line = row.findViewById(android.R.id.summary);
        if (line != null) line.setTextColor(summary);
    }

    /**
     * A card row's edge: the card's own color, in every state but focus, which outlines it in the
     * heading blue. A greyed-out row keeps the card's color too, so it meets its neighbors without
     * a seam.
     */
    ColorStateList rowOutline() {
        return new ColorStateList(new int[][]{
                {-android.R.attr.state_enabled}, {android.R.attr.state_focused},
                {android.R.attr.state_hovered}, {android.R.attr.state_selected}, {}},
                new int[]{card, heading, heading, heading, card});
    }

    /**
     * The line across the top of a row that shares a card with the one above, from [start] in from
     * the reading start to [end] in from the other side, so it never touches the card's edge.
     */
    static final class Hairline extends Drawable {
        final int color;
        final int start;
        final int end;
        private final int height;
        private final Paint paint = new Paint();

        Hairline(int color, int start, int end, int height) {
            this.color = color;
            this.start = start;
            this.end = end;
            this.height = height;
            paint.setColor(color);
        }

        @Override
        public void draw(Canvas canvas) {
            Rect bounds = getBounds();
            boolean rtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            int left = bounds.left + (rtl ? end : start);
            int right = bounds.right - (rtl ? start : end);
            if (right > left) canvas.drawRect(left, bounds.top, right, bounds.top + height, paint);
        }

        @Override
        public boolean onLayoutDirectionChanged(int layoutDirection) {
            invalidateSelf();
            return true;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * A control's edge: [normal] at rest, at 38% when it's disabled, and in the heading colour
     * while a keyboard, a mouse or a list's own selection is on it, so each of those stays visible.
     */
    ColorStateList interactionOutline(int normal) {
        int disabled = (normal & 0x00FFFFFF) | (Math.round(Color.alpha(normal) * 0.38f) << 24);
        return new ColorStateList(new int[][]{
                {-android.R.attr.state_enabled}, {android.R.attr.state_focused},
                {android.R.attr.state_hovered}, {android.R.attr.state_selected},
                {android.R.attr.state_activated}, {android.R.attr.state_checked}, {}},
                new int[]{disabled, heading, heading, heading, heading, heading, normal});
    }

    /** A press ripple in [color] at 20%, and none on a disabled control. */
    static ColorStateList interactionRipple(int color) {
        return new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}},
                new int[]{Color.TRANSPARENT, (color & 0x00FFFFFF) | 0x33000000});
    }

    /**
     * A group's name over its card on the main page: a quiet grey label in sentence case outside
     * any card (the 2026-12-28 redesign; small capitals before that).
     */
    void paintGroupLabel(View row) {
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) paintLabelText(title, summary);
        row.setBackground(null);
        row.setForeground(null);
        row.setPaddingRelative(dp(row, LABEL_SIDE_DP), dp(row, LABEL_ABOVE_DP), dp(row, LABEL_SIDE_DP),
                dp(row, LABEL_BELOW_DP));
        row.setMinimumHeight(0);
    }

    private static void paintLabelText(TextView title, int color) {
        title.setTextColor(color);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_SP);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setLetterSpacing(0);
        title.setAllCaps(false);
        // A section title starts where the page does, at the right in a right-to-left language, even
        // in English: Android's section title aligns by its own letters, so Look and feel's Theme sat
        // at the left over rows at the right (device pass 4, 2026-12-31, Arabic).
        title.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
    }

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
        thumb.setLayerGravity(0, Gravity.CENTER);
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
     * Whether the pages draw plain rows with a thin line between them instead of cards (#18). It's
     * read each time a row is drawn, so the next draw follows a change. The recovery page, drawn
     * when settings can't be read, gets the cards.
     */
    static boolean plainRows() {
        return app.hushtelegram.extension.shared.Utils.settingsReady() && SettingsNavigation.PLAIN_ROWS.get();
    }

    /** How far a row's text sits in from the screen's sides: inside the card, or from the edge in the plain look. */
    int rowSide(View row) {
        return dp(row, plainRows() ? 16 : CARD_INSET + CARD_TEXT);
    }

    /**
     * A row in the plain look: the page's black behind it and a thin line under it, from where its
     * text starts to the screen's end, unless it ends its group. It keeps the keyboard ring, the
     * ripple and a 48 dp target.
     */
    private void paintPlain(View row, Preference preference, boolean last) {
        int side = rowSide(row);
        // A row with an icon has its text past the icon's column, and the line starts there too.
        Drawable line = last ? new ColorDrawable(Color.TRANSPARENT)
                : new Divider(outline, dp(row, 1), side + (preference.getIcon() != null ? dp(row, ICON_COLUMN) : 0));
        GradientDrawable ring = new GradientDrawable();
        ring.setColor(Color.TRANSPARENT);
        ring.setStroke(dp(row, 2), accent);
        StateListDrawable keyboard = new StateListDrawable();
        keyboard.addState(new int[]{android.R.attr.state_focused}, new InsetDrawable(ring, dp(row, 2)));
        keyboard.addState(new int[]{android.R.attr.state_selected}, new InsetDrawable(ring, dp(row, 2)));
        android.graphics.drawable.LayerDrawable layers =
                new android.graphics.drawable.LayerDrawable(new Drawable[]{line, keyboard});
        layers.setPaddingMode(android.graphics.drawable.LayerDrawable.PADDING_MODE_STACK);
        // Nothing here is opaque, so the ripple gets the whole row as its mask.
        row.setBackground(preference.isSelectable()
                ? new RippleDrawable(ColorStateList.valueOf(ripple), layers, new ColorDrawable(Color.WHITE)) : layers);
        // A card row's hairline, from before the look changed.
        row.setForeground(null);
        int vertical = preference.getSummary() == null ? 8 : 10;
        row.setPaddingRelative(side, dp(row, vertical), side, dp(row, vertical));
        row.setMinimumHeight(dp(row, 48));
    }

    /** The plain look's line along a row's bottom edge, starting a given distance in from the side the row reads from. */
    static final class Divider extends Drawable {
        final int color;
        final int start;
        private final int thickness;
        private final Paint paint = new Paint();

        Divider(int color, int thickness, int start) {
            this.color = color;
            this.thickness = thickness;
            this.start = start;
            paint.setColor(color);
        }

        /** Left, top, right and bottom of the line inside the bounds. */
        Rect line() {
            Rect bounds = getBounds();
            boolean rtl = getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
            return new Rect(rtl ? bounds.left : bounds.left + start, bounds.bottom - thickness,
                    rtl ? bounds.right - start : bounds.right, bounds.bottom);
        }

        @Override
        public void draw(Canvas canvas) {
            canvas.drawRect(line(), paint);
        }

        @Override
        public boolean onLayoutDirectionChanged(int layoutDirection) {
            invalidateSelf();
            return true;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(@Nullable ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /**
     * A section title over the cards it names: the same quiet grey label as a group's name, in the
     * accent colour in the plain look, where nothing else marks a group.
     */
    void paintHeading(View row) {
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) paintLabelText(title, plainRows() ? heading : summary);
        row.setPaddingRelative(dp(row, LABEL_SIDE_DP), dp(row, LABEL_ABOVE_DP), dp(row, LABEL_SIDE_DP),
                dp(row, LABEL_BELOW_DP));
    }

    static GradientDrawable rounded(int color, float radius) {
        GradientDrawable surface = new GradientDrawable();
        surface.setColor(color);
        surface.setCornerRadius(radius);
        return surface;
    }

    /** Stateful controls retain a visible outline with a keyboard, D-pad or mouse. */
    RippleDrawable control(View view, int fill, int radius, boolean bordered) {
        int focus = fill == accent ? onAccent : accent;
        StateListDrawable states = new StateListDrawable();
        for (int state : new int[]{android.R.attr.state_focused, android.R.attr.state_selected, android.R.attr.state_hovered}) {
            GradientDrawable active = rounded(fill, dp(view, radius));
            active.setStroke(dp(view, 2), focus);
            states.addState(new int[]{state}, active);
        }
        GradientDrawable resting = rounded(fill, dp(view, radius));
        if (bordered) resting.setStroke(dp(view, 1), outline);
        states.addState(new int[]{}, resting);
        return new RippleDrawable(ColorStateList.valueOf(fill == accent ? half(onAccent) : ripple),
                states, rounded(Color.WHITE, dp(view, radius)));
    }

    /**
     * The switch shares a line with the title, leaving the explanation the full width below.
     * Framework SwitchPreference still binds and persists the real switch using its usual ids.
     * Owning this small layout also keeps Samsung's large-font preference template from changing
     * the available text width or placing its switch over a description.
     */
    static View switchRow(Context context) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setLayoutParams(new android.widget.AbsListView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout header = new LinearLayout(context);
        header.setGravity(Gravity.CENTER_VERTICAL);
        FrameLayout iconFrame = new FrameLayout(context);
        ImageView icon = new ImageView(context);
        icon.setId(android.R.id.icon);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        iconFrame.addView(icon, new FrameLayout.LayoutParams(dp(row, ICON_SIZE), dp(row, ICON_SIZE)));
        header.addView(iconFrame);
        TextView title = new TextView(context);
        title.setId(android.R.id.title);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        LinearLayout widget = new LinearLayout(context);
        widget.setId(android.R.id.widget_frame);
        widget.setGravity(Gravity.CENTER_VERTICAL);
        widget.setPaddingRelative(dp(row, 12), 0, 0, 0);
        Switch toggle = new Switch(context);
        toggle.setId(android.R.id.switch_widget);
        toggle.setFocusable(false);
        toggle.setClickable(false);
        toggle.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        widget.addView(toggle);
        header.addView(widget);
        row.addView(header);
        RelativeLayout detail = new RelativeLayout(context);
        detail.setPadding(0, dp(row, 4), 0, 0);
        TextView summary = new TextView(context);
        summary.setId(android.R.id.summary);
        detail.addView(summary, new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(detail);
        return row;
    }

    /** Marks the chevron a row was given, so a recycled row's can be found and taken off. */
    static final String CHEVRON = "hushtelegram_chevron";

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
     * A chevron drawn in code, since Telegram's APK has no resource for one. It points the way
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
        row.setBackground(new InsetDrawable(control(row, primary ? accent : background, BUTTON_RADIUS, !primary),
                dp(row, 16), dp(row, 4), dp(row, 16), dp(row, 4)));
        row.setMinimumHeight(dp(row, 56));
        row.setPadding(dp(row, 32), dp(row, 8), dp(row, 32), dp(row, 8));
    }

    static void recoveryMessage(View row) {
        ScreenColors palette = DEFAULT;
        HushTelegramPreferenceFragment.showAllText(row);
        TextView title = row.findViewById(android.R.id.title);
        TextView summary = row.findViewById(android.R.id.summary);
        // Centred across the row: text wrapped to its own width has nothing to centre in.
        if (title != null) {
            fillWidth(title);
            title.setGravity(android.view.Gravity.CENTER);
            title.setTextSize(22);
            // The gradient follows the lines as laid out, so they're placed by the gravity above.
            title.setTextAlignment(View.TEXT_ALIGNMENT_GRAVITY);
            ShimmerTitle.wear(title);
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
        row.setPadding(dp(row, 32), dp(row, 100), dp(row, 32), dp(row, 56));
    }

    private static void fillWidth(View text) {
        ViewGroup.LayoutParams size = text.getLayoutParams();
        if (size == null) return;
        size.width = ViewGroup.LayoutParams.MATCH_PARENT;
        text.setLayoutParams(size);
    }

    /**
     * A dialog on show: its surface, title, message, buttons and text field. A list's rows keep the
     * theme's colours.
     */
    void paint(@Nullable AlertDialog dialog) {
        if (dialog == null) return;
        Window window = dialog.getWindow();
        if (window != null) {
            GradientDrawable panel = new GradientDrawable();
            panel.setColor(this.dialog);
            panel.setCornerRadius(dp(window.getDecorView(), CARD_RADIUS));
            // Corners and fill with no outline, as the settings template draws every dialog and as
            // HushTelegram's own dialogs are.
            window.setBackgroundDrawable(panel);
            int width = Math.min(dialog.getContext().getResources().getDisplayMetrics().widthPixels
                    - dp(window.getDecorView(), 32), dp(window.getDecorView(), WIDEST));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        @SuppressWarnings("DiscouragedApi")
        int titleId = dialog.getContext().getResources().getIdentifier("alertTitle", "id", "android");
        TextView title = titleId == 0 ? null : dialog.findViewById(titleId);
        if (title != null) {
            // In Telegram's blues, as every HushTelegram title is.
            ShimmerTitle.wear(title);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            title.setSingleLine(false);
            title.setMaxLines(Integer.MAX_VALUE);
        }
        // AlertDialog's own message, and the one a preference's dialog layout brings, which is the
        // one on show there: AlertDialog's own sits GONE above it, and findViewById finds that first.
        if (window != null) paintMessages(window.getDecorView());
        android.widget.ListView choices = dialog.getListView();
        if (choices != null && choices.getChoiceMode() == android.widget.ListView.CHOICE_MODE_SINGLE
                && choices.getAdapter() != null && !(choices.getAdapter() instanceof DialogChoices)) {
            int selected = choices.getCheckedItemPosition();
            choices.setAdapter(new DialogChoices(choices.getAdapter(), this));
            if (selected >= 0) choices.setItemChecked(selected, true);
            choices.setDivider(null);
        }
        for (int which : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL}) {
            Button button = dialog.getButton(which);
            if (button == null) continue;
            boolean primary = which == AlertDialog.BUTTON_POSITIVE;
            RippleDrawable background = control(button, primary ? accent : this.dialog, BUTTON_RADIUS, false);
            // The framework button's own insets: the 48dp touch height keeps a 36dp fill, clear of
            // the dialog's edge like every Material button.
            background.setLayerInsetRelative(0, dp(button, 4), dp(button, 6), dp(button, 4), dp(button, 6));
            button.setBackground(background);
            button.setTextColor(primary ? onAccent : secondaryActionText());
            button.setAllCaps(false);
            button.setSingleLine(false);
            button.setMaxLines(Integer.MAX_VALUE);
            button.setEllipsize(null);
            button.setMinHeight(dp(button, 48));
            button.setPaddingRelative(dp(button, 16), dp(button, 6), dp(button, 16), dp(button, 6));
        }
        // AlertDialog otherwise reserves only one button's height for a stacked action panel.
        // Keep every action outside the form's scroll area, including at the largest font size.
        @SuppressWarnings("DiscouragedApi")
        int actionsId = dialog.getContext().getResources().getIdentifier("buttonPanel", "id", "android");
        View actions = actionsId == 0 ? null : dialog.findViewById(actionsId);
        if (actions != null) {
            int width = window == null ? dialog.getContext().getResources().getDisplayMetrics().widthPixels
                    - dp(actions, 32) : window.getAttributes().width;
            width = Math.max(1, width);
            actions.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                    View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED));
            actions.setMinimumHeight(actions.getMeasuredHeight());
        }
        if (window != null) paintFields(window.getDecorView());
    }

    private void paintFields(View view) {
        if (view instanceof EditText) paintField((EditText) view);
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) paintFields(group.getChildAt(i));
        }
    }

    /**
     * A dialog's text field. The framework theme draws its underline, cursor and selection in its
     * own teal, so they take the accent the buttons have.
     */
    void paintField(EditText field) {
        field.setHintTextColor(hint);
        boolean invalid = field.getError() != null || EditorForm.INVALID.equals(field.getTag());
        StateListDrawable border = new StateListDrawable();
        GradientDrawable focused = rounded(dialog, dp(field, FIELD_RADIUS));
        focused.setStroke(dp(field, 2), invalid ? error : accent);
        border.addState(new int[]{android.R.attr.state_focused}, focused);
        GradientDrawable resting = rounded(dialog, dp(field, FIELD_RADIUS));
        resting.setStroke(dp(field, 1), invalid ? error : fieldBorder);
        border.addState(new int[]{}, resting);
        field.setBackgroundTintList(null);
        field.setBackground(border);
        field.setMinimumHeight(dp(field, 48));
        field.setPaddingRelative(dp(field, 12), dp(field, 10), dp(field, 12), dp(field, 10));
        field.setTextColor(title);
        paintSelection(field);
    }

    void paintSelection(EditText field) {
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
        if (view instanceof TextView && view.getId() == android.R.id.message) ((TextView) view).setTextColor(summary);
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

    private static void startMargin(View view, int margin) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams size = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            size.setMarginStart(margin);
            view.setLayoutParams(size);
        }
    }

    /** How wide a sheet along the bottom is: the whole width on an upright phone, {@link #WIDEST} where there's more. */
    static int sheetWidth(Context context) {
        android.util.DisplayMetrics screen = context.getResources().getDisplayMetrics();
        int widest = Math.round(WIDEST * screen.density);
        return screen.widthPixels > widest ? widest : ViewGroup.LayoutParams.MATCH_PARENT;
    }

    private static int dp(View view, int value) {
        return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value,
                view.getResources().getDisplayMetrics()));
    }

    /** A switch's track: the thumb's colour at half strength, as Material's own switch draws it. */
    static int half(int color) {
        return (color & 0x00FFFFFF) | 0x80000000;
    }
}
