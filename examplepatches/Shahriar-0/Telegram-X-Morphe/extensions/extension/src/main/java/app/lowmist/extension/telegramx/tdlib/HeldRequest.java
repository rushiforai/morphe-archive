package app.lowmist.extension.telegramx.tdlib;

import org.drinkless.tdlib.TdApi;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * A request that waits for a decision. See {@link TdlibRequest#hold}.
 * <p>
 * Can be used on any thread. Only the first call of {@link #send} or {@link #answer} does something, and the app waits
 * until then.
 */
public final class HeldRequest {
    private final TdlibRequest request;
    private final int nextInterceptor;
    private final AtomicBoolean isDecided = new AtomicBoolean();

    HeldRequest(TdlibRequest request, int nextInterceptor) {
        this.request = request;
        this.nextInterceptor = nextInterceptor;
    }

    /**
     * Goes on as if the request was never held.
     */
    public void send() {
        if (isDecided.compareAndSet(false, true)) TdlibHook.process(request, nextInterceptor);
    }

    /**
     * Gives this to the app as the result of the request. Nothing is sent to Telegram.
     */
    public void answer(TdApi.Object result) {
        if (isDecided.compareAndSet(false, true)) TdlibHook.answer(request, result);
    }
}
