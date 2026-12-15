package app.morphe.extension.syncforreddit.ultra;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;

import androidx.annotation.Nullable;
import androidx.fragment.app.FragmentManager;

import com.laurencedawson.reddit_sync.ui.activities.PreferencesActivity;
import com.laurencedawson.reddit_sync.ui.views.core.MaterialRow;
import com.laurencedawson.reddit_sync.ui.views.monet.MonetSearchBoxView;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Map;
import java.util.TreeSet;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceType;
import app.morphe.extension.shared.ResourceUtils;

/**
 * A page of the settings listing the users the reader has painted or tagged, drawn exactly as
 * Sync's own list sheet is drawn.
 *
 * <p><b>Built from the sheet's own parts.</b> The page inflates the very layout the sheet is
 * made of — the rounded search field with its more button, and the add button beside it — and
 * each user is the sheet's own row layout, filled in the way the sheet fills it: the avatar,
 * the name (in its paint's pill, for a paint), the colour or the tag underneath, and the row's
 * own more button. Every action goes to what the sheet calls: Sync's colour picker, Sync's tag
 * editor, Sync's clear-all confirmation, and Sync's own pop-up menus. So nothing about how a
 * paint or tag is kept is this page's to get wrong.
 *
 * <p>The list is a plain column rather than the sheet's recycler, whose adapter belongs to the
 * sheet. A reader's paints and tags are a few dozen names, not thousands.
 *
 * <p>Two subclasses, one per list, because a fragment is rebuilt from its class name.
 *
 * @noinspection unused
 */
public abstract class UsersPage extends pa.d {
    /** The page of painted users. Numbers in use are listed in `SyncUpScreen`. */
    public static final int PAINTED = 8400;

    /** The page of tagged users. */
    public static final int TAGGED = 8401;

    /** An empty screen of preferences, which the page draws over. */
    private static final String THE_XML = "cat_sync_up_users";

    /** Sync's sheet layout, and the parts of it this page finds by name. */
    private static final String SHEET_LAYOUT = "abstract_search_selection_dialog_bottom_sheet";

    private static final String SHEET_LIST = "abstract_search_selection_dialog_bottom_sheet_items";

    private static final String SHEET_ADD = "abstract_search_selection_dialog_bottom_sheet_add";

    private static final String SEARCH_WRAPPER = "search_wrapper";

    private static final String ROW_LAYOUT = "abstract_selection_dialog_bottom_sheet_item";

    private static final String ROW = "abstract_alert_dialog_bottom_sheet_item_row";

    private static final String ROW_INDICATOR = "abstract_alert_dialog_bottom_sheet_item_indicator";

    /** Which of Sync's pop-up gravities the sheet opens its menus with. */
    private static final int SHEETS_GRAVITY = 5;

    /** The words of each menu, which are the sheet's own. */
    private static final String EDIT = "Edit";

    private static final String REMOVE = "Remove";

    private static final String PROFILE = "Profile";

    private static final String CLEAR_ALL = "Clear all";

    @Nullable
    private LinearLayout column;

    private String searchingFor = "";

    /** Held, because a settings file only holds its listeners weakly. */
    @Nullable
    private SharedPreferences.OnSharedPreferenceChangeListener watching;

    @Nullable
    private SharedPreferences watched;

    /** @return Whether this is the list of paints rather than of tags. */
    abstract boolean paints();

    @Override
    public void C3(Bundle state, String rootKey) {
        t3(ResourceUtils.getIdentifier(ResourceType.XML, THE_XML));
        super.C3(state, rootKey);
    }

    @Override
    public void o2(View view, Bundle state) {
        super.o2(view, state);
        // A frame later, not now: when the theme is switched with the page open, Sync rebuilds
        // the screen and only then settles which theme it is in, so a page built at once took
        // the old theme's colours for its title and its add button.
        view.post(() -> {
            try {
                build(view);
            } catch (Throwable ex) {
                Logger.printInfo(() -> "users: could not build the page: " + ex);
            }
        });
    }

    private void build(View root) {
        if (!(root instanceof ViewGroup)) {
            return;
        }
        ViewGroup page = (ViewGroup) root;
        Context context = page.getContext();

        // The preference list stays where it is, empty, and the sheet is drawn over it.
        for (int at = 0; at < page.getChildCount(); at++) {
            page.getChildAt(at).setVisibility(View.GONE);
        }

        View sheet = LayoutInflater.from(context)
                .inflate(id(ResourceType.LAYOUT, SHEET_LAYOUT), page, false);
        page.addView(sheet, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        View list = sheet.findViewById(id(ResourceType.ID, SHEET_LIST));
        View header = sheet.findViewById(id(ResourceType.ID, SEARCH_WRAPPER));
        if (list != null) {
            list.setVisibility(View.GONE);
        }

        // The column takes the list's place, under the search field.
        ScrollView scroll = new ScrollView(context);
        scroll.setClipToPadding(false);
        LinearLayout column = new LinearLayout(context);
        column.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(column, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        RelativeLayout.LayoutParams under = new RelativeLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        if (header != null) {
            under.addRule(RelativeLayout.BELOW, header.getId());
        }
        if (sheet instanceof RelativeLayout) {
            ((RelativeLayout) sheet).addView(scroll, under);
        }
        this.column = column;

        MonetSearchBoxView search = findSearchBox(sheet);
        if (search != null) {
            search.l(paints() ? "Search user paints" : "Search user tags");
            search.j(this::offerTheMenu);
            search.b(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                }

                @Override
                public void afterTextChanged(Editable typed) {
                    searchingFor = typed == null ? "" : typed.toString();
                    fill();
                }
            });
        }

        View add = sheet.findViewById(id(ResourceType.ID, SHEET_ADD));
        if (add instanceof ImageView) {
            add.setOnClickListener(tapped -> add());
        }

        fill();
        watch();
    }

    /** What a list holds, by name, in the order the sheet lists it. */
    private Map<String, ?> held() {
        try {
            Map<String, ?> held = paints() ? d8.z.p().n() : d8.m.o().t();
            return held == null ? Collections.emptyMap() : held;
        } catch (Throwable ex) {
            Logger.printInfo(() -> "users: could not read the list: " + ex);
            return Collections.emptyMap();
        }
    }

    /** Draws every user that matches what is typed, as the sheet does. */
    private void fill() {
        LinearLayout column = this.column;
        if (column == null) {
            return;
        }
        column.removeAllViews();
        Map<String, ?> held = held();
        LayoutInflater inflater = LayoutInflater.from(column.getContext());
        String wanted = searchingFor.toLowerCase();
        for (String name : new TreeSet<>(held.keySet())) {
            if (!wanted.isEmpty() && !name.toLowerCase().contains(wanted)) {
                continue;
            }
            Object value = held.get(name);
            View item = inflater.inflate(id(ResourceType.LAYOUT, ROW_LAYOUT), column, false);
            dress(item, name, value);
            column.addView(item);
        }
    }

    /**
     * Fills one row exactly as the sheet's holder does: the title coloured for the theme, the
     * name in its paint's pill or as it is, the colour or the tag underneath, the avatar, and the
     * row's own more button, with the indicator beside it hidden.
     */
    private void dress(View item, String name, Object value) {
        MaterialRow row = item.findViewById(id(ResourceType.ID, ROW));
        View indicator = item.findViewById(id(ResourceType.ID, ROW_INDICATOR));
        if (row == null) {
            return;
        }
        row.p(t7.s.e());
        if (paints() && value instanceof Integer) {
            // In the holder's own order and with its own flag: exclusive, so the space after
            // the name stays outside the pill.
            int colour = (Integer) value;
            row.k(name);
            row.h(wc.d.a(colour));
            SpannableStringBuilder title = new SpannableStringBuilder();
            title.append(name);
            title.setSpan(new mb.f(colour), 0, title.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            title.append(" ");
            row.k(title);
        } else {
            row.k(name);
            if (value != null) {
                row.h(value.toString());
            }
        }
        row.m();
        row.l(name);
        row.n();
        if (indicator != null) {
            indicator.setVisibility(View.GONE);
        }
        row.setOnClickListener(tapped -> edit(name, value));
        View more = moreButtonOf(row);
        if (more != null) {
            more.setOnClickListener(tapped -> offerRowMenu(tapped, name, value));
        }
    }

    /** What tapping a row does in the sheet: the colour picker, or the tag editor. */
    private void edit(String name, Object value) {
        Activity where = activityOf(column);
        if (where == null) {
            return;
        }
        if (paints()) {
            d8.z.p().F(where, name);
        } else {
            showTagEditor(where, name, value == null ? null : value.toString());
        }
    }

    private void add() {
        Activity where = activityOf(column);
        FragmentManager manager = managerOf(where);
        if (manager == null) {
            return;
        }
        if (paints()) {
            Class<?> sheet = PaintsAndTags.paintAdder();
            if (sheet != null) {
                s9.g.f(sheet, manager);
            }
        } else {
            showTagEditor(where, null, null);
        }
    }

    private void showTagEditor(Activity where, @Nullable String name, @Nullable String tag) {
        FragmentManager manager = managerOf(where);
        Class<?> editor = PaintsAndTags.tagEditor();
        if (manager == null || editor == null) {
            return;
        }
        // What the editor's own factory writes, so that it opens on this user and tag.
        Bundle about = new Bundle();
        about.putString("username", name);
        about.putString("tag", tag);
        s9.g.e(editor, manager, about);
    }

    private void remove(String name) {
        try {
            String account = com.laurencedawson.reddit_sync.singleton.a.d().h();
            if (paints()) {
                d8.z.p().B(account, name);
            } else {
                d8.m.o().G(account, name);
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "users: could not remove " + name + ": " + ex);
        }
    }

    /** The row's menu, which is the sheet's: Edit, Remove, and Profile. */
    private void offerRowMenu(View anchor, String name, Object value) {
        m.e menu = gb.j.c(anchor, SHEETS_GRAVITY);
        Menu items = menu.a();
        MenuItem edit = items.add(EDIT);
        MenuItem remove = items.add(REMOVE);
        MenuItem profile = items.add(PROFILE);
        menu.d(chosen -> {
            if (chosen == edit) {
                edit(name, value);
            } else if (chosen == remove) {
                remove(name);
            } else if (chosen == profile) {
                Activity where = activityOf(column);
                if (where != null) {
                    y7.b.b(where, "/u/" + name);
                }
            }
            return true;
        });
        menu.e();
    }

    /**
     * The search field's menu, which in the sheet also offers what only spoke to Sync's servers.
     * Here it is only *Clear all*, through Sync's own confirmation.
     */
    private void offerTheMenu(View anchor) {
        m.e menu = gb.j.c(anchor, SHEETS_GRAVITY);
        MenuItem clear = menu.a().add(CLEAR_ALL);
        menu.d(chosen -> {
            if (chosen == clear) {
                FragmentManager manager = managerOf(activityOf(column));
                Class<?> confirm = paints()
                        ? PaintsAndTags.paintsClearer() : PaintsAndTags.tagsClearer();
                if (manager != null && confirm != null) {
                    s9.g.f(confirm, manager);
                }
            }
            return true;
        });
        menu.e();
    }

    /**
     * Draws the list again whenever the account's settings change, which is where Sync writes a
     * paint or a tag. Sync rebuilds its list from the file before the change is announced.
     */
    private void watch() {
        try {
            SharedPreferences settings = t7.z.g("UsersPage");
            SharedPreferences.OnSharedPreferenceChangeListener told =
                    (changed, key) -> {
                        LinearLayout column = this.column;
                        if (column != null) {
                            column.post(this::fill);
                        }
                    };
            settings.registerOnSharedPreferenceChangeListener(told);
            watched = settings;
            watching = told;
            // Let go when the page's view goes, rather than through a lifecycle method whose
            // name the minifier chose.
            LinearLayout column = this.column;
            if (column != null) {
                column.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                    @Override
                    public void onViewAttachedToWindow(View view) {
                    }

                    @Override
                    public void onViewDetachedFromWindow(View view) {
                        settings.unregisterOnSharedPreferenceChangeListener(told);
                        watched = null;
                        watching = null;
                    }
                });
            }
        } catch (Throwable ex) {
            Logger.printInfo(() -> "users: could not watch for changes: " + ex);
        }
    }

    @Nullable
    private static MonetSearchBoxView findSearchBox(View view) {
        if (view instanceof MonetSearchBoxView) {
            return (MonetSearchBoxView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int at = 0; at < group.getChildCount(); at++) {
                MonetSearchBoxView found = findSearchBox(group.getChildAt(at));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    /** The row's own more button, bound by ButterKnife and so still named. */
    @Nullable
    private static View moreButtonOf(MaterialRow row) {
        try {
            Field field = MaterialRow.class.getDeclaredField("mMoreButton");
            field.setAccessible(true);
            Object button = field.get(row);
            return button instanceof View ? (View) button : null;
        } catch (Throwable ex) {
            return null;
        }
    }

    private static int id(ResourceType type, String name) {
        return ResourceUtils.getIdentifier(type, name);
    }

    @Nullable
    private static Activity activityOf(@Nullable View view) {
        if (view == null) {
            return null;
        }
        Context context = view.getContext();
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) {
                return (Activity) context;
            }
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    @Nullable
    static FragmentManager managerOf(@Nullable Activity where) {
        if (where == null) {
            return null;
        }
        for (java.lang.reflect.Method each : where.getClass().getMethods()) {
            if (each.getParameterTypes().length == 0
                    && FragmentManager.class.isAssignableFrom(each.getReturnType())) {
                try {
                    FragmentManager found = (FragmentManager) each.invoke(where);
                    if (found != null) {
                        return found;
                    }
                } catch (Throwable ignored) {
                    // Not that one. Try the next.
                }
            }
        }
        return null;
    }

    /** Opens one of the two pages the way a row leading to a screen does. */
    static boolean open(@Nullable Activity where, int page) {
        if (!(where instanceof PreferencesActivity)) {
            return false;
        }
        ((PreferencesActivity) where).L0(page);
        return true;
    }

    /** The name at the top of the page, where the id is one of these, and null otherwise. */
    public static String titleFor(int id) {
        if (id == PAINTED) return "Painted users";
        if (id == TAGGED) return "Tagged users";
        return null;
    }

    /** The page, where the id is one of these, and null for every other. */
    public static pa.d screenFor(int id) {
        try {
            UsersPage page;
            if (id == PAINTED) {
                page = new Painted();
            } else if (id == TAGGED) {
                page = new Tagged();
            } else {
                return null;
            }
            page.a3(new Bundle());
            return page;
        } catch (Exception ex) {
            Logger.printInfo(() -> "users: could not open the page: " + ex);
            return null;
        }
    }

    /** The painted users. */
    public static final class Painted extends UsersPage {
        @Override
        boolean paints() {
            return true;
        }
    }

    /** The tagged users. */
    public static final class Tagged extends UsersPage {
        @Override
        boolean paints() {
            return false;
        }
    }
}
