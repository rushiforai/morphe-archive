package app.mcpengu.extension.sbrdevtools;

import android.app.Activity;
import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Registers the "Developer tools" click into AppMenuHandler.mMap - the single dispatch map
 * both the More menu (ToolsMenu.onOptionsItemSelected -> AppMenu.performMenuItem) and the
 * toolbar buttons (ToolbarEventHandler.performToolbarButtonClick -> AppMenu.performMenuItem)
 * consult. The menu ROW itself is no longer injected here: {@link #addToMenuModel} adds it
 * to Samsung's CustomizeMenuModel, so it is a first-class citizen of "Layout and menus"
 * (draggable to the toolbar, hideable, reorderable, persisted by Samsung itself).
 *
 * Same injection point the removed Extensions row used: the tail of
 * MoreMenuHandler.updateMenuItems(), right after onPrepareOptionsMenu ran on the fully
 * populated Menu. The click tags the current tab with a random marker (so DevTools can tell
 * apart tabs showing the same URL) and hands over to {@link DevTools}.
 */
public final class DevToolsMenuIntegrator {
    static final int DEVTOOLS_ID = 0x53424454; // 'SBDT'
    /** The resource name CustomizeMenuHelper persistence maps DEVTOOLS_ID to (patch hooks). */
    static final String RESOURCE_NAME = "sbx_devtools";
    private static final String TAG = "app.mcpengu.sbdt";
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final ConcurrentHashMap<String, Field> FIELD_CACHE = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<String, Method> METHOD_CACHE = new ConcurrentHashMap<>();
    private static volatile Method mLastTrackedActivity;

    private DevToolsMenuIntegrator() { }

    /** Called from the injected hook; all reflection failures are swallowed. */
    public static void inject(Object moreMenuHandler) {
        try {
            Object contextObj = field(moreMenuHandler, "mContext");
            if (!(contextObj instanceof Activity)) return;
            Activity activity = (Activity) contextObj;
            registerClick(moreMenuHandler, activity);
        } catch (Throwable t) {
            Log.i(TAG, "menu: inject failed: " + t);
        }
    }

    /**
     * Called from the injected hook on CustomizeMenuModel.menuInflate() - after
     * updateMenuItems() (which only touches known ids) and migrateV29MenuIfNeeded() (which
     * would save the item unchecked), before updateMenuLists() (which builds the More-menu
     * and toolbar lists and, for users who already customized, persists new items via
     * updateNewItemIfNeeded). The item lands in Samsung's secondary_menu_group, the default
     * tail of the More menu's secondary section and an available item in both customize
     * screens. menuInflate() starts with mMenu.clear(), so re-adding is idempotent per call.
     */
    public static void addToMenuModel(Object customizeMenuModel) {
        try {
            Object menuObj = field(customizeMenuModel, "mMenu");
            if (!(menuObj instanceof Menu)) return;
            Menu menu = (Menu) menuObj;
            if (menu.findItem(DEVTOOLS_ID) != null) return;
            Object activityObj = field(customizeMenuModel, "mActivity");
            if (!(activityObj instanceof Activity)) return;
            Activity activity = (Activity) activityObj;
            int group = activity.getResources().getIdentifier(
                    "secondary_menu_group", "id", activity.getPackageName());
            if (group == 0) {
                Log.i(TAG, "menu: secondary_menu_group not found, model item not added");
                return;
            }
            MenuItem item = menu.add(group, DEVTOOLS_ID, Menu.NONE, "Developer tools");
            item.setCheckable(true);
            item.setChecked(true);
            item.setVisible(true);
            item.setIcon(new CodeIcon(activity));
            Log.i(TAG, "menu: added to CustomizeMenuModel (group " + group + ")");
        } catch (Throwable t) {
            Log.i(TAG, "menu: addToMenuModel failed: " + t);
        }
    }

    /**
     * Called from the injected prologue of ToolbarEventHandler.performToolbarButtonClick when
     * the clicked id is DEVTOOLS_ID - a Developer tools toolbar button placed via "Layout and
     * menus". Registers the same click runnable into AppMenuHandler.mMap (so the item also
     * works from the More menu on this run) and opens DevTools right away. Returns false to
     * fall through to the original body when the handler's fields cannot be walked.
     */
    public static boolean toolbarClick(Object toolbarEventHandler) {
        try {
            Object contextObj = field(toolbarEventHandler, "mContext");
            Activity activity = contextObj instanceof Activity ? (Activity) contextObj : null;
            if (activity == null) {
                // ToolbarEventHandler.mContext is typed Context; Samsung's own code falls back
                // to the tracked activity when it needs an Activity (e.g. ToolbarExtensionsManager).
                activity = lastTrackedActivity();
            }
            if (activity == null) return false;
            final Activity activityFinal = activity;
            Object appMenu = field(toolbarEventHandler, "mAppMenu");
            if (appMenu == null) return false;
            Object appMenuHandler = field(appMenu, "mAppMenuHandler");
            if (appMenuHandler == null) return false;
            Object mapObj = field(appMenuHandler, "mMap");
            if (!(mapObj instanceof HashMap)) return false;
            @SuppressWarnings("unchecked")
            HashMap<Integer, Runnable> map = (HashMap<Integer, Runnable>) mapObj;
            map.put(DEVTOOLS_ID, () -> open(activityFinal));
            open(activity);
            return true;
        } catch (Throwable t) {
            Log.i(TAG, "menu: toolbarClick failed: " + t);
            return false;
        }
    }

    /**
     * Persistence SAVE side (CustomizeMenuHelper.getItemResourceNameFromId hook): our
     * synthetic id has no resource entry, so Samsung's own lookup would throw
     * NotFoundException and return null - the item would be dropped from every saved
     * arrangement. Maps it to {@link #RESOURCE_NAME}; all other ids fall through (null).
     */
    public static String resourceNameForId(int id) {
        return id == DEVTOOLS_ID ? RESOURCE_NAME : null;
    }

    /**
     * Persistence LOAD side (CustomizeMenuHelper.getItemIdFromResourceName hook): returns
     * {@link #DEVTOOLS_ID} for the mapped name; 0 means "not ours", and the original body
     * runs (extension action-id lookup, then Resources scan).
     */
    public static int idForName(String name) {
        return RESOURCE_NAME.equals(name) ? DEVTOOLS_ID : 0;
    }

    /**
     * Toolbar click filter (ToolbarEventHandler.performToolbarButtonClick prologue): true
     * (and DevTools opened) only for our item's id; any other id falls through to Samsung's
     * dispatch untouched. Also seeds AppMenuHandler.mMap so the same click id works from the
     * More menu before any More menu was opened this run.
     */
    public static boolean isDevToolsToolbarClick(Object toolbarEventHandler, int id) {
        if (id != DEVTOOLS_ID) return false;
        return toolbarClick(toolbarEventHandler);
    }

    private static void registerClick(Object handler, Activity activity) {
        Object dispatchTarget = handler;
        Object toolsMenu = field(handler, "mMoreMenuInterface");
        if (toolsMenu != null) {
            Object appMenu = field(toolsMenu, "mMenuInterface");
            if (appMenu != null) {
                Object appMenuHandler = field(appMenu, "mAppMenuHandler");
                if (appMenuHandler != null) dispatchTarget = appMenuHandler;
            }
        }
        Object mapObj = field(dispatchTarget, "mMap");
        if (!(mapObj instanceof HashMap)) return;
        @SuppressWarnings("unchecked")
        HashMap<Integer, Runnable> map = (HashMap<Integer, Runnable>) mapObj;
        map.put(DEVTOOLS_ID, () -> open(activity));
    }

    private static Activity lastTrackedActivity() {
        try {
            Class<?> cls = Class.forName("com.sec.terrace.TerraceApplicationStatus");
            Object result = callStatic(cls, "getLastTrackedFocusedActivity");
            return result instanceof Activity ? (Activity) result : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static Object callStatic(Class<?> cls, String name) throws Exception {
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m.invoke(null);
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    private static void open(Activity activity) {
        String url = string(call(activity, "getCurrentTabUrl"));
        if (url == null) url = "";
        String mark = null;
        Object tab = call(activity, "getCurrentTab");
        if (tab != null) {
            byte[] raw = new byte[12];
            RANDOM.nextBytes(raw);
            StringBuilder hex = new StringBuilder();
            for (byte b : raw) hex.append(String.format(Locale.ROOT, "%02x", b));
            if (evaluate(tab, "document.documentElement.setAttribute('"
                    + DevTools.MARK_ATTRIBUTE + "','" + hex + "')")) {
                mark = hex.toString();
            }
        }
        Log.i(TAG, "menu: open" + (mark != null ? " (marked)" : ""));
        DevTools.open(activity, url, mark);
    }

    /** SBrowserTab.evaluateJavaScript(String, TerraceJavaScriptCallback), main world. */
    private static boolean evaluate(Object tab, String js) {
        try {
            for (Class<?> c = tab.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Method m : c.getDeclaredMethods()) {
                    Class<?>[] types = m.getParameterTypes();
                    if (!m.getName().equals("evaluateJavaScript") || types.length != 2
                            || types[0] != String.class) {
                        continue;
                    }
                    Object callback = types[1].isInterface()
                            ? Proxy.newProxyInstance(tab.getClass().getClassLoader(),
                            new Class<?>[]{types[1]}, (proxy, method, args) -> null)
                            : null;
                    m.setAccessible(true);
                    m.invoke(tab, js, callback);
                    return true;
                }
            }
        } catch (Throwable t) {
            Log.i(TAG, "menu: mark failed: " + t);
        }
        return false;
    }

    private static Object call(Object object, String name) {
        for (Class<?> c = object.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            try {
                Method m = c.getDeclaredMethod(name);
                m.setAccessible(true);
                return m.invoke(object);
            } catch (NoSuchMethodException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static String string(Object value) {
        return value instanceof CharSequence ? value.toString() : null;
    }

    private static Object field(Object holder, String name) {
        for (Class<?> c = holder.getClass(); c != null; c = c.getSuperclass()) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(holder);
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    /**
     * A "<>" glyph in the theme's icon colour, 24dp like the other menu icons. Provides a
     * real ConstantState: ToolbarButtonLayout.createButtonImpl only installs a toolbar
     * button's icon when getIcon().getConstantState() is non-null.
     */
    private static final class CodeIcon extends Drawable {
        private final Context context;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path path = new Path();
        private final int size;

        CodeIcon(Context context) {
            this.context = context;
            float density = context.getResources().getDisplayMetrics().density;
            size = Math.round(24 * density);
            int color = 0xFF757575;
            try {
                TypedArray a = context.obtainStyledAttributes(
                        new int[]{android.R.attr.colorControlNormal});
                color = a.getColor(0, color);
                a.recycle();
            } catch (Throwable ignored) {
            }
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(2 * density);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
        }

        @Override
        public ConstantState getConstantState() {
            return new CodeIconState(context);
        }

        private static final class CodeIconState extends ConstantState {
            private final Context context;

            CodeIconState(Context context) {
                this.context = context;
            }

            @Override
            public Drawable newDrawable() {
                return new CodeIcon(context);
            }

            @Override
            public Drawable newDrawable(android.content.res.Resources res) {
                return new CodeIcon(context);
            }

            @Override
            public int getChangingConfigurations() {
                return 0;
            }
        }

        @Override
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float u = b.width() / 24f;
            float x = b.left;
            float y = b.top + (b.height() - b.width()) / 2f;
            path.reset();
            path.moveTo(x + 8.5f * u, y + 6.5f * u);
            path.lineTo(x + 3f * u, y + 12f * u);
            path.lineTo(x + 8.5f * u, y + 17.5f * u);
            path.moveTo(x + 15.5f * u, y + 6.5f * u);
            path.lineTo(x + 21f * u, y + 12f * u);
            path.lineTo(x + 15.5f * u, y + 17.5f * u);
            canvas.drawPath(path, paint);
        }

        @Override
        public int getIntrinsicWidth() {
            return size;
        }

        @Override
        public int getIntrinsicHeight() {
            return size;
        }

        @Override
        public void setAlpha(int alpha) {
            paint.setAlpha(alpha);
        }

        @Override
        public void setColorFilter(ColorFilter filter) {
            paint.setColorFilter(filter);
        }

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
