/*
 * Copyright 2026 HushGram contributors
 * https://github.com/SysAdminDoc/HushGram
 *
 * Modified for hushfeed (TikTok), 2026.
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.extension.pinedrama.settings.preference;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.preference.Preference;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.morphe.extension.shared.Utils;
import app.morphe.extension.pinedrama.settings.L10n;

/**
 * The top of the main page: HushPine's 44 dp logo at the start, with its name in bold over the
 * version line beside it, lined up with the text in the cards under it. Nothing on it can be
 * tapped. The bar above the list leaves the name off while this one shows it. The row follows
 * HushGram's SettingsHeader, the shared look of the Hush settings.
 */
@SuppressWarnings("deprecation")
public final class SettingsHeader extends Preference {
    static final String KEY = "hushpine_settings_header";
    /** Tags of its parts, for the tests. */
    static final String ICON = "hushpine-header-icon";
    static final String NAME = "hushpine-header-name";
    static final String VERSION = "hushpine-header-version";
    /** The product name, which reads the same in every language and is not translated. */
    private static final String NAME_TEXT = "HushPine";
    /** The logo, and the gap between it and the name. */
    public static final int LOGO_DP = 44;
    public static final int LOGO_GAP_DP = 12;
    /** The logo's start edge: the cards' 18 dp side plus the 14 dp their text sits in from it. */
    public static final int SIDE_DP = ScreenColors.CARD_SIDE_DP + 14;

    SettingsHeader(Context context) {
        super(context);
        setKey(KEY);
        // What it shows, for anything that reads rows by their titles.
        setTitle(NAME_TEXT);
        setPersistent(false);
        setSelectable(false);
    }

    @Override
    protected View onCreateView(ViewGroup parent) {
        Context context = getContext();
        float density = context.getResources().getDisplayMetrics().density;
        ScreenColors colors = ScreenColors.current();
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int side = Math.round(SIDE_DP * density);
        row.setPaddingRelative(side, Math.round(12 * density), side, Math.round(8 * density));

        ImageView icon = new ImageView(context);
        icon.setTag(ICON);
        icon.setImageDrawable(icon(context, colors));
        icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        // The name beside it says the same.
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        int size = Math.round(LOGO_DP * density);
        LinearLayout.LayoutParams iconSpace = new LinearLayout.LayoutParams(size, size);
        iconSpace.setMarginEnd(Math.round(LOGO_GAP_DP * density));
        row.addView(icon, iconSpace);

        LinearLayout text = new LinearLayout(context);
        text.setOrientation(LinearLayout.VERTICAL);
        row.addView(text, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView name = new TextView(context);
        name.setTag(NAME);
        name.setText(NAME_TEXT);
        // Plain bold in the title colour on one line, as every Hush package's settings show it.
        name.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        name.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        name.setTextColor(colors.title);
        name.setMaxLines(1);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        SettingsUi.markHeading(name);
        text.addView(name, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView version = new TextView(context);
        version.setTag(VERSION);
        CharSequence line = versionLine(context, Utils.getPatchesReleaseVersion(), Utils.getAppVersionName());
        version.setText(line);
        // An unpatched build has no bundle version to name, and an empty line would only add a gap.
        version.setVisibility(line.length() == 0 ? View.GONE : View.VISIBLE);
        version.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        version.setTextColor(colors.summary);
        version.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
        text.addView(version, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return row;
    }

    /** The look may have changed since the view was made: the list rebinds a row into its old view. */
    @Override
    protected void onBindView(View view) {
        super.onBindView(view);
        ScreenColors colors = ScreenColors.current();
        View name = view.findViewWithTag(NAME);
        if (name instanceof TextView) ((TextView) name).setTextColor(colors.title);
        View version = view.findViewWithTag(VERSION);
        if (version instanceof TextView) ((TextView) version).setTextColor(colors.summary);
    }

    /**
     * "Version 1.2.3 for PineDrama 45.6.7", each number isolated so a right-to-left sentence keeps it
     * whole. Without the bundle's version it's empty, and without PineDrama's it names the bundle alone,
     * the way About does.
     */
    static CharSequence versionLine(Context context, String bundleVersion, String appVersion) {
        if (bundleVersion == null || bundleVersion.isEmpty()) return "";
        // "Unknown" is the English word Utils hands back when the package manager refuses.
        boolean readable = appVersion != null && !appVersion.isEmpty() && !"Unknown".equals(appVersion);
        if (!readable) return L10n.f(context, "Version %1$s", L10n.isolate(bundleVersion));
        return L10n.f(context, "Version %1$s for PineDrama %2$s", L10n.isolate(bundleVersion),
                L10n.isolate(appVersion));
    }

    /**
     * The patched mark in the heading colour. HushPine leaves PineDrama's launcher icon as it is, so
     * the app's own icon would be PineDrama's.
     */
    static Drawable icon(Context context, ScreenColors colors) {
        return SettingsIcons.icon(context, SettingsIcons.PATCHED, colors.heading);
    }
}
