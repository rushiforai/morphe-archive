package cv.nguoiquanli.nqlpatches.extension.tuya;

import android.content.Context;
import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import java.util.Map;
import java.util.WeakHashMap;

/** The first NetworkCell is our entry at the end of the first Settings group. */
public final class SettingsEntry {
    private static final Map<Context, java.lang.ref.WeakReference<Object>> FIRST_ROWS = new WeakHashMap<>();

    private SettingsEntry() { }

    public static void bound(Object cell, Object holder) {
        try {
            View row = holder instanceof View ? (View) holder
                : (View) holder.getClass().getField("itemView").get(holder);
            Context context = row.getContext();
            if (!FIRST_ROWS.containsKey(context) || FIRST_ROWS.get(context).get() == null) FIRST_ROWS.put(context, new java.lang.ref.WeakReference<>(cell));
            if (FIRST_ROWS.get(context).get() != cell) return;
            int id = context.getResources().getIdentifier("menu_list_title", "id", context.getPackageName());
            TextView title = row.findViewById(id);
            if (title != null) title.setText(OptionsActivity.title(context));
            row.setOnClickListener(v -> context.startActivity(new Intent(context, OptionsActivity.class)));
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            // Tuya can replace its Settings view holder without crashing the host app.
        }
    }

}
