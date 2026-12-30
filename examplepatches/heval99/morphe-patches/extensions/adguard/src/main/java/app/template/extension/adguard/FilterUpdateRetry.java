package app.template.extension.adguard;

import android.os.Looper;
import android.util.Log;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Retries filter downloads that broke off (issue #221).
 *
 * On some networks AdGuard's filter library loses the download of a filter partway ("error decoding
 * response body") and the whole update shows Error, although the same download works a few seconds
 * later. The two by-ids update calls of FlmAdapterImpl hand their arguments to {@link #beginByIds} or
 * {@link #beginForce} first and their result to {@link #finish} before returning it. When the result
 * lists filters that failed with an HTTP client error, or the call failed as a whole (null), those
 * filters are downloaded again (at most {@link #ATTEMPTS} times, a short pause first) through the same
 * call, and the results are merged: the filters updated by any attempt, and the errors that are left.
 * A failed metadata download (pullMetadata returns null) gets the same retries ({@link #finishMetadata}).
 * Never on the main thread; any problem returns the original result unchanged.
 */
@SuppressWarnings("unused")
public final class FilterUpdateRetry {

    private static final String TAG = "AdGuardFLM";
    private static final int ATTEMPTS = 2;
    private static final long PAUSE_MS = 1500;
    /** Bit of UpdateResult.copy$default's mask that keeps the unknown fields of the receiver. */
    private static final int KEEP_UNKNOWN_FIELDS = 8;

    /** The arguments of the update call running on this thread (the call itself never re-enters). */
    private static final ThreadLocal<Object[]> PENDING = new ThreadLocal<>();
    /** True while this thread runs a retry: the nested call is left alone. */
    private static final ThreadLocal<Boolean> RETRYING = new ThreadLocal<>();

    private FilterUpdateRetry() {
    }

    /** Start of FlmAdapterImpl.updateFiltersByIds(ids, ignoreFiltersExpiration, looseTimeout, ignoreFiltersStatus). */
    public static void beginByIds(List<?> ids, boolean ignoreExpiration, int looseTimeout, boolean ignoreStatus) {
        if (!Boolean.TRUE.equals(RETRYING.get())) {
            PENDING.set(new Object[] { "updateFiltersByIds", ids, ignoreExpiration, looseTimeout, ignoreStatus });
        }
    }

    /** Start of FlmAdapterImpl.forceUpdateFiltersByIds(ids, looseTimeout). */
    public static void beginForce(List<?> ids, int looseTimeout) {
        if (!Boolean.TRUE.equals(RETRYING.get())) {
            PENDING.set(new Object[] { "forceUpdateFiltersByIds", ids, looseTimeout });
        }
    }

    /** Right before each return of the two calls: the result to return instead (the same one unless a retry helped). */
    public static Object finish(Object result, Object adapter) {
        if (Boolean.TRUE.equals(RETRYING.get())) {
            return result;
        }
        final Object[] call = PENDING.get();
        PENDING.remove();
        try {
            if (call == null || adapter == null || Looper.myLooper() == Looper.getMainLooper()) {
                return result;
            }
            return retry(result, adapter, call);
        } catch (Throwable failure) {
            Log.w(TAG, "filter download retry skipped", failure);
            if (failure instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return result;
        }
    }

    /**
     * Right before FlmAdapterImpl.pullMetadata returns: a failed metadata download (null) is tried again,
     * at most {@link #ATTEMPTS} times; without it the app reports the update as still pending.
     */
    public static Object finishMetadata(Object result, Object adapter) {
        if (result != null || adapter == null || Boolean.TRUE.equals(RETRYING.get())) {
            return result;
        }
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                return null;
            }
            final Method pull = adapter.getClass().getMethod("pullMetadata");
            for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
                Log.i(TAG, "retrying filter metadata download " + attempt + "/" + ATTEMPTS);
                Thread.sleep(PAUSE_MS * attempt);
                RETRYING.set(Boolean.TRUE);
                final Object again;
                try {
                    again = pull.invoke(adapter);
                } finally {
                    RETRYING.remove();
                }
                if (again != null) {
                    return again;
                }
            }
        } catch (Throwable failure) {
            Log.w(TAG, "filter metadata retry skipped", failure);
            if (failure instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
        }
        return null;
    }

    private static Object retry(Object result, Object adapter, Object[] call) throws Exception {
        final List<?> requested = (List<?>) call[1];
        Object merged = result;
        for (int attempt = 1; attempt <= ATTEMPTS; attempt++) {
            final List<Object> failed = (merged == null) ? new ArrayList<>(requested) : failedIds(merged);
            if (failed.isEmpty()) {
                break;
            }
            Log.i(TAG, "retrying filter download " + attempt + "/" + ATTEMPTS + ": ids=" + failed);
            Thread.sleep(PAUSE_MS * attempt);
            final Object again = invoke(adapter, call, failed);
            if (again == null) {
                continue;
            }
            merged = (merged == null) ? again : merge(merged, again, failed);
        }
        return merged;
    }

    /** Ids of the filters whose download failed with an HTTP client error (a broken transfer, not bad content). */
    private static List<Object> failedIds(Object result) throws Exception {
        final List<Object> ids = new ArrayList<>();
        for (Object error : errors(result)) {
            final Object http = error.getClass().getMethod("getHttp_client_error").invoke(error);
            if (http instanceof String && !((String) http).isEmpty()) {
                ids.add(error.getClass().getMethod("getFilter_id").invoke(error));
            }
        }
        return ids;
    }

    private static Object invoke(Object adapter, Object[] call, List<Object> ids) throws Exception {
        RETRYING.set(Boolean.TRUE);
        try {
            if ("updateFiltersByIds".equals(call[0])) {
                final Method method = adapter.getClass().getMethod("updateFiltersByIds", List.class, boolean.class,
                        int.class, boolean.class);
                return method.invoke(adapter, ids, call[2], call[3], call[4]);
            }
            final Method method = adapter.getClass().getMethod("forceUpdateFiltersByIds", List.class, int.class);
            return method.invoke(adapter, ids, call[2]);
        } finally {
            RETRYING.remove();
        }
    }

    /**
     * The first result with the filters the retry updated added, and the errors of the retried filters
     * replaced by the retry's own.
     */
    private static Object merge(Object first, Object again, List<Object> retried) throws Exception {
        final Set<Object> retriedIds = new HashSet<>(retried);
        final List<Object> updated = new ArrayList<>(updated(first));
        updated.addAll(updated(again));
        final List<Object> errors = new ArrayList<>();
        for (Object error : errors(first)) {
            if (!retriedIds.contains(error.getClass().getMethod("getFilter_id").invoke(error))) {
                errors.add(error);
            }
        }
        errors.addAll(errors(again));
        final int remaining = (Integer) first.getClass().getMethod("getRemaining_filters_count").invoke(first);
        final Method copy = copyDefault(first.getClass());
        return copy.invoke(null, first, updated, remaining, errors, null, KEEP_UNKNOWN_FIELDS, null);
    }

    private static List<?> updated(Object result) throws Exception {
        final Object list = result.getClass().getMethod("getUpdated_list").invoke(result);
        return (list instanceof List) ? (List<?>) list : new ArrayList<>();
    }

    private static List<?> errors(Object result) throws Exception {
        final Object list = result.getClass().getMethod("getFilters_errors").invoke(result);
        return (list instanceof List) ? (List<?>) list : new ArrayList<>();
    }

    /** UpdateResult.copy$default(result, updated_list, remaining_filters_count, filters_errors, unknownFields, mask, marker). */
    private static Method copyDefault(Class<?> type) {
        for (Method method : type.getDeclaredMethods()) {
            final Class<?>[] parameters = method.getParameterTypes();
            if ("copy$default".equals(method.getName()) && Modifier.isStatic(method.getModifiers())
                    && parameters.length == 7 && parameters[0] == type && parameters[1] == List.class
                    && parameters[2] == int.class && parameters[3] == List.class && parameters[5] == int.class) {
                method.setAccessible(true);
                return method;
            }
        }
        throw new IllegalStateException("UpdateResult.copy$default not found");
    }
}
