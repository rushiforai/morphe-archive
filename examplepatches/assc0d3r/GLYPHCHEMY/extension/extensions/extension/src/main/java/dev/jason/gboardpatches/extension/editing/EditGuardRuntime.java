package dev.jason.gboardpatches.extension.editing;

import android.content.Context;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.ExtractedText;
import android.view.inputmethod.ExtractedTextRequest;
import android.view.inputmethod.InputConnection;

import java.util.function.BooleanSupplier;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettings;

/** Whole-field copy/cut guard and single-step whole-cut undo (wmkeyboard c5d242388). */
public final class EditGuardRuntime {
    public static final String PREF_COPY_CUT_WHOLE_FIELD = "pref_copy_cut_whole_field";

    private static final Object LOCK = new Object();
    private static String lastWholeCutText;
    private static String lastWholeCutPackage;

    private EditGuardRuntime() {}

    public static boolean isWholeFieldEnabled(Context context) {
        try {
            return GboardPatchesSettings.readRuntimeSetting(context,
                    preferences -> preferences.getBoolean(PREF_COPY_CUT_WHOLE_FIELD, true), true);
        } catch (Throwable ignored) {
            return true;
        }
    }

    public static void clearWholeCutSnapshot() {
        synchronized (LOCK) {
            lastWholeCutText = null;
            lastWholeCutPackage = null;
        }
    }

    public static String snapshotForTest() {
        synchronized (LOCK) {
            return lastWholeCutText;
        }
    }

    public static void onNonUndoKey() {
        clearWholeCutSnapshot();
    }

    public static boolean performCopyOrCut(
            InputConnection connection,
            EditorInfo editorInfo,
            int actionId,
            boolean selectAllWhenUnselected,
            boolean copyCutWholeField,
            BooleanSupplier isCurrentEditor) {
        if (connection == null || isCurrentEditor == null || !isCurrentEditor.getAsBoolean()) {
            return false;
        }
        boolean cut = actionId == android.R.id.cut;
        boolean copy = actionId == android.R.id.copy;
        if (!cut && !copy) {
            return false;
        }
        try {
            CharSequence selected = connection.getSelectedText(0);
            if (!isCurrentEditor.getAsBoolean()) {
                return false;
            }
            if (selected != null && selected.length() > 0) {
                clearWholeCutSnapshot();
                return connection.performContextMenuAction(actionId);
            }
            if (!copyCutWholeField && !selectAllWhenUnselected) {
                return false;
            }
            ExtractedText extracted = null;
            if (cut && copyCutWholeField) {
                try {
                    extracted = connection.getExtractedText(new ExtractedTextRequest(), 0);
                } catch (Throwable ignored) {
                    extracted = null;
                }
                if (!isCurrentEditor.getAsBoolean()) {
                    return false;
                }
            }
            if (!connection.performContextMenuAction(android.R.id.selectAll)
                    || !isCurrentEditor.getAsBoolean()) {
                return false;
            }
            CharSequence nowSelected = connection.getSelectedText(0);
            if (nowSelected == null || nowSelected.length() == 0) {
                return false;
            }
            if (cut && copyCutWholeField) {
                String fullText = extracted == null || extracted.text == null
                        ? null : extracted.text.toString();
                if (fullText != null && !fullText.isEmpty()) {
                    synchronized (LOCK) {
                        lastWholeCutText = fullText;
                        lastWholeCutPackage = editorInfo == null ? null : editorInfo.packageName;
                    }
                }
            } else {
                clearWholeCutSnapshot();
            }
            boolean performed = connection.performContextMenuAction(actionId);
            if (!performed) {
                clearWholeCutSnapshot();
            }
            return performed;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static boolean tryRestoreWholeCut(InputConnection connection, EditorInfo editorInfo) {
        if (connection == null) {
            return false;
        }
        String text;
        String packageName;
        synchronized (LOCK) {
            text = lastWholeCutText;
            packageName = lastWholeCutPackage;
        }
        if (text == null || text.isEmpty()) {
            return false;
        }
        try {
            String currentPackage = editorInfo == null ? null : editorInfo.packageName;
            if (packageName != null && currentPackage != null
                    && !packageName.equals(currentPackage)) {
                return false;
            }
            ExtractedText extracted = connection.getExtractedText(new ExtractedTextRequest(), 0);
            if (extracted == null || extracted.text == null || extracted.text.length() != 0) {
                return false;
            }
            connection.beginBatchEdit();
            try {
                boolean restored = connection.commitText(text, 1);
                if (restored) {
                    clearWholeCutSnapshot();
                }
                return restored;
            } finally {
                connection.endBatchEdit();
            }
        } catch (Throwable ignored) {
            return false;
        }
    }
}
