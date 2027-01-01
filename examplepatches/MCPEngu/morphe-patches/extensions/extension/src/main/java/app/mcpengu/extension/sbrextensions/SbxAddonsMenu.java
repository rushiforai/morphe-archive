package app.mcpengu.extension.sbrextensions;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Outline;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewOutlineProvider;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * The Add-ons sub-menu.
 *
 * Samsung's {@code CustomizeMenuModel.updateExtensionMenuIfNeeded} appends one row per
 * installed extension (group {@code extensions_menu_group}) to the shared menu model, and
 * the More-menu popup ({@code MoreMenuHandler.updateMenuItems}) copies those rows into
 * its popup-local lists before rendering. This helper:
 *
 * <ul>
 * <li><b>stripMoreMenuExtensions</b> — removes every {@code extensions_menu_group} item
 *     from the popup-local lists right after {@code onPrepareOptionsMenu} ran and before
 *     the emptiness check counts them, SAVES the stripped rows plus the Add-ons row's
 *     puzzle icon, and keeps a weak reference to the {@code MoreMenuHandler} so its
 *     private {@code getXOffset}/{@code getYOffset} anchors can be reused. Only the
 *     popup reads these lists — the Layout-and-menus editor and the toolbar build from
 *     the model directly, so they keep every extension row.</li>
 * <li><b>onAddonsClicked</b> — hooked in {@code AppMenuMore.onExtension},
 *     the single funnel every Add-ons (action_extensions) click reaches. Opens a
 *     compact OneUI SESL floating popup styled identically to Samsung's More menu
 *     dialog (same {@code MoreMenuDialogStyle} theme, rounded corners with
 *     {@code ViewUtil.setBlurUiHighUltraThick}, same row layout and window animation),
 *     anchored at the More menu's own offsets — Gravity TOP|END in landscape/tablet
 *     top-menu mode, BOTTOM|END otherwise, mirroring
 *     {@code MoreMenuHandler.isMoreMenuOnTop}/{@code getMoreMenuAnimationStyle} — but
 *     without the URL header or the bottom navigation row. It lists ONLY the enabled
 *     user extensions (icon + title; tapping one runs
 *     {@code TerraceExtensionsManager.executeAction(id)}, which opens the extension's
 *     action popup) and a "Manage add-ons" entry (the action_extensions puzzle icon)
 *     that launches Samsung's ExtensionsActivity. With no user extensions the click
 *     falls through to the stock ExtensionsActivity launch. Rows are built from
 *     {@code TerraceExtensionsManager.getActionList()} when the runtime is up, so the
 *     sub-menu also works when the toolbar Add-ons button is tapped BEFORE the More
 *     menu was ever opened (the stripped-rows list is only filled by a More-menu
 *     build); the stripped rows remain the fallback.</li>
 * </ul>
 *
 * Samsung's {@code ExtensionContainerBottomSheet} is deliberately NOT used (reverted
 * per user request): it is a full-screen sheet with a search bar and broken internal
 * rows.
 *
 * <p>All Samsung access is reflective and failure-tolerant: any problem leaves the
 * stock behaviour intact.
 */
public final class SbxAddonsMenu {
    private static final String TAG = "app.mcpengu.sbx.ADDONS";

    private SbxAddonsMenu() { }

    /** The last popup build: handler (for the anchor offsets), stripped rows, Add-ons icon. */
    private static WeakReference<Object> sMoreMenuHandler = new WeakReference<>(null);
    private static final ArrayList<MenuItem> sStrippedRows = new ArrayList<>();
    private static Drawable sAddonsIcon;

    /** The sub-menu dialog currently showing, so a re-entry can dismiss it first. */
    private static Dialog sSubMenu;

    /** One sub-menu row: resolved title/icon/extension id, independent of the row's source. */
    private static final class ExtRow {
        final String extId;
        final CharSequence title;
        final Drawable icon;
        final int menuId; // -1 when built from the action list; re-resolves extId on click
        final boolean secretAllowed;

        ExtRow(String extId, CharSequence title, Drawable icon, int menuId,
               boolean secretAllowed) {
            this.extId = extId;
            this.title = title;
            this.icon = icon;
            this.menuId = menuId;
            this.secretAllowed = secretAllowed;
        }
    }

    // ------------------------------------------------------------------ hook 1: the strip

    /**
     * Called from the injected call in {@code MoreMenuHandler.updateMenuItems()}, after
     * Samsung's {@code onPrepareOptionsMenu} and before the lists are counted.
     *
     * @param moreMenuHandler the {@code MoreMenuHandler} instance (reads its
     *                        {@code mPrimaryMenuItems}, {@code mSecondaryMenuItems} and
     *                        {@code mToolbarRemovedMenuItems} lists)
     */
    public static void stripMoreMenuExtensions(Object moreMenuHandler) {
        try {
            Activity activity = lastTrackedActivity();
            if (activity == null) return;
            int group = id(activity, "extensions_menu_group");
            if (group == 0) {
                Log.i(TAG, "strip: extensions_menu_group id not found, popup left as-is");
                return;
            }
            // Never strip the Add-ons row itself, whatever group Samsung files it under.
            int addonsItem = id(activity, "action_extensions");
            int removed = 0;
            ArrayList<MenuItem> stripped = new ArrayList<>();
            Drawable addonsIcon = null;
            for (String f : new String[]{"mPrimaryMenuItems", "mSecondaryMenuItems",
                    "mToolbarRemovedMenuItems"}) {
                Object listObj = field(moreMenuHandler, f);
                if (!(listObj instanceof List)) continue;
                List<?> list = (List<?>) listObj;
                for (int i = list.size() - 1; i >= 0; i--) {
                    Object item = list.get(i);
                    if (!(item instanceof MenuItem)) continue;
                    MenuItem mi = (MenuItem) item;
                    if (mi.getItemId() == addonsItem) {
                        Drawable icon = mi.getIcon();
                        if (icon != null) addonsIcon = icon;
                        continue;
                    }
                    if (mi.getGroupId() == group) {
                        stripped.add(mi);
                        list.remove(i);
                        removed++;
                    }
                }
            }
            // Publish atomically-ish: the saved rows are only read on the UI thread.
            sMoreMenuHandler = new WeakReference<>(moreMenuHandler);
            sStrippedRows.clear();
            sStrippedRows.addAll(stripped);
            if (addonsIcon != null) sAddonsIcon = addonsIcon;
            Log.i(TAG, "strip: removed " + removed + " extension row(s) from the More menu");
        } catch (Throwable t) {
            Log.i(TAG, "stripMoreMenuExtensions failed: " + t);
        }
    }

    // ------------------------------------------------------------- hook 2: the sub-menu

    /**
     * Shows the compact sub-menu or opens Samsung's ExtensionsActivity directly.
     *
     * @param appMenuMore the {@code AppMenuMore} instance (its inherited
     *                    {@code mActivity} field is used; {@code mToolsMenu} is
     *                    deliberately NOT required — it is null until the More menu's
     *                    {@code onMore()} ran once, which would send every
     *                    toolbar-button-before-More-menu click to the stock activity)
     */
    public static void onAddonsClicked(Object appMenuMore) {
        try {
            Activity activity = (Activity) field(appMenuMore, "mActivity");
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                List<ExtRow> rows = userExtensionRows(activity);
                Log.i(TAG, "addons click: " + rows.size() + " user extension row(s)");
                if (!rows.isEmpty() && showSubMenu(activity, appMenuMore, sMoreMenuHandler.get(), rows)) {
                    return;
                }
            }
        } catch (Throwable t) {
            Log.i(TAG, "onAddonsClicked failed: " + t);
        }
        launchManage(appMenuMore);
    }

    /**
     * The enabled user extensions, built from the live SIX runtime's action list
     * ({@code TerraceExtensionsManager.getActionList()}) so the sub-menu works even
     * when the More menu has not been opened yet (fresh launch, toolbar button).
     * Samsung's own default extensions (install source default_ext*) are skipped and
     * so are extensions whose runtime enable state is off. Falls back to the stripped
     * More-menu rows (the last popup build) when the action list is unavailable.
     */
    private static List<ExtRow> userExtensionRows(Activity activity) {
        ArrayList<ExtRow> out = new ArrayList<>();
        List<?> actionList = extensionActionList();
        if (actionList != null && !actionList.isEmpty()) {
            for (Object item : actionList) {
                ExtRow row = rowFromActionItem(activity, item);
                if (row != null) out.add(row);
            }
            if (!out.isEmpty()) return out;
            // The action list was readable but matched nothing (all defaults/off) —
            // trust it over the possibly stale stripped rows.
            Log.i(TAG, "rows: action list produced 0 row(s), not falling back");
            return out;
        }
        Log.i(TAG, "rows: action list unavailable, using stripped More-menu rows");
        for (MenuItem mi : sStrippedRows) {
            if (mi == null) continue;
            boolean deflt = isDefaultExtension(activity, mi.getItemId());
            boolean extEnabled = isExtensionEnabled(activity, mi.getItemId());
            Log.i(TAG, "row 0x" + Integer.toHexString(mi.getItemId())
                    + " menuEnabled=" + mi.isEnabled() + " default=" + deflt
                    + " extEnabled=" + extEnabled
                    + " title=" + mi.getTitle());
            if (deflt) continue;
            if (!extEnabled) continue;
            String extId = extensionIdFor(activity, mi.getItemId());
            boolean secretAllowed = !SbxManager.isSecretMode(activity) || extId == null
                    || SbxManager.secretModeAllowed(extId);
            out.add(new ExtRow(extId, mi.getTitle(), mi.getIcon(), mi.getItemId(), secretAllowed));
        }
        return out;
    }

    /** {@code TerraceExtensionsManager.getInstance().getActionList()}, or null. */
    private static List<?> extensionActionList() {
        try {
            Class<?> tem = Class.forName(
                    "com.sec.terrace.browser.extensions.TerraceExtensionsManager");
            Object manager = tem.getMethod("getInstance").invoke(null);
            Object list = tem.getMethod("getActionList").invoke(manager);
            return list instanceof List ? (List<?>) list : null;
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * One row from an {@code ExtensionActionItem}: skipped when Samsung's own
     * (install source starting with {@code default_ext}, or
     * {@code ToolbarExtensionsManager.isDefaultExt(source)}) or when the extension is
     * disabled in the runtime. Icon comes from the item's Bitmap (preferring the
     * More-menu row's processed icon when the strip captured a matching one — it is
     * already tinted/cropped the way Samsung shows it in menus).
     */
    private static final java.util.concurrent.ConcurrentHashMap<String, Method> METHOD_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();
    private static volatile Class<?> sToolbarExtMgrClass;
    private static volatile Method sTmGetInstance;
    private static volatile Method sTmIsDefaultExt;
    private static volatile Method sTmGetActionIdFromMenuId;

    private static Method cachedMethod(Class<?> cls, String name) throws NoSuchMethodException {
        String key = cls.getName() + "#" + name;
        Method m = METHOD_CACHE.get(key);
        if (m == null) {
            m = cls.getMethod(name);
            METHOD_CACHE.putIfAbsent(key, m);
        }
        return m;
    }

    private static Object toolbarExtManager() throws Exception {
        Class<?> tm = sToolbarExtMgrClass;
        if (tm == null) {
            tm = Class.forName(
                    "com.sec.android.app.sbrowser.common.customize_toolbar.ToolbarExtensionsManager");
            sToolbarExtMgrClass = tm;
            sTmGetInstance = tm.getMethod("getInstance");
            sTmIsDefaultExt = tm.getMethod("isDefaultExt", String.class);
            sTmGetActionIdFromMenuId = tm.getMethod("getActionIdFromMenuId", int.class);
        }
        return sTmGetInstance.invoke(null);
    }

    private static ExtRow rowFromActionItem(Activity activity, Object item) {
        try {
            Class<?> itemCls = item.getClass();
            String extId = (String) cachedMethod(itemCls, "getId").invoke(item);
            if (extId == null || extId.isEmpty()) return null;
            if (!SbxManager.isEnabled(extId) && SbxManager.isInstalled(extId)) {
                Log.i(TAG, "row " + extId + ": disabled in the runtime");
                return null;
            }
            String source = (String) cachedMethod(itemCls, "getInstallSource").invoke(item);
            if (source != null && (source.startsWith("default_ext")
                    || isToolbarDefaultExt(source))) {
                Log.i(TAG, "row " + extId + ": Samsung default (source=" + source + ")");
                return null;
            }
            CharSequence title = (CharSequence) cachedMethod(itemCls, "getName").invoke(item);
            Drawable icon = strippedIconFor(activity, extId);
            if (icon == null) {
                Object bmp = cachedMethod(itemCls, "getIcon").invoke(item);
                if (bmp instanceof android.graphics.Bitmap) {
                    icon = new BitmapDrawable(activity.getResources(),
                            (android.graphics.Bitmap) bmp);
                }
            }
            if (title == null) title = extId;
            boolean secretAllowed = !SbxManager.isSecretMode(activity)
                    || SbxManager.secretModeAllowed(extId);
            return new ExtRow(extId, title, icon, -1, secretAllowed);
        } catch (Throwable t) {
            Log.i(TAG, "rowFromActionItem failed: " + t);
            return null;
        }
    }

    /** {@code ToolbarExtensionsManager.isDefaultExt(source)} — exact-equality check. */
    private static boolean isToolbarDefaultExt(String source) {
        try {
            Object manager = toolbarExtManager();
            return Boolean.TRUE.equals(sTmIsDefaultExt.invoke(manager, source));
        } catch (Throwable t) {
            return false;
        }
    }

    /** The stripped More-menu row's icon for an extension id, when one was captured. */
    private static Drawable strippedIconFor(Activity activity, String extId) {
        for (MenuItem mi : sStrippedRows) {
            if (mi == null) continue;
            if (extId.equals(extensionIdFor(activity, mi.getItemId()))) {
                Drawable icon = mi.getIcon();
                if (icon != null) return icon;
            }
        }
        return null;
    }

    /**
     * The extension id behind a More-menu row: {@code ToolbarExtensionsManager
     * .getActionIdFromMenuId(itemId)} — Samsung's own menu-id → id mapping.
     */
    private static String extensionIdFor(Activity activity, int itemId) {
        try {
            Object manager = toolbarExtManager();
            return (String) sTmGetActionIdFromMenuId.invoke(manager, itemId);
        } catch (Throwable t) {
            return null;
        }
    }

    /**
     * The extension's runtime enable state (the Add-ons switch), NOT the MenuItem's
     * row flag — Samsung leaves the stripped menu rows isEnabled()==false even for
     * extensions that are on. Checked through SbxManager (TerraceExtensionUtil
     * isExtensionEnabled); an unreadable state keeps the row (better to offer the
     * popup than to silently hide an installed extension).
     */
    private static boolean isExtensionEnabled(Activity activity, int itemId) {
        String extId = extensionIdFor(activity, itemId);
        if (extId == null) return true;
        try {
            Class<?> m = Class.forName("app.mcpengu.extension.sbrextensions.SbxManager");
            return (Boolean) m.getMethod("isEnabled", String.class).invoke(null, extId);
        } catch (Throwable t) {
            Log.i(TAG, "extEnabled check failed: " + t);
            return true;
        }
    }

    /**
     * True for Samsung's own bundled extensions. {@code ToolbarExtensionsManager
     * .getActionItemFromMenuId(itemId).getInstallSource()} names the install source;
     * anything starting with {@code default_ext} is a first-party extension. On any
     * failure the row is KEPT (shown) — the fallback list is the more useful default.
     */
    private static boolean isDefaultExtension(Activity activity, int itemId) {
        try {
            Class<?> tm = Class.forName(
                    "com.sec.android.app.sbrowser.common.customize_toolbar.ToolbarExtensionsManager");
            Object manager = tm.getMethod("getInstance").invoke(null);
            Object item = tm.getMethod("getActionItemFromMenuId", int.class)
                    .invoke(manager, itemId);
            if (item == null) {
                Log.i(TAG, "default-check 0x" + Integer.toHexString(itemId) + ": no action item");
                return false;
            }
            String source = (String) item.getClass().getMethod("getInstallSource")
                    .invoke(item);
            Log.i(TAG, "default-check 0x" + Integer.toHexString(itemId)
                    + ": source=" + source);
            return source != null && source.startsWith("default_ext");
        } catch (Throwable t) {
            Log.i(TAG, "default-check failed: " + t);
            return false;
        }
    }

    // ---------------------------------------------------------- the OneUI SESL dialog

    /**
     * The sub-menu dialog: Samsung's own AppCompat dialog subclass ({@code n.H}) under
     * the {@code MoreMenuDialogStyle} theme, the More menu's row layout and typography,
     * its rounded corners + blur, its enter/exit animation, anchored at the More
     * menu's own offsets — TOP|END in landscape/tablet top-menu mode (the More menu
     * scales out of the top-right there), BOTTOM|END otherwise, mirroring
     * {@code MoreMenuHandler.isMoreMenuOnTop} and {@code getMoreMenuAnimationStyle}.
     * No URL header, no bottom navigation row — just the extension rows and
     * "Manage add-ons".
     */
    private static boolean showSubMenu(Activity activity, Object appMenuMore,
                                       Object moreMenuHandler, List<ExtRow> rows) {
        try {
            dismissSubMenu();

            int theme = id(activity, "MoreMenuDialogStyle", "style");
            Dialog dialog = (Dialog) resolveMoreMenuDialogClass()
                    .getConstructor(Context.class, int.class)
                    .newInstance(activity, theme > 0 ? theme : 0);
            try {
                Method feature = dialog.getClass().getMethod("supportRequestWindowFeature",
                        int.class);
                feature.setAccessible(true);
                feature.invoke(dialog, 1); // FEATURE_NO_TITLE
            } catch (Throwable ignored) { }

            Window window = dialog.getWindow();
            if (window == null) return false;
            boolean onTop = isMoreMenuOnTop(activity);
            window.getAttributes().windowAnimations = animationStyle(activity, onTop);

            View outer = buildContent(activity, dialog, appMenuMore, rows);
            if (outer == null) return false;
            dialog.setContentView(outer, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
            lp.copyFrom(window.getAttributes());
            boolean rtl = activity.getResources().getConfiguration().getLayoutDirection()
                    == View.LAYOUT_DIRECTION_RTL;
            lp.gravity = (onTop ? Gravity.TOP : Gravity.BOTTOM)
                    | (rtl ? Gravity.START : Gravity.END);
            lp.width = popupWidth(activity);
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            lp.x = xOffset(moreMenuHandler, activity, onTop);
            lp.y = yOffset(moreMenuHandler, activity, onTop);
            window.setAttributes(lp);

            dialog.setOnDismissListener(d -> {
                if (sSubMenu == d) sSubMenu = null;
            });
            sSubMenu = dialog;
            dialog.show();
            Log.i(TAG, "addons sub-menu shown with " + rows.size() + " row(s), onTop=" + onTop);
            return true;
        } catch (Throwable t) {
            Log.i(TAG, "showSubMenu failed: " + t);
            return false;
        }
    }

    /**
     * Resolves Samsung's AppCompatDialog subclass used by {@code MoreMenuHandler} so
     * R8 package/name renames across browser releases (e.g. {@code n.K} -> {@code n.L}
     * in 31.0.2.63) do not break sub-menu construction.
     */
    private static Class<?> resolveMoreMenuDialogClass() {
        try {
            Class<?> mmh = Class.forName(
                    "com.sec.android.app.sbrowser.toolbar.MoreMenuHandler");
            Class<?> fieldType = mmh.getDeclaredField("mMoreMenuDialog").getType();
            if (Dialog.class.isAssignableFrom(fieldType)) {
                return fieldType;
            }
        } catch (Throwable ignored) { }
        try {
            return Class.forName("n.L");
        } catch (Throwable ignored) { }
        return Dialog.class;
    }

    /** Builds the rows + Manage add-ons entry inside a rounded, blurred container. */
    private static View buildContent(Activity activity, Dialog dialog,
                                     Object appMenuMore, List<ExtRow> rows) {
        try {
            LinearLayout outer = new LinearLayout(activity);
            outer.setOrientation(LinearLayout.VERTICAL);

            // Samsung's own corner + blur treatment (MoreMenuHandler.updateContentView).
            float radius = dimenPx(activity, "search_window_popup_radius");
            if (radius > 0) {
                final float r = radius;
                outer.setOutlineProvider(new ViewOutlineProvider() {
                    @Override
                    public void getOutline(View view, Outline outline) {
                        outline.setRoundRect(0, 0, view.getWidth(), view.getHeight(), r);
                    }
                });
                outer.setClipToOutline(true);
            }
            applyBlur(activity, outer, (int) radius);

            int rowLayout = id(activity, "more_menu_list_item_view", "layout");
            for (ExtRow row : rows) {
                if (rowLayout == 0) break;
                outer.addView(makeRow(activity, rowLayout, row.icon,
                        String.valueOf(row.title), false, row.secretAllowed, () -> {
                            dismissSubMenu();
                            dispatch(activity, row);
                        }));
            }

            // The Manage add-ons row, separated from the extension rows by a divider.
            String manage = string(activity, "extension_container_manage", "Manage add-ons");
            Drawable manageIcon = sAddonsIcon;
            if (manageIcon == null && !rows.isEmpty()) manageIcon = rows.get(0).icon;
            if (manageIcon == null) manageIcon = fallbackAddonsIcon(activity);
            if (rowLayout != 0) {
                outer.addView(makeRow(activity, rowLayout, manageIcon, manage, true, () -> {
                    dismissSubMenu();
                    launchManage(appMenuMore);
                }));
            }

            int pad = dimenPx(activity, "toolbar_option_menu_list_top_bottom_space");
            if (pad > 0) outer.setPadding(0, pad, 0, pad);
            return outer;
        } catch (Throwable t) {
            Log.i(TAG, "buildContent failed: " + t);
            return null;
        }
    }

    /**
     * The Add-ons puzzle icon when no More-menu row supplied one: Samsung's own
     * toolbar Add-ons drawable ({@code internet_ic_add_ons}, the one ButtonsManager
     * sets on the action_extensions button) tinted with the toolbar icon colour.
     */
    private static Drawable fallbackAddonsIcon(Activity activity) {
        try {
            int rid = id(activity, "internet_ic_add_ons", "drawable");
            if (rid == 0) return null;
            Drawable d = activity.getDrawable(rid);
            int tint = id(activity, "toolbar_tools_primary_icon_color", "color");
            if (d != null && tint != 0) {
                d.setTint(activity.getResources().getColor(tint, activity.getTheme()));
            }
            return d;
        } catch (Throwable t) {
            Log.i(TAG, "fallbackAddonsIcon failed: " + t);
            return null;
        }
    }

    /**
     * One More-menu row: Samsung's own {@code more_menu_list_item_view} layout, so the
     * icon/text sizing, padding and typography are exactly the popup's. Only the
     * {@code icon}, {@code text} and {@code divider} children are touched; anything the
     * layout does not have is skipped.
     */
    private static View makeRow(Activity activity, int rowLayout, Drawable icon, String text,
                                boolean divider, Runnable onClick) {
        return makeRow(activity, rowLayout, icon, text, divider, true, onClick);
    }

    private static View makeRow(Activity activity, int rowLayout, Drawable icon, String text,
                                boolean divider, boolean enabled, Runnable onClick) {
        View row = LayoutInflater.from(activity).inflate(rowLayout, null, false);
        ImageView iconView = row.findViewById(id(activity, "icon", "id"));
        TextView textView = row.findViewById(id(activity, "text", "id"));
        View dividerView = row.findViewById(id(activity, "divider", "id"));
        if (iconView != null) {
            iconView.setImageDrawable(icon);
            iconView.setAlpha(enabled ? 1.0f : 0.4f);
        }
        if (textView != null) {
            textView.setText(text);
            textView.setAlpha(enabled ? 1.0f : 0.4f);
        }
        if (dividerView != null) dividerView.setVisibility(divifier(divider));
        View container = row.findViewById(id(activity, "item_container", "id"));
        if (container == null) container = row;
        container.setOnClickListener(v -> onClick.run());
        return row;
    }

    private static int divifier(boolean visible) {
        return visible ? View.VISIBLE : View.GONE;
    }

    static void promptSecretMode(Activity activity, String extId) {
        if (activity == null || extId == null) return;
        try {
            Class<?> sixUtil = Class.forName(
                    "com.sec.android.app.sbrowser.common.extensions.SixUtil");
            try {
                sixUtil.getMethod("checkAndShowTrunOnMsgInSecretMode",
                                boolean.class, Activity.class, String.class)
                        .invoke(null, true, activity, extId);
                return;
            } catch (NoSuchMethodException ignored) {
            }
            sixUtil.getMethod("showMsgInSecretMode",
                            Activity.class, boolean.class, String.class)
                    .invoke(null, activity, true, extId);
        } catch (Throwable t) {
            Log.i(TAG, "promptSecretMode failed: " + t);
        }
    }

    /**
     * Dispatches an extension row: runs Samsung's own {@code executeAction(id)} — the
     * exact call stock More-menu rows make for extensions without a context menu
     * (MenuSettingsHelper.handleExtensionsItemClicked :L8) — which opens the
     * extension's action popup. Samsung's performMenuItem path is NOT used: for
     * extensions WITH a native context menu it needs the More-menu row's view plus
     * the delegate's render view (SixContextMenuUiHandler), neither of which the
     * sub-menu can supply. Rows built from the action list carry the extension id
     * directly; stripped More-menu rows re-resolve it from their menu id on click.
     */
    private static void dispatch(Activity activity, ExtRow row) {
        try {
            Activity host = activity != null ? activity : lastTrackedActivity();
            String extId = row.extId;
            if (extId == null && row.menuId != -1) {
                extId = extensionIdFor(host, row.menuId);
            }
            Log.i(TAG, "dispatch menuId=0x" + Integer.toHexString(row.menuId)
                    + " id=" + extId);
            if (extId == null) return;
            if (SbxManager.isSecretMode(host) && !SbxManager.secretModeAllowed(extId)) {
                promptSecretMode(host, extId);
                return;
            }
            Class<?> tem = Class.forName(
                    "com.sec.terrace.browser.extensions.TerraceExtensionsManager");
            Object manager = tem.getMethod("getInstance").invoke(null);
            manager.getClass().getMethod("executeAction", String.class).invoke(manager, extId);
            Log.i(TAG, "dispatch executeAction done");
        } catch (Throwable t) {
            Log.i(TAG, "dispatch " + row.extId + " failed: " + t);
        }
    }

    /** Manage add-ons: Samsung's own ExtensionsActivity launch on the AppMenuMore. */
    private static void launchManage(Object appMenuMore) {
        try {
            Method m = appMenuMore.getClass().getMethod("launchExtensionsActivity");
            m.setAccessible(true);
            m.invoke(appMenuMore);
        } catch (Throwable t) {
            Log.i(TAG, "launchManage failed: " + t);
        }
    }

    private static void dismissSubMenu() {
        try {
            Dialog d = sSubMenu;
            sSubMenu = null;
            if (d != null && d.isShowing()) d.dismiss();
        } catch (Throwable t) {
            Log.i(TAG, "dismissSubMenu failed: " + t);
        }
    }

    // ------------------------------------------------------------- Samsung styling

    /**
     * Landscape/tablet top-menu mode, exactly {@code MoreMenuHandler.isMoreMenuOnTop}:
     * {@code DeviceLayoutUtil.isLandscapeOrTabletStyle(Context) &&
     * DeviceLayoutUtil.isBasicLayoutType(Context)}. There the More menu anchors at
     * Gravity.TOP|END and scales out of the top-right — the sub-menu must match.
     */
    private static boolean isMoreMenuOnTop(Activity activity) {
        try {
            Class<?> c = Class.forName(
                    "com.sec.android.app.sbrowser.common.device.DeviceLayoutUtil");
            Object land = c.getMethod("isLandscapeOrTabletStyle", Context.class)
                    .invoke(null, activity);
            Object basic = c.getMethod("isBasicLayoutType", Context.class)
                    .invoke(null, activity);
            return Boolean.TRUE.equals(land) && Boolean.TRUE.equals(basic);
        } catch (Throwable t) {
            return false;
        }
    }

    /**
     * The More menu's enter/exit animation style, paired with the anchor the same way
     * {@code MoreMenuHandler.getMoreMenuAnimationStyle} pairs them: Right on LTR /
     * Left on RTL, Top in top-menu mode / Bottom otherwise.
     */
    private static int animationStyle(Activity activity, boolean onTop) {
        boolean rtl = activity.getResources().getConfiguration().getLayoutDirection()
                == View.LAYOUT_DIRECTION_RTL;
        return id(activity, "MoreMenuDialogScale"
                + (rtl ? "Left" : "Right") + (onTop ? "Top" : "Bottom"), "style");
    }

    /** Samsung's Samsung-blur treatment; a solid fallback colour when blur is off. */
    private static void applyBlur(Activity activity, View target, int radius) {
        boolean blurred = false;
        try {
            Class<?> vu = Class.forName("com.sec.android.app.sbrowser.common.utils.ViewUtil");
            Method m = vu.getMethod("setBlurUiHighUltraThick", Context.class, View.class,
                    int.class);
            m.setAccessible(true);
            blurred = Boolean.TRUE.equals(m.invoke(null, activity, target, radius));
        } catch (Throwable t) {
            Log.i(TAG, "blur invoke failed: " + t);
        }
        if (!blurred) {
            try {
                int color = id(activity, "basic_dialog_blur_background_color", "color");
                if (color != 0) {
                    target.setBackgroundColor(
                            activity.getResources().getColor(color, activity.getTheme()));
                }
            } catch (Throwable ignored) { }
        }
    }

    /** The More menu popup's width: Samsung's compact-dialog max width vs the window. */
    private static int popupWidth(Activity activity) {
        int max = dimenPx(activity, "toolbar_option_menu_compact_dialog_max_width");
        int windowWidth = activity.getResources().getDisplayMetrics().widthPixels;
        try {
            Class<?> vu = Class.forName("com.sec.android.app.sbrowser.common.utils.ViewUtil");
            Integer w = (Integer) vu.getMethod("getWindowWidth", Context.class)
                    .invoke(null, activity);
            if (w != null) windowWidth = w;
        } catch (Throwable ignored) { }
        return Math.min(max, windowWidth);
    }

    /**
     * The More menu's own anchor offsets, read from the live MoreMenuHandler's private
     * getXOffset/getYOffset so the sub-menu sits exactly where the popup it replaces
     * sits (they already branch per layout type). Computed from Samsung's dimens when
     * no handler was captured (the More menu has not been opened yet): the
     * landscape/tablet top-menu branch of {@code MoreMenuHandler.getYOffset} for onTop
     * (x_offset_tablet / 0-in-landscape-view / horizontal_margin_port and
     * y_offset_land on phone landscape / y_offset_tablet otherwise), the compact
     * bottom branch otherwise.
     */
    private static int xOffset(Object moreMenuHandler, Activity activity, boolean onTop) {
        if (onTop) {
            Integer handler = invokeOffset(moreMenuHandler, "getXOffset");
            if (handler != null) return handler;
            try {
                Class<?> tdu = Class.forName(
                        "com.sec.android.app.sbrowser.common.device.TabletDeviceUtils");
                Object tablet = tdu.getMethod("isTabletLayout", Context.class)
                        .invoke(null, activity);
                if (Boolean.TRUE.equals(tablet)) {
                    return dimenPx(activity, "toolbar_option_menu_dialog_x_offset_tablet");
                }
                Class<?> dlu = Class.forName(
                        "com.sec.android.app.sbrowser.common.device.DeviceLayoutUtil");
                Object landView = dlu.getMethod("isLandscapeView", Context.class)
                        .invoke(null, activity);
                if (Boolean.TRUE.equals(landView)) return 0;
            } catch (Throwable ignored) { }
            return dimenPx(activity, "toolbar_option_menu_dialog_horizontal_margin_port");
        }
        Integer handler = invokeOffset(moreMenuHandler, "getXOffset");
        return handler != null ? handler
                : dimenPx(activity, "toolbar_option_menu_dialog_horizontal_margin_port");
    }

    private static int yOffset(Object moreMenuHandler, Activity activity, boolean onTop) {
        Integer handler = invokeOffset(moreMenuHandler, "getYOffset");
        if (handler != null) return handler;
        if (onTop) {
            try {
                Class<?> dlu = Class.forName(
                        "com.sec.android.app.sbrowser.common.device.DeviceLayoutUtil");
                Object phoneLand = dlu.getMethod("isPhoneLandscape", Context.class)
                        .invoke(null, activity);
                int rid = Boolean.TRUE.equals(phoneLand)
                        ? id(activity, "toolbar_option_menu_dialog_y_offset_land", "dimen")
                        : id(activity, "toolbar_option_menu_dialog_y_offset_tablet", "dimen");
                if (rid != 0) {
                    return activity.getResources().getDimensionPixelOffset(rid);
                }
            } catch (Throwable ignored) { }
            return dimenPx(activity, "toolbar_option_menu_dialog_y_offset_land");
        }
        return dimenPx(activity, "toolbar_compact_bottom_margin")
                + realNavBarInset(activity);
    }

    /**
     * The REAL bottom system-bar inset from the decor view's WindowInsets — 0 in
     * phone landscape where the 3-button navigation bar sits on the side, unlike the
     * raw {@code navigation_bar_height} dimen which always reports the portrait bar.
     */
    private static int realNavBarInset(Activity activity) {
        try {
            View decor = activity.getWindow().getDecorView();
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets != null) {
                return insets.getInsets(
                        WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout())
                        .bottom;
            }
        } catch (Throwable ignored) { }
        return navBarHeight(activity);
    }

    private static Integer invokeOffset(Object moreMenuHandler, String method) {
        try {
            if (moreMenuHandler == null) return null;
            Method m = moreMenuHandler.getClass().getDeclaredMethod(method);
            m.setAccessible(true);
            return (Integer) m.invoke(moreMenuHandler);
        } catch (Throwable t) {
            return null;
        }
    }

    // ---------------------------------------------------------------- Samsung access

    static Activity lastTrackedActivity() {
        try {
            Object status = invokeStatic("com.sec.terrace.TerraceApplicationStatus",
                    "getLastTrackedFocusedActivity", new Class[0]);
            return status instanceof Activity ? (Activity) status : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static int id(Activity activity, String name) {
        return activity == null ? 0
                : activity.getResources().getIdentifier(name, "id", activity.getPackageName());
    }

    private static int id(Activity activity, String name, String type) {
        try {
            if (activity == null) return 0;
            return activity.getResources().getIdentifier(name, type,
                    activity.getPackageName());
        } catch (Throwable t) {
            return 0;
        }
    }

    private static int dimenPx(Activity activity, String name) {
        try {
            int rid = id(activity, name, "dimen");
            return rid == 0 ? 0
                    : activity.getResources().getDimensionPixelOffset(rid);
        } catch (Throwable t) {
            return 0;
        }
    }

    private static String string(Activity activity, String name, String fallback) {
        try {
            int rid = id(activity, name, "string");
            return rid == 0 ? fallback : activity.getString(rid);
        } catch (Throwable t) {
            return fallback;
        }
    }

    private static int navBarHeight(Activity activity) {
        try {
            int rid = activity.getResources().getIdentifier("navigation_bar_height",
                    "dimen", "android");
            return rid != 0
                    ? activity.getResources().getDimensionPixelSize(rid) : 0;
        } catch (Throwable t) {
            return 0;
        }
    }

    private static Object field(Object holder, String name) {
        Class<?> c = holder.getClass();
        while (c != null) {
            try {
                Field f = c.getDeclaredField(name);
                f.setAccessible(true);
                return f.get(holder);
            } catch (NoSuchFieldException e) {
                c = c.getSuperclass();
            } catch (Throwable t) {
                return null;
            }
        }
        return null;
    }

    private static Object invokeStatic(String className, String methodName, Class<?>[] types,
                                       Object... args) {
        try {
            Class<?> c = Class.forName(className);
            Method m = c.getMethod(methodName, types);
            m.setAccessible(true);
            return m.invoke(null, args);
        } catch (Throwable t) {
            return null;
        }
    }
}
