package app.markgyoni.extension.beeper;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

import app.markgyoni.extension.beeper.settings.Settings;

/**
 * Lets the user show the main inbox with the oldest chats first.
 * The "Inbox order option" patch calls these methods from the app code.
 */
@SuppressWarnings("unused")
public final class InboxOrderPatch {
    private static final String TAG = "MorpheInboxOrder";

    /** The order that the user chose with the menu item. It is not on the settings page. */
    public static final String ORDER_KEY = "inbox_oldest_first";

    /** Shows or hides the menu item. Must be the same as SETTING_KEY in InboxOrderOptionPatch.kt. */
    public static final String BUTTON_KEY = "inbox_order_button";

    /** Where v1.2.0 and older saved the setting. */
    private static final String OLD_PREFERENCES_NAME = "morphe_inbox_order";
    private static final String OLD_KEY = "oldest_first";

    /**
     * Replaces "ORDER BY R.stickyOrder DESC, R.isInvite = 1 DESC, timestamp DESC" for the main inbox.
     * Sticky chats and invites stay first, and chats without a timestamp stay last.
     */
    static final String ORDER_BY_OLDEST_FIRST =
            "    ORDER BY R.stickyOrder DESC, R.isInvite = 1 DESC, timestamp IS NULL, timestamp ASC";

    /** toString() of the built-in main inbox space. */
    static final String MAIN_INBOX_SPACE = "Inbox";

    /** The query method runs on one thread from its start to its ORDER BY clause. */
    private static final ThreadLocal<Boolean> firstPageOfMainInbox = new ThreadLocal<>();

    private static final Set<Object> pagingSources = Collections.newSetFromMap(new WeakHashMap<>());

    private InboxOrderPatch() {
    }

    // region Called by the patched app code.

    /**
     * Called by the inbox query builders instead of the ORDER BY constant.
     *
     * @param isMainInboxQuery the result of {@link #isMainInboxQuery} for this query.
     * @return the new ORDER BY clause, or null to keep the original one.
     */
    public static String orderBy(boolean isMainInboxQuery) {
        try {
            if (isMainInboxQuery && isOldestFirst()) {
                return ORDER_BY_OLDEST_FIRST;
            }
        } catch (Throwable throwable) {
            Log.e(TAG, "Could not read the inbox order setting", throwable);
        }
        return null;
    }

    /**
     * Called by a helper method that the patch adds to the paging query lambda.
     * The helper reads these values from the lambda and from its Inbox4SpaceQuery.
     *
     * @return true for the list of the main inbox, but not for its pinned chats
     * and not for the Archive, Low priority and Requests filters.
     */
    public static boolean isMainInboxQuery(boolean filterForMainInbox, Boolean filterIsPinned,
                                           Boolean filterArchived, Boolean filterLowPriority,
                                           Boolean filterMessageRequests) {
        return filterForMainInbox
                // The pinned chats use their own query (pinned = TRUE).
                && Boolean.FALSE.equals(filterIsPinned)
                && !Boolean.TRUE.equals(filterArchived)
                && !Boolean.TRUE.equals(filterLowPriority)
                && !Boolean.TRUE.equals(filterMessageRequests);
    }

    /**
     * Called at the start of the query method of the first page, with 8 of its parameters.
     * The two unread filters and the duplicate are not used. They are here because the
     * patch passes one range of registers.
     */
    public static void setFirstPageFilters(Boolean filterLowPriority, Boolean filterArchived,
                                           boolean filterForMainInbox, Boolean filterMessageRequests,
                                           boolean filterUnread, boolean filterUnanswered,
                                           boolean filterUnansweredCopy, Boolean filterIsPinned) {
        firstPageOfMainInbox.set(isMainInboxQuery(filterForMainInbox, filterIsPinned,
                filterArchived, filterLowPriority, filterMessageRequests));
    }

    /** Called by the query method of the first page before its ORDER BY clause. */
    public static boolean isFirstPageOfMainInbox() {
        Boolean value = firstPageOfMainInbox.get();
        firstPageOfMainInbox.remove();
        return Boolean.TRUE.equals(value);
    }

    /** Called by the inbox paging source constructor, right after its superclass constructor. */
    public static void registerPagingSource(Object pagingSource) {
        synchronized (pagingSources) {
            pagingSources.add(pagingSource);
        }
    }

    /** The inbox title menu shows the item only for the main inbox, and only if the setting is on. */
    public static boolean shouldShowMenuItem(Object space) {
        return Settings.isEnabled(BUTTON_KEY) && MAIN_INBOX_SPACE.equals(String.valueOf(space));
    }

    public static String getMenuLabel() {
        return isFrench() ? "Plus anciens d'abord" : "Oldest first";
    }

    /** @return the check icon when the option is on, else null (no trailing icon). */
    public static Object getMenuTrailingIcon(Object checkIcon) {
        return isOldestFirst() ? checkIcon : null;
    }

    // endregion

    // region Placeholders. The patch replaces their bodies with calls to obfuscated app code.

    /** Calls PagingSource.invalidate() on the given paging source. */
    public static void invalidatePagingSource(Object pagingSource) {
    }

    /** Calls invoke() on the given Kotlin Function0 and returns its result. */
    public static Object invokeFunction0(Object function) {
        return null;
    }

    // endregion

    /** Without the menu item, the user could not change the order back, so the normal order is used. */
    static boolean isOldestFirst() {
        return Settings.isEnabled(BUTTON_KEY) && Settings.isEnabled(ORDER_KEY);
    }

    /** Called when the user taps the menu item. */
    static void toggle() {
        boolean value = !isOldestFirst();
        Settings.set(ORDER_KEY, value);

        Context context = Settings.getContext();
        if (context != null) {
            Toast.makeText(context, toastText(value), Toast.LENGTH_SHORT).show();
        }
    }

    /** Called when the order or the setting changes. Loads the list again, so that all pages use the new order. */
    public static void reloadInbox() {
        invalidatePagingSources();
    }

    /** Keeps the choice that the user made with an older version of the patch. */
    public static boolean loadOldSetting(Context context, boolean defaultValue) {
        return context.getSharedPreferences(OLD_PREFERENCES_NAME, Context.MODE_PRIVATE)
                .getBoolean(OLD_KEY, defaultValue);
    }

    private static void invalidatePagingSources() {
        Object[] sources;
        synchronized (pagingSources) {
            sources = pagingSources.toArray();
        }
        for (Object source : sources) {
            try {
                invalidatePagingSource(source);
            } catch (Throwable throwable) {
                Log.e(TAG, "Could not reload the inbox", throwable);
            }
        }
    }

    private static String toastText(boolean value) {
        if (isFrench()) {
            return value ? "Boîte de réception : plus anciens d'abord"
                    : "Boîte de réception : plus récents d'abord";
        }
        return value ? "Inbox: oldest first" : "Inbox: newest first";
    }

    private static boolean isFrench() {
        return "fr".equals(Locale.getDefault().getLanguage());
    }
}
