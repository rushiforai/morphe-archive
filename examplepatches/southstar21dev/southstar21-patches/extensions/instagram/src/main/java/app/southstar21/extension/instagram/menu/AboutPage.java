package app.southstar21.extension.instagram.menu;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.shared.community.Community;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;

/** About: the same page as in the other apps' menus, with Instagram's own bug reports where the build has them. */
final class AboutPage {
    static final String TITLE = "About";
    static final String LINE = "Versions, source code, bug reports";
    private static final String REPO = "https://github.com/southstar21dev/southstar21-patches";

    private final SettingsMenu menu;

    AboutPage(SettingsMenu menu) {
        this.menu = menu;
    }

    /** The App card's About row, on Home and in search. */
    View row() {
        return line("info", TITLE, LINE, () -> menu.push(this::build, true));
    }

    private View build() {
        Activity activity = menu.activity;
        Fluid.Palette p = menu.pal();
        LinearLayout list = menu.pageList();
        Drawable icon = appIcon();
        if (icon != null) {
            ImageView picture = new ImageView(activity);
            picture.setImageDrawable(icon);
            picture.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(menu.dp(72), menu.dp(72));
            lp.gravity = Gravity.CENTER_HORIZONTAL;
            lp.topMargin = menu.dp(16);
            list.addView(picture, lp);
        }
        TextView name = Fluid.text(activity, Tr.f("southstar21 Patches for %s", "Instagram"), 22, p.text, Fluid.BOLD);
        // The small title fades into the top bar once this has scrolled under it.
        name.setTag("bar_anchor");
        name.setGravity(Gravity.CENTER);
        name.setPadding(menu.dp(12), menu.dp(14), menu.dp(12), 0);
        list.addView(name, SettingsMenu.matchWrap());
        TextView version = Fluid.text(activity, versions(), 14, p.sub, Typeface.DEFAULT);
        version.setGravity(Gravity.CENTER);
        version.setLineSpacing(0, 1.2f);
        version.setPadding(menu.dp(12), menu.dp(6), menu.dp(12), 0);
        list.addView(version, SettingsMenu.matchWrap());

        boolean inApp = Community.canReport();
        list.addView(menu.sectionHeader(null));
        LinearLayout card = menu.cardView();
        card.addView(line("code", "Source code", "On GitHub, free and open source", () -> browse(REPO)));
        card.addView(menu.homeDivider(false));
        card.addView(SettingsMenu.wholeLine(line("send", "Report a bug", inApp ? "No account needed. You can follow it here once it's on GitHub."
                : "Opens a form on GitHub", inApp ? menu.pageBuilders::openBugReports
                : () -> browse(REPO + "/issues/new?template=bug_report.yml"))));
        card.addView(menu.homeDivider(false));
        card.addView(line("copy", "Copy the versions", "To paste in a bug report", this::copyVersions));
        list.addView(card);

        // Community and its bug reports send some of it, once asked to.
        list.addView(menu.footnote(Tr.f(inApp
                ? "Not made by %1$s, nor connected to it. Your settings stay on this phone, except what you share in "
                        + "Community or send in a bug report."
                : "Not made by %1$s, nor connected to it. Your settings stay on this phone.", "Instagram")));
        return menu.page("Patches", TITLE, list, null);
    }

    private View line(String icon, String title, String sub, Runnable onClick) {
        Fluid.Palette p = menu.pal();
        return menu.homeRow(PatchIcons.line(icon, p.icon, menu.density, 22), false, title, sub, null, p.text, true, onClick);
    }

    private Drawable appIcon() {
        try {
            return menu.activity.getPackageManager().getApplicationIcon(menu.activity.getPackageName());
        } catch (Exception e) {
            return null;
        }
    }

    /** The patches', the app's and Android's versions, a line each. */
    private String versions() {
        String app = "";
        try {
            app = menu.activity.getPackageManager().getPackageInfo(menu.activity.getPackageName(), 0).versionName;
        } catch (Exception ignored) {
            // Without it.
        }
        return Tr.f("Patches %s", Changelog.installed()) + "\nInstagram " + app + "\nAndroid " + Build.VERSION.RELEASE;
    }

    private void copyVersions() {
        try {
            ClipboardManager clipboard = (ClipboardManager) menu.activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) return;
            clipboard.setPrimaryClip(ClipData.newPlainText("southstar21 Patches", versions() + "\n" + Build.MANUFACTURER + " " + Build.MODEL)); // i18n: skip
            // Android 13 and newer say so themselves.
            if (Build.VERSION.SDK_INT < 33) Toast.makeText(menu.activity, Tr.t("Copied"), Toast.LENGTH_SHORT).show();
        } catch (RuntimeException e) {
            Log.e(InstagramHooks.TAG, "Copy failed", e);
        }
    }

    private void browse(String url) {
        try {
            menu.activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException e) {
            Toast.makeText(menu.activity, Tr.t("There's no browser to open it in."), Toast.LENGTH_SHORT).show();
        }
    }
}
