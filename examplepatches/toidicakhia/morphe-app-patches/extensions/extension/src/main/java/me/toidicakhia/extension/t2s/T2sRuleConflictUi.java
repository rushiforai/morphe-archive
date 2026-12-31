package me.toidicakhia.extension.t2s;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * In-app UI hooks for the T2S "Fix text rule conflicts" patch.
 *
 * <p>All T2S classes are accessed through reflection so this extension stays
 * free of compile-time references to the obfuscated app classes:</p>
 *
 * <ul>
 *   <li>{@link #reportUiConflicts(Object)} is called from the Speaking text
 *       process list lambda and shows a one-time toast when the enabled custom
 *       rules contain conflicts;</li>
 *   <li>{@link #previewInEdit(Object, String)} is called from the rule edit
 *       test action and writes a preview report (original text, matches,
 *       detected conflicts, final text) into the screen's test result area;
 *       it previews the saved rules plus the rule currently being edited.</li>
 * </ul>
 */
public final class T2sRuleConflictUi {

    private static final String TAG = "T2sRuleConflictUi";
    private static final int MAX_TOAST_CHARS = 320;

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static volatile Context appContext;
    private static volatile Object lastConflictList;
    private static volatile String lastConflictMessage;

    private T2sRuleConflictUi() {
    }

    /** Called from TextProcessSettingsActivity.onCreate. */
    public static void onActivityCreate(Activity activity) {
        if (activity != null) {
            appContext = activity.getApplicationContext();
        }
        lastConflictList = null;
        lastConflictMessage = null;
    }

    /**
     * Called at the start of rw5.M (Speaking text process list lambda) with
     * the lambda instance; reads its custom-rule LiveData and reports static
     * conflicts once per list instance.
     */
    public static void reportUiConflicts(Object lambda) {
        try {
            if (lambda == null) {
                return;
            }
            Field listLiveField = findField(lambda.getClass(), "I");
            if (listLiveField == null) {
                return;
            }
            Object liveData = listLiveField.get(lambda);
            if (liveData == null) {
                return;
            }
            Object value = callMethod(liveData, "getValue", 0, new Object[0]);
            if (!(value instanceof List<?>)) {
                return;
            }
            final List<?> list = (List<?>) value;
            if (list == lastConflictList) {
                return;
            }
            lastConflictList = list;
            WORKER.execute(new Runnable() {
                @Override
                public void run() {
                    showConflicts(list);
                }
            });
        } catch (Throwable ignored) {
        }
    }

    private static void showConflicts(List<?> list) {
        try {
            List<T2sRuleEngine.RuleSpec> specs = T2sRuleEngine.specsFromRuleObjects(list);
            List<String> conflicts = T2sRuleEngine.detectConflicts(specs);
            if (conflicts.isEmpty()) {
                lastConflictMessage = null;
                return;
            }
            StringBuilder message = new StringBuilder("T2S rule conflicts: ");
            int shown = Math.min(2, conflicts.size());
            for (int i = 0; i < shown; i++) {
                if (i > 0) {
                    message.append("; ");
                }
                message.append(conflicts.get(i));
            }
            if (conflicts.size() > shown) {
                message.append("; +").append(conflicts.size() - shown).append(" more");
            }
            message.append(". Open a rule and tap Test to preview.");
            final String text = message.length() > MAX_TOAST_CHARS
                    ? message.substring(0, MAX_TOAST_CHARS - 3) + "..." : message.toString();
            if (text.equals(lastConflictMessage)) {
                return;
            }
            lastConflictMessage = text;
            final Context context = appContext;
            if (context != null) {
                MAIN.post(new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Toast.makeText(context, text, Toast.LENGTH_LONG).show();
                        } catch (Throwable ignored) {
                        }
                    }
                });
            }
        } catch (Throwable ignored) {
        }
    }

    /**
     * Called at the start of TextProcessEditVMImpl.J1(String) (the Test
     * action). Builds a preview of the saved rules plus the current editor
     * state against the test text and stores it in the VM's test output
     * LiveData (field T).
     */
    public static void previewInEdit(final Object vm, String testText) {
        if (vm == null) {
            return;
        }
        // The Test button hands over the processed output; prefer the raw test
        // input (field S) when available so the preview starts from the
        // original text.
        String input = readString(vm, "S");
        if (input.trim().isEmpty()) {
            input = testText;
        }
        if (input == null || input.trim().isEmpty()) {
            return;
        }
        final String source = input;
        try {
            ArrayList<T2sRuleEngine.RuleSpec> specs = new ArrayList<>(liveRuleSpecs(vm));
            String match = readString(vm, "N");
            String replacement = readString(vm, "R");
            boolean enabled = readBoolean(vm, "M", true);
            boolean regex = readBoolean(vm, "P", false);
            boolean matchCase = readBoolean(vm, "Q", false);
            long editId = editRuleId(vm);

            final ArrayList<T2sRuleEngine.RuleSpec> updated = new ArrayList<>();
            boolean replaced = false;
            for (int i = 0; i < specs.size(); i++) {
                T2sRuleEngine.RuleSpec spec = specs.get(i);
                if (editId > 0 && spec.id == editId) {
                    replaced = true;
                    if (!match.isEmpty()) {
                        updated.add(new T2sRuleEngine.RuleSpec(editId, spec.order, match, replacement,
                                regex, matchCase, enabled));
                    }
                } else {
                    updated.add(spec);
                }
            }
            if (!replaced && !match.isEmpty()) {
                updated.add(new T2sRuleEngine.RuleSpec(editId, specs.size(), match, replacement,
                        regex, matchCase, enabled));
            }
            WORKER.execute(new Runnable() {
                @Override
                public void run() {
                    try {
                        final String report = T2sRuleEngine.previewReport(updated, source);
                        MAIN.post(new Runnable() {
                            @Override
                            public void run() {
                                setPreviewOutput(vm, report);
                            }
                        });
                    } catch (Throwable t) {
                        Log.w(TAG, "preview failed", t);
                    }
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "preview failed", t);
        }
    }

    private static List<T2sRuleEngine.RuleSpec> liveRuleSpecs(Object vm) {
        try {
            Field engineField = findField(vm.getClass(), "K");
            if (engineField == null) {
                return new ArrayList<>();
            }
            Object engine = engineField.get(vm);
            if (engine == null) {
                return new ArrayList<>();
            }
            Object px5 = callMethod(engine, "i", 0, new Object[0]);
            if (px5 == null) {
                return new ArrayList<>();
            }
            Field customContainerField = findField(px5.getClass(), "F");
            if (customContainerField == null) {
                return new ArrayList<>();
            }
            Object customContainer = customContainerField.get(px5);
            if (customContainer == null) {
                return new ArrayList<>();
            }
            Field rulesField = findField(customContainer.getClass(), "D");
            if (rulesField == null) {
                return new ArrayList<>();
            }
            Object rules = rulesField.get(customContainer);
            if (rules instanceof List<?>) {
                return T2sRuleEngine.specsFromRuleObjects((List<?>) rules);
            }
        } catch (Throwable ignored) {
        }
        return new ArrayList<>();
    }

    private static long editRuleId(Object vm) {
        try {
            Field wrapperField = findField(vm.getClass(), "L");
            if (wrapperField == null) {
                return 0L;
            }
            Object wrapper = wrapperField.get(vm);
            if (wrapper == null) {
                return 0L;
            }
            Field originalField = findField(wrapper.getClass(), "a");
            if (originalField == null) {
                return 0L;
            }
            Object original = originalField.get(wrapper);
            if (original == null) {
                return 0L;
            }
            Field idField = findField(original.getClass(), "a");
            if (idField == null) {
                return 0L;
            }
            Object id = idField.get(original);
            return id instanceof Number ? ((Number) id).longValue() : 0L;
        } catch (Throwable ignored) {
            return 0L;
        }
    }

    private static String readString(Object vm, String fieldName) {
        Object value = readLiveValue(vm, fieldName);
        return value instanceof String ? (String) value : "";
    }

    private static boolean readBoolean(Object vm, String fieldName, boolean fallback) {
        Object value = readLiveValue(vm, fieldName);
        return value instanceof Boolean ? ((Boolean) value) : fallback;
    }

    private static Object readLiveValue(Object vm, String fieldName) {
        try {
            Field field = findField(vm.getClass(), fieldName);
            if (field == null) {
                return null;
            }
            Object value = field.get(vm);
            if (value == null) {
                return null;
            }
            try {
                return callMethod(value, "getValue", 0, new Object[0]);
            } catch (Throwable ignored) {
                return value;
            }
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void setPreviewOutput(Object vm, String report) {
        try {
            Field outputField = findField(vm.getClass(), "T");
            if (outputField == null) {
                return;
            }
            Object output = outputField.get(vm);
            if (output == null) {
                return;
            }
            callMethod(output, "q", 1, new Object[]{report});
        } catch (Throwable ignored) {
        }
    }

    private static Object callMethod(Object target, String name, int parameterCount, Object[] args) {
        Method method = findMethod(target.getClass(), name, parameterCount);
        if (method == null) {
            return null;
        }
        try {
            method.setAccessible(true);
            return method.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static Method findMethod(Class<?> type, String name, int parameterCount) {
        for (Class<?> current = type; current != null; current = current.getSuperclass()) {
            Method[] methods = current.getDeclaredMethods();
            for (int i = 0; i < methods.length; i++) {
                Method method = methods[i];
                if (method.getName().equals(name) && method.getParameterTypes().length == parameterCount) {
                    return method;
                }
            }
        }
        Class<?>[] interfaces = type.getInterfaces();
        for (int i = 0; i < interfaces.length; i++) {
            Method method = findMethod(interfaces[i], name, parameterCount);
            if (method != null) {
                return method;
            }
        }
        return null;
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
}
