package me.toidicakhia.extension.t2s;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;

/**
 * In-app UI hooks for the T2S "Fix text rule conflicts" patch.
 *
 * <p>All T2S classes are accessed through reflection so this extension stays
 * free of compile-time references to the obfuscated app classes. The only UI
 * hook is {@link #previewInEdit(Object, String)}: it is called from the rule
 * edit test action and writes a preview report (original text, matches,
 * detected conflicts, final text) into the screen's test result area; it
 * previews the saved rules plus the rule currently being edited. No popup or
 * toast is shown when rules are added, imported, or listed.</p>
 */
public final class T2sRuleConflictUi {

    private static final String TAG = "T2sRuleConflictUi";

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private T2sRuleConflictUi() {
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
            ReflectField engineField = Reflect.findField(vm.getClass(), "K");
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
            ReflectField customContainerField = Reflect.findField(px5.getClass(), "F");
            if (customContainerField == null) {
                return new ArrayList<>();
            }
            Object customContainer = customContainerField.get(px5);
            if (customContainer == null) {
                return new ArrayList<>();
            }
            ReflectField rulesField = Reflect.findField(customContainer.getClass(), "D");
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
            ReflectField wrapperField = Reflect.findField(vm.getClass(), "L");
            if (wrapperField == null) {
                return 0L;
            }
            Object wrapper = wrapperField.get(vm);
            if (wrapper == null) {
                return 0L;
            }
            ReflectField originalField = Reflect.findField(wrapper.getClass(), "a");
            if (originalField == null) {
                return 0L;
            }
            Object original = originalField.get(wrapper);
            if (original == null) {
                return 0L;
            }
            ReflectField idField = Reflect.findField(original.getClass(), "a");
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
            ReflectField field = Reflect.findField(vm.getClass(), fieldName);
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
            ReflectField outputField = Reflect.findField(vm.getClass(), "T");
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
        ReflectMethod method = Reflect.findMethodByCount(target.getClass(), name, parameterCount);
        if (method == null) {
            return null;
        }
        try {
            return method.invoke(target, args);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
