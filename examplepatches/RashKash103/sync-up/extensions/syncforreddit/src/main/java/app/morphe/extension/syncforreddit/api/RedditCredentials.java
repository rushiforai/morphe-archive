package app.morphe.extension.syncforreddit.api;

import androidx.annotation.Nullable;

import app.morphe.extension.shared.Logger;

/**
 * What Reddit insists on, borrowed off the app itself.
 *
 * <p>Anything of ours that reaches Reddit outside an okhttp chain has to carry what the app
 * carries, and there is nowhere to get it but the app. This holds it so that more than one patch
 * can use it without each going and finding it again.
 *
 * <p><b>There are two of these and they are not interchangeable.</b> Where the app writes its
 * headers down it writes <code>bearer &lt;the account's access token&gt;</code>, which says who is
 * asking. What goes past on the wire, on the other hand, is <code>Basic &lt;the client
 * id&gt;</code> — from the call that trades credentials for a token — and that is the only
 * <code>Authorization</code> an interceptor is ever handed. Reddit answers a <em>read</em> with
 * it, so anything only reading works and nothing looks wrong; a <em>write</em> as the account is
 * refused, because it names the app and not the reader.
 *
 * <p>So the token is preferred wherever there is one, and the scraped header is kept only as what
 * to fall back on. A patch that wants to write as the reader should depend on
 * {@code redditCredentialsPatch} rather than hope an interceptor has seen something useful.
 */
public final class RedditCredentials {
    @Nullable
    private static volatile String token;

    @Nullable
    private static volatile String scraped;

    @Nullable
    private static volatile String userAgent;

    private RedditCredentials() {}

    /** Called where the app writes its own headers, with the account's access token. */
    public static void noticeToken(@Nullable String accessToken) {
        if (accessToken == null || accessToken.isEmpty() || accessToken.equals(token)) {
            return;
        }
        token = accessToken;
        Logger.printDebug(() -> "credentials: noted the account's own token");
    }

    /** Called for every request that goes past, however the header happens to be spelled. */
    public static void notice(@Nullable String header, @Nullable String agent) {
        if (header != null && !header.isEmpty() && !header.equals(scraped)) {
            scraped = header;
            Logger.printDebug(() -> "credentials: noted what the app asks with");
        }
        if (agent != null && !agent.isEmpty()) {
            userAgent = agent;
        }
    }

    /**
     * @return What to send as Authorization, or null where the app has shown us nothing yet.
     *         Good enough to read Reddit with; see the class note before writing with it.
     */
    @Nullable
    public static String authorization() {
        String own = token;
        return own != null ? "bearer " + own : scraped;
    }

    /**
     * @return What to send as Authorization where the request acts <em>as the reader</em> —
     *         posting, reporting, uploading — or null where the account's own token has not been
     *         seen. There is deliberately no falling back here: the scraped header would be
     *         accepted by Reddit and then refuse the write, which reads as a bug somewhere else.
     */
    @Nullable
    public static String asTheReader() {
        String own = token;
        return own != null ? "bearer " + own : null;
    }

    @Nullable
    public static String userAgent() {
        return userAgent;
    }
}
