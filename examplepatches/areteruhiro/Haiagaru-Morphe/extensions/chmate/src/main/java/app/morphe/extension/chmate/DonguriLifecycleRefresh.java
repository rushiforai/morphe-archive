package app.morphe.extension.chmate;

import android.os.Looper;
import android.util.Log;
import java.lang.reflect.Method;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** Keeps the 191 Donguri refresh preflight off the lifecycle thread. */
public final class DonguriLifecycleRefresh {
    private static final ThreadPoolExecutor WORKER = new ThreadPoolExecutor(
            0, 1, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<>(1),
            task -> new Thread(task, "Haiagaru-DonguriRefresh"),
            new ThreadPoolExecutor.DiscardOldestPolicy());

    private DonguriLifecycleRefresh() {}

    public static boolean defer(Object refresh) {
        if (Looper.myLooper() != Looper.getMainLooper()) return false;
        WORKER.execute(() -> {
            try {
                Method preflight = refresh.getClass().getMethod("haiagaruRunDonguriPreflight");
                preflight.setAccessible(true);
                preflight.invoke(refresh);
            } catch (ReflectiveOperationException | RuntimeException failure) {
                Log.w("HaiagaruDonguri", "Donguri refresh preflight failed", failure);
            }
        });
        return true;
    }
}
