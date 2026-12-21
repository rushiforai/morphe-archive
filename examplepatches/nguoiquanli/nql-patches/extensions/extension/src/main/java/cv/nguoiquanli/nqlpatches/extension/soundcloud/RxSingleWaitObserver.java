package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Патчер добавляет интерфейс Lio/reactivex/rxjava3/core/SingleObserver; и методы-делегаты.
 */
public final class RxSingleWaitObserver {
    private final CountDownLatch latch = new CountDownLatch(1);
    private volatile Object value;
    private volatile Throwable error;

    public void handleSubscribe(Object d) {}

    public void handleSuccess(Object v) {
        this.value = v;
        latch.countDown();
    }

    public void handleError(Throwable t) {
        this.error = t;
        latch.countDown();
    }

    public Object await(long timeoutMs) {
        try {
            if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) {
                return null;
            }
            return error == null ? value : null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }
}