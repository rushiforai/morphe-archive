package twitchster.extension.twitch;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/**
 * Twitchster's settings, a dialog built in code so that no layout has to be added to the
 * app. Opened from the menu button of the compact landscape home or by a three-finger tap.
 * A row is shown only for a feature whose patch was applied.
 */
final class SettingsDialog {
    private static boolean showing;

    private SettingsDialog() {
    }

    static void show(Activity activity) {
        if (showing || activity.isFinishing()) return;
        float dp = activity.getResources().getDisplayMetrics().density;
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * dp);
        list.setPadding(pad, (int) (8 * dp), pad, (int) (8 * dp));

        note(activity, list, "Changes to the home screen apply after Twitch is closed and opened again.", dp);

        header(activity, list, "Home screen", dp);
        row(activity, list, Tweaks.classicHome, Settings.CLASSIC_HOME, "Classic home screen",
                "Twitch's older home, browse and player screens. The Following and Live tab options below need it.", dp);
        row(activity, list, Tweaks.removeLiveTab, Settings.REMOVE_LIVE, "Remove Live tab",
                "Home has no Live tab and opens on Following.", dp);
        row(activity, list, Tweaks.homeLandscape, Settings.HOME_LANDSCAPE, "Home screen in landscape",
                "Home follows the system's auto-rotate instead of being locked to portrait.", dp);
        row(activity, list, Tweaks.hideSidebar, Settings.HIDE_SIDEBAR, "Hide following sidebar",
                "No permanent list of followed channels beside Home on wide screens.", dp);
        row(activity, list, Tweaks.compactHome, Settings.HIDE_HEADERS, "Hide headers in landscape",
                "In landscape, hides the Following / Clips row and the section titles of the Following tab.", dp);
        row(activity, list, Tweaks.compactHome, Settings.HIDE_NAV, "Menu button instead of bottom bar",
                "In landscape, hides the Home / Browse / Activity / Profile bar. A button at the top right opens it as a menu.", dp);

        if (Tweaks.liveColumns || Tweaks.largeCards || Tweaks.sortViewers) header(activity, list, "Following tab", dp);
        row(activity, list, Tweaks.sortViewers, Settings.SORT_VIEWERS, "Sort live channels by viewers",
                "Most viewers first, every time Twitch starts. Off: the order last chosen in Twitch's own sort menu.", dp);
        row(activity, list, Tweaks.largeCards, Settings.LARGE_CARDS, "Large live channel cards",
                "Each live channel is a card with the picture on top instead of a compact row.", dp);
        if (Tweaks.liveColumns) columns(activity, list, dp);
        if (Tweaks.purpleHome) {
            header(activity, list, "Following tab", dp);
            row(activity, list, true, Settings.CHAT_ABOVE_KEYBOARD, "Chat box above the keyboard",
                    "In landscape, chat moves up while the keyboard is open, so you see what you type.", dp);
            row(activity, list, true, Settings.HIDE_HEADERS, "Smaller section titles in landscape",
                    "In landscape, titles like Your Live Channels are smaller, so two rows of cards fit.", dp);
            row(activity, list, true, Settings.HIDE_NAV, "Menu button instead of top and bottom bars",
                    "In landscape, the top bar and the Following / Discover / Browse / Search bar are hidden. "
                            + "A button at the top right opens them as a menu.", dp);
            columns(activity, list, dp);
        }

        header(activity, list, "Player", dp);
        row(activity, list, Tweaks.drawUnderCutout, Settings.FULL_WIDTH, "Use full width in landscape",
                "The picture and chat use the strip beside the camera cutout.", dp);
        row(activity, list, Tweaks.blackSideBars, Settings.SIDE_BARS, "Black fullscreen side bars",
                "Paints the strip beside the landscape player black.", dp);
        row(activity, list, Tweaks.hideChatModePopup, Settings.CHAT_POPUP, "Hide chat mode popup",
                "No \"Changed to ... / Next Mode\" popup.", dp);
        row(activity, list, Tweaks.hideContentWarnings, Settings.WARNINGS, "Hide content warnings",
                "No \"intended for certain audiences\" label or warning screen.", dp);
        row(activity, list, Tweaks.qualityPerNetwork, Settings.QUALITY_PER_NETWORK, "Separate quality for Wi-Fi and mobile data",
                "The stream quality you pick is remembered separately on Wi-Fi and on mobile data, and used again on that connection.", dp);
        row(activity, list, Tweaks.playerSwipes, Settings.PLAYER_SWIPES, "Volume and brightness swipes",
                "In landscape, drag up or down on the left third of the player for brightness, the right third for volume. "
                        + "Turn off another app's or patch's swipes to avoid both reacting.", dp);
        row(activity, list, Tweaks.topSwipeGuard, Settings.TOP_SWIPE, "Keep top edge swipes for the system",
                "In landscape, a swipe down from the top edge is not passed to the player's gestures.", dp);

        header(activity, list, "Ads", dp);
        row(activity, list, Tweaks.anonymousStream, Settings.ANONYMOUS_STREAM, "Pick an ad-free viewer at stream start",
                "Twitch gives each viewer a break after an ad. When a stream opens, signed-out viewers are checked "
                        + "and a clean one is used; if none is, your own login is kept. Never for channels you subscribe to.", dp);
        row(activity, list, Tweaks.exoBackend, Settings.EXO_BACKEND, "Ask for streams as PurpleTV's Exo player",
                "The stream request names PurpleTV's Exo player instead of Twitch's. Turn off if streams stop loading.", dp);
        row(activity, list, Tweaks.declineAds, Settings.DECLINE_ADS, "Decline ad breaks like PurpleTV",
                "When a stream wants an ad break, the app doesn't ask Twitch for one, as PurpleTV's ad blocker does.", dp);
        Button proxies = new Button(activity);
        proxies.setText("Test for ads");
        proxies.setAllCaps(false);
        proxies.setOnClickListener(v -> ProxyTest.show(activity));
        list.addView(proxies, new LinearLayout.LayoutParams(-2, -2));

        Button report = new Button(activity);
        report.setText("Copy diagnostic report");
        report.setAllCaps(false);
        report.setOnClickListener(v -> Diagnostics.copy(activity));
        LinearLayout.LayoutParams reportParams = new LinearLayout.LayoutParams(-2, -2);
        reportParams.topMargin = (int) (16 * dp);
        list.addView(report, reportParams);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        AlertDialog dialog = new AlertDialog.Builder(activity, android.R.style.Theme_Material_Dialog_Alert)
                .setTitle("Twitchster")
                .setView(scroll)
                .setPositiveButton("Close", null)
                .create();
        dialog.setOnDismissListener(d -> showing = false);
        showing = true;
        dialog.show();
    }

    private static void header(Activity activity, LinearLayout list, String text, float dp) {
        TextView view = new TextView(activity);
        view.setText(text);
        view.setTextSize(13);
        view.setTypeface(Typeface.DEFAULT_BOLD);
        view.setTextColor(0xFFBF94FF);
        view.setPadding(0, (int) (18 * dp), 0, (int) (2 * dp));
        list.addView(view);
    }

    private static void note(Activity activity, LinearLayout list, String text, float dp) {
        TextView view = new TextView(activity);
        view.setText(text);
        view.setTextSize(13);
        view.setTextColor(0xFFADADB8);
        view.setPadding(0, (int) (4 * dp), 0, 0);
        list.addView(view);
    }

    private static void row(Activity activity, LinearLayout list, boolean patched, String key, String title,
                            String summary, float dp) {
        if (!patched) return;
        Switch toggle = new Switch(activity);
        toggle.setText(title);
        toggle.setTextSize(16);
        toggle.setTextColor(Color.WHITE);
        toggle.setChecked(Settings.on(key));
        toggle.setPadding(0, (int) (12 * dp), 0, 0);
        toggle.setOnCheckedChangeListener((button, checked) -> Settings.set(key, checked));
        list.addView(toggle, new LinearLayout.LayoutParams(-1, -2));
        TextView detail = new TextView(activity);
        detail.setText(summary);
        detail.setTextSize(13);
        detail.setTextColor(0xFFADADB8);
        detail.setPadding(0, 0, (int) (56 * dp), 0);
        list.addView(detail);
    }

    private static void columns(Activity activity, LinearLayout list, float dp) {
        LinearLayout line = new LinearLayout(activity);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        line.setPadding(0, (int) (12 * dp), 0, 0);
        TextView title = new TextView(activity);
        title.setText("Live channels per row in landscape");
        title.setTextSize(16);
        title.setTextColor(Color.WHITE);
        line.addView(title, new LinearLayout.LayoutParams(0, -2, 1));
        Button less = new Button(activity);
        less.setText("-");
        TextView value = new TextView(activity);
        value.setTextSize(16);
        value.setTextColor(Color.WHITE);
        value.setGravity(Gravity.CENTER);
        value.setText(String.valueOf(Settings.columns()));
        Button more = new Button(activity);
        more.setText("+");
        View.OnClickListener step = view -> {
            int[] choices = Settings.COLUMN_CHOICES;
            int at = 0;
            for (int i = 0; i < choices.length; i++) {
                if (choices[i] == Settings.columns()) at = i;
            }
            at = Math.max(0, Math.min(choices.length - 1, at + (view == more ? 1 : -1)));
            Settings.setColumns(choices[at]);
            value.setText(String.valueOf(choices[at]));
        };
        less.setOnClickListener(step);
        more.setOnClickListener(step);
        int button = (int) (48 * dp);
        line.addView(less, new LinearLayout.LayoutParams(button, -2));
        line.addView(value, new LinearLayout.LayoutParams((int) (36 * dp), -2));
        line.addView(more, new LinearLayout.LayoutParams(button, -2));
        list.addView(line, new LinearLayout.LayoutParams(-1, -2));
        TextView detail = new TextView(activity);
        detail.setText("1, 2, 3 or 6. Medium-width screens show at most 3.");
        detail.setTextSize(13);
        detail.setTextColor(0xFFADADB8);
        list.addView(detail);
    }
}
