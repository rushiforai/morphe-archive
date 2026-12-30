package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import app.southstar21.extension.shared.community.Community;
import app.southstar21.extension.shared.community.Reports;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Tr;
import app.southstar21.extension.youtubemusic.BuildConfig;

/** About: which patches in which app, their versions, and where they come from. The same page in every app's menu. */
final class AboutPage {
    static final String TITLE = "About", LINE = "Versions, source code, bug reports";
    private static final String APP = "YouTube Music"; // i18n: skip
    private static final String REPO = "https://github.com/southstar21dev/southstar21-patches";

    private AboutPage() {
    }

    static View build(SettingsMenu menu) {
        Activity activity = menu.activity();
        Fluid.Palette p = menu.pal();
        LinearLayout list = menu.pageList();
        try {
            ImageView picture = new ImageView(activity);
            picture.setImageDrawable(activity.getPackageManager().getApplicationIcon(activity.getPackageName()));
            picture.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(menu.dp(72), menu.dp(72));
            lp.gravity = Gravity.CENTER_HORIZONTAL;
            lp.topMargin = menu.dp(16);
            list.addView(picture, lp);
        } catch (Exception ignored) {
            // Without it.
        }
        TextView name = Fluid.text(activity, Tr.f("southstar21 Patches for %s", APP), 22, p.text, Fluid.BOLD);
        // The small title fades into the top bar once this has scrolled under it.
        name.setTag("bar_anchor");
        name.setGravity(Gravity.CENTER);
        name.setPadding(menu.dp(12), menu.dp(14), menu.dp(12), 0);
        list.addView(name, SettingsMenu.matchWrap());
        TextView version = Fluid.text(activity, versions(activity), 14, p.sub, Typeface.DEFAULT);
        version.setGravity(Gravity.CENTER);
        version.setLineSpacing(0, 1.2f);
        version.setPadding(menu.dp(12), menu.dp(6), menu.dp(12), 0);
        list.addView(version, SettingsMenu.matchWrap());

        list.addView(menu.sectionHeader(null));
        LinearLayout card = menu.cardView();
        card.addView(menu.home.actionRow("code", "Source code", "On GitHub, free and open source", () -> browse(activity, REPO)));
        card.addView(menu.home.homeDivider(false));
        Reports reports = menu.reports();
        card.addView(MenuHome.wholeLine(menu.home.actionRow("send", MenuHome.BUG,
                reports != null ? MenuHome.BUG_LINE : "Opens a form on GitHub",
                reports != null ? reports::open : () -> Community.openNewIssue(activity))));
        if (reports == null) {
            card.addView(menu.home.homeDivider(false));
            card.addView(menu.home.actionRow("light", MenuHome.SUGGEST, "Opens a form on GitHub",
                    () -> Community.openNewSuggestion(activity)));
        }
        card.addView(menu.home.homeDivider(false));
        card.addView(menu.home.actionRow("copy", "Copy the versions", "To paste in a bug report", () -> copy(activity)));
        list.addView(card);
        list.addView(menu.footnote(Tr.f(reports != null
                ? "Not made by %1$s, nor connected to it. Your settings stay on this phone, except what you share in "
                + "Community or send in a bug report."
                : "Not made by %1$s, nor connected to it. Your settings stay on this phone.", APP)));
        return menu.page("Patches", TITLE, list);
    }

    /** The patches', the app's and Android's versions, a line each. */
    private static String versions(Activity activity) {
        String app = "", patches = BuildConfig.PATCHES_VERSION;
        try {
            app = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
        } catch (Exception ignored) {
            // Without it.
        }
        return Tr.f("Patches %s", patches.startsWith("v") ? patches : "v" + patches) + "\n" + APP + " " + app
                + "\nAndroid " + Build.VERSION.RELEASE; // i18n: skip
    }

    private static void copy(Activity activity) {
        ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
        if (clipboard == null) return;
        clipboard.setPrimaryClip(ClipData.newPlainText("southstar21 Patches", // i18n: skip
                versions(activity) + "\n" + Build.MANUFACTURER + " " + Build.MODEL));
        // Android 13 and newer say so themselves.
        if (Build.VERSION.SDK_INT < 33) Toast.makeText(activity, Tr.t("Copied"), Toast.LENGTH_SHORT).show();
    }

    private static void browse(Activity activity, String url) {
        try {
            activity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException e) {
            Toast.makeText(activity, Tr.t("There's no browser to open it in."), Toast.LENGTH_SHORT).show();
        }
    }
}
