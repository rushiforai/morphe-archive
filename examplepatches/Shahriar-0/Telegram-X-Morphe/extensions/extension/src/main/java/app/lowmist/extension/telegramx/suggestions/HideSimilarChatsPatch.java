package app.lowmist.extension.telegramx.suggestions;

import org.drinkless.tdlib.TdApi;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;
import app.lowmist.extension.telegramx.tdlib.TdlibRequest;

/**
 * The app hides the tab with similar channels or bots if there are none. Telegram is not asked for them.
 */
public final class HideSimilarChatsPatch implements TdlibInterceptor {

    @Override
    public void onRequest(TdlibRequest request) {
        TdApi.Object empty = getEmptyResult(request.function);
        if (empty != null && Settings.HIDE_SIMILAR_CHATS.get()) request.answer(empty);
    }

    private static TdApi.Object getEmptyResult(TdApi.Function<?> function) {
        if (function instanceof TdApi.GetChatSimilarChatCount || function instanceof TdApi.GetBotSimilarBotCount) {
            return new TdApi.Count(0);
        }
        if (function instanceof TdApi.GetChatSimilarChats) return new TdApi.Chats(0, new long[0]);
        if (function instanceof TdApi.GetBotSimilarBots) return new TdApi.Users(0, new long[0]);
        return null;
    }
}
