package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Патчер добавляет интерфейс Lio/reactivex/rxjava3/core/CompletableObserver; и методы-делегаты.
 */
public final class RxCompletableWaitObserver {
    private final CountDownLatch latch = new CountDownLatch(1);
    private volatile Throwable error;

    public void handleSubscribe(Object d) {}

    public void handleComplete() {
        latch.countDown();
    }

    public void handleError(Throwable t) {
        error = t;
        latch.countDown();
    }

    public boolean await(long timeoutMs) {
        try {
            if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) {
                return false;
            }
            return error == null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}