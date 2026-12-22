package twitchster.extension.twitch;

import android.app.Activity;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.PopupMenu;
import android.widget.TextView;

/**
 * The home screen of older Twitch (PurpleTV, Twitch 18.2) in landscape, as Twitchster makes the
 * current one: the Following tab's live channels in columns, no Stories row, and the top bar and
 * bottom bar replaced by a menu button at the top right.
 *
 * Its lists ask ContentListViewDelegate how many items fit in a row. For the live channel list
 * (live_channels_gridview) in landscape, where the answer is one, it becomes the chosen number
 * of columns, as many as fit at 280 dp each.
 */
public final class PurpleHome {
    private static final int MIN_COLUMN_DP = 280;
    private static final int MIN_CARD_DP = 170;
    private static final int HEADER_KEY = 0x7e715c10;
    private static final int SAVED_KEY = 0x7e715c09;
    private static final int BUTTON_KEY = 0x7e715c0b;

    private PurpleHome() {
    }

    static final java.util.concurrent.atomic.AtomicInteger binds = new java.util.concurrent.atomic.AtomicInteger();
    static final java.util.concurrent.atomic.AtomicInteger moreRequests = new java.util.concurrent.atomic.AtomicInteger();
    static volatile long lastBindAt;

    /**
     * Injection point: live previews are about to follow [list] as it scrolls. They keep their own
     * count of cards per row and nudge the list to line a card up; with Twitchster's columns
     * that count is wrong and the nudges fight the finger at the start of every drag. For the
     * live channel list they are left out (true), which also means no previews there.
     */
    public static boolean skipPreviews(View list) {
        try {
            if (!Tweaks.purpleHome || list == null) return false;
            return list.getId() != 0 && list.getId() == Tweaks.id(list.getContext(), "live_channels_gridview");
        } catch (Throwable t) {
            return false;
        }
    }

    /** Injection point: the Following page fills its list with new content (FollowedListPresenter.bindContent). */
    public static void bound() {
        binds.incrementAndGet();
        lastBindAt = android.os.SystemClock.uptimeMillis();
        DragWatch.filled();
    }

    /** Injection point: the Following page asks for more content (FollowedListPresenter.requestMoreContent). */
    public static void moreRequested() {
        moreRequests.incrementAndGet();
    }

    /** Injection point: the items per row a list worked out, and the list it is for. */
    static volatile String lastAnswer = "none";

    public static int itemsPerRow(int computed, View grid) {
        try {
            if (Tweaks.purpleHome && grid != null && grid.getId() == Tweaks.id(grid.getContext(), "live_channels_gridview")) {
                lastAnswer = computed + " for " + (grid.getId() != 0 ? grid.getResources().getResourceEntryName(grid.getId()) : "no id")
                        + " " + grid.getWidth() + "px";
            }
            if (!Tweaks.purpleHome || grid == null || computed < 1) return computed;
            if (grid.getResources().getConfiguration().orientation != Configuration.ORIENTATION_LANDSCAPE) return computed;
            if (grid.getId() == 0 || grid.getId() != Tweaks.id(grid.getContext(), "live_channels_gridview")) return computed;
            // Right after a rotation the list still has its portrait width: the screen's new width is used.
            int widthDp = grid.getResources().getConfiguration().screenWidthDp;
            // Rows (one per line) need 280 dp; cards, as PurpleTV's tablet layout makes them, 200 dp.
            int fit = Math.max(1, widthDp / (computed == 1 ? MIN_COLUMN_DP : MIN_CARD_DP));
            Diagnostics.liveSpans.incrementAndGet();
            int answer = Math.max(computed, Math.min(Settings.columns(), fit));
            lastAnswer += " -> " + answer;
            return answer;
        } catch (Throwable t) {
            return computed;
        }
    }

    /** After each layout. */
    static void pass(Activity activity, View decor) {
        boolean landscape = activity.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        stories(activity, decor, landscape && Settings.on(Settings.HIDE_HEADERS));
        pinnedStrip(activity, decor);
        calm(find(activity, decor, "live_channels_gridview"));
        roomyPool(find(activity, decor, "live_channels_gridview"));
        unpad(activity, decor);
        chrome(activity, decor, landscape && Settings.on(Settings.HIDE_NAV));
    }

    /** The Stories title and row of the Following tab take no room. */
    private static final int STORIES_KEY = 0x7e715c14;

    private static void stories(Activity activity, View decor, boolean hide) {
        int gridId = Tweaks.id(activity, "live_channels_gridview");
        View found = gridId != 0 ? decor.findViewById(gridId) : null;
        if (!(found instanceof ViewGroup)) return;
        ViewGroup grid = (ViewGroup) found;
        // The top title is checked before every frame of the list, not only after layouts
        // (which Twitchster spaces out while scrolling): scrolled back to the top, it is made
        // small before it is first drawn, so the cards under it do not jump.
        if (grid.getTag(STORIES_KEY) == null) {
            grid.setTag(STORIES_KEY, new int[1]);
            grid.getViewTreeObserver().addOnPreDrawListener(() -> {
                try {
                    if (!grid.isAttachedToWindow()) return true;
                    int[] skipped = (int[]) grid.getTag(STORIES_KEY);
                    boolean landscape = activity.getResources().getConfiguration().orientation
                            == Configuration.ORIENTATION_LANDSCAPE;
                    boolean changed = storyRows(activity, grid, landscape && Settings.on(Settings.HIDE_HEADERS));
                    // Skip at most two frames in a row, in case something keeps undoing it.
                    if (changed && skipped[0] < 2) {
                        skipped[0]++;
                        return false;
                    }
                    skipped[0] = 0;
                } catch (Throwable ignored) {
                }
                return true;
            });
        }
        storyRows(activity, grid, hide);
    }

    private static boolean storyRows(Activity activity, ViewGroup grid, boolean hide) {
        boolean changed = false;
        int header = Tweaks.id(activity, "header_container");
        int title = Tweaks.id(activity, "header_text");
        int row = Tweaks.id(activity, "horizontal_list");
        for (int i = 0; i < grid.getChildCount(); i++) {
            View child = grid.getChildAt(i);
            boolean stories = false;
            if (child.getId() == row && row != 0) {
                stories = true;
            } else if (child.getId() == header && header != 0) {
                View text = title != 0 ? child.findViewById(title) : null;
                stories = text instanceof TextView && "Stories".contentEquals(((TextView) text).getText());
            }
            // PurpleTV hides the Stories row itself; only the section titles are made compact.
            // Only the title at the top: titles further down (Continue Watching, offline channels)
            // arrive while scrolling, and resizing each as it arrived made the list jump.
            if (!stories && child.getId() == header && header != 0 && isTopTitle(child, title)) {
                changed |= compactHeader(child, title, hide);
            }
        }
        return changed;
    }

    /** Earlier versions padded the list away from the camera strip; that padding is taken off again. */
    private static final int UNPADDED_KEY = 0x7e715c0f;

    private static void unpad(Activity activity, View decor) {
        View grid = find(activity, decor, "live_channels_gridview");
        if (grid == null || grid.getTag(UNPADDED_KEY) != null) return;
        grid.setTag(UNPADDED_KEY, Boolean.TRUE);
        if (grid.getPaddingLeft() != 0 || grid.getPaddingRight() != 0) {
            grid.setPadding(0, grid.getPaddingTop(), 0, grid.getPaddingBottom());
        }
    }

    /**
     * Above chat sits a strip for pinned cheers (paid_pinned_chat_container), 30 px tall and gray
     * even when it has nothing to show. While its carousel is empty it takes no room.
     */
    private static void pinnedStrip(Activity activity, View decor) {
        View strip = find(activity, decor, "paid_pinned_chat_container");
        if (strip == null) return;
        boolean empty = true;
        for (String name : new String[]{"games_gridview", "pinned_cheer_carousel_recycler"}) {
            View list = find(activity, decor, name);
            if (list instanceof ViewGroup && ((ViewGroup) list).getChildCount() > 0) empty = false;
        }
        flatten(strip, empty);
    }

    /**
     * The section titles ("Your Live Channels") get smaller type and less space above and below,
     * so two rows of cards fit on the landscape screen; portrait gets them back as they were.
     */
    private static final int TOP_KEY = 0x7e715c15;

    /** The first section title the list showed (Your Live Channels), remembered by its text. */
    private static boolean isTopTitle(View container, int titleId) {
        View found = titleId != 0 ? container.findViewById(titleId) : null;
        if (!(found instanceof TextView)) return false;
        CharSequence text = ((TextView) found).getText();
        if (text == null || text.length() == 0) return false;
        if (topTitle == null && container.getTop() < container.getHeight() * 2) topTitle = text.toString();
        return text.toString().equals(topTitle);
    }

    private static volatile String topTitle;

    private static boolean compactHeader(View container, int titleId, boolean compact) {
        boolean changed = false;
        View found = titleId != 0 ? container.findViewById(titleId) : null;
        if (!(found instanceof TextView)) return false;
        TextView title = (TextView) found;
        float[] saved = (float[]) title.getTag(HEADER_KEY);
        if (saved == null) {
            saved = new float[]{title.getTextSize(), title.getPaddingTop(), title.getPaddingBottom(),
                    container.getPaddingTop(), container.getPaddingBottom()};
            title.setTag(HEADER_KEY, saved);
        }
        float size = compact ? saved[0] * 0.65f : saved[0];
        if (title.getTextSize() != size) {
            title.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, size);
            changed = true;
        }
        int titleTop = compact ? 0 : (int) saved[1], titleBottom = compact ? 0 : (int) saved[2];
        if (title.getPaddingTop() != titleTop || title.getPaddingBottom() != titleBottom) {
            title.setPadding(title.getPaddingLeft(), titleTop, title.getPaddingRight(), titleBottom);
            changed = true;
        }
        int top = compact ? 0 : (int) saved[3], bottom = compact ? 0 : (int) saved[4];
        if (container.getPaddingTop() != top || container.getPaddingBottom() != bottom) {
            container.setPadding(container.getPaddingLeft(), top, container.getPaddingRight(), bottom);
            changed = true;
        }
        ViewGroup.LayoutParams params = title.getLayoutParams();
        if (params instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams margins = (ViewGroup.MarginLayoutParams) params;
            Object kept = container.getTag(HEADER_KEY);
            if (kept == null) {
                kept = new int[]{margins.topMargin, margins.bottomMargin};
                container.setTag(HEADER_KEY, kept);
            }
            int[] original = (int[]) kept;
            int wantTop = compact ? 0 : original[0], wantBottom = compact ? 0 : original[1];
            if (margins.topMargin != wantTop || margins.bottomMargin != wantBottom) {
                margins.topMargin = wantTop;
                margins.bottomMargin = wantBottom;
                title.setLayoutParams(margins);
                changed = true;
            }
        }
        return changed;
    }

    private static final int CALM_KEY = 0x7e715c12;

    /**
     * The Following list marks its cards as changed while it scrolls, and the list's standard
     * animation for a changed card is a cross-fade, so cards blink as you scroll (the same as in
     * current Twitch). Without an item animator the cards are simply redrawn.
     */
    private static void calm(View list) {
        if (list == null) return;
        // Checked every pass, not once: PurpleTV gives the list its animator again when it sets
        // the list up anew (on returning to the tab, or rotating), and the blink comes back.
        try {
            java.lang.reflect.Method get = list.getClass().getMethod("getItemAnimator");
            if (get.invoke(list) == null) return;
            for (java.lang.reflect.Method method : list.getClass().getMethods()) {
                if (method.getName().equals("setItemAnimator") && method.getParameterTypes().length == 1) {
                    method.invoke(list, (Object) null);
                    break;
                }
            }
        } catch (Throwable t) {
            android.util.Log.w(Tweaks.TAG, "item animator not removed", t);
        }
    }

    private static final int POOL_KEY = 0x7e715c16;
    private static final int POOL_SIZE = 24;
    /**
     * Cards that scrolled off keep their content: scrolled back, they show at once instead of
     * being filled again, which showed the purple placeholder until each preview image loaded.
     * 60 is more than most Following lists hold.
     */
    private static final int OFFSCREEN_CARDS = 60;

    /**
     * A list keeps a few card views aside to reuse as rows scroll in: 5 of each kind by default,
     * and 2 more just off screen. A row of 6 cards needs more than that, so each new row built a
     * card from scratch, a short stall at the start of a drag. The Following list keeps room for
     * several rows: 24 of each kind of card it has shown, and up to 60 off screen with their content kept.
     */
    private static void roomyPool(View list) {
        if (list == null || !(list instanceof ViewGroup)) return;
        try {
            Class<?> type = list.getClass();
            @SuppressWarnings("unchecked")
            java.util.Set<Integer> done = (java.util.Set<Integer>) list.getTag(POOL_KEY);
            if (done == null) {
                done = new java.util.HashSet<>();
                list.setTag(POOL_KEY, done);
                for (java.lang.reflect.Method method : type.getMethods()) {
                    if (method.getName().equals("setItemViewCacheSize") && method.getParameterTypes().length == 1) {
                        method.invoke(list, OFFSCREEN_CARDS);
                        break;
                    }
                }
            }
            java.lang.reflect.Method holderOf = type.getMethod("getChildViewHolder", View.class);
            Object pool = type.getMethod("getRecycledViewPool").invoke(list);
            if (pool == null) return;
            java.lang.reflect.Method setMax = pool.getClass().getMethod("setMaxRecycledViews", int.class, int.class);
            ViewGroup group = (ViewGroup) list;
            for (int i = 0; i < group.getChildCount(); i++) {
                Object holder = holderOf.invoke(list, group.getChildAt(i));
                if (holder == null) continue;
                int kind = (Integer) holder.getClass().getMethod("getItemViewType").invoke(holder);
                if (done.add(kind)) setMax.invoke(pool, kind, POOL_SIZE);
            }
        } catch (Throwable t) {
            android.util.Log.w(Tweaks.TAG, "list pool not enlarged", t);
        }
    }

    /** The top bar and bottom bar take no room, and a menu button at the top right opens their choices. */
    private static void chrome(Activity activity, View decor, boolean compact) {
        View top = find(activity, decor, "app_bar_layout");
        View bottom = find(activity, decor, "bottom_navigation");
        View host = find(activity, decor, "main_activity__main_wrapper");
        if (bottom == null || !(host instanceof FrameLayout)) return;
        if (top != null) flatten(top, compact);
        flatten(bottom, compact);
        View button = (View) host.getTag(BUTTON_KEY);
        if (compact && button == null) {
            button = menuButton(activity, decor);
            ((FrameLayout) host).addView(button);
            host.setTag(BUTTON_KEY, button);
        }
        if (button != null) {
            int visibility = compact ? View.VISIBLE : View.GONE;
            if (button.getVisibility() != visibility) button.setVisibility(visibility);
        }
    }

    private static View menuButton(Activity activity, View decor) {
        float dp = activity.getResources().getDisplayMetrics().density;
        TextView button = new TextView(activity);
        button.setText("\u2630");
        button.setTextColor(Color.WHITE);
        button.setTextSize(22);
        button.setGravity(Gravity.CENTER);
        GradientDrawable back = new GradientDrawable();
        back.setShape(GradientDrawable.OVAL);
        back.setColor(0xCC18181B);
        button.setBackground(back);
        int size = Math.round(48 * dp);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.END);
        params.topMargin = Math.round(12 * dp);
        params.rightMargin = Math.round(16 * dp);
        button.setLayoutParams(params);
        button.setElevation(8 * dp);
        button.setOnClickListener(v -> menu(activity, decor, v));
        return button;
    }

    /** The bottom bar's tabs, then the top bar's profile, notifications and whispers, each tapped for real. */
    private static void menu(Activity activity, View decor, View anchor) {
        PopupMenu popup = new PopupMenu(activity, anchor);
        java.util.List<View> targets = new java.util.ArrayList<>();
        View bottom = find(activity, decor, "bottom_navigation");
        int container = Tweaks.id(activity, "bottom_navigation_container");
        int title = Tweaks.id(activity, "bottom_navigation_item_title");
        java.util.List<View> tabs = new java.util.ArrayList<>();
        collect(bottom, container, tabs);
        for (View tab : tabs) {
            View text = title != 0 ? tab.findViewById(title) : null;
            CharSequence name = text instanceof TextView ? ((TextView) text).getText() : null;
            if (name == null || name.length() == 0) continue;
            popup.getMenu().add(0, targets.size(), targets.size(), name);
            targets.add(tab);
        }
        // Each item tries its views in turn until one takes the tap; the profile picture's
        // tap is on one of the frames around it.
        String[][] extra = {
                {"Profile", "toolbar_custom_view_container", "profile_pic_toolbar_image_container",
                        "profile_pic_toolbar", "profile_pic_toolbar_image"},
                {"Notifications", "notification_menu_item"},
                {"Whispers", "action_social"},
        };
        java.util.Map<Integer, java.util.List<View>> tries = new java.util.HashMap<>();
        for (String[] item : extra) {
            java.util.List<View> views = new java.util.ArrayList<>();
            for (int i = 1; i < item.length; i++) {
                View view = find(activity, decor, item[i]);
                if (view != null) views.add(view);
            }
            if (views.isEmpty()) continue;
            tries.put(targets.size(), views);
            popup.getMenu().add(0, targets.size(), targets.size(), item[0]);
            targets.add(views.get(0));
        }
        popup.setOnMenuItemClickListener(item -> {
            int at = item.getItemId();
            java.util.List<View> views = tries.get(at);
            if (views != null) {
                for (View view : views) {
                    if (view.hasOnClickListeners() && view.performClick()) return true;
                }
                // None had its own listener: Android's toolbar menu items answer performClick anyway.
                views.get(views.size() - 1).performClick();
            } else if (at >= 0 && at < targets.size()) {
                targets.get(at).performClick();
            }
            return true;
        });
        popup.show();
    }

    private static void collect(View view, int id, java.util.List<View> out) {
        if (view == null || id == 0) return;
        if (view.getId() == id) {
            out.add(view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), id, out);
        }
    }

    private static View find(Activity activity, View decor, String name) {
        int id = Tweaks.id(activity, name);
        return id != 0 ? decor.findViewById(id) : null;
    }

    /** Height 0 and nothing drawn, or the view as it was. True when something changed. */
    private static boolean flatten(View view, boolean hide) {
        ViewGroup.LayoutParams params = view.getLayoutParams();
        if (params == null) return false;
        boolean changed = false;
        if (hide) {
            if (view.getTag(SAVED_KEY) == null) view.setTag(SAVED_KEY, params.height);
            if (params.height != 0) {
                params.height = 0;
                view.setLayoutParams(params);
                changed = true;
            }
            if (view.getVisibility() != View.INVISIBLE) {
                view.setVisibility(View.INVISIBLE);
                changed = true;
            }
        } else if (view.getTag(SAVED_KEY) != null) {
            params.height = (Integer) view.getTag(SAVED_KEY);
            view.setTag(SAVED_KEY, null);
            view.setLayoutParams(params);
            view.setVisibility(View.VISIBLE);
            changed = true;
        }
        return changed;
    }

    /** How often a list was told exactly where items were added, and how often it had to redraw everything. */
    static volatile int exactInserts, fullRedraws;

    /**
     * Stands in for TwitchSectionAdapter.didInsertInSection(section, start, count). The original
     * redraws the whole list; this tells the list where the new rows are (the sections lie end
     * to end, each counting its header when shown), so the cards already on screen stay as they
     * are. When the numbers do not add up, the whole list is redrawn as before.
     */
    public static void inserted(Object adapter, Object section, int start, int count) {
        try {
            java.util.List<?> sections = (java.util.List<?>) field(adapter, "sections");
            if (sections == null || !sections.contains(section) || count == 0) return;
            if (Tweaks.purpleHome) {
                int now = sizeWithHeader(section);
                int offset = 0;
                for (Object other : sections) {
                    if (other == section) break;
                    offset += sizeWithHeader(other);
                }
                int at = -1, added = 0;
                if (now == start + count) {
                    at = offset + start;
                    added = count;
                } else if (start == 0) {
                    // The section was empty and its header appeared with the items.
                    at = offset;
                    added = now;
                }
                if (at >= 0 && added > 0) {
                    adapter.getClass().getMethod("notifyItemRangeInserted", int.class, int.class)
                            .invoke(adapter, at, added);
                    exactInserts++;
                    return;
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            fullRedraws++;
            adapter.getClass().getMethod("notifyDataSetChanged").invoke(adapter);
        } catch (Throwable ignored) {
        }
    }

    private static int sizeWithHeader(Object section) throws Exception {
        return (Integer) section.getClass().getMethod("sizeWithHeader").invoke(section);
    }

    private static Object field(Object owner, String name) throws Exception {
        for (Class<?> type = owner.getClass(); type != null; type = type.getSuperclass()) {
            try {
                java.lang.reflect.Field f = type.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(owner);
            } catch (NoSuchFieldException ignored) {
            }
        }
        return null;
    }
}
