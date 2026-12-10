package app.template.extension.zalo.messages;

import android.content.Context;
import android.view.View;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.WeakHashMap;

import app.template.extension.zalo.settings.ZenPrefs;

/**
 * Keeps Zalo's native conversation row layout while right-aligning and shifting the right-side
 * metadata containers (unread count badge, sent time, mute/pin/mention indicators) inward by 3dp.
 */
public final class ConversationRowLayout {
    private static final Map<Object, Integer> BASE_MARGIN_RIGHT = new WeakHashMap<>();
    private static volatile Schema schema;

    private ConversationRowLayout() { }

    public static void afterInit(View row) { }

    public static void afterBind(View row) {
        alignRightMeta(row);
    }

    public static void afterNormalBind(View row) {
        alignRightMeta(row);
    }

    public static boolean isAvatarBadgeState(Object state) {
        return false;
    }

    private static void alignRightMeta(View row) {
        if (row == null) return;
        Context context = row.getContext();
        if (ZenPrefs.stockAppearance(context)) return;
        try {
            Schema s = resolveSchema(row.getClass().getClassLoader());
            int insetPx = Math.round(3f * context.getResources().getDisplayMetrics().density);
            shiftRightContainer(s, s.rowLine1Right.get(row), insetPx);
            shiftRightContainer(s, s.rowLine2Right.get(row), insetPx);
        } catch (ReflectiveOperationException | RuntimeException ignored) { }
    }

    private static void shiftRightContainer(Schema s, Object container, int insetPx)
            throws ReflectiveOperationException {
        if (container == null) return;
        Object lp = s.layoutParams.get(container);
        if (lp == null) return;
        s.paramsAlignParentRight.invoke(lp, Boolean.TRUE);
        Integer base = BASE_MARGIN_RIGHT.get(container);
        int current = s.marginRight.getInt(lp);
        if (base == null) {
            base = current;
            BASE_MARGIN_RIGHT.put(container, base);
        }
        int target = base + insetPx;
        if (current != target) {
            s.marginRight.setInt(lp, target);
        }
    }

    private static Schema resolveSchema(ClassLoader loader) throws ReflectiveOperationException {
        Schema current = schema;
        if (current != null && current.loader == loader) return current;
        Schema created = new Schema(loader);
        schema = created;
        return created;
    }

    private static final class Schema {
        final ClassLoader loader;
        final Field rowLine1Right;
        final Field rowLine2Right;
        final Field layoutParams;
        final Field marginRight;
        final Method paramsAlignParentRight;

        Schema(ClassLoader loader) throws ReflectiveOperationException {
            this.loader = loader;
            Class<?> commonRow = Class.forName("com.zing.zalo.ui.moduleview.message.TabMsgCommonItemModuleView", false, loader);
            Class<?> moduleClass = Class.forName("t3h", false, loader);
            Class<?> paramsClass = Class.forName("e3e", false, loader);
            rowLine1Right = commonRow.getDeclaredField("x");
            rowLine2Right = commonRow.getDeclaredField("z");
            rowLine1Right.setAccessible(true);
            rowLine2Right.setAccessible(true);
            layoutParams = moduleClass.getField("k");
            marginRight = paramsClass.getField("q");
            paramsAlignParentRight = paramsClass.getMethod("p", Boolean.class);
        }
    }
}
