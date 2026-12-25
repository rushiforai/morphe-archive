/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for HushMessenger (Messenger), 2026.
 */
package app.hushmessenger.extension;

import android.content.Context;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * The top of the main page, after HushGram's SettingsHeader: HushMessenger's logo at the start, then its name in bold over
 * the version line, in one compact row whose logo lines up with the cards' text. Right to left puts the logo on the right.
 * Nothing on it can be tapped.
 */
final class SettingsHeader {
    /** Tags of its parts, for the tests. */
    static final String HEADER = "page_header";
    static final String ICON = "header_icon";
    static final String NAME = "header_name";
    static final String VERSION = "header_version";
    /** The logo's size and the room after it (HushGram's LOGO_DP and LOGO_GAP_DP). */
    static final int LOGO_DP = 44, LOGO_GAP_DP = 12;
    /** In from the screen's edge: the cards' 18 dp line plus the 14 dp the rows' text starts at inside them. */
    static final int SIDE_DP = SettingsUi.CARD_SIDE + 14;

    private SettingsHeader() { }

    /**
     * The header, with hostVersion as Messenger's version name, or null when Android doesn't say. It sits inside the page's
     * own 18 dp padding, so it adds the 14 dp that brings the logo to the cards' text.
     */
    static LinearLayout create(Context context, SettingsUi ui, SettingsText text, String hostVersion) {
        LinearLayout row = ui.row();
        row.setTag(HEADER);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int side = ui.dp(SIDE_DP - SettingsUi.CARD_SIDE);
        row.setPaddingRelative(side, ui.dp(12), side, ui.dp(8));

        ImageView icon = new ImageView(context);
        icon.setTag(ICON);
        // HushMessenger's own logo, in its own colors. Messenger has none, so the payload carries it.
        icon.setImageDrawable(SettingsLogo.drawable(context));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        // The name beside it says the same.
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams iconSpace = new LinearLayout.LayoutParams(ui.dp(LOGO_DP), ui.dp(LOGO_DP));
        iconSpace.setMarginEnd(ui.dp(LOGO_GAP_DP));
        row.addView(icon, iconSpace);

        LinearLayout words = ui.column();
        TextView name = new TextView(context);
        name.setTag(NAME);
        name.setText("HushMessenger");
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        name.setIncludeFontPadding(false);
        name.setAccessibilityHeading(true);
        // One line: a long name ends in an ellipsis rather than pushing the row taller.
        name.setMaxLines(1);
        name.setEllipsize(TextUtils.TruncateAt.END);
        ShimmerTitle.wear(name, ui.light);
        words.addView(name, new LinearLayout.LayoutParams(-1, -2));

        TextView version = ui.text(versionLine(text, hostVersion), 13, ui.muted, false);
        version.setTag(VERSION);
        LinearLayout.LayoutParams versionSpace = new LinearLayout.LayoutParams(-1, -2);
        versionSpace.topMargin = ui.dp(4);
        words.addView(version, versionSpace);
        row.addView(words, new LinearLayout.LayoutParams(0, -2, 1));
        return row;
    }

    /** The patches' version for Messenger's, or the patches' alone when Messenger's isn't known. */
    static String versionLine(SettingsText text, String hostVersion) {
        String patches = isolate(BuildConfig.VERSION_NAME);
        return hostVersion == null || hostVersion.trim().isEmpty() ? text.get("header_version_alone", patches)
                : text.get("header_version", patches, isolate(hostVersion.trim()));
    }

    /** value in its own direction, so a version's dots and digits keep their order inside a right-to-left line. */
    private static String isolate(String value) {
        return (char) 0x2068 + value + (char) 0x2069;
    }
}
