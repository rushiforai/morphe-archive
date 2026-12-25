package app.geminipatch.extension;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.ContextWrapper;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;

/** One settings entry that opens the choice between each original app and its patched copies. */
final class PatchedAppsSettings {
    static final String KEY = "geminipatch_patched_apps";

    private PatchedAppsSettings() {}

    /** A plain preference. The caller sets its key, title and icon like those of the switches. */
    static Object preference(Class<?> type, Context context) throws ReflectiveOperationException {
        Object row = type.getConstructor(Context.class, AttributeSet.class).newInstance(context, null);
        Field listener = clickListener(type);
        listener.set(row, Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] { listener.getType() },
                new InvocationHandler() {
                    @Override public Object invoke(Object proxy, Method method, Object[] args) {
                        if (method.getDeclaringClass() == Object.class) {
                            switch (method.getName()) {
                                case "equals": return proxy == args[0];
                                case "hashCode": return System.identityHashCode(proxy);
                                default: return "Patched apps preference listener";
                            }
                        }
                        show(context);
                        return true;
                    }
                }));
        return row;
    }

    /** Names differ in each version: OnPreferenceClickListener is the one that maps a Preference to a boolean. */
    static Field clickListener(Class<?> preference) throws NoSuchFieldException {
        for (Field field : preference.getDeclaredFields()) {
            if (Modifier.isStatic(field.getModifiers()) || !field.getType().isInterface()) continue;
            Method[] methods = field.getType().getMethods();
            if (methods.length != 1 || methods[0].getReturnType() != boolean.class) continue;
            Class<?>[] parameters = methods[0].getParameterTypes();
            if (parameters.length != 1 || parameters[0] != preference) continue;
            field.setAccessible(true);
            return field;
        }
        throw new NoSuchFieldException("OnPreferenceClickListener");
    }

    static void show(Context context) {
        Activity activity = activity(context);
        if (activity == null || activity.isFinishing()) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(activity,
                android.R.style.Theme_DeviceDefault_Dialog_Alert);
        if ((activity.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                != android.content.res.Configuration.UI_MODE_NIGHT_YES) {
            builder = new AlertDialog.Builder(activity, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert);
        }
        Context themed = builder.getContext();
        HapticText text = new HapticText(activity);
        ScrollView scroll = new ScrollView(themed);
        scroll.addView(content(themed, text));
        builder.setTitle(text.apps).setView(scroll).setPositiveButton(android.R.string.ok, null).show();
    }

    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }

    private static View content(Context context, HapticText text) {
        int unit = Math.round(8 * context.getResources().getDisplayMetrics().density);
        LinearLayout content = new LinearLayout(context);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPaddingRelative(3 * unit, unit, 3 * unit, unit);
        content.addView(label(context, text.appsInfo, 14, android.R.attr.textColorSecondary));
        for (Map.Entry<String, List<String>> app : PatchedApps.choices(context).entrySet()) {
            content.addView(choice(context, text, app.getKey(), app.getValue(), unit));
        }
        return content;
    }

    private static View choice(Context context, HapticText text, String original, List<String> copies, int unit) {
        LinearLayout app = new LinearLayout(context);
        app.setOrientation(LinearLayout.VERTICAL);
        app.setPadding(0, 2 * unit, 0, 0);
        boolean installed = PatchedApps.label(context, original) != null;
        String shown = installed ? original : copies.get(0);
        TextView title = label(context, PatchedApps.label(context, shown) + "\n" + original, 16, android.R.attr.textColorPrimary);
        title.setGravity(Gravity.CENTER_VERTICAL);
        Drawable icon = PatchedApps.icon(context, shown);
        if (icon != null) {
            icon.setBounds(0, 0, 3 * unit, 3 * unit);
            title.setCompoundDrawablesRelative(icon, null, null, null);
            title.setCompoundDrawablePadding(unit + unit / 2);
        }
        app.addView(title);

        RadioGroup group = new RadioGroup(context);
        String chosen = PatchedApps.chosenFor(context, original);
        add(group, text.original + (installed ? "" : " (" + text.absent + ")"), chosen == null, unit);
        for (String copy : copies) {
            add(group, PatchedApps.withPatcher(PatchedApps.label(context, copy), copy) + "\n" + copy, copy.equals(chosen), unit);
        }
        group.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(RadioGroup buttons, int id) {
                int index = buttons.indexOfChild(buttons.findViewById(id));
                if (index >= 0) PatchedApps.choose(context, copies, index == 0 ? null : copies.get(index - 1));
            }
        });
        app.addView(group);
        return app;
    }

    private static void add(RadioGroup group, String text, boolean checked, int unit) {
        RadioButton button = new RadioButton(group.getContext());
        button.setId(View.generateViewId());
        button.setText(text);
        button.setMinHeight(6 * unit);
        group.addView(button, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (checked) group.check(button.getId());
    }

    private static TextView label(Context context, String text, int size, int color) {
        TextView view = new TextView(context);
        view.setText(text);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, size);
        android.content.res.TypedArray colors = context.obtainStyledAttributes(new int[] { color });
        try {
            view.setTextColor(colors.getColorStateList(0));
        } finally {
            colors.recycle();
        }
        return view;
    }
}
