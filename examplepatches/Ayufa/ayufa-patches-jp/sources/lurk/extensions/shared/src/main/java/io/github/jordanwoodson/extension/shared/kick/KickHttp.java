package io.github.jordanwoodson.extension.shared.kick;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.widget.Toast;

import java.io.IOException;
import java.util.regex.Pattern;

import io.github.jordanwoodson.extension.shared.Logger;
import io.github.jordanwoodson.extension.shared.Strings;
import io.github.jordanwoodson.extension.shared.settings.Settings;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Kick's own API requests, for three switches. 7TV emotes and 7TV badges read which channel a chat belongs to: 7TV
 * knows channels by their owner's Kick user ID, and Kick's chat page only knows the channel ID. Kick's own channel
 * responses give the channel's slug for its ID, which leads to the owner; they are only read, never changed. Guest chat refuses
 * the requests that post to chat (a message, a reply or a quick emote, and a celebration's action, which can post
 * one), so nothing is sent as you while the chat page reads chat as a guest. The only extension class that names
 * OkHttp, which Kick ships unrenamed; Twitch and Rumble never load it.
 */
@SuppressWarnings("unused")
public final class KickHttp implements Interceptor {
    static final String ANONYMOUS = "chat_anonymous";
    private static final long PEEK_LIMIT = 1024 * 1024;
    /** A channel by slug, and the channel info screen's lighter version of it. */
    private static final Pattern CHANNEL = Pattern.compile("/api/v[12]/channels/[^/]+(?:/info)?");
    /** What posts to a chat: messages/send/{chatroom} (messages, replies, quick emotes) and a celebration's action. */
    private static final Pattern SEND =
            Pattern.compile("/api/v2/(?:messages/send/[^/]+|chatrooms/[^/]+/celebrations/[^/]+/action)/?");
    /** What the toast says for a refused send, the same words as Rumble's Guest chat. Translated where it is shown. */
    static final String SEND_REFUSED = Strings.later("Guest chat is on: sending is disabled");
    /** A short toast stays up for about two seconds; another refusal within that adds none. */
    private static final long NOTICE_GAP_MS = 2000;
    private static volatile long noticeAt;

    private final boolean channels;
    private final boolean sends;

    private KickHttp(boolean channels, boolean sends) {
        this.channels = channels;
        this.sends = sends;
    }

    /**
     * Injection point: the end of React Native's OkHttpClientProvider.createClientBuilder(), which every client
     * Kick makes starts from. Clients built while those switches are off stay as they are; Kick builds its clients at
     * start, so a change applies after a restart, together with Guest chat's change to the chat page.
     */
    public static OkHttpClient.Builder withInterceptor(OkHttpClient.Builder builder) {
        boolean channels = KickChat.on(KickChat.SEVEN_TV) || KickChat.on(KickChat.SEVEN_TV_BADGES);
        boolean sends = KickChat.on(ANONYMOUS);
        if (channels || sends) builder.addInterceptor(new KickHttp(channels, sends));
        return builder;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        HttpUrl url = request.url();
        String host = url.host();
        boolean kick = "kick.com".equals(host) || host.endsWith(".kick.com");
        if (sends && kick && "POST".equals(request.method()) && SEND.matcher(url.encodedPath()).matches()) {
            // React Native's fetch rejects as on a network error, and Kick's send mutation runs its onError, which
            // shows Kick's own "We encountered an issue sending your message" (issue 110). The toast says why.
            Logger.blocked("chat message, Guest chat is on");
            sayWhy();
            throw new IOException("Lurk: sending is off while Guest chat is on");
        }
        Response response = chain.proceed(request);
        if (channels && response.isSuccessful() && kick && CHANNEL.matcher(url.encodedPath()).matches()) {
            try {
                KickChat.onChannel(response.peekBody(PEEK_LIMIT).string());
            } catch (IOException | RuntimeException e) {
                Logger.d("7tv: channel response: " + e);
            }
        }
        return response;
    }

    /** Posts the toast to the main thread (the interceptor runs on OkHttp's). The refusal never depends on it. */
    private static void sayWhy() {
        try {
            long now = SystemClock.elapsedRealtime();
            if (noticeAt != 0 && now - noticeAt < NOTICE_GAP_MS) return;
            Context context = Settings.appContext();
            Looper main = Looper.getMainLooper();
            if (context == null || main == null) return;
            noticeAt = now;
            new Handler(main).post(() -> {
                try {
                    Toast.makeText(context, Strings.t(SEND_REFUSED), Toast.LENGTH_SHORT).show();
                } catch (RuntimeException e) {
                    Logger.d("anonymous chat: toast: " + e);
                }
            });
        } catch (RuntimeException e) {
            Logger.d("anonymous chat: toast: " + e);
        }
    }
}
