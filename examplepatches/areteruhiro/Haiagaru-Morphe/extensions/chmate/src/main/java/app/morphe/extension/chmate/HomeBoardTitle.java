package app.morphe.extension.chmate;

import java.lang.reflect.Field;
import java.util.List;

/** Keep ChMate's board-title discovery separate from the titles in its subject list. */
public final class HomeBoardTitle {
    private HomeBoardTitle() {}

    private static String normalize(String title) {
        return BbsMenuHtml.decode(title).replaceAll("[\\s\\p{Z}]+", " ").trim();
    }

    public static boolean isThreadTitle(String title, List<?> subject) {
        if (title == null || subject == null || subject.isEmpty()) return false;
        String candidate = normalize(title);
        if (candidate.isEmpty()) return false;
        Field titleField = null;
        for (Object row : subject) {
            if (row == null || !row.getClass().getName().equals("o.setSkipText")) continue;
            try {
                if (titleField == null) titleField = NativeFields.find(row.getClass(), "c");
                Object value = titleField.get(row);
                if (value instanceof String && candidate.equals(normalize((String) value))) return true;
            } catch (ReflectiveOperationException unavailable) {
                return false;
            }
        }
        return false;
    }
}
