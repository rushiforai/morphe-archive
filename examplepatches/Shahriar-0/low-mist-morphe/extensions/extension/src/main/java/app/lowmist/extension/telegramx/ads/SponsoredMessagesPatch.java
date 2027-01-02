package app.lowmist.extension.telegramx.ads;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.List;

import app.lowmist.extension.telegramx.settings.Settings;
import app.lowmist.extension.telegramx.tdlib.TdlibInterceptor;
import app.lowmist.extension.telegramx.tdlib.TdlibRequest;

public final class SponsoredMessagesPatch implements TdlibInterceptor {

    @Override
    public void onRequest(TdlibRequest request) {
        if (!Settings.HIDE_SPONSORED_MESSAGES.get()) return;

        TdApi.Object answer = getEmptyAnswer(request.function);
        if (answer != null) request.answer(answer);
    }

    /**
     * Having no sponsored messages is normal, so the app knows what to do with it. An error could be shown to the user.
     */
    @Nullable
    static TdApi.Object getEmptyAnswer(TdApi.Function<?> function) {
        if (function instanceof TdApi.GetChatSponsoredMessages) {
            return new TdApi.SponsoredMessages(new TdApi.SponsoredMessage[0], 0);
        }
        if (function instanceof TdApi.GetSearchSponsoredChats) {
            return new TdApi.SponsoredChats(new TdApi.SponsoredChat[0]);
        }
        if (function instanceof TdApi.GetVideoMessageAdvertisements) {
            return new TdApi.VideoMessageAdvertisements(new TdApi.VideoMessageAdvertisement[0], 0, 0);
        }
        return null;
    }

    /**
     * Hides the channel that the owner of a proxy can add to the top of the chat list.
     */
    @Override
    public boolean onUpdate(int clientId, TdApi.Object update) {
        if (!Settings.HIDE_PROXY_SPONSOR.get()) return true;

        if (update instanceof TdApi.UpdateChatPosition changed) {
            if (isSponsored(changed.position)) changed.position.order = 0; // Not in the chat list.
        } else if (update instanceof TdApi.UpdateNewChat newChat) {
            newChat.chat.positions = removeSponsored(newChat.chat.positions);
        } else if (update instanceof TdApi.UpdateChatLastMessage changed) {
            changed.positions = removeSponsored(changed.positions);
        } else if (update instanceof TdApi.UpdateChatDraftMessage changed) {
            changed.positions = removeSponsored(changed.positions);
        }
        return true;
    }

    private static boolean isSponsored(@Nullable TdApi.ChatPosition position) {
        // A channel the user has joined has no source, even if it is the channel of the proxy.
        return position != null && (position.source instanceof TdApi.ChatSourceMtprotoProxy
                || position.source instanceof TdApi.ChatSourcePublicServiceAnnouncement);
    }

    @Nullable
    private static TdApi.ChatPosition[] removeSponsored(@Nullable TdApi.ChatPosition[] positions) {
        // Called for every new message, and there is almost never one.
        if (!hasSponsored(positions)) return positions;

        List<TdApi.ChatPosition> remaining = new ArrayList<>(positions.length);
        for (TdApi.ChatPosition position : positions) {
            if (!isSponsored(position)) remaining.add(position);
        }
        return remaining.toArray(new TdApi.ChatPosition[0]);
    }

    private static boolean hasSponsored(@Nullable TdApi.ChatPosition[] positions) {
        if (positions == null) return false;
        for (TdApi.ChatPosition position : positions) {
            if (isSponsored(position)) return true;
        }
        return false;
    }
}
