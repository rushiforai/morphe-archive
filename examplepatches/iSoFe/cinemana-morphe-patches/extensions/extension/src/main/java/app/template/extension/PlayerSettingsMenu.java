package app.template.extension;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * Redesigned player settings panel. It reads the items of the app's own settings sheet
 * (rows, options and switches) and shows them in a glass panel that sits right above the
 * seek bar row, over the settings button. Every action is the app's own action, so nothing
 * is re-implemented. If anything fails, the original sheet opens.
 */
@SuppressWarnings("unused")
public final class PlayerSettingsMenu {
    private static final String CONTROLLER_CLASS = "CinemanaPlayerControllerView";
    private static final int MAX_ATTEMPTS = 30;

    private static final int ACCENT = 0xFF9D7BFF;
    private static final int PANEL_BG = 0xF214141D;
    private static final int CARD_BG = 0xFF0E0E15;
    private static final int TABS_BG = 0xFF0C0C12;
    private static final int TEXT = 0xFFFFFFFF;
    private static final int TEXT_SOFT = 0xD9FFFFFF;
    private static final int TEXT_MUTED = 0x94FFFFFF;
    private static final int LINE = 0x12FFFFFF;
    private static final int BORDER = 0x1AFFFFFF;
    private static final int ON_ACCENT = 0xFF140D28;

    private static final int KIND_NAV = 0;
    private static final int KIND_OPTION = 1;
    private static final int KIND_SWITCH = 2;
    private static final int KIND_NOTE = 3;

    private static final int L_SETTINGS = 0;
    private static final int L_DISPLAY = 1;
    private static final int L_PLAYBACK = 2;
    private static final int L_OPTIONS = 3;
    private static final int L_UNAVAILABLE = 4;

    private static final String[] SHORT_RES = {
            "video_quality", "subtitles_txt", "playback_speed_txt", "seek_period_txt",
            "parental_skipping", "auto_play_next_episode_txt"
    };
    private static final String[] SHORT_AR = {
            "\u0627\u0644\u062C\u0648\u062F\u0629",
            "\u0627\u0644\u062A\u0631\u062C\u0645\u0629",
            "\u0627\u0644\u0633\u0631\u0639\u0629",
            "\u0641\u062A\u0631\u0629 \u0627\u0644\u062A\u0645\u0631\u064A\u0631",
            "\u062A\u062E\u0637\u064A \u0627\u0644\u0645\u0634\u0627\u0647\u062F \u0627\u0644\u062C\u0631\u064A\u0626\u0629",
            "\u0627\u0644\u062D\u0644\u0642\u0629 \u0627\u0644\u062A\u0627\u0644\u064A\u0629 \u062A\u0644\u0642\u0627\u0626\u064A\u0627\u064B"
    };
    private static final String[] SHORT_EN = {
            "Quality", "Subtitles", "Speed", "Seek period", "Skip scenes", "Auto-play next"
    };

    private static Menu current;

    private PlayerSettingsMenu() {
    }

    public static void attach(final Activity activity) {
        tryWire(activity, 0);
    }

    private static void tryWire(final Activity activity, final int attempt) {
        if(activity==null||activity.isFinishing()||activity.isDestroyed())return;
        boolean found = false;
        try {
            found = wire(activity);
        } catch (Throwable ignored) {
        }
        boolean again = found ? attempt < 6 : attempt < MAX_ATTEMPTS;
        if (again) {
            final java.lang.ref.WeakReference<Activity> pending = new java.lang.ref.WeakReference<>(activity);
            new Handler(Looper.getMainLooper()).postDelayed(() -> tryWire(pending.get(), attempt + 1), found ? 700L : 250L);
        }
    }

    private static boolean wire(final Activity activity) {
        int id = activity.getResources().getIdentifier("settings", "id", activity.getPackageName());
        View button = id == 0 ? null : activity.findViewById(id);
        if (button == null) return false;
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                open(activity, v);
            }
        });
        return true;
    }

    private static void open(Activity activity, View button) {
        try {
            if (current != null && current.isShown()) {
                current.close();
                return;
            }
            View controller = findController(button);
            if (controller == null) return;
            if(Appearance85.get(Preferences84.Option.MODERN_PLAYER)==0){fallbackOriginal(controller);return;}
            boolean ok = false;
            try {
                ok = new Menu(activity, controller, button).show();
            } catch (Throwable ignored) {
            }
            if (!ok) fallbackOriginal(controller);
        } catch (Throwable ignored) {
        }
    }

    /** Opens the app's own settings sheet, the way the original button did. */
    private static void fallbackOriginal(View controller) {
        try {
            restartAutoHide(controller);
            Object builder = callNoArg(controller, "getSettingsBottomSheetList");
            for (Class<?> c = controller.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    Class<?>[] p = m.getParameterTypes();
                    if ("q".equals(m.getName()) && p.length == 1 && p[0].isInstance(builder)) {
                        m.setAccessible(true);
                        m.invoke(controller, builder);
                        return;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
    }

    /** Stage92: direct CC entry reuses the native subtitle builder and callbacks. */
    static boolean showSubtitles(Activity activity, View controller, View anchor) {
        if (Appearance85.get(Preferences84.Option.MODERN_PLAYER)==0) return false;
        Menu menu = null;
        try {
            if (current != null) current.close();
            menu = new Menu(activity, controller, anchor);
            menu.subtitleMode = true;
            return menu.show();
        } catch (Throwable t) {
            if (menu != null) menu.close();
            return false;
        }
    }

    private static View findController(View start) {
        View view = start;
        while (view != null) {
            if (CONTROLLER_CLASS.equals(view.getClass().getSimpleName())) return view;
            ViewParent parent = view.getParent();
            view = parent instanceof View ? (View) parent : null;
        }
        return null;
    }

    /** Restarts the controller's auto hide countdown. */
    private static void restartAutoHide(View controller) {
        try {
            callNoArg(controller, "D");
        } catch (Throwable ignored) {
        }
    }

    private static Object callNoArg(Object target, String name) throws Exception {
        for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m.invoke(target);
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new NoSuchMethodException(name);
    }

    /** The list of items inside a sheet builder. */
    private static List<?> listOf(Object builder) throws Exception {
        if (builder == null) return null;
        for (Class<?> c = builder.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (Modifier.isStatic(f.getModifiers()) || !List.class.isAssignableFrom(f.getType())) continue;
                f.setAccessible(true);
                Object value = f.get(builder);
                if (value instanceof List) return (List<?>) value;
            }
        }
        return null;
    }

    private static boolean hasInvoke0(Object o) {
        try {
            o.getClass().getMethod("invoke");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    private static boolean hasInvoke1(Object o) {
        try {
            for (Method m : o.getClass().getMethods()) {
                if ("invoke".equals(m.getName()) && m.getParameterTypes().length == 1) return true;
            }
        } catch (Throwable ignored) {
        }
        return false;
    }

    private static Object invoke0(Object target) throws Exception {
        Method m = target.getClass().getMethod("invoke");
        m.setAccessible(true);
        return m.invoke(target);
    }

    private static Object invoke1(Object target, Object arg) throws Exception {
        for (Method m : target.getClass().getMethods()) {
            if ("invoke".equals(m.getName()) && m.getParameterTypes().length == 1) {
                m.setAccessible(true);
                return m.invoke(target, arg);
            }
        }
        throw new NoSuchMethodException("invoke");
    }

    private static boolean isArabic(Context context) {
        return "ar".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage());
    }

    private static String str(Context context, int key) {
        boolean ar = isArabic(context);
        switch (key) {
            case L_SETTINGS:
                return ar ? "\u0627\u0644\u0625\u0639\u062F\u0627\u062F\u0627\u062A" : "Settings";
            case L_DISPLAY:
                return ar ? "\u0627\u0644\u0639\u0631\u0636" : "Display";
            case L_PLAYBACK:
                return ar ? "\u0627\u0644\u062A\u0634\u063A\u064A\u0644" : "Playback";
            case L_OPTIONS:
                return ar ? "\u062E\u064A\u0627\u0631\u0627\u062A" : "Options";
            default:
                return ar ? "\u063A\u064A\u0631 \u0645\u062A\u0648\u0641\u0631" : "Not available";
        }
    }

    private static final class Page {
        final String title;
        final List<?> items;
        final boolean root;

        Page(String title, List<?> items, boolean root) {
            this.title = title;
            this.items = items;
            this.root = root;
        }
    }

    private static final class Entry {
        int kind;
        String title = "";
        String rawTitle = "";
        String value = "";
        Drawable icon;
        boolean flag;
        Object cb;
        Object inner;
        Object listener;
    }

    private static final class Menu {
        final Activity activity;
        final View controller;
        final View anchor;
        final float density;
        final boolean rtl;
        final Handler handler = new Handler(Looper.getMainLooper());
        final ArrayList<Page> pages = new ArrayList<Page>();
        FrameLayout scrim;
        LinearLayout header;
        LinearLayout body;
        ScrollView scroll;
        boolean subtitleMode;
        String subtitleSelected = "";
        int subtitleAction102;

        /** While the panel is open the controls stay on screen: the hide countdown is restarted every second. */
        final Runnable keepAlive = new Runnable() {
            @Override
            public void run() {
                if (!isShown()) return;
                restartAutoHide(controller);
                handler.postDelayed(this, 1000L);
            }
        };

        Menu(Activity activity, View controller, View anchor) {
            this.activity = activity;
            this.controller = controller;
            this.anchor = anchor;
            this.density = activity.getResources().getDisplayMetrics().density;
            this.rtl = activity.getResources().getConfiguration().getLayoutDirection()
                    == View.LAYOUT_DIRECTION_RTL;
        }

        int dp(float value) {
            return (int) (value * density + 0.5f);
        }

        boolean isShown() {
            return scrim != null && scrim.getParent() != null;
        }

        void close() {
            handler.removeCallbacksAndMessages(null);
            boolean wasShown = isShown();
            if (scrim != null && scrim.getParent() instanceof ViewGroup) {
                ((ViewGroup) scrim.getParent()).removeView(scrim);
            }
            if (current == this) current = null;
            if (wasShown) restartAutoHide(controller);
        }

        void back() {
            if (pages.size() > 1) {
                pages.remove(pages.size() - 1);
                render();
            }
        }

        void toastUnavailable() {
            try {
                Toast.makeText(activity, str(activity, L_UNAVAILABLE), Toast.LENGTH_SHORT).show();
            } catch (Throwable ignored) {
            }
        }

        /** Top of the time and seek bar row, in the coordinates of the content frame. */
        int topOfSeekRow(int[] contentLocation) {
            String[] names = {"player_playback_seek_bar", "time_current", "time"};
            int best = Integer.MAX_VALUE;
            int[] loc = new int[2];
            for (String name : names) {
                int id = activity.getResources().getIdentifier(name, "id", activity.getPackageName());
                View v = id == 0 ? null : activity.findViewById(id);
                if (v == null || v.getVisibility() != View.VISIBLE || v.getHeight() == 0) continue;
                v.getLocationOnScreen(loc);
                best = Math.min(best, loc[1] - contentLocation[1]);
            }
            if (best == Integer.MAX_VALUE) {
                anchor.getLocationOnScreen(loc);
                best = loc[1] - contentLocation[1];
            }
            return best;
        }

        boolean show() throws Exception {
            Object builder = callNoArg(controller, "getSettingsBottomSheetList");
            List<?> list = listOf(builder);
            if (list == null || list.isEmpty()) return false;
            if (subtitleMode) {
                Page subtitles = subtitlePage(list);
                if (subtitles == null) return false;
                pages.add(subtitles);
            } else pages.add(new Page(str(activity, L_SETTINGS), list, true));

            scrim = new FrameLayout(activity);
            scrim.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
            scrim.setClickable(true);
            if (subtitleMode) scrim.setBackgroundColor(0x26000000);
            scrim.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    close();
                }
            });

            LinearLayout panel = new LinearLayout(activity);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setLayoutDirection(rtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
            panel.setBackground(rounded(PANEL_BG, 20f, BORDER));
            panel.setClipToOutline(true);
            panel.setElevation(dp(12f));
            panel.setClickable(true);

            header = new LinearLayout(activity);
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);
            header.setPadding(dp(18f), dp(16f), dp(18f), dp(10f));
            panel.addView(header, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            body = new LinearLayout(activity);
            body.setOrientation(LinearLayout.VERTICAL);
            body.setPadding(dp(18f), 0, dp(18f), dp(18f));
            scroll = new ScrollView(activity);
            scroll.setVerticalScrollBarEnabled(false);
            scroll.addView(body, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            panel.addView(scroll, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            View content = activity.findViewById(android.R.id.content);
            int[] contentLocation = new int[2];
            content.getLocationOnScreen(contentLocation);
            int[] buttonLocation = new int[2];
            anchor.getLocationOnScreen(buttonLocation);

            int margin = dp(12f);
            if (content.getWidth() <= 2 * margin || content.getHeight() <= 2 * margin) return false;
            int width = subtitleMode
                    ? Math.min(dp(340f), content.getWidth() - 2 * margin)
                    : Math.max(dp(240f), Math.min(dp(300f), content.getWidth() - 2 * margin));
            int centerX = buttonLocation[0] - contentLocation[0] + anchor.getWidth() / 2;
            int left = subtitleMode ? margin : Math.max(margin, Math.min(centerX - width / 2, content.getWidth() - width - margin));
            int bottom = content.getHeight() - topOfSeekRow(contentLocation) + dp(8f);

            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(
                    width, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM | Gravity.LEFT);
            params.leftMargin = left;
            params.topMargin = margin;
            params.bottomMargin = Math.max(dp(8f), bottom);
            if (subtitleMode) {
                int maxHeight = content.getHeight() - params.bottomMargin - margin;
                if (maxHeight < dp(120f)) return false;
                // Wrap the compact panel; constrain long language lists to the available height.
                scroll.setLayoutParams(new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }
            scrim.addView(panel, params);

            render();
            if (body.getChildCount() == 0) return false;

            final int[] size = {0, 0};
            scrim.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override
                public void onLayoutChange(View v, int l, int t, int r, int b,
                                           int oldL, int oldT, int oldR, int oldB) {
                    int w = r - l;
                    int h = b - t;
                    if (size[0] == 0) {
                        size[0] = w;
                        size[1] = h;
                    } else if (w != size[0] || h != size[1]) {
                        close();
                    }
                }
            });

            scrim.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
                @Override public void onViewAttachedToWindow(View v) {}
                @Override public void onViewDetachedFromWindow(View v) {
                    handler.removeCallbacksAndMessages(null);
                    if (current == Menu.this) current = null;
                }
            });
            restartAutoHide(controller);
            activity.addContentView(scrim, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            handler.postDelayed(keepAlive, 1000L);
            current = this;
            return true;
        }

        void render() {
            Page page = pages.get(pages.size() - 1);
            header.removeAllViews();
            body.removeAllViews();
            buildHeader(page);
            if (page.root) buildRoot(page);
            else buildList(page);
            scroll.scrollTo(0, 0);
        }

        void buildHeader(Page page) {
            if (!page.root && (!subtitleMode || pages.size() > 1)) {
                ImageView back = circleButton(Glyph.BACK, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        back();
                    }
                });
                back.setContentDescription(isArabic(activity) ? "رجوع" : "Back");
                header.addView(back, new LinearLayout.LayoutParams(dp(32f), dp(32f)));
            }
            TextView title = textView(page.title, 16f, TEXT, true);
            oneLine(title);
            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (!page.root) titleParams.setMarginStart(dp(10f));
            header.addView(title, titleParams);
            ImageView close = circleButton(Glyph.CLOSE, new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    close();
                }
            });
            close.setContentDescription(isArabic(activity) ? "إغلاق" : "Close");
            header.addView(close, new LinearLayout.LayoutParams(dp(32f), dp(32f)));
        }

        void buildRoot(Page page) {
            ArrayList<Entry> all = parseAll(page.items);
            Entry zoom = null;
            ArrayList<Entry> nav = new ArrayList<Entry>();
            ArrayList<Entry> switches = new ArrayList<Entry>();
            String zoomTitle = resTitle("scale");
            for (Entry e : all) {
                if (e.kind == KIND_SWITCH) {
                    switches.add(e);
                } else if (e.kind == KIND_NOTE) {
                    continue;
                } else if (zoom == null && e.kind == KIND_NAV && zoomTitle != null && zoomTitle.equals(e.rawTitle)) {
                    zoom = e;
                } else {
                    nav.add(e);
                }
            }
            ArrayList<Entry> ordered = new ArrayList<Entry>();
            for (int i = 0; i < 4; i++) {
                String title = resTitle(SHORT_RES[i]);
                if (title == null) continue;
                for (Entry e : nav) {
                    if (!ordered.contains(e) && title.equals(e.rawTitle)) {
                        ordered.add(e);
                        break;
                    }
                }
            }
            for (Entry e : nav) {
                if (!ordered.contains(e)) ordered.add(e);
            }
            if (zoom != null && !addTabs(zoom)) ordered.add(0, zoom);
            if (!ordered.isEmpty()) {
                addLabel(str(activity, L_PLAYBACK));
                addCard(ordered);
            }
            if (!switches.isEmpty()) {
                addLabel(str(activity, L_OPTIONS));
                addCard(switches);
            }
        }

        void buildList(Page page) {
            ArrayList<Entry> all = parseAll(page.items);
            if (subtitleMode && pages.size()>1) {
                // Native language/file rows do not flag the selected track reliably.
                // The parent native builder supplies the actual current label.
                for (Entry e : all) if(e.kind==KIND_OPTION)
                    e.flag = !e.rawTitle.equals(resTitle("from_file")) && e.rawTitle.equals(subtitleSelected);
            }
            ArrayList<Entry> group = new ArrayList<Entry>();
            for (Entry e : all) {
                if (e.kind == KIND_NOTE) {
                    if (!group.isEmpty()) {
                        addCard(group);
                        group.clear();
                    }
                    TextView note = textView(e.title, 12f, TEXT_MUTED, false);
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lp.topMargin = dp(12f);
                    body.addView(note, lp);
                } else {
                    group.add(e);
                }
            }
            if (!group.isEmpty()) addCard(group);
        }

        /** Shows the zoom choices as filled tabs. Returns false when they are not available. */
        boolean addTabs(Entry zoom) {
            List<?> sub;
            try {
                sub = subList(zoom);
            } catch (Throwable t) {
                return false;
            }
            if (sub == null) return false;
            final ArrayList<Entry> options = new ArrayList<Entry>();
            for (Entry e : parseAll(sub)) {
                if (e.kind == KIND_OPTION) options.add(e);
            }
            if (options.size() < 2 || options.size() > 4) return false;
            addLabel(str(activity, L_DISPLAY));
            LinearLayout box = new LinearLayout(activity);
            box.setOrientation(LinearLayout.HORIZONTAL);
            box.setPadding(dp(4f), dp(4f), dp(4f), dp(4f));
            box.setBackground(rounded(TABS_BG, 12f, BORDER));
            final ArrayList<TextView> tabs = new ArrayList<TextView>();
            int selected = 0;
            for (int i = 0; i < options.size(); i++) {
                if (options.get(i).flag) selected = i;
            }
            for (int i = 0; i < options.size(); i++) {
                final int index = i;
                final Entry option = options.get(i);
                TextView tab = textView(option.title, 13f, TEXT_SOFT, false);
                tab.setGravity(Gravity.CENTER);
                tab.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
                oneLine(tab);
                styleTab(tab, i == selected);
                tab.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try {
                            invoke0(option.cb);
                            for (int j = 0; j < tabs.size(); j++) styleTab(tabs.get(j), j == index);
                            restartAutoHide(controller);
                        } catch (Throwable t) {
                            toastUnavailable();
                        }
                    }
                });
                tabs.add(tab);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(38f), 1f);
                if (i > 0) lp.setMarginStart(dp(4f));
                box.addView(tab, lp);
            }
            body.addView(box, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return true;
        }

        void styleTab(TextView tab, boolean selected) {
            if (selected) {
                tab.setBackground(rounded(Appearance85.playerAccent(ACCENT), 9f, 0));
                tab.setTextColor(Appearance85.onAccent(ON_ACCENT, ACCENT));
                tab.setTypeface(Typeface.DEFAULT_BOLD);
            } else {
                tab.setBackground(new ColorDrawable(0));
                tab.setTextColor(0xCCFFFFFF);
                tab.setTypeface(Typeface.DEFAULT);
            }
        }

        void addLabel(String text) {
            TextView label = textView(text, 12f, TEXT_MUTED, false);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(14f);
            lp.bottomMargin = dp(6f);
            body.addView(label, lp);
        }

        void addCard(List<Entry> entries) {
            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(rounded(CARD_BG, 14f, BORDER));
            card.setClipToOutline(true);
            boolean first = true;
            for (Entry e : entries) {
                View row = rowFor(e);
                if (row == null) continue;
                if (!first) {
                    View divider = new View(activity);
                    divider.setBackgroundColor(LINE);
                    LinearLayout.LayoutParams dl = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, Math.max(1, dp(0.5f)));
                    dl.setMarginStart(dp(14f));
                    dl.setMarginEnd(dp(14f));
                    card.addView(divider, dl);
                }
                first = false;
                card.addView(row, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = dp(2f);
            body.addView(card, lp);
        }

        View rowFor(Entry e) {
            if (e.kind == KIND_SWITCH) return switchRow(e);
            if (e.kind == KIND_OPTION) return optionRow(e);
            if (e.kind == KIND_NAV) return navRow(e);
            return null;
        }

        LinearLayout baseRow() {
            LinearLayout row = new LinearLayout(activity);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(14f), dp(13f), dp(14f), dp(13f));
            row.setClickable(true);
            StateListDrawable pressed = new StateListDrawable();
            pressed.addState(new int[]{android.R.attr.state_pressed}, new ColorDrawable(0x22FFFFFF));
            pressed.addState(new int[]{}, new ColorDrawable(0));
            row.setBackground(pressed);
            return row;
        }

        View navRow(final Entry e) {
            LinearLayout row = baseRow();
            addIcon(row, e.icon);
            TextView title = textView(e.title, 14f, TEXT, false);
            if (!subtitleMode) oneLine(title);
            row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            addBadge(row, e.value);
            LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(dp(18f), dp(18f));
            cl.setMarginStart(dp(6f));
            row.addView(glyphView(Glyph.CHEVRON, 0x73FFFFFF), cl);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    openSub(e);
                }
            });
            return row;
        }

        View optionRow(final Entry e) {
            LinearLayout row = baseRow();
            addIcon(row, e.icon);
            TextView title = textView(e.title, 14f, e.flag ? Appearance85.playerAccent(ACCENT) : TEXT, e.flag);
            if (!subtitleMode) oneLine(title);
            row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            addBadge(row, e.value);
            if (e.flag) {
                LinearLayout.LayoutParams cl = new LinearLayout.LayoutParams(dp(18f), dp(18f));
                cl.setMarginStart(dp(8f));
                row.addView(glyphView(Glyph.CHECK, Appearance85.playerAccent(ACCENT)), cl);
            }
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        invoke0(e.cb);
                    } catch (Throwable t) {
                        toastUnavailable();
                        if (subtitleMode) return;
                    }
                    if (subtitleMode && pages.size() > 1 && !e.rawTitle.equals(resTitle("from_file"))) {
                        try {
                            if (refreshSubtitles()) {
                                final Page refreshed=pages.get(0);
                                handler.postDelayed(() -> {
                                    if(isShown() && pages.size()==1 && pages.get(0)==refreshed)
                                        try {refreshSubtitles();} catch(Throwable ignored){}
                                },250L);
                                return;
                            }
                        } catch (Throwable ignored) {}
                    }
                    close();
                }
            });
            return row;
        }

        boolean subtitleSwitch102(Entry e){
            return subtitleMode
                && e.rawTitle.equals(resTitle("show_subtitles"))
                && e.listener != null && e.listener.getClass().getName().equals("com.shabakaty.downloader.md3");
        }

        void describeSwitch102(View row,Entry e,boolean checked){
            row.setContentDescription(e.title + ", " + (checked
                    ? (isArabic(activity) ? "مفعّل" : "On")
                    : (isArabic(activity) ? "متوقف" : "Off")));
        }

        // Native controller visibility is immediate; settings DB updates later.
        // Never re-send a callback or let a delayed refresh override a newer tap.
        void syncSubtitle102(final Page expected,final int action,final boolean wanted,final int attempt){
            handler.postDelayed(()->{
                if(!isShown()||current!=this||action!=subtitleAction102||pages.size()!=1||pages.get(0)!=expected)return;
                try{
                    Page fresh=subtitlePage(listOf(callNoArg(controller,"getSettingsBottomSheetList")));
                    if(fresh==null)return;
                    boolean confirmed=false;
                    for(Entry item:parseAll(fresh.items))if(subtitleSwitch102(item)&&item.flag==wanted){confirmed=true;break;}
                    // No view yet: do not replace the optimistically updated switch with a stale snapshot.
                    if(confirmed||SubtitleToggle102.visibility(controller)!=null||attempt==2){
                        pages.set(0,fresh);subtitleSelected="";render();
                        if(!confirmed&&attempt<2)syncSubtitle102(fresh,action,wanted,attempt+1);
                    }else if(attempt<2)syncSubtitle102(expected,action,wanted,attempt+1);
                }catch(Throwable ignored){}
            },attempt==0?250L:attempt==1?500L:1000L);
        }

        View switchRow(final Entry e) {
            LinearLayout row = baseRow();
            TextView title = textView(e.title, 14f, TEXT, false);
            if (!subtitleMode) oneLine(title);
            row.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            final boolean nativeSubtitle=subtitleSwitch102(e);
            final Toggle toggle = new Toggle(activity, nativeSubtitle
                    ? SubtitleToggle102.state(SubtitleToggle102.visibility(controller),e.flag):e.flag, rtl);
            if (subtitleMode) describeSwitch102(row,e,toggle.isChecked());
            LinearLayout.LayoutParams tl = new LinearLayout.LayoutParams(dp(38f), dp(22f));
            tl.setMarginStart(dp(12f));
            row.addView(toggle, tl);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        if(nativeSubtitle){
                            SubtitleToggle102.Result result=SubtitleToggle102.toggle(controller,toggle.isChecked(),
                                    value->invoke1(e.listener,Boolean.valueOf(value)));
                            toggle.setChecked(result.checked);
                            describeSwitch102(row,e,result.checked);
                            if(pages.size()==1)syncSubtitle102(pages.get(0),++subtitleAction102,result.wanted,0);
                        }else{
                            boolean next=!toggle.isChecked();
                            invoke1(e.listener,Boolean.valueOf(next));
                            toggle.setChecked(next);
                            if(subtitleMode)refreshSubtitles();
                        }
                    } catch (Throwable t) {
                        toastUnavailable();
                    }
                }
            });
            return row;
        }

        void addIcon(LinearLayout row, Drawable icon) {
            if (icon == null) return;
            ImageView view = new ImageView(activity);
            view.setImageDrawable(tint(icon));
            view.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(20f), dp(20f));
            lp.setMarginEnd(dp(12f));
            row.addView(view, lp);
        }

        void addBadge(LinearLayout row, String value) {
            if (value == null || value.length() == 0) return;
            TextView badge = textView(value, 12f, TEXT_MUTED, true);
            oneLine(badge);
            badge.setPadding(dp(8f), dp(3f), dp(8f), dp(3f));
            badge.setBackground(rounded(0x12FFFFFF, 8f, 0));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMarginStart(dp(8f));
            row.addView(badge, lp);
        }

        Drawable tint(Drawable icon) {
            try {
                Drawable.ConstantState state = icon.getConstantState();
                Drawable copy = (state != null ? state.newDrawable() : icon).mutate();
                copy.setTint(TEXT_SOFT);
                return copy;
            } catch (Throwable t) {
                return icon;
            }
        }

        Page subtitlePage(List<?> rootItems) throws Exception {
            for (Entry entry : parseAll(rootItems)) {
                if (!entry.rawTitle.equals(resTitle("subtitles_txt")) || entry.kind != KIND_NAV) continue;
                List<?> entries = subList(entry);
                if (entries == null || entries.isEmpty()) return null;
                ArrayList<Entry> parsed = parseAll(entries);
                int switches=0, navigation=0;
                for (Entry item : parsed) {
                    if (item.kind == KIND_SWITCH) switches++;
                    if (item.kind == KIND_NAV) navigation++;
                }
                if (parsed.size()!=entries.size() || switches!=1 || navigation!=2) return null;
                return new Page(entry.title, entries, false);
            }
            return null;
        }

        boolean refreshSubtitles() throws Exception {
            Page page = subtitlePage(listOf(callNoArg(controller, "getSettingsBottomSheetList")));
            if (page == null) return false;
            pages.clear();
            pages.add(page);
            subtitleSelected = "";
            render();
            return true;
        }

        void openSub(Entry e) {
            try {
                if (!subtitleMode && e.rawTitle.equals(resTitle("subtitles_txt"))) {
                    int id=activity.getResources().getIdentifier("player_subtitles","id",activity.getPackageName());
                    View cc=id==0?null:activity.findViewById(id);
                    if (cc != null && PlayerSettingsMenu.showSubtitles(activity,controller,cc)) return;
                    // Direct builder fallback if the modern subtitle panel cannot open.
                    close();
                    invoke0(e.cb);
                    return;
                }
                List<?> sub = subList(e);
                if (sub == null || sub.isEmpty()) {
                    toastUnavailable();
                    return;
                }
                if (subtitleMode) subtitleSelected = e.value;
                pages.add(new Page(e.title, sub, false));
                render();
            } catch (Throwable t) {
                toastUnavailable();
            }
        }

        List<?> subList(Entry e) throws Exception {
            if (e.inner == null) return null;
            return listOf(invoke0(e.inner));
        }

        String resTitle(String name) {
            int id = activity.getResources().getIdentifier(name, "string", activity.getPackageName());
            return id == 0 ? null : activity.getString(id);
        }

        /** Short names for the rows: the app's own names are long and wrap to two lines. */
        String shortTitle(String title) {
            // Stage94: shorten only the modern subtitle panel's display label.
            // Keep the native raw title, builder and selection callbacks unchanged.
            if (subtitleMode && title != null && title.equals(resTitle("font_size")))
                return isArabic(activity) ? "حجم الخط" : "Font size";
            if ("\u062A\u062E\u0637\u064A \u0627\u0644\u0645\u0634\u0627\u0647\u062F \u063A\u064A\u0631 \u0627\u0644\u0644\u0627\u0626\u0642\u0629".equals(title)) return isArabic(activity) ? SHORT_AR[4] : SHORT_EN[4];
            for (int i = 0; i < SHORT_RES.length; i++) {
                String t = resTitle(SHORT_RES[i]);
                if (t != null && t.equals(title)) return isArabic(activity) ? SHORT_AR[i] : SHORT_EN[i];
            }
            return title;
        }

        ArrayList<Entry> parseAll(List<?> items) {
            ArrayList<Entry> result = new ArrayList<Entry>();
            for (Object item : items) {
                if (item == null) continue;
                try {
                    Entry e = parse(item);
                    if (e != null) result.add(e);
                } catch (Throwable ignored) {
                }
            }
            return result;
        }

        /** Works out what kind of item this is from its fields, because the app's class names are obfuscated. */
        Entry parse(Object item) throws Exception {
            HashMap<String, String> strings = new HashMap<String, String>();
            HashMap<String, Boolean> booleans = new HashMap<String, Boolean>();
            Drawable icon = null;
            Object callback = null;
            Object listener = null;
            String firstString = null;
            for (Class<?> c = item.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers())) continue;
                    f.setAccessible(true);
                    Object v = f.get(item);
                    if (v == null) continue;
                    if (v instanceof Drawable) {
                        icon = (Drawable) v;
                    } else if (v instanceof String) {
                        strings.put(f.getName(), (String) v);
                        if (firstString == null) firstString = (String) v;
                    } else if (v instanceof Boolean) {
                        booleans.put(f.getName(), (Boolean) v);
                    } else if (hasInvoke0(v)) {
                        callback = v;
                    } else if (hasInvoke1(v)) {
                        listener = v;
                    }
                }
            }
            Entry e = new Entry();
            e.icon = icon;
            if (listener != null && callback == null) {
                e.kind = KIND_SWITCH;
                e.listener = listener;
                e.rawTitle = pick(strings, "c", firstString);
                e.title = shortTitle(e.rawTitle);
                Boolean checked = booleans.get("b");
                e.flag = checked != null && checked.booleanValue();
                return e;
            }
            if (callback != null) {
                e.cb = callback;
                e.rawTitle = pick(strings, "b", firstString);
                e.title = shortTitle(e.rawTitle);
                String value = strings.get("d");
                e.value = value == null ? "" : value;
                Boolean selected = booleans.get("e");
                e.flag = selected != null && selected.booleanValue();
                e.inner = innerOf(callback);
                e.kind = e.inner != null ? KIND_NAV : KIND_OPTION;
                return e;
            }
            if (firstString != null) {
                e.kind = KIND_NOTE;
                e.rawTitle = firstString;
                e.title = firstString;
                return e;
            }
            return null;
        }

        String pick(HashMap<String, String> strings, String name, String fallback) {
            String value = strings.get(name);
            if (value != null) return value;
            return fallback == null ? "" : fallback;
        }

        /** A navigation row wraps another action that builds its sub list. Returns that inner action. */
        Object innerOf(Object callback) throws Exception {
            for (Class<?> c = callback.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (Modifier.isStatic(f.getModifiers()) || f.getType().isPrimitive()) continue;
                    f.setAccessible(true);
                    Object v = f.get(callback);
                    if (v != null && v != callback && !(v instanceof String) && hasInvoke0(v)) return v;
                }
            }
            return null;
        }

        void oneLine(TextView view) {
            view.setMaxLines(1);
            view.setEllipsize(TextUtils.TruncateAt.END);
        }

        TextView textView(String text, float sp, int color, boolean bold) {
            TextView view = new TextView(activity);
            view.setText(text);
            view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sp);
            view.setTextColor(color);
            view.setTypeface(bold ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            view.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            view.setTextAlignment(View.TEXT_ALIGNMENT_VIEW_START);
            return view;
        }

        ImageView circleButton(int kind, View.OnClickListener listener) {
            ImageView view = new ImageView(activity);
            view.setPadding(dp(7f), dp(7f), dp(7f), dp(7f));
            GradientDrawable circle = new GradientDrawable();
            circle.setShape(GradientDrawable.OVAL);
            circle.setColor(0x14FFFFFF);
            view.setBackground(circle);
            view.setImageDrawable(new Glyph(kind, TEXT_SOFT, rtl));
            view.setOnClickListener(listener);
            return view;
        }

        ImageView glyphView(int kind, int color) {
            ImageView view = new ImageView(activity);
            view.setImageDrawable(new Glyph(kind, color, rtl));
            return view;
        }

        GradientDrawable rounded(int color, float radiusDp, int strokeColor) {
            GradientDrawable shape = new GradientDrawable();
            shape.setColor(color);
            shape.setCornerRadius(dp(Appearance85.radius(radiusDp)));
            if (strokeColor != 0) shape.setStroke(Math.max(1, dp(0.75f)), strokeColor);
            return shape;
        }
    }

    /** Small stroke icons: close, back, chevron and check. Back and chevron flip in right to left. */
    private static final class Glyph extends Drawable {
        static final int CLOSE = 0;
        static final int BACK = 1;
        static final int CHEVRON = 2;
        static final int CHECK = 3;

        private final int kind;
        private final boolean flip;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();

        Glyph(int kind, int color, boolean rtl) {
            this.kind = kind;
            this.flip = rtl && (kind == BACK || kind == CHEVRON);
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(2f);
        }

        @Override
        public void draw(Canvas canvas) {
            float s = Math.min(getBounds().width(), getBounds().height()) / 24f;
            canvas.save();
            canvas.translate(getBounds().exactCenterX() - 12f * s, getBounds().exactCenterY() - 12f * s);
            canvas.scale(s, s);
            if (flip) canvas.scale(-1f, 1f, 12f, 12f);
            path.reset();
            if (kind == CLOSE) {
                path.moveTo(6f, 6f);
                path.lineTo(18f, 18f);
                path.moveTo(18f, 6f);
                path.lineTo(6f, 18f);
            } else if (kind == BACK) {
                path.moveTo(15f, 6f);
                path.lineTo(9f, 12f);
                path.lineTo(15f, 18f);
            } else if (kind == CHEVRON) {
                path.moveTo(9f, 6f);
                path.lineTo(15f, 12f);
                path.lineTo(9f, 18f);
            } else {
                path.moveTo(5f, 12.5f);
                path.lineTo(10f, 17.5f);
                path.lineTo(19f, 7f);
            }
            canvas.drawPath(path, paint);
            canvas.restore();
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter colorFilter) {
            paint.setColorFilter(colorFilter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }

    /** A switch drawn by hand, in the purple of the local player. */
    private static final class Toggle extends View {
        private boolean checked;
        private final boolean rtl;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();

        Toggle(Context context, boolean checked, boolean rtl) {
            super(context);
            this.checked = checked;
            this.rtl = rtl;
        }

        boolean isChecked() {
            return checked;
        }

        void setChecked(boolean value) {
            checked = value;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            paint.setColor(checked ? Appearance85.playerAccent(ACCENT) : 0x2EFFFFFF);
            rect.set(0f, 0f, w, h);
            canvas.drawRoundRect(rect, h / 2f, h / 2f, paint);
            paint.setColor(TEXT);
            boolean atRight = checked != rtl;
            float cx = atRight ? w - h / 2f : h / 2f;
            canvas.drawCircle(cx, h / 2f, h / 2f - h * 0.14f, paint);
        }
    }
}
