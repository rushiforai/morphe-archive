package app.yydarlinker.aicaptions.host;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.FutureTask;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/** Only auxiliary work enters these two lanes. Cancelled queued tasks release capacity immediately. */
final class CaptionAuxiliaryWork {
    private static final ThreadPoolExecutor IO = new ThreadPoolExecutor(2, 2, 0,
            TimeUnit.MILLISECONDS, new ArrayBlockingQueue<>(2), job -> {
                Thread thread = new Thread(job, "caption-auxiliary-io");
                thread.setDaemon(true);
                return thread;
            });

    private CaptionAuxiliaryWork() {}

    static FutureTask<Void> submit(Runnable job) {
        var task = new FutureTask<Void>(job, null);
        try {
            IO.execute(task);
            return task;
        } catch (RejectedExecutionException full) {
            return null;
        }
    }

    static void cancel(FutureTask<Void> task) {
        if (task == null) return;
        task.cancel(true);
        IO.remove(task);
    }
}
