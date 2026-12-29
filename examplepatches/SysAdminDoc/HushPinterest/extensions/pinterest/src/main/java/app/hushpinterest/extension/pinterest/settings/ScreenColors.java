/*
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Copyright 2026 Hushfacebook contributors
 * https://github.com/SysAdminDoc/Hushfacebook
 *
 * The grouped cards, the hairlines between their rows and the 52 by 32 dp pill switch follow
 * SysAdminDoc/HushGram's settings screen, as HushThreads carries it at b23e5e6; NOTICE names both.
 */
package app.hushpinterest.extension.pinterest.settings;

import android.app.AlertDialog;
import android.content.Context;
import android.content.pm.ApplicationInfo;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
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
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.TwoStatePreference;
import android.text.Layout;
import android.util.SparseBooleanArray;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.annotation.Nullable;

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.settings.preference.ImmediateAction;

/**
 * The colours of the HushPinterest screen, its rows and its dialogs: a black page with dark Material
 * rows, whatever the host activity's theme is. Every pair meets WCAG 2.2 AA, which ScreenColorsTest
 * works out.
 */
final class ScreenColors {
    static final int SIDE_DP = 16;
    static final int RADIUS_DP = 12;
    /** Half of the space between standalone cards. */
    static final int GAP_DP = 3;
    static final int CONTENT_DP = 12;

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
    /** A switch that's on, a selected choice and a focused field. */
    final int accent;
    /** A slightly darker blue keeps small white action labels above 4.5:1. */
    final int actionFill;
    /** A switch that's off: its track, which its lighter knob reads on at 3:1. */
    final int switchOff;
    /** The track of a switch that's on: a green the white knob reads on at 3:1. */
    final int switchOn;
    /** The hairline between two rows of one card, and the pinned chips' lower edge. */
    final int divider;
    /** The red of the ! a switch Pinterest can see wears, and its line. */
    final int danger;
    /** Standalone preference cards and their edge. */
    final int card;
    final int outline;
    /** A control's boundary, distinct from the quieter edge around decorative cards. */
    final int controlOutline;
    final int selectedCard;
    final int statusEnd;
    final int iconBadge;
    /** Text on the filled primary dialog action. */
    final int onAccent;

    /** The one palette the screen is drawn in. */
    static final ScreenColors DEFAULT = new ScreenColors();

    /** The framework theme rows and dialogs are built with, so what this class doesn't paint still reads. */
    static final int THEME = android.R.style.Theme_Material_NoActionBar;

    private ScreenColors() {
        // WCAG 2.2 ratios on the black page, its card and the dialog, measured 2026-12-28.
        background = Color.BLACK;
        // The 2026-12-28 redesign's neutral greys in place of the navy ones: cards just raised
        // enough off the black page to show the groups, and a dialog one step above them. The
        // blues stay HushPinterest's own.
        card = 0xFF121214;
        dialog = 0xFF18181B;
        // 19.29 on the page, 17.18 on the card, 16.27 on the dialog.
        title = 0xFFF5F5F7;
        // 8.16, 7.27, 6.89.
        summary = 0xFFA1A1A6;
        // 5.74 on the card, 5.43 on the dialog.
        hint = 0xFF8E8E93;
        // 8.92 on the page, 7.95 on the card, 7.52 on the dialog.
        heading = 0xFF78A9FF;
        accent = 0xFF3478E8;
        actionFill = 0xFF2E70D9;
        // 3.97 on the card, 4.46 on the page; the light grey knob reads on it at 3.35.
        switchOff = 0xFF737379;
        // 5.45 on the card; the white knob reads on it at 3.4.
        switchOn = 0xFF2E9E4C;
        divider = 0xFF2A2A2D;
        // 5.90 on the card, 6.62 on the page.
        danger = 0xFFFF5449;
        // 2.12 on the card, 2.01 on the dialog: a standalone card's edge.
        outline = 0xFF4A4A4E;
        // 4.51 on the card, 4.27 on the dialog, 3.42 on the status card's blue end.
        controlOutline = 0xFF7C7C82;
        selectedCard = 0xFF17294B;
        statusEnd = 0xFF172B4A;
        iconBadge = 0xFF1C2C48;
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
     * to turn on first, so it still reads at 4.56 on the card.
     */
    static ColorStateList summaryWhenDisabled(int color) {
        int dimmed = (color & 0x00FFFFFF) | 0xBF000000;
        return new ColorStateList(new int[][]{{-android.R.attr.state_enabled}, {}}, new int[]{dimmed, color});
    }

    /**
     * The text of a dialog's outlined actions, such as Cancel, takes the lighter heading colour.
     */
    int secondaryActionText() {
        return heading;
    }

    /** From this text size on, one long word can be wider than its row. */
    private static final float LARGE_TEXT = 1.5f;

    /** So can it at the usual text size on a screen narrower than this, such as a small phone at the largest display size. */
    private static final int NARROW_SCREEN_DP = 300;

    /** Whether a row's words have little room, for the size of the text or of the screen. */
    static boolean crowded(Context context) {
        Configuration screen = context.getResources().getConfiguration();
        return screen.fontScale >= LARGE_TEXT || screen.screenWidthDp < NARROW_SCREEN_DP;
    }

    /** The main page's glyphs, drawn in the summary grey with no tile behind them, and the room after one. */
    static final int GLYPH_DP = 22;
    static final int GLYPH_GAP_DP = 16;

    /**
     * Whether [preference]'s row starts with a glyph: the main page's own rows do, and the ones the
     * grid view draws as colored tiles. A category's rows start with their names (2026-12-28).
     */
    static boolean leadsWithGlyph(Preference preference) {
        return onMainPage(preference);
    }

    /**
     * Has a word that's wider than its row split between syllables with a hyphen, in the language
     * the words are in. Android's own rows cut it after any letter ("Notificat", "ions").
     */
    static void splitLongWords(TextView text) {
        if (!crowded(text.getContext())) return;
        text.setTextLocale(L10n.textLocale(text.getContext()));
        text.setHyphenationFrequency(Layout.HYPHENATION_FREQUENCY_NORMAL);
    }

    /** A row's title and summary, its switch if it has one, and its chevron if a tap opens something. */
    void paintRow(View row, Preference preference) {
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) {
            // Reset to defaults is a button: its name in the middle, in the heading blue.
            boolean reset = SettingsNavigation.RESET.equals(preference.getKey());
            title.setTextColor(titleWhenDisabled(reset ? heading : this.title));
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, TITLE_SP);
            // Every row's name in one regular weight, on the main page and a category's alike.
            title.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
            // Across the row, so a switch's ? sits by the switch and they line up down the card.
            ViewGroup.LayoutParams across = title.getLayoutParams();
            if (across != null && across.width != ViewGroup.LayoutParams.MATCH_PARENT) {
                across.width = ViewGroup.LayoutParams.MATCH_PARENT;
                title.setLayoutParams(across);
            }
            title.setGravity(reset ? Gravity.CENTER : Gravity.START | Gravity.CENTER_VERTICAL);
            title.setTextAlignment(reset ? View.TEXT_ALIGNMENT_GRAVITY : View.TEXT_ALIGNMENT_VIEW_START);
            title.setSingleLine(false);
            title.setMaxLines(Integer.MAX_VALUE);
            splitLongWords(title);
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
            summary.setLineSpacing(0, 1);
            summary.setPaddingRelative(0, dp(row, 2), 0, 0);
            summary.setSingleLine(false);
            summary.setMaxLines(Integer.MAX_VALUE);
            splitLongWords(summary);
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
            toggle.setMinimumWidth(dp(row, 48));
            toggle.setMinimumHeight(dp(row, 48));
            toggle.setThumbTintList(new ColorStateList(states, new int[]{half(onAccent), half(offThumb()), onAccent, offThumb()}));
            toggle.setTrackTintList(new ColorStateList(states, new int[]{half(switchOn), half(switchOff), switchOn, switchOff}));
        }
        paintChevron(row, preference);
        ImageView icon = row.findViewById(android.R.id.icon);
        View iconFrame = icon != null && icon.getParent() instanceof ViewGroup && icon.getParent() != row
                ? (View) icon.getParent() : null;
        if (icon != null && preference.getIcon() != null && leadsWithGlyph(preference)) {
            // The main page's rows lead with their glyph alone, in the summary's grey: the colored
            // tiles they wore made a column of badges down the page. The grid view keeps its tiles.
            ViewGroup.LayoutParams imageSize = icon.getLayoutParams();
            imageSize.width = dp(row, GLYPH_DP);
            imageSize.height = dp(row, GLYPH_DP);
            icon.setLayoutParams(imageSize);
            // From 2x text Samsung lays a switch row out from tw_preference_switch_large, which puts
            // the gap on the icon itself and nests its frame in a separate line. Replace both native
            // shapes' padding and margins so the glyph keeps the same box and the text the same edge.
            icon.setPadding(0, 0, 0, 0);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setImageTintList(dimmedWhenDisabled(this.summary));
            icon.setBackground(null);
            icon.setImageAlpha(0xFF);
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            if (iconFrame instanceof ViewGroup) {
                ViewGroup frame = (ViewGroup) iconFrame;
                frame.setPaddingRelative(0, 0, dp(row, GLYPH_GAP_DP), 0);
                frame.setMinimumWidth(0);
                frame.setVisibility(View.VISIBLE);
                ViewGroup.LayoutParams size = frame.getLayoutParams();
                size.width = dp(row, GLYPH_DP + GLYPH_GAP_DP);
                size.height = dp(row, GLYPH_DP);
                // Halfway down the row, whether its text takes one line or five.
                if (size instanceof LinearLayout.LayoutParams) {
                    ((LinearLayout.LayoutParams) size).gravity = Gravity.CENTER_VERTICAL;
                } else if (size instanceof android.widget.FrameLayout.LayoutParams) {
                    ((android.widget.FrameLayout.LayoutParams) size).gravity = Gravity.CENTER_VERTICAL | Gravity.START;
                }
                frame.setLayoutParams(size);
                View line = frame;
                while (line.getParent() instanceof View && line.getParent() != row) line = (View) line.getParent();
                if (line.getParent() == row) {
                    startMargin(frame, 0);
                    startMargin(line, 0);
                }
            }
        } else if (iconFrame != null && iconFrame.getId() == android.R.id.icon_frame) {
            // A category's rows start with their names (2026-12-28). Gone, not invisible, so the
            // text takes the room; Preference shows the frame again when it binds a row with an icon.
            iconFrame.setVisibility(View.GONE);
        } else if (icon != null) {
            icon.setVisibility(View.GONE);
        }
        paintSurface(row, preference, true, true);
    }

    /**
     * Whether [preference] is one of the main page's own rows (a category, a bottom row, the status
     * card) rather than a setting on a category's card. Export and Import count as the main page's
     * while they sit at its bottom.
     */
    static boolean onMainPage(Preference preference) {
        return !(preference.getParent() instanceof PreferenceCategory) || CategoryTiles.color(preference) != 0;
    }

    /** A row on a page's card, alone on its own card while nothing says which rows share one. */
    void paintSurface(View row, Preference preference, boolean first, boolean last) {
        paintSurface(row, preference, first, last, false);
    }

    /**
     * A row on its card: [first] rounds the card's top and [last] its bottom, and the rows between
     * meet square with a hairline from where the text starts. The main page's own rows
     * ([overview]) sit a little tighter, as a list of places to go.
     */
    void paintSurface(View row, Preference preference, boolean first, boolean last, boolean overview) {
        float top = dp(row, first ? CARD_RADIUS_DP : JOIN_RADIUS_DP);
        float bottom = dp(row, last ? CARD_RADIUS_DP : JOIN_RADIUS_DP);
        // The card's own color until focus outlines the row. Dimmed with a greyed-out row, the
        // half of the stroke outside the fill let the black page through as a seam.
        GradientDrawable surface = new FocusSurface(row, rowOutline(), heading, CARD_RADIUS_DP);
        surface.setColor(card);
        surface.setCornerRadii(new float[]{top, top, top, top, bottom, bottom, bottom, bottom});
        // Cards keep clear of both screen edges, so no stroke runs along one.
        int side = dp(row, CARD_SIDE_DP);
        int above = first ? CARD_GAP_DP : 0;
        int below = last ? CARD_GAP_DP : 0;
        Drawable inset = new InsetDrawable(surface, side, dp(row, above), side, dp(row, below));
        // Never mutate() the ripple: that clones its layers from their constant state, and the
        // clone of a FocusSurface is a plain GradientDrawable that no longer outlines focus.
        row.setBackground(preference.isSelectable()
                ? new RippleDrawable(ColorStateList.valueOf(half(accent)), inset, null) : inset);
        // Explicit padding after the inset background prevents its padding from moving the text.
        boolean toggle = row.findViewById(android.R.id.switch_widget) != null;
        int horizontal = CARD_SIDE_DP + CARD_TEXT_DP;
        int vertical = toggle ? SWITCH_ROW_PAD_DP : overview ? 8 : 10;
        row.setPaddingRelative(dp(row, horizontal), dp(row, vertical + above),
                dp(row, horizontal), dp(row, vertical + below));
        // The widget's frame takes the row's height and never adds to it, so a switch gets its
        // whole 48 dp only from a row that leaves it that much between the paddings: a switch row
        // keeps 4 dp over and under its 48 dp, 56 dp in all, as the redesign's switch rows are.
        int height = toggle ? 48 + 2 * vertical : ROW_MIN_DP;
        row.setMinimumHeight(dp(row, height + above + below));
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
        return ColorStateList.valueOf(card);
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
        if (title != null) {
            paintLabelText(title);
            // The stock row keeps 16 dp over and under its text, which doubled the room around the
            // name.
            if (title.getParent() instanceof View && title.getParent() != row) {
                View text = (View) title.getParent();
                text.setPadding(0, 0, 0, 0);
                text.setMinimumHeight(0);
            }
        }
        row.setBackground(null);
        row.setForeground(null);
        row.setPaddingRelative(dp(row, LABEL_SIDE_DP), dp(row, LABEL_ABOVE_DP), dp(row, LABEL_SIDE_DP),
                dp(row, LABEL_BELOW_DP));
        row.setMinimumHeight(0);
    }

    /**
     * A plain line a card would hold alone on a category's page, like a note that a part of a patch
     * isn't in this build, is a note on the page instead of a box of its own (the 2026-12-28 review:
     * too many boxes). A row a tap does something with, a switch or a row of its own kind keeps its
     * card. Only the list knows which rows share a card, so it asks.
     */
    static boolean note(Preference preference, boolean first, boolean last) {
        return first && last && !preference.isSelectable()
                && preference.getClass() == SettingsRows.Row.class
                && preference.getParent() instanceof PreferenceCategory
                && CategoryTiles.color(preference) == 0;
    }

    /** No card: the title in a group label's grey type, the line under it in the summary grey. */
    void paintNote(View row) {
        row.setBackground(null);
        row.setForeground(null);
        row.setPaddingRelative(dp(row, LABEL_SIDE_DP), dp(row, LABEL_ABOVE_DP), dp(row, LABEL_SIDE_DP),
                dp(row, LABEL_BELOW_DP));
        row.setMinimumHeight(0);
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) paintLabelText(title);
        TextView line = row.findViewById(android.R.id.summary);
        if (line != null) line.setTextColor(summary);
    }

    private void paintLabelText(TextView title) {
        title.setTextColor(summary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, LABEL_SP);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setLetterSpacing(0);
        title.setAllCaps(false);
    }

    /** Every row's name, on the main page and a category's alike: one size, one weight. */
    static final int TITLE_SP = 17;
    /** The line under a name. */
    static final int SUMMARY_SP = 14;
    /** How far a row's text keeps from its card's edge. */
    static final int CARD_TEXT_DP = 16;
    /** The least a row inside a card is tall, on the main page and a category's alike. */
    static final int ROW_MIN_DP = 52;
    /** A switch row's room over and under its 48 dp switch. */
    static final int SWITCH_ROW_PAD_DP = 4;

    /**
     * The status card on its own card, with a quiet blue that gathers toward the end side, so it
     * mirrors in a right-to-left language as the text does.
     */
    void paintStatusSurface(View row) {
        int start = row.getPaddingStart();
        int top = row.getPaddingTop();
        int end = row.getPaddingEnd();
        int bottom = row.getPaddingBottom();
        GradientDrawable surface = new FocusSurface(row, ColorStateList.valueOf(card), heading, CARD_RADIUS_DP);
        surface.setOrientation(rightToLeft(row)
                ? GradientDrawable.Orientation.RIGHT_LEFT : GradientDrawable.Orientation.LEFT_RIGHT);
        surface.setColors(new int[]{card, statusEnd});
        row.setBackground(new InsetDrawable(surface, dp(row, CARD_SIDE_DP), dp(row, CARD_GAP_DP),
                dp(row, CARD_SIDE_DP), dp(row, CARD_GAP_DP)));
        row.setForeground(null);
        row.setPaddingRelative(start, top, end, bottom);
    }

    /** A card's outer corners. The rows inside one meet square, with a hairline between them. */
    static final int CARD_RADIUS_DP = 12;
    static final int JOIN_RADIUS_DP = 0;
    /** How far a card keeps from either side of the screen, and the room above and below it. */
    static final int CARD_SIDE_DP = 16;
    static final int CARD_GAP_DP = 6;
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

    /**
     * Whether [row]'s text runs right to left: its own direction once it's resolved, so a row kept
     * left to right stays so, and before that the language's, only when the app lays out right to
     * left at all. A language picked for HushPinterest decides before Pinterest's does.
     */
    static boolean rightToLeft(View row) {
        if (row.isLayoutDirectionResolved()) return row.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
        int picked = L10n.layoutDirection();
        if (picked != View.LAYOUT_DIRECTION_INHERIT) return picked == View.LAYOUT_DIRECTION_RTL;
        boolean supported = (row.getContext().getApplicationInfo().flags & ApplicationInfo.FLAG_SUPPORTS_RTL) != 0;
        return supported && row.getResources().getConfiguration().getLayoutDirection() == View.LAYOUT_DIRECTION_RTL;
    }

    private static Drawable cardInset(View row, Drawable surface) {
        return new InsetDrawable(surface, dp(row, SIDE_DP), dp(row, GAP_DP),
                dp(row, SIDE_DP), dp(row, GAP_DP));
    }

    /** ListView gives keyboard selection to its row rather than focus to the row's children. */
    private static final class FocusSurface extends GradientDrawable {
        private final ColorStateList edges;
        private final int focusColor;
        private final int normalWidth;
        private final int focusWidth;
        private int edge;
        private int width;

        FocusSurface(View view, ColorStateList edges, int focusColor, int radius) {
            this.edges = edges;
            this.focusColor = focusColor;
            normalWidth = dp(view, 1);
            focusWidth = dp(view, 2);
            edge = edges.getDefaultColor();
            width = normalWidth;
            setCornerRadius(dp(view, radius));
            setStroke(width, edge);
        }

        @Override public boolean isStateful() { return true; }

        @Override protected boolean onStateChange(int[] states) {
            boolean changed = super.onStateChange(states);
            boolean enabled = false, focused = false;
            for (int state : states) {
                if (state == android.R.attr.state_enabled) enabled = true;
                if (state == android.R.attr.state_focused || state == android.R.attr.state_selected
                        || state == android.R.attr.state_pressed) focused = true;
            }
            int nextEdge = enabled && focused ? focusColor : edges.getColorForState(states, edges.getDefaultColor());
            int nextWidth = enabled && focused ? focusWidth : normalWidth;
            if (nextEdge == edge && nextWidth == width) return changed;
            edge = nextEdge;
            width = nextWidth;
            setStroke(width, edge);
            return true;
        }
    }

    GradientDrawable cardSurface(View view, boolean interactive) {
        GradientDrawable surface = new FocusSurface(view, dimmedWhenDisabled(interactive ? controlOutline : outline),
                heading, RADIUS_DP);
        surface.setColor(card);
        return surface;
    }

    GradientDrawable choiceSurface(View view) {
        ColorStateList edges = new ColorStateList(new int[][]{
                {-android.R.attr.state_enabled, android.R.attr.state_checked},
                {-android.R.attr.state_enabled}, {android.R.attr.state_checked}, {}},
                new int[]{half(accent), half(controlOutline), accent, controlOutline});
        GradientDrawable surface = new FocusSurface(view, edges, heading, RADIUS_DP);
        surface.setColor(new ColorStateList(new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{selectedCard, card}));
        return surface;
    }

    private GradientDrawable buttonSurface(View view, boolean primary) {
        GradientDrawable surface = new FocusSurface(view,
                dimmedWhenDisabled(primary ? actionFill : controlOutline), primary ? onAccent : heading, RADIUS_DP);
        surface.setColor(dimmedWhenDisabled(primary ? actionFill : dialog));
        return surface;
    }

    private Drawable buttonBackground(View view, boolean primary) {
        GradientDrawable surface = buttonSurface(view, primary);
        return new RippleDrawable(ColorStateList.valueOf(half(primary ? onAccent : accent)), surface, null);
    }

    static Drawable actionBackground(View view, boolean primary) {
        return DEFAULT.buttonBackground(view, primary);
    }

    static Drawable iconButtonBackground(View view) {
        GradientDrawable surface = new FocusSurface(view, ColorStateList.valueOf(Color.TRANSPARENT),
                DEFAULT.heading, 8);
        surface.setColor(Color.TRANSPARENT);
        GradientDrawable mask = new GradientDrawable();
        mask.setColor(DEFAULT.onAccent);
        mask.setCornerRadius(dp(view, 8));
        return new RippleDrawable(ColorStateList.valueOf(half(DEFAULT.accent)), surface, mask);
    }

    /**
     * The search field and its clear button on one card, like the cards under it: no edge until
     * either has focus.
     */
    static void searchContainer(ViewGroup container) {
        container.setAddStatesFromChildren(true);
        container.setBackground(DEFAULT.loneCard(container));
    }

    /** A card with no edge of its own until focus outlines it. */
    GradientDrawable loneCard(View view) {
        GradientDrawable surface = new FocusSurface(view, rowOutline(), heading, CARD_RADIUS_DP);
        surface.setColor(card);
        return surface;
    }

    static void searchField(EditText field) {
        textFace(field);
        field.setHighlightColor(half(DEFAULT.accent));
        DEFAULT.paintCursorAndHandles(field);
    }

    /** A section title over the cards it names: the same quiet grey label as a group's name. */
    void paintHeading(View row) {
        TextView title = row.findViewById(android.R.id.title);
        if (title != null) paintLabelText(title);
        row.setPaddingRelative(dp(row, LABEL_SIDE_DP), dp(row, LABEL_ABOVE_DP), dp(row, LABEL_SIDE_DP),
                dp(row, LABEL_BELOW_DP));
    }

    /** Marks the chevron a row was given, so a recycled row's can be found and taken off. */
    static final String CHEVRON = "hushpinterest_chevron";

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
        // A row that opens under itself points down, and up while it's open.
        int direction = 0;
        if (preference instanceof SettingsRows.Row && ((SettingsRows.Row) preference).unfolds) {
            direction = ((SettingsRows.Row) preference).unfolded ? -1 : 1;
        }
        if (direction == 0 && !opensSomething(preference)) {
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
        if (!(drawn instanceof Chevron) || ((Chevron) drawn).color != summary
                || ((Chevron) drawn).direction != direction) {
            image.setImageDrawable(new Chevron(summary, dp(row, 2), direction));
        }
        image.setEnabled(preference.isEnabled());
        frame.setVisibility(View.VISIBLE);
    }

    /**
     * A chevron drawn in code, since Pinterest's APK has no resource for one. It points the way
     * the row reads, so it mirrors in a right-to-left layout, and it dims with its row.
     */
    static final class Chevron extends Drawable {
        /** The colour it's drawn in on a row that can be tapped now. */
        final int color;
        /** Zero points the way the row reads, one points down and minus one up. */
        final int direction;
        private final ColorStateList colors;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Chevron(int color, float stroke) {
            this(color, stroke, 0);
        }

        Chevron(int color, float stroke, int direction) {
            this.color = color;
            this.direction = direction;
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
            if (direction != 0) {
                float tip = half / 2 * direction;
                return new float[]{x - half, y - tip, x, y + tip, x + half, y - tip};
            }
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
        Drawable surface = buttonSurface(row, primary);
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(half(primary ? onAccent : accent)),
                cardInset(row, surface), null));
        row.setMinimumHeight(dp(row, 56));
        row.setPadding(dp(row, 32), dp(row, 8), dp(row, 32), dp(row, 8));
    }

    static void recoveryMessage(View row) {
        ScreenColors palette = DEFAULT;
        SettingsRows.showAllText(row);
        TextView title = row.findViewById(android.R.id.title);
        TextView summary = row.findViewById(android.R.id.summary);
        // Centred across the row: text wrapped to its own width has nothing to centre in.
        if (title != null) {
            fillWidth(title);
            title.setGravity(android.view.Gravity.CENTER);
            title.setTextSize(22);
            title.setTextColor(palette.title);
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
     * A dialog on show: its surface, title, message, buttons and text field. Native choice rows
     * use the same cards, with their adapter prepared before measurement when possible.
     */
    void paint(@Nullable AlertDialog dialog) {
        if (dialog == null) return;
        Window window = dialog.getWindow();
        if (window != null) {
            GradientDrawable panel = new GradientDrawable();
            panel.setColor(this.dialog);
            panel.setCornerRadius(dp(window.getDecorView(), RADIUS_DP));
            panel.setStroke(dp(window.getDecorView(), 1), outline);
            window.setBackgroundDrawable(panel);
            int width = Math.min(dialog.getContext().getResources().getDisplayMetrics().widthPixels
                    - dp(window.getDecorView(), SIDE_DP * 2), dp(window.getDecorView(), 560));
            window.setLayout(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            // The direction of a language picked for HushPinterest, or Pinterest's. On the content
            // rather than the window's top view, which Android sets itself from Pinterest's language
            // when the window is first drawn, after this.
            View content = window.findViewById(android.R.id.content);
            if (content != null) content.setLayoutDirection(L10n.layoutDirection());
        }
        @SuppressWarnings("DiscouragedApi")
        int titleId = dialog.getContext().getResources().getIdentifier("alertTitle", "id", "android");
        TextView title = titleId == 0 ? null : dialog.findViewById(titleId);
        if (title != null) paintTitle(title);
        // AlertDialog's own message, and the one a preference's dialog layout brings, which is the
        // one on show there: AlertDialog's own sits GONE above it, and findViewById finds that first.
        if (window != null) paintMessages(window.getDecorView());
        paintChoices(dialog);
        for (int which : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL}) {
            Button button = dialog.getButton(which);
            if (button == null) continue;
            // The strip the buttons sit in asks for Pinterest's language itself, so it doesn't follow
            // the content above.
            if (button.getParent() instanceof View) {
                ((View) button.getParent()).setLayoutDirection(L10n.layoutDirection());
            }
            boolean primary = which == AlertDialog.BUTTON_POSITIVE;
            RippleDrawable background = (RippleDrawable) buttonBackground(button, primary);
            // The framework button's own insets: the 48dp touch height keeps a 36dp fill, clear of
            // the dialog's edge like every Material button.
            background.setLayerInsetRelative(0, dp(button, 4), dp(button, 6), dp(button, 4), dp(button, 6));
            button.setBackground(background);
            button.setTextColor(dimmedWhenDisabled(primary ? onAccent : secondaryActionText()));
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            button.setAllCaps(false);
            button.setSingleLine(false);
            button.setMaxLines(Integer.MAX_VALUE);
            button.setMinHeight(dp(button, 48));
            button.setPaddingRelative(dp(button, 16), dp(button, 6), dp(button, 16), dp(button, 6));
        }
        View field = dialog.findViewById(android.R.id.edit);
        if (field instanceof EditText) paintField((EditText) field);
        keepButtonsWhole(dialog);
    }

    /**
     * Large text stacks a dialog's buttons, and AlertDialogLayout then promises the button strip
     * only its first button and a peek at the next. A long list or message takes the rest, and the
     * other buttons are left to scrolling the strip. The strip asks for all of its buttons instead,
     * up to half the screen, and the list or message above scrolls.
     */
    private static void keepButtonsWhole(AlertDialog dialog) {
        Button button = null;
        for (int which : new int[]{AlertDialog.BUTTON_POSITIVE, AlertDialog.BUTTON_NEGATIVE, AlertDialog.BUTTON_NEUTRAL}) {
            if (button == null) button = dialog.getButton(which);
        }
        if (button == null || !(button.getParent() instanceof ViewGroup)) return;
        ViewGroup bar = (ViewGroup) button.getParent();
        if (!(bar.getParent() instanceof ScrollView)) return;
        ScrollView strip = (ScrollView) bar.getParent();
        bar.addOnLayoutChangeListener((view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            int most = view.getResources().getDisplayMetrics().heightPixels / 2;
            int wanted = Math.min(buttonsHeight(bar), most);
            if (wanted > 0 && strip.getMinimumHeight() != wanted) strip.post(() -> strip.setMinimumHeight(wanted));
        });
        bar.requestLayout();
    }

    /**
     * How tall a dialog's buttons are from the first one's top to the last one's bottom, with the
     * bar's padding. The bar's own height won't do: the strip stretches it to fill, so once a minimum
     * is set, buttons that go back to one row would keep the stacked height.
     */
    private static int buttonsHeight(ViewGroup bar) {
        int top = Integer.MAX_VALUE, bottom = Integer.MIN_VALUE;
        for (int index = 0; index < bar.getChildCount(); index++) {
            View child = bar.getChildAt(index);
            if (child.getVisibility() != View.VISIBLE) continue;
            ViewGroup.LayoutParams size = child.getLayoutParams();
            ViewGroup.MarginLayoutParams margins = size instanceof ViewGroup.MarginLayoutParams
                    ? (ViewGroup.MarginLayoutParams) size : null;
            top = Math.min(top, child.getTop() - (margins == null ? 0 : margins.topMargin));
            bottom = Math.max(bottom, child.getBottom() + (margins == null ? 0 : margins.bottomMargin));
        }
        return bottom < top ? 0 : bottom - top + bar.getPaddingTop() + bar.getPaddingBottom();
    }

    /** A dialog's title, the framework's own or one the dialog draws itself. */
    void paintTitle(TextView title) {
        title.setTextColor(this.title);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        title.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        title.setSingleLine(false);
        title.setMaxLines(Integer.MAX_VALUE);
        splitLongWords(title);
    }

    /**
     * A dialog's text field. The framework theme draws its underline, cursor and selection in its
     * own teal, so they take the accent the buttons have.
     */
    void paintField(EditText field) {
        field.setHintTextColor(dimmedWhenDisabled(hint));
        field.setBackgroundTintList(null);
        field.setBackground(fieldSurface(field, RADIUS_DP));
        field.setPaddingRelative(dp(field, CONTENT_DP), dp(field, 12), dp(field, CONTENT_DP), dp(field, 12));
        field.setMinimumHeight(dp(field, 48));
        field.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        field.setTextColor(dimmedWhenDisabled(title));
        field.setHighlightColor(half(accent));
        textFace(field);
        paintCursorAndHandles(field);
    }

    /**
     * The face the rows' text has. A text field's own style can name another one, as Samsung's does,
     * and that one isn't among the fonts a picked `Custom font` replaces.
     */
    private static void textFace(EditText field) {
        field.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
    }

    /**
     * A dialog's own controls beside its choices, such as a filter and a count. Radio buttons take
     * the rows' text and indicator colours with a 48 dp target, other text the message colour.
     */
    void paintControls(View view) {
        if (view instanceof RadioButton) {
            RadioButton option = (RadioButton) view;
            option.setTextColor(dimmedWhenDisabled(title));
            option.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            option.setButtonTintList(new ColorStateList(new int[][]{
                    {-android.R.attr.state_enabled, android.R.attr.state_checked},
                    {-android.R.attr.state_enabled}, {android.R.attr.state_checked}, {}},
                    new int[]{half(accent), half(summary), accent, summary}));
            option.setMinHeight(dp(option, 48));
        } else if (view instanceof TextView) {
            ((TextView) view).setTextColor(summary);
            ((TextView) view).setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int index = 0; index < group.getChildCount(); index++) paintControls(group.getChildAt(index));
        }
    }

    private GradientDrawable fieldSurface(View field, int radius) {
        GradientDrawable surface = new FocusSurface(field, dimmedWhenDisabled(controlOutline), heading, radius);
        surface.setColor(card);
        return surface;
    }

    /** Wrap before the list's first measurement, preserving the framework's choice state. */
    private void paintChoices(AlertDialog dialog) {
        android.widget.ListView list = dialog.getListView();
        if (list == null || list.getAdapter() == null || list.getAdapter() instanceof DialogChoices) return;
        int mode = list.getChoiceMode();
        if (mode != android.widget.ListView.CHOICE_MODE_SINGLE
                && mode != android.widget.ListView.CHOICE_MODE_MULTIPLE) return;
        SparseBooleanArray selected = list.getCheckedItemPositions().clone();
        list.setAdapter(new DialogChoices(list.getAdapter(), this));
        for (int index = 0; index < selected.size(); index++) {
            list.setItemChecked(selected.keyAt(index), selected.valueAt(index));
        }
        list.setDivider(null);
    }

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

    /** Styles native radio and checkbox choices after create(), before show() measures them. */
    static void choices(@Nullable AlertDialog dialog) {
        if (dialog != null) DEFAULT.paintChoices(dialog);
    }

    /** Paints a dialog's own controls in the screen's colours. */
    static void controls(@Nullable View view) {
        if (view != null) DEFAULT.paintControls(view);
    }

    /** Paints a title a dialog draws itself in the screen's colours. */
    static void title(@Nullable TextView title) {
        if (title != null) DEFAULT.paintTitle(title);
    }

    private static void startMargin(View view, int margin) {
        if (view.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams size = (ViewGroup.MarginLayoutParams) view.getLayoutParams();
            size.setMarginStart(margin);
            view.setLayoutParams(size);
        }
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
     * A row's or a field's edge: [normal] at rest, at 38% when it's disabled, and in the heading
     * colour while a keyboard, a mouse or a list's own selection is on it (focused, hovered,
     * selected, activated or checked), so each of those stays visible.
     */
    ColorStateList interactionOutline(int normal) {
        return interactionOutline(normal, heading, (normal & 0x00FFFFFF) | (Math.round(Color.alpha(normal) * 0.38f) << 24));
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
}
