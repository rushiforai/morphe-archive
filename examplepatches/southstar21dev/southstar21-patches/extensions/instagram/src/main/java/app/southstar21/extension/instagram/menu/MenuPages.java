package app.southstar21.extension.instagram.menu;

import static app.southstar21.extension.instagram.menu.MenuRows.CHILD_INDENT;
import static app.southstar21.extension.instagram.menu.SettingsMenu.matchWrap;
import static app.southstar21.extension.instagram.menu.SettingsMenu.GREEN;
import static app.southstar21.extension.instagram.menu.SettingsMenu.ORANGE;
import static app.southstar21.extension.instagram.menu.SettingsMenu.RED;
import static app.southstar21.extension.instagram.menu.SettingsMenu.tagged;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.Icons;
import app.southstar21.extension.shared.settings.Motion;
import app.southstar21.extension.shared.settings.SpringSwitch;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import app.southstar21.extension.instagram.Crashes;
import app.southstar21.extension.instagram.Health;
import app.southstar21.extension.instagram.InstagramHooks;
import app.southstar21.extension.instagram.PatchRegistry;
import app.southstar21.extension.instagram.community.HealthMessages;
import app.southstar21.extension.instagram.compat.Compatibility;
import app.southstar21.extension.instagram.compat.Overlaps;
import app.southstar21.extension.instagram.menu.Changelog;
import app.southstar21.extension.instagram.menu.CompatTiles;
import app.southstar21.extension.instagram.menu.MenuPages;
import app.southstar21.extension.instagram.menu.SettingsMenu;
import app.southstar21.extension.instagram.menu.SettingsMenu.LatePage;
import app.southstar21.extension.instagram.menu.WhatsNew;
import app.southstar21.extension.instagram.settings.ActionSetting;
import app.southstar21.extension.instagram.settings.BooleanSetting;
import app.southstar21.extension.instagram.settings.IntSetting;
import app.southstar21.extension.instagram.settings.PatchSettings;
import app.southstar21.extension.instagram.settings.Setting;
import app.southstar21.extension.instagram.settings.SettingsGroup;
import app.southstar21.extension.instagram.ui.Logo;
import app.southstar21.extension.instagram.ui.PatchIcons;
import app.southstar21.extension.instagram.ui.StatusNote;
import app.southstar21.extension.instagram.ui.StoppedNote;
import app.southstar21.extension.shared.settings.Tr;

/** The menu's pages: the patch list, each patch's page, Customize and About pages, the changelog, Community and Compatibility. */
final class MenuPages {
    private final SettingsMenu settingsMenu;

    MenuPages(SettingsMenu settingsMenu) {
        this.settingsMenu = settingsMenu;
    }

    View buildPatchList() {
        LinearLayout list = settingsMenu.pageList();

        // southstar21.dev's logo as a banner: the mark large, a star circling it, the wordmark under it.
        LogoHero logo = new LogoHero(settingsMenu.activity, settingsMenu.pal().accent);
        logo.setContentDescription(Tr.t("southstar21.dev"));
        // Holding the logo replays the first-launch welcome.
        logo.setOnLongClickListener(v -> {
            v.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS);
            WhatsNew.showWelcome(settingsMenu.activity, settingsMenu.dialog != null ? settingsMenu.dialog.getWindow() : settingsMenu.activity.getWindow(), settingsMenu::closeThen);
            return true;
        });
        float logoUnit = 0f;
        list.addView(logo, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(LogoHero.HEIGHT_DP)));
        settingsMenu.buildHome(list, logoUnit);
        return settingsMenu.shell(settingsMenu.rootBackLabel, true, "Patches", list, null, null,
                settingsMenu.topButton("help", "Welcome guide", () -> WhatsNew.showWelcome(settingsMenu.activity,
                        settingsMenu.dialog != null ? settingsMenu.dialog.getWindow() : settingsMenu.activity.getWindow(), settingsMenu::closeThen)));
    }

    /** Community themes' pages, made the first time Community is opened. */
    private app.southstar21.extension.shared.community.Pages communityPages;

    void openCommunity() {
        if (!app.southstar21.extension.shared.community.CommunityPatch.isIncluded()) {
            settingsMenu.push(this::buildCommunityPage, true);
            return;
        }
        communityPages().open();
    }

    /** A theme's page, from a link to it. */
    void openTheme(String id) {
        if (app.southstar21.extension.shared.community.CommunityPatch.isIncluded()) communityPages().openLinked(id);
    }

    /** Report a bug: Community's bug pages, or GitHub's own form without the Community patch. */
    void openBugReports() {
        if (!app.southstar21.extension.shared.community.Community.canReport()) {
            app.southstar21.extension.shared.community.Community.openNewIssue(settingsMenu.activity);
            return;
        }
        communityPages().reports.open();
    }

    /** Community's "Suggest a feature" row. */
    void openSuggestion() {
        if (!app.southstar21.extension.shared.community.Community.canReport()) {
            app.southstar21.extension.shared.community.Community.openNewSuggestion(settingsMenu.activity);
            return;
        }
        communityPages().reports.suggest();
    }

    /** A new bug report about {@code patch}, from the foot of its page. */
    private void reportBug(PatchSettings patch) {
        reportBug(patch.title);
    }

    /** As above, by the patch's title. */
    void reportBug(String patch) {
        if (!app.southstar21.extension.shared.community.Community.canReport()) {
            app.southstar21.extension.shared.community.Community.openNewIssue(settingsMenu.activity);
            return;
        }
        communityPages().reports.reportBug(patch);
    }

    /** A new report about a crash (see Reports#reportCrash), about {@code patch} or none. */
    void reportCrash(String patch) {
        if (!app.southstar21.extension.shared.community.Community.canReport()) {
            app.southstar21.extension.shared.community.Community.openNewIssue(settingsMenu.activity);
            return;
        }
        communityPages().reports.reportCrash(patch);
    }

    private app.southstar21.extension.shared.community.Pages communityPages() {
        if (communityPages == null) {
            communityPages = new app.southstar21.extension.shared.community.Pages(settingsMenu.activity,
                    new app.southstar21.extension.shared.community.Host() {
                        @Override
                        public void push(PageBuilder page) {
                            settingsMenu.push((LatePage) page::build, true);
                        }

                        @Override
                        public void back() {
                            settingsMenu.pop();
                        }

                        @Override
                        public void refresh() {
                            // An answer can come while a page still slides in: it's drawn once that has settled.
                            if (settingsMenu.animating && !settingsMenu.closing) settingsMenu.pages.postDelayed(this::refresh, 60);
                            else settingsMenu.refreshTop();
                        }

                        @Override
                        public View frame(String backLabel, String title, LinearLayout content) {
                            return settingsMenu.page(backLabel, title, content, null);
                        }

                        @Override
                        public LinearLayout list() {
                            return settingsMenu.pageList();
                        }

                        @Override
                        public void crashLogs() {
                            settingsMenu.push(settingsMenu.crashLogs::buildList, true);
                        }

                        @Override
                        public String crashLogsStatus() {
                            return CrashLogs.status(settingsMenu.activity);
                        }
                    });
        }
        return communityPages;
    }

    /** Without the Community patch: what it is, and how to get it. */
    private View buildCommunityPage() {
        return app.southstar21.extension.shared.community.Pages.unavailable(settingsMenu.activity, () -> {
            if (!settingsMenu.pop()) settingsMenu.close();
        });
    }

    /** Performance: switches for older phones, to turn off what costs the most to draw. */
    View buildPerformancePage() {
        LinearLayout list = settingsMenu.pageList();
        list.addView(app.southstar21.extension.shared.settings.HeroHeader.build(settingsMenu.activity,
                app.southstar21.extension.instagram.preview.PageHeroes.performance(settingsMenu.activity),
                "Performance", Performance.LINE, null, null));
        list.addView(settingsMenu.sectionHeader("Menu"));
        LinearLayout card = settingsMenu.cardView();
        card.addView(settingsMenu.rowKit.switchRow(Performance.LIGHTER_MENU, Performance.LIGHTER_MENU.title,
                Performance.LIGHTER_MENU.summary, on -> {
                    app.southstar21.extension.shared.settings.HeroView.refreshAll();
                    app.southstar21.extension.instagram.liquidglass.BarCard.refreshAll();
                }));
        list.addView(card);
        // A shortcut to Navigation bar's Solid style: by far the lightest bar.
        if (app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch.isIncluded()) {
            list.addView(settingsMenu.sectionHeader("Navigation bar"));
            LinearLayout bar = settingsMenu.cardView();
            bar.addView(settingsMenu.rowKit.switchRow(
                    app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch.SOLID,
                    "Solid navigation bar", "A plain floating bar instead of Liquid Glass: nothing behind it is "
                            + "blurred or bent, so it's by far the lightest. The same as Solid on the Navigation bar "
                            + "page.", on -> {
                        app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch.leaveExpressive();
                        // The menu's own switches and buttons are glass or solid with the bar: the page
                        // is made again (fading over), so the ones on it change too, as on Navigation bar.
                        settingsMenu.replaceTopFading();
                    }));
            list.addView(bar);
        }
        return settingsMenu.page("Patches", "Performance", list, null);
    }

    /**
     * Health: every included patch and whether it works, the parts that stopped (a tap says what
     * happened), and what stopped in the session before this one.
     */
    View buildHealthPage() {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout list = settingsMenu.pageList();
        list.addView(app.southstar21.extension.shared.settings.HeroHeader.build(settingsMenu.activity,
                app.southstar21.extension.instagram.preview.PageHeroes.health(settingsMenu.activity, Health.stoppedCount()), "Health",
                "If a part of a patch runs into something Instagram changed, it switches itself off so Instagram keeps "
                        + "working, and shows up here.", null, null));
        int orange = StoppedNote.color(settingsMenu.dark);

        List<PatchSettings> patches = PatchRegistry.includedPatches();
        List<String> titles = new ArrayList<>();
        list.addView(settingsMenu.sectionHeader("Patches"));
        LinearLayout card = settingsMenu.cardView();
        boolean first = true;
        for (PatchSettings patch : patches) {
            titles.add(patch.title);
            List<Health.Failure> failures = Health.now(patch.title);
            if (!first) card.addView(settingsMenu.homeDivider(true));
            first = false;
            // A known issue I posted for this build shows like a stop, by its level's name.
            HealthMessages.Level issue = null;
            for (HealthMessages.Message m : HealthMessages.of(patch.title)) {
                if (m.isIssue() && (issue == null || m.level == HealthMessages.Level.KNOWN_ISSUE)) issue = m.level;
            }
            String state = !failures.isEmpty() ? "Stopped" : issue != null ? issue.title : "Working";
            card.addView(healthRow(PatchIcons.tile(patch, settingsMenu.density, 34), 34, patch.title, null,
                    state, failures.isEmpty() && issue == null ? p.sub : orange, null));
            for (Health.Failure f : failures) {
                card.addView(settingsMenu.homeDivider(true));
                card.addView(healthRow(null, 34, f.feature, f.typeLine(), "Stopped", orange,
                        () -> StoppedNote.sheet(settingsMenu.activity, p, patch.title, java.util.Collections.singletonList(f),
                                () -> reportBug(patch.title))));
            }
        }
        if (patches.isEmpty()) {
            TextView none = Fluid.text(settingsMenu.activity, "No patches with settings are included in this build.", 15,
                    p.sub, Typeface.DEFAULT);
            none.setPadding(dp(20), dp(16), dp(20), dp(16));
            card.addView(none);
        }
        list.addView(card);

        // This session's failures of a patch that isn't listed above, and the last session's.
        List<Health.Failure> other = new ArrayList<>();
        for (Health.Failure f : Health.snapshot()) {
            if (f.lastSession || !titles.contains(f.patch)) other.add(f);
        }
        if (!other.isEmpty()) {
            list.addView(settingsMenu.sectionHeader("From the last session"));
            LinearLayout old = settingsMenu.cardView();
            for (int i = 0; i < other.size(); i++) {
                Health.Failure f = other.get(i);
                if (i > 0) old.addView(settingsMenu.homeDivider(true));
                old.addView(healthRow(null, 34, f.feature, f.patch + ", " + f.typeLine(), null, orange,
                        () -> StoppedNote.sheet(settingsMenu.activity, p, f.patch, java.util.Collections.singletonList(f),
                                () -> reportBug(f.patch))));
            }
            list.addView(old);
        }
        // My status messages for this build, shown only when there is one; filled in again when a
        // newer answer comes while the page is open.
        LinearLayout fromMe = new LinearLayout(settingsMenu.activity);
        fromMe.setOrientation(LinearLayout.VERTICAL);
        fillHealthMessages(fromMe);
        list.addView(fromMe, matchWrap());
        HealthMessages.refreshForPage(() -> {
            if (fromMe.isAttachedToWindow()) fillHealthMessages(fromMe);
        });
        list.addView(settingsMenu.sectionFooter("A stopped part stays off until Instagram restarts. Failures are kept "
                + "until then, and shown here as the last session's after it. An Instagram update clears them."));
        return settingsMenu.page("Patches", "Health", list, null);
    }

    /** Health's "From southstar21" card: my status messages for this build, or nothing at all. */
    private void fillHealthMessages(LinearLayout box) {
        box.removeAllViews();
        List<HealthMessages.Message> messages = HealthMessages.all();
        if (messages.isEmpty()) return;
        Fluid.Palette p = settingsMenu.pal();
        box.addView(settingsMenu.sectionHeader("From southstar21"));
        LinearLayout card = settingsMenu.cardView();
        for (int i = 0; i < messages.size(); i++) {
            HealthMessages.Message m = messages.get(i);
            if (i > 0) card.addView(settingsMenu.homeDivider(true));
            LinearLayout row = settingsMenu.rowContainer(dp(56));
            row.setGravity(Gravity.TOP);
            row.setPaddingRelative(dp(20), dp(12), dp(18), dp(12));
            View dot = new View(settingsMenu.activity);
            dot.setBackground(Fluid.pill(StatusNote.color(m.level, settingsMenu.dark)));
            LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(8), dp(8));
            dotLp.topMargin = dp(7);
            row.addView(dot, dotLp);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lp.setMarginStart(dp(14));
            row.addView(settingsMenu.labels(m.about(), m.text, false), lp);
            TextView level = Fluid.text(settingsMenu.activity, m.level.title, 14, StatusNote.color(m.level,
                    settingsMenu.dark), Fluid.MEDIUM);
            level.setSingleLine(true);
            LinearLayout.LayoutParams levelLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            levelLp.setMarginStart(dp(10));
            row.addView(level, levelLp);
            card.addView(row);
        }
        box.addView(card);
    }

    /**
     * A Health row: an icon (or room for one), a name, a line under it, and a status at the end;
     * a chevron and a tap when {@code onClick} is given.
     */
    private View healthRow(android.graphics.drawable.Drawable icon, int iconDp, String title, String sub, String status,
                           int statusColor, Runnable onClick) {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout row = settingsMenu.rowContainer(dp(sub != null ? 62 : 56));
        // A part sits under its patch, in line with the patch's name.
        if (icon != null) {
            ImageView tile = new ImageView(settingsMenu.activity);
            tile.setImageDrawable(icon);
            row.addView(tile, new LinearLayout.LayoutParams(dp(iconDp), dp(iconDp)));
        } else {
            row.addView(new View(settingsMenu.activity), new LinearLayout.LayoutParams(dp(iconDp), 1));
        }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginStart(dp(14));
        LinearLayout words = settingsMenu.labels(title, sub, false);
        row.addView(words, lp);
        if (status != null) {
            TextView value = Fluid.text(settingsMenu.activity, status, 14, statusColor, Fluid.MEDIUM);
            value.setSingleLine(true);
            LinearLayout.LayoutParams valueLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            valueLp.setMarginStart(dp(10));
            row.addView(value, valueLp);
        }
        if (onClick != null) {
            row.addView(settingsMenu.chevron());
            row.setBackground(settingsMenu.rowHighlight());
            row.setOnClickListener(v -> {
                if (!settingsMenu.animating) onClick.run();
            });
        }
        return row;
    }

    /** Every version's changes for Instagram, newest first, one card each. */
    View buildChangelogPage() {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout list = settingsMenu.pageList();
        list.addView(app.southstar21.extension.shared.settings.HeroHeader.build(settingsMenu.activity,
                app.southstar21.extension.instagram.preview.PageHeroes.changelog(settingsMenu.activity,
                        app.southstar21.extension.instagram.BuildConfig.PATCHES_VERSION), "Changelog",
                "Instagram changes only", null, null));

        // Pre-releases or releases: opens on the kind that's installed.
        List<Changelog.Version> all = Changelog.all();
        int pre = 0;
        for (Changelog.Version v : all) if (v.name.contains("-")) pre++;
        boolean anyPre = pre > 0, anyRelease = pre < all.size();
        LinearLayout cards = new LinearLayout(settingsMenu.activity);
        cards.setOrientation(LinearLayout.VERTICAL);
        int[] shown = {Changelog.installed() != null && Changelog.installed().contains("-") || !anyRelease ? 0 : 1};
        Runnable fill = () -> {
            cards.removeAllViews();
            for (Changelog.Version version : all) {
                if (anyPre && anyRelease && version.name.contains("-") != (shown[0] == 0)) continue;
                LinearLayout.LayoutParams cardLp = matchWrap();
                cardLp.topMargin = dp(12);
                cards.addView(WhatsNew.releaseCard(settingsMenu.activity, p, version), cardLp);
            }
        };
        if (anyPre && anyRelease) {
            Fluid.Segmented kinds = new Fluid.Segmented(settingsMenu.activity, p, new String[]{"Pre-releases", "Releases"},
                    shown[0], 40, 14);
            kinds.setListener(index -> {
                shown[0] = index;
                // The page keeps its height while the cards change, so it doesn't jump.
                cards.setMinimumHeight(cards.getHeight());
                fill.run();
                cards.post(() -> cards.setMinimumHeight(0));
            });
            LinearLayout.LayoutParams kindsLp = matchWrap();
            kindsLp.topMargin = dp(12);
            list.addView(kinds, kindsLp);
        }
        fill.run();
        list.addView(cards, matchWrap());
        list.addView(settingsMenu.sectionFooter("Other apps' changes and the links to commits and issues are left out."));
        return settingsMenu.page("Patches", "Changelog", list, null);
    }

    /**
     * {@code source} next to these patches: the overlaps that are on right now, each with a choice
     * of whose setting to keep, then every known conflict, on or not. Nothing is turned off until
     * a choice is tapped.
     */
    View buildCompatibilityPage(Compatibility.Source source) {
        Fluid.Palette p = settingsMenu.pal();
        String name = source.title;
        LinearLayout list = settingsMenu.pageList();
        boolean installed = source.installed();
        List<Overlaps.Overlap> overlaps = Overlaps.now(source);

        // The header: their tile linked to ours, over a soft light of both colors.
        LinearLayout header = new LinearLayout(settingsMenu.activity);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER_HORIZONTAL);
        header.setPadding(0, dp(12), 0, dp(10));
        header.setBackground(CompatTiles.glow(CompatTiles.colorOf(name), p.accent, settingsMenu.dark));
        LinearLayout pair = new LinearLayout(settingsMenu.activity);
        pair.setGravity(Gravity.CENTER);
        ImageView theirsTile = new ImageView(settingsMenu.activity);
        theirsTile.setImageDrawable(CompatTiles.letter(name.substring(0, 1), CompatTiles.colorOf(name)));
        theirsTile.setElevation(dp(6));
        pair.addView(theirsTile, new LinearLayout.LayoutParams(dp(68), dp(68)));
        ImageView link = new ImageView(settingsMenu.activity);
        link.setImageDrawable(PatchIcons.line("link", p.sub, settingsMenu.density, 14, 2.4f));
        link.setScaleType(ImageView.ScaleType.CENTER);
        GradientDrawable linkBg = new GradientDrawable();
        linkBg.setShape(GradientDrawable.OVAL);
        linkBg.setColor(p.card);
        linkBg.setStroke(dp(2), p.bg);
        link.setBackground(linkBg);
        link.setElevation(dp(8));
        LinearLayout.LayoutParams linkLp = new LinearLayout.LayoutParams(dp(30), dp(30));
        linkLp.setMarginStart(-dp(8));
        linkLp.setMarginEnd(-dp(8));
        pair.addView(link, linkLp);
        ImageView oursTile = new ImageView(settingsMenu.activity);
        oursTile.setImageDrawable(CompatTiles.mark());
        oursTile.setElevation(dp(6));
        pair.addView(oursTile, new LinearLayout.LayoutParams(dp(68), dp(68)));
        pair.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
        header.addView(pair);
        TextView title = Fluid.text(settingsMenu.activity, name, 28, p.text, Fluid.SEMIBOLD);
        title.setLetterSpacing(-0.02f);
        title.setTag("bar_anchor");
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, dp(16), 0, 0);
        header.addView(title);
        TextView status = Fluid.text(settingsMenu.activity, "", 12, p.text, Fluid.BOLD);
        status.setPadding(dp(9), dp(4), dp(9), dp(4));
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.topMargin = dp(10);
        header.addView(status, statusLp);
        Runnable updateStatus = () -> {
            int left = 0;
            for (Overlaps.Overlap o : overlaps) if (Overlaps.side(o) == Overlaps.Side.NONE) left++;
            String words;
            int color;
            if (!installed) {
                words = "Not installed";
                color = p.sub;
            } else if (source.paused()) {
                words = "Paused";
                color = p.sub;
            } else if (overlaps.isEmpty()) {
                words = "Nothing overlaps";
                color = GREEN;
            } else if (left == 0) {
                words = "All picked";
                color = GREEN;
            } else {
                words = Tr.n(left, "1 overlap to pick", "%s overlaps to pick");
                color = ORANGE;
            }
            status.setText(Tr.t(words));
            int ink = settingsMenu.dark ? lightenInk(color) : darkenInk(color);
            status.setTextColor(ink);
            status.setBackground(Fluid.pill((color & 0x00FFFFFF) | (settingsMenu.dark ? 0x33000000 : 0x1F000000)));
        };
        updateStatus.run();
        list.addView(header);

        if (!overlaps.isEmpty()) {
            list.addView(settingsMenu.sectionHeader("Overlaps"));
            LinearLayout card = settingsMenu.cardView();
            for (int i = 0; i < overlaps.size(); i++) {
                if (i > 0) card.addView(settingsMenu.dividerView(20));
                card.addView(overlapRow(overlaps.get(i), updateStatus));
            }
            card.addView(settingsMenu.dividerView(20));
            TextView all = Fluid.text(settingsMenu.activity, "Keep southstar21 for all", 16, p.accentInk, Fluid.BOLD);
            all.setGravity(Gravity.CENTER);
            all.setMinHeight(dp(54));
            all.setBackground(settingsMenu.ripple());
            all.setOnClickListener(v -> {
                boolean restart = false;
                List<String> skipped = new ArrayList<>();
                for (Overlaps.Overlap o : overlaps) {
                    if (o.cantTurnOff == null) restart |= Overlaps.keep(o, Overlaps.Side.OURS);
                    else if (Overlaps.side(o) != Overlaps.Side.OURS) skipped.add(o.theirs);
                }
                if (!skipped.isEmpty()) {
                    // Their side of these can't be switched from here: say which, and where to look.
                    Toast.makeText(settingsMenu.activity, Tr.f(skipped.size() == 1
                            ? "%s stays: it can't be turned off from here. Tap southstar21 on its row to see how."
                            : "%s stay: it can't be turned off from here. Tap southstar21 on its row to see how.",
                            Tr.list(skipped)), Toast.LENGTH_LONG).show();
                }
                fixed(restart);
            });
            card.addView(all, matchWrap());
            list.addView(card);
            list.addView(settingsMenu.sectionFooter("Nothing changes until you pick."));
        } else if (installed && !source.paused()) {
            list.addView(settingsMenu.sectionHeader(null));
            LinearLayout card = settingsMenu.cardView();
            card.addView(statusRow(Icons.Glyph.CHECK, GREEN, "Nothing overlaps",
                    Tr.f("None of your %s settings change what yours do.", name)));
            list.addView(card);
        }

        // Always listed, installed or not: what to expect before combining the two.
        List<Overlaps.Known> known = Overlaps.known(source);
        if (!known.isEmpty()) {
            LinearLayout heading = new LinearLayout(settingsMenu.activity);
            heading.setGravity(Gravity.CENTER_VERTICAL);
            heading.setPadding(dp(16), dp(22), dp(16), dp(10));
            heading.addView(Fluid.text(settingsMenu.activity, "Known conflicts", 14, p.sub, Fluid.MEDIUM));
            TextView count = Fluid.text(settingsMenu.activity, String.valueOf(known.size()), 12, p.sub, Fluid.BOLD);
            count.setPadding(dp(7), dp(3), dp(7), dp(3));
            count.setBackground(Fluid.pill(p.idle));
            LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            countLp.setMarginStart(dp(8));
            heading.addView(count, countLp);
            list.addView(heading);
            LinearLayout card = settingsMenu.cardView();
            card.setPadding(dp(8), dp(6), dp(8), dp(6));
            int shown = 5;
            List<View> more = new ArrayList<>();
            for (int i = 0; i < known.size(); i++) {
                View row = knownRow(known.get(i));
                if (i >= shown) {
                    row.setVisibility(View.GONE);
                    more.add(row);
                }
                card.addView(row);
            }
            if (!more.isEmpty()) {
                LinearLayout toggle = new LinearLayout(settingsMenu.activity);
                toggle.setGravity(Gravity.CENTER);
                toggle.setMinimumHeight(dp(48));
                TextView words = Fluid.text(settingsMenu.activity, Tr.f("Show %s more", more.size()), 15, p.accentInk, Fluid.BOLD);
                toggle.addView(words);
                ImageView arrow = new ImageView(settingsMenu.activity);
                arrow.setImageDrawable(PatchIcons.line("chev", p.accentInk, settingsMenu.density, 13, 2.8f));
                arrow.setRotation(90);
                LinearLayout.LayoutParams arrowLp = new LinearLayout.LayoutParams(dp(13), dp(13));
                arrowLp.setMarginStart(dp(6));
                toggle.addView(arrow, arrowLp);
                toggle.setBackground(settingsMenu.ripple());
                toggle.setOnClickListener(v -> {
                    boolean open = !Boolean.TRUE.equals(toggle.getTag());
                    toggle.setTag(open);
                    for (View row : more) {
                        if (open) Motion.expand(row);
                        else Motion.collapse(row, 1f);
                    }
                    words.setText(open ? Tr.t("Show fewer") : Tr.f("Show %s more", more.size()));
                    arrow.animate().rotation(open ? -90 : 90).setDuration(Motion.SLOW).setInterpolator(Motion.EASE).start();
                });
                card.addView(toggle, matchWrap());
            }
            list.addView(card);
            list.addView(settingsMenu.sectionFooter(Tr.t("Tap one to see what happens with both on.") + " " + source.tested()));
        }

        if (installed) {
            list.addView(settingsMenu.sectionHeader(null));
            TextView open = Fluid.text(settingsMenu.activity, Tr.f("Open %s settings", name), 17, p.text, Fluid.REGULAR);
            open.setGravity(Gravity.CENTER);
            open.setMinHeight(dp(54));
            open.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null,
                    PatchIcons.line("external", p.sub, settingsMenu.density, 16, 2.2f), null);
            open.setCompoundDrawablePadding(dp(8));
            open.setPadding(dp(20), 0, dp(20), 0);
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(p.card);
            shape.setCornerRadius(dp(27));
            shape.setStroke(Math.max(1, dp(1)), p.rim);
            open.setBackground(shape);
            Fluid.press(open, 0.97f, 0.97f);
            open.setOnClickListener(v -> {
                settingsMenu.closeThen(() -> {
                    if (!Compatibility.openSettings(source, settingsMenu.activity)) {
                        Toast.makeText(settingsMenu.activity, Tr.t(source.settingsHint), Toast.LENGTH_LONG).show();
                    }
                });
            });
            LinearLayout.LayoutParams openLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            openLp.gravity = Gravity.CENTER_HORIZONTAL;
            list.addView(open, openLp);
        }
        // No icon flies to this header: it's two tiles and a link, so it slides in with the page.
        return settingsMenu.page("Patches", name, list, null);
    }

    private static int lightenInk(int color) {
        return Color.rgb(Color.red(color) + (255 - Color.red(color)) * 35 / 100,
                Color.green(color) + (255 - Color.green(color)) * 35 / 100,
                Color.blue(color) + (255 - Color.blue(color)) * 35 / 100);
    }

    private static int darkenInk(int color) {
        return Color.rgb(Color.red(color) * 70 / 100, Color.green(color) * 70 / 100, Color.blue(color) * 70 / 100);
    }

    /**
     * An overlap that's on: its tile and topic, a line saying what the pick does, and a switch
     * between theirs and ours with nothing picked until it's tapped.
     */
    private View overlapRow(Overlaps.Overlap o, Runnable onPicked) {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout row = new LinearLayout(settingsMenu.activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPadding(dp(16), dp(14), dp(16), dp(14));

        LinearLayout top = new LinearLayout(settingsMenu.activity);
        top.setGravity(Gravity.CENTER_VERTICAL);
        ImageView tile = new ImageView(settingsMenu.activity);
        tile.setImageDrawable(CompatTiles.topic(settingsMenu.activity, o.icon, o.color));
        top.addView(tile, new LinearLayout.LayoutParams(dp(34), dp(34)));
        LinearLayout words = new LinearLayout(settingsMenu.activity);
        words.setOrientation(LinearLayout.VERTICAL);
        LinearLayout nameRow = new LinearLayout(settingsMenu.activity);
        nameRow.setGravity(Gravity.CENTER_VERTICAL);
        nameRow.addView(Fluid.text(settingsMenu.activity, o.topic, 17, p.text, Fluid.REGULAR));
        if (o.crash) {
            TextView crash = Fluid.betaBadge(settingsMenu.activity, p);
            crash.setText(Tr.t("Crashes"));
            // Red, not Beta's orange: it's a warning.
            crash.setTextColor(settingsMenu.dark ? lightenInk(RED) : RED);
            crash.setBackground(Fluid.pill((RED & 0x00FFFFFF) | (settingsMenu.dark ? 0x33000000 : 0x1F000000)));
            LinearLayout.LayoutParams crashLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            crashLp.setMarginStart(dp(8));
            nameRow.addView(crash, crashLp);
        }
        words.addView(nameRow);
        TextView line = Fluid.text(settingsMenu.activity, "", 14, p.sub, Typeface.DEFAULT);
        line.setPadding(0, dp(3), 0, 0);
        words.addView(line);
        LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wordsLp.setMarginStart(dp(12));
        top.addView(words, wordsLp);
        row.addView(top);

        Overlaps.Side side = Overlaps.side(o);
        int chosen = side == Overlaps.Side.THEIRS ? 0 : side == Overlaps.Side.OURS ? 1 : -1;
        Fluid.Segmented keep = new Fluid.Segmented(settingsMenu.activity, p, new String[]{o.source.title, "southstar21"},
                chosen, 42, 14);
        keep.accent();
        // "Look's Font", not "Look > Font", which reads as "greater than" out loud.
        keep.setContentDescription(Tr.f("Keep %1$s's %2$s or your %3$s", o.source.title, o.theirs, Tr.path(o.ours)));
        Runnable describe = () -> {
            Overlaps.Side now = Overlaps.side(o);
            if (now == Overlaps.Side.OURS) {
                line.setText(Tr.t(Overlaps.keepOursText(o)));
                line.setTextColor(p.accentInk);
            } else if (now == Overlaps.Side.THEIRS) {
                line.setText(Tr.t(Overlaps.keepTheirsText(o)));
                line.setTextColor(p.accentInk);
            } else {
                line.setText(Tr.f("%1$s and %2$s", o.theirs, Tr.path(o.ours)));
                line.setTextColor(p.sub);
            }
        };
        describe.run();
        keep.setListener(index -> {
            Overlaps.Side before = Overlaps.side(o);
            Overlaps.Side pick = index == 0 ? Overlaps.Side.THEIRS : Overlaps.Side.OURS;
            if (pick == Overlaps.Side.OURS && o.cantTurnOff != null) {
                Toast.makeText(settingsMenu.activity, Tr.t(o.cantTurnOff), Toast.LENGTH_LONG).show();
                keep.setChosen(before == Overlaps.Side.THEIRS ? 0 : -1, false);
                return;
            }
            if (Overlaps.keep(o, pick)) settingsMenu.markRestartNeeded();
            describe.run();
            onPicked.run();
        });
        LinearLayout.LayoutParams keepLp = matchWrap();
        keepLp.topMargin = dp(12);
        row.addView(keep, keepLp);
        return row;
    }

    /** Marks a known conflict's details as folding away, so a tap mid-fold opens them again. */
    private static final int R_CLOSING = 0x7f5a0002;

    /**
     * A known conflict: a tinted tile, their setting and ours under it. Tapping it shows what
     * happens with both on.
     */
    private View knownRow(Overlaps.Known k) {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout row = new LinearLayout(settingsMenu.activity);
        row.setOrientation(LinearLayout.VERTICAL);
        row.setPaddingRelative(dp(8), dp(10), dp(10), dp(10));
        GradientDrawable openBg = new GradientDrawable();
        openBg.setCornerRadius(dp(16));
        openBg.setColor(Color.TRANSPARENT);
        row.setBackground(openBg);

        LinearLayout top = new LinearLayout(settingsMenu.activity);
        top.setGravity(Gravity.CENTER_VERTICAL);
        ImageView tile = new ImageView(settingsMenu.activity);
        tile.setImageDrawable(CompatTiles.topic(settingsMenu.activity, k.icon, k.color));
        top.addView(tile, new LinearLayout.LayoutParams(dp(34), dp(34)));
        LinearLayout words = new LinearLayout(settingsMenu.activity);
        words.setOrientation(LinearLayout.VERTICAL);
        TextView theirs = Fluid.text(settingsMenu.activity, k.theirs, 17, p.text, Fluid.REGULAR);
        words.addView(theirs);
        TextView ours = Fluid.text(settingsMenu.activity, Tr.path(k.ours), 13, p.sub, Typeface.DEFAULT);
        ours.setCompoundDrawablesRelativeWithIntrinsicBounds(
                PatchIcons.line("swap", p.sub, settingsMenu.density, 12, 2.4f), null, null, null);
        ours.setCompoundDrawablePadding(dp(6));
        ours.setPadding(0, dp(4), 0, 0);
        words.addView(ours);
        LinearLayout.LayoutParams wordsLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        wordsLp.setMarginStart(dp(12));
        top.addView(words, wordsLp);
        ImageView chev = settingsMenu.disclosure();
        top.addView(chev);
        row.addView(top);

        TextView what = Fluid.text(settingsMenu.activity, k.what, 14, p.text, Typeface.DEFAULT);
        what.setLineSpacing(0, 1.2f);
        what.setPadding(dp(12), dp(10), dp(12), dp(10));
        GradientDrawable box = new GradientDrawable();
        box.setCornerRadius(dp(12));
        box.setColor(settingsMenu.dark ? 0xFF141417 : 0xFFEDEEF2);
        what.setBackground(box);
        // The box's gap and indent are the holder's padding, so they fold with it, not snap.
        FrameLayout holder = new FrameLayout(settingsMenu.activity);
        holder.setPaddingRelative(dp(46), dp(10), 0, 0);
        holder.setClipToPadding(false);
        holder.addView(what, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        holder.setVisibility(View.GONE);
        row.addView(holder, matchWrap());

        int openColor = settingsMenu.dark ? 0xFF232328 : 0x0F000000;
        float[] lit = {0f};
        android.animation.ValueAnimator[] fade = {null};
        row.setContentDescription(Tr.f("%1$s and %2$s", k.theirs, Tr.path(k.ours)));
        row.setOnClickListener(v -> {
            boolean open = holder.getVisibility() != View.VISIBLE || holder.getTag(R_CLOSING) != null;
            holder.setTag(R_CLOSING, open ? null : Boolean.TRUE);
            if (open) {
                what.setTranslationY(-dp(8));
                what.animate().translationY(0f).setDuration(Motion.SLOW).setInterpolator(Motion.EASE).start();
                Motion.expand(holder);
            } else {
                what.animate().translationY(-dp(6)).setDuration(280).setInterpolator(Motion.EASE).start();
                Motion.collapse(holder, 1f);
            }
            // The row's highlight fades with the fold.
            if (fade[0] != null) fade[0].cancel();
            float from = lit[0], to = open ? 1f : 0f;
            fade[0] = android.animation.ValueAnimator.ofFloat(from, to);
            fade[0].setDuration(open ? 320 : 280);
            fade[0].setInterpolator(Motion.EASE);
            fade[0].addUpdateListener(an -> {
                lit[0] = (float) an.getAnimatedValue();
                int alpha = Math.round((openColor >>> 24) * lit[0]);
                openBg.setColor((alpha << 24) | (openColor & 0xFFFFFF));
            });
            fade[0].start();
            chev.animate().rotation(open ? 90 : 0).setDuration(Motion.SLOW).setInterpolator(Motion.EASE).start();
        });
        return row;
    }

    /** An icon, a title and a summary, with nothing to tap. */
    private View statusRow(Icons.Glyph glyph, int color, String title, String summary) {
        LinearLayout row = settingsMenu.rowContainer(dp(62));
        row.addView(settingsMenu.iconView(glyph, color, 34));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMarginStart(dp(12));
        row.addView(settingsMenu.labels(title, summary, false), lp);
        return row;
    }

    /** After turning another set's settings off: shows the restart banner if needed, and redraws the page. */
    private void fixed(boolean restart) {
        if (restart) settingsMenu.markRestartNeeded();
        settingsMenu.replaceTop();
    }

    /** Opens a patch's full screen editor that is its page; the list refreshes once it closes. */
    void openStudio(PatchSettings patch, Setting focus) {
        try {
            // A patch's row hands over its icon, which flies into the studio.
            View from = settingsMenu.sharedIcon;
            settingsMenu.sharedIcon = null;
            patch.studio.open(settingsMenu.activity, focus, settingsMenu::replaceTop, from);
        } catch (Throwable t) {
            android.util.Log.e(app.southstar21.extension.instagram.InstagramHooks.TAG, "Editor failed", t);
        }
    }

    View buildPatchPage(PatchSettings patch) {
        LinearLayout list = settingsMenu.pageList();
        if (patch.hero != null) {
            View header = heroHeader(patch);
            if (header != null) list.addView(header);
            else list.addView(settingsMenu.bigTitle(patch.title, patch.description, patch.beta));
        } else {
            list.addView(settingsMenu.bigTitle(patch.title, patch.description, patch.beta));
        }

        List<View> dependent = new ArrayList<>();

        // The patch's own switch, in a card of its own, with its colored icon.
        settingsMenu.restartNames.put(patch.enabled.key, patch.title);
        TextView offHint = settingsMenu.footnote(patch.pageSettings().isEmpty()
                ? "While it's off, Instagram works as without the patch."
                : "While it's off, Instagram works as without the patch. Your settings here are kept.");
        offHint.setVisibility(patch.enabled.get() ? View.GONE : View.VISIBLE);
        ImageView tile = new ImageView(settingsMenu.activity);
        tile.setImageDrawable(PatchIcons.tile(patch, settingsMenu.density, 34));
        settingsMenu.helpPatch = patch;
        // The patch's own switch as the On bar, with its colored icon (which flies in from the
        // home row), its state word and its "?". A long press opens its menu like any row's.
        BooleanSetting enabledSetting = patch.enabled;
        SpringSwitch toggle = new SpringSwitch(settingsMenu.activity, settingsMenu.dark, settingsMenu.pal().accent);
        toggle.setChecked(enabledSetting.get(), false);
        toggle.setContentDescription(Tr.t(patch.title));
        toggle.setListener(enabled -> {
            enabledSetting.set(enabled);
            settingsMenu.trackChange(enabledSetting, !enabled, enabled);
            settingsMenu.refreshDots(enabledSetting);
            settingsMenu.updateMasterWord();
            settingsMenu.setEnabled(dependent, enabled);
            settingsMenu.refreshApplies();
            if (enabled) Motion.collapse(offHint);
            else Motion.expand(offHint);
        });
        LinearLayout main = Fluid.onBar(settingsMenu.activity, settingsMenu.pal(), toggle, tile, 34);
        if (!TextUtils.isEmpty(enabledSetting.help)) {
            Fluid.onBarExtra(main, settingsMenu.helpButton(patch.title, enabledSetting));
        }
        settingsMenu.attachLongPress(main, enabledSetting);
        settingsMenu.masterRow = main;
        settingsMenu.masterPatch = patch;
        settingsMenu.updateMasterWord();
        LinearLayout.LayoutParams mainLp = matchWrap();
        mainLp.topMargin = dp(12);
        list.addView(main, mainLp);
        list.addView(offHint, matchWrap());
        View stopped = StoppedNote.line(settingsMenu.activity, settingsMenu.pal(), patch.title, 16,
                () -> reportBug(patch));
        if (stopped != null) list.addView(stopped, matchWrap());
        View status = StatusNote.lines(settingsMenu.activity, settingsMenu.pal(), patch.title, 16);
        if (status != null) list.addView(status, matchWrap());

        boolean bar = patch == app.southstar21.extension.instagram.liquidglass.LiquidGlassNavBarPatch.SETTINGS;
        if (bar) {
            // The style isn't only the bar's: it's picked on its own page.
            LinearLayout style = settingsMenu.homeCard();
            style.addView(settingsMenu.stylePages.row());
            LinearLayout.LayoutParams styleLp = matchWrap();
            styleLp.topMargin = dp(12);
            list.addView(style, styleLp);
        }
        if (patch.header != null) {
            View block = null;
            try {
                block = patch.header.create(settingsMenu.activity, () -> {
                    // The garage may have changed the color the menu takes from the bar.
                    settingsMenu.forgetColors();
                    settingsMenu.replaceTopFading();
                });
            } catch (Throwable t) {
                android.util.Log.e(app.southstar21.extension.instagram.InstagramHooks.TAG, "Header failed", t);
            }
            if (block != null) {
                // The cards' picture, for when the menu opened right on this page.
                if (bar) settingsMenu.stylePages.redrawWithPicture(block);
                LinearLayout.LayoutParams blockLp = matchWrap();
                boolean choice = bar && app.southstar21.extension.instagram.liquidglass.InstagramStyle.current()
                        == app.southstar21.extension.instagram.liquidglass.InstagramStyle.EXPRESSIVE;
                if (choice) {
                    View heading = settingsMenu.sectionHeader("Bar");
                    list.addView(heading);
                    dependent.add(heading);
                } else {
                    blockLp.topMargin = dp(bar ? 12 : 16);
                }
                list.addView(block, blockLp);
                dependent.add(block);
            }
        }

        PatchSettings.CustomizePage page = patch.activeCustomizePage();
        if (page != null && page.preview != null) {
            View space = settingsMenu.sectionHeader(null);
            list.addView(space);
            LinearLayout customize = settingsMenu.cardView();
            customize.addView(settingsMenu.rowKit.navigationRow(page.title, page.summary,
                    "", () -> settingsMenu.push(() -> buildCustomizePage(patch, page), true)));
            list.addView(customize);
            dependent.add(space);
            dependent.add(customize);
        }

        addGroups(list, patch, patch.groups, dependent, false);
        settingsMenu.setEnabled(dependent, patch.enabled.get(), false);
        settingsMenu.refreshApplies();

        // Nothing to mark or reset on a page that's only the patch's own switch. The reset leaves
        // that switch as it is: a patch that's off by default isn't turned off by it.
        if (!patch.pageSettings().isEmpty()) {
            list.addView(settingsMenu.footnote("A dot marks a setting you changed from its default. Long press a row to reset "
                    + "just that one."));
            View reset = settingsMenu.pillButton("Reset to defaults", false, () -> settingsMenu.undoStack.resetWithUndo(patch.pageSettings(),
                    Tr.f("%s reset to defaults", Tr.t(patch.title)), patch::resetSettings));
            LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
            resetLp.topMargin = dp(22);
            list.addView(reset, resetLp);
        }

        addSomethingWrong(list, patch);

        View built = TextUtils.isEmpty(patch.aboutWhat)
                ? settingsMenu.page("Patches", patch.title, list, null)
                : settingsMenu.page("Patches", patch.title, list, null, settingsMenu.topButton("help", "What " + patch.title + " is",
                () -> settingsMenu.push(() -> buildAboutPage(patch), true)));
        return tagged(built, patch.title, tile);
    }

    /**
     * The top of a patch's page with a header: the object that stands for the patch (it moves as
     * the options below change), then its name, a line on what it's for and "Learn more", centered.
     * Null if the object can't be made.
     */
    private View heroHeader(PatchSettings patch) {
        View hero;
        try {
            hero = patch.hero.create(settingsMenu.activity);
        } catch (Throwable t) {
            android.util.Log.e(app.southstar21.extension.instagram.InstagramHooks.TAG, "Header failed", t);
            return null;
        }
        settingsMenu.watchScene(hero);
        // Translated before the full stop goes on: the tagline is a string of its own.
        String line = patch.tagline != null ? Tr.t(patch.tagline) + "." : Tr.t(patch.description);
        return app.southstar21.extension.shared.settings.HeroHeader.build(settingsMenu.activity, hero, patch.title, line,
                "Learn more", TextUtils.isEmpty(patch.aboutWhat) ? null : () -> settingsMenu.push(() -> buildAboutPage(patch), true));
    }

    /**
     * The foot of a patch's page, "Something wrong?": a bug report about it, and the issues
     * already open on GitHub for it (how many, once Community's privacy policy is agreed to).
     */
    private void addSomethingWrong(LinearLayout list, PatchSettings patch) {
        try {
            list.addView(settingsMenu.sectionHeader("Something wrong?"));
            LinearLayout card = settingsMenu.cardView();
            boolean inApp = app.southstar21.extension.shared.community.Community.canReport();
            card.addView(footerRow("bug", Tr.f("Report a bug with %s", Tr.t(patch.title)), inApp
                    ? "Opens a report with this patch and its settings filled in."
                    : "Opens an issue form on GitHub.", null, () -> reportBug(patch)));
            card.addView(settingsMenu.dividerView(56)); // where the rows' words start
            TextView[] count = new TextView[1];
            View known = footerRow("list", "Known issues", Tr.f("Open on GitHub for %s. Yours may be there already.",
                    Tr.t(patch.title)), count, () -> app.southstar21.extension.shared.community
                    .Community.openKnownIssues(settingsMenu.activity, patch.title));
            card.addView(known);
            list.addView(card);
            app.southstar21.extension.shared.community.Community.knownIssues(patch.title, (open, error) -> {
                if (open == null || !known.isAttachedToWindow() && known.getParent() == null) return;
                View sub = known.findViewWithTag("row_sub");
                if (sub instanceof TextView) {
                    ((TextView) sub).setText(open == 0 ? Tr.f("None open on GitHub for %s right now.", Tr.t(patch.title))
                            : Tr.f(open == 1 ? "1 open on GitHub for %2$s. Yours may be there already."
                            : "%1$s open on GitHub for %2$s. Yours may be there already.", open, Tr.t(patch.title)));
                }
                if (count[0] != null && open > 0) {
                    count[0].setText(Tr.f("%s open", open));
                    count[0].setVisibility(View.VISIBLE);
                }
            });
        } catch (Throwable t) {
            android.util.Log.e(app.southstar21.extension.instagram.InstagramHooks.TAG, "Something wrong? failed", t);
        }
    }

    /** A row of "Something wrong?": a line icon, words, a count pill if asked for, and a chevron. */
    private View footerRow(String icon, String title, String summary, TextView[] pill, Runnable onClick) {
        Fluid.Palette p = settingsMenu.pal();
        LinearLayout row = settingsMenu.settingRow(null, 22, 0);
        row.setMinimumHeight(dp(62));
        row.addView(settingsMenu.labels(title, summary, false), new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (pill != null) {
            TextView count = Fluid.text(settingsMenu.activity, "", 12, p.accentInk, Fluid.BOLD);
            count.setSingleLine(true);
            count.setBackground(Fluid.pill((p.accent & 0x00FFFFFF) | (settingsMenu.dark ? 0x33000000 : 0x1F000000)));
            count.setPadding(dp(9), dp(4), dp(9), dp(4));
            count.setVisibility(View.GONE);
            LinearLayout.LayoutParams countLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            countLp.setMarginStart(dp(10));
            row.addView(count, countLp);
            pill[0] = count;
        }
        row.addView(settingsMenu.chevron());
        row.setOnClickListener(v -> {
            if (!settingsMenu.animating) onClick.run();
        });
        return row;
    }

    /**
     * A patch's customization page: its live preview pinned at the top, under the top bar,
     * and its settings scrolling beneath. Sliders apply while they're dragged, so the preview
     * follows the finger.
     */
    View buildCustomizePage(PatchSettings patch, PatchSettings.CustomizePage page) {
        LinearLayout list = settingsMenu.pageList();
        addGroups(list, patch, page.groups, new ArrayList<>(), true);

        View reset = settingsMenu.pillButton("Reset to defaults", false, () -> settingsMenu.undoStack.resetWithUndo(page.settings,
                Tr.f("%s reset to defaults", Tr.t(page.title)), () -> {
                    for (Setting setting : page.settings) setting.reset();
                }));
        LinearLayout.LayoutParams resetLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        resetLp.topMargin = dp(22);
        list.addView(reset, resetLp);

        View preview = null;
        try {
            preview = page.preview.create(settingsMenu.activity, settingsMenu::replaceTop);
        } catch (Throwable t) {
            android.util.Log.e(app.southstar21.extension.instagram.InstagramHooks.TAG, "Preview failed", t);
        }
        return settingsMenu.page(patch.title, page.title, list, preview);
    }

    /**
     * Adds {@code groups} to {@code list} as titled cards, collecting their views in
     * {@code dependent} so the patch's switch can grey them out. A setting that only shows while a
     * switch above it in the same card is on sits indented under it, and folds away with it.
     *
     * @param live sliders save while they're dragged rather than when let go
     */
    private void addGroups(LinearLayout list, PatchSettings patch, List<SettingsGroup> groups,
                           List<View> dependent, boolean live) {
        settingsMenu.helpPatch = patch;
        Map<BooleanSetting, List<View>> folds = new HashMap<>();
        for (SettingsGroup group : groups) {
            View headerView = settingsMenu.sectionHeader(group.title);
            list.addView(headerView);
            dependent.add(headerView);
            boolean actions = !group.settings.isEmpty();
            for (Setting setting : group.settings) actions &= setting instanceof ActionSetting;
            if (actions) {
                // Only buttons: they sit as pills on the page, two to a line.
                View buttons = settingsMenu.rowKit.actionButtons(group.settings);
                list.addView(buttons);
                dependent.add(buttons);
            } else {
                LinearLayout groupCard = settingsMenu.cardView();
                for (Setting setting : group.settings) {
                    boolean child = setting.shownWhen != null && group.settings.contains(setting.shownWhen);
                    int indent = child ? CHILD_INDENT : 0;
                    View row = settingsMenu.settingRow(setting, live, indent, folds);
                    row.setTag("setting:" + setting.key);
                    if (setting.appliesWhen != null) {
                        settingsMenu.appliesRows.put(row, setting);
                        settingsMenu.appliesPatch = patch;
                    }
                    boolean first = groupCard.getChildCount() == 0;
                    // The line between rows starts where the words do; a slider has its icon inside.
                    View divider = first ? null
                            : settingsMenu.dividerView((setting instanceof IntSetting && !":00".equals(((IntSetting) setting).unit)
                            ? 20 : 56) + indent);
                    if (setting.shownWhen != null) {
                        // Divider and row fold together.
                        LinearLayout fold = new LinearLayout(settingsMenu.activity);
                        fold.setOrientation(LinearLayout.VERTICAL);
                        if (divider != null) fold.addView(divider);
                        fold.addView(row);
                        fold.setVisibility(setting.shownWhen.get() ? View.VISIBLE : View.GONE);
                        List<View> children = folds.get(setting.shownWhen);
                        if (children == null) folds.put(setting.shownWhen, children = new ArrayList<>());
                        children.add(fold);
                        groupCard.addView(fold, matchWrap());
                    } else {
                        if (divider != null) groupCard.addView(divider);
                        groupCard.addView(row);
                    }
                }
                list.addView(groupCard);
                dependent.add(groupCard);
            }
            if (!TextUtils.isEmpty(group.footer)) {
                View footer = settingsMenu.sectionFooter(group.footer);
                list.addView(footer);
                dependent.add(footer);
            }
        }
    }

    /** "What is this?": what a patch does and what it's for, in plain words. */
    private View buildAboutPage(PatchSettings patch) {
        LinearLayout list = settingsMenu.pageList();
        list.addView(settingsMenu.bigTitle(patch.title, "What it does, and what it's for."));
        addAboutSection(list, "What it does", patch.aboutWhat);
        addAboutSection(list, "What it's for", patch.aboutWhy);
        return settingsMenu.page(patch.title, patch.title, list, null);
    }

    private void addAboutSection(LinearLayout list, String title, String body) {
        if (TextUtils.isEmpty(body)) return;
        list.addView(settingsMenu.sectionHeader(title));
        LinearLayout section = settingsMenu.cardView();
        TextView text = Fluid.text(settingsMenu.activity, body, 15, settingsMenu.pal().text, Typeface.DEFAULT);
        text.setLineSpacing(0, 1.3f);
        text.setPadding(dp(20), dp(12), dp(20), dp(12));
        section.addView(text);
        list.addView(section);
    }

    private int dp(float value) {
        return settingsMenu.dp(value);
    }
}
