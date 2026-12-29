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
 * Built on SysAdminDoc/hushfeed (GPL-3.0).
 */
package app.hushpinterest.extension.pinterest.settings;

import static app.hushpinterest.extension.pinterest.settings.HushPinterestPreferenceFragment.SOURCE_ADDRESS;
import static app.hushpinterest.extension.pinterest.settings.HushPinterestPreferenceFragment.SOURCE_URL;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.category;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.info;
import static app.hushpinterest.extension.pinterest.settings.SettingsRows.mark;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.preference.Preference;
import android.preference.PreferenceCategory;
import android.preference.PreferenceScreen;

import java.util.Set;

import app.hushpinterest.extension.pinterest.settings.SettingsRows.Row;
import app.hushpinterest.extension.shared.L10n;
import app.hushpinterest.extension.shared.Logger;
import app.hushpinterest.extension.shared.Utils;

/** The About page: versions, the setup guide, the source and the licenses. */
@SuppressWarnings("deprecation")
final class AboutPage {
    private AboutPage() {}

    static void add(HushPinterestPreferenceFragment page, PreferenceScreen screen, Context context, Set<PatchFamily> build) {
        PreferenceCategory about = category(screen, L10n.t("About"));
        about.addPreference(mark(info(context, L10n.t("Version"), L10n.f("HushPinterest %1$s on Pinterest %2$s",
                L10n.isolate(Utils.getPatchesReleaseVersion()), L10n.isolate(Utils.getAppVersionName()))), SettingsIcons.ABOUT));
        // The whole note the main page's card puts in one line, here for good, Got it or not.
        Preference account = new Row(context);
        account.setKey(HushPinterestPreferenceFragment.ABOUT_ACCOUNT);
        account.setTitle(L10n.t("About your account"));
        account.setPersistent(false);
        account.setOnPreferenceClickListener(p -> {
            page.showAccountNote(context);
            return true;
        });
        about.addPreference(mark(account, SettingsIcons.ABOUT));
        // Switches live in one application-wide store, while Pinterest can hold several accounts.
        about.addPreference(mark(info(context, L10n.t("Accounts"), L10n.t("Every switch here applies to all the "
                + "accounts in this Pinterest app, not only the one you have open.")), SettingsIcons.ABOUT));
        // A patch-time fact with no switch: which app this copy is, beside the stock one.
        if (build.contains(PatchFamily.CHANGE_PACKAGE_NAME)) {
            about.addPreference(mark(info(context, L10n.t("Change package name"), L10n.f("This copy runs as %1$s, so it "
                    + "installs beside Pinterest with its own sign-in. Set when patching.",
                    L10n.isolate(context.getPackageName()))), SettingsIcons.ABOUT));
        }

        about.addPreference(mark(new SetupGuidancePreference(context), SettingsIcons.ABOUT));

        Preference source = new Row(context);
        source.setTitle(L10n.t("Source code and issues"));
        source.setSummary(SOURCE_ADDRESS);
        source.setPersistent(false);
        source.setOnPreferenceClickListener(p -> {
            try {
                page.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(SOURCE_URL)));
            } catch (ActivityNotFoundException | SecurityException missing) {
                // No browser, or none switched on. Uncaught, Android's exception closed Pinterest.
                Logger.printInfo(() -> "No app opened the source code link");
                Utils.showToastLong(L10n.f("No app can open %1$s.",
                        L10n.isolate(SOURCE_ADDRESS)));
            }
            return true;
        });
        about.addPreference(mark(source, SettingsIcons.OPENING));

        // Section 7b asks that its notice reach the person using the software, and a file in the
        // repository does not reach them.
        Preference licenses = new Row(context);
        licenses.setTitle(L10n.t("Licenses"));
        licenses.setSummary(L10n.t("GPL-3.0, with the notices of the projects this is built on"));
        licenses.setPersistent(false);
        licenses.setOnPreferenceClickListener(p -> {
            page.showNotice(context);
            return true;
        });
        about.addPreference(mark(licenses, SettingsIcons.LICENSE));
    }
}
