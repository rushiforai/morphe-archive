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
 * The main page's name in the bar beside Back, after HushGram's SettingsHeader.brand (the 2026-12-28 redesign): the logo
 * and HushMessenger on one line. Back sat alone on a bar over a header row of its own, and the two took about 100 dp
 * before the first setting. The version line moved to About. Right to left puts the logo on the right. Nothing on it can
 * be tapped.
 */
final class SettingsHeader {
    /** Tags of its parts, for the tests. */
    static final String BRAND = "brand";
    static final String ICON = "header_icon";
    static final String NAME = "header_name";
    static final String VERSION = "header_version";
    /** The logo's size and the room after it (Hushfacebook's LOGO_DP and HushGram's LOGO_GAP_DP). */
    static final int LOGO_DP = 26, LOGO_GAP_DP = 10;
    /** The name's size, the same as a category's name in the bar. */
    static final int NAME_SP = 20;
    /** Past this font scale the name takes the logo's room too. */
    static final float LOGO_FONT_LIMIT = 1.3f;

    private SettingsHeader() { }

    /** The logo and the name, for the bar, in [ui]'s colors. */
    static LinearLayout brand(Context context, SettingsUi ui) {
        LinearLayout row = ui.row();
        row.setTag(BRAND);
        row.setGravity(Gravity.CENTER_VERTICAL);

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
        // With text past 130% the name needs the logo's room to stay whole between Back and search: Android 13 and older
        // grow it in step with the scale.
        if (context.getResources().getConfiguration().fontScale > LOGO_FONT_LIMIT) icon.setVisibility(View.GONE);

        TextView name = name(context, ui, "HushMessenger");
        name.setTag(NAME);
        // One line: a long name ends in an ellipsis rather than pushing the bar taller.
        name.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(name, new LinearLayout.LayoutParams(0, -2, 1));
        return row;
    }

    /** A name for the bar: 20 sp medium in the title color on one line, a heading for TalkBack. No gradient. */
    static TextView name(Context context, SettingsUi ui, CharSequence value) {
        TextView name = new TextView(context);
        name.setText(value);
        name.setTextColor(ui.text);
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, NAME_SP);
        name.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        name.setIncludeFontPadding(false);
        name.setMaxLines(1);
        name.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        name.setAccessibilityHeading(true);
        return name;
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
