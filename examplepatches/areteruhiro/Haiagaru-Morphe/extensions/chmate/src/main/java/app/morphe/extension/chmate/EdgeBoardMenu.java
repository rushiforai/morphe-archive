package app.morphe.extension.chmate;

import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;

/** Opens the site's verification page from the board's actions. */
public final class EdgeBoardMenu {
    private static final String LABEL = "エッヂの閲覧認証";

    public static void appendLegacy(Object fragment, View root) {
        try {
            Object model = NativeFields.find(fragment.getClass(), "e").get(fragment);
            Object board = NativeFields.find(model.getClass(), "d").get(model);
            if (!"edge:liveedge".equals(EdgeReporterId.scope(board))) return;
            Button adjacent = browserButton(root);
            if (adjacent == null || !(adjacent.getParent() instanceof LinearLayout)) return;
            LinearLayout parent = (LinearLayout) adjacent.getParent();
            if (parent.findViewWithTag(LABEL) != null) return;
            Button button = new Button(adjacent.getContext());
            button.setText(LABEL);
            button.setTag(LABEL);
            button.setOnClickListener(view -> open());
            parent.addView(button, parent.indexOfChild(adjacent) + 1,
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } catch (ReflectiveOperationException | RuntimeException error) {
            android.util.Log.w("Haiagaru", "Could not add Edge board action", error);
        }
    }

    private static Button browserButton(View view) {
        if (view instanceof Button) {
            String text = ((Button) view).getText().toString();
            if (text.equals("他のアプリで開く") || text.equalsIgnoreCase("Open in another app")) return (Button) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                Button found = browserButton(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }

    public static List<?> appendRows(List<?> rows, Object model) {
        if (rows.isEmpty()) return rows;
        try {
            boolean legacy = rows.get(0).getClass().getName().equals("o.removeAllViews$write");
            Object board = NativeFields.find(model.getClass(), legacy ? "b" : "j").get(model);
            if (!"edge:liveedge".equals(EdgeReporterId.scope(board))) return rows;
            Class<?> type = rows.get(0).getClass();
            ClassLoader loader = type.getClassLoader();
            Class<?> callback = loader.loadClass(legacy ? "o.binderDied" : "o.zzcbx");
            Object unit = NativeFields.find(loader.loadClass(legacy ? "o.Ff11" : "o.zzbwq"), legacy ? "c" : "INSTANCE").get(null);
            Object action = Proxy.newProxyInstance(loader, new Class<?>[]{callback}, (self, method, args) -> {
                switch (method.getName()) {
                    case "hashCode": return System.identityHashCode(self);
                    case "equals": return self == args[0];
                    case "toString": return LABEL;
                    default: open(); return unit;
                }
            });
            Object row;
            if (legacy) row = type.getConstructor(String.class, callback).newInstance(LABEL, action);
            else {
                Class<?> icon = loader.loadClass("o.AdControlButtonb");
                Object originalIcon = NativeFields.find(type, "c").get(rows.get(0));
                row = type.getConstructor(String.class, icon, callback, boolean.class)
                        .newInstance(LABEL, originalIcon, action, false);
                @SuppressWarnings("unchecked") List<Object> builder = (List<Object>) rows;
                builder.add(Math.min(2, builder.size()), row);
                return rows;
            }
            List<Object> result = new ArrayList<>(rows);
            result.add(Math.min(2, result.size()), row);
            return result;
        } catch (ReflectiveOperationException | RuntimeException error) {
            android.util.Log.w("Haiagaru", "Could not add Edge board action", error);
            return rows;
        }
    }

    private static void open() {
        Activity activity = Haiagaru.toolbarActivity(null);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        ReadingAuth.open(activity, ReadingAuthRules.BOARD_PAGE);
    }

    private EdgeBoardMenu() {}
}
