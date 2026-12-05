package app.geminipatch.extension;

import android.util.Log;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Merges Task-mode (Remy Agent) threads from RobinService/ListRemyGoals into the drawer thread
 * list returned by ConversationThreadsFetcher when GMS Phenotype server experiment tokens are
 * unavailable under microG.
 *
 * Without Phenotype experiment tokens in x-goog-ext-202964622-bin, Google's ListConversations RPC
 * only returns legacy Chat-mode threads and omits Remy Agent/Task threads. This helper wraps the
 * Kotlin coroutine Continuation of the first-page fetcher (non-blocking, coroutine-native), calls
 * the app's own ListRemyGoals RPC after NonPinned ListConversations completes, synthesizes
 * matching thread entries (including title, timestamp, pinned flag, state, unread dot, and
 * isAgentChat=true), deduplicates by conversation ID, respects the active filter dropdown, and
 * falls back silently to the original Chat-mode list on any RPC error.
 */
public final class AgentTasksMerger {
    private static final String TAG = "GeminiPatch";
    private static final int REMY_PAGE_SIZE = 50;
    private static final int REMY_MAX_PAGES = 3;

    // Lggfx bitfield0 presence masks (verified from Lbafu;->k)
    private static final int GOAL_HAS_CREATED_AT = 0x20;   // 32
    private static final int GOAL_HAS_UPDATED_AT = 0x40;   // 64
    private static final int GOAL_HAS_LAST_SEEN_AT = 0x100; // 256

    // Lggkq bitfield0 presence masks (verified from Lggkq;->dynamicMethod & Lcccc;->r)
    private static final int THREAD_HAS_ID = 0x01;
    private static final int THREAD_HAS_TITLE = 0x02;
    private static final int THREAD_HAS_PINNED = 0x04;
    private static final int THREAD_HAS_TIMESTAMP = 0x20;
    private static final int THREAD_HAS_UNREAD = 0x80;
    private static final int THREAD_HAS_AGENT = 0x1000;
    private static final int THREAD_HAS_STATE = 0x10000;

    // Lghqe bitfield0 presence mask for unread count field (verified from Laofx;->v)
    private static final int UNREAD_HAS_COUNT = 0x02;

    // Lguoa ClientConversationState proto enum numbers
    private static final int STATE_UNSPECIFIED = 0;
    private static final int STATE_IDLE = 1;
    private static final int STATE_RUNNING = 2;
    private static final int STATE_WAITING_FOR_USER = 3;
    private static final int STATE_COMPLETED = 4;
    private static final int STATE_FAILED = 5;
    private static final int STATE_CANCELLED = 6;

    // Laoox filter enum ordinals (verified from Laoox.<clinit> & Laoem;->a)
    private static final int FILTER_ALL = 0;
    private static final int FILTER_READY = 1;
    private static final int FILTER_NEEDS_ATTENTION = 2;
    private static final int FILTER_IN_PROGRESS = 3;

    private static volatile Handles cachedHandles;
    private static volatile String cachedConfig;

    private AgentTasksMerger() {}

    /**
     * Wraps the caller's Kotlin Continuation on initial entry to Laoem;->g so that once
     * NonPinned ListConversations completes, Remy Agent goals are fetched via ListRemyGoals
     * and merged into the returned ListWithToken.
     */
    public static Object wrapContinuation(
            Object fetcher, Object filterEnum, Object originalCont, String config) {
        if (fetcher == null || originalCont == null || config == null) {
            return originalCont;
        }
        try {
            Handles h = getHandles(fetcher.getClass().getClassLoader(), config);
            int filterOrdinal = (filterEnum instanceof Enum<?>) ? ((Enum<?>) filterEnum).ordinal() : FILTER_ALL;
            return createMergeProxy(h, fetcher, filterOrdinal, originalCont);
        } catch (Throwable t) {
            Log.w(TAG, "AgentTasksMerger: init failed, falling back to unmodified list", t);
            return originalCont;
        }
    }

    private static Object createMergeProxy(
            final Handles h,
            final Object fetcher,
            final int filterOrdinal,
            final Object originalCont) {
        final AtomicBoolean resumed = new AtomicBoolean(false);
        return Proxy.newProxyInstance(
                h.classLoader,
                new Class<?>[] {h.continuationClass},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        String name = method.getName();
                        if (h.continuationGetContextMethod.equals(name) && (args == null || args.length == 0)) {
                            return h.getContextMethod.invoke(originalCont);
                        }
                        if (h.continuationResumeMethod.equals(name) && args != null && args.length == 1) {
                            onConversationsComplete(h, fetcher, filterOrdinal, originalCont, resumed, args[0]);
                            return null;
                        }
                        return handleObjectMethod(proxy, name, args, "AgentTasksMergeContinuation");
                    }
                });
    }

    private static void onConversationsComplete(
            Handles h,
            Object fetcher,
            int filterOrdinal,
            Object originalCont,
            AtomicBoolean resumed,
            Object outcome) {
        try {
            if (outcome == null || !h.listWithTokenClass.isInstance(outcome)) {
                resumeOnce(h, originalCont, resumed, outcome);
                return;
            }
            Object nextToken = h.listWithTokenTokenField.get(outcome);
            if (nextToken != null && h.pageTokenIsPinnedField.getBoolean(nextToken)) {
                // Still paginating pinned conversations; NonPinned transition will run next.
                resumeOnce(h, originalCont, resumed, outcome);
                return;
            }
            Object service = h.fetcherServiceField.get(fetcher);
            if (service == null) {
                resumeOnce(h, originalCont, resumed, outcome);
                return;
            }
            List<Object> collectedGoals = new ArrayList<Object>();
            fetchGoalsPage(h, service, filterOrdinal, originalCont, resumed, outcome, collectedGoals, null, 0);
        } catch (Throwable t) {
            Log.w(TAG, "AgentTasksMerger: failed before ListRemyGoals, returning chat list", t);
            resumeOnce(h, originalCont, resumed, outcome);
        }
    }

    private static void fetchGoalsPage(
            final Handles h,
            final Object service,
            final int filterOrdinal,
            final Object originalCont,
            final AtomicBoolean resumed,
            final Object originalOutcome,
            final List<Object> collectedGoals,
            final String pageToken,
            final int pageIndex) {
        try {
            Object pageCont = Proxy.newProxyInstance(
                    h.classLoader,
                    new Class<?>[] {h.continuationClass},
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                            String name = method.getName();
                            if (h.continuationGetContextMethod.equals(name) && (args == null || args.length == 0)) {
                                return h.getContextMethod.invoke(originalCont);
                            }
                            if (h.continuationResumeMethod.equals(name) && args != null && args.length == 1) {
                                onGoalsPageComplete(
                                        h, service, filterOrdinal, originalCont, resumed,
                                        originalOutcome, collectedGoals, pageToken, pageIndex, args[0]);
                                return null;
                            }
                            return handleObjectMethod(proxy, name, args, "AgentTasksPageContinuation");
                        }
                    });
            Object result = h.listRemyGoalsMethod.invoke(
                    service,
                    Integer.valueOf(REMY_PAGE_SIZE),
                    pageToken,
                    Integer.valueOf(0),
                    null,
                    null,
                    pageCont);
            if (result != h.coroutineSuspended) {
                onGoalsPageComplete(
                        h, service, filterOrdinal, originalCont, resumed,
                        originalOutcome, collectedGoals, pageToken, pageIndex, result);
            }
        } catch (InvocationTargetException ite) {
            Throwable cause = ite.getCause() != null ? ite.getCause() : ite;
            if (cause instanceof CancellationException) {
                resumeFailure(h, originalCont, resumed, cause, originalOutcome);
            } else {
                Log.w(TAG, "AgentTasksMerger: ListRemyGoals invocation error, merging collected goals", cause);
                finishMerge(h, filterOrdinal, originalCont, resumed, originalOutcome, collectedGoals);
            }
        } catch (Throwable t) {
            Log.w(TAG, "AgentTasksMerger: unexpected error starting ListRemyGoals", t);
            finishMerge(h, filterOrdinal, originalCont, resumed, originalOutcome, collectedGoals);
        }
    }

    private static void onGoalsPageComplete(
            Handles h,
            Object service,
            int filterOrdinal,
            Object originalCont,
            AtomicBoolean resumed,
            Object originalOutcome,
            List<Object> collectedGoals,
            String prevPageToken,
            int pageIndex,
            Object pageOutcome) {
        try {
            if (pageOutcome != null && h.failureClass.isInstance(pageOutcome)) {
                Throwable err = (Throwable) h.failureField.get(pageOutcome);
                if (err instanceof CancellationException) {
                    resumeOnce(h, originalCont, resumed, pageOutcome);
                    return;
                }
                Log.w(TAG, "AgentTasksMerger: ListRemyGoals RPC failed, using fallback", err);
                finishMerge(h, filterOrdinal, originalCont, resumed, originalOutcome, collectedGoals);
                return;
            }
            if (pageOutcome != null && h.goalsResponseClass.isInstance(pageOutcome)) {
                List<?> items = (List<?>) h.goalsResponseItemsField.get(pageOutcome);
                if (items != null && !items.isEmpty()) {
                    collectedGoals.addAll(items);
                    String nextToken = (String) h.goalsResponseNextTokenField.get(pageOutcome);
                    if (pageIndex + 1 < REMY_MAX_PAGES
                            && nextToken != null
                            && !nextToken.isEmpty()
                            && !nextToken.equals(prevPageToken)) {
                        fetchGoalsPage(
                                h, service, filterOrdinal, originalCont, resumed,
                                originalOutcome, collectedGoals, nextToken, pageIndex + 1);
                        return;
                    }
                }
            }
            finishMerge(h, filterOrdinal, originalCont, resumed, originalOutcome, collectedGoals);
        } catch (Throwable t) {
            Log.w(TAG, "AgentTasksMerger: failed processing ListRemyGoals response", t);
            resumeOnce(h, originalCont, resumed, originalOutcome);
        }
    }

    private static void finishMerge(
            Handles h,
            int filterOrdinal,
            Object originalCont,
            AtomicBoolean resumed,
            Object originalOutcome,
            List<Object> collectedGoals) {
        if (collectedGoals.isEmpty()) {
            resumeOnce(h, originalCont, resumed, originalOutcome);
            return;
        }
        try {
            List<?> baseList = (List<?>) h.listWithTokenListField.get(originalOutcome);
            Object nextToken = h.listWithTokenTokenField.get(originalOutcome);
            List<Object> merged = new ArrayList<Object>(
                    (baseList != null ? baseList.size() : 0) + collectedGoals.size());
            Set<String> seenIds = new HashSet<String>();
            if (baseList != null) {
                for (Object item : baseList) {
                    if (item == null) {
                        continue;
                    }
                    merged.add(item);
                    String id = (String) h.threadIdField.get(item);
                    if (id != null && !id.isEmpty()) {
                        seenIds.add(id);
                    }
                }
            }
            int added = 0;
            for (Object goal : collectedGoals) {
                if (goal == null) {
                    continue;
                }
                Object thread = buildThreadFromGoal(h, goal, filterOrdinal, seenIds);
                if (thread != null) {
                    merged.add(thread);
                    added++;
                }
            }
            if (added == 0) {
                resumeOnce(h, originalCont, resumed, originalOutcome);
                return;
            }
            Object mergedOutcome = h.listWithTokenCtor.newInstance(merged, nextToken);
            resumeOnce(h, originalCont, resumed, mergedOutcome);
        } catch (Throwable t) {
            Log.w(TAG, "AgentTasksMerger: merge failed, returning original list", t);
            resumeOnce(h, originalCont, resumed, originalOutcome);
        }
    }

    private static Object buildThreadFromGoal(
            Handles h, Object goal, int filterOrdinal, Set<String> seenIds) throws Exception {
        String convId = extractConversationId(h, goal);
        if (convId == null || seenIds.contains(convId)) {
            return null;
        }
        String title = (String) h.goalTitleField.get(goal);
        if (title == null || title.trim().isEmpty()) {
            return null;
        }
        int convState = mapGoalStatusToConversationState(h.goalStatusField.getInt(goal));
        if (!matchesFilter(filterOrdinal, convState)) {
            return null;
        }

        int goalBits = h.goalBitfieldField.getInt(goal);
        boolean isPinned = h.goalPinnedField.getBoolean(goal);

        Object timestamp = null;
        if ((goalBits & GOAL_HAS_UPDATED_AT) != 0) {
            timestamp = h.goalUpdatedAtField.get(goal);
        }
        if (timestamp == null && (goalBits & GOAL_HAS_CREATED_AT) != 0) {
            timestamp = h.goalCreatedAtField.get(goal);
        }

        boolean isUnread = computeIsUnread(h, goal, goalBits);

        Object builder = h.protoCreateBuilderMethod.invoke(h.threadDefaultInstance);
        h.protoCopyOnWriteMethod.invoke(builder);
        Object msg = h.protoBuilderInstanceField.get(builder);

        int mask = THREAD_HAS_ID | THREAD_HAS_TITLE | THREAD_HAS_PINNED | THREAD_HAS_AGENT | THREAD_HAS_STATE;
        h.threadIdField.set(msg, convId);
        h.threadTitleField.set(msg, title);
        h.threadPinnedField.setBoolean(msg, isPinned);
        h.threadAgentField.setBoolean(msg, true);
        h.threadStateField.setInt(msg, convState);

        if (timestamp != null) {
            h.threadTimestampField.set(msg, timestamp);
            mask |= THREAD_HAS_TIMESTAMP;
        }
        if (isUnread && h.unreadOneInstance != null) {
            h.threadUnreadField.set(msg, h.unreadOneInstance);
            mask |= THREAD_HAS_UNREAD;
        }
        h.threadBitfieldField.setInt(msg, mask);

        Object built = h.protoBuildMethod.invoke(builder);
        seenIds.add(convId);
        return built;
    }

    private static String extractConversationId(Handles h, Object goal) throws Exception {
        List<?> convs = (List<?>) h.goalConvsField.get(goal);
        if (convs == null || convs.isEmpty()) {
            return null;
        }
        for (Object ref : convs) {
            if (ref == null) {
                continue;
            }
            String id = (String) h.goalConvRefIdField.get(ref);
            if (id != null && !id.trim().isEmpty()) {
                return id;
            }
        }
        return null;
    }

    /** Exact replica of Lbafu;->k unread check: updatedAt present and (lastSeenAt absent || updatedAt > lastSeenAt). */
    private static boolean computeIsUnread(Handles h, Object goal, int goalBits) throws Exception {
        if ((goalBits & GOAL_HAS_UPDATED_AT) == 0) {
            return false;
        }
        if ((goalBits & GOAL_HAS_LAST_SEEN_AT) == 0) {
            return true;
        }
        Object updated = h.goalUpdatedAtField.get(goal);
        Object seen = h.goalLastSeenAtField.get(goal);
        long uSec = updated != null ? h.timestampSecondsField.getLong(updated) : 0L;
        int uNano = updated != null ? h.timestampNanosField.getInt(updated) : 0;
        long sSec = seen != null ? h.timestampSecondsField.getLong(seen) : 0L;
        int sNano = seen != null ? h.timestampNanosField.getInt(seen) : 0;
        return uSec > sSec || (uSec == sSec && uNano > sNano);
    }

    /** Exact mapping from Lggfx.d -> La;->bl -> Lbafu;->k (Lbaci) -> ThreadsIaViewModelV3;->o (Lguoa). */
    private static int mapGoalStatusToConversationState(int goalStatus) {
        switch (goalStatus) {
            case 1: // Running
            case 5: // Running
            case 6: // Queued
                return STATE_RUNNING;
            case 2: // Done
                return STATE_COMPLETED;
            case 3: // Failed
                return STATE_FAILED;
            case 4: // Blocked
                return STATE_WAITING_FOR_USER;
            case 7: // Cancelled
                return STATE_CANCELLED;
            default:
                return STATE_UNSPECIFIED;
        }
    }

    /** Exact filter predicate matching Laoem;->a for Laoox ordinals. */
    private static boolean matchesFilter(int filterOrdinal, int convState) {
        switch (filterOrdinal) {
            case FILTER_READY:
                return convState == STATE_COMPLETED || convState == STATE_IDLE;
            case FILTER_NEEDS_ATTENTION:
                return convState == STATE_WAITING_FOR_USER || convState == STATE_FAILED;
            case FILTER_IN_PROGRESS:
                return convState == STATE_RUNNING;
            case FILTER_ALL:
            default:
                return true;
        }
    }

    private static void resumeFailure(
            Handles h, Object originalCont, AtomicBoolean resumed, Throwable cause, Object fallback) {
        try {
            Object failure = h.failureCtor.newInstance(cause);
            resumeOnce(h, originalCont, resumed, failure);
        } catch (Throwable t) {
            resumeOnce(h, originalCont, resumed, fallback);
        }
    }

    private static void resumeOnce(Handles h, Object originalCont, AtomicBoolean resumed, Object result) {
        if (!resumed.compareAndSet(false, true)) {
            return;
        }
        try {
            h.resumeWithMethod.invoke(originalCont, result);
        } catch (Throwable t) {
            Log.e(TAG, "AgentTasksMerger: failed to resume continuation", t);
        }
    }

    private static Object handleObjectMethod(Object proxy, String name, Object[] args, String label) {
        if ("toString".equals(name)) {
            return label;
        }
        if ("hashCode".equals(name)) {
            return Integer.valueOf(System.identityHashCode(proxy));
        }
        if ("equals".equals(name)) {
            return Boolean.valueOf(args != null && args.length == 1 && proxy == args[0]);
        }
        return null;
    }

    private static Handles getHandles(ClassLoader cl, String config) throws Exception {
        Handles h = cachedHandles;
        if (h != null && config.equals(cachedConfig)) {
            return h;
        }
        synchronized (AgentTasksMerger.class) {
            h = cachedHandles;
            if (h != null && config.equals(cachedConfig)) {
                return h;
            }
            h = new Handles(cl, parseConfig(config));
            cachedHandles = h;
            cachedConfig = config;
            return h;
        }
    }

    private static Map<String, String> parseConfig(String config) {
        Map<String, String> map = new HashMap<String, String>();
        int start = 0;
        int len = config.length();
        while (start < len) {
            int sep = config.indexOf('|', start);
            if (sep < 0) {
                sep = len;
            }
            int eq = config.indexOf('=', start);
            if (eq > start && eq < sep) {
                map.put(config.substring(start, eq), config.substring(eq + 1, sep));
            }
            start = sep + 1;
        }
        return map;
    }

    private static Class<?> loadDesc(ClassLoader cl, Map<String, String> cfg, String key) throws Exception {
        String desc = cfg.get(key);
        if (desc == null || desc.isEmpty()) {
            throw new IllegalArgumentException("Missing config key: " + key);
        }
        String className = desc;
        if (className.startsWith("L") && className.endsWith(";")) {
            className = className.substring(1, className.length() - 1).replace('/', '.');
        }
        return Class.forName(className, false, cl);
    }

    private static Field getField(Class<?> cls, Map<String, String> cfg, String key) throws Exception {
        String name = req(cfg, key);
        Field f = cls.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static Method getMethod(Class<?> cls, String name, Class<?>... paramTypes) throws Exception {
        Method m;
        try {
            m = cls.getMethod(name, paramTypes);
        } catch (NoSuchMethodException e) {
            m = cls.getDeclaredMethod(name, paramTypes);
        }
        m.setAccessible(true);
        return m;
    }

    private static String req(Map<String, String> cfg, String key) {
        String val = cfg.get(key);
        if (val == null || val.isEmpty()) {
            throw new IllegalArgumentException("Missing config key: " + key);
        }
        return val;
    }

    private static final class Handles {
        final ClassLoader classLoader;
        final Class<?> continuationClass;
        final String continuationGetContextMethod;
        final String continuationResumeMethod;
        final Method getContextMethod;
        final Method resumeWithMethod;
        final Object coroutineSuspended;
        final Class<?> failureClass;
        final Field failureField;
        final Constructor<?> failureCtor;
        final Field fetcherServiceField;
        final Method listRemyGoalsMethod;
        final Class<?> listWithTokenClass;
        final Field listWithTokenListField;
        final Field listWithTokenTokenField;
        final Constructor<?> listWithTokenCtor;
        final Field pageTokenIsPinnedField;
        final Class<?> goalsResponseClass;
        final Field goalsResponseItemsField;
        final Field goalsResponseNextTokenField;
        final Field goalBitfieldField;
        final Field goalStatusField;
        final Field goalTitleField;
        final Field goalCreatedAtField;
        final Field goalUpdatedAtField;
        final Field goalConvsField;
        final Field goalLastSeenAtField;
        final Field goalPinnedField;
        final Field goalConvRefIdField;
        final Field timestampSecondsField;
        final Field timestampNanosField;
        final Method protoCreateBuilderMethod;
        final Method protoCopyOnWriteMethod;
        final Method protoBuildMethod;
        final Field protoBuilderInstanceField;
        final Object threadDefaultInstance;
        final Field threadBitfieldField;
        final Field threadIdField;
        final Field threadTitleField;
        final Field threadPinnedField;
        final Field threadTimestampField;
        final Field threadUnreadField;
        final Field threadAgentField;
        final Field threadStateField;
        final Object unreadOneInstance;

        Handles(ClassLoader cl, Map<String, String> cfg) throws Exception {
            this.classLoader = cl;
            this.continuationClass = loadDesc(cl, cfg, "continuationClass");
            this.continuationGetContextMethod = req(cfg, "continuationGetContextMethod");
            this.continuationResumeMethod = req(cfg, "continuationResumeMethod");
            this.getContextMethod = getMethod(continuationClass, continuationGetContextMethod);
            this.resumeWithMethod = getMethod(continuationClass, continuationResumeMethod, Object.class);

            Class<?> suspendedClass = loadDesc(cl, cfg, "suspendedClass");
            this.coroutineSuspended = getField(suspendedClass, cfg, "suspendedField").get(null);

            this.failureClass = loadDesc(cl, cfg, "failureClass");
            this.failureField = getField(failureClass, cfg, "failureField");
            this.failureCtor = failureClass.getDeclaredConstructor(Throwable.class);
            this.failureCtor.setAccessible(true);

            Class<?> fetcherClass = loadDesc(cl, cfg, "fetcherClass");
            this.fetcherServiceField = getField(fetcherClass, cfg, "fetcherServiceField");

            Class<?> serviceClass = loadDesc(cl, cfg, "serviceClass");
            this.listRemyGoalsMethod = getMethod(
                    serviceClass,
                    req(cfg, "listRemyGoalsMethod"),
                    int.class, String.class, int.class, String.class, String.class, continuationClass);

            this.listWithTokenClass = loadDesc(cl, cfg, "listWithTokenClass");
            this.listWithTokenListField = getField(listWithTokenClass, cfg, "listWithTokenListField");
            this.listWithTokenTokenField = getField(listWithTokenClass, cfg, "listWithTokenTokenField");
            Class<?> pageTokenClass = loadDesc(cl, cfg, "pageTokenClass");
            this.listWithTokenCtor = listWithTokenClass.getDeclaredConstructor(List.class, pageTokenClass);
            this.listWithTokenCtor.setAccessible(true);
            this.pageTokenIsPinnedField = getField(pageTokenClass, cfg, "pageTokenIsPinnedField");

            this.goalsResponseClass = loadDesc(cl, cfg, "goalsResponseClass");
            this.goalsResponseItemsField = getField(goalsResponseClass, cfg, "goalsResponseItemsField");
            this.goalsResponseNextTokenField = getField(goalsResponseClass, cfg, "goalsResponseNextTokenField");

            Class<?> goalClass = loadDesc(cl, cfg, "goalClass");
            this.goalBitfieldField = getField(goalClass, cfg, "goalBitfieldField");
            this.goalStatusField = getField(goalClass, cfg, "goalStatusField");
            this.goalTitleField = getField(goalClass, cfg, "goalTitleField");
            this.goalCreatedAtField = getField(goalClass, cfg, "goalCreatedAtField");
            this.goalUpdatedAtField = getField(goalClass, cfg, "goalUpdatedAtField");
            this.goalConvsField = getField(goalClass, cfg, "goalConvsField");
            this.goalLastSeenAtField = getField(goalClass, cfg, "goalLastSeenAtField");
            this.goalPinnedField = getField(goalClass, cfg, "goalPinnedField");

            Class<?> goalConvRefClass = loadDesc(cl, cfg, "goalConvRefClass");
            this.goalConvRefIdField = getField(goalConvRefClass, cfg, "goalConvRefIdField");

            Class<?> timestampClass = loadDesc(cl, cfg, "timestampClass");
            this.timestampSecondsField = getField(timestampClass, cfg, "timestampSecondsField");
            this.timestampNanosField = getField(timestampClass, cfg, "timestampNanosField");

            Class<?> protoMessageClass = loadDesc(cl, cfg, "protoMessageClass");
            this.protoCreateBuilderMethod = getMethod(protoMessageClass, req(cfg, "protoCreateBuilderMethod"));
            Class<?> protoBuilderClass = loadDesc(cl, cfg, "protoBuilderClass");
            this.protoCopyOnWriteMethod = getMethod(protoBuilderClass, req(cfg, "protoCopyOnWriteMethod"));
            this.protoBuildMethod = getMethod(protoBuilderClass, req(cfg, "protoBuildMethod"));
            this.protoBuilderInstanceField = getField(protoBuilderClass, cfg, "protoBuilderInstanceField");

            Class<?> threadClass = loadDesc(cl, cfg, "threadClass");
            this.threadDefaultInstance = getField(threadClass, cfg, "threadDefaultInstanceField").get(null);
            this.threadBitfieldField = getField(threadClass, cfg, "threadBitfieldField");
            this.threadIdField = getField(threadClass, cfg, "threadIdField");
            this.threadTitleField = getField(threadClass, cfg, "threadTitleField");
            this.threadPinnedField = getField(threadClass, cfg, "threadPinnedField");
            this.threadTimestampField = getField(threadClass, cfg, "threadTimestampField");
            this.threadUnreadField = getField(threadClass, cfg, "threadUnreadField");
            this.threadAgentField = getField(threadClass, cfg, "threadAgentField");
            this.threadStateField = getField(threadClass, cfg, "threadStateField");

            Class<?> unreadClass = loadDesc(cl, cfg, "unreadClass");
            Object unreadDefault = getField(unreadClass, cfg, "unreadDefaultInstanceField").get(null);
            Field unreadBitfield = getField(unreadClass, cfg, "unreadBitfieldField");
            Field unreadCount = getField(unreadClass, cfg, "unreadCountField");
            Object uBuilder = protoCreateBuilderMethod.invoke(unreadDefault);
            protoCopyOnWriteMethod.invoke(uBuilder);
            Object uMsg = protoBuilderInstanceField.get(uBuilder);
            unreadBitfield.setInt(uMsg, UNREAD_HAS_COUNT);
            unreadCount.setLong(uMsg, 1L);
            this.unreadOneInstance = protoBuildMethod.invoke(uBuilder);
        }
    }
}
