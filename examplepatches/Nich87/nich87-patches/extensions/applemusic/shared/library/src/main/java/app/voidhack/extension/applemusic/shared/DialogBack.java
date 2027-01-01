package app.voidhack.extension.applemusic.shared;

import android.app.Dialog;
import android.view.View;
import java.util.function.BooleanSupplier;

public final class DialogBack {
    private static volatile Hooks hooks = new Hooks();
    private DialogBack() {}
    public static void register(Hooks value) { hooks = value == null ? new Hooks() : value; }
    public static boolean enabled() { return hooks.enabled(); }
    public static void prepare(Dialog dialog) { hooks.prepare(dialog); }
    public static void attach(Dialog dialog, View content) { hooks.attach(dialog, content); }
    public static void attach(Dialog dialog, View content, BooleanSupplier canClose) { hooks.attach(dialog, content, canClose); }
    public static void attachSheet(Dialog dialog, View sheet) { hooks.attachSheet(dialog, sheet); }
    public static void attachSheet(Dialog dialog, View sheet, BooleanSupplier canClose) { hooks.attachSheet(dialog, sheet, canClose); }
    public static void attachSheet(Dialog dialog, View sheet, BooleanSupplier canClose, Runnable onClose) { hooks.attachSheet(dialog, sheet, canClose, onClose); }
    public static void cancel(Dialog dialog) { hooks.cancel(dialog); }
    public static void onBack(Dialog dialog, Runnable action) { hooks.onBack(dialog, action); }
    public static void close(Dialog dialog, Runnable action) { hooks.close(dialog, action); }
    public static class Hooks {
        public boolean enabled() { return false; }
        public void prepare(Dialog dialog) {}
        public void attach(Dialog dialog, View content) {}
        public void attach(Dialog dialog, View content, BooleanSupplier canClose) { attach(dialog, content); }
        public void attachSheet(Dialog dialog, View sheet) {}
        public void attachSheet(Dialog dialog, View sheet, BooleanSupplier canClose) { attachSheet(dialog, sheet); }
        public void attachSheet(Dialog dialog, View sheet, BooleanSupplier canClose, Runnable onClose) { attachSheet(dialog, sheet, canClose); }
        public void cancel(Dialog dialog) {}
        public void onBack(Dialog dialog, Runnable action) {}
        public void close(Dialog dialog, Runnable action) { action.run(); }
    }
}
