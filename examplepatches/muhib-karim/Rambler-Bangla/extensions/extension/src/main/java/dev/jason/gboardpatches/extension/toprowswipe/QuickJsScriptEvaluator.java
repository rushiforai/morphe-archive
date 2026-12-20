package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.text.InputType;
import android.widget.Toast;

import java.util.concurrent.Callable;

import dev.jason.gboardpatches.extension.quickjs.QuickJsNgBridge;

public final class QuickJsScriptEvaluator {
    public static final class Result {
        public final boolean success, timedOut, shouldCommit;
        public final String committedText, errorMessage;

        private Result(GboardQuickJsFeature.EvaluationResult r) {
            this.success = r != null && r.success;
            this.timedOut = r != null && r.timedOut;
            this.shouldCommit = r != null && r.shouldCommit;
            this.committedText = r != null ? r.committedText : null;
            this.errorMessage = r != null ? r.errorMessage : "QuickJS evaluation returned no result";
        }
    }

    private QuickJsScriptEvaluator() {}

    public static Result evaluate(String scriptBody, String input, long timeoutMs) { return evaluate(scriptBody, input, timeoutMs, ""); }

    public static Result evaluate(String scriptBody, String input, long timeoutMs, String globalJavaScript) {
        return evaluate(scriptBody, input, timeoutMs, globalJavaScript, GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits());
    }

    public static Result evaluate(String scriptBody, String input, long timeoutMs, String globalJavaScript,
            GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits) {
        return evaluate(scriptBody, input, timeoutMs, globalJavaScript, limits, null, "", 0, 0);
    }

    public static Result evaluate(String scriptBody, String input, long timeoutMs, String globalJavaScript,
            GboardTopRowSwipeSettings.JavaScriptRuntimeLimits rawLimits, Context context,
            String sampleText, int selectionStart, int selectionEnd) {
        GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits = rawLimits != null
                ? rawLimits : GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits();
        long effTimeoutMs = GboardQuickJsFeature.effectiveExecutionTimeoutMs(timeoutMs, scriptBody, globalJavaScript);
        String effInput = GboardQuickJsFeature.isManualIncognitoActive() ? "" : input;
        SettingsTestHostEnvironment env = new SettingsTestHostEnvironment(
                context, sampleText, selectionStart, selectionEnd, limits.storageLimitBytes, effTimeoutMs);
        return new Result(GboardQuickJsFeature.evaluateScript(
                new GboardQuickJsFeature.QuickJsNgScriptRuntime(effTimeoutMs, limits, env, env::persistIfDirty),
                scriptBody, effInput, effTimeoutMs, globalJavaScript));
    }

    private static final class SettingsTestHostEnvironment implements QuickJsNgBridge.HostEnvironment {
        private final Context context;
        private final StringBuilder buffer;
        private int cursorStart, cursorEnd;
        private final GboardTopRowSwipeStorage.Session storage;
        private final long interactiveTimeoutMs;

        SettingsTestHostEnvironment(Context context, String sampleText, int selectionStart, int selectionEnd,
                int storageLimitBytes, long interactiveTimeoutMs) {
            this.context = context;
            this.interactiveTimeoutMs = interactiveTimeoutMs;
            String safeText = sampleText != null ? sampleText : "";
            this.buffer = new StringBuilder(safeText);
            int s = Math.max(0, Math.min(safeText.length(), selectionStart));
            int e = Math.max(0, Math.min(safeText.length(), selectionEnd));
            this.cursorStart = Math.min(s, e);
            this.cursorEnd = Math.max(s, e);
            String initJson = context != null ? GboardTopRowSwipeSettings.readJavaScriptStorageJson(context) : "{}";
            this.storage = new GboardTopRowSwipeStorage.Session(initJson, storageLimitBytes);
        }

        @Override
        public String getClipboard() {
            if (context == null) return "";
            return runOnMain(() -> {
                ClipboardManager cm = context.getSystemService(ClipboardManager.class);
                ClipData clip = cm != null ? cm.getPrimaryClip() : null;
                if (clip == null || clip.getItemCount() == 0 || GboardQuickJsFeature.isSensitiveClip(clip)) return "";
                CharSequence text = clip.getItemAt(0).coerceToText(context);
                return text != null ? text.toString() : "";
            });
        }

        @Override
        public boolean setClipboard(String text) {
            return context != null && runOnMain(() -> {
                ClipboardManager cm = context.getSystemService(ClipboardManager.class);
                if (cm == null) return Boolean.FALSE;
                cm.setPrimaryClip(ClipData.newPlainText("Gboard", text != null ? text : ""));
                return Boolean.TRUE;
            }).booleanValue();
        }

        @Override
        public synchronized String getTextBeforeCursor(int maxChars) {
            return GboardQuickJsFeature.isManualIncognitoActive() ? ""
                    : buffer.substring(Math.max(0, cursorStart - Math.max(0, maxChars)), cursorStart);
        }

        @Override
        public synchronized String getTextAfterCursor(int maxChars) {
            return GboardQuickJsFeature.isManualIncognitoActive() ? ""
                    : buffer.substring(cursorEnd, Math.min(buffer.length(), cursorEnd + Math.max(0, maxChars)));
        }

        @Override
        public synchronized boolean deleteBeforeCursor(int count) {
            int n = Math.min(cursorStart, Math.max(0, count));
            if (n > 0) { buffer.delete(cursorStart - n, cursorStart); cursorStart -= n; cursorEnd -= n; }
            return true;
        }

        @Override
        public synchronized boolean deleteAfterCursor(int count) {
            int n = Math.min(buffer.length() - cursorEnd, Math.max(0, count));
            if (n > 0) buffer.delete(cursorEnd, cursorEnd + n);
            return true;
        }

        @Override
        public synchronized boolean moveCursor(int offset) {
            int target = Math.max(0, Math.min(buffer.length(), cursorEnd + offset));
            cursorStart = target; cursorEnd = target;
            return true;
        }

        @Override
        public synchronized boolean commitText(String text) {
            String safe = text != null ? text : "";
            buffer.replace(cursorStart, cursorEnd, safe);
            cursorStart += safe.length(); cursorEnd = cursorStart;
            return true;
        }

        @Override public String storageGet(String key) { return storage.get(key); }
        @Override public void storageSet(String key, String value) { if (!GboardQuickJsFeature.isManualIncognitoActive()) storage.set(key, value); }
        @Override public boolean storageRemove(String key) { return storage.remove(key); }
        @Override public void storageClear() { storage.clear(); }
        @Override public String[] storageKeys() { return storage.keys(); }
        @Override public int[] storageInfo() { return new int[] {storage.usedBytes(), storage.limitBytes(), storage.count()}; }

        @Override
        public boolean showToast(String message) {
            String text = message != null ? message.trim() : "";
            if (text.isEmpty()) return false;
            if (context != null) runOnMain(() -> { Toast.makeText(context, text, Toast.LENGTH_SHORT).show(); return Boolean.TRUE; });
            return true;
        }

        @Override
        public String getEditorInfoJson() {
            String pkg = context != null && context.getPackageName() != null ? context.getPackageName() : "";
            return QuickJsNgBridge.serializeEditorInfoJson(pkg, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE, 0, false, true, "");
        }

        @Override public synchronized String getAllText() { return GboardQuickJsFeature.isManualIncognitoActive() ? "" : buffer.toString(); }

        @Override
        public synchronized boolean replaceAllText(String text) {
            String safe = text != null ? text : "";
            buffer.setLength(0); buffer.append(safe);
            cursorStart = safe.length(); cursorEnd = safe.length();
            return true;
        }

        @Override public boolean performEditorAction(int actionId) { return true; }
        @Override public synchronized boolean selectAll() { cursorStart = 0; cursorEnd = buffer.length(); return true; }

        @Override
        public boolean openUrl(String url) {
            QuickJsNgBridge.validateExternalUrl(url);
            return context == null || runOnMain(() -> {
                context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url.trim())).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
                return Boolean.TRUE;
            }).booleanValue();
        }

        @Override
        public String showSingleChoice(String title, String[] options, int defaultIndex) {
            return GboardScriptChoiceDialog.showSingleChoiceSync(
                    context, title, options, defaultIndex, Math.min(interactiveTimeoutMs, GboardScriptChoiceDialog.DEFAULT_WAIT_MS));
        }

        @Override
        public String[] showMultiChoice(String title, String[] options, int[] defaultSelectedIndices) {
            return GboardScriptChoiceDialog.showMultiChoiceSync(
                    context, title, options, defaultSelectedIndices, Math.min(interactiveTimeoutMs, GboardScriptChoiceDialog.DEFAULT_WAIT_MS));
        }

        void persistIfDirty() {
            if (!GboardQuickJsFeature.isManualIncognitoActive() && context != null && storage.isDirty()) {
                GboardTopRowSwipeSettings.writeJavaScriptStorageJson(context, storage.toJson());
            }
        }

        private static <T> T runOnMain(Callable<T> task) {
            return GboardTopRowUi.runOnMainSync(task, 2000L, "Test host UI call timed out", "Test host UI call interrupted");
        }
    }
}
