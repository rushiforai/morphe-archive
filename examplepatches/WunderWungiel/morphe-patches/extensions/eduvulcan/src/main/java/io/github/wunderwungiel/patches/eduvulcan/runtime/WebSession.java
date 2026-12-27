package io.github.wunderwungiel.patches.eduvulcan.runtime;

import androidx.annotation.Nullable;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
import io.github.wunderwungiel.patches.eduvulcan.runtime.SessionException.Reason;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.LongSupplier;

/**
 * One account's session at the Messages site. It reuses saved cookies and, once they have expired, logs in again with
 * the saved login. Concurrent requests share one renewal. A read may be repeated, a write only when the portal refused it before processing.
 */
public final class WebSession {
    private static final int MAX_HOPS = 10;
    private static final long BUSY_WAIT_MS = 2000;
    /** The pause after a failed login, which doubles with every further failure. */
    private static final long LOGIN_PAUSE_MS = 30_000;
    private static final long MAX_LOGIN_PAUSE_MS = 900_000;

    public interface Transport {
        /** Sends exactly one request without following redirects. */
        Response send(String method, URI uri, Map<String, String> headers, byte[] body) throws IOException;
    }

    /** The saved login of this session's account only. */
    public interface Login {
        /** @return user and password, or null when none may be used */
        String[] load() throws Exception;
        void beforeAttempt() throws Exception;
        void afterAttempt(PortalLogin.Outcome outcome) throws Exception;
        void saveCookies(String json) throws Exception;
    }

    public interface Sleeper {
        void sleep(long ms) throws InterruptedException;
    }

    /** The connection was never made, so the portal cannot have seen the request. */
    public static final class NotSentException extends IOException {
        public NotSentException(IOException cause) {
            super(cause);
        }
    }

    public static final class Response {
        final int status;
        final String location;
        final String contentType;
        final List<String> cookies;
        final String body;

        public Response(int status, String location, String contentType, List<String> cookies, String body) {
            this.status = status;
            this.location = location;
            this.contentType = contentType;
            this.cookies = cookies;
            this.body = body;
        }

        boolean redirect() {
            return status >= 300 && status < 400;
        }
    }

    private static final class Page {
        final URI uri;
        final Response response;

        Page(URI uri, Response response) {
            this.uri = uri;
            this.response = response;
        }
    }

    private final PortalSite site;
    private final String mailbox;
    private final Transport transport;
    private final Login login;
    private final CookieJar jar;
    private final String userAgent;
    private final Sleeper sleeper;
    private final LongSupplier clock;
    private int generation;
    private int failedLogins;
    private long nextLogin;
    /** Anti-forgery token and application GUID of the current generation, which every write must carry. */
    private String[] verification;
    private volatile boolean closed;

    public WebSession(PortalSite site, String mailbox, Transport transport, Login login, CookieJar jar, String userAgent, Sleeper sleeper) {
        this(site, mailbox, transport, login, jar, userAgent, sleeper, () -> System.nanoTime() / 1_000_000);
    }

    /** @param clock milliseconds that only ever grow */
    public WebSession(PortalSite site, String mailbox, Transport transport, Login login, CookieJar jar, String userAgent, Sleeper sleeper,
        LongSupplier clock) {
        this.clock = clock;
        this.site = site;
        this.mailbox = mailbox;
        this.transport = transport;
        this.login = login;
        this.jar = jar;
        this.userAgent = userAgent;
        this.sleeper = sleeper;
    }

    /** Rejects all running and later requests. */
    public void close() {
        closed = true;
    }

    /** @param path address below the city's Messages site, for example api/Skrzynki */
    public JsonElement get(String path) throws Exception {
        try {
            int used = open(0);
            Response response = api(path);
            if (expired(response)) {
                open(used);
                response = api(path);
            }
            JsonElement answer = json(response);
            checkOpen();
            return answer;
        } catch (IOException ex) {
            checkOpen();
            throw new SessionException(Reason.UNAVAILABLE);
        }
    }

    /**
     * One write. It is repeated once after a renewal only when the portal answered with a redirect, 401 or 403, which
     * means that nothing was processed. A lost answer is never repeated, because the change may have been made. The
     * exception tells both cases apart.
     * @return the parsed answer, or null when it had no JSON body
     */
    @Nullable
    public JsonElement write(String method, String path, JsonElement body) throws Exception {
        boolean uncertain = false;
        try {
            int used = open(0);
            uncertain = true;
            Response response = apiWrite(method, path, body);
            if (refused(response)) {
                uncertain = false;
                open(used);
                uncertain = true;
                response = apiWrite(method, path, body);
            }
            if (response.status != 200 && response.status != 204) {
                // A timeout or a conflict can concern a request that was processed after all.
                uncertain = !refused(response) && (response.status < 400 || response.status >= 500 || response.status == 408 || response.status == 409);
                throw new SessionException(Reason.UNAVAILABLE);
            }
            checkOpen();
            return response.status == 200 && isJson(response) && !response.body.trim().isEmpty() ? JsonParser.parseString(response.body) : null;
        } catch (JsonParseException ex) {
            // The portal did answer, so the change may have been made.
            throw new SessionException(Reason.UNAVAILABLE);
        } catch (IOException ex) {
            boolean unprocessed = !uncertain || ex instanceof NotSentException;
            throw new SessionException(closed ? Reason.CLOSED : Reason.UNAVAILABLE, unprocessed);
        } catch (SessionException ex) {
            throw uncertain ? ex : new SessionException(ex.reason, true);
        }
    }

    /** @param stale the generation that was refused; a session renewed since then is used as it is */
    private synchronized int open(int stale) throws IOException, SessionException {
        try {
            return renew(stale);
        } catch (IOException | SessionException ex) {
            throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new SessionException(Reason.UNAVAILABLE);
        } catch (Exception ex) {
            // A busy Keystore or an odd page. Callers must see a failed session, not a failure of their own request.
            throw new SessionException(Reason.UNAVAILABLE);
        }
    }

    private int renew(int stale) throws Exception {
        checkOpen();
        if (generation > stale) return generation;
        // The app repeats a failed request about once a second, so a hopeless one must not reach the portal.
        if (jar.isEmpty() && login.load() == null) throw new SessionException(Reason.LOGIN_NEEDED);
        // Requests that waited for a failed login must not each send the password again.
        if (failedLogins > 0 && clock.getAsLong() < nextLogin) {
            throw new SessionException(login.load() == null ? Reason.LOGIN_NEEDED : Reason.UNAVAILABLE);
        }
        Page page = follow();
        if (site.loginPage(page.response.body)) {
            try {
                passwordLogin();
            } catch (SessionException ex) {
                // The saved cookies have just proven useless. Without them the next request fails at once.
                if (ex.reason == Reason.LOGIN_NEEDED) forget();
                throw ex;
            }
            page = follow();
        }
        String[] proof = page.response.status == 200 ? site.verification(page.uri, page.response.body) : null;
        if (proof == null) {
            forget();
            throw new SessionException(Reason.UNAVAILABLE);
        }
        List<String> keys = new ArrayList<>();
        for (JsonElement box : json(api("api/Skrzynki")).getAsJsonArray()) keys.add(box.getAsJsonObject().get("globalKey").getAsString());
        if (!MailboxBinding.matches(mailbox, keys)) {
            forget();
            throw new SessionException(Reason.IDENTITY);
        }
        checkOpen();
        login.saveCookies(jar.toJson());
        verification = proof;
        return ++generation;
    }

    private void forget() throws Exception {
        jar.clear();
        checkOpen();
        login.saveCookies(jar.toJson());
    }

    private void checkOpen() throws SessionException {
        if (closed) throw new SessionException(Reason.CLOSED);
    }

    private Page follow() throws Exception {
        URI next = site.appUri();
        String form = null;
        for (int hop = 0; hop < MAX_HOPS; hop++) {
            Response response = send(next, form, null);
            if (response.redirect()) {
                if (response.location == null) throw new SessionException(Reason.UNAVAILABLE);
                next = next.resolve(response.location);
                if (response.status != 307 && response.status != 308) form = null;
                continue;
            }
            PortalSite.SsoForm hidden = response.status == 200 ? site.ssoForm(next, response.body) : null;
            if (hidden == null) return new Page(next, response);
            next = hidden.action;
            form = hidden.body;
        }
        throw new SessionException(Reason.UNAVAILABLE);
    }

    /** One normal portal login. The password is only ever sent to the fixed HTTPS login address. */
    private void passwordLogin() throws Exception {
        String[] saved = login.load();
        if (saved == null) throw new SessionException(Reason.LOGIN_NEEDED);
        Response page = send(PortalLogin.LOGIN, null, null);
        PortalLogin.Form form = page.status == 200 ? PortalLogin.parseForm(page.body) : null;
        if (form == null) throw new SessionException(Reason.UNAVAILABLE);
        JsonObject info = json(send(PortalLogin.USER_INFO, PortalLogin.userInfoBody(saved[0], form.token), PortalLogin.LOGIN)).getAsJsonObject();
        boolean known = info.get("success") != null && info.get("success").getAsBoolean();
        JsonElement data = info.get("data");
        JsonElement show = data != null && data.isJsonObject() ? data.getAsJsonObject().get("ShowCaptcha") : null;
        boolean captcha = !known || show != null && !show.isJsonNull() && show.getAsBoolean();
        if (captcha && form.challenge == null) throw new SessionException(Reason.UNAVAILABLE);
        String solved = captcha ? PortalLogin.solve(form.challenge, form.difficulty, form.rounds) : "";
        checkOpen();
        login.beforeAttempt();
        failedLogins++;
        nextLogin = clock.getAsLong() + Math.min(MAX_LOGIN_PAUSE_MS, LOGIN_PAUSE_MS << Math.min(failedLogins - 1, 10));
        Response answer;
        try {
            answer = send(PortalLogin.LOGIN, PortalLogin.body(saved[0], saved[1], solved, form.token), null);
        } catch (IOException ex) {
            checkOpen();
            login.afterAttempt(PortalLogin.Outcome.UNAVAILABLE);
            throw ex;
        }
        checkOpen();
        URI target = answer.location == null ? null : PortalLogin.LOGIN.resolve(answer.location);
        PortalLogin.Outcome outcome = PortalLogin.classify(answer.status, target, answer.body);
        login.afterAttempt(outcome);
        if (outcome != PortalLogin.Outcome.SUCCESS) {
            throw new SessionException(outcome.needsOwner ? Reason.LOGIN_NEEDED : Reason.UNAVAILABLE);
        }
        failedLogins = 0;
    }

    private Response api(String path) throws Exception {
        URI app = site.appUri();
        Response response = send(app.resolve(path), null, app);
        if (response.status == 409) {
            sleeper.sleep(BUSY_WAIT_MS);
            response = send(app.resolve(path), null, app);
        }
        return response;
    }

    private Response apiWrite(String method, String path, JsonElement body) throws Exception {
        URI app = site.appUri();
        String[] proof;
        synchronized (this) {
            proof = verification;
        }
        if (proof == null) throw new SessionException(Reason.UNAVAILABLE);
        Map<String, String> extra = new LinkedHashMap<>();
        extra.put("X-V-RequestVerificationToken", proof[0]);
        extra.put("X-V-AppGuid", proof[1]);
        extra.put("Content-Type", "application/json; charset=UTF-8");
        return send(method, app.resolve(path), body.toString().getBytes(StandardCharsets.UTF_8), app, extra);
    }

    /** A redirect to the login, 401 or 403: the portal did not process the request. */
    private static boolean refused(Response response) {
        return response.redirect() || response.status == 401 || response.status == 403;
    }

    private Response send(URI uri, String form, URI referer) throws Exception {
        return send(form == null ? "GET" : "POST", uri, form == null ? null : form.getBytes(StandardCharsets.UTF_8), referer,
            form == null ? Collections.<String, String>emptyMap() :
                Collections.singletonMap("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8"));
    }

    private Response send(String method, URI uri, byte[] body, URI referer, Map<String, String> extra) throws Exception {
        if (!site.allowed(uri)) throw new SessionException(Reason.UNAVAILABLE);
        checkOpen();
        Map<String, String> headers = new LinkedHashMap<>();
        headers.put("User-Agent", userAgent);
        String cookies = jar.header(uri, System.currentTimeMillis());
        if (!cookies.isEmpty()) headers.put("Cookie", cookies);
        if (referer != null) {
            headers.put("X-Requested-With", "XMLHttpRequest");
            headers.put("Referer", referer.toString());
            headers.put("Accept", "application/json");
        }
        headers.putAll(extra);
        Response response = transport.send(method, uri, headers, body);
        jar.store(uri, response.cookies, System.currentTimeMillis());
        return response;
    }

    private boolean expired(Response response) {
        return refused(response) ||
            response.status == 200 && !isJson(response) && site.loginPage(response.body);
    }

    private static boolean isJson(Response response) {
        return response.contentType != null && response.contentType.toLowerCase(Locale.ROOT).startsWith("application/json");
    }

    private static JsonElement json(Response response) throws SessionException {
        if (response.status != 200 || !isJson(response) || response.body.trim().isEmpty()) throw new SessionException(Reason.UNAVAILABLE);
        try {
            return JsonParser.parseString(response.body);
        } catch (JsonParseException ex) {
            throw new SessionException(Reason.UNAVAILABLE);
        }
    }
}
