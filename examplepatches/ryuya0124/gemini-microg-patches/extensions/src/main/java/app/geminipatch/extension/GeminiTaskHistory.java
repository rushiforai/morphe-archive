package app.geminipatch.extension;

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

public final class GeminiTaskHistory {
    private static final int PAGE_SIZE = 50;
    private static final int PAGE_LIMIT = 4;

    private GeminiTaskHistory() {}

    /** Runs at the ordinary first history-page call site, where the existing service is account-scoped. */
    public static Object load(Object fetcher, Object[] arguments, String profile) throws Throwable {
        Bindings bindings = new Bindings(fetcher, profile);
        Method history = fetcher.getClass().getDeclaredMethod(bindings.name("historyMethod"), bindings.historyParameters());
        history.setAccessible(true);
        Flow flow;
        try {
            flow = new Flow(bindings, fetcher, arguments);
        } catch (ReflectiveOperationException | RuntimeException failure) {
            return call(history, fetcher, arguments);
        }
        if (arguments[0] != null || !flow.supportsFilter()) return call(history, fetcher, arguments);

        Object[] wrapped = arguments.clone();
        wrapped[wrapped.length - 1] = flow.continuation(new Receive() {
            @Override public void accept(Object value) throws Throwable { flow.historyFinished(value); }
        });
        Object result = call(history, fetcher, wrapped);
        return result == flow.suspended ? result : flow.afterHistory(result);
    }

    private interface Receive {
        void accept(Object outcome) throws Throwable;
    }

    private static final class Flow {
        final Bindings binding;
        final Object original;
        final Object service;
        final Object suspended;
        final Method listGoals;
        final boolean singlePage;
        final Method resume;
        final Class<?> continuationType;
        final String filter;
        final AtomicBoolean finished = new AtomicBoolean();
        final Set<String> seenTokens = new HashSet<>();
        final List<Object> goals = new ArrayList<>();
        Object historyPage;

        Flow(Bindings binding, Object fetcher, Object[] arguments) throws ReflectiveOperationException {
            this.binding = binding;
            original = arguments[arguments.length - 1];
            filter = arguments[1] instanceof Enum<?> ? ((Enum<?>) arguments[1]).name() : "ALL";
            continuationType = binding.type("continuationClass");
            resume = continuationType.getMethod("resumeWith", Object.class);
            suspended = binding.type("suspendedClass").getField(binding.name("suspendedField")).get(null);
            service = field(fetcher, binding.name("serviceField"));
            singlePage = "true".equals(binding.name("singleGoalsPage"));
            Class<?>[] parameters = singlePage
                    ? new Class<?>[] { int.class, continuationType }
                    : new Class<?>[] { int.class, String.class, int.class, String.class, String.class, continuationType };
            listGoals = binding.type("serviceClass").getDeclaredMethod(binding.name("goalsMethod"), parameters);
            listGoals.setAccessible(true);
        }

        boolean supportsFilter() {
            return "ALL".equals(filter) || "READY".equals(filter) ||
                    "NEEDS_ATTENTION".equals(filter) || "IN_PROGRESS".equals(filter);
        }

        Object continuation(Receive receive) {
            InvocationHandler handler = new InvocationHandler() {
                @Override public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                    switch (method.getName()) {
                        case "resumeWith": receive.accept(args[0]); return null;
                        case "getContext": return call(method, original);
                        case "equals": return proxy == args[0];
                        case "hashCode": return System.identityHashCode(proxy);
                        case "toString": return "Gemini history continuation";
                        default: throw new IllegalStateException(method.getName());
                    }
                }
            };
            return Proxy.newProxyInstance(continuationType.getClassLoader(),
                    new Class<?>[] { continuationType }, handler);
        }

        void historyFinished(Object outcome) throws Throwable {
            deliver(afterHistory(outcome));
        }

        Object afterHistory(Object outcome) throws Throwable {
            if (!binding.type("historyPageClass").isInstance(outcome)) return outcome;
            historyPage = outcome;
            return request(null, 0);
        }

        Object request(String token, int pageIndex) throws Throwable {
            Object outcome;
            try {
                Object callback = continuation(new Receive() {
                    @Override public void accept(Object value) throws Throwable { deliver(receiveGoals(value, pageIndex)); }
                });
                outcome = singlePage ? call(listGoals, service, PAGE_SIZE, callback)
                        : call(listGoals, service, PAGE_SIZE, token, 0, null, null, callback);
            } catch (CancellationException cancelled) {
                throw cancelled;
            } catch (Exception | LinkageError unavailable) {
                return merge();
            }
            return outcome == suspended ? suspended : receiveGoals(outcome, pageIndex);
        }

        Object receiveGoals(Object outcome, int pageIndex) throws Throwable {
            Object next = null;
            try {
                if (binding.type("failureClass").isInstance(outcome)) {
                    Object error = field(outcome, binding.name("failureField"));
                    if (error instanceof CancellationException) return outcome;
                } else if (binding.type("goalsPageClass").isInstance(outcome)) {
                    goals.addAll(asList(field(outcome, binding.name("goalsField"))));
                    if (!singlePage) next = field(outcome, binding.name("goalsTokenField"));
                }
            } catch (ReflectiveOperationException | RuntimeException | LinkageError changed) {
                return historyPage;
            }
            if (next instanceof String && !((String) next).isEmpty() &&
                    pageIndex + 1 < PAGE_LIMIT && seenTokens.add((String) next)) {
                return request((String) next, pageIndex + 1);
            }
            return merge();
        }

        Object merge() {
            try {
                List<?> existing = asList(field(historyPage, binding.name("rowsField")));
                List<Object> rows = new ArrayList<>(existing);
                Set<String> seen = new HashSet<>();
                for (Object row : existing) seen.add((String) field(row, binding.name("threadIdField")));
                for (Object goal : goals) {
                    Object row = buildRow(goal, seen);
                    if (row != null) insertInHistory(rows, row);
                }
                if (rows.size() == existing.size()) return historyPage;
                java.lang.reflect.Constructor<?> page = historyPage.getClass().getDeclaredConstructor(List.class, binding.type("chatTokenClass"));
                page.setAccessible(true);
                return page.newInstance(rows, field(historyPage, binding.name("chatTokenField")));
            } catch (ReflectiveOperationException | RuntimeException | LinkageError changed) {
                return historyPage;
            }
        }

        void insertInHistory(List<Object> rows, Object added) throws ReflectiveOperationException {
            boolean pinned = (boolean) field(added, binding.name("threadPinnedField"));
            Object time = field(added, binding.name("threadTimeField"));
            for (int index = 0; index < rows.size(); index++) {
                Object present = rows.get(index);
                boolean alreadyPinned = (boolean) field(present, binding.name("threadPinnedField"));
                Object presentTime = field(present, binding.name("threadTimeField"));
                if ((pinned && !alreadyPinned) || (pinned == alreadyPinned && time != null
                        && (presentTime == null || newer(time, presentTime)))) {
                    rows.add(index, added);
                    return;
                }
            }
            rows.add(added);
        }

        Object buildRow(Object goal, Set<String> seen) throws ReflectiveOperationException {
            List<?> conversations = asList(field(goal, binding.name("goalConversationsField")));
            if (conversations.isEmpty()) return null;
            String id = (String) field(conversations.get(0), binding.name("goalConversationIdField"));
            if (id == null || id.isEmpty() || seen.contains(id)) return null;
            int state = stateOf((int) field(goal, binding.name("goalStatusField")));
            if (!accept(state)) return null;

            Object created = field(goal, binding.name("goalCreatedField"));
            Object updated = field(goal, binding.name("goalUpdatedField"));
            Object when = updated != null ? updated : created;
            Object viewed = field(goal, binding.name("goalSeenField"));
            MessageBuilder thread = new MessageBuilder(binding.type("threadClass"), binding.name("threadDefaultField"));
            Object row = thread.instance;
            int present = 0x10000 | 0x1000 | 0x04 | 0x02 | 0x01;
            set(row, binding.name("threadIdField"), id);
            set(row, binding.name("threadTitleField"), field(goal, binding.name("goalTitleField")));
            set(row, binding.name("threadPinnedField"), field(goal, binding.name("goalPinnedField")));
            set(row, binding.name("threadAgentField"), true);
            set(row, binding.name("threadStateField"), state);
            if (when != null) {
                set(row, binding.name("threadTimeField"), when);
                present |= 0x20;
                if (viewed == null || newer(when, viewed)) {
                    MessageBuilder unread = new MessageBuilder(binding.type("unreadClass"), binding.name("unreadDefaultField"));
                    set(unread.instance, binding.name("unreadPresenceField"), 2);
                    set(unread.instance, binding.name("unreadCountField"), 1L);
                    set(row, binding.name("threadUnreadField"), unread.build());
                    present |= 0x80;
                }
            }
            set(row, binding.name("threadPresenceField"), present);
            seen.add(id);
            return thread.build();
        }

        boolean newer(Object timestamp, Object seen) throws ReflectiveOperationException {
            int compare = Long.compare((long) field(timestamp, binding.name("timestampSecondsField")), (long) field(seen, binding.name("timestampSecondsField")));
            return compare != 0 ? compare > 0 : (int) field(timestamp, binding.name("timestampNanosField")) > (int) field(seen, binding.name("timestampNanosField"));
        }

        boolean accept(int state) {
            switch (filter) {
                case "READY": return state == 4 || state == 1;
                case "NEEDS_ATTENTION": return state == 3 || state == 5;
                case "IN_PROGRESS": return state == 2;
                default: return true;
            }
        }

        void deliver(Object outcome) throws Throwable {
            if (outcome != suspended && finished.compareAndSet(false, true)) call(resume, original, outcome);
        }
    }

    private static int stateOf(int status) {
        switch (status) {
            case 1: case 5: case 6: return 2;
            case 2: return 4;
            case 3: return 5;
            case 4: return 3;
            case 7: return 6;
            default: return 0;
        }
    }

    private static final class MessageBuilder {
        final Object builder;
        final Object instance;

        MessageBuilder(Class<?> type, String defaultField) throws ReflectiveOperationException {
            Object defaults = findField(type, defaultField).get(null);
            builder = type.getMethod("createBuilder").invoke(defaults);
            instance = field(builder, "instance");
        }

        Object build() throws ReflectiveOperationException {
            return builder.getClass().getMethod("build").invoke(builder);
        }
    }

    private static Field findField(Class<?> type, String name) throws NoSuchFieldException {
        Field field;
        try {
            field = type.getField(name);
        } catch (NoSuchFieldException missingPublicField) {
            field = type.getDeclaredField(name);
        }
        field.setAccessible(true);
        return field;
    }

    private static Object field(Object owner, String name) throws ReflectiveOperationException {
        return findField(owner.getClass(), name).get(owner);
    }

    private static void set(Object owner, String name, Object value) throws ReflectiveOperationException {
        findField(owner.getClass(), name).set(owner, value);
    }

    private static List<?> asList(Object value) {
        return (List<?>) value;
    }

    private static Object call(Method method, Object receiver, Object... args) throws Throwable {
        try {
            return method.invoke(receiver, args);
        } catch (InvocationTargetException error) {
            throw error.getCause();
        }
    }

    private static final class Bindings {
        private final ClassLoader loader;
        private final Map<String, String> parts = new HashMap<>();
        Bindings(Object owner, String config) {
            loader = owner.getClass().getClassLoader();
            for (String slot : config.split(",")) {
                int delimiter = slot.indexOf('=');
                parts.put(slot.substring(0, delimiter), slot.substring(delimiter + 1));
            }
        }
        String name(String key) { return parts.get(key); }
        Class<?> type(String key) throws ClassNotFoundException { return Class.forName(name(key), false, loader); }
        Class<?>[] historyParameters() throws ClassNotFoundException {
            String[] names = name("historyParameters").split("\\|");
            Class<?>[] types = new Class<?>[names.length];
            for (int index = 0; index < names.length; index++) types[index] = Class.forName(names[index], false, loader);
            return types;
        }
    }
}
