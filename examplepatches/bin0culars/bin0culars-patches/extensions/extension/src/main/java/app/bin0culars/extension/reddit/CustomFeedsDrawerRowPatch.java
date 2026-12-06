package app.bin0culars.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;

@SuppressWarnings("unused")
public final class CustomFeedsDrawerRowPatch {

    private static final String TAG = "bin0culars";
    private static final String KEY_ENABLED = "custom_feeds_drawer_row";
    private static final String KEY_COLLAPSED = "custom_feeds_drawer_collapsed";
    private static final long FEED_ID_BASE = -0x7b696e3000000100L;

    private static final Object HEADER_MARKER = new Object();
    private static final Object TRACKED_LOCK = new Object();
    private static final Map<Object, Object> trackedItems = new IdentityHashMap<>();
    private static final AtomicBoolean loggedError = new AtomicBoolean(false);
    private static volatile Object cachedHeaderItem;
    private static volatile String cachedCustomFeedsTitle;
    private static volatile WeakReference<Object> presenterRef;

    private CustomFeedsDrawerRowPatch() {}

    private static boolean isEnabled() {
        return BinocularsMods.isEnabled(KEY_ENABLED);
    }

    public static void addToCommunities(List<Object> list, Object row) {
        if (!isEnabled()) {
            list.add(row);
        }
    }

    public static void addSection(List<Object> list, Object customFeedsRow, Object presenter) {
        if (list == null || !isEnabled() || customFeedsRow == null) {
            return;
        }
        if (presenter != null) {
            presenterRef = new WeakReference<>(presenter);
        }
        try {
            Object item = headerItem();
            if (item == null) {
                list.add(customFeedsRow);
                return;
            }
            boolean collapsed = BinocularsMods.getStoredBoolean(KEY_COLLAPSED, false);
            Object header = newHeader(item, collapsed);
            if (header == null) {
                list.add(customFeedsRow);
                return;
            }
            List<Object> section = new ArrayList<>();
            Object divider = newDivider();
            if (divider != null) {
                section.add(divider);
            }
            synchronized (TRACKED_LOCK) {
                trackedItems.clear();
                trackedItems.put(header, HEADER_MARKER);
            }
            section.add(header);
            if (!collapsed) {
                List<String[]> feeds = CustomFeedShortcut.getDrawerFeeds();
                for (int i = 0; i < feeds.size(); i++) {
                    String[] entry = feeds.get(i);
                    if (entry == null || entry.length < 3) {
                        continue;
                    }
                    String path = entry[0];
                    String name = entry[1];
                    String iconUrl = entry[2];
                    if (path == null || path.isEmpty() || name == null || name.isEmpty()) {
                        continue;
                    }
                    Object row = newFeedRow(FEED_ID_BASE - i, name, path, iconUrl);
                    if (row != null) {
                        synchronized (TRACKED_LOCK) {
                            trackedItems.put(row, path);
                        }
                        section.add(row);
                    }
                }
                section.add(customFeedsRow);
            }
            list.addAll(section);
        } catch (Throwable ex) {
            logOnce("addSection failure", ex);
            list.add(customFeedsRow);
        }
    }

    public static int onItemClick(List<?> items, int index) {
        try {
            if (!isEnabled() || items == null || index < 0 || index >= items.size()) {
                return 0;
            }
            Object item = items.get(index);
            if (item == null) {
                return 0;
            }
            Object tracked;
            synchronized (TRACKED_LOCK) {
                tracked = trackedItems.get(item);
            }
            if (tracked == null) {
                return 0;
            }
            if (tracked == HEADER_MARKER) {
                boolean collapsed = BinocularsMods.getStoredBoolean(KEY_COLLAPSED, false);
                BinocularsMods.setEnabled(KEY_COLLAPSED, !collapsed);
                return 1;
            }
            if (tracked instanceof String) {
                openFeed((String) tracked);
                return 2;
            }
            return 0;
        } catch (Throwable ex) {
            logOnce("onItemClick failure", ex);
            return 0;
        }
    }

    private static Object headerItem() {
        Object cached = cachedHeaderItem;
        if (cached != null) {
            return cached;
        }
        Context context = GlassNavPatch.getApplicationContext();
        if (context == null) {
            return null;
        }
        int titleRes = context.getResources().getIdentifier(
                "label_custom_feeds", "string", context.getPackageName());
        if (titleRes == 0) {
            return null;
        }
        Object created = newHeaderItem(titleRes);
        if (created != null) {
            cachedHeaderItem = created;
        }
        return created;
    }

    private static void openFeed(String path) {
        try {
            Activity activity = NavigationShortcuts.getCurrentActivity();
            Context launchContext = activity != null ? activity : GlassNavPatch.getApplicationContext();
            if (launchContext == null) {
                return;
            }
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("reddit://reddit/" + path));
            intent.setPackage(launchContext.getPackageName());
            if (activity == null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            }
            launchContext.startActivity(intent);
        } catch (Throwable ex) {
            logOnce("openFeed failure", ex);
        }
    }

    public static void drawCreateButton(String title, Object composer) {
        try {
            if (!isEnabled() || title == null || composer == null) {
                return;
            }
            String expectedTitle = customFeedsTitle();
            if (expectedTitle == null || !expectedTitle.equals(title)) {
                return;
            }
            final String description = QuickButtonsPatch.getRedditString("label_create_new_custom_feed");
            Function0<Object> onClick = new Function0<Object>() {
                @Override
                public Object invoke() {
                    onCreateClicked();
                    return null;
                }
            };
            Function2<Object, Object, Object> leadingIcon = new Function2<Object, Object, Object>() {
                @Override
                public Object invoke(Object composer2, Object changed) {
                    try {
                        Object icon = QuickButtonsPatch.getIconFromEnum("Add", composer2, null);
                        if (icon != null) {
                            drawIcon(icon, description, emptyModifier(), 0L, composer2);
                        }
                    } catch (Throwable ex) {
                        logOnce("drawIcon failure", ex);
                    }
                    return null;
                }
            };
            drawButton(onClick, leadingIcon, composer);
        } catch (Throwable ex) {
            logOnce("drawCreateButton failure", ex);
        }
    }

    private static String customFeedsTitle() {
        String cached = cachedCustomFeedsTitle;
        if (cached != null) {
            return cached;
        }
        String resolved = QuickButtonsPatch.getRedditString("label_custom_feeds");
        if (resolved != null) {
            cachedCustomFeedsTitle = resolved;
        }
        return resolved;
    }

    private static void onCreateClicked() {
        try {
            Activity activity = NavigationShortcuts.getCurrentActivity();
            if (activity == null) {
                return;
            }
            openCreateScreen(activity);
            WeakReference<Object> ref = presenterRef;
            Object presenter = ref != null ? ref.get() : null;
            if (presenter != null) {
                closeDrawer(presenter);
            }
        } catch (Throwable ex) {
            logOnce("onCreateClicked failure", ex);
        }
    }

    private static void logOnce(String message, Throwable ex) {
        if (loggedError.compareAndSet(false, true)) {
            Log.e(TAG, message, ex);
        }
    }

    private static Object newHeaderItem(int titleRes) {
        return null;
    }

    private static Object newHeader(Object headerItem, boolean collapsed) {
        return null;
    }

    private static Object newDivider() {
        return null;
    }

    private static Object newFeedRow(long id, String name, String path, String iconUrl) {
        return null;
    }

    private static void drawIcon(
            Object icon, String description, Object modifier, long color, Object composer) {}

    private static Object emptyModifier() {
        return null;
    }

    private static void drawButton(Object onClick, Object leadingIcon, Object composer) {}

    private static void openCreateScreen(Context context) {}

    private static void closeDrawer(Object presenter) {}
}
