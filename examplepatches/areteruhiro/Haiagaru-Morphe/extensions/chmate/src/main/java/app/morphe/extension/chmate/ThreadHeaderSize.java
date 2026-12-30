package app.morphe.extension.chmate;

import android.view.View;
import android.util.TypedValue;
import android.app.Activity;
import android.widget.LinearLayout;
import android.widget.Spinner;
import java.util.ArrayList;
import java.util.WeakHashMap;

/** Independent size for the native response-screen title, including its custom drawn view. */
public final class ThreadHeaderSize {
    static final String KEY = "threadHeaderSizeDp";
    private static final WeakHashMap<View, Integer> original = new WeakHashMap<>();
    private static final WeakHashMap<View, Boolean> bound = new WeakHashMap<>();
    private ThreadHeaderSize() {}

    static void addSettings(LinearLayout section, Activity activity) {
        try {
            String version = activity.getPackageManager().getPackageInfo(activity.getPackageName(), 0).versionName;
            if (!version.contains("191") && !version.contains("242")) return;
        } catch (Exception unavailable) { return; }
        String[] choices = new String[30];
        choices[0] = "端末の設定に従う（初期値）";
        for (int i = 1; i < choices.length; i++) choices[i] = (i + 7) + " dp";
        int saved = FeatureSwitches.prefs(activity).getInt(KEY, 0);
        Spinner choice = Haiagaru.addSpinner(section, activity,
                "スレ画面上部のタイトル文字サイズ", choices, saved >= 8 && saved <= 36 ? saved - 7 : 0);
        new LiveSettings(FeatureSwitches.prefs(activity), () -> {
            for (View bar : new ArrayList<>(bound.keySet())) apply(bar);
        }).choice(choice, KEY, i -> i == 0 ? 0 : i + 7);
    }

    public static void apply(Object toolbar) {
        if (!(toolbar instanceof View)) return;
        View bar = (View) toolbar;
        bound.put(bar, Boolean.TRUE);
        int size = FeatureSwitches.prefs(bar.getContext()).getInt(KEY, 0);
        if (size == 0 && !original.containsKey(bar)) return;
        try {
            boolean old = toolbar.getClass().getName().contains("r8lambdaBgNel");
            Object title = NativeFields.find(toolbar.getClass(), old ? "i" : "p").get(toolbar);
            if (!(title instanceof View)) return;
            View titleView = (View) title;
            Object layout = NativeFields.find(title.getClass(), old ? "e" : "o").get(title);
            int nativeSize = Math.round(NativeFields.find(layout.getClass(), old ? "r" : "t").getFloat(layout));
            if (size == 0) {
                int restored = original.remove(bar);
                title.getClass().getMethod("setRawTextSize", int.class).invoke(title, restored);
                title.getClass().getMethod("setMinTextSize", float.class).invoke(title, 11f);
                return;
            }
            original.putIfAbsent(bar, nativeSize);
            int pixels = Math.round(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,
                    Math.max(8, Math.min(36, size)), titleView.getResources().getDisplayMetrics()));
            title.getClass().getMethod("setMinTextSize", float.class).invoke(title,
                    Math.min(11f, pixels / titleView.getResources().getDisplayMetrics().scaledDensity));
            title.getClass().getMethod("setRawTextSize", int.class).invoke(title, pixels);
        } catch (Exception unavailable) {
            android.util.Log.w("Haiagaru", "Thread header font unavailable", unavailable);
        }
    }
}
