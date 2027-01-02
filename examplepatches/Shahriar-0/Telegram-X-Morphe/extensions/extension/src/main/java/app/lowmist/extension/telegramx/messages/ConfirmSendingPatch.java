package app.lowmist.extension.telegramx.messages;

import android.app.Activity;
import android.app.AlertDialog;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.HeldRequest;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;
import app.lowmist.extension.telegramx.tdlib.TdlibRequest;
import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.ResourceUtils;
import app.morphe.extension.shared.Utils;

/**
 * Asks before the things that are sent with a single tap. The message is only held, so nothing of the app has to know.
 */
public final class ConfirmSendingPatch implements TdlibInterceptor {

    /**
     * The app shows no message for an error with this code.
     */
    private static final int SILENT_ERROR = 406;

    private static final int MAXIMUM_SEARCHES = 20;

    /**
     * GIFs of the search are results of a bot, and are sent with only the ids. Has the ids of the results that are
     * GIFs or stickers, for each of the last searches.
     */
    private static final Map<Long, Set<String>> searches = Collections.synchronizedMap(
            new LinkedHashMap<Long, Set<String>>() {
                @Override
                protected boolean removeEldestEntry(Map.Entry<Long, Set<String>> eldest) {
                    return size() > MAXIMUM_SEARCHES;
                }
            });

    @Override
    public void onResult(int clientId, TdApi.Function<?> request, TdApi.Object result) {
        if (!(result instanceof TdApi.InlineQueryResults found)) return;

        Set<String> ids = new HashSet<>();
        for (TdApi.InlineQueryResult item : found.results) {
            if (item instanceof TdApi.InlineQueryResultAnimation animation) {
                ids.add(animation.id);
            } else if (item instanceof TdApi.InlineQueryResultSticker sticker) {
                ids.add(sticker.id);
            }
        }
        if (!ids.isEmpty()) searches.put(found.inlineQueryId, ids);
    }

    @Override
    public void onRequest(TdlibRequest request) {
        String question = getQuestion(request.function);
        if (question != null) request.hold(held -> Utils.runOnMainThread(() -> ask(held, question)));
    }

    /**
     * @return The name of the text to ask with, or null to send the message right away.
     */
    @Nullable
    static String getQuestion(TdApi.Function<?> function) {
        if (function instanceof TdApi.SendInlineQueryResultMessage inline) {
            Set<String> ids = searches.get(inline.queryId);
            return ids != null && ids.contains(inline.resultId) && Settings.CONFIRM_STICKERS.get()
                    ? "lowmist_confirm_this"
                    : null;
        }
        if (!(function instanceof TdApi.SendMessage message)) return null;

        TdApi.InputMessageContent content = message.inputMessageContent;
        if (content instanceof TdApi.InputMessageSticker) {
            return Settings.CONFIRM_STICKERS.get() ? "lowmist_confirm_sticker" : null;
        }
        if (content instanceof TdApi.InputMessageAnimation) {
            return Settings.CONFIRM_STICKERS.get() ? "lowmist_confirm_gif" : null;
        }
        if (content instanceof TdApi.InputMessageVoiceNote) {
            return Settings.CONFIRM_RECORDINGS.get() ? "lowmist_confirm_voice" : null;
        }
        if (content instanceof TdApi.InputMessageVideoNote) {
            return Settings.CONFIRM_RECORDINGS.get() ? "lowmist_confirm_video" : null;
        }
        return null;
    }

    private static void ask(HeldRequest held, String question) {
        try {
            Activity activity = Utils.getActivity();
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                // Nobody can be asked, and losing a message is worse.
                held.send();
                return;
            }

            new AlertDialog.Builder(activity)
                    .setMessage(ResourceUtils.getString(question))
                    .setPositiveButton(ResourceUtils.getString("lowmist_confirm_send"), (dialog, button) -> held.send())
                    .setNegativeButton(android.R.string.cancel, (dialog, button) -> cancel(held))
                    .setOnCancelListener(dialog -> cancel(held))
                    .show();
        } catch (Exception ex) {
            Logger.printException(() -> "ask failure", ex);
            held.send();
        }
    }

    private static void cancel(HeldRequest held) {
        held.answer(new TdApi.Error(SILENT_ERROR, "Not sent"));
    }
}
