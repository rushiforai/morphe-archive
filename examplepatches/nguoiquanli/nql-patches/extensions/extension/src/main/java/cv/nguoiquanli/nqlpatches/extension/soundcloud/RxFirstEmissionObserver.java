package cv.nguoiquanli.nqlpatches.extension.soundcloud;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Патчер добавляет интерфейс Lio/reactivex/rxjava3/core/Observer; и методы-делегаты.
 * Забирает только первую эмиссию и сразу отписывается (нужно для LiveEntities-потоков).
 */
public final class RxFirstEmissionObserver {
    private final CountDownLatch latch = new CountDownLatch(1);
    private volatile Object value;
    private volatile Throwable error;
    private volatile Object disposable;
    private volatile boolean done;

    public void handleSubscribe(Object d) {
        this.disposable = d;
        if (done) {
            TrackDownloadBridge.dispose(d);
        }
    }

    public void handleNext(Object v) {
        if (!done) {
            done = true;
            value = v;
            TrackDownloadBridge.dispose(disposable);
            latch.countDown();
        }
    }

    public void handleError(Throwable t) {
        if (!done) {
            done = true;
            error = t;
            latch.countDown();
        }
    }

    public void handleComplete() {
        if (!done) {
            done = true;
            latch.countDown();
        }
    }

    public Object awaitFirst(long timeoutMs) throws Throwable {
        if (!latch.await(timeoutMs, TimeUnit.MILLISECONDS)) {
            done = true;
            TrackDownloadBridge.dispose(disposable);
            return null;
        }
        if (error != null) {
            throw error;
        }
        return value;
    }
}