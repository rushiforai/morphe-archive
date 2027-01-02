package app.morphe.extension.lawnchair;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Process;
import android.util.Log;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.EditText;
import com.android.launcher3.model.data.AppInfo;
import com.android.launcher3.model.data.ItemInfo;
import com.android.launcher3.popup.SystemShortcut;
import com.android.launcher3.util.ComponentKey;
import com.android.launcher3.views.ActivityContext;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Adds a 1-tap "Hide app" shortcut in Lawnchair 16's app drawer long-press popup that writes
 * directly to Lawnchair's Jetpack DataStore `hidden_apps` preference so the app disappears
 * immediately and remains unhideable in Settings -> App drawer -> Hidden apps.
 */
public final class HideAppHelper {
    private static final int CONTAINER_ALL_APPS_PREDICTION = -102;
    private static final int CONTAINER_ALL_APPS = -104;

    private HideAppHelper() {
    }

    public static List<SystemShortcut> maybeAppendShortcut(
            Activity launcher,
            ItemInfo itemInfo,
            View icon,
            List<SystemShortcut> existing
    ) {
        try {
            if (launcher == null || itemInfo == null || icon == null || existing == null) {
                return existing;
            }
            if (!(launcher instanceof ActivityContext) || !(itemInfo instanceof AppInfo)) {
                return existing;
            }
            int container = itemInfo.container;
            if (container != CONTAINER_ALL_APPS && container != CONTAINER_ALL_APPS_PREDICTION) {
                return existing;
            }
            ComponentName target = itemInfo.getTargetComponent();
            if (target == null || !Objects.equals(itemInfo.user, Process.myUserHandle())) {
                return existing;
            }

            Set<String> hidden = getHiddenApps(launcher.getApplicationContext());
            String key = new ComponentKey(target, itemInfo.user).toString();
            if (hidden != null && hidden.contains(key)) {
                return existing;
            }

            int iconResId = resolveIconResId(launcher);
            if (iconResId == 0) {
                return existing;
            }

            List<SystemShortcut> result = new ArrayList<>(existing.size() + 1);
            result.addAll(existing);
            result.add(new HideAppShortcut(iconResId, (ActivityContext) launcher, itemInfo, icon));
            return result;
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to append Hide app shortcut", t);
            return existing;
        }
    }

    private static int resolveIconResId(Context context) {
        Resources res = context.getResources();
        String pkg = context.getPackageName();
        int id = res.getIdentifier("ic_visibility_filled", "drawable", pkg);
        if (id != 0) {
            return id;
        }
        return res.getIdentifier("ic_remove_no_shadow", "drawable", pkg);
    }

    // Bridge stubs replaced by LawnchairHideAppShortcutPatch.kt.
    private static Set<String> getHiddenApps(Context context) {
        return null;
    }

    private static Class<?> getContinuationClass() {
        return null;
    }

    private static Object getEmptyCoroutineContext() {
        return null;
    }

    private static Object getCoroutineSuspended() {
        return null;
    }

    private static Object setHiddenApps(Context context, Set<String> newSet, Object continuation) {
        return null;
    }

    static void hideApp(Activity activity, ItemInfo itemInfo) {
        if (activity == null || itemInfo == null) {
            return;
        }
        ComponentName target = itemInfo.getTargetComponent();
        if (target == null || itemInfo.user == null) {
            return;
        }
        final Context appContext = activity.getApplicationContext();
        final String key = new ComponentKey(target, itemInfo.user).toString();
        final String appLabel = itemInfo.title != null ? itemInfo.title.toString().trim() : "";

        new Thread(() -> persistHiddenApp(appContext, key, appLabel), "MorpheHideApp").start();
    }

    private static void persistHiddenApp(final Context appContext, String key, final String appLabel) {
        try {
            Class<?> contClass = getContinuationClass();
            final Object emptyCtx = getEmptyCoroutineContext();
            if (contClass == null || emptyCtx == null) {
                LawnchairRoomDb.postToast(appContext, "Couldn't hide app");
                return;
            }

            Set<String> current = getHiddenApps(appContext);
            Set<String> updated = current != null ? new HashSet<>(current) : new HashSet<>();
            if (!updated.add(key)) {
                return;
            }

            final AtomicBoolean finished = new AtomicBoolean(false);
            Object continuation = Proxy.newProxyInstance(
                    contClass.getClassLoader(),
                    new Class<?>[]{contClass},
                    (proxy, method, args) -> {
                        String name = method.getName();
                        if ("getContext".equals(name)) {
                            return emptyCtx;
                        }
                        if ("resumeWith".equals(name)) {
                            if (finished.compareAndSet(false, true)) {
                                Object result = (args != null && args.length > 0) ? args[0] : null;
                                Throwable failure = unwrapFailure(result);
                                if (failure != null) {
                                    Log.e(LawnchairRoomDb.TAG, "Failed to persist hidden app", failure);
                                    LawnchairRoomDb.postToast(appContext, "Couldn't hide app");
                                } else {
                                    postHiddenToast(appContext, appLabel);
                                }
                            }
                            return null;
                        }
                        if ("toString".equals(name)) {
                            return "MorpheHideAppContinuation";
                        }
                        if ("hashCode".equals(name)) {
                            return System.identityHashCode(proxy);
                        }
                        if ("equals".equals(name)) {
                            return args != null && args.length == 1 && proxy == args[0];
                        }
                        return null;
                    }
            );

            Object res = setHiddenApps(appContext, updated, continuation);
            Object suspended = getCoroutineSuspended();
            if (res != suspended && finished.compareAndSet(false, true)) {
                postHiddenToast(appContext, appLabel);
            }
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to hide app", t);
            LawnchairRoomDb.postToast(appContext, "Couldn't hide app");
        }
    }

    private static Throwable unwrapFailure(Object result) {
        if (result == null) {
            return null;
        }
        try {
            Field[] fields = result.getClass().getDeclaredFields();
            if (fields.length == 1 && Throwable.class.isAssignableFrom(fields[0].getType())) {
                fields[0].setAccessible(true);
                return (Throwable) fields[0].get(result);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    private static final String PREF_ACTIVITY_CLASS = "app.lawnchair.ui.preferences.PreferenceActivity";
    private static final String EXTRA_DESTINATION_ROUTE = "app.lawnchair.ui.preferences.DESTINATION_ROUTE";
    private static final String HIDDEN_APPS_ROUTE_JSON =
            "{\"type\":\"app.lawnchair.ui.preferences.navigation.AppDrawerHiddenApps\"}";

    /**
     * Called from AllAppsSearchInput.onFinishInflate() right after `input` is bound.
     * Long-pressing the empty app drawer search bar opens Lawnchair's Hidden apps screen.
     * Keeps normal text selection when text is present, and offers Paste if the input is
     * focused with text on the clipboard.
     */
    public static void installSearchBarLongPress(View searchBar, final EditText input) {
        if (searchBar == null) {
            return;
        }
        try {
            searchBar.setLongClickable(true);
            searchBar.setOnLongClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                openHiddenApps(v.getContext());
                return true;
            });

            if (input != null) {
                input.setLongClickable(true);
                input.setOnLongClickListener(v -> {
                    CharSequence text = input.getText();
                    if (text != null && text.length() > 0) {
                        return false;
                    }
                    v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
                    if (input.hasFocus() && hasClipboardText(v.getContext())) {
                        showSearchBarMenu(v.getContext(), input);
                    } else {
                        openHiddenApps(v.getContext());
                    }
                    return true;
                });
            }
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to install search bar long-press", t);
        }
    }

    private static boolean hasClipboardText(Context context) {
        try {
            ClipboardManager cm = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm == null || !cm.hasPrimaryClip()) {
                return false;
            }
            ClipData clip = cm.getPrimaryClip();
            if (clip == null || clip.getItemCount() == 0) {
                return false;
            }
            CharSequence text = clip.getItemAt(0).coerceToText(context);
            return text != null && text.length() > 0;
        } catch (Throwable ignored) {
            return false;
        }
    }

    private static void showSearchBarMenu(final Context context, final EditText input) {
        Activity activity = unwrapActivity(context);
        if (LawnchairRoomDb.isActivityDead(activity)) {
            openHiddenApps(context);
            return;
        }
        try {
            LawnchairRoomDb.newAlertDialogBuilder(activity)
                    .setItems(new String[]{"Hidden apps", "Paste"}, (dialog, which) -> {
                        if (which == 0) {
                            openHiddenApps(activity);
                        } else {
                            input.onTextContextMenuItem(android.R.id.paste);
                        }
                    })
                    .show();
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to show search bar menu", t);
            openHiddenApps(context);
        }
    }

    static void openHiddenApps(Context context) {
        if (context == null) {
            return;
        }
        try {
            Activity activity = unwrapActivity(context);
            Context launchCtx = activity != null ? activity : context;
            Intent intent = new Intent();
            intent.setClassName(launchCtx.getPackageName(), PREF_ACTIVITY_CLASS);
            intent.putExtra(EXTRA_DESTINATION_ROUTE, HIDDEN_APPS_ROUTE_JSON);
            if (activity == null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            launchCtx.startActivity(intent);
        } catch (Throwable t) {
            Log.e(LawnchairRoomDb.TAG, "Failed to open Hidden apps screen", t);
            LawnchairRoomDb.postToast(context.getApplicationContext(), "Couldn't open Hidden apps");
        }
    }

    private static Activity unwrapActivity(Context context) {
        Context cur = context;
        int depth = 0;
        while (cur instanceof ContextWrapper && depth++ < 8) {
            if (cur instanceof Activity) {
                return (Activity) cur;
            }
            cur = ((ContextWrapper) cur).getBaseContext();
        }
        return cur instanceof Activity ? (Activity) cur : null;
    }

    private static void postHiddenToast(Context appContext, String appLabel) {
        String msg = appLabel.isEmpty()
                ? "App hidden (long-press search bar to unhide)"
                : "Hid \"" + appLabel + "\" (long-press search bar to unhide)";
        LawnchairRoomDb.postToast(appContext, msg);
    }
}
