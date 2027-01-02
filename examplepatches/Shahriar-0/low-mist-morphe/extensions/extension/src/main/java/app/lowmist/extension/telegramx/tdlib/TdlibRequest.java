package app.lowmist.extension.telegramx.tdlib;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

/**
 * A request that the app is about to send.
 */
public final class TdlibRequest {

    public interface Decision {
        /**
         * Called on the thread that sends the request, which can be the main thread, so never wait here.
         */
        void decide(HeldRequest held);
    }

    /**
     * TDLib has one client for each account.
     */
    public final int clientId;
    public final TdApi.Function<?> function;

    final long eventId;

    @Nullable
    private TdApi.Object answer;
    @Nullable
    private Decision decision;

    TdlibRequest(int clientId, long eventId, TdApi.Function<?> function) {
        this.clientId = clientId;
        this.eventId = eventId;
        this.function = function;
    }

    /**
     * Gives this to the app as the result of the request. Nothing is sent to Telegram.
     */
    public void answer(TdApi.Object result) {
        answer = result;
    }

    @Nullable
    public TdApi.Object getAnswer() {
        return answer;
    }

    /**
     * Does not send the request yet, for example to ask the user first. Requests that the app sends after this one are
     * not held.
     *
     * @param decision Gets the request, and must send or answer it at some time.
     */
    public void hold(Decision decision) {
        this.decision = decision;
    }

    @Nullable
    Decision takeDecision() {
        Decision taken = decision;
        decision = null;
        return taken;
    }
}
