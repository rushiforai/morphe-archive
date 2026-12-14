package net.holcroft.reader;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.LayerDrawable;
import android.view.Gravity;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import kotlin.jvm.functions.Function1;
import static net.holcroft.reader.Reader.*;

/** Home and Popular use session choices. Communities use Reddit's own sort state. */
final class HomeSort extends HorizontalScrollView {
    static final int HEIGHT = 42;
    static final int TOOLBAR_HEIGHT = 56;
    private static final String SORT = "com.reddit.listing.model.sort.";
    private static final String EVENTS = "com.reddit.feeds.ui.events.";
    private static final String[] TABS = {"HOT", "NEW", "TOP", "SAVED", "BEST", "RISING", "CONTROVERSIAL"};
    private static final String[] TIMES = {"THIS HOUR", "TODAY", "THIS WEEK", "THIS MONTH", "THIS YEAR", "ALL TIME"};
    private static final String[] RANGES = {"HOUR", "DAY", "WEEK", "MONTH", "YEAR", "ALL"};
    private static final class Choice {
        volatile Object sort;
        String active = "BEST";
        int period = -1;
        void clear() {
            sort = null;
            active = "BEST";
            period = -1;
        }
    }
    private static final Choice HOME = new Choice(), POPULAR = new Choice();
    private final Choice choice;
    private final boolean community;
    private final Function1<Object,Object> send;
    private final boolean dark;
    private final LinearLayout tabs;

    static void reset() {
        HOME.clear();
        POPULAR.clear();
    }

    static Object selected(Object original) {
        Object value = HOME.sort;
        return value != null && feedEnabled() ? value : original;
    }

    static Object popular(Object original, boolean range) {
        Object value = POPULAR.sort;
        if (value == null || !feedEnabled()) return original;
        try {
            Object key = field(value, range ? "b" : "a");
            if (key != null) return constant(original.getClass().getName(), ((Enum<?>)key).name());
        } catch (Exception e) { report("Popular sort fallback"); }
        return original;
    }

    // Surface propagates its minimum height. Wrap the strip at the top before
    // applying the Home pager's own status and toolbar inset.
    static Object modifier(float top) throws ReflectiveOperationException {
        Object wrap = Class.forName("pkf0").getMethod("y", Class.forName("jax"),
                Class.forName("n12"), boolean.class)
                .invoke(null, constant("fax","a"), constant("jq40","B"), false);
        return padding(wrap, top);
    }

    static Object padding(Object modifier, float top) throws ReflectiveOperationException {
        return Class.forName("kwn").getMethod("Y", Class.forName("jax"), float.class,
                float.class, float.class, float.class).invoke(null, modifier, 0f, top, 0f, 0f);
    }

    HomeSort(Context context, Row row, boolean dark) {
        super(context);
        this.dark = dark;
        send = row.sortEvents;
        community = row.feedKind == 1;
        choice = community ? new Choice() : row.feedKind == 2 ? POPULAR : HOME;
        if (community) {
            choice.active = "";
            try {
                Object state = row.feedState;
                if (state != null && state.getClass().getName().equals("d6j")) {
                    Object current = field(state, "i");
                    if (current != null) {
                        choice.active = ((Enum<?>)field(current, "a")).name();
                        Object range = field(current, "b");
                        if (range != null && (choice.active.equals("TOP") || choice.active.equals("CONTROVERSIAL")))
                            choice.period = java.util.Arrays.asList(RANGES).indexOf(((Enum<?>)range).name());
                    }
                }
            } catch (Exception e) { report("Community sort fallback"); }
        }
        setHorizontalScrollBarEnabled(false);
        setFillViewport(true);
        setBackgroundColor(dark ? 0xff303030 : 0xffcde3f9);
        tabs = new LinearLayout(context);
        addView(tabs, new LayoutParams(-2, -1));
        for (String name : TABS) {
            if (community && name.equals("BEST")) continue;
            TextView tab = new TextView(context);
            tab.setTag(name);
            tab.setGravity(Gravity.CENTER);
            tab.setTextSize(14);
            tab.setSingleLine();
            tab.setMinWidth(dp(68));
            tab.setPadding(dp(14), 0, dp(14), 0);
            tab.setOnClickListener(v -> choose(name));
            tabs.addView(tab, new LinearLayout.LayoutParams(-2, -1));
        }
        update();
        post(() -> {
            TextView tab = tabs.findViewWithTag(choice.active);
            if (tab != null && tab.getRight() > getWidth()) scrollTo(tab.getRight() - getWidth(), 0);
        });
    }

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        redrawLabels();
    }

    // Compose can first draw the AndroidView while its parent is clipped
    // during a Back transition. Refresh the text display lists once visible.
    void redrawLabels() {
        postOnAnimation(() -> {
            for (int i = 0; i < tabs.getChildCount(); i++) tabs.getChildAt(i).invalidate();
        });
    }

    private void update() {
        for (int i=0; i<tabs.getChildCount(); i++) {
            TextView tab = (TextView)tabs.getChildAt(i);
            String name = (String)tab.getTag();
            boolean selected = choice.active.equals(name);
            boolean timed = name.equals("TOP") || name.equals("CONTROVERSIAL");
            String label = name;
            if (selected && choice.period >= 0) label += " · " + TIMES[choice.period];
            tab.setText(label + (timed ? " ▾" : ""));
            tab.setSelected(selected);
            tab.setTypeface(Typeface.DEFAULT, selected ? Typeface.BOLD : Typeface.NORMAL);
            tab.setTextColor(dark ? (selected ? 0xffffffff : 0xffcccccc)
                    : (selected ? 0xff10273d : 0xff36516c));
            ColorDrawable line = new ColorDrawable(selected ? (dark ? 0xff90caf9 : 0xff20669e) : 0);
            LayerDrawable background = new LayerDrawable(new ColorDrawable[]{line});
            background.setLayerGravity(0, Gravity.BOTTOM | Gravity.FILL_HORIZONTAL);
            background.setLayerHeight(0, dp(3));
            tab.setBackground(background);
        }
    }

    private void choose(String name) {
        if (name.equals("SAVED")) {
            try {
                Object screen = event("com.reddit.profile.ui.screens.SavedPagerScreen");
                Class.forName("pzo0").getMethod("g0", Context.class,
                        Class.forName("com.reddit.screen.BaseScreen"), Class.forName("hhy"))
                        .invoke(null, getContext(), screen, null);
            } catch (Exception e) { failed(e); }
        } else if (name.equals("TOP") || name.equals("CONTROVERSIAL")) {
            new AlertDialog.Builder(getContext()).setTitle(name)
                    .setSingleChoiceItems(TIMES, name.equals(choice.active) ? choice.period : -1, (dialog, which) -> {
                        dialog.dismiss();
                        apply(name, which);
                    }).setNegativeButton(android.R.string.cancel, null).show();
        } else apply(name, -1);
    }

    // Guest Home can return no subscriptions for a ranked sort. Offer an
    // explicit change of feed, keeping Home and its Back destination intact.
    TextView emptyHomeAction(Object state) {
        if (choice != HOME || choice.sort == null || state == null ||
                !state.getClass().getName().equals("a6j")) return null;
        try {
            if (flag(state, "a")) return null;
        } catch (Exception e) { return null; }
        TextView link = new TextView(getContext());
        link.setGravity(Gravity.CENTER);
        link.setTextSize(14);
        link.setTextColor(dark ? 0xff90caf9 : 0xff20669e);
        link.setText("Home is empty · Try this sort on Popular");
        link.setOnClickListener(v -> {
            try {
                Intent open = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.reddit.com/r/popular/"))
                        .setPackage(getContext().getPackageName());
                getContext().startActivity(open);
                POPULAR.active = choice.active;
                POPULAR.period = choice.period;
                POPULAR.sort = choice.sort;
            } catch (Exception e) { failed(e); }
        });
        return link;
    }

    private void apply(String name, int when) {
        Object previous = choice.sort;
        try {
            Object next = name.equals("BEST") ? null : event("vvf0", constant(SORT+"SortType", name),
                    when < 0 ? null : constant(SORT+"SortTimeFrame", RANGES[when]));
            if (community) {
                send.invoke(event(EVENTS+"sort.OnExternalSortChange", next));
            } else {
                Class<?> type = Class.forName(EVENTS+"FeedRefreshType");
                Class<?> mode = Class.forName(EVENTS+"FeedRefreshInteractionMode");
                Object refresh = Class.forName(EVENTS+"OnFeedRefresh").getConstructor(type, mode, int.class)
                        .newInstance(constant(type.getName(),"SORT_CHANGE"), constant(mode.getName(),"MANUAL"), 4);
                choice.sort = next;
                send.invoke(refresh);
            }
            choice.active = name;
            choice.period = when;
            update();
        } catch (Exception e) {
            choice.sort = previous;
            failed(e);
        }
    }

    private void failed(Exception e) {
        report("Home action failed " + e.getClass().getSimpleName());
        Toast.makeText(getContext(), "Reddit could not open this view", Toast.LENGTH_SHORT).show();
    }
}
