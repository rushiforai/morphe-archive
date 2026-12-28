/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
package app.zaxor.aurora;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Aurora v7 Control Hub: sticky search + smart filters, hero, command studios and grouped
 * feature cards. An app supplies a {@link Host}; the engine owns layout and view state.
 * Toggles, stars, filters, tabs and section collapse update in place. Only theme, language,
 * preset and bulk actions rebuild, keeping scroll, filter and query.
 */
public final class AuroraControlHub {

    private static final String DECK_FEATURED = "FEATURED";
    private static final String DECK_STUDIO = "STUDIO";
    private static final String DECK_UTILITY = "UTILITY";
    private static final String DECK_ALL = "ALL";

    public static final class Feature {
        final String id;
        final String title;
        final String description;
        final Object tag;

        public Feature(String id, String title, String description, Object tag) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.tag = tag;
        }

        public Object tag() { return tag; }

        public String id() { return id; }
    }

    public static final class Section {
        final String id;
        final String title;
        final List<Feature> features;

        public Section(String id, String title, List<Feature> features) {
            this.id = id;
            this.title = title;
            this.features = features;
        }
    }

    public static final class Studio {
        final boolean utility;
        final boolean featured;
        final AuroraGraphics.Icon icon;
        final int color;
        final String title;
        final String subtitle;
        final Runnable onClick;

        public Studio(boolean utility, boolean featured, AuroraGraphics.Icon icon, int color,
                String title, String subtitle, Runnable onClick) {
            this.utility = utility;
            this.featured = featured;
            this.icon = icon;
            this.color = color;
            this.title = title;
            this.subtitle = subtitle;
            this.onClick = onClick;
        }
    }

    /** App adapter. Lists are re-read on every rebuild, so titles follow the chosen language. */
    public abstract static class Host {
        public abstract AuroraTokens.BrandSpec brand();
        public abstract List<Section> sections();
        public abstract boolean isEnabled(Feature feature);
        /** Persists the value; return false to refuse it (the switch then reverts). */
        public abstract boolean setEnabled(Feature feature, boolean enabled, Runnable rebuild);
        public abstract boolean matches(Feature feature, String query);
        public abstract boolean isPaused();
        /** {@code rebuild} is for hosts that confirm first and apply later. */
        public abstract void setPaused(boolean paused, Runnable rebuild);
        public abstract void setAllEnabled(boolean enabled);

        public List<Studio> studios(AuroraTokens.AuroraPalette p, Runnable rebuild) {
            return new ArrayList<>();
        }

        public Runnable inlineAction(Feature feature, Runnable rebuild) {
            return null;
        }

        /** Registers safe mode, presets, profile backup and diagnostics adapters. */
        public void registerIntegrations() { }

        public void onWindow(Dialog dialog) { }

        public AuroraTokens.AuroraPalette palette(Context ctx, AuroraConfig cfg, AuroraTokens.BrandSpec brand) {
            return AuroraTokens.resolve(ctx, cfg, brand);
        }

        /** False renders the row without a switch. */
        public boolean isToggleable(Feature feature) { return true; }

        /** Extra controls under a feature row, or null. Re-read after the row is toggled. */
        public View details(Feature feature, AuroraTokens.AuroraPalette p, Runnable rebuild) { return null; }

        /** App cards above the command studios. */
        public void addCards(LinearLayout parent, AuroraTokens.AuroraPalette p, Runnable rebuild) { }

        /** A row the app built itself, replacing the hub's title, description and switch. */
        public View customRow(Feature feature) { return null; }

        public boolean canEnableAll() { return true; }

        /** The "enable/disable all" button; override to confirm first. */
        public void requestAll(boolean enabled, Runnable rebuild) {
            setAllEnabled(enabled);
            rebuild.run();
        }

        /** Theme, language or preset changed. */
        public void appearanceChanged(Runnable rebuild) { rebuild.run(); }

        /** Receives the callback that refreshes counts after a custom row changes. */
        public void onRendered(Runnable stateChanged) { }

        /** App content below the feature list. */
        public void addFooter(LinearLayout parent, Runnable rebuild) { }
    }

    /** View state that survives rebuilds and reopening, per app. */
    private static final class State {
        String query = "";
        String filter = AuroraHubChrome.FILTER_ALL;
        String deck = DECK_FEATURED;
        String section;
        int scrollY;
        int filterScrollX;
        final Set<String> collapsed = new LinkedHashSet<>();
    }

    private static final Map<String, State> STATES = new HashMap<>();

    private AuroraControlHub() { }

    public static void show(final Activity activity, final Host host, final Runnable onDismiss) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        AuroraI18n.syncActiveLanguageMode(AuroraConfig.getLanguageMode(activity));
        final AuroraConfig cfg = AuroraConfig.load(activity);
        final Dialog dialog = AuroraComponents.createFullscreenDialog(
                activity, host.palette(activity, cfg, host.brand()), cfg);
        attach(activity, dialog, host);
        dialog.setOnDismissListener(d -> {
            if (onDismiss != null) onDismiss.run();
        });
        dialog.show();
    }

    /**
     * Renders the hub into a dialog the caller owns and shows.
     *
     * @return rebuilds the hub, keeping scroll, filter and query
     */
    public static Runnable attach(final Activity activity, final Dialog dialog, final Host host) {
        final FrameLayout frame = new FrameLayout(activity);
        dialog.setContentView(frame);

        final String key = host.brand().appName;
        State existing = STATES.get(key);
        if (existing == null) STATES.put(key, existing = new State());
        final State state = existing;
        // A fresh open starts unfiltered; collapse and tab choices are remembered.
        state.query = "";
        state.filter = AuroraHubChrome.FILTER_ALL;
        state.scrollY = 0;

        final ScrollView[] scroll = { null };
        final Runnable[] rebuild = new Runnable[1];
        rebuild[0] = () -> {
            if (scroll[0] != null) state.scrollY = scroll[0].getScrollY();
            AuroraI18n.syncActiveLanguageMode(AuroraConfig.getLanguageMode(activity));
            frame.removeAllViews();
            AuroraConfig live = AuroraConfig.load(activity);
            AuroraTokens.BrandSpec liveBrand = host.brand();
            AuroraTokens.AuroraPalette p = host.palette(activity, live, liveBrand);
            frame.setBackgroundColor(background(p));
            if (dialog.getWindow() != null) {
                AuroraMotion.applyWindowChrome(dialog.getWindow(), p, live);
                host.onWindow(dialog);
            }
            frame.addView(new Screen(activity, dialog, host, liveBrand, live, p, state, rebuild[0])
                    .build(scroll));
        };
        rebuild[0].run();
        AuroraComponents.attachLiveSystemThemeObserver(activity, dialog, rebuild[0]);
        return rebuild[0];
    }

    /** "Tap for On / Off" chip that expands the two behaviour descriptions. */
    public static LinearLayout onOffBlock(Activity activity, AuroraTokens.AuroraPalette p, String lang,
            boolean active, String whenOn, String whenOff) {
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(0, 0, 0, AuroraMotion.dp(activity, 8));
        final TextView chip = AuroraComponents.makeMicroPill(activity, p,
                AuroraI18n.labelTapForOnOff(lang) + " \u25be", p.accent, false);
        box.addView(chip, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        final LinearLayout dual = AuroraComponents.makeBehaviorDualBlock(
                activity, p, lang, active, whenOn, whenOff);
        dual.setVisibility(View.GONE);
        box.addView(dual);
        chip.setOnClickListener(v -> {
            boolean expand = dual.getVisibility() != View.VISIBLE;
            AuroraMotion.hapticTick(v, p);
            chip.setText(AuroraI18n.labelTapForOnOff(lang) + (expand ? " \u25b4" : " \u25be"));
            AuroraMotion.animateExpand(dual, expand, p);
        });
        return box;
    }

    private static int background(AuroraTokens.AuroraPalette p) {
        return p.dark ? 0xFF000000 : 0xFFF2F2F7;
    }

    private static int cardColor(AuroraTokens.AuroraPalette p) {
        return p.dark ? 0xFF1C1C1E : 0xFFFFFFFF;
    }

    private static String tr(String en, String vi) {
        return AuroraI18n.localize(en, vi);
    }

    /** One rendering of the hub; discarded on rebuild. */
    private static final class Screen {
        private final Activity activity;
        private final Dialog dialog;
        private final Host host;
        private final AuroraTokens.BrandSpec brand;
        private final AuroraConfig cfg;
        private final AuroraTokens.AuroraPalette p;
        private final State state;
        private final Runnable rebuild;
        private final List<Section> sections;
        private final boolean vi;

        private ScrollView scroll;
        private FrameLayout heroSlot;
        private FrameLayout filterSlot;
        private FrameLayout countSlot;
        private LinearLayout top;
        private HorizontalScrollView sectionStrip;
        private LinearLayout list;
        private LinearLayout footer;

        Screen(Activity activity, Dialog dialog, Host host, AuroraTokens.BrandSpec brand,
                AuroraConfig cfg, AuroraTokens.AuroraPalette p, State state, Runnable rebuild) {
            this.activity = activity;
            this.dialog = dialog;
            this.host = host;
            this.brand = brand;
            this.cfg = cfg;
            this.p = p;
            this.state = state;
            this.rebuild = rebuild;
            this.sections = host.sections();
            this.vi = "vi".equals(AuroraI18n.resolveForAurora(activity, false));
        }

        private int dp(float v) {
            return AuroraMotion.dp(activity, v);
        }

        private int total() {
            int n = 0;
            for (Section s : sections) {
                for (Feature f : s.features) if (host.isToggleable(f)) n++;
            }
            return n;
        }

        private int active(List<Feature> features) {
            int n = 0;
            for (Feature f : features) if (host.isToggleable(f) && host.isEnabled(f)) n++;
            return n;
        }

        private int active() {
            int n = 0;
            for (Section s : sections) n += active(s.features);
            return n;
        }

        View build(ScrollView[] scrollRef) {
            host.registerIntegrations();

            LinearLayout screen = column();
            screen.setBackgroundColor(background(p));
            AuroraI18n.applyLayoutDirection(screen, AuroraI18n.getActiveLanguageMode());

            // The outer column owns all safe-area insets, so header and list add none of their own.
            AuroraGeometry.applySafeAreaInsets(screen, 0, 0, 0, 0);
            LinearLayout bar = column();
            bar.setBackgroundColor(background(p));
            bar.setPadding(dp(14), dp(8), dp(14), dp(6));
            bar.addView(searchBar(), matchWidth());
            filterSlot = new FrameLayout(activity);
            LinearLayout.LayoutParams filterLp = matchWidth();
            filterLp.topMargin = dp(6);
            bar.addView(filterSlot, filterLp);
            View hairline = new View(activity);
            hairline.setBackgroundColor(p.divider);
            LinearLayout.LayoutParams lineLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(1)));
            lineLp.topMargin = dp(4);
            bar.addView(hairline, lineLp);
            screen.addView(bar, matchWidth());

            scroll = new ScrollView(activity);
            scroll.setFillViewport(true);
            scroll.setVerticalScrollBarEnabled(false);
            scrollRef[0] = scroll;
            LinearLayout root = column();
            root.setPadding(dp(14), dp(12), dp(14), dp(36));
            scroll.addView(root, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            screen.addView(scroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            top = column();
            heroSlot = new FrameLayout(activity);
            refreshHero(true);
            LinearLayout.LayoutParams heroLp = matchWidth();
            heroLp.bottomMargin = dp(12);
            top.addView(heroSlot, heroLp);
            top.addView(masterRow());
            host.addCards(top, p, rebuild);
            addStudios(top);
            root.addView(top, matchWidth());

            countSlot = new FrameLayout(activity);
            LinearLayout header = headerRow(tr("Feature Settings", "Cài đặt tính năng"), countSlot);
            root.addView(header);
            refreshCount();

            sectionStrip = new HorizontalScrollView(activity);
            sectionStrip.setHorizontalScrollBarEnabled(false);
            fillSectionStrip();
            root.addView(sectionStrip);

            list = column();
            root.addView(list, matchWidth());
            footer = column();
            host.addFooter(footer, rebuild);
            root.addView(footer, matchWidth());
            applyFilter();

            if (state.scrollY > 0) {
                final int y = state.scrollY;
                final ScrollView target = scroll;
                target.post(() -> target.scrollTo(0, y));
            }
            host.onRendered(this::onStateChanged);
            return screen;
        }

        private View searchBar() {
            String hint = tr("Search settings", "Tìm cài đặt") + " (" + total() + ")";
            LinearLayout search = AuroraComponents.makeSearchBar(activity, p, hint, state.query,
                    new TextWatcher() {
                        @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
                        @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                            state.query = s == null ? "" : s.toString();
                            if (list != null) applyFilter();
                        }
                        @Override public void afterTextChanged(Editable s) { }
                    });
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(p.dark ? 0xFF1C1C1E : 0xFFE5E5EA);
            pill.setCornerRadius(dp(26));
            search.setBackground(pill);
            View input = search.findViewWithTag("aurora-search-input");
            if (input != null) {
                input.setContentDescription(hint);
                input.setOnFocusChangeListener((v, focused) ->
                        pill.setStroke(focused ? dp(1.5f) : 0, AuroraTokens.withAlpha(p.accent, 170)));
            }
            return search;
        }

        private boolean filtering() {
            return !state.query.trim().isEmpty() || !AuroraHubChrome.FILTER_ALL.equals(state.filter);
        }

        private void applyFilter() {
            int visibility = filtering() ? View.GONE : View.VISIBLE;
            top.setVisibility(visibility);
            sectionStrip.setVisibility(visibility);
            footer.setVisibility(visibility);
            refreshFilterStrip();
            renderList();
        }

        private void refreshHero(boolean entrance) {
            View hero = AuroraHubChrome.buildHeroDashboard(activity, brand, cfg, p,
                    active(), total(), vi, () -> host.appearanceChanged(rebuild), dialog::dismiss);
            if (!entrance) {
                hero.animate().cancel();
                hero.setAlpha(1f);
                hero.setTranslationY(0f);
            }
            // A rebuilt hero can measure a few px shorter; holding the height stops the list shifting.
            heroSlot.setMinimumHeight(heroSlot.getHeight());
            heroSlot.removeAllViews();
            heroSlot.addView(hero);
        }

        private void refreshCount() {
            countSlot.removeAllViews();
            countSlot.addView(AuroraComponents.makeMicroPill(
                    activity, p, active() + "/" + total(), p.success, false));
        }

        private void refreshFilterStrip() {
            if (filterSlot.getChildCount() > 0) {
                state.filterScrollX = filterSlot.getChildAt(0).getScrollX();
            }
            final HorizontalScrollView strip = AuroraHubChrome.buildSmartFilterStrip(activity, p,
                    state.filter, total(), active(), AuroraConfig.getFavorites(activity).size(),
                    AuroraConfig.getRecents(activity).size(), vi, id -> {
                        AuroraMotion.hapticTick(filterSlot, p);
                        state.filter = id;
                        applyFilter();
                        scroll.scrollTo(0, 0);
                    });
            filterSlot.removeAllViews();
            filterSlot.addView(strip);
            final int x = state.filterScrollX;
            if (x != 0) strip.post(() -> strip.scrollTo(x, 0));
        }

        private void onStateChanged() {
            refreshHero(false);
            refreshCount();
            refreshFilterStrip();
        }

        private View masterRow() {
            boolean paused = host.isPaused();
            final boolean allOn = !host.canEnableAll() || (total() > 0 && active() == total());
            LinearLayout row = new LinearLayout(activity);
            row.setPadding(0, 0, 0, dp(12));
            TextView pause = AuroraComponents.makeButton(activity, p,
                    paused ? tr("Resume", "Khôi phục") : tr("Pause all patches", "Tạm dừng mọi bản vá"),
                    paused ? 0 : 1, v -> {
                        host.setPaused(!host.isPaused(), rebuild);
                        rebuild.run();
                    });
            TextView all = AuroraComponents.makeButton(activity, p,
                    allOn ? tr("Disable all", "Tắt tất cả") : tr("Enable all", "Bật tất cả"),
                    1, v -> host.requestAll(!allOn, rebuild));
            LinearLayout.LayoutParams left = weighted();
            left.setMarginEnd(dp(6));
            row.addView(pause, left);
            LinearLayout.LayoutParams right = weighted();
            right.setMarginStart(dp(6));
            row.addView(all, right);
            return row;
        }

        private LinearLayout headerRow(String text, View trailing) {
            LinearLayout row = new LinearLayout(activity);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(4), dp(6), dp(4), dp(8));
            TextView title = text(text, 15.5f, p.textPrimary, true);
            if (android.os.Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
            row.addView(title, weighted());
            row.addView(trailing);
            return row;
        }

        private void addStudios(LinearLayout parent) {
            final List<Studio> studios = host.studios(p, rebuild);
            if (studios.isEmpty()) return;
            parent.addView(headerRow(tr("Command Studios", "Phòng chức năng"),
                    AuroraComponents.makeMicroPill(activity, p, String.valueOf(studios.size()),
                            p.accent, false)));
            final HorizontalScrollView tabs = new HorizontalScrollView(activity);
            tabs.setHorizontalScrollBarEnabled(false);
            parent.addView(tabs);
            final LinearLayout grid = column();
            parent.addView(grid, matchWidth());
            fillStudios(tabs, grid, studios);
        }

        private void fillStudios(HorizontalScrollView tabs, LinearLayout grid, List<Studio> studios) {
            String[][] decks = {
                { DECK_FEATURED, tr("Featured", "Nổi bật") },
                { DECK_STUDIO, tr("Studios & Flags", "Studio & Cờ") },
                { DECK_UTILITY, tr("Utilities", "Tiện ích") },
                { DECK_ALL, tr("All", "Tất cả") }
            };
            LinearLayout row = new LinearLayout(activity);
            row.setPadding(0, 0, 0, dp(10));
            for (final String[] deck : decks) {
                addChip(row, deck[1], deck[0].equals(state.deck), () -> {
                    state.deck = deck[0];
                    fillStudios(tabs, grid, studios);
                });
            }
            tabs.removeAllViews();
            tabs.addView(row);

            List<Studio> visible = new ArrayList<>();
            for (Studio s : studios) {
                if (DECK_ALL.equals(state.deck)
                        || (DECK_FEATURED.equals(state.deck) && s.featured)
                        || (DECK_STUDIO.equals(state.deck) && !s.utility)
                        || (DECK_UTILITY.equals(state.deck) && s.utility)) {
                    visible.add(s);
                }
            }
            if (DECK_FEATURED.equals(state.deck)) {
                // Featured is always 4 or 6 tiles: pad from the rest, then trim to an even count.
                for (Studio s : studios) {
                    if (visible.size() >= 4 && visible.size() % 2 == 0) break;
                    if (!visible.contains(s)) visible.add(s);
                }
                int keep = Math.min(6, visible.size() - visible.size() % 2);
                if (keep > 0) visible = new ArrayList<>(visible.subList(0, keep));
            }
            if (visible.isEmpty()) visible.addAll(studios);

            grid.removeAllViews();
            for (int i = 0; i < visible.size(); i += 2) {
                LinearLayout pair = new LinearLayout(activity);
                pair.setBaselineAligned(false);
                pair.setMeasureWithLargestChildEnabled(true);
                for (int c = 0; c < 2; c++) {
                    View cell = i + c < visible.size() ? tile(visible.get(i + c)) : new View(activity);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            0, ViewGroup.LayoutParams.MATCH_PARENT, 1f);
                    if (c == 0) lp.setMarginEnd(dp(5));
                    else lp.setMarginStart(dp(5));
                    pair.addView(cell, lp);
                }
                LinearLayout.LayoutParams pairLp = matchWidth();
                pairLp.bottomMargin = dp(10);
                grid.addView(pair, pairLp);
            }
        }

        private View tile(final Studio studio) {
            LinearLayout tile = column();
            tile.setGravity(Gravity.CENTER_VERTICAL);
            tile.setMinimumHeight(dp(82));
            tile.setBackground(rounded(cardColor(p), 16));
            tile.setPaddingRelative(dp(13), dp(11), dp(13), dp(11));
            tile.setClickable(true);
            tile.setFocusable(true);
            AuroraComponents.setButtonRole(tile);
            AuroraMotion.attachSpringPress(tile, p);

            LinearLayout head = new LinearLayout(activity);
            head.setGravity(Gravity.CENTER_VERTICAL);
            head.addView(new AuroraGraphics.IconMedallionView(activity, studio.icon, studio.color, p),
                    new LinearLayout.LayoutParams(dp(34), dp(34)));
            head.addView(new View(activity), new LinearLayout.LayoutParams(0, 1, 1f));
            head.addView(text("\u203A", 18f, p.textMuted, false));
            LinearLayout.LayoutParams headLp = matchWidth();
            headLp.bottomMargin = dp(8);
            tile.addView(head, headLp);

            tile.addView(oneLine(text(studio.title, 13.5f, p.textPrimary, true)));
            tile.addView(oneLine(text(studio.subtitle, 11.5f, p.textSecondary, false)));
            tile.setOnClickListener(v -> {
                AuroraMotion.hapticTick(v, p);
                studio.onClick.run();
            });
            return tile;
        }

        private void fillSectionStrip() {
            int x = sectionStrip.getScrollX();
            LinearLayout row = new LinearLayout(activity);
            row.setPadding(0, 0, 0, dp(10));
            addChip(row, tr("All", "Tất cả") + " (" + total() + ")", state.section == null,
                    () -> selectSection(null));
            for (final Section s : sections) {
                if (s.features.isEmpty()) continue;
                addChip(row, s.title + " (" + s.features.size() + ")", s.id.equals(state.section),
                        () -> selectSection(s.id.equals(state.section) ? null : s.id));
            }
            sectionStrip.removeAllViews();
            sectionStrip.addView(row);
            if (x != 0) sectionStrip.post(() -> sectionStrip.scrollTo(x, 0));
        }

        private void selectSection(String id) {
            state.section = id;
            fillSectionStrip();
            renderList();
        }

        private void addChip(LinearLayout row, String label, boolean selected, Runnable onClick) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginEnd(dp(6));
            row.addView(AuroraComponents.makeChip(activity, p, label, selected, 0, v -> {
                AuroraMotion.hapticTick(v, p);
                onClick.run();
            }), lp);
        }

        private void renderList() {
            list.removeAllViews();
            boolean searching = filtering();
            Set<String> favorites = AuroraConfig.getFavorites(activity);
            List<String> recents = AuroraConfig.getRecents(activity);
            int matches = 0;
            for (Section s : sections) {
                if (!searching && state.section != null && !state.section.equals(s.id)) continue;
                List<Feature> matching = new ArrayList<>();
                for (Feature f : s.features) {
                    if (!state.query.trim().isEmpty() && !host.matches(f, state.query)) continue;
                    boolean on = host.isEnabled(f);
                    if (AuroraHubChrome.FILTER_ACTIVE.equals(state.filter) && !on) continue;
                    if (AuroraHubChrome.FILTER_INACTIVE.equals(state.filter) && on) continue;
                    if (AuroraHubChrome.FILTER_FAVORITES.equals(state.filter) && !favorites.contains(f.id)) continue;
                    if (AuroraHubChrome.FILTER_RECENTS.equals(state.filter) && !recents.contains(f.id)) continue;
                    matching.add(f);
                }
                if (matching.isEmpty()) continue;
                matches += matching.size();
                addSection(s, matching, searching);
            }
            if (matches == 0) {
                TextView empty = text(tr("No settings match your search.",
                        "Không tìm thấy cài đặt nào khớp từ khóa."), 13.5f, p.textSecondary, false);
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(0, dp(24), 0, dp(24));
                list.addView(empty);
            }
        }

        private void addSection(final Section section, final List<Feature> matching, boolean searching) {
            final boolean collapsible = !searching && state.section == null;
            boolean collapsed = collapsible && state.collapsed.contains(section.id);

            LinearLayout header = new LinearLayout(activity);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(dp(6), dp(10), dp(6), dp(6));
            header.setMinimumHeight(dp(40));
            final TextView title = text((collapsed ? "\u25B8 " : "\u25BE ") + section.title,
                    12f, p.textSecondary, true);
            header.addView(title, weighted());
            final TextView stat = text("", 11.5f, p.success, true);
            final Runnable refreshStat = () -> {
                int on = active(matching);
                stat.setText(on + "/" + matching.size());
                stat.setTextColor(on > 0 ? p.success : p.textMuted);
            };
            refreshStat.run();
            header.addView(stat);
            list.addView(header);

            final LinearLayout card = column();
            card.setBackground(rounded(cardColor(p), 18));
            // App-built rows bring their own horizontal padding.
            boolean custom = !matching.isEmpty() && host.customRow(matching.get(0)) != null;
            card.setPaddingRelative(custom ? 0 : dp(14), dp(2), custom ? 0 : dp(10), dp(2));
            for (int i = 0; i < matching.size(); i++) {
                if (i > 0) {
                    View divider = new View(activity);
                    divider.setBackgroundColor(AuroraTokens.withAlpha(p.textPrimary, p.dark ? 22 : 16));
                    card.addView(divider, new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, 1));
                }
                card.addView(featureRow(matching.get(i), refreshStat));
            }
            LinearLayout.LayoutParams cardLp = matchWidth();
            cardLp.bottomMargin = dp(10);
            list.addView(card, cardLp);
            card.setVisibility(collapsed ? View.GONE : View.VISIBLE);

            if (collapsible) {
                header.setClickable(true);
                header.setFocusable(true);
                header.setOnClickListener(v -> {
                    AuroraMotion.hapticTick(v, p);
                    boolean expand = state.collapsed.remove(section.id);
                    if (!expand) state.collapsed.add(section.id);
                    title.setText((expand ? "\u25BE " : "\u25B8 ") + section.title);
                    AuroraMotion.animateExpand(card, expand, p);
                });
            }
        }

        private View featureRow(final Feature f, final Runnable refreshStat) {
            final LinearLayout outer = column();
            final LinearLayout extra = column();
            final Runnable refreshDetails = () -> {
                extra.removeAllViews();
                View details = host.details(f, p, rebuild);
                if (details != null) extra.addView(details, matchWidth());
            };
            LinearLayout wrap = new LinearLayout(activity);
            wrap.setGravity(Gravity.CENTER_VERTICAL);
            View row = host.customRow(f);
            if (row != null) {
                if (row.getParent() instanceof ViewGroup) ((ViewGroup) row.getParent()).removeView(row);
            } else if (host.isToggleable(f)) {
                row = AuroraComponents.makeSwitchRow(activity, p, f.title, f.description,
                        host.isEnabled(f), (button, checked) -> {
                            if (checked == host.isEnabled(f)) return;
                            if (!host.setEnabled(f, checked, rebuild)) {
                                button.setChecked(!checked);
                                return;
                            }
                            AuroraMotion.hapticTick(button, p);
                            AuroraConfig.recordRecent(activity, f.id);
                            refreshStat.run();
                            refreshDetails.run();
                            onStateChanged();
                        });
            } else {
                LinearLayout label = column();
                label.setPadding(0, dp(10), 0, dp(10));
                label.addView(text(f.title, 14f, p.textPrimary, true));
                label.addView(text(f.description, 12f, p.textSecondary, false));
                row = label;
            }
            if (host.customRow(f) == null) {
                AuroraComponents.attachCopyFeatureNameOnLongPress(row, f.title, p, f.description);
            }
            wrap.addView(row, weighted());

            final Runnable action = host.inlineAction(f, rebuild);
            if (action != null) {
                wrap.addView(AuroraComponents.makeIconButton(activity, p, AuroraGraphics.Icon.SLIDERS,
                        p.accentInk, tr("Configure", "Cấu hình chi tiết"), v -> action.run()),
                        new LinearLayout.LayoutParams(dp(40), dp(48)));
            }
            wrap.addView(AuroraHubChrome.makeFavoriteStarButton(activity, p, f.id, () -> {
                onStateChanged();
                if (AuroraHubChrome.FILTER_FAVORITES.equals(state.filter)) renderList();
            }), new LinearLayout.LayoutParams(dp(40), dp(48)));
            outer.addView(wrap, matchWidth());
            refreshDetails.run();
            outer.addView(extra, matchWidth());
            return outer;
        }

        private LinearLayout column() {
            LinearLayout v = new LinearLayout(activity);
            v.setOrientation(LinearLayout.VERTICAL);
            return v;
        }

        private TextView text(String value, float sp, int color, boolean bold) {
            TextView v = new TextView(activity);
            v.setText(value);
            v.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
            v.setTextColor(color);
            if (bold) v.setTypeface(Typeface.DEFAULT_BOLD);
            return v;
        }

        private static TextView oneLine(TextView v) {
            v.setMaxLines(1);
            v.setEllipsize(TextUtils.TruncateAt.END);
            return v;
        }

        private GradientDrawable rounded(int color, int radiusDp) {
            GradientDrawable d = new GradientDrawable();
            d.setColor(color);
            d.setCornerRadius(dp(radiusDp));
            return d;
        }

        private static LinearLayout.LayoutParams matchWidth() {
            return new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        private static LinearLayout.LayoutParams weighted() {
            return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        }
    }
}
