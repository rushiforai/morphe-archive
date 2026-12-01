package dev.zioyre.ramblercustomendpoint.protocol;

import android.text.InputType;
import android.view.inputmethod.EditorInfo;

/** Maps {@link EditorInfo#inputType} to the Protocol v1 {@code app_context.input_type} label. */
public final class InputTypes {
    private InputTypes() {
    }

    public static String describe(int t) {
        int cls = t & InputType.TYPE_MASK_CLASS;
        int var = t & InputType.TYPE_MASK_VARIATION;
        switch (cls) {
            case InputType.TYPE_CLASS_NUMBER:
                return (var == InputType.TYPE_NUMBER_VARIATION_PASSWORD) ? "password" : "number";
            case InputType.TYPE_CLASS_PHONE:
                return "phone";
            case InputType.TYPE_CLASS_DATETIME:
                return "datetime";
            case InputType.TYPE_CLASS_TEXT:
                switch (var) {
                    case InputType.TYPE_TEXT_VARIATION_PASSWORD:
                    case InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD:
                    case InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD:
                        return "password";
                    case InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS:
                    case InputType.TYPE_TEXT_VARIATION_WEB_EMAIL_ADDRESS:
                        return "email";
                    case InputType.TYPE_TEXT_VARIATION_URI:
                        return "uri";
                    case InputType.TYPE_TEXT_VARIATION_PERSON_NAME:
                        return "person_name";
                    case InputType.TYPE_TEXT_VARIATION_EMAIL_SUBJECT:
                        return "email_subject";
                    case InputType.TYPE_TEXT_VARIATION_SHORT_MESSAGE:
                        return "short_message";
                    case InputType.TYPE_TEXT_VARIATION_LONG_MESSAGE:
                        return "long_message";
                    case InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS:
                        return "postal_address";
                    case InputType.TYPE_TEXT_VARIATION_FILTER:
                        return "search";
                    default:
                        return (t & InputType.TYPE_TEXT_FLAG_MULTI_LINE) != 0
                                ? "text_multi_line" : "text";
                }
            default:
                return "text";
        }
    }

    /** Password fields and fields that opt out of personalized learning never share text. */
    public static boolean isSensitive(EditorInfo info) {
        if (info == null) {
            return false;
        }
        if ("password".equals(describe(info.inputType))) {
            return true;
        }
        return (info.imeOptions & EditorInfo.IME_FLAG_NO_PERSONALIZED_LEARNING) != 0;
    }
}
