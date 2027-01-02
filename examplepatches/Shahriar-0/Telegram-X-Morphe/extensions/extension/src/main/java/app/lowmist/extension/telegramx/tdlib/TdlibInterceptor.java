package app.lowmist.extension.telegramx.tdlib;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

/**
 * Reads and changes what Telegram X and TDLib send each other.
 * <p>
 * A patch registers its interceptor with addTdlibInterceptor() of TdlibHookPatch.kt, so an interceptor only runs if
 * its patch is applied. An exception is logged and otherwise ignored, and never reaches the app.
 */
public interface TdlibInterceptor {

    /**
     * Called before a request is sent, on the thread that sends it. This can be the main thread, so never wait here.
     * Change the fields of the request to send something else, or use {@link TdlibRequest#answer} to not send it.
     */
    default void onRequest(TdlibRequest request) {
    }

    /**
     * Called for each update, before the app sees it. Always called on the TDLib thread and in the order of TDLib.
     *
     * @return If the app should get the update.
     */
    default boolean onUpdate(int clientId, TdApi.Object update) {
        return true;
    }

    /**
     * Called for the result of each request of the app. Always called on the TDLib thread.
     *
     * @param request The request that was sent.
     * @param result  Can be {@link TdApi.Error}.
     */
    default void onResult(int clientId, TdApi.Function<?> request, TdApi.Object result) {
    }

    /**
     * Called after {@link #onResult}. Lets an interceptor that removes things from a result look further, instead of
     * giving the app an empty result. The app takes that as the end of a list, and never asks for more.
     *
     * @return The request to send instead, of which the app gets the result. Or null to use this result.
     */
    @Nullable
    default TdApi.Function<?> getNextRequest(int clientId, TdApi.Function<?> request, TdApi.Object result) {
        return null;
    }
}
