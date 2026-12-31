package me.toidicakhia.extension.t2s;

import android.app.Activity;
import android.content.Context;
import android.content.res.Resources;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Runtime support for the T2S "Search rules" patch.
 *
 * <p>The Speaking text process screen is Jetpack Compose. The patch adds a
 * Compose text field bound to the LiveData created here and filters the
 * pre-made/custom rule lists through {@link #filterPremade} and
 * {@link #filterCustom}. Compose lambdas are exposed as dynamic proxies so
 * this extension can stay free of compile-time references to the obfuscated
 * app classes.</p>
 *
 * <p>Custom rule lists can hold thousands of rules (for example after
 * importing a large backup), and Compose reads the filtered list several times
 * per frame (row count, empty state, per-row divider). The filter therefore
 * builds a lower-cased search index once per list instance and caches the last
 * query result. Scroll-time row divider reads go through {@link #filterCurrent}
 * with the query cached from the text field callback, so they avoid reflection
 * and per-call normalization entirely.</p>
 */
public final class T2sRuleSearch {

    private static final int SEARCH_LABEL_RES = 0x7f110233; // search_menu_title
    private static final int SEARCH_HINT_RES = 0x7f110013; // abc_search_hint

    private static volatile Context appContext;
    private static volatile Object queryLiveData;
    private static volatile Object onValueChange;
    private static volatile Object unit;
    private static volatile Method renderTextMethod;
    private static final HashMap<Integer, Object> textLambdas = new HashMap<>();

    private static volatile String queryNeedle = "";
    private static volatile Method liveDataSetter;
    private static volatile RuleIndex customIndex;
    private static volatile FilterResult customFilter;
    private static final ConcurrentHashMap<Class<?>, Field[]> RULE_FIELDS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Field[]> ENTITY_FIELDS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Class<?>, Method[]> PREMADE_METHODS = new ConcurrentHashMap<>();

    private static final class RuleIndex {
        final Object source;
        final Object[] rules;
        final String[] keys;
        final int count;

        RuleIndex(Object source, Object[] rules, String[] keys, int count) {
            this.source = source;
            this.rules = rules;
            this.keys = keys;
            this.count = count;
        }
    }

    private static final class FilterResult {
        final Object source;
        final String query;
        final List<Object> result;

        FilterResult(Object source, String query, List<Object> result) {
            this.source = source;
            this.query = query;
            this.result = result;
        }
    }

    private T2sRuleSearch() {
    }

    public static Object getQueryLiveData() {
        Object state = queryLiveData;
        if (state != null) {
            return state;
        }
        synchronized (T2sRuleSearch.class) {
            if (queryLiveData == null) {
                try {
                    Class<?> stateClass = Class.forName("l.si3");
                    Constructor<?> ctor = stateClass.getConstructor(Object.class);
                    ctor.setAccessible(true);
                    queryLiveData = ctor.newInstance("");
                } catch (Throwable t) {
                    throw new RuntimeException("T2S search: cannot create query state", t);
                }
            }
            return queryLiveData;
        }
    }

    public static void onActivityCreate(Activity activity) {
        if (activity != null) {
            appContext = activity.getApplicationContext();
        }
        setQuery("");
    }

    public static Object newQueryOnValueChange() {
        Object callback = onValueChange;
        if (callback != null) {
            return callback;
        }
        synchronized (T2sRuleSearch.class) {
            if (onValueChange == null) {
                try {
                    Class<?> functionClass = Class.forName("l.q52");
                    onValueChange = Proxy.newProxyInstance(
                            functionClass.getClassLoader(),
                            new Class<?>[]{functionClass},
                            new InvocationHandler() {
                                @Override
                                public Object invoke(Object proxy, Method method, Object[] args) {
                                    if (method.getDeclaringClass() == Object.class) {
                                        return objectMethod(proxy, method, args);
                                    }
                                    if ("M".equals(method.getName()) && args != null && args.length == 1) {
                                        setQuery(args[0] instanceof String ? (String) args[0] : "");
                                        return unit();
                                    }
                                    return null;
                                }
                            });
                } catch (Throwable t) {
                    throw new RuntimeException("T2S search: cannot create text callback", t);
                }
            }
            return onValueChange;
        }
    }

    public static Object newTextLambda(int stringRes) {
        synchronized (textLambdas) {
            Object cached = textLambdas.get(stringRes);
            if (cached != null) {
                return cached;
            }
            try {
                Class<?> composerLambda = Class.forName("l.e62");
                Object lambda = Proxy.newProxyInstance(
                        composerLambda.getClassLoader(),
                        new Class<?>[]{composerLambda},
                        new InvocationHandler() {
                            @Override
                            public Object invoke(Object proxy, Method method, Object[] args) {
                                if (method.getDeclaringClass() == Object.class) {
                                    return objectMethod(proxy, method, args);
                                }
                                if ("i0".equals(method.getName()) && args != null && args.length == 2) {
                                    renderText(stringRes, args[0]);
                                    return unit();
                                }
                                return null;
                            }
                        });
                textLambdas.put(stringRes, lambda);
                return lambda;
            } catch (Throwable t) {
                throw new RuntimeException("T2S search: cannot create text lambda", t);
            }
        }
    }

    public static int getSearchLabelRes() {
        return SEARCH_LABEL_RES;
    }

    public static int getSearchHintRes() {
        return SEARCH_HINT_RES;
    }

    @SuppressWarnings("unchecked")
    public static List<Object> filterPremade(List<?> rules, String query) {
        String needle = normalize(query);
        if (rules == null || needle.isEmpty()) {
            return (List<Object>) rules;
        }
        Resources resources = appContext != null ? appContext.getResources() : null;
        ArrayList<Object> filtered = new ArrayList<>();
        if (resources != null) {
            for (int i = 0, size = rules.size(); i < size; i++) {
                Object rule = rules.get(i);
                if (rule == null) {
                    continue;
                }
                try {
                    Method[] methods = premadeMethods(rule.getClass());
                    Object title = methods[0] == null ? null : methods[0].invoke(rule);
                    Object summary = methods[1] == null ? null : methods[1].invoke(rule);
                    if (containsLower(resources.getString(number(title)), needle)
                            || containsLower(resources.getString(number(summary)), needle)) {
                        filtered.add(rule);
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return filtered;
    }

    public static List<Object> filterCustom(List<?> rules, String query) {
        if (rules == null) {
            return null;
        }
        return filterCustomNormalized(rules, normalize(query));
    }

    /**
     * Filters the custom rule list with the query cached from the last
     * {@code onValueChange} callback. Called for every visible row's divider
     * calculation during composition and scrolling, so it must stay free of
     * reflection and avoid re-normalizing the query.
     */
    public static List<Object> filterCurrent(List<?> rules) {
        if (rules == null) {
            return null;
        }
        return filterCustomNormalized(rules, queryNeedle);
    }

    @SuppressWarnings("unchecked")
    private static List<Object> filterCustomNormalized(List<?> rules, String needle) {
        if (needle.isEmpty()) {
            return (List<Object>) rules;
        }
        FilterResult cached = customFilter;
        if (cached != null && cached.source == rules && cached.query.equals(needle)) {
            return cached.result;
        }
        RuleIndex index = customIndexFor(rules);
        // The index joins fields with NUL, so a query that itself contains a NUL
        // falls back to per-field matching instead of scanning the joined keys.
        boolean useKeys = needle.indexOf('\u0000') < 0;
        ArrayList<Object> filtered = new ArrayList<>();
        for (int i = 0; i < index.count; i++) {
            Object rule = index.rules[i];
            String key = index.keys[i];
            boolean matches = useKeys
                    ? key != null && key.contains(needle)
                    : matchesRule(rule, needle);
            if (matches) {
                filtered.add(rule);
            }
        }
        customFilter = new FilterResult(rules, needle, filtered);
        return filtered;
    }

    private static boolean matchesRule(Object rule, String needle) {
        Field[] fields = ruleFields(rule.getClass());
        if (containsLower(readString(fields[0], rule), needle)
                || containsLower(readString(fields[1], rule), needle)) {
            return true;
        }
        Object entity = readObject(fields[2], rule);
        if (entity == null) {
            return false;
        }
        Field[] entityFields = entityFields(entity.getClass());
        return containsLower(readString(entityFields[0], entity), needle)
                || containsLower(readString(entityFields[1], entity), needle);
    }

    private static RuleIndex customIndexFor(List<?> rules) {
        RuleIndex index = customIndex;
        if (index != null && index.source == rules) {
            return index;
        }
        synchronized (T2sRuleSearch.class) {
            index = customIndex;
            if (index != null && index.source == rules) {
                return index;
            }
            int size = rules.size();
            Object[] indexedRules = new Object[size];
            String[] keys = new String[size];
            int count = 0;
            for (int i = 0; i < size; i++) {
                Object rule = rules.get(i);
                if (rule == null) {
                    continue;
                }
                indexedRules[count] = rule;
                keys[count] = ruleKey(rule);
                count++;
            }
            index = new RuleIndex(rules, indexedRules, keys, count);
            customIndex = index;
            return index;
        }
    }

    private static String ruleKey(Object rule) {
        Field[] fields = ruleFields(rule.getClass());
        StringBuilder builder = new StringBuilder(32);
        appendLower(builder, readString(fields[0], rule));
        appendLower(builder, readString(fields[1], rule));
        Object entity = readObject(fields[2], rule);
        if (entity != null) {
            Field[] entityFields = entityFields(entity.getClass());
            appendLower(builder, readString(entityFields[0], entity));
            appendLower(builder, readString(entityFields[1], entity));
        }
        return builder.length() == 0 ? null : builder.toString();
    }

    private static void appendLower(StringBuilder builder, String value) {
        if (value == null || value.isEmpty()) {
            return;
        }
        if (builder.length() > 0) {
            builder.append('\u0000');
        }
        builder.append(value.toLowerCase(Locale.ROOT));
    }

    private static Field[] ruleFields(Class<?> type) {
        Field[] cached = RULE_FIELDS.get(type);
        if (cached != null) {
            return cached;
        }
        Field[] fields = new Field[]{
                findField(type, "a"),
                findField(type, "b"),
                findField(type, "c"),
        };
        Field[] existing = RULE_FIELDS.putIfAbsent(type, fields);
        return existing != null ? existing : fields;
    }

    private static Field[] entityFields(Class<?> type) {
        Field[] cached = ENTITY_FIELDS.get(type);
        if (cached != null) {
            return cached;
        }
        Field[] fields = new Field[]{
                findField(type, "e"),
                findField(type, "f"),
        };
        Field[] existing = ENTITY_FIELDS.putIfAbsent(type, fields);
        return existing != null ? existing : fields;
    }

    private static Method[] premadeMethods(Class<?> type) {
        Method[] cached = PREMADE_METHODS.get(type);
        if (cached != null) {
            return cached;
        }
        Method[] methods = new Method[]{
                findMethod(type, "getTitle", new Class<?>[0]),
                findMethod(type, "d", new Class<?>[0]),
        };
        Method[] existing = PREMADE_METHODS.putIfAbsent(type, methods);
        return existing != null ? existing : methods;
    }

    public static boolean hasQuery(String query) {
        return !normalize(query).isEmpty();
    }

    private static void setQuery(String value) {
        String text = value == null ? "" : value;
        queryNeedle = normalize(text);
        try {
            Object state = getQueryLiveData();
            Method setter = liveDataSetter;
            if (setter == null) {
                setter = findMethod(state.getClass(), "q", new Class<?>[]{Object.class});
                if (setter == null) {
                    return;
                }
                setter.setAccessible(true);
                liveDataSetter = setter;
            }
            setter.invoke(state, text);
        } catch (Throwable ignored) {
        }
    }

    private static void renderText(int stringRes, Object composer) {
        try {
            Method method = renderTextMethod;
            if (method == null) {
                Class<?> textClass = Class.forName("l.xk0");
                for (Method candidate : textClass.getDeclaredMethods()) {
                    Class<?>[] parameters = candidate.getParameterTypes();
                    if (candidate.getName().equals("c")
                            && parameters.length == 20
                            && parameters[0] == int.class) {
                        method = candidate;
                        break;
                    }
                }
                if (method == null) {
                    return;
                }
                method.setAccessible(true);
                renderTextMethod = method;
            }
            method.invoke(null,
                    stringRes,
                    null,
                    0L,
                    0L,
                    null,
                    null,
                    null,
                    0L,
                    null,
                    null,
                    0L,
                    0,
                    Boolean.FALSE,
                    0,
                    null,
                    null,
                    composer,
                    0,
                    0,
                    0xfffe);
        } catch (Throwable ignored) {
        }
    }

    private static Object unit() {
        Object value = unit;
        if (value != null) {
            return value;
        }
        try {
            Class<?> unitClass = Class.forName("l.he6");
            Field field = unitClass.getField("a");
            unit = field.get(null);
        } catch (Throwable ignored) {
            unit = new Object();
        }
        return unit;
    }

    private static Object objectMethod(Object proxy, Method method, Object[] args) {
        String name = method.getName();
        if ("hashCode".equals(name)) {
            return System.identityHashCode(proxy);
        }
        if ("equals".equals(name)) {
            return args != null && args.length == 1 && proxy == args[0];
        }
        if ("toString".equals(name)) {
            return "T2sRuleSearchProxy";
        }
        return null;
    }

    private static Object readObject(Field field, Object target) {
        if (field == null) {
            return null;
        }
        try {
            return field.get(target);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static String readString(Field field, Object target) {
        Object value = readObject(field, target);
        return value instanceof String ? (String) value : null;
    }

    private static Field findField(Class<?> type, String name) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Field field = current.getDeclaredField(name);
                field.setAccessible(true);
                return field;
            } catch (NoSuchFieldException ignored) {
            } catch (Throwable ignored) {
                return null;
            }
        }
        return null;
    }

    private static Method findMethod(Class<?> type, String name, Class<?>[] parameterTypes) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            try {
                Method method = current.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
            }
        }
        return null;
    }

    private static int number(Object value) {
        return value instanceof Number ? ((Number) value).intValue() : 0;
    }

    private static String normalize(String query) {
        if (query == null) {
            return "";
        }
        String trimmed = query.trim();
        return trimmed.isEmpty() ? "" : trimmed.toLowerCase(Locale.ROOT);
    }

    private static boolean containsLower(String text, String needle) {
        return text != null && text.toLowerCase(Locale.ROOT).contains(needle);
    }
}
