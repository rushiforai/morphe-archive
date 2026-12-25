package app.geminipatch.extension;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.app.SearchManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognizerIntent;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Locale;

/** Use Android voice input on explicit selection or as a retry after a denied Google search. */
@SuppressWarnings("deprecation")
public final class DeviceVoiceSearch extends Fragment {
    private static final String TAG = "geminipatch.device_voice";
    private static final int REQUEST = 79;
    private static volatile WeakReference<Activity> host = new WeakReference<>(null);

    public static void resumed(Activity activity) {
        host = new WeakReference<>(activity);
    }

    static boolean isDenied(Throwable error) {
        for (int i = 0; i < 8 && error != null; i++, error = error.getCause()) {
            String message = error.getMessage();
            if (message != null && (message.equals("PERMISSION_DENIED")
                    || message.startsWith("PERMISSION_DENIED:"))) return true;
        }
        return false;
    }

    public static void failed(Throwable error) {
        if (!isDenied(error)) return;
        WeakReference<Activity> expected = host;
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() { offer(expected.get()); }
        }, 400);
    }

    private static boolean active(Activity a) {
        return a != null && a == host.get() && !a.isFinishing() && !a.isDestroyed() && a.hasWindowFocus();
    }

    private static void offer(Activity a) {
        if (!active(a)) return;
        int id = a.getResources().getIdentifier("googleapp_voice_search_container", "id", a.getPackageName());
        View view = id == 0 ? null : a.findViewById(id);
        if (!(view instanceof FrameLayout) || !view.isShown() || view.findViewWithTag(TAG) != null) return;
        FrameLayout panel = (FrameLayout) view;
        Button button = new Button(a);
        button.setTag(TAG);
        button.setAllCaps(false);
        button.setText("ja".equals(Locale.getDefault().getLanguage())
                ? "端末の音声入力で検索" : "Search using device voice input");
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        params.bottomMargin = panel.getHeight() / 4;
        button.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { launch(a, button); }
        });
        panel.addView(button, params);
    }

    /** Called only on a search-box mic tap. Never redirect Assistant, Gemini or hotwords. */
    public static boolean direct() {
        Activity a = host.get();
        if (!active(a) || !a.getSharedPreferences(a.getPackageName() + "_preferences", 0)
                .getBoolean("geminipatch_device_voice", false)) return false;
        return launch(a, null);
    }

    private static boolean launch(Activity a, Button button) {
        if (!active(a)) return false;
        FragmentManager fm = a.getFragmentManager();
        if (fm.isStateSaved()) return false;
        if (fm.findFragmentByTag(TAG) != null) return true;
        DeviceVoiceSearch receiver = new DeviceVoiceSearch();
        try {
            fm.beginTransaction().add(receiver, TAG).commitNow();
            receiver.startActivityForResult(new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                    .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_WEB_SEARCH)
                    .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1), REQUEST);
            return true;
        } catch (ActivityNotFoundException | SecurityException | IllegalStateException unavailable) {
            receiver.close();
            if (button == null) return false;
            button.setEnabled(false);
            button.setText("ja".equals(Locale.getDefault().getLanguage())
                    ? "端末の音声入力を利用できません" : "Device voice input unavailable");
            return false;
        }
    }

    private void close() {
        if (isAdded()) getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();
    }

    @Override public void onActivityResult(int code, int result, Intent data) {
        super.onActivityResult(code, result, data);
        if (code != REQUEST) return;
        Activity a = getActivity();
        close();
        if (a == null || a.isFinishing() || a.isDestroyed() || result != Activity.RESULT_OK || data == null) return;
        String query;
        try {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results == null || results.isEmpty() || results.get(0) == null) return;
            query = results.get(0).trim();
        } catch (RuntimeException invalidResult) {
            return;
        }
        if (query.isEmpty()) return;
        try {
            a.startActivity(new Intent(Intent.ACTION_WEB_SEARCH).setPackage(a.getPackageName())
                    .putExtra(SearchManager.QUERY, query));
        } catch (ActivityNotFoundException | SecurityException ignored) {
            // Never forward the transcript to another search app.
        }
    }
}
