/*
 * Copyright (c) 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.hushpinterest.extension.pinterest.settings;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.preference.DialogPreference;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;

/** Optional guidance. Reading it changes no settings, accounts or stored app data. */
@SuppressWarnings("deprecation")
public final class SetupGuidancePreference extends DialogPreference {
    private static final String PASSWORD_HELP = "https://help.pinterest.com/en/article/reset-your-password";
    private static final String DATA_HELP = "https://help.pinterest.com/en/article/download-your-pinterest-data";
    private final Activity host;
    private Session session;

    public SetupGuidancePreference(Context context) {
        super(HushPinterestPreferenceFragment.themed(context));
        host = activity(context);
        setKey("action_setup_guidance");
        setPersistent(false);
        setTitle(L10n.t(context, "Setup and backup guide"));
        setSummary(L10n.t(context, "Optional help with sign-in, supported links, patch choices and backups."));
        setDialogTitle(getTitle());
        setNegativeButtonText(L10n.t(context, "Close"));
        setPositiveButtonText(null);
    }

    @Override protected void onBindView(View view) {
        super.onBindView(view);
        SettingsRows.showAllText(view);
        ScreenColors.row(view, this);
        view.setAccessibilityDelegate(new SettingsRows.RowSemantics(this, Button.class));
    }

    @Override protected View onCreateDialogView() {
        if (session != null) session.close();
        session = new Session();
        return session.scroll;
    }

    @Override protected void showDialog(Bundle state) {
        if (host == null || host.isFinishing() || host.isDestroyed()) return;
        try {
            super.showDialog(state);
            Session opened = session;
            opened.dialog = (AlertDialog) getDialog();
            ScreenColors.dialog(opened.dialog);
            opened.refreshLinks();
        } catch (RuntimeException failure) {
            Logger.printInfo(() -> "Setup guide could not open: " + failure.getClass().getSimpleName());
            if (session != null) session.close();
            session = null;
            if (getDialog() != null) getDialog().dismiss();
            Utils.showToastLong(L10n.t(getContext(), "Couldn't open the setup guide. Try again."));
        }
    }

    @Override protected void onDialogClosed(boolean positiveResult) {
        if (session != null) session.close();
        session = null;
        super.onDialogClosed(positiveResult);
    }

    @Override public void onDismiss(DialogInterface dismissed) {
        // Android queues this callback. An earlier opening can't close a replacement dialog.
        if (getDialog() == dismissed) super.onDismiss(dismissed);
    }

    @Override protected void onPrepareForRemoval() {
        onActivityDestroy();
        super.onPrepareForRemoval();
    }

    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            Context base = ((ContextWrapper) context).getBaseContext();
            if (base == context) break;
            context = base;
        }
        return null;
    }

    /** One opening owns its views and actions. Dismissal makes every retained callback inert. */
    private final class Session {
        final ScrollView scroll = new ScrollView(getContext()) {
            @Override public void onWindowFocusChanged(boolean hasWindowFocus) {
                super.onWindowFocusChanged(hasWindowFocus);
                if (hasWindowFocus) refreshLinks();
            }
        };
        final LinearLayout content = new LinearLayout(getContext());
        final List<Button> actions = new ArrayList<>();
        final TextView links;
        LinearLayout section;
        AlertDialog dialog;
        boolean closed;

        Session() {
            scroll.setId(android.R.id.list);
            // Only the content scrolls, so Back stays visible even with large text.
            int height = Math.min(dp(420), getContext().getResources().getDisplayMetrics().heightPixels / 2);
            scroll.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, height));
            content.setOrientation(LinearLayout.VERTICAL);
            content.setPaddingRelative(dp(ScreenColors.SIDE_DP), dp(12), dp(ScreenColors.SIDE_DP), dp(4));
            scroll.addView(content, new ScrollView.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            heading(L10n.t(getContext(), "Installed patches and switches"), SettingsIcons.PATCHED);
            paragraph(L10n.t(getContext(), "Pick the patches in Morphe Manager when you patch the app. The switches "
                + "here only control patches that are in your build. Changing a switch "
                + "doesn't add or remove a patch. Pause keeps your saved choices, but "
                + "anything set while patching stays in the app."));

            heading(L10n.t(getContext(), "Sign in to your existing account"), SettingsIcons.ABOUT);
            paragraph(L10n.t(getContext(), "Use the email on your Pinterest account and a Pinterest password. "
                + "Google sign-in doesn't work with stock Google Play services, because this patched app is "
                + "signed with a different key. Pinterest no longer offers Facebook login. The Fix push "
                + "notifications patch, on by default, lets this app sign up for push notifications."));
            if (PushReadiness.gmsCore()) {
                paragraph(L10n.t(getContext(), "This build sends Google sign-in to microG-RE. Add your Google account in microG-RE first. If your phone limits background apps, let microG-RE start on its own."));
                String mismatch = MicroGTarget.mismatch(getContext());
                if (mismatch != null) paragraph(mismatch);
            }
            paragraph(L10n.t(getContext(), "If you joined through Google or don't know your Pinterest password, choose Forgot your password on Pinterest's login page. Enter the email already linked to that account, then use the reset link sent to your email to set a Pinterest password. It's separate from your Google password. You don't need to unlink Google."));
            action(L10n.t(getContext(), "Pinterest password help"), () -> openHelp(PASSWORD_HELP));

            heading(L10n.t(getContext(), "Supported links"), SettingsIcons.LINKS);
            paragraph(L10n.t(getContext(), "Android may not trust a patched app's links on its own. You can choose "
                + "the web addresses in Android's Open by default settings."));
            links = paragraph("");
            links.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
            action(L10n.t(getContext(), "Open link settings"), this::openLinkSettings);

            heading(L10n.t(getContext(), "Back up before changing builds"), SettingsIcons.TOOLS);
            paragraph(L10n.t(getContext(), "Export settings saves HushPinterest's switches. It doesn't include your "
                + "Pinterest account, pins, downloaded files or Morphe Manager's signing "
                + "key. Keep the settings file and a backup of Manager's signing key "
                + "somewhere you can find them."));
            paragraph(L10n.t(getContext(), "An update signed with the same key keeps the app's data. A build signed "
                + "with a different key can't update this one, and Android may refuse to "
                + "install an older version. If an update is refused, keep the installed "
                + "app and its data."));
            paragraph(L10n.t(getContext(), "Pinterest's data export is separate from Export settings. Pinterest's help page explains how to request your personal data from the account you're already using."));
            action(L10n.t(getContext(), "Pinterest data export help"), () -> openHelp(DATA_HELP));
        }

        boolean alive() {
            return !closed && session == this && dialog != null && dialog.isShowing()
                    && host != null && !host.isFinishing() && !host.isDestroyed();
        }

        void close() {
            closed = true;
            for (Button button : actions) button.setOnClickListener(null);
            actions.clear();
        }

        void refreshLinks() {
            if (alive()) links.setText(SupportedLinks.summary(SupportedLinks.read(getContext())));
        }

        void openLinkSettings() {
            if (!alive()) return;
            for (Intent page : SupportedLinks.settingsIntents(getContext())) {
                try {
                    host.startActivity(page);
                    return;
                } catch (RuntimeException unavailable) {
                    // Some phones expose only the app's own page. Try that fallback next.
                }
            }
            Logger.printInfo(() -> "No settings page opened from setup guidance");
            Utils.showToastLong(L10n.t(getContext(), "Couldn't show Open by default. It's in Pinterest's App info."));
        }

        void openHelp(String address) {
            if (!alive()) return;
            try {
                host.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(address)).addCategory(Intent.CATEGORY_BROWSABLE));
            } catch (RuntimeException unavailable) {
                Logger.printInfo(() -> "No app opened a setup help link");
                Utils.showToastLong(L10n.f(getContext(), "No app can open %1$s.", L10n.isolate(address)));
            }
        }

        void heading(CharSequence text, String glyph) {
            LinearLayout card = new LinearLayout(getContext());
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.TOP);
            card.setPaddingRelative(dp(ScreenColors.CONTENT_DP), dp(16), dp(ScreenColors.CONTENT_DP), dp(8));
            GradientDrawable surface = new GradientDrawable();
            surface.setColor(ScreenColors.DEFAULT.card);
            surface.setStroke(dp(1), ScreenColors.DEFAULT.outline);
            surface.setCornerRadius(dp(ScreenColors.RADIUS_DP));
            card.setBackground(surface);
            ImageView icon = new ImageView(getContext());
            icon.setImageDrawable(SettingsIcons.icon(getContext(), glyph, ScreenColors.DEFAULT.heading));
            icon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            icon.setPadding(dp(8), dp(8), dp(8), dp(8));
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            GradientDrawable badge = new GradientDrawable();
            badge.setColor(ScreenColors.DEFAULT.iconBadge);
            badge.setCornerRadius(dp(8));
            icon.setBackground(badge);
            LinearLayout.LayoutParams iconSize = new LinearLayout.LayoutParams(dp(40), dp(40));
            iconSize.setMarginEnd(dp(12));
            card.addView(icon, iconSize);
            section = new LinearLayout(getContext());
            section.setOrientation(LinearLayout.VERTICAL);
            card.addView(section, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            size.bottomMargin = dp(12);
            content.addView(card, size);
            TextView heading = paragraph(text);
            heading.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            heading.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            heading.setTextColor(ScreenColors.DEFAULT.heading);
            heading.setAccessibilityHeading(true);
            heading.setPaddingRelative(0, 0, 0, dp(8));
        }

        TextView paragraph(CharSequence text) {
            TextView view = new TextView(getContext());
            view.setText(text);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            view.setTextColor(ScreenColors.DEFAULT.summary);
            view.setSingleLine(false);
            view.setMaxLines(Integer.MAX_VALUE);
            view.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);
            view.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            view.setLineSpacing(dp(2), 1);
            view.setPaddingRelative(0, 0, 0, dp(8));
            section.addView(view, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return view;
        }

        void action(CharSequence title, Runnable action) {
            Button button = new Button(getContext());
            button.setText(title);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            button.setAllCaps(false);
            button.setSingleLine(false);
            button.setMaxLines(Integer.MAX_VALUE);
            button.setEllipsize(null);
            button.setGravity(Gravity.CENTER);
            button.setTextColor(ScreenColors.DEFAULT.secondaryActionText());
            button.setMinHeight(dp(48));
            button.setPaddingRelative(dp(ScreenColors.CONTENT_DP), dp(10), dp(ScreenColors.CONTENT_DP), dp(10));
            button.setBackground(ScreenColors.actionBackground(button, false));
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            size.bottomMargin = dp(8);
            section.addView(button, size);
            actions.add(button);
            button.setOnClickListener(view -> { if (alive()) action.run(); });
        }

        int dp(int value) {
            return Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getContext().getResources().getDisplayMetrics()));
        }
    }
}
