package app.bin0culars.extension.reddit;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.util.Log;
import app.bin0culars.extension.reddit.settings.BinocularsMods;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

@SuppressWarnings("unused")
public final class TextSizePatch implements BinocularsMods.CustomRow {

    private static final String TAG = "bin0culars";
    private static final List<Float> STEPS = buildSteps();

    public TextSizePatch() {}

    private static List<Float> buildSteps() {
        List<Float> steps = new ArrayList<>(16);
        for (int percent = 85; percent <= 150; percent += 5) {
            steps.add(percent / 100f);
        }
        steps.add(180 / 100f);
        steps.add(200 / 100f);
        return Collections.unmodifiableList(steps);
    }

    public static List<Float> textSizeSteps(List<?> original) {
        return STEPS;
    }

    private static void openTextSizeScreenBridge(Context context, Object screen, Object extra) {}

    @Override
    public String getSummary(Context context) {
        if (context == null) {
            return null;
        }
        String template = getString(context, "bin0culars_text_size_current");
        if (template.isEmpty()) {
            return null;
        }
        int percent = Math.round(context.getResources().getConfiguration().fontScale * 100);
        return String.format(Locale.getDefault(), template, percent);
    }

    @Override
    public void open(Context context, Runnable onChanged) {
        Activity activity = findActivity(context);
        if (activity == null) {
            return;
        }
        BinocularsMods.dismissSettings();
        try {
            openTextSizeScreenBridge(activity, null, null);
        } catch (Throwable t) {
            Log.e(TAG, "Failed to open text size screen", t);
        }
    }

    private static Activity findActivity(Context context) {
        Context current = context;
        while (current instanceof ContextWrapper) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            Context base = ((ContextWrapper) current).getBaseContext();
            if (base == current) {
                break;
            }
            current = base;
        }
        return null;
    }

    private static String getString(Context context, String name) {
        try {
            int id = context.getResources().getIdentifier(name, "string", context.getPackageName());
            if (id != 0) {
                return context.getString(id);
            }
        } catch (Throwable ignored) {
        }
        return "";
    }
}
