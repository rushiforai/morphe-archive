package app.morphe.extension.chmate;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Toast;

final class ManualDroppedThreads {
    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences("haiagaru.manual-dropped-threads", Context.MODE_PRIVATE);
    }

    static boolean contains(Context context, String key) {
        return context != null && key != null && preferences(context).getBoolean(key, false);
    }

    static final class Action implements Runnable {
        private final Activity activity;
        private final String key;

        Action(Activity activity, String key) {
            this.activity = activity;
            this.key = key;
        }

        String label() {
            return contains(activity, key) ? "DAT落ち扱いを解除" : "DAT落ち扱いにする";
        }

        @Override public void run() {
            boolean marked = contains(activity, key);
            SharedPreferences.Editor edit = preferences(activity).edit();
            if (marked) edit.remove(key);
            else edit.putBoolean(key, true);
            edit.apply();
            Haiagaru.refreshBoardListAfterReadSortChange();
            Toast.makeText(activity, marked ? "DAT落ち扱いを解除しました" : "DAT落ち扱いにしました",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private ManualDroppedThreads() {}
}
