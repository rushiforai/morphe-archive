package app.southstar21.extension.shared.community;

import android.animation.ValueAnimator;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import app.southstar21.extension.shared.settings.Motion;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

import app.southstar21.extension.shared.settings.Fluid;
import app.southstar21.extension.shared.settings.HeroHeader;
import app.southstar21.extension.shared.settings.Tr;

/**
 * Community's pages in the settings menu: the gallery, a theme, the leaderboards, a creator and
 * Profile, and the bug report pages ({@link BugPages}). A page is built again when you come back to it, so everything it shows is kept here and
 * the network only fills in what isn't yet.
 */
public final class Pages {

    private final Ui ui;
    private final CommunityApp.Looks looks = CommunityApp.get().looks();
    private final Host host;
    private final Sheets sheets;
    /** Bug reports and suggestions. */
    public final Reports reports;

    // What's been loaded.
    private static final String TRENDING = "Trending", NEW = "New", TOP = "Top";
    private static final String[] TABS = {TRENDING, NEW, TOP};
    private String tab = TRENDING;
    private final Map<String, List<Api.Theme>> lists = new HashMap<>();
    private final Map<String, Integer> listNext = new HashMap<>();
    private Api.Theme featured;
    private boolean featuredLoaded;
    /** Where the theme of the month goes when it comes: the box of the gallery built last. */
    private Api.Callback<Api.Theme> featuredShow;
    /** Each tab's list on the gallery built last, for answers that come after a rebuild. */
    private final Map<String, LinearLayout> listViews = new HashMap<>();
    /** Trending fell back to the most added: the server has no weekly ranking yet. */
    private boolean trendingAllTime;
    /** What's being asked for right now, so a rebuild doesn't ask again: "featured", "list:New" and so on. */
    private final java.util.Set<String> asking = new java.util.HashSet<>();
    private String search = "";
    private List<Api.Theme> results;
    private String searchError;
    private List<Api.Theme> monthTop, allTop;
    private List<Api.Creator> creators;
    private List<Api.Theme> mine;
    private boolean leadersCreators;
    private boolean leadersAllTime;
    private boolean refreshed;
    /** Why the gallery can't be shown yet, once the server has been asked. */
    private String notReady;
    /** The gallery built last. */
    private View galleryView;

    public Pages(android.app.Activity activity, Host host) {
        this(activity, host, "Report a bug",
                "Something in a patch not working? It goes to GitHub as an issue, and you can follow it here, "
                        + "with or without an account.");
    }

    /** {@code title} and {@code line} are the top of the page with your reports. */
    public Pages(android.app.Activity activity, Host host, String title, String line) {
        this.ui = new Ui(activity);
        this.host = host;
        this.sheets = new Sheets(ui, () -> {
            mine = null;
            host.refresh();
        });
        this.reports = new Reports(ui, host, sheets, title, line);
    }

    /** False where the app has no glass bar in this build: then there are only the reports. */
    public boolean hasThemes() {
        return looks != null;
    }

    /**
     * From the menu's Community row: the notice and the privacy policy until they're agreed to
     * (or what changed, if an older policy was), then the gallery.
     */
    public void open() {
        if (!Api.consented()) {
            sheets.agreeFirst(this::openGallery);
            return;
        }
        openGallery();
    }

    /** From a theme's page on the web: its page here, once the notice is agreed to. Only shows it. */
    public void openLinked(String id) {
        Runnable open = () -> {
            linked = null;
            linkedError = null;
            host.push(() -> linkedPage(id));
        };
        if (Api.consented()) open.run();
        else sheets.agreeFirst(open);
    }

    private Api.Theme linked;
    private String linkedError;

    private View linkedPage(String id) {
        if (linked != null) return themePage(linked);
        LinearLayout list = ui.list();
        list.addView(ui.title("Theme", null));
        if (linkedError != null) {
            list.addView(ui.problem(linkedError, () -> {
                linkedError = null;
                host.refresh();
            }));
        } else {
            list.addView(ui.loading("Loading the theme"));
            if (asking.add("linked")) {
                Api.theme(id, (t, error) -> {
                    asking.remove("linked");
                    linked = t;
                    linkedError = t == null ? error != null ? error : "The theme didn't load. Try again." : null;
                    host.refresh();
                });
            }
        }
        return ui.page("Theme", list, host::back);
    }

    private void openGallery() {
        notReady = null;
        host.push(this::gallery);
        if (!refreshed && Api.account() != null) {
            refreshed = true;
            Api.refresh((a, e) -> {
            });
        }
        if (!Api.askedAboutAccount() && Api.account() == null) {
            ui.activity.getWindow().getDecorView().postDelayed(() -> {
                // Only while the gallery is still what's on screen.
                View shown = galleryView;
                if (shown != null && shown.isShown()) sheets.accountQuestion();
            }, 450);
        }
    }

    /**
     * Without the Community patch: what it is, and how to get it. On the kit like the rest,
     * for the menu's Community row.
     */
    public static View unavailable(android.app.Activity activity, Runnable back) {
        Ui ui = new Ui(activity);
        LinearLayout list = ui.list();
        list.addView(HeroHeader.build(ui.activity, ui.p,
                new CommunityHero(ui.activity, new java.util.ArrayList<>()), "Community",
                "Glass bar themes made by other people: try them on your bar, add the ones you like and share your own builds.",
                null, null));
        LinearLayout card = ui.card();
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(ui.dp(20), ui.dp(24), ui.dp(20), ui.dp(22));
        ImageView icon = new ImageView(activity);
        icon.setImageDrawable(CommunityIcons.tile(
                app.southstar21.extension.shared.settings.Icons.Glyph.COMMUNITY, Ui.PURPLE, ui.density, 56));
        card.addView(icon, new LinearLayout.LayoutParams(ui.dp(56), ui.dp(56)));
        TextView t = ui.text("Not in this build", 18, ui.text1, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, ui.dp(14), 0, 0);
        card.addView(t);
        TextView s = ui.text("To use it, patch Instagram again with the Community patch turned on. "
                + "Nothing goes to the server until you open Community and agree.", 14, ui.text2, false);
        s.setGravity(Gravity.CENTER);
        s.setPadding(0, ui.dp(6), 0, 0);
        card.addView(s);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = ui.dp(16);
        list.addView(card, lp);
        return ui.page("Community", list, back);
    }

    /**
     * The still stages shown in lists, kept across rebuilds: the menu builds a page again when
     * you come back to it, and a new stage would blank and fade in again.
     */
    private final Map<String, CommunityApp.Stage> stills = new HashMap<>();

    /** The gallery's header, while it's on screen. */
    private CommunityHero hero;

    /** Themes for the header: the trending ones if they're here, the theme of the month, else none. */
    private java.util.List<String> heroCodes() {
        java.util.List<String> codes = new java.util.ArrayList<>();
        if (featured != null) codes.add(featured.code);
        for (String tab : TABS) {
            List<Api.Theme> themes = lists.get(tab);
            if (themes != null) for (Api.Theme t : themes) codes.add(t.code);
        }
        return codes;
    }

    private View stillView(String spot, String code, float cornerDp) {
        CommunityApp.Stage stage = still(spot, code, cornerDp);
        return stage != null ? stage.view() : null;
    }

    private CommunityApp.Stage still(String spot, String code, float cornerDp) {
        String key = spot + "|" + code + "|" + ui.activity.getResources().getDisplayMetrics().widthPixels;
        CommunityApp.Stage stage = stills.get(key);
        if (stage == null) {
            stage = looks.stage(ui.activity, code, ui.dp(cornerDp), false);
            if (stage == null) return null;
            // A poster behind the bar, its colors from the code: the same theme looks the same everywhere.
            stage.poster(Math.floorMod(code.hashCode(), 8));
            if (stills.size() >= 80) stills.clear();
            stills.put(key, stage);
        }
        View view = stage.view();
        if (view.getParent() instanceof ViewGroup) ((ViewGroup) view.getParent()).removeView(view);
        return stage;
    }

    /**
     * Swaps what {@code box} shows without the page jumping: it keeps its height while it's
     * refilled, then eases down to the new one if that's shorter.
     */
    private static final Map<View, ValueAnimator> HOLDS = new java.util.WeakHashMap<>();

    private static void holdHeight(View box, Runnable fill) {
        int h = box.getHeight();
        ValueAnimator old = HOLDS.remove(box);
        if (old != null) old.cancel();
        box.setMinimumHeight(h);
        fill.run();
        if (h <= 0) return;
        ValueAnimator shrink = ValueAnimator.ofInt(h, 0);
        shrink.setStartDelay(60);
        shrink.setDuration(Motion.SLOW);
        shrink.setInterpolator(Motion.SPRING);
        shrink.addUpdateListener(a -> box.setMinimumHeight((int) a.getAnimatedValue()));
        shrink.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (HOLDS.get(box) == shrink) HOLDS.remove(box);
            }
        });
        HOLDS.put(box, shrink);
        shrink.start();
    }

    // region Gallery (board 24)

    private View gallery() {
        LinearLayout list = ui.list();
        list.addView(HeroHeader.build(ui.activity, ui.p,
                hero = new CommunityHero(ui.activity, heroCodes()), "Community",
                "Give your bar a new look today.", null, null));

        boolean ready = Boolean.TRUE.equals(Api.themesTaken());
        // Search: a theme's name or a whole code.
        if (ready) list.addView(searchField(), sized(ViewGroup.LayoutParams.MATCH_PARENT, 48, 14));

        LinearLayout body = new LinearLayout(ui.activity);
        body.setOrientation(LinearLayout.VERTICAL);
        if (ready && search.isEmpty()) {
            // Trending, New, Top: the same pill as the rest of the menu, the list under it keeps
            // its height while it changes.
            Fluid.Segmented tabs = new Fluid.Segmented(ui.activity, ui.p, TABS, indexOf(TABS, tab), 40, 14);
            tabs.setListener(i -> {
                tab = TABS[i];
                holdHeight(body, () -> fillGallery(body));
            });
            list.addView(tabs, topMargin(16));
        }
        list.addView(body);
        if (ready) fillGallery(body);
        else fillNotReady(body);

        // What the first open said, to read again, and the privacy policy.
        list.addView(ui.heading("About", null, null));
        LinearLayout about = ui.card();
        LinearLayout what = ui.iconRow(Ui.INFO, ui.text1, "About Community", ui.text1, null, ui.chevron());
        what.setOnClickListener(v -> sheets.firstOpen(() -> {
        }));
        about.addView(what);
        about.addView(ui.hairline(Ui.indent(true)));
        LinearLayout privacy = ui.iconRow(Ui.SHIELD, ui.text1, "Privacy policy", ui.text1, null, ui.chevron());
        privacy.setOnClickListener(v -> sheets.policy(null));
        about.addView(privacy);
        list.addView(about);
        list.addView(ui.footer("Community is in beta, so things may still change."));

        // Share yours (your bar or a saved build; signs in first if needed), and Profile.
        View share = ready ? ui.roundButton(ui.topIcon("share"), "Share a build", sheets::pickBuild) : null;
        Api.Account me = Api.account();
        View you;
        if (me != null) {
            ImageView a = new ImageView(ui.activity);
            a.setImageDrawable(Avatars.drawable(me.avatar));
            a.setContentDescription(Tr.t("Profile"));
            a.setClickable(true);
            a.setOnClickListener(v -> openYou());
            Fluid.press(a, 0.92f, 0.92f);
            you = a;
        } else {
            you = ui.roundButton(ui.topIcon("person"), "Profile", this::openYou);
        }
        View page = share != null ? ui.page("Community", list, host::back, share, you) : ui.page("Community", list, host::back, you);
        galleryView = page;
        return page;
    }

    /** While the server hasn't said it takes this app's themes: asks, and says so if it doesn't. */
    private void fillNotReady(LinearLayout body) {
        if (notReady != null) {
            body.addView(ui.problem(notReady, Boolean.FALSE.equals(Api.themesTaken()) ? null : () -> {
                notReady = null;
                host.refresh();
            }), topMargin(14));
            return;
        }
        body.addView(ui.loading("Loading themes"), topMargin(14));
        if (!asking.add("ready")) return;
        Api.checkThemes((ready, error) -> {
            asking.remove("ready");
            if (!Boolean.TRUE.equals(ready)) notReady = error != null ? error : Api.THEMES_NOT_YET;
            host.refresh();
        });
    }

    private void openYou() {
        mine = null; // Fresh each visit: a theme may have gone live or been declined since.
        host.push(this::you);
    }

    private static int indexOf(String[] all, String one) {
        for (int i = 0; i < all.length; i++) if (all[i].equals(one)) return i;
        return 0;
    }

    private View searchField() {
        EditText field = ui.field("Themes or a code");
        field.setText(search);
        field.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        field.setCompoundDrawablesRelativeWithIntrinsicBounds(sized(ui.icon(Ui.SEARCH, ui.text2), 20), null, null, null);
        field.setCompoundDrawablePadding(ui.dp(10));
        // A card colored pill on the page, like the menu's search; a field's grey with a ring while typing.
        GradientDrawable idle = Fluid.card(ui.activity, ui.p, 24);
        idle.setCornerRadius(10000f);
        GradientDrawable focused = Fluid.pill(ui.field);
        focused.setStroke(Math.max(1, ui.dp(1.5f)), ui.accent);
        field.setBackground(idle);
        field.setOnFocusChangeListener((v, has) -> field.setBackground(has ? focused : idle));
        field.setOnEditorActionListener((v, action, event) -> {
            boolean go = action == EditorInfo.IME_ACTION_SEARCH
                    || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER);
            if (!go) return false;
            hideKeyboard(field);
            runSearch(field.getText().toString().trim());
            return true;
        });
        return field;
    }

    private android.graphics.drawable.Drawable sized(android.graphics.drawable.Drawable d, int dp) {
        d.setBounds(0, 0, ui.dp(dp), ui.dp(dp));
        return new android.graphics.drawable.LayerDrawable(new android.graphics.drawable.Drawable[]{d}) {
            @Override
            public int getIntrinsicWidth() {
                return ui.dp(dp);
            }

            @Override
            public int getIntrinsicHeight() {
                return ui.dp(dp);
            }
        };
    }

    private void runSearch(String q) {
        search = q;
        results = null;
        if (q.isEmpty()) {
            host.refresh();
            return;
        }
        Api.themes("-adds", q, 1, (page, error) -> {
            if (!q.equals(search)) return;
            results = page != null ? page.items : new ArrayList<>();
            searchError = page == null ? (error != null ? error : "The search didn't go through. Try again.") : null;
            host.refresh();
        });
        host.refresh();
    }

    private void fillGallery(LinearLayout body) {
        body.removeAllViews();
        if (!search.isEmpty()) {
            body.addView(ui.heading(Tr.f("Results for “%s”", search), "Clear search", () -> runSearch("")));
            if (results == null) {
                body.addView(ui.loading("Searching"));
            } else if (searchError != null) {
                String again = search;
                body.addView(ui.problem(searchError, () -> runSearch(again)));
            } else if (results.isEmpty()) {
                String why = ThemeCodes.looksLikeCode(search) && ThemeCodes.own(search, CommunityApp.get().id(), looks) == null
                        ? looks.problem(search) : "No themes found. Try another name, or paste a whole code.";
                body.addView(ui.problem(why, null));
            } else {
                body.addView(grid(results, "search"));
            }
            return;
        }

        // Theme of the Month, on Trending.
        if (TRENDING.equals(tab)) {
            LinearLayout featuredBox = new LinearLayout(ui.activity);
            featuredBox.setOrientation(LinearLayout.VERTICAL);
            body.addView(featuredBox);
            Api.Callback<Api.Theme> show = (t, error) -> {
                featuredBox.removeAllViews();
                if (t == null) return;
                featuredBox.addView(ui.heading("Theme of the Month", null, null));
                featuredBox.addView(featuredCard(t));
            };
            featuredShow = show;
            if (featuredLoaded) {
                show.done(featured, null);
            } else if (asking.add("featured")) {
                Api.featured((t, error) -> {
                    asking.remove("featured");
                    featuredLoaded = error == null;
                    featured = t;
                    if (featuredShow != null) featuredShow.done(t, error);
                });
            }
        }

        body.addView(TRENDING.equals(tab) ? ui.heading(trendingAllTime ? "Most added" : "Trending this week", "See all",
                () -> host.push(this::leaders))
                : NEW.equals(tab) ? ui.heading("Just shared", null, null)
                : ui.heading("Most added", "See all", () -> host.push(this::leaders)));
        LinearLayout themes = new LinearLayout(ui.activity);
        themes.setOrientation(LinearLayout.VERTICAL);
        body.addView(themes);
        listViews.put(tab, themes);
        List<Api.Theme> loaded = lists.get(tab);
        if (loaded != null) {
            showThemes(themes, tab);
        } else {
            themes.addView(ui.loading("Loading themes"));
            load(tab, 1);
        }
    }

    /** Loads a page of {@code which}'s list, unless it's being loaded; shown in its list on the gallery built last. */
    private void load(String which, int from) {
        if (!asking.add("list:" + which)) return;
        Api.Callback<Api.Page<Api.Theme>> done = (page, error) -> {
            asking.remove("list:" + which);
            LinearLayout themes = listViews.get(which);
            if (error != null) {
                if (themes == null || !which.equals(tab)) return;
                if (from != 1) {
                    // What's loaded stays: only Show more failed.
                    sheets.toast(error);
                    showThemes(themes, which);
                    return;
                }
                themes.removeAllViews();
                themes.addView(ui.problem(error, () -> {
                    LinearLayout now = listViews.get(which);
                    if (now != null) {
                        now.removeAllViews();
                        now.addView(ui.loading("Loading themes"));
                    }
                    load(which, from);
                }));
                return;
            }
            List<Api.Theme> all = from == 1 || lists.get(which) == null ? new ArrayList<>() : lists.get(which);
            all.addAll(page.items);
            lists.put(which, all);
            listNext.put(which, page.next);
            // The header's bars: from the themes people made, now that there are some.
            if (hero != null) hero.use(heroCodes());
            if (themes != null && which.equals(tab)) showThemes(themes, which);
        };
        if (TRENDING.equals(which)) {
            Api.top("week", (items, error) -> {
                // A server without rankings yet: the most added instead, and the heading says so.
                if (Api.NO_RANKINGS.equals(error)) {
                    Api.top("all", (all, e2) -> {
                        if (e2 == null && !trendingAllTime) {
                            trendingAllTime = true;
                            host.refresh();
                        }
                        done.done(onlyPage(all), e2);
                    });
                    return;
                }
                if (error == null) trendingAllTime = false;
                done.done(onlyPage(items), error);
            });
        } else {
            Api.themes(NEW.equals(which) ? "-created" : "-adds", null, from, done);
        }
    }

    /** A list that comes whole: the themes made in this app first. */
    private static Api.Page<Api.Theme> onlyPage(List<Api.Theme> themes) {
        if (themes == null) return null;
        Api.Page<Api.Theme> page = new Api.Page<>();
        page.items.addAll(Api.ownFirst(themes));
        return page;
    }

    private void showThemes(LinearLayout themes, String which) {
        themes.removeAllViews();
        List<Api.Theme> items = lists.get(which);
        if (items == null) return;
        Integer next = listNext.get(which);
        boolean more = next != null && next != 0;
        if (items.isEmpty() && !more) {
            themes.addView(ui.problem("No themes here yet. Share yours with the share button at the top.",
                    "Share one of your builds", sheets::pickBuild));
            return;
        }
        if (!items.isEmpty()) themes.addView(grid(items, "tile"));
        if (more) {
            TextView button = ui.button("Show more", Ui.CARD, null);
            button.setOnClickListener(v -> {
                button.setEnabled(false);
                button.setText(Tr.t("Loading"));
                load(which, next);
            });
            themes.addView(button, topMarginButton(14));
        }
    }

    private View featuredCard(Api.Theme t) {
        LinearLayout card = new LinearLayout(ui.activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(Fluid.card(ui.activity, ui.p, 26));
        card.setPadding(ui.dp(6), ui.dp(6), ui.dp(6), ui.dp(6));
        FrameLayout top = picture(still("featured", t.code, 0), 0);
        addMadeIn(top, t);
        top.addView(addButton(t), corner(Gravity.TOP | Gravity.END));
        card.addView(top, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(180)));

        LinearLayout row = new LinearLayout(ui.activity);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPaddingRelative(ui.dp(8), ui.dp(12), ui.dp(6), ui.dp(6));
        row.addView(ui.avatar(t.avatar, 36));
        LinearLayout labels = new LinearLayout(ui.activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPaddingRelative(ui.dp(12), 0, ui.dp(8), 0);
        labels.addView(ui.line(t.name, 17, ui.text1, true));
        TextView by = ui.line(t.handle.isEmpty() ? stats(t).substring(2) : t.handle + stats(t), 13, ui.text2, false);
        by.setPadding(0, ui.dp(3), 0, 0);
        labels.addView(by);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(ui.smallButton("Try", true, () -> tryTheme(t)),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ui.dp(36)));
        card.addView(row);
        card.setContentDescription(Tr.f("%s. Opens it.", spoken(t)));
        card.setOnClickListener(v -> openTheme(t));
        Fluid.press(card, 0.98f, 0.98f);
        return card;
    }

    private static String stats(Api.Theme t) {
        StringBuilder s = new StringBuilder();
        if (t.ratingCount > 0) s.append(", ★ ").append(Ui.rating(t.rating()));
        s.append(", ").append(Ui.count(t.adds)).append(t.adds == 1 ? " add" : " adds");
        return s.toString();
    }

    /**
     * A stage as a picture: its feed and bar, without the post's header at the top in Instagram,
     * {@code ratio} times as tall as wide, or as tall as
     * it's given if 0. Rounded like the garage's.
     */
    private FrameLayout picture(CommunityApp.Stage shown, float ratio) {
        View stage = shown != null ? shown.view() : null;
        FrameLayout box = new FrameLayout(ui.activity) {
            @Override
            protected void onMeasure(int widthSpec, int heightSpec) {
                int w = MeasureSpec.getSize(widthSpec);
                int h = ratio > 0 ? Math.round(w * ratio) : MeasureSpec.getSize(heightSpec);
                if (stage != null && stage.getParent() == this) {
                    int cut = Math.round(w * shown.topCut());
                    LayoutParams lp = (LayoutParams) stage.getLayoutParams();
                    lp.topMargin = -cut;
                    lp.height = h + cut;
                }
                super.onMeasure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.EXACTLY),
                        MeasureSpec.makeMeasureSpec(h, MeasureSpec.EXACTLY));
            }
        };
        if (stage != null) box.addView(stage, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        box.setBackground(ui.round(ui.inner, ui.dp(20)));
        box.setClipToOutline(true);
        return box;
    }

    /** What Add says: added, and which of your oldest builds made room for it, if one did (40 at most). */
    private static String addedNote(String madeRoom) {
        return madeRoom == null ? "Added to your builds in the garage"
                : Tr.f("Added to your builds. “%s” made room (40 at most).", madeRoom);
    }

    private FrameLayout.LayoutParams corner(int gravity) {
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ui.dp(32), ui.dp(32), gravity);
        lp.setMargins(ui.dp(8), ui.dp(8), ui.dp(8), ui.dp(8));
        return lp;
    }

    /** A round button over a theme's picture: adds it to your builds, a tick once it's there. */
    private View addButton(Api.Theme t) {
        ImageView b = new ImageView(ui.activity);
        boolean saved = looks.isSaved(t.code);
        b.setImageDrawable(ui.icon(saved ? Ui.CHECK : Ui.PLUS_SMALL, ui.p.accentOnWhite()));
        b.setPadding(ui.dp(6), ui.dp(6), ui.dp(6), ui.dp(6));
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.OVAL);
        bg.setColor(0xEBFFFFFF);
        b.setBackground(bg);
        b.setClickable(true);
        b.setContentDescription(Tr.t(saved ? "In your builds" : "Add to your builds"));
        b.setOnClickListener(v -> {
            if (looks.isSaved(t.code)) {
                sheets.toast("It's in your builds in the Glass garage.");
                return;
            }
            String madeRoom = looks.save(t.name, t.code);
            b.setImageDrawable(ui.icon(Ui.CHECK, ui.p.accentOnWhite()));
            b.setContentDescription(Tr.t("In your builds"));
            sheets.toast(addedNote(madeRoom));
            if (!Api.added(t.id)) {
                Api.add(t.id, (adds, error) -> {
                    if (adds != null && adds > 0) t.adds = adds;
                });
            }
        });
        Fluid.press(b, 0.9f, 0.9f);
        return b;
    }

    /** Themes two by two, as the garage's builds. */
    private View grid(List<Api.Theme> items, String spot) {
        LinearLayout rows = new LinearLayout(ui.activity);
        rows.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < items.size(); i += 2) {
            LinearLayout row = new LinearLayout(ui.activity);
            row.setBaselineAligned(false);
            for (int k = 0; k < 2; k++) {
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                if (k == 1) lp.setMarginStart(ui.dp(12));
                row.addView(i + k < items.size() ? tile(items.get(i + k), spot) : new View(ui.activity), lp);
            }
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            if (i > 0) rowLp.topMargin = ui.dp(12);
            rows.addView(row, rowLp);
        }
        return rows;
    }

    private View tile(Api.Theme t, String spot) {
        LinearLayout tile = new LinearLayout(ui.activity);
        tile.setOrientation(LinearLayout.VERTICAL);
        tile.setBackground(Fluid.card(ui.activity, ui.p, 26));
        tile.setPadding(ui.dp(6), ui.dp(6), ui.dp(6), ui.dp(10));
        FrameLayout picture = picture(still(spot, t.code, 0), 1.08f);
        addMadeIn(picture, t);
        picture.addView(addButton(t), corner(Gravity.TOP | Gravity.END));
        tile.addView(picture);

        TextView name = ui.line(t.name, 15, ui.text1, true);
        name.setPaddingRelative(ui.dp(8), ui.dp(10), ui.dp(6), 0);
        tile.addView(name);
        LinearLayout by = new LinearLayout(ui.activity);
        by.setGravity(Gravity.CENTER_VERTICAL);
        by.setPaddingRelative(ui.dp(8), ui.dp(5), ui.dp(6), 0);
        by.addView(ui.avatar(t.avatar, 16));
        TextView handle = ui.line(t.handle, 12, ui.text2, false);
        handle.setPadding(ui.dp(6), 0, ui.dp(6), 0);
        by.addView(handle, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        String numbers = (t.ratingCount > 0 ? "★ " + Ui.rating(t.rating()) + " " : "") + "+" + Ui.count(t.adds);
        by.addView(ui.line(numbers, 12, ui.text2, false));
        tile.addView(by);
        tile.setContentDescription(Tr.f(t.adds == 1 ? "%1$s, %2$s add. Opens it." : "%1$s, %2$s adds. Opens it.",
                spoken(t), Ui.count(t.adds)));
        tile.setOnClickListener(v -> openTheme(t));
        Fluid.press(tile, 0.97f, 0.97f);
        return tile;
    }

    private void openTheme(Api.Theme t) {
        host.push(() -> themePage(t));
    }

    private void tryTheme(Api.Theme t) {
        looks.tryInGarage(ui.activity, t.name, t.code);
    }

    // endregion

    // region A theme (board 25)

    private View themePage(Api.Theme t) {
        LinearLayout list = ui.list();
        list.addView(ui.title(t.name, null));
        // Who made it (to their page), and its badges.
        LinearLayout by = new LinearLayout(ui.activity);
        by.setGravity(Gravity.CENTER_VERTICAL);
        by.setPadding(ui.dp(8), ui.dp(2), ui.dp(8), ui.dp(4));
        LinearLayout who = new LinearLayout(ui.activity);
        who.setGravity(Gravity.CENTER_VERTICAL);
        who.addView(ui.avatar(t.avatar, 24));
        TextView handle = ui.line(t.handle, 15, ui.text1, true);
        handle.setPaddingRelative(ui.dp(8), 0, ui.dp(2), 0);
        who.addView(handle);
        who.addView(ui.iconView(Ui.CHEVRON, ui.text2, 14));
        who.setContentDescription(Tr.f("By %s. Opens their page.", t.handle));
        who.setOnClickListener(v -> host.push(() -> creatorPage(t.creator, t.handle, t.avatar)));
        Fluid.press(who, 0.96f, 0.96f);
        by.addView(who);
        LinearLayout badges = new LinearLayout(ui.activity);
        badges.setGravity(Gravity.CENTER_VERTICAL);
        by.addView(badges);
        list.addView(by);

        if (t.foreign() && !t.app.isEmpty()) {
            LinearLayout from = new LinearLayout(ui.activity);
            from.setPadding(ui.dp(8), ui.dp(4), ui.dp(8), 0);
            from.addView(ui.pill(madeIn(t), ui.accent));
            list.addView(from);
        }

        // The bar, live, on what it sits over. Nothing of one that doesn't fit: only that it doesn't.
        boolean fits = !t.code.isEmpty();
        if (!fits) {
            LinearLayout card = ui.card();
            card.addView(ui.problem("This theme doesn't fit the bar in this app.", null));
            list.addView(card, topMargin(14));
        }
        CommunityApp.Stage stage = fits ? looks.stage(ui.activity, t.code, ui.dp(20), true) : null;
        if (stage != null) {
            LinearLayout card = new LinearLayout(ui.activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(Fluid.card(ui.activity, ui.p, 26));
            card.setPadding(ui.dp(6), ui.dp(6), ui.dp(6), ui.dp(8));
            card.addView(stage.view(), new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ui.dp(220)));
            Fluid.Segmented over = new Fluid.Segmented(ui.activity, ui.p, looks.backdrops(), 0, 36, 13);
            over.setListener(stage::backdrop);
            over.setContentDescription(Tr.t("What the bar sits over"));
            LinearLayout.LayoutParams overLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            overLp.setMargins(ui.dp(4), ui.dp(8), ui.dp(4), 0);
            card.addView(over, overLp);
            list.addView(card, topMargin(14));
        }

        // Adds, rating, place this month.
        LinearLayout numbers = ui.card();
        numbers.setOrientation(LinearLayout.HORIZONTAL);
        numbers.setPadding(0, ui.dp(14), 0, ui.dp(14));
        LinearLayout addsBox = stat(Ui.count(t.adds), t.adds == 1 ? "Add" : "Adds");
        numbers.addView(addsBox, statLp());
        numbers.addView(statDivider());
        numbers.addView(stat(t.ratingCount > 0 ? Ui.rating(t.rating()) : "–",
                t.ratingCount == 1 ? "1 rating" : t.ratingCount + " ratings"), statLp());
        numbers.addView(statDivider());
        LinearLayout rankBox = stat("–", "This month");
        numbers.addView(rankBox, statLp());
        list.addView(numbers, topMargin(12));
        fillRank(t, rankBox, badges);

        // Try it, add it.
        if (fits) addButtons(t, list, addsBox);

        // Your rating, of one that can be seen.
        Api.Account me = Api.account();
        boolean own = me != null && me.id.equals(t.creator);
        if (!own && fits) {
            list.addView(ui.heading("Your rating", null, null));
            LinearLayout rateCard = ui.card();
            rateCard.setGravity(Gravity.CENTER_HORIZONTAL);
            rateCard.setPadding(ui.dp(16), ui.dp(14), ui.dp(16), ui.dp(14));
            LinearLayout stars = new LinearLayout(ui.activity);
            stars.setGravity(Gravity.CENTER);
            rateCard.addView(stars);
            list.addView(rateCard);
            fillStars(t, stars, 0, null);
            if (me != null) {
                Api.myRating(t.id, (r, error) -> {
                    if (r != null) fillStars(t, stars, Integer.parseInt(r[1]), r[0]);
                });
            }
        }

        // The code, the link, report.
        list.addView(ui.heading("This theme", null, null));
        LinearLayout card = ui.card();
        if (fits) addCode(t, card);
        LinearLayout linkRow = ui.iconRow(Ui.LINK, ui.text1, "Share a link", ui.text1, null, ui.chevron());
        linkRow.setOnClickListener(v -> shareLink(t));
        card.addView(linkRow);
        if (!own) {
            card.addView(ui.hairline(Ui.indent(true)));
            LinearLayout reportRow = ui.iconRow(Ui.FLAG, Ui.RED, "Report", Ui.RED, null, null);
            reportRow.setOnClickListener(v -> sheets.report(t));
            card.addView(reportRow);
        }
        list.addView(card);
        return ui.page(t.name, list, host::back,
                ui.roundButton(ui.topIcon("share"), Tr.f("Share a link to %s", t.name), () -> shareLink(t)));
    }

    /** Try on my bar and Add, which counts in {@code addsBox}. */
    private void addButtons(Api.Theme t, LinearLayout list, LinearLayout addsBox) {
        LinearLayout buttons = new LinearLayout(ui.activity);
        buttons.addView(ui.button("Try on my bar", Ui.PRIMARY, () -> tryTheme(t)), ui.buttonLp(1.3f));
        View gap = new View(ui.activity);
        buttons.addView(gap, new LinearLayout.LayoutParams(ui.dp(10), 1));
        boolean saved = looks.isSaved(t.code);
        TextView add = ui.button(saved ? "In your builds" : "Add", Ui.CARD, null);
        add.setOnClickListener(v -> {
            if (looks.isSaved(t.code)) {
                sheets.toast("It's in your builds in the Glass garage.");
                return;
            }
            String madeRoom = looks.save(t.name, t.code);
            add.setText(Tr.t("In your builds"));
            sheets.toast(addedNote(madeRoom));
            if (!Api.added(t.id)) {
                Api.add(t.id, (adds, error) -> {
                    if (adds == null || adds <= 0) return;
                    t.adds = adds;
                    ((TextView) addsBox.getChildAt(0)).setText(Tr.t(Ui.count(adds)));
                    ((TextView) addsBox.getChildAt(1)).setText(Tr.t(adds == 1 ? "Add" : "Adds"));
                });
            }
        });
        buttons.addView(add, ui.buttonLp(1f));
        list.addView(buttons, topMargin(16));
        list.addView(ui.footer("Try opens the garage with it as the draft: nothing changes until you tap Apply. "
                + "Add keeps it in your builds."));
    }

    private void addCode(Api.Theme t, LinearLayout card) {
        // As long as fits, shortened in the middle so both ends show.
        TextView code = ui.line(t.code, 13, ui.text2, false);
        code.setTypeface(Typeface.MONOSPACE);
        code.setTextDirection(View.TEXT_DIRECTION_LTR);
        code.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        LinearLayout codeRow = ui.iconRow(Ui.COPY, ui.text1, "Copy the code", ui.text1, null, null);
        ((LinearLayout) codeRow.getChildAt(1)).addView(code);
        code.setPadding(0, ui.dp(3), 0, 0);
        codeRow.setOnClickListener(v -> {
            copy(t.code);
            sheets.toast("Code copied");
        });
        card.addView(codeRow);
        card.addView(ui.hairline(Ui.indent(true)));
    }

    private void fillStars(Api.Theme t, LinearLayout stars, int mine, String ratingId) {
        stars.removeAllViews();
        for (int i = 1; i <= 5; i++) {
            ImageView star = ui.iconView(i <= mine ? Ui.STAR : Ui.STAR_OUTLINE, i <= mine ? Ui.GOLD : ui.text3, 34);
            star.setPadding(ui.dp(3), ui.dp(3), ui.dp(3), ui.dp(3));
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) star.getLayoutParams();
            lp.width = lp.height = ui.dp(44);
            star.setContentDescription(Tr.n(i, "1 star", "%s stars"));
            star.setSelected(i <= mine);
            int stars5 = i;
            star.setOnClickListener(v -> {
                if (Api.account() == null) {
                    sheets.signIn("Sign in to rate", () -> rate(t, stars, stars5, null, mine));
                    return;
                }
                rate(t, stars, stars5, ratingId, mine);
            });
            Fluid.press(star, 0.9f, 0.9f);
            stars.addView(star);
        }
    }

    /** Shows {@code value} at once, and the rating it had ({@code before}) again if it didn't go through. */
    private void rate(Api.Theme t, LinearLayout stars, int value, String ratingId, int before) {
        Api.Account me = Api.account();
        if (me != null && me.id.equals(t.creator)) {
            sheets.toast("You can't rate your own theme.");
            return;
        }
        fillStars(t, stars, value, ratingId);
        Api.rate(t.id, ratingId, value, (id, error) -> {
            if (error != null) {
                sheets.toast(error);
                fillStars(t, stars, before, ratingId);
                return;
            }
            fillStars(t, stars, value, id);
        });
    }

    private void fillRank(Api.Theme t, LinearLayout rankBox, LinearLayout badges) {
        if (monthTop == null) {
            Api.top("month", (items, error) -> {
                if (items == null) return;
                monthTop = items;
                fillRank(t, rankBox, badges);
            });
            return;
        }
        badges.removeAllViews();
        for (Api.Theme r : monthTop) {
            if (!r.id.equals(t.id) || r.periodAdds == 0) continue;
            ((TextView) rankBox.getChildAt(0)).setText("#" + r.rank);
            if (r.rank <= 10) badges.addView(badge("Top 10", Ui.ORANGE, 8));
        }
        if (!t.month.isEmpty()) badges.addView(badge("Theme of the Month", Ui.PURPLE, 8));
    }

    private LinearLayout stat(String value, String label) {
        LinearLayout box = new LinearLayout(ui.activity);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        TextView v = ui.text(value, 20, ui.text1, true);
        v.setGravity(Gravity.CENTER);
        // The dash stands for nothing yet, which is what TalkBack says instead of "en dash".
        v.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host, android.view.accessibility.AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                if ("–".contentEquals(((TextView) host).getText())) info.setText(Tr.t("None yet"));
            }
        });
        box.addView(v);
        TextView l = ui.line(label, 12, ui.text2, false);
        l.setGravity(Gravity.CENTER);
        l.setPadding(ui.dp(4), ui.dp(4), ui.dp(4), 0);
        box.addView(l);
        return box;
    }

    private LinearLayout.LayoutParams statLp() {
        return new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
    }

    private View statDivider() {
        View line = new View(ui.activity);
        line.setBackgroundColor(ui.divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(Math.max(1, ui.dp(1)), ui.dp(30));
        lp.gravity = Gravity.CENTER_VERTICAL;
        line.setLayoutParams(lp);
        return line;
    }

    /** The name of the app a theme was made in, on it wherever it's shown in another. */
    private static String madeIn(Api.Theme t) {
        return Tr.f("Made in %s", ThemeCodes.name(t.app));
    }

    private void addMadeIn(FrameLayout picture, Api.Theme t) {
        if (!t.foreign()) return;
        TextView chip = ui.line(madeIn(t), 11, 0xFF1C1C1E, true);
        chip.setPadding(ui.dp(9), ui.dp(4), ui.dp(9), ui.dp(4));
        chip.setBackground(Fluid.pill(0xEBFFFFFF));
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.START);
        // Clear of the round button at the other end.
        lp.topMargin = ui.dp(12);
        lp.setMarginStart(ui.dp(8));
        lp.setMarginEnd(ui.dp(48));
        picture.addView(chip, lp);
    }

    /** {@link #by}, and where it was made if that's another app. */
    private static String spoken(Api.Theme t) {
        return t.foreign() ? by(t) + ", " + madeIn(t) : by(t);
    }

    /** " by its creator", or nothing once the creator's account is gone. */
    private static String by(Api.Theme t) {
        return t.handle == null || t.handle.isEmpty() ? t.name : Tr.f("%1$s by %2$s", t.name, t.handle);
    }

    private void shareLink(Api.Theme t) {
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        boolean nameless = t.handle == null || t.handle.isEmpty();
        // For the app it was made in: that's the one the link opens.
        String what = !t.app.isEmpty() && !ThemeCodes.INSTAGRAM.equals(t.app)
                ? nameless ? Tr.f("A glass bar for the %1$s app: “%2$s”", ThemeCodes.name(t.app), t.name)
                : Tr.f("A glass bar for the %1$s app: “%2$s” by %3$s", ThemeCodes.name(t.app), t.name, t.handle)
                : nameless ? Tr.f("A glass bar for Instagram: “%s”", t.name)
                : Tr.f("A glass bar for Instagram: “%1$s” by %2$s", t.name, t.handle);
        send.putExtra(Intent.EXTRA_TEXT, what + "\n" + Api.BASE + "/t/" + t.id);
        try {
            ui.activity.startActivity(Intent.createChooser(send, Tr.f("Share %s", t.name)));
        } catch (Exception ignored) {
        }
    }

    private void copy(String text) {
        ClipboardManager cm = (ClipboardManager) ui.activity.getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("Build code", text));
    }

    // endregion

    // region Leaderboards (board 26)

    private View leaders() {
        LinearLayout list = ui.list();
        list.addView(ui.title("Leaderboards", null));
        String[] kinds = {"Themes", "Creators"};
        Fluid.Segmented kind = new Fluid.Segmented(ui.activity, ui.p, kinds, leadersCreators ? 1 : 0, 40, 14);
        list.addView(kind, topMargin(14));
        String[] periods = {"This month", "All time"};
        Fluid.Segmented period = new Fluid.Segmented(ui.activity, ui.p, periods, leadersAllTime ? 1 : 0, 36, 13);
        LinearLayout.LayoutParams periodLp = topMargin(10);
        periodLp.leftMargin = periodLp.rightMargin = ui.dp(36);
        list.addView(period, periodLp);
        period.setVisibility(leadersCreators ? View.GONE : View.VISIBLE);

        LinearLayout box = new LinearLayout(ui.activity);
        box.setOrientation(LinearLayout.VERTICAL);
        list.addView(box, topMargin(14));
        TextView footer = (TextView) ui.footer(leadersFooter());
        list.addView(footer);
        fillLeaders(box);
        kind.setListener(i -> {
            leadersCreators = i == 1;
            period.setVisibility(leadersCreators ? View.GONE : View.VISIBLE);
            footer.setText(Tr.t(leadersFooter()));
            holdHeight(box, () -> fillLeaders(box));
        });
        period.setListener(i -> {
            leadersAllTime = i == 1;
            footer.setText(Tr.t(leadersFooter()));
            holdHeight(box, () -> fillLeaders(box));
        });
        return ui.page("Leaderboards", list, host::back);
    }

    private String leadersFooter() {
        return leadersCreators
                ? "Ranked by every add of their themes, one per install."
                : leadersAllTime ? "Ranked by adds, one per install."
                : "Ranked by adds this month, one per install. The top theme on the 1st becomes Theme of the Month.";
    }

    private void fillLeaders(LinearLayout box) {
        box.removeAllViews();
        if (leadersCreators) {
            if (creators == null) {
                box.addView(ui.loading("Loading creators"));
                Api.creators((items, error) -> {
                    if (!leadersCreators) return;
                    if (error != null) {
                        box.removeAllViews();
                        box.addView(ui.problem(error, () -> fillLeaders(box)));
                        return;
                    }
                    creators = items;
                    fillLeaders(box);
                });
                return;
            }
            if (creators.isEmpty()) {
                box.addView(ui.problem("No creators yet. Share a build and be the first.", null));
                return;
            }
            LinearLayout card = ui.card();
            for (int i = 0; i < creators.size(); i++) {
                Api.Creator c = creators.get(i);
                if (i > 0) card.addView(ui.hairline(16 + 28 + 8 + 40 + 12));
                LinearLayout row = ui.row(64);
                row.setPaddingRelative(ui.dp(16), ui.dp(8), ui.dp(18), ui.dp(8));
                row.addView(rankNumber(c.rank));
                row.addView(ui.avatar(c.avatar, 40));
                LinearLayout labels = new LinearLayout(ui.activity);
                labels.setOrientation(LinearLayout.VERTICAL);
                labels.setPaddingRelative(ui.dp(12), 0, ui.dp(8), 0);
                labels.addView(ui.line(c.handle, 16, ui.text1, true));
                TextView sub = ui.line(c.themes + (c.themes == 1 ? " theme" : " themes"), 13, ui.text2, false);
                sub.setPadding(0, ui.dp(3), 0, 0);
                labels.addView(sub);
                row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(addsLabel(c.adds));
                row.setOnClickListener(v -> host.push(() -> creatorPage(c.id, c.handle, c.avatar)));
                card.addView(row);
            }
            box.addView(card);
            return;
        }
        boolean allTime = leadersAllTime;
        List<Api.Theme> items = allTime ? allTop : monthTop;
        if (items == null) {
            box.addView(ui.loading("Loading themes"));
            Api.top(allTime ? "all" : "month", (loaded, error) -> {
                if (error != null) {
                    if (leadersCreators || leadersAllTime != allTime) return;
                    box.removeAllViews();
                    box.addView(ui.problem(allTime ? error
                            : "This month's ranking isn't on the server yet. All time works.", () -> fillLeaders(box)));
                    return;
                }
                if (allTime) allTop = loaded;
                else monthTop = loaded;
                if (!leadersCreators && leadersAllTime == allTime) fillLeaders(box);
            });
            return;
        }
        List<Api.Theme> shown = new ArrayList<>();
        for (Api.Theme t : items) if (allTime || t.periodAdds > 0) shown.add(t);
        if (shown.isEmpty()) {
            box.addView(ui.problem(allTime ? "No themes yet." : "No adds this month yet.", null));
            return;
        }
        LinearLayout card = ui.card();
        for (int i = 0; i < shown.size(); i++) {
            Api.Theme t = shown.get(i);
            if (i > 0) card.addView(ui.hairline(16 + 28 + 8 + 72 + 12));
            LinearLayout row = ui.row(66);
            row.setPaddingRelative(ui.dp(16), ui.dp(8), ui.dp(18), ui.dp(8));
            row.addView(rankNumber(t.rank));
            View stage = t.code.isEmpty() ? null : stillView("row", t.code, 10);
            if (stage != null) row.addView(stage, new LinearLayout.LayoutParams(ui.dp(72), ui.dp(44)));
            LinearLayout labels = new LinearLayout(ui.activity);
            labels.setOrientation(LinearLayout.VERTICAL);
            labels.setPaddingRelative(ui.dp(12), 0, ui.dp(8), 0);
            labels.addView(ui.line(t.name, 16, ui.text1, true));
            TextView sub = ui.line(t.handle, 13, ui.text2, false);
            sub.setPadding(0, ui.dp(3), 0, 0);
            labels.addView(sub);
            row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(addsLabel(allTime ? t.adds : t.periodAdds));
            row.setOnClickListener(v -> openTheme(t));
            card.addView(row);
        }
        box.addView(card);
    }

    private View addsLabel(int adds) {
        TextView t = ui.text("+" + Ui.count(adds), 14, ui.text2, true);
        t.setContentDescription(Tr.f(adds == 1 ? "%s add" : "%s adds", Ui.count(adds)));
        return t;
    }

    private View rankNumber(int rank) {
        int color = rank == 1 ? Ui.GOLD : rank == 2 ? 0xFFA1A1AA : rank == 3 ? 0xFFCD7F32 : ui.text3;
        TextView n = ui.text(String.valueOf(rank), 17, color, true);
        n.setGravity(Gravity.CENTER);
        n.setLayoutParams(new LinearLayout.LayoutParams(ui.dp(28), ViewGroup.LayoutParams.WRAP_CONTENT));
        ((LinearLayout.LayoutParams) n.getLayoutParams()).setMarginEnd(ui.dp(8));
        return n;
    }

    // endregion

    // region A creator (board 27)

    private final Map<String, Api.Creator> creatorInfo = new HashMap<>();
    private final Map<String, List<Api.Theme>> creatorThemes = new HashMap<>();
    private final Map<String, Runnable> creatorFill = new HashMap<>();
    private final java.util.Set<String> creatorThemesFailed = new java.util.HashSet<>();

    private View creatorPage(String id, String handle, int avatar) {
        LinearLayout list = ui.list();
        LinearLayout head = new LinearLayout(ui.activity);
        head.setOrientation(LinearLayout.VERTICAL);
        head.setPadding(ui.dp(8), ui.dp(4), ui.dp(8), 0);
        ImageView picture = ui.avatar(avatar, 72);
        head.addView(picture);
        TextView name = Fluid.title(ui.activity, handle, ui.p);
        name.setSingleLine(true);
        name.setEllipsize(TextUtils.TruncateAt.END);
        name.setTag("bar_anchor");
        name.setPadding(0, ui.dp(14), 0, 0);
        head.addView(name);
        TextView since = ui.text("", 14, ui.text2, false);
        since.setPadding(0, ui.dp(6), 0, 0);
        head.addView(since);
        LinearLayout badges = new LinearLayout(ui.activity);
        LinearLayout.LayoutParams badgesLp = topMargin(10);
        head.addView(badges, badgesLp);
        list.addView(head);

        LinearLayout numbers = ui.card();
        numbers.setOrientation(LinearLayout.HORIZONTAL);
        numbers.setPadding(0, ui.dp(14), 0, ui.dp(14));
        LinearLayout themesStat = stat("–", "Themes"), addsStat = stat("–", "Adds"),
                rankStat = stat("–", "Creators");
        numbers.addView(themesStat, statLp());
        numbers.addView(statDivider());
        numbers.addView(addsStat, statLp());
        numbers.addView(statDivider());
        numbers.addView(rankStat, statLp());
        list.addView(numbers, topMargin(16));
        list.addView(ui.heading("Themes", null, null));
        LinearLayout grid = new LinearLayout(ui.activity);
        grid.setOrientation(LinearLayout.VERTICAL);
        list.addView(grid);

        Runnable fill = () -> {
            Api.Creator c = creatorInfo.get(id);
            List<Api.Theme> themes = creatorThemes.get(id);
            if (c != null) since.setText(Tr.t(sinceText(c.created)));
            since.setVisibility(since.getText().length() == 0 ? View.GONE : View.VISIBLE);
            if (themes != null) {
                int adds = 0;
                boolean totm = false;
                for (Api.Theme t : themes) {
                    adds += t.adds;
                    totm |= !t.month.isEmpty();
                }
                ((TextView) themesStat.getChildAt(0)).setText(String.valueOf(themes.size()));
                ((TextView) addsStat.getChildAt(0)).setText(Tr.t(Ui.count(adds)));
                badges.removeAllViews();
                if (totm) badges.addView(badge("Theme of the Month", Ui.PURPLE, 0));
                if (adds >= 10_000) badges.addView(badge("10k adds", ui.accent, badges.getChildCount() > 0 ? 6 : 0));
                else if (adds >= 1_000) badges.addView(badge("1k adds", ui.accent, badges.getChildCount() > 0 ? 6 : 0));
                if (c != null && early(c.created)) badges.addView(badge("Early", Ui.GREEN, badges.getChildCount() > 0 ? 6 : 0));
                badges.setVisibility(badges.getChildCount() == 0 ? View.GONE : View.VISIBLE);
                grid.removeAllViews();
                if (themes.isEmpty()) grid.addView(ui.problem("No themes in Community yet.", null));
                else grid.addView(grid(themes, "creator:" + id));
            } else if (creatorThemesFailed.contains(id)) {
                grid.removeAllViews();
            }
            if (creators != null) {
                for (Api.Creator r : creators) {
                    if (r.id.equals(id)) ((TextView) rankStat.getChildAt(0)).setText("#" + r.rank);
                }
            }
        };
        badges.setVisibility(View.GONE);
        if (!creatorThemes.containsKey(id)) grid.addView(ui.loading("Loading themes"));
        // Answers fill the page built last for this creator, so a rebuild doesn't ask again.
        creatorFill.put(id, fill);
        Runnable refill = () -> {
            Runnable f = creatorFill.get(id);
            if (f != null) f.run();
        };
        if (!creatorInfo.containsKey(id) && asking.add("creator:" + id)) {
            Api.creator(id, (c, e) -> {
                asking.remove("creator:" + id);
                if (c != null) creatorInfo.put(id, c);
                refill.run();
            });
        }
        if (!creatorThemes.containsKey(id) && asking.add("creatorThemes:" + id)) {
            creatorThemesFailed.remove(id);
            Api.creatorThemes(id, (themes, e) -> {
                asking.remove("creatorThemes:" + id);
                if (themes != null) creatorThemes.put(id, themes);
                else creatorThemesFailed.add(id);
                refill.run();
            });
        }
        if (creators == null && asking.add("creators")) {
            Api.creators((items, e) -> {
                asking.remove("creators");
                if (items != null) creators = items;
                refill.run();
            });
        }
        fill.run();
        return ui.page(handle, list, host::back);
    }

    private View badge(String label, int color, int leftDp) {
        TextView p = ui.pill(label, color);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMarginStart(ui.dp(leftDp));
        p.setLayoutParams(lp);
        return p;
    }

    private static Date parse(String created) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT);
            f.setTimeZone(TimeZone.getTimeZone("UTC"));
            return f.parse(created.length() >= 19 ? created.substring(0, 19) : created);
        } catch (Exception e) {
            return null;
        }
    }

    private static String sinceText(String created) {
        Date d = parse(created);
        if (d == null) return "";
        return Tr.f("Making glass since %s", new SimpleDateFormat("LLLL yyyy", Tr.locale()).format(d));
    }

    /** Joined in Community's first three months. */
    private static boolean early(String created) {
        Date d = parse(created);
        Date end = parse("2027-03-01 00:00:00");
        return d != null && end != null && d.before(end);
    }

    // endregion

    // region Profile (board 30, once You)

    private View you() {
        LinearLayout list = ui.list();
        Api.Account me = Api.account();
        list.addView(ui.title("Profile", null));
        if (me == null) {
            LinearLayout card = ui.card();
            card.setGravity(Gravity.CENTER_HORIZONTAL);
            card.setPadding(ui.dp(20), ui.dp(24), ui.dp(20), ui.dp(20));
            card.addView(ui.avatar(4, 56));
            TextView t = ui.text("Sign in to rate and share", 20, ui.text1, true);
            t.setGravity(Gravity.CENTER);
            t.setPadding(0, ui.dp(14), 0, 0);
            card.addView(t);
            TextView s = ui.text(CommunityApp.named("With Google or GitHub. You pick your name and picture here, and your Instagram "
                    + "account is never used.", "With Google or GitHub. You pick your name and picture here, and your account "
                    + "in the %s app is never used."), 14, ui.text2, false);
            s.setGravity(Gravity.CENTER);
            s.setPadding(0, ui.dp(6), 0, ui.dp(18));
            card.addView(s);
            card.addView(ui.button("Sign in", Ui.PRIMARY, () -> sheets.signIn(null, this::replaceYou)),
                    ui.buttonLp(0));
            list.addView(card, topMargin(14));
            list.addView(ui.footer("Browsing, trying and adding themes works without an account."));
            addPrivacy(list, false);
            return ui.page("Profile", list, host::back);
        }

        LinearLayout profile = ui.card();
        LinearLayout row = ui.row(76);
        row.setPadding(ui.dp(16), ui.dp(12), ui.dp(16), ui.dp(12));
        row.addView(ui.avatar(me.avatar, 48));
        LinearLayout labels = new LinearLayout(ui.activity);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setPaddingRelative(ui.dp(14), 0, ui.dp(8), 0);
        labels.addView(ui.line(me.handle, 17, ui.text1, true));
        TextView with = ui.line(Tr.f("Signed in with %s", "github".equals(me.provider) ? "GitHub" : "Google"), 13,
                ui.text2, false);
        with.setPadding(0, ui.dp(3), 0, 0);
        labels.addView(with);
        row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Runnable edit = () -> sheets.profile(false, this::replaceYou);
        row.addView(ui.smallButton("Edit", false, edit),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ui.dp(36)));
        row.setOnClickListener(v -> edit.run());
        profile.addView(row);
        list.addView(profile, topMargin(14));

        list.addView(ui.heading("Your themes", null, null));
        LinearLayout themes = ui.card();
        list.addView(themes);
        fillMine(themes);
        list.addView(ui.footer("You'll see here when a theme goes live, or why it didn't. "
                + "Hold one to take it out of Community, or tap one that isn't live."));

        list.addView(ui.heading("Account", null, null));
        LinearLayout account = ui.card();
        LinearLayout out = ui.iconRow(Ui.OUT, ui.text1, "Sign out", ui.text1, null, null);
        out.setOnClickListener(v -> {
            Api.signOut();
            mine = null;
            sheets.toast("Signed out");
            replaceYou();
        });
        account.addView(out);
        list.addView(account);
        addPrivacy(list, true);
        return ui.page("Profile", list, host::back);
    }

    /**
     * Profile's Privacy section (the policy and when it was agreed to, the server's code, what this
     * phone sends and why) and its Danger zone: stop using Community and bug reports, and delete
     * the account if signed in. Each asks first.
     */
    private void addPrivacy(LinearLayout list, boolean signedIn) {
        list.addView(ui.heading("Privacy", null, null));
        LinearLayout privacy = ui.card();
        LinearLayout end = new LinearLayout(ui.activity);
        end.setGravity(Gravity.CENTER_VERTICAL);
        end.addView(ui.pill("Agreed", Ui.GREEN));
        View chevron = ui.chevron();
        LinearLayout.LayoutParams chevronLp = new LinearLayout.LayoutParams(ui.dp(16), ui.dp(16));
        chevronLp.setMarginStart(ui.dp(8));
        end.addView(chevron, chevronLp);
        String since = Sheets.since();
        LinearLayout policy = ui.iconRow(Ui.SHIELD, ui.text1, "Privacy policy", ui.text1,
                since.isEmpty() ? "Opens here, in a sheet." : Tr.f("Agreed on %s.", since), end);
        policy.setOnClickListener(v -> sheets.policy(null));
        privacy.addView(policy);
        privacy.addView(ui.hairline(Ui.indent(true)));
        LinearLayout code = ui.iconRow("code", ui.text1, "Server code", ui.text1,
                "Open source, on GitHub. See exactly what Community keeps.", ui.iconView("external", ui.text3, 18));
        code.setOnClickListener(v -> sheets.openUrl(Privacy.REPO));
        privacy.addView(code);
        privacy.addView(ui.hairline(Ui.indent(true)));
        String sends = Tr.t("A random id made for this install, when you add or report a theme, so each install counts "
                + "once, and with a bug report, so this phone can list yours.");
        privacy.addView(ui.infoRow("hash", ui.text1, "What this phone sends", ui.text1, sends + " " + Tr.t(signedIn
                ? "Your sign-in, when you share or rate, so your themes show your handle and each account "
                + "rates a theme once. A bug report, only when you send one, with what Review showed you."
                : "A bug report, only when you send one, with what Review showed you. Patch pages and "
                + "Report a bug also ask how many issues are open, and Your reports asks for news every 20 "
                + "seconds while it's open."), null));
        list.addView(privacy);

        LinearLayout dangerHeading = (LinearLayout) ui.heading("Danger zone", null, null);
        ((TextView) dangerHeading.getChildAt(0)).setTextColor(Ui.RED);
        list.addView(dangerHeading);
        LinearLayout zone = ui.card();
        zone.addView(ui.infoRow("stop", Ui.RED, "Stop using Community", Ui.RED, signedIn
                ? "Turns off Community and bug reports: signs you out and takes back your agreement. Nothing more "
                + "is sent until you agree again. Your account stays until you delete it."
                : "Turns off Community and bug reports: takes back your agreement. Nothing more is sent until you "
                + "agree again; themes you added stay.",
                () -> sheets.stopUsing(this::leave)));
        if (signedIn) {
            zone.addView(ui.hairline(Ui.indent(true)));
            zone.addView(ui.infoRow(Ui.TRASH, Ui.RED, "Delete my account and themes", Ui.RED,
                    "Your account, the themes you shared, your ratings and your bug reports, all at once. Asks "
                    + "first. They leave the backups within 14 days.", () -> sheets.deleteAccount(() -> {
                        mine = null;
                        replaceYou();
                    })));
        }
        list.addView(zone);
    }

    /** Out of Community, back to the menu, once it's stopped: Profile, then the gallery. */
    private void leave() {
        mine = null;
        reports.reset();
        lists.clear();
        featured = null;
        featuredLoaded = false;
        host.back();
        ui.activity.getWindow().getDecorView().postDelayed(host::back, 380);
    }

    private void replaceYou() {
        host.refresh();
    }

    private void fillMine(LinearLayout card) {
        card.removeAllViews();
        // Share one of your builds, first.
        if (Boolean.TRUE.equals(Api.themesTaken())) {
            LinearLayout share = ui.iconRow(Ui.PLUS, ui.ink, "Share one of your builds", ui.ink, null, null);
            share.setOnClickListener(v -> sheets.pickBuild());
            card.addView(share);
        }
        if (mine == null) {
            card.addView(ui.loading("Loading your themes"));
            Api.myThemes((items, error) -> {
                if (error != null) {
                    card.removeViewAt(card.getChildCount() - 1);
                    card.addView(ui.problem(error, () -> fillMine(card)));
                    return;
                }
                mine = items;
                fillMine(card);
            });
            return;
        }
        if (mine.isEmpty() && card.getChildCount() == 0) card.addView(ui.problem("No themes in Community yet.", null));
        for (Api.Theme t : mine) {
            if (card.getChildCount() > 0) card.addView(ui.hairline(20 + 72 + 12));
            LinearLayout row = ui.row(68);
            View stage = t.code.isEmpty() ? null : stillView("row", t.code, 10);
            if (stage == null) {
                // Made in an app whose bar this one can't show: its place stays, so the names line up.
                stage = new View(ui.activity);
                stage.setBackground(ui.round(ui.field, ui.dp(10)));
            }
            row.addView(stage, new LinearLayout.LayoutParams(ui.dp(72), ui.dp(44)));
            LinearLayout labels = new LinearLayout(ui.activity);
            labels.setOrientation(LinearLayout.VERTICAL);
            labels.setPaddingRelative(ui.dp(12), 0, ui.dp(8), 0);
            labels.addView(ui.line(t.name, 16, ui.text1, true));
            String sub;
            TextView pill;
            if ("approved".equals(t.status)) {
                sub = Ui.count(t.adds) + (t.adds == 1 ? " add" : " adds")
                        + (t.ratingCount > 0 ? ", ★ " + Ui.rating(t.rating()) : "");
                pill = ui.pill("Live", Ui.GREEN);
                row.setOnClickListener(v -> openTheme(t));
            } else if ("rejected".equals(t.status)) {
                sub = t.note.isEmpty() ? "Not accepted" : t.note;
                pill = ui.pill("Not accepted", Ui.RED);
            } else {
                sub = "Sent " + ago(t.created);
                pill = ui.pill("In review", Ui.ORANGE);
            }
            TextView subView = ui.text(t.foreign() ? Tr.t(sub) + ", " + madeIn(t) : sub, 13, ui.text2, false);
            subView.setMaxLines(2);
            subView.setEllipsize(TextUtils.TruncateAt.END);
            subView.setPadding(0, ui.dp(3), 0, 0);
            labels.addView(subView);
            row.addView(labels, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(pill);
            row.setOnLongClickListener(v -> {
                takeOut(t);
                return true;
            });
            if (!"approved".equals(t.status)) row.setOnClickListener(v -> takeOut(t));
            card.addView(row);
        }
    }

    private void takeOut(Api.Theme t) {
        sheets.confirm(Tr.f("Take “%s” out of Community?", t.name),
                "It's deleted from Community with its adds and ratings. Your saved build stays.", "Take it out",
                () -> Api.deleteTheme(t.id, (ok, error) -> {
                    if (error != null) {
                        sheets.toast(error);
                        return;
                    }
                    mine = null;
                    lists.clear();
                    replaceYou();
                }));
    }

    private static String ago(String created) {
        Date d = parse(created);
        if (d == null) return "";
        long days = (System.currentTimeMillis() - d.getTime()) / 86_400_000L;
        if (days <= 0) return Tr.t("today");
        if (days == 1) return Tr.t("yesterday");
        return Tr.f("%s days ago", days);
    }

    // endregion

    private LinearLayout.LayoutParams topMargin(int dp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = ui.dp(dp);
        return lp;
    }

    private LinearLayout.LayoutParams sized(int width, int heightDp, int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(width, ui.dp(heightDp));
        lp.topMargin = ui.dp(topDp);
        return lp;
    }

    private LinearLayout.LayoutParams topMarginButton(int dp) {
        LinearLayout.LayoutParams lp = ui.buttonLp(0);
        lp.topMargin = ui.dp(dp);
        return lp;
    }

    private void hideKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) ui.activity.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    /** Whether a garage offers {@link #shareBuild} for {@code code}: only the glass bar's looks are themes. */
    public static boolean sharesBuilds(String code) {
        CommunityApp app = CommunityApp.get();
        return CommunityPatch.isIncluded() && app != null && app.themes() && ThemeCodes.app(code) != null
                && !Boolean.FALSE.equals(Api.themesTaken());
    }

    /** "Share to Community" on a saved build in the garage. */
    public static void shareBuild(android.app.Activity activity, String name, String code) {
        if (CommunityPatch.isIncluded()) sheets(activity).share(name, code);
    }

    /** Sheets on their own, outside the menu: sharing a build from the garage. */
    static Sheets sheets(android.app.Activity activity) {
        return new Sheets(new Ui(activity), null);
    }
}
