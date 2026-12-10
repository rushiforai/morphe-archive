package app.template.extension.firefoxtoolbar;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.provider.Settings;
import android.util.Log;
import android.view.DragEvent;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.AnimationUtils;
import android.view.animation.Interpolator;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.Serializable;
import java.lang.ref.WeakReference;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;

/** Stores only four native action identifiers per screen. No browsing data is read or changed. */
public final class ToolbarEditor {
    private static final String TAG = "MorpheToolbar";
    private static final String PREFS = "morphe_firefox_bottom_toolbar";
    private static final String PREFIX = "mozilla.components.compose.";
    private static final String MENU = PREFIX + "menu.";
    private static final String BASE = PREFIX + "base.text.Text";
    private static final String[] WEB = {"Back","Homepage","NewTab","TabCounter","Forward","RefreshOrStop","Bookmark","Share"};
    private static final String[] HOME = {"FakeBookmark","FakeShare","NewTab","TabCounter","PrivateMode"};
    private static final String[] WEB_LABELS = {"Atrás","Inicio","Nueva pestaña","Pestañas","Adelante","Recargar","Marcar página","Compartir"};
    private static final String[] WEB_EN = {"Back","Home","New tab","Tabs","Forward","Reload","Bookmark","Share"};
    private static final String[] HOME_LABELS = {"Marcar página","Compartir","Nueva pestaña","Pestañas","Modo privado"};
    private static final String[] HOME_EN = {"Bookmark","Share","New tab","Tabs","Private mode"};
    private static final String[] WEB_ICONS = {"back","home","plus","tab","forward","arrow_clockwise","bookmark","share_android"};
    private static final String[] HOME_ICONS = {"bookmark","share_android","plus","tab","private_mode"};
    private static final String[] EXTRA = {"Downloads","History","BookmarkLibrary","Quit"};
    private static final String[] EXTRA_ES = {"Descargas","Historial","Marcadores","Salir"};
    private static final String[] EXTRA_EN = {"Downloads","History","Bookmarks","Quit"};
    private static final String[] EXTRA_ICONS = {"download","history","bookmark_tray_fill","power"};
    private static final String FENIX = "org.mozilla.fenix.";
    private static final String TOOLBAR = PREFIX + "browser.toolbar.";
    private static final String QUIT_PANEL = "app.template.extension.firefoxquit.ExitPanel";
    private static WeakReference<Activity> activity = new WeakReference<>(null);
    private static WeakReference<Dialog> open = new WeakReference<>(null);
    private static Object editorEvent;
    private static final Function0<Boolean> VISIBLE = () -> true;

    private ToolbarEditor() {}

    public static void bind(Activity current) {
        activity = new WeakReference<>(current);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    private static String key(boolean home) { return home ? "home" : "web"; }
    private static String[] baseOptions(boolean home) { return home ? HOME : WEB; }
    private static boolean quitAvailable(Activity host) {
        if (host == null) return false;
        try {
            Class<?> type = Class.forName(QUIT_PANEL, false, host.getClassLoader());
            type.getMethod("openFromToolbar", Activity.class, Object.class, boolean.class);
            return Boolean.TRUE.equals(type.getMethod("toolbarAvailable", Activity.class).invoke(null, host));
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return false;
        }
    }

    private static String[] options(boolean home) {
        String[] base = baseOptions(home);
        int extra = quitAvailable(activity.get()) ? EXTRA.length : EXTRA.length - 1;
        String[] result = Arrays.copyOf(base, base.length + extra);
        System.arraycopy(EXTRA, 0, result, base.length, extra);
        return result;
    }

    private static String[] canonical(String input, boolean home) {
        String[] selected = input == null ? new String[0] : input.split(",", -1);
        String[] result = new String[4];
        List<String> all = Arrays.asList(options(home));
        java.util.HashSet<String> used = new java.util.HashSet<>();
        if (selected.length == 4) {
            for (int i = 0; i < 4; i++) {
                if (all.contains(selected[i]) && used.add(selected[i])) result[i] = selected[i];
            }
        }
        // Preserve the other three saved actions if an optional patch is later turned off.
        for (int i = 0; i < 4; i++) if (result[i] == null) {
            for (String id : baseOptions(home)) if (used.add(id)) { result[i] = id; break; }
        }
        return result;
    }

    public static List<?> webActions(List<?> original) { return choose(original, false); }
    public static List<?> homeActions(List<?> original) { return choose(original, true); }

    private static List<?> choose(List<?> original, boolean home) {
        Activity host = activity.get();
        if (host == null || original.size() != 5) return original;
        SharedPreferences p = prefs(host);
        String saved = p.getString(key(home), null);
        // Keep stock layout until the user actually saves a profile.
        if (saved == null) return original;
        try {
            Object menu = original.get(4);
            Class<?> config = menu.getClass();
            Field type = config.getField("action");
            Field visible = config.getField("isVisible");
            Object fixed = type.get(menu);
            if (!(fixed instanceof Enum<?>) || !"Menu".equals(((Enum<?>) fixed).name()) ||
                !Boolean.TRUE.equals(((Function0<?>) visible.get(menu)).invoke())) return original;
            Class<?> action = type.getType();
            Constructor<?> constructor = home
                ? config.getConstructor(action, Function0.class)
                : config.getConstructor(action, boolean.class, Function0.class);
            ArrayList<Object> result = new ArrayList<>();
            for (String id : canonical(saved, home)) {
                Object found = null;
                // Keep the native action/state for bookmarking, including EditBookmark when already saved.
                if (!home && id.equals("Bookmark")) {
                    for (Object candidate : original) {
                        Object selected = type.get(candidate);
                        if (selected instanceof Enum<?> && "EditBookmark".equals(((Enum<?>) selected).name())) {
                            found = selected;
                        }
                    }
                }
                if (found == null) {
                    String nativeId = Arrays.asList(EXTRA).contains(id) ? "NewTab" : id;
                    found = action.getField(nativeId).get(null);
                }
                result.add(home ? constructor.newInstance(found, VISIBLE)
                    : constructor.newInstance(found, false, VISIBLE));
            }
            result.add(menu);
            return result;
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(TAG, "Unchanged toolbar: incompatible native configuration", e);
            return original;
        }
    }

    public static Serializable webButtons(Serializable original) { return extraButtons(original, false); }
    public static Serializable homeButtons(Serializable original) { return extraButtons(original, true); }

    /**
     * Replace only the explicitly selected new slots, using Firefox's own native ActionButton.
     * Returning a placeholder (New Tab) on a creation error would misrepresent the saved action,
     * so leave only that failing custom slot empty rather than perform the wrong navigation.
     */
    private static Serializable extraButtons(Serializable original, boolean home) {
        Activity host = activity.get();
        if (host == null || !(original instanceof List<?>)) return original;
        List<?> stock = (List<?>) original;
        String saved = prefs(host).getString(key(home), null);
        if (stock.size() != 5 || saved == null) return original;
        String[] values = canonical(saved, home);
        ArrayList<Object> result = new ArrayList<>(stock);
        for (int i = 3; i >= 0; i--) {
            int id = Arrays.asList(EXTRA).indexOf(values[i]);
            if (id < 0) continue;
            try {
                // Home renders its native NewTab placeholder as a chip rather than as an
                // ActionButton. The replacement always uses the regular enabled native state.
                Class<?> button = host.getClassLoader().loadClass(TOOLBAR + "concept.Action$ActionButton");
                Class<?> interaction = host.getClassLoader().loadClass(TOOLBAR + "store.BrowserToolbarInteraction");
                Class<?> event = host.getClassLoader().loadClass(TOOLBAR + "store.BrowserToolbarInteraction$BrowserToolbarEvent");
                Class<?> state = host.getClassLoader().loadClass(TOOLBAR + "concept.Action$ActionButton$State");
                Object click = Proxy.newProxyInstance(host.getClassLoader(), new Class<?>[]{event},
                    new ExtraAction(id, home));
                String title = (es(host) ? EXTRA_ES : EXTRA_EN)[id];
                Drawable icon = actionIcon(host, EXTRA_ICONS[id]);
                if (icon == null) throw new IllegalStateException("Toolbar icon unavailable");
                Object replacement = button.getConstructor(Drawable.class, boolean.class, String.class, state,
                    boolean.class, interaction, interaction, String.class).newInstance(icon,
                    true, title, state.getField("DEFAULT").get(null), false, click, null,
                    "morphe-toolbar-" + EXTRA[id].toLowerCase(java.util.Locale.ROOT));
                result.set(i, replacement);
            } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
                Log.w(TAG, "Omitting incompatible toolbar shortcut", error);
                result.remove(i);
            }
        }
        return result;
    }

    private static final class ExtraAction implements InvocationHandler {
        final int id;
        final boolean home;
        ExtraAction(int id, boolean home) { this.id = id; this.home = home; }
        @Override public Object invoke(Object proxy, Method method, Object[] args) {
            switch (method.getName()) {
                case "equals": return proxy == args[0];
                case "hashCode": return System.identityHashCode(proxy);
                case "toString": return "MorpheToolbar:" + EXTRA[id];
                default: throw new UnsupportedOperationException(method.getName());
            }
        }
    }

    /** Called before the stock Redux middleware sees the optional click. */
    public static Unit dispatchExtra(Object middleware, Object action) {
        if (action == null || !Proxy.isProxyClass(action.getClass())) return null;
        InvocationHandler h = Proxy.getInvocationHandler(action);
        if (!(h instanceof ExtraAction)) return null;
        ExtraAction extra = (ExtraAction) h;
        Activity host = activity.get();
        if (host != null) host.runOnUiThread(() -> openExtra(host, middleware, extra));
        return Unit.INSTANCE;
    }

    private static void openExtra(Activity host, Object middleware, ExtraAction extra) {
        if (host != activity.get() || host.isFinishing() || host.isDestroyed()) return;
        try {
            ClassLoader l = host.getClassLoader();
            Field navigator = middleware.getClass().getDeclaredField("navController");
            navigator.setAccessible(true);
            Object nav = navigator.get(middleware);
            if (nav == null) return;
            if (extra.id == 3) {
                if (!quitAvailable(host)) return;
                Class.forName(QUIT_PANEL, false, l)
                    .getMethod("openFromToolbar", Activity.class, Object.class, boolean.class)
                    .invoke(null, host, nav, extra.home);
                return;
            }
            Object directions;
            if (extra.id == 2) {
                Class<?> roots = l.loadClass("mozilla.appservices.places.BookmarkRoot");
                Object mobile = roots.getField("Mobile").get(null);
                String id = (String) roots.getMethod("getId").invoke(mobile);
                directions = l.loadClass(FENIX + "NavGraphDirections$ActionGlobalBookmarkFragment")
                    .getConstructor(String.class).newInstance(id);
            } else {
                String dest = extra.id == 0 ? "action_global_downloadsFragment" : "action_global_historyFragment";
                int id = host.getResources().getIdentifier(dest, "id", host.getPackageName());
                if (id == 0) throw new IllegalStateException("Firefox library destination unavailable");
                directions = l.loadClass("androidx.navigation.ActionOnlyNavDirections").getConstructor(int.class).newInstance(id);
            }
            l.loadClass("androidx.navigation.NavController").getMethod("navigate",
                l.loadClass("androidx.navigation.NavDirections")).invoke(nav, directions);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError error) {
            Log.w(TAG, "Could not open Firefox toolbar shortcut", error);
        }
    }

    private static boolean es(Context context) {
        return "es".equals(context.getResources().getConfiguration().getLocales().get(0).getLanguage());
    }

    public static List<?> withEditor(Object stock) {
        Activity host = activity.get();
        if (host == null) return Collections.singletonList(stock);
        try {
            ClassLoader l = stock.getClass().getClassLoader();
            if (editorEvent == null) {
                Class<?> eventType = l.loadClass(MENU + "store.MenuEvent");
                editorEvent = Proxy.newProxyInstance(l, new Class<?>[]{eventType}, (proxy, method, args) -> {
                    if (method.getName().equals("equals")) return proxy == args[0];
                    if (method.getName().equals("hashCode")) return System.identityHashCode(proxy);
                    if (method.getName().equals("toString")) return "MorpheEditBottomToolbar";
                    throw new UnsupportedOperationException(method.getName());
                });
            }
            Object string = l.loadClass(BASE + "$String").getConstructor(String.class)
                .newInstance(es(host) ? "Editar barra inferior" : "Edit bottom toolbar");
            Class<?> titleType = l.loadClass(MENU + "data.MenuItemTitle");
            Object title = titleType.getConstructor(l.loadClass(BASE)).newInstance(string);
            Class<?> iconType = l.loadClass(MENU + "ui.MenuItemIcon");
            int id = iconId(host, "edit");
            Object icon = l.loadClass(MENU + "ui.MenuItemIconRes").getConstructor(int.class, boolean.class)
                .newInstance(id, false);
            Constructor<?> ctor = stock.getClass().getConstructor(titleType,
                l.loadClass(MENU + "store.MenuEvent"), l.loadClass(MENU + "data.MenuItemSummary"),
                iconType, l.loadClass(MENU + "data.MenuItemBadge"), l.loadClass(MENU + "data.MenuItemActionButton"),
                Integer.class, l.loadClass(MENU + "ui.MenuItemState"), int.class);
            Object custom = ctor.newInstance(title, editorEvent, null, icon, null, null, null, null, 8124);
            return Arrays.asList(custom, stock);
        } catch (ReflectiveOperationException | RuntimeException e) {
            Log.w(TAG, "Could not add toolbar editor to menu", e);
            return Collections.singletonList(stock);
        }
    }

    public static boolean isEditor(Object event) { return event != null && event == editorEvent; }

    public static boolean openEditor(Object event, Object menuHost) {
        if (!isEditor(event)) return false;
        Activity host = activity.get();
        if (host != null) host.runOnUiThread(() -> {
            try {
                menuHost.getClass().getMethod("dismiss").invoke(menuHost);
                Dialog previous = open.get();
                if (previous != null && previous.isShowing()) return;
                if (host.isFinishing() || host.isDestroyed()) return;
                Dialog dlg = new Panel(host).build();
                open = new WeakReference<>(dlg);
                dlg.show();
                Window w = dlg.getWindow();
                if (w != null) {
                    int max = host.getResources().getConfiguration().screenWidthDp;
                    w.setLayout(max < 540 ? -1 : dp(host, 520), -1);
                }
            } catch (ReflectiveOperationException | RuntimeException e) {
                Log.w(TAG, "Could not open toolbar editor", e);
            }
        });
        return true;
    }

    private static boolean motionEnabled(Context host) {
        return ValueAnimator.areAnimatorsEnabled()
            && Settings.Global.getFloat(host.getContentResolver(), Settings.Global.TRANSITION_ANIMATION_SCALE, 1f) > 0f;
    }

    /**
     * Match selected Firefox OLED only in normal browsing. This check is repeated in each
     * independent extension; the actual palette lives in one optional OLED resource patch.
     */
    private static boolean useOledPanel(Activity current) {
        try {
            if (current.getResources().getIdentifier("morphe_firefox_oled_surface", "color",
                current.getPackageName()) == 0) return false;
            if (!current.getSharedPreferences("fenix_preferences", Context.MODE_PRIVATE)
                .getBoolean("pref_key_oled_theme", false)) return false;
            Object manager = current.getClass().getMethod("getBrowsingModeManager").invoke(current);
            if (manager == null) return false;
            Object mode = manager.getClass().getMethod("getMode").invoke(manager);
            return mode instanceof Enum<?> && "Normal".equals(((Enum<?>) mode).name());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError unavailable) {
            return false;
        }
    }

    private static int dp(Context host, int n) {
        return Math.round(n * host.getResources().getDisplayMetrics().density);
    }

    private static int iconId(Context host, String name) {
        return host.getResources().getIdentifier("mozac_ic_" + name + "_24", "drawable", host.getPackageName());
    }

    private static Drawable actionIcon(Context host, String name) {
        if ("power".equals(name)) return new PowerIcon(dp(host,24));
        int id = iconId(host, name);
        return id == 0 ? null : host.getDrawable(id);
    }

    /** Power symbol for Quit, drawn locally so the picker and native toolbar match. */
    private static final class PowerIcon extends Drawable {
        final int size;
        final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        PowerIcon(int size) {
            this.size = size;
            paint.setColor(Color.BLACK);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(1.9f);
            paint.setStrokeCap(Paint.Cap.ROUND);
        }
        @Override public void draw(Canvas canvas) {
            int state = canvas.save();
            canvas.translate(getBounds().left, getBounds().top);
            canvas.scale(getBounds().width()/24f, getBounds().height()/24f);
            canvas.drawArc(new RectF(4f,5.6f,20f,21.6f), -47f, 274f, false, paint);
            canvas.drawLine(12f,3.4f,12f,11.4f,paint);
            canvas.restoreToCount(state);
        }
        void setGlyphColor(int color) { paint.setColor(color); invalidateSelf(); }
        @Override public void setAlpha(int alpha) { paint.setAlpha(alpha); invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter filter) { paint.setColorFilter(filter); invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        @Override public int getIntrinsicWidth() { return size; }
        @Override public int getIntrinsicHeight() { return size; }
    }

    private static final class Panel {
        final Activity host;
        final boolean es, oled;
        final int bg, tile, text, muted, accent, onAccent, border, selected;
        final String[][] drafts = new String[2][];
        final boolean[] touched = new boolean[2];
        final Button[] profileButtons = new Button[2];
        final LinearLayout[] previewSlots = new LinearLayout[5];
        final Interpolator easing;
        Dialog dialog;
        LinearLayout content, controls, preview, palette;
        int screen, active;

        Panel(Activity host) {
            this.host = host;
            es = es(host);
            oled = useOledPanel(host);
            easing = AnimationUtils.loadInterpolator(host, android.R.interpolator.fast_out_slow_in);
            bg = color("surface", 0xfffaf9ff);
            tile = color("surface_container_low", 0xfff0eff5);
            text = color("on_surface", 0xff201a2a);
            muted = color("on_surface_variant", 0xff57505f);
            accent = color("primary", 0xff6332ab);
            onAccent = color("on_primary", Color.WHITE);
            border = color("outline_variant", 0xffded8e7);
            selected = color("surface_container_selected", 0xffe6dcfc);
            for (int i = 0; i < drafts.length; i++) {
                drafts[i] = canonical(prefs(host).getString(key(i == 1), null), i == 1);
            }
        }

        int color(String name, int fallback) {
            if (oled) {
                int token = host.getResources().getIdentifier("morphe_firefox_oled_" + name,
                    "color", host.getPackageName());
                if (token != 0) return host.getColor(token);
            }
            boolean priv = (host.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0;
            int id = host.getResources().getIdentifier("fx_mobile_" + (priv ? "private_" : "") + name,
                                                     "color", host.getPackageName());
            return id == 0 ? fallback : host.getColor(id);
        }

        Dialog build() {
            dialog = new Dialog(host);
            dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
            Window w = dialog.getWindow();
            if (w != null) {
                w.setBackgroundDrawable(new ColorDrawable(bg));
                // Firefox's own activity/window fade: fade_in and fade_out, both 250ms
                // in the Firefox 161.0.1 resource table. The framework owns dismissal.
                int firefoxFade = host.getResources().getIdentifier("WindowAnimationTransition",
                    "style", host.getPackageName());
                if (firefoxFade != 0 || !motionEnabled(host))
                    w.setWindowAnimations(motionEnabled(host) ? firefoxFade : 0);
                if ((host.getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) != 0) {
                    w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
                }
            }
            ScrollView scroll = new ScrollView(host);
            scroll.setFillViewport(true);
            content = column();
            content.setPadding(dp(host,20), dp(host,20), dp(host,20), dp(host,20));
            scroll.addView(content, new ScrollView.LayoutParams(-1,-2));
            TextView title = label(es ? "Editar barra inferior" : "Edit bottom toolbar", 26, text, true);
            if (android.os.Build.VERSION.SDK_INT >= 28) title.setAccessibilityHeading(true);
            put(content,title,0);
            controls = row();
            put(content, controls, 16);
            preview = row();
            preview.setBackground(shape(tile,border,16));
            preview.setPadding(dp(host,3),dp(host,4),dp(host,3),dp(host,4));
            put(content, preview, 18);
            put(content, label(es ? "Arrastra una función a la barra o toca un hueco y elige qué poner."
                : "Drag an action onto the toolbar, or tap a slot and choose an action.", 14, muted, false), 12);
            put(content, label(es ? "Funciones disponibles" : "Available actions", 17, text, true), 18);
            palette = column();
            put(content,palette,8);
            Button reset = button(es ? "Restablecer esta barra" : "Reset this toolbar", accent,bg,0);
            reset.setOnClickListener(v -> {
                drafts[screen] = Arrays.copyOf(options(screen == 1), 4);
                touched[screen] = true;
                active = 0;
                refreshPreview();
            });
            put(content, reset, 8);
            LinearLayout foot = row();
            Button cancel = button(es ? "Cancelar" : "Cancel", accent, bg, border);
            Button save = button(es ? "Guardar" : "Save", onAccent, accent, 0);
            cancel.setOnClickListener(v -> dialog.dismiss());
            save.setOnClickListener(v -> {
                SharedPreferences.Editor edit = prefs(host).edit();
                boolean changed = false;
                for (int i = 0; i < drafts.length; i++) if (touched[i]) {
                    edit.putString(key(i == 1), String.join(",",drafts[i]));
                    changed = true;
                }
                if (changed) edit.apply();
                dialog.dismiss();
                if (changed) {
                    Toast.makeText(host, es ? "Barra guardada" : "Toolbar saved", Toast.LENGTH_SHORT).show();
                    host.recreate();
                }
            });
            weight(foot,cancel);weight(foot,save);
            put(content,foot,14);
            dialog.setContentView(scroll);
            dialog.setOnDismissListener(ignored -> stopMotion());
            buildProfileButtons();
            buildPreview();
            renderProfile();
            return dialog;
        }

        private void buildProfileButtons() {
            for (int i = 0; i < profileButtons.length; i++) {
                final int index = i;
                Button b = button(i == 0 ? (es ? "En páginas web" : "On web pages")
                                         : (es ? "En el inicio" : "On home"), accent, bg, border);
                b.setOnClickListener(v -> switchProfile(index));
                profileButtons[i] = b;
                weight(controls,b);
            }
        }

        private void renderProfile() {
            for (int i = 0; i < profileButtons.length; i++) {
                Button b = profileButtons[i];
                boolean selectedProfile = screen == i;
                b.setSelected(selectedProfile);
                b.setTextColor(selectedProfile ? onAccent : accent);
                b.setBackground(ripple(selectedProfile ? accent : bg, border));
            }
            refreshPreview();
            refreshPalette();
        }

        private String[] profileLabels(String[] ids, boolean home) {
            String[] base = home ? (es ? HOME_LABELS : HOME_EN) : (es ? WEB_LABELS : WEB_EN);
            String[] labels = Arrays.copyOf(base, ids.length);
            System.arraycopy(es ? EXTRA_ES : EXTRA_EN, 0, labels, base.length, ids.length - base.length);
            return labels;
        }

        private String[] profileIcons(String[] ids, boolean home) {
            String[] base = home ? HOME_ICONS : WEB_ICONS;
            String[] icons = Arrays.copyOf(base, ids.length);
            System.arraycopy(EXTRA_ICONS, 0, icons, base.length, ids.length - base.length);
            return icons;
        }

        private void buildPreview() {
            for (int i = 0; i < previewSlots.length; i++) {
                final int slot = i;
                final boolean fixed = slot == 4;
                LinearLayout item = chip("", "settings", false);
                previewSlots[i] = item;
                if (!fixed) {
                    item.setOnClickListener(v -> {
                        if (active == slot) return;
                        active = slot;
                        refreshPreview();
                    });
                    item.setOnLongClickListener(v -> drag(v, drafts[screen][slot]));
                    item.setOnDragListener((v,e) -> {
                        if (e.getAction() == DragEvent.ACTION_DRAG_STARTED)
                            return e.getLocalState() instanceof String &&
                                   Arrays.asList(options(screen == 1)).contains((String)e.getLocalState());
                        if (e.getAction() == DragEvent.ACTION_DRAG_ENTERED)
                            v.setAlpha(.75f);
                        if (e.getAction() == DragEvent.ACTION_DRAG_EXITED ||
                            e.getAction() == DragEvent.ACTION_DRAG_ENDED) v.setAlpha(1f);
                        if (e.getAction() == DragEvent.ACTION_DROP) {
                            v.setAlpha(1f);
                            set(slot,(String)e.getLocalState());
                            return true;
                        }
                        return true;
                    });
                }
                weight(preview,item);
            }
        }

        private void refreshPreview() {
            boolean home = screen == 1;
            String[] ids = options(home);
            String[] labels = profileLabels(ids, home);
            String[] icons = profileIcons(ids, home);
            for (int i = 0; i < previewSlots.length; i++) {
                boolean fixed = i == 4;
                int index = fixed ? -1 : Arrays.asList(ids).indexOf(drafts[screen][i]);
                String title = fixed ? (es ? "Menú" : "Menu") : index < 0 ? "" : labels[index];
                String icon = fixed ? "ellipsis_horizontal" : index < 0 ? "settings" : icons[index];
                LinearLayout item = previewSlots[i];
                boolean selectedSlot = !fixed && i == active;
                bindChip(item,title,icon,selectedSlot);
                item.setSelected(selectedSlot);
                item.setContentDescription(fixed ? title + (es ? ", fijo" : ", fixed")
                    : (es ? "Puesto " : "Slot ") + (i+1) + ", " + title);
            }
        }

        private void refreshPalette() {
            boolean home = screen == 1;
            String[] ids = options(home);
            String[] labels = profileLabels(ids,home);
            String[] icons = profileIcons(ids,home);
            palette.removeAllViews();
            for (int i = 0; i < ids.length; i += 3) {
                LinearLayout r = row();
                for (int k = i; k < i+3; k++) {
                    if (k >= ids.length) { r.addView(new View(host), new LinearLayout.LayoutParams(0,0,1)); continue; }
                    final String id = ids[k];
                    LinearLayout chip = chip(labels[k], icons[k], false);
                    chip.setOnClickListener(v -> set(active,id));
                    chip.setOnLongClickListener(v -> drag(v,id));
                    weight(r, chip);
                }
                put(palette,r,5);
            }
        }

        boolean drag(View view, String id) {
            return view.startDragAndDrop(ClipData.newPlainText("toolbar",id), new View.DragShadowBuilder(view), id, 0);
        }

        private void switchProfile(int index) {
            if (index == screen) return;
            int direction = index > screen ? 1 : -1;
            if (content.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) direction = -direction;
            stopMotion();
            screen = index;
            active = 0;
            renderProfile();
            // The Firefox navigation graph uses a horizontal slide/fade for changing screens.
            // These are adjacent modes within one screen, so keep the travel to 8dp.
            animateProfile(preview, direction);
            animateProfile(palette, direction);
        }

        private void animateProfile(View view, int direction) {
            if (!motionEnabled(host) || !view.isAttachedToWindow()) return;
            view.setTranslationX(dp(host,8) * direction);
            view.setAlpha(.82f);
            view.animate().translationX(0f).alpha(1f).setDuration(220).setInterpolator(easing).start();
        }

        private void stopMotion() {
            if (preview == null || palette == null) return;
            normalize(preview);
            normalize(palette);
            for (LinearLayout slot : previewSlots) if (slot != null) {
                slot.setAlpha(1f);
                for (int i = 0; i < slot.getChildCount(); i++) normalize(slot.getChildAt(i));
            }
        }

        private void normalize(View view) {
            view.animate().cancel();
            view.setAlpha(1f);
            view.setTranslationX(0f);
            view.setScaleX(1f);
            view.setScaleY(1f);
        }

        void set(int slot, String id) {
            if (slot < 0 || slot >= 4 || !Arrays.asList(options(screen == 1)).contains(id)) return;
            String[] values = drafts[screen];
            int old = Arrays.asList(values).indexOf(id);
            if (old == slot) return;
            if (old >= 0) values[old] = values[slot];
            values[slot] = id;
            active = slot;
            touched[screen] = true;
            refreshPreview();
            int feedback = android.os.Build.VERSION.SDK_INT >= 34
                ? HapticFeedbackConstants.SEGMENT_TICK : HapticFeedbackConstants.CLOCK_TICK;
            previewSlots[slot].performHapticFeedback(feedback);
            int direction = old < 0 ? 0 : (old > slot ? 1 : -1);
            if (content.getLayoutDirection() == View.LAYOUT_DIRECTION_RTL) direction = -direction;
            pulseSlot(previewSlots[slot],direction);
            if (old >= 0) pulseSlot(previewSlots[old],-direction);
        }

        private void pulseSlot(LinearLayout slot, int direction) {
            if (!motionEnabled(host) || !slot.isAttachedToWindow()) return;
            // Keep the drop target and focused view stationary; only move its art and label.
            for (int i = 0; i < slot.getChildCount(); i++) {
                View art = slot.getChildAt(i);
                normalize(art);
                art.setTranslationX(dp(host,6) * direction);
                art.setAlpha(.78f);
                art.setScaleX(.96f);
                art.setScaleY(.96f);
                art.animate().translationX(0f).alpha(1f).scaleX(1f).scaleY(1f)
                    .setDuration(160).setInterpolator(easing).start();
            }
        }

        LinearLayout chip(String name, String icon, boolean highlight) {
            LinearLayout c = column();
            c.setMinimumHeight(dp(host,64));
            c.setPadding(dp(host,3),dp(host,7),dp(host,3),dp(host,7));
            c.setGravity(Gravity.CENTER_HORIZONTAL);
            ImageView image = new ImageView(host);
            c.addView(image,new LinearLayout.LayoutParams(dp(host,24),dp(host,24)));
            TextView l = label(name,11,text,true);
            l.setGravity(Gravity.CENTER);
            put(c,l,4);
            c.setFocusable(true);
            l.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            image.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            bindChip(c,name,icon,highlight);
            return c;
        }

        private void bindChip(LinearLayout chip, String name, String icon, boolean highlight) {
            ImageView image = (ImageView)chip.getChildAt(0);
            Drawable drawable = actionIcon(host,icon);
            if (drawable == null) drawable = actionIcon(host,"settings");
            int glyphColor = highlight ? accent : text;
            if (drawable instanceof PowerIcon) ((PowerIcon) drawable).setGlyphColor(glyphColor);
            image.setImageDrawable(drawable);
            image.setImageTintList(ColorStateList.valueOf(glyphColor));
            ((TextView)chip.getChildAt(1)).setText(name);
            chip.setBackground(ripple(highlight ? selected : tile, highlight ? accent : 0));
            chip.setContentDescription(name);
        }

        LinearLayout column() { LinearLayout l = new LinearLayout(host); l.setOrientation(1); return l; }
        LinearLayout row() { LinearLayout l = new LinearLayout(host); l.setOrientation(0); return l; }
        void put(LinearLayout into,View v,int gap) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1,-2);
            p.topMargin = dp(host,gap);
            into.addView(v,p);
        }
        void weight(LinearLayout into,View v) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,-2,1);
            p.setMarginStart(dp(host,2));
            p.setMarginEnd(dp(host,2));
            into.addView(v,p);
        }
        TextView label(String name, int size, int tint, boolean medium) {
            TextView t = new TextView(host);
            t.setText(name);t.setTextColor(tint);t.setTextSize(size);
            if (medium) t.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
            return t;
        }
        Button button(String name,int ink,int fill,int stroke) {
            Button b = new Button(host);b.setText(name);b.setTextColor(ink);b.setTextSize(14);
            b.setAllCaps(false);b.setStateListAnimator(null);b.setBackgroundTintList(null);
            b.setPadding(dp(host,6),dp(host,8),dp(host,6),dp(host,8));
            b.setMinHeight(dp(host,48));b.setMinimumHeight(dp(host,48));
            b.setBackground(ripple(fill,stroke));return b;
        }
        GradientDrawable shape(int fill,int outline,int radius) {
            GradientDrawable d = new GradientDrawable();d.setColor(fill);d.setCornerRadius(dp(host,radius));
            if (outline != 0) d.setStroke(dp(host,1),outline);return d;
        }
        RippleDrawable ripple(int fill,int outline) {
            return new RippleDrawable(ColorStateList.valueOf((accent & 0x00ffffff) | 0x29000000),
                                      shape(fill,outline,13),shape(Color.WHITE,0,13));
        }
    }
}
