package io.github.slyakotdev.extension.tunein;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.util.Log;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.NumberPicker;
import android.widget.TextView;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.concurrent.TimeUnit;

/** Adds a "Custom…" row to TuneIn's sleep timer list. */
@SuppressWarnings("unused")
public final class CustomSleepTimer {
    private static final String TAG = "SlyakotTuneInSleep";
    private static final String KEY_LAST_MINUTES = "slyakot_custom_sleep_minutes";
    private static final int DEFAULT_MINUTES = 10;
    private static final int MAX_HOURS = 12;

    private CustomSleepTimer() {
    }

    /**
     * Called once the list is on screen.
     *
     * @param timer  TuneIn's SettingsSleepTimer, whose only abstract method sets a new length
     * @param dialog its ThemedAlertDialog, which wraps the dialog and its list
     */
    public static void addRow(Object timer, Object dialog) {
        try {
            ListView list = fieldOfType(dialog, ListView.class);
            Dialog window = fieldOfType(dialog, Dialog.class);
            int count = list.getAdapter().getCount();

            // Same look as TuneIn's rows, because it is one of them with another label.
            View row = list.getAdapter().getView(0, null, list);
            TextView label = firstText(row);
            if (label == null) {
                throw new IllegalStateException("No label in the sleep timer row");
            }
            label.setText("Custom…");

            AdapterView.OnItemClickListener original = list.getOnItemClickListener();
            list.addFooterView(row, null, true);
            list.setOnItemClickListener((parent, view, position, id) -> {
                if (position < count) {
                    original.onItemClick(parent, view, position, id);
                } else {
                    window.dismiss();
                    pickLength(list.getContext(), timer);
                }
            });
        } catch (Throwable t) {
            Log.e(TAG, "Could not add the custom sleep timer", t);
        }
    }

    private static void pickLength(Context context, Object timer) {
        boolean night = (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        AlertDialog.Builder builder = new AlertDialog.Builder(context, night
                ? android.R.style.Theme_DeviceDefault_Dialog_Alert
                : android.R.style.Theme_DeviceDefault_Light_Dialog_Alert);
        Context themed = builder.getContext();

        SharedPreferences prefs = TuneInSettings.prefs();
        int last = prefs.getInt(KEY_LAST_MINUTES, DEFAULT_MINUTES);
        NumberPicker hours = picker(themed, MAX_HOURS, last / 60);
        NumberPicker minutes = picker(themed, 59, last % 60);

        LinearLayout content = new LinearLayout(themed);
        content.setGravity(Gravity.CENTER);
        content.addView(hours);
        content.addView(unit(themed, "h"));
        content.addView(minutes);
        content.addView(unit(themed, "min"));

        builder.setTitle("Sleep timer")
                .setView(content)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(android.R.string.ok, (d, which) -> {
                    // Saves a number that was typed but not confirmed.
                    hours.clearFocus();
                    minutes.clearFocus();
                    int total = hours.getValue() * 60 + minutes.getValue();
                    if (total > 0) {
                        prefs.edit().putInt(KEY_LAST_MINUTES, total).apply();
                        setLength(timer, TimeUnit.MINUTES.toMillis(total));
                    }
                })
                .show();
    }

    private static void setLength(Object timer, long millis) {
        try {
            for (Class<?> c = timer.getClass(); c != null; c = c.getSuperclass()) {
                for (Method method : c.getDeclaredMethods()) {
                    Class<?>[] parameters = method.getParameterTypes();
                    if (Modifier.isAbstract(method.getModifiers())
                            && parameters.length == 1 && parameters[0] == long.class) {
                        method.setAccessible(true);
                        method.invoke(timer, millis);
                        return;
                    }
                }
            }
            throw new NoSuchMethodException("onNewDuration(long)");
        } catch (Throwable t) {
            Log.e(TAG, "Could not set the custom sleep timer", t);
        }
    }

    private static NumberPicker picker(Context context, int max, int value) {
        NumberPicker picker = new NumberPicker(context);
        picker.setMinValue(0);
        picker.setMaxValue(max);
        picker.setValue(value);
        return picker;
    }

    private static TextView unit(Context context, String text) {
        TextView view = new TextView(context);
        int padding = Math.round(12 * context.getResources().getDisplayMetrics().density);
        view.setPadding(padding, 0, padding, 0);
        view.setText(text);
        return view;
    }

    private static TextView firstText(View view) {
        if (view instanceof TextView) {
            return (TextView) view;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                TextView found = firstText(group.getChildAt(i));
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static <T> T fieldOfType(Object owner, Class<T> type) throws Exception {
        for (Field field : owner.getClass().getDeclaredFields()) {
            if (type.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                return type.cast(field.get(owner));
            }
        }
        throw new NoSuchFieldException(type.getName());
    }
}
