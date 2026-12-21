package oto.queue;

import android.content.res.Resources;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

public final class QueueMenu {
    private static final int ADD_THROUGH = -202601;
    private static final int ADD_SINGLE = -202602;
    private static final int NATIVE_ADD_TO_QUEUE = 0x7f0a0083;
    private static final int ADD_TO_QUEUE_LABEL = 0x7f140028;
    private static final int QUEUE_ICON = 0x7f080270;

    private QueueMenu() {}

    public static List<?> actions(List<?> nativeActions, Object row) {
        if (!QueueRuntime.canPromote(row)) return nativeActions;
        try {
            Class<?> type = Class.forName("jֲ", false, QueueMenu.class.getClassLoader());
            Constructor<?> constructor = type.getConstructor(int.class, int.class, int.class, boolean.class);
            List<Object> augmented = new ArrayList<>(nativeActions);
            Object nativeAdd = constructor.newInstance(NATIVE_ADD_TO_QUEUE, QUEUE_ICON, ADD_TO_QUEUE_LABEL, false);
            int position = augmented.indexOf(nativeAdd);
            if (position >= 0) augmented.remove(position);
            else position = augmented.size();
            augmented.add(position, constructor.newInstance(ADD_SINGLE, QUEUE_ICON, ADD_TO_QUEUE_LABEL, false));
            augmented.add(position + 1, constructor.newInstance(ADD_THROUGH, QUEUE_ICON, ADD_THROUGH, false));
            return augmented;
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Voce del menu coda di Oto", error);
        }
    }

    public static String label(Resources resources, int id) {
        if (id == ADD_THROUGH) return "Aggiungi alla coda fino a qui";
        return resources.getString(id);
    }

    public static boolean handle(Object row, int action) {
        if (action != ADD_SINGLE && action != ADD_THROUGH) return false;
        QueueRuntime.promoteUpcoming(row, action == ADD_THROUGH);
        return true;
    }
}
