package dev.jason.gboardpatches.extension.toprowswipe;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.widget.Toast;

import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import dev.jason.gboardpatches.extension.quickjs.QuickJsNgBridge;

public final class QuickJsScriptEvaluator {
    public static final class Result {
        public final boolean success;
        public final boolean timedOut;
        public final boolean shouldCommit;
        public final String committedText;
        public final String errorMessage;

        private Result(GboardQuickJsFeature.EvaluationResult result) {
            this.success = result != null && result.success;
            this.timedOut = result != null && result.timedOut;
            this.shouldCommit = result != null && result.shouldCommit;
            this.committedText = result != null ? result.committedText : null;
            this.errorMessage = result != null ? result.errorMessage
                    : "QuickJS evaluation returned no result";
        }
    }

    private QuickJsScriptEvaluator() {
    }

    public static Result evaluate(String scriptBody, String input, long timeoutMs) {
        return evaluate(scriptBody, input, timeoutMs, "");
    }

    public static Result evaluate(String scriptBody, String input, long timeoutMs,
            String globalJavaScript) {
        return evaluate(scriptBody, input, timeoutMs, globalJavaScript,
                GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits());
    }

    public static Result evaluate(String scriptBody, String input, long timeoutMs,
            String globalJavaScript,
            GboardTopRowSwipeSettings.JavaScriptRuntimeLimits javaScriptRuntimeLimits) {
        return evaluate(scriptBody, input, timeoutMs, globalJavaScript,
                javaScriptRuntimeLimits, null, "", 0, 0);
    }

    public static Result evaluate(String scriptBody, String input, long timeoutMs,
            String globalJavaScript,
            GboardTopRowSwipeSettings.JavaScriptRuntimeLimits javaScriptRuntimeLimits,
            Context context,
            String sampleText,
            int selectionStart,
            int selectionEnd) {
        GboardTopRowSwipeSettings.JavaScriptRuntimeLimits limits = javaScriptRuntimeLimits != null
                ? javaScriptRuntimeLimits
                : GboardTopRowSwipeSettings.defaultJavaScriptRuntimeLimits();
        long effectiveTimeoutMs = GboardQuickJsFeature.effectiveExecutionTimeoutMs(
                timeoutMs, scriptBody, globalJavaScript);
        String effectiveInput = GboardQuickJsFeature.isManualIncognitoActive() ? "" : input;
        SettingsTestHostEnvironment hostEnvironment = new SettingsTestHostEnvironment(
                context, sampleText, selectionStart, selectionEnd, limits.storageLimitBytes,
                effectiveTimeoutMs);
        return new Result(GboardQuickJsFeature.evaluateScript(
                new GboardQuickJsFeature.QuickJsNgScriptRuntime(
                        effectiveTimeoutMs,
                        limits,
                        hostEnvironment,
                        hostEnvironment::persistIfDirty),
                scriptBody,
                effectiveInput,
                effectiveTimeoutMs,
                globalJavaScript));
    }

    private static final class SettingsTestHostEnvironment
            implements QuickJsNgBridge.HostEnvironment {
        private final Context context;
        private final StringBuilder buffer;
        private int cursorStart;
        private int cursorEnd;
        private final GboardTopRowSwipeStorage.Session storage;
        private final long interactiveTimeoutMs;

        SettingsTestHostEnvironment(Context context, String sampleText,
                int selectionStart, int selectionEnd, int storageLimitBytes,
                long interactiveTimeoutMs) {
            this.context = context;
            this.interactiveTimeoutMs = interactiveTimeoutMs;
            String safeText = sampleText != null ? sampleText : "";
            this.buffer = new StringBuilder(safeText);
            int s = Math.max(0, Math.min(safeText.length(), selectionStart));
            int e = Math.max(0, Math.min(safeText.length(), selectionEnd));
            this.cursorStart = Math.min(s, e);
            this.cursorEnd = Math.max(s, e);
            String initialJson = context != null
                    ? GboardTopRowSwipeSettings.readJavaScriptStorageJson(context)
                    : "{}";
            this.storage = new GboardTopRowSwipeStorage.Session(initialJson, storageLimitBytes);
        }

        @Override
        public String getClipboard() {
            if (context == null) {
                return "";
            }
            return runOnMain(() -> {
                ClipboardManager cm = context.getSystemService(ClipboardManager.class);
                if (cm == null) {
                    return "";
                }
                ClipData clip = cm.getPrimaryClip();
                if (clip == null || clip.getItemCount() == 0
                        || GboardQuickJsFeature.isSensitiveClip(clip)) {
                    return "";
                }
                CharSequence text = clip.getItemAt(0).coerceToText(context);
                return text != null ? text.toString() : "";
            });
        }

        @Override
        public boolean setClipboard(String text) {
            if (context == null) {
                return false;
            }
            return runOnMain(() -> {
                ClipboardManager cm = context.getSystemService(ClipboardManager.class);
                if (cm == null) {
                    return Boolean.FALSE;
                }
                cm.setPrimaryClip(ClipData.newPlainText("Gboard", text != null ? text : ""));
                return Boolean.TRUE;
            }).booleanValue();
        }

        @Override
        public synchronized String getTextBeforeCursor(int maxChars) {
            if (GboardQuickJsFeature.isManualIncognitoActive()) {
                return "";
            }
            int start = Math.max(0, cursorStart - Math.max(0, maxChars));
            return buffer.substring(start, cursorStart);
        }

        @Override
        public synchronized String getTextAfterCursor(int maxChars) {
            if (GboardQuickJsFeature.isManualIncognitoActive()) {
                return "";
            }
            int end = Math.min(buffer.length(), cursorEnd + Math.max(0, maxChars));
            return buffer.substring(cursorEnd, end);
        }

        @Override
        public synchronized boolean deleteBeforeCursor(int count) {
            int toDelete = Math.min(cursorStart, Math.max(0, count));
            if (toDelete > 0) {
                buffer.delete(cursorStart - toDelete, cursorStart);
                cursorStart -= toDelete;
                cursorEnd -= toDelete;
            }
            return true;
        }

        @Override
        public synchronized boolean deleteAfterCursor(int count) {
            int toDelete = Math.min(buffer.length() - cursorEnd, Math.max(0, count));
            if (toDelete > 0) {
                buffer.delete(cursorEnd, cursorEnd + toDelete);
            }
            return true;
        }

        @Override
        public synchronized boolean moveCursor(int offset) {
            int target = Math.max(0, Math.min(buffer.length(), cursorEnd + offset));
            cursorStart = target;
            cursorEnd = target;
            return true;
        }

        @Override
        public synchronized boolean commitText(String text) {
            String safe = text != null ? text : "";
            buffer.replace(cursorStart, cursorEnd, safe);
            int nextPos = cursorStart + safe.length();
            cursorStart = nextPos;
            cursorEnd = nextPos;
            return true;
        }

        @Override
        public String storageGet(String key) {
            return storage.get(key);
        }

        @Override
        public void storageSet(String key, String value) {
            if (GboardQuickJsFeature.isManualIncognitoActive()) {
                return;
            }
            storage.set(key, value);
        }

        @Override
        public boolean storageRemove(String key) {
            return storage.remove(key);
        }

        @Override
        public void storageClear() {
            storage.clear();
        }

        @Override
        public String[] storageKeys() {
            return storage.keys();
        }

        @Override
        public int[] storageInfo() {
            return new int[] {storage.usedBytes(), storage.limitBytes(), storage.count()};
        }

        @Override
        public boolean showToast(String message) {
            String text = message != null ? message.trim() : "";
            if (text.isEmpty()) {
                return false;
            }
            if (context != null) {
                runOnMain(() -> {
                    Toast.makeText(context, text, Toast.LENGTH_SHORT).show();
                    return Boolean.TRUE;
                });
            }
            return true;
        }

        @Override
        public String getEditorInfoJson() {
            String pkg = context != null && context.getPackageName() != null
                    ? context.getPackageName() : "";
            int inputType = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE;
            return QuickJsNgBridge.serializeEditorInfoJson(pkg, inputType, 0, false, true, "");
        }

        @Override
        public synchronized String getAllText() {
            if (GboardQuickJsFeature.isManualIncognitoActive()) {
                return "";
            }
            return buffer.toString();
        }

        @Override
        public synchronized boolean replaceAllText(String text) {
            String safe = text != null ? text : "";
            buffer.setLength(0);
            buffer.append(safe);
            cursorStart = safe.length();
            cursorEnd = safe.length();
            return true;
        }

        @Override
        public boolean performEditorAction(int actionId) {
            return true;
        }

        @Override
        public synchronized boolean selectAll() {
            cursorStart = 0;
            cursorEnd = buffer.length();
            return true;
        }

        @Override
        public boolean openUrl(String url) {
            QuickJsNgBridge.validateExternalUrl(url);
            if (context == null) {
                return true;
            }
            return runOnMain(() -> {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url.trim()));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(intent);
                return Boolean.TRUE;
            }).booleanValue();
        }

        @Override
        public String showSingleChoice(String title, String[] options, int defaultIndex) {
            return GboardScriptChoiceDialog.showSingleChoiceSync(
                    context, title, options, defaultIndex,
                    Math.min(interactiveTimeoutMs, GboardScriptChoiceDialog.DEFAULT_WAIT_MS));
        }

        @Override
        public String[] showMultiChoice(String title, String[] options, int[] defaultSelectedIndices) {
            return GboardScriptChoiceDialog.showMultiChoiceSync(
                    context, title, options, defaultSelectedIndices,
                    Math.min(interactiveTimeoutMs, GboardScriptChoiceDialog.DEFAULT_WAIT_MS));
        }

        void persistIfDirty() {
            if (GboardQuickJsFeature.isManualIncognitoActive()) {
                return;
            }
            if (context != null && storage.isDirty()) {
                GboardTopRowSwipeSettings.writeJavaScriptStorageJson(context, storage.toJson());
            }
        }

        private static <T> T runOnMain(Callable<T> task) {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                try {
                    return task.call();
                } catch (Throwable throwable) {
                    throw new IllegalStateException(throwable.getMessage(), throwable);
                }
            }
            CountDownLatch latch = new CountDownLatch(1);
            AtomicReference<T> resultRef = new AtomicReference<>();
            AtomicReference<Throwable> errorRef = new AtomicReference<>();
            new Handler(Looper.getMainLooper()).post(() -> {
                try {
                    resultRef.set(task.call());
                } catch (Throwable throwable) {
                    errorRef.set(throwable);
                } finally {
                    latch.countDown();
                }
            });
            try {
                if (!latch.await(2000L, TimeUnit.MILLISECONDS)) {
                    throw new IllegalStateException("Test host UI call timed out");
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Test host UI call interrupted", interrupted);
            }
            if (errorRef.get() != null) {
                throw new IllegalStateException(errorRef.get().getMessage(), errorRef.get());
            }
            return resultRef.get();
        }
    }
}
