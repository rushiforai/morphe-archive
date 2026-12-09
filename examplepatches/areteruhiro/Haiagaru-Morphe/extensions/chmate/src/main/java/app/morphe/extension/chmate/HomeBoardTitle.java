package app.morphe.extension.chmate;

import java.lang.reflect.Field;
import java.util.List;

/** Keep ChMate's board-title discovery separate from the titles in its subject list. */
public final class HomeBoardTitle {
    private HomeBoardTitle() {}

    public static boolean isThreadTitle(String title, List<?> subject) {
        if (title == null || subject == null || subject.isEmpty()) return false;
        String candidate = title.trim();
        if (candidate.isEmpty()) return false;
        Field titleField = null;
        for (Object row : subject) {
            if (row == null || !row.getClass().getName().equals("o.setSkipText")) continue;
            try {
                if (titleField == null) titleField = NativeFields.find(row.getClass(), "c");
                if (candidate.equals(titleField.get(row))) return true;
            } catch (ReflectiveOperationException unavailable) {
                return false;
            }
        }
        return false;
    }
}
