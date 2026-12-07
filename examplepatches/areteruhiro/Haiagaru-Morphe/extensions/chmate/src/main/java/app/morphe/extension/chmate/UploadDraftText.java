package app.morphe.extension.chmate;

import android.text.Editable;
import android.view.inputmethod.BaseInputConnection;
import android.widget.EditText;

/** Append the result in the existing input buffer without replacing the IME composition. */
public final class UploadDraftText {
    private UploadDraftText() {}

    public static boolean nativeResult(Object fragment, String result) {
        if (result == null || result.isEmpty()) return false;
        String bindingField;
        String bodyField;
        if (fragment.getClass().getName().equals("o.p9ExternalSyntheticLambda6")) {
            bindingField = "d";
            bodyField = "f";
        } else {
            String version = RuntimeVersion.get(Haiagaru.applicationContextForExtension());
            if ("0.8.10.242 dev".equals(version)) {
                bindingField = "i";
                bodyField = "b";
            } else {
                bindingField = "h";
                bodyField = "a";
            }
        }
        try {
            Object binding = NativeFields.find(fragment.getClass(), bindingField).get(fragment);
            if (binding == null) return false;
            Object body = NativeFields.find(binding.getClass(), bodyField).get(binding);
            return body instanceof EditText && appendWhileComposing((EditText) body, result);
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }

    static boolean appendWhileComposing(EditText body, String result) {
        Editable text = body.getText();
        if (BaseInputConnection.getComposingSpanStart(text) < 0) return false;
        int start = body.getSelectionStart();
        int end = body.getSelectionEnd();
        int length = text.length();
        String suffix = length == 0 || text.charAt(length - 1) == '\n' ? result : "\n" + result;
        body.beginBatchEdit();
        try {
            text.insert(length, suffix);
            if (start >= 0 && end >= 0 && (start != body.getSelectionStart() || end != body.getSelectionEnd())) {
                body.setSelection(start, end);
            }
        } finally {
            body.endBatchEdit();
        }
        return true;
    }
}
