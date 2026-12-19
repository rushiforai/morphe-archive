package app.larptok.extension.hub;

import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;


/** The Hub's start page: Logs, Info, the mods, tools, then customization. */
final class MainPage extends HubPage {
    static final String TITLE = "Larptok Hub";

    MainPage(LarptokHubActivity activity, Ui ui) {
        super(activity, ui);
    }

    @Override
    String title() {
        return TITLE;
    }

    @Override
    View content() {
        LinearLayout list = new LinearLayout(activity);
        list.setOrientation(LinearLayout.VERTICAL);
        View header = header();
        if (header != null) list.addView(header);

        list.addView(ui.row(LogsPage.TITLE, "Letzte Larptok-Meldungen und Abstürze", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                LarptokHub.openPage(activity, LarptokHubActivity.PAGE_LOGS);
            }
        }));
        list.addView(ui.row(InfoPage.TITLE, "Version, TikTok-Version, Lizenz", new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                LarptokHub.openPage(activity, LarptokHubActivity.PAGE_INFO);
            }
        }));

        list.addView(ui.sectionHeader("Mods"));
        list.addView(ui.row(VerifiedPage.TITLE, "Verified-Haken für dich und andere Accounts, überall",
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        LarptokHub.openPage(activity, LarptokHubActivity.PAGE_VERIFIED);
                    }
                }));
        list.addView(ui.row(VideoLarpPage.TITLE, "Likes, Kommentare, Speicherungen, Shares und Caption",
                new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        LarptokHub.openPage(activity, LarptokHubActivity.PAGE_VIDEO_LARP);
                    }
                }));

        list.addView(ui.sectionHeader("Tools"));
        link(list, AdSkipperPage.TITLE, "Werbung im Feed automatisch überspringen",
                LarptokHubActivity.PAGE_AD_SKIPPER);
        link(list, SearchHistoryPage.TITLE, "Suchverlauf automatisch löschen",
                LarptokHubActivity.PAGE_SEARCH_HISTORY);
        link(list, SharePinsPage.TITLE, "Kontakte, Apps und Aktionen im Teilen-Menü vorne anpinnen",
                LarptokHubActivity.PAGE_SHARE_PINS);
        toggle(list, "Exakte Zahlen", "1.234.567 statt 1,2 Mio. bei Likes, Kommentaren und mehr",
                app.larptok.extension.tools.ExactCounts.KEY, false);
        toggle(list, "Kein Video-Loop", "Videos bleiben am Ende stehen statt neu zu starten",
                app.larptok.extension.tools.VideoLoop.KEY, false);
        toggle(list, "Screenshots erlauben", "Screenshots und Bildschirmaufnahmen überall, nie schwarz "
                + "(nach Neustart von TikTok)", app.larptok.extension.tools.ScreenCapture.KEY, false);
        toggle(list, "Account-Vorschläge ausblenden", "„Vorgeschlagene Accounts“ in Inbox, Profilen und Feed",
                app.larptok.extension.tools.SuggestedAccounts.KEY, false);

        list.addView(ui.sectionHeader("Customization"));
        link(list, EffectsPage.TITLE, "Schnee, Regen, Konfetti und mehr über der ganzen App",
                LarptokHubActivity.PAGE_EFFECTS);
        link(list, RailPage.TITLE, "Like, Kommentare, Teilen, Speichern und Folgen umsortieren",
                LarptokHubActivity.PAGE_RAIL);
        link(list, FontPage.TITLE, "TikToks Schrift ändern oder eigene Schriftdateien nutzen",
                LarptokHubActivity.PAGE_FONT);
        link(list, IconPage.TITLE, "Eigenes Icon für den Startbildschirm",
                LarptokHubActivity.PAGE_ICON);
        link(list, ProfileFxPage.TITLE, "Animierter Rahmen ums Profilbild und Effekte wie bei Discord Nitro",
                LarptokHubActivity.PAGE_PROFILE_FX);
        link(list, BackgroundPage.TITLE, "Farbe, Muster, Bild, GIF oder Video statt Weiß/Schwarz",
                LarptokHubActivity.PAGE_BACKGROUND);

        ScrollView scroll = new ScrollView(activity);
        scroll.addView(list);
        return scroll;
    }

    private void toggle(LinearLayout list, String title, String subtitle, final String key, boolean fallback) {
        list.addView(ui.switchRow(title, subtitle, app.larptok.extension.LarptokSettings.get(key, fallback),
                new android.widget.CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(android.widget.CompoundButton button, boolean checked) {
                        app.larptok.extension.LarptokSettings.set(key, checked);
                    }
                }));
    }

    /** The Larptok logo and name above the rows. */
    private View header() {
        int id = activity.getResources().getIdentifier("larptok_logo", "drawable", activity.getPackageName());
        if (id == 0) return null;
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.HORIZONTAL);
        box.setGravity(android.view.Gravity.CENTER_VERTICAL);
        box.setPadding(ui.dp(16), ui.dp(16), ui.dp(16), ui.dp(8));
        android.widget.ImageView logo = new android.widget.ImageView(activity);
        logo.setImageResource(id);
        logo.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
        box.addView(logo, new LinearLayout.LayoutParams(ui.dp(56), ui.dp(56)));
        LinearLayout texts = new LinearLayout(activity);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(ui.dp(14), 0, 0, 0);
        android.widget.TextView name = ui.text("Larptok", 22, ui.primary);
        name.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        texts.addView(name);
        texts.addView(ui.text("v" + app.larptok.extension.LarptokInfo.VERSION + " · This app uses code from Morphe", 12, ui.secondary));
        box.addView(texts);
        return box;
    }

    private void link(LinearLayout list, String title, String subtitle, final String page) {
        list.addView(ui.row(title, subtitle, new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                LarptokHub.openPage(activity, page);
            }
        }));
    }
}
