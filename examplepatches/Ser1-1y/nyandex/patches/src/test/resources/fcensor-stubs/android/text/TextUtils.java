package android.text;

public class TextUtils {
    public static String join(CharSequence delimiter, Iterable<?> tokens) {
        StringBuilder text = new StringBuilder();
        for (Object token : tokens) {
            if (text.length() > 0) text.append(delimiter);
            text.append(token);
        }
        return text.toString();
    }
}
