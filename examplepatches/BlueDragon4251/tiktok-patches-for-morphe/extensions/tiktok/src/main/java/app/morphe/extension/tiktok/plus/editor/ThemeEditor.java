package app.morphe.extension.tiktok.plus.editor;

import android.app.Activity;
import app.morphe.extension.tiktok.plus.ToolDialog;
import app.morphe.extension.tiktok.settings.preference.SettingsUi;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.text.InputFilter;
import android.text.InputType;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import org.json.JSONException;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

import app.morphe.extension.tiktok.plus.BlueTools;

/** Main-thread entry points for the native-view editor. */
public final class ThemeEditor {
    private static final String STORE = "blueit_interactive_theme_v1";
    private static final String DATA = "rules";
    private static LinkedHashMap<String, ThemeRule> rules;
    private static LinkedHashMap<String, ThemeRule> undo;
    private static WeakReference<Dialog> picker = new WeakReference<>(null);
    private static WeakReference<View> focused = new WeakReference<>(null);

    private ThemeEditor() {}

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(STORE, Context.MODE_PRIVATE);
    }

    static LinkedHashMap<String, ThemeRule> load(Context context) {
        if (rules == null) {
            String stored = prefs(context).getString(DATA, null);
            try {
                rules = stored == null ? new LinkedHashMap<>() : ThemeRule.decode(stored);
            } catch (JSONException | RuntimeException invalid) {
                rules = new LinkedHashMap<>();
            }
            EditorSurface.index(rules);
        }
        return rules;
    }

    public static boolean ownsWindow(Activity activity, View root) {
        return EditorSurface.owned(activity, root);
    }

    public static void onScreen(Activity activity, View root) {
        if (activity == null || root == null) return;
        try {
            if (!BlueTools.enabled("editor")) {
                disable();
                return;
            }
            if (root.hasWindowFocus() && EditorSurface.owned(activity, root))
                focused = new WeakReference<>(root);
            EditorSurface.apply(activity, root, load(activity));
        } catch (RuntimeException | LinkageError ignored) {
            // A disappearing window or custom native control must not abort TikTok's UI loop.
        }
    }

    /** Restore native properties when the runtime toggle is switched off. */
    public static void disable() {
        Dialog active = picker.get();
        if (active != null && active.isShowing()) active.dismiss();
        picker.clear();
        focused.clear();
        EditorSurface.restore();
    }

    public static void clear(Context context) {
        disable();
        prefs(context).edit().remove(DATA).apply();
        rules = null;
        undo = null;
    }

    static void toast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    private static boolean live(Activity a) {
        return a != null && !a.isFinishing() && !a.isDestroyed();
    }

    private static View targetWindow(Activity activity) {
        View main = activity.getWindow().getDecorView();
        if (Build.VERSION.SDK_INT >= 29) {
            try {
                List<View> roots = android.view.inspector.WindowInspector.getGlobalWindowViews();
                for (int i = roots.size() - 1; i >= 0; i--) {
                    View v = roots.get(i);
                    if (v.hasWindowFocus() && EditorSurface.owned(activity, v)) return v;
                }
            } catch (RuntimeException | LinkageError unavailable) { }
        }
        View current = focused.get();
        return !main.hasWindowFocus() && EditorSurface.owned(activity, current) ? current : main;
    }

    public static void start(Activity activity) {
        if (!live(activity)) return;
        activity.getWindow().getDecorView().post(() -> {
            if (!live(activity)) return;
            if (!BlueTools.enabled("editor")) {
                toast(activity, "Enable the interactive theme editor first.");
                return;
            }
            Dialog active = picker.get();
            if (active != null && active.isShowing()) return;
            try {
                View root = targetWindow(activity);
                if (EditorSurface.owned(activity, root))
                    picker = new WeakReference<>(EditorPicker.show(activity, root));
            } catch (RuntimeException | LinkageError unavailable) {
                toast(activity, "Open a TikTok screen and try again.");
            }
        });
    }

    static boolean replace(Activity activity, LinkedHashMap<String, ThemeRule> next, boolean remember) {
        try {
            String encoded = ThemeRule.encode(next);
            prefs(activity).edit().putString(DATA, encoded).apply();
        } catch (JSONException | RuntimeException invalid) {
            toast(activity, "Could not save. Keep up to " + ThemeRule.LIMIT + " rules.");
            return false;
        }
        undo = remember ? rules : null;
        rules = next;
        EditorSurface.index(next);
        if (live(activity)) onScreen(activity, activity.getWindow().getDecorView());
        return true;
    }

    static void save(Activity activity, ThemeRule rule) {
        LinkedHashMap<String, ThemeRule> changed = new LinkedHashMap<>(load(activity));
        changed.put(rule.key, rule);
        if (replace(activity, changed, true)) toast(activity, "Saved for matching elements.");
    }

    static void remove(Activity activity, String key) {
        LinkedHashMap<String, ThemeRule> changed = new LinkedHashMap<>(load(activity));
        changed.remove(key);
        if (replace(activity, changed, true)) toast(activity, "Rule removed.");
    }

    public static void configure(Activity activity) {
        if (!live(activity)) return;
        int n = load(activity).size();
        ArrayList<String> options = new ArrayList<>();
        ArrayList<Runnable> actions = new ArrayList<>();
        options.add("Pick an element now");
        actions.add(() -> start(activity));
        options.add("Pick in 5 seconds");
        actions.add(() -> {
            toast(activity, "Open the menu or dialog you want to edit.");
            activity.getWindow().getDecorView().postDelayed(() -> {
                if (live(activity) && activity.getWindow().getDecorView().isShown()) start(activity);
            }, 5000);
        });
        if (undo != null) {
            options.add("Undo last change");
            actions.add(() -> {
                if (undo != null && replace(activity, undo, false)) toast(activity, "Change undone.");
            });
        }
        if (n > 0) {
            options.add("Manage saved rules (" + n + ")");
            actions.add(() -> manage(activity));
            options.add("Copy rules as JSON");
            actions.add(() -> exportRules(activity));
        }
        options.add("Import JSON");
        actions.add(() -> importRules(activity));
        if (n > 0) {
            options.add("Reset all rules");
            actions.add(() -> new ToolDialog(activity).setTitle("Reset all " + n + " rules?")
                    .setMessage("Your BlueIT theme preset will stay unchanged.")
                    .setPositiveButton("Reset", (d, w) -> replace(activity, new LinkedHashMap<>(), true))
                    .setNegativeButton(android.R.string.cancel, null).show());
        }
        new ToolDialog(activity).setTitle("Interactive theme editor")
                .setItems(options.toArray(new String[0]), (d, i) -> actions.get(i).run())
                .setNegativeButton(android.R.string.cancel, null).show();
    }

    private static void manage(Activity activity) {
        ArrayList<ThemeRule> list = new ArrayList<>(load(activity).values());
        String[] names = new String[list.size()];
        for (int i = 0; i < list.size(); i++) {
            ThemeRule rule = list.get(i);
            names[i] = rule.label() + "\n" + (rule.fill.isEmpty() ? "Native" : rule.fill)
                    + "  ·  " + (rule.text.isEmpty() ? "Native text" : rule.text);
        }
        new ToolDialog(activity).setTitle("Saved rules")
                .setItems(names, (d, i) -> {
                    ThemeRule rule = list.get(i);
                    new ToolDialog(activity).setTitle(rule.label())
                            .setMessage(rule.key.replace("/", "\n"))
                            .setPositiveButton("Remove", (dialog, w) -> remove(activity, rule.key))
                            .setNegativeButton(android.R.string.cancel, null).show();
                }).setNegativeButton(android.R.string.cancel, null).show();
    }

    private static void exportRules(Activity activity) {
        try {
            ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
            if (clipboard == null) throw new IllegalStateException();
            clipboard.setPrimaryClip(ClipData.newPlainText("BlueIT theme rules", ThemeRule.encode(load(activity))));
            toast(activity, "Rules copied. Only view paths and style settings are included.");
        } catch (JSONException | RuntimeException error) {
            toast(activity, "Could not export rules.");
        }
    }

    private static void importRules(Activity activity) {
        EditText input = new EditText(activity);
        input.setHint("Paste BlueIT theme JSON");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE
                | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setMaxLines(6);
        input.setFilters(new InputFilter[] { new InputFilter.LengthFilter(ThemeRule.MAX_LENGTH + 1) });
        AlertDialog dialog = new ToolDialog(activity).setTitle("Import theme rules")
                .setMessage("Rules are tied to the TikTok layout. Review the count before replacing your rules.")
                .setView(input).setPositiveButton("Review", null)
                .setNegativeButton(android.R.string.cancel, null).show();
        SettingsUi.styleEditText(input);
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            try {
                LinkedHashMap<String, ThemeRule> parsed = ThemeRule.decode(input.getText().toString());
                if (parsed.isEmpty()) throw new JSONException("Empty");
                dialog.dismiss();
                new ToolDialog(activity).setTitle("Replace " + load(activity).size()
                                + " rules with " + parsed.size() + " imported rules?")
                        .setMessage("This affects all matching elements on this device. You can undo it in the editor.")
                        .setPositiveButton("Replace", (d, w) -> replace(activity, parsed, true))
                        .setNegativeButton(android.R.string.cancel, null).show();
            } catch (JSONException | RuntimeException invalid) {
                input.setError("Invalid BlueIT theme. Paste 1 to 48 valid rules.");
            }
        });
    }
}
