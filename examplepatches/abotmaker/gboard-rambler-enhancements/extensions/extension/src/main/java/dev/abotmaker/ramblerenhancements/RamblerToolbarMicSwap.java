package dev.abotmaker.ramblerenhancements;

import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.Window;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Optionally swaps Gboard's far-left four-dots toolbar menu ({@code key_pos_header_access_points_menu})
 * with its far-right mic / power key slot ({@code key_pos_header_power_key}) inside
 * {@code ScaledKeyboardViewInner} (a {@code ConstraintLayout}), while keeping all middle toolbar
 * buttons and suggestions in normal left-to-right order.
 *
 * <p>Constraint fields on R8-obfuscated {@code ConstraintLayout.LayoutParams} are discovered by
 * comparing the inflated menu and power-key {@code LayoutParams} values ({@code 0 == PARENT_ID} vs
 * {@code -1 == UNSET}), so this works without hardcoded obfuscated field names across Gboard
 * releases.</p>
 */
final class RamblerToolbarMicSwap {
    private static final String TAG = "RamblerToolbarMicSwap";
    private static final String MENU_ID_NAME = "key_pos_header_access_points_menu";
    private static final String POWER_ID_NAME = "key_pos_header_power_key";
    private static final String HOLDER_ID_NAME = "keyboard_header_view_holder";

    private static final int PARENT_ID = 0;
    private static final int UNSET = -1;

    private static final class HeaderState {
        final Class<?> lpClass;
        final Field[] startAnchorFields;
        final Field[] endAnchorFields;
        final Field[] allIntFields;
        final int origMenuPadStart;
        final int origMenuPadEnd;
        final int origPowerPadStart;
        final int origPowerPadEnd;

        HeaderState(
                Class<?> lpClass,
                Field[] startAnchorFields,
                Field[] endAnchorFields,
                Field[] allIntFields,
                View menu,
                View power) {
            this.lpClass = lpClass;
            this.startAnchorFields = startAnchorFields;
            this.endAnchorFields = endAnchorFields;
            this.allIntFields = allIntFields;
            this.origMenuPadStart = menu.getPaddingStart();
            this.origMenuPadEnd = menu.getPaddingEnd();
            this.origPowerPadStart = power.getPaddingStart();
            this.origPowerPadEnd = power.getPaddingEnd();
        }
    }

    // Main thread only.
    private static final Map<ViewGroup, HeaderState> HEADERS =
            new WeakHashMap<ViewGroup, HeaderState>();
    private static final Map<View, View.OnLayoutChangeListener> WATCHED_HOLDERS =
            new WeakHashMap<View, View.OnLayoutChangeListener>();

    private static String cachedPkg;
    private static int cachedMenuId;
    private static int cachedPowerId;
    private static int cachedHolderId;
    private static int overrideMenuIdForTesting;
    private static int overridePowerIdForTesting;

    private RamblerToolbarMicSwap() {
    }

    static void resetForTesting() {
        HEADERS.clear();
        for (Map.Entry<View, View.OnLayoutChangeListener> entry
                : new ArrayList<Map.Entry<View, View.OnLayoutChangeListener>>(
                        WATCHED_HOLDERS.entrySet())) {
            if (entry.getKey() != null && entry.getValue() != null) {
                entry.getKey().removeOnLayoutChangeListener(entry.getValue());
            }
        }
        WATCHED_HOLDERS.clear();
        cachedPkg = null;
        cachedMenuId = 0;
        cachedPowerId = 0;
        cachedHolderId = 0;
        overrideMenuIdForTesting = 0;
        overridePowerIdForTesting = 0;
    }

    static void setIdsForTesting(int menuId, int powerId) {
        overrideMenuIdForTesting = menuId;
        overridePowerIdForTesting = powerId;
        cachedMenuId = menuId;
        cachedPowerId = powerId;
    }

    /** Called when Gboard binds the toolbar mic key so the swap runs before the first draw. */
    static void syncFromView(View view) {
        if (view == null) {
            return;
        }
        try {
            Context context = view.getContext();
            if (context == null) {
                return;
            }
            resolveIds(context);
            if (cachedMenuId == 0 || cachedPowerId == 0) {
                return;
            }
            boolean wantSwapped = RamblerEnhancementsSettings.readSwapToolbarMicMenu(context);
            ViewParent parent = view.getParent();
            while (parent instanceof ViewGroup group) {
                if (trySyncHeader(group, wantSwapped)) {
                    attachHolderWatcherIfFound(group);
                    return;
                }
                parent = group.getParent();
            }
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Failed to sync toolbar mic swap from view", t);
        }
    }

    /** Called when the IME opens in an app; catches headers even without Offline Dictation. */
    static void onImeStartInputView(InputMethodService service) {
        if (service == null) {
            return;
        }
        try {
            Dialog dialog = service.getWindow();
            Window window = dialog == null ? null : dialog.getWindow();
            View decor = window == null ? null : window.getDecorView();
            if (decor == null) {
                return;
            }
            syncTree(decor, service);
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Failed to sync toolbar mic swap on IME start", t);
        }
    }

    /** Re-applies the setting immediately to every live header when toggled in Settings. */
    static void refresh(Context context) {
        if (context == null || HEADERS.isEmpty()) {
            return;
        }
        try {
            resolveIds(context);
            boolean wantSwapped = RamblerEnhancementsSettings.readSwapToolbarMicMenu(context);
            for (ViewGroup header : new ArrayList<ViewGroup>(HEADERS.keySet())) {
                if (header != null) {
                    trySyncHeader(header, wantSwapped);
                }
            }
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Failed to refresh toolbar mic swap", t);
        }
    }

    private static void syncTree(View root, Context context) {
        if (root == null || context == null) {
            return;
        }
        resolveIds(context);
        if (cachedMenuId == 0 || cachedPowerId == 0) {
            return;
        }
        boolean wantSwapped = RamblerEnhancementsSettings.readSwapToolbarMicMenu(context);
        walkAndSync(root, wantSwapped);
    }

    private static void walkAndSync(View node, boolean wantSwapped) {
        if (node == null) {
            return;
        }
        if (cachedHolderId != 0 && node.getId() == cachedHolderId) {
            ensureHolderWatched(node);
        }
        if (!(node instanceof ViewGroup group)) {
            return;
        }
        if (trySyncHeader(group, wantSwapped)) {
            return;
        }
        int count = group.getChildCount();
        for (int i = 0; i < count; i++) {
            walkAndSync(group.getChildAt(i), wantSwapped);
        }
    }

    private static void attachHolderWatcherIfFound(ViewGroup header) {
        if (cachedHolderId == 0) {
            return;
        }
        ViewParent parent = header.getParent();
        while (parent instanceof View view) {
            if (view.getId() == cachedHolderId) {
                ensureHolderWatched(view);
                return;
            }
            parent = view.getParent();
        }
    }

    private static void ensureHolderWatched(View holder) {
        if (holder == null || WATCHED_HOLDERS.containsKey(holder)) {
            return;
        }
        View.OnLayoutChangeListener listener =
                (v, l, t, r, b, ol, ot, or, ob) -> {
                    Context ctx = v.getContext();
                    if (ctx != null) {
                        syncTree(v, ctx);
                    }
                };
        holder.addOnLayoutChangeListener(listener);
        WATCHED_HOLDERS.put(holder, listener);
    }

    /**
     * If {@code header} directly contains both the four-dots menu view and the power/mic key view,
     * ensures their ConstraintLayout horizontal anchors and sibling constraints match
     * {@code wantSwapped}.
     */
    static boolean trySyncHeader(ViewGroup header, boolean wantSwapped) {
        if (header == null) {
            return false;
        }
        if (cachedMenuId == 0 || cachedPowerId == 0) {
            resolveIds(header.getContext());
        }
        if (cachedMenuId == 0 || cachedPowerId == 0) {
            return false;
        }
        View menu = findDirectChildById(header, cachedMenuId);
        View power = findDirectChildById(header, cachedPowerId);
        if (menu == null || power == null || menu == power) {
            return false;
        }
        ViewGroup.LayoutParams lpMenu = menu.getLayoutParams();
        ViewGroup.LayoutParams lpPower = power.getLayoutParams();
        if (lpMenu == null || lpPower == null || lpMenu.getClass() != lpPower.getClass()) {
            return false;
        }

        HeaderState state = HEADERS.get(header);
        if (state == null || state.lpClass != lpMenu.getClass()) {
            state = discoverState(lpMenu, lpPower, menu, power);
            if (state == null) {
                return false;
            }
            HEADERS.put(header, state);
        }

        boolean currentlySwapped = isSwapped(state, lpMenu, lpPower);
        if (currentlySwapped == wantSwapped) {
            return true;
        }

        try {
            // 1. Swap start-to-parent and end-to-parent anchor fields between menu and power.
            for (Field f : state.startAnchorFields) {
                f.setInt(lpMenu, wantSwapped ? UNSET : PARENT_ID);
                f.setInt(lpPower, wantSwapped ? PARENT_ID : UNSET);
            }
            for (Field f : state.endAnchorFields) {
                f.setInt(lpMenu, wantSwapped ? PARENT_ID : UNSET);
                f.setInt(lpPower, wantSwapped ? UNSET : PARENT_ID);
            }

            // 2. Keep inward padding facing the middle strip.
            if (wantSwapped) {
                menu.setPaddingRelative(
                        state.origMenuPadEnd, menu.getPaddingTop(),
                        state.origMenuPadStart, menu.getPaddingBottom());
                power.setPaddingRelative(
                        state.origPowerPadEnd, power.getPaddingTop(),
                        state.origPowerPadStart, power.getPaddingBottom());
            } else {
                menu.setPaddingRelative(
                        state.origMenuPadStart, menu.getPaddingTop(),
                        state.origMenuPadEnd, menu.getPaddingBottom());
                power.setPaddingRelative(
                        state.origPowerPadStart, power.getPaddingTop(),
                        state.origPowerPadEnd, power.getPaddingBottom());
            }

            // 3. Rewrite sibling references (middle strip, dividers, extra keys) menuId <-> powerId.
            int count = header.getChildCount();
            for (int i = 0; i < count; i++) {
                View child = header.getChildAt(i);
                if (child == null || child == menu || child == power) {
                    continue;
                }
                ViewGroup.LayoutParams childLp = child.getLayoutParams();
                if (childLp == null || childLp.getClass() != state.lpClass) {
                    continue;
                }
                boolean changed = false;
                for (Field f : state.allIntFields) {
                    int val = f.getInt(childLp);
                    if (val == cachedMenuId) {
                        f.setInt(childLp, cachedPowerId);
                        changed = true;
                    } else if (val == cachedPowerId) {
                        f.setInt(childLp, cachedMenuId);
                        changed = true;
                    }
                }
                if (changed) {
                    child.setLayoutParams(childLp);
                }
            }

            menu.setLayoutParams(lpMenu);
            power.setLayoutParams(lpPower);
            if (header.isInLayout()) {
                header.post(header::requestLayout);
            } else {
                header.requestLayout();
            }
            RamblerLog.i(TAG, "toolbar mic/menu swapped=" + wantSwapped);
            return true;
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Failed to swap toolbar mic and menu", t);
            return false;
        }
    }

    private static HeaderState discoverState(
            ViewGroup.LayoutParams lpMenu,
            ViewGroup.LayoutParams lpPower,
            View menu,
            View power) {
        Class<?> lpClass = lpMenu.getClass();
        List<Field> allInts = new ArrayList<Field>();
        List<Field> startFields = new ArrayList<Field>();
        List<Field> endFields = new ArrayList<Field>();
        try {
            for (Field f : lpClass.getDeclaredFields()) {
                if (f.getType() != int.class || Modifier.isStatic(f.getModifiers())) {
                    continue;
                }
                f.setAccessible(true);
                allInts.add(f);
                int menuVal = f.getInt(lpMenu);
                int powerVal = f.getInt(lpPower);
                if (menuVal == PARENT_ID && powerVal == UNSET) {
                    startFields.add(f);
                } else if (menuVal == UNSET && powerVal == PARENT_ID) {
                    endFields.add(f);
                }
            }
        } catch (Throwable t) {
            RamblerLog.w(TAG, "Failed to inspect header LayoutParams", t);
            return null;
        }
        if (startFields.isEmpty() || endFields.isEmpty()) {
            return null;
        }
        return new HeaderState(
                lpClass,
                startFields.toArray(new Field[0]),
                endFields.toArray(new Field[0]),
                allInts.toArray(new Field[0]),
                menu,
                power);
    }

    private static boolean isSwapped(
            HeaderState state,
            ViewGroup.LayoutParams lpMenu,
            ViewGroup.LayoutParams lpPower) {
        try {
            return state.startAnchorFields[0].getInt(lpPower) == PARENT_ID
                    && state.endAnchorFields[0].getInt(lpMenu) == PARENT_ID;
        } catch (Throwable t) {
            return false;
        }
    }

    private static View findDirectChildById(ViewGroup parent, int id) {
        int count = parent.getChildCount();
        for (int i = 0; i < count; i++) {
            View child = parent.getChildAt(i);
            if (child != null && child.getId() == id) {
                return child;
            }
        }
        return null;
    }

    private static void resolveIds(Context context) {
        if (overrideMenuIdForTesting != 0 && overridePowerIdForTesting != 0) {
            cachedMenuId = overrideMenuIdForTesting;
            cachedPowerId = overridePowerIdForTesting;
            return;
        }
        String pkg = context.getPackageName();
        if (pkg != null && pkg.equals(cachedPkg) && cachedMenuId != 0 && cachedPowerId != 0) {
            return;
        }
        Resources res = context.getResources();
        if (res == null || pkg == null) {
            return;
        }
        cachedPkg = pkg;
        cachedMenuId = res.getIdentifier(MENU_ID_NAME, "id", pkg);
        cachedPowerId = res.getIdentifier(POWER_ID_NAME, "id", pkg);
        cachedHolderId = res.getIdentifier(HOLDER_ID_NAME, "id", pkg);
    }
}
