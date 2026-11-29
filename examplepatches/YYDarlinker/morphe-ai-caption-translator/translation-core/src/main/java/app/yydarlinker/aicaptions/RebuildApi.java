package app.yydarlinker.aicaptions;

import org.json.*;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InterruptedIOException;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.NoRouteToHostException;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/** Translates a block within one absolute deadline and at most three physical POSTs. */
public final class RebuildApi {
    static final class Failure extends Exception {
        final String code;
        final boolean configuration;
        final long delay;

        Failure(String c, boolean stop, long d) {
            super(c);
            code = c;
            configuration = stop;
            delay = d;
        }
    }

    static final class TransportFailure extends IOException {
        final String reason, phase;
        final long elapsedMs, remainingMs;

        /**
         * True when the connection was closed by our own stop/retire rather than by the network.
         */
        final boolean cancelled;

        final RebuildRequestObserver.FailureCategory category;

        TransportFailure(
                Exception cause,
                String phase,
                long start,
                long deadline,
                NetworkDeadline guard,
                boolean intentional) {
            super(cause.getClass().getSimpleName(), cause);
            this.phase = phase;
            cancelled = intentional;
            category = transportCategory(cause, phase, guard, intentional);
            reason = intentional ? "cancelled" : transportReason(cause, phase, guard);
            elapsedMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
            long remaining =
                    guard != null
                            ? guard.remainingMs()
                            : Math.max(
                                    0, TimeUnit.NANOSECONDS.toMillis(deadline - System.nanoTime()));
            remainingMs = remaining;
        }
    }

    /**
     * Classifies a transport failure from the facts we actually have. The deadline's own timer flag
     * is consulted first, so a timer-fired disconnect is reported as an expiry instead of a socket
     * error; remaining time is never used to guess which side failed first.
     */
    static RebuildRequestObserver.FailureCategory transportCategory(
            Exception cause, String phase, NetworkDeadline guard, boolean cancelled) {
        if (cancelled) return RebuildRequestObserver.FailureCategory.CANCELLED;
        if (guard != null && guard.timerFired())
            return RebuildRequestObserver.FailureCategory.DEADLINE_EXPIRED;
        if (cause instanceof SocketTimeoutException)
            return "connect".equals(phase)
                    ? RebuildRequestObserver.FailureCategory.CONNECT_TIMEOUT
                    : RebuildRequestObserver.FailureCategory.READ_TIMEOUT;
        return RebuildRequestObserver.FailureCategory.NETWORK_IO;
    }

    static String transportReason(Exception error, String phase, NetworkDeadline guard) {
        if (error instanceof TransportFailure) return ((TransportFailure) error).reason;
        if (guard != null && guard.timerFired()) return "deadline_expired";
        if (error instanceof InterruptedIOException)
            return "connect".equals(phase)
                    ? "connection_establishment_timeout"
                    : "read_interrupted";
        if (error instanceof ConnectException
                || error instanceof UnknownHostException
                || error instanceof NoRouteToHostException)
            return "connection_establishment_failed";
        if (error instanceof SocketException) return "connection_socket_exception";
        return "connect".equals(phase) ? "connection_establishment_failed" : "read_interrupted";
    }

    private static final EndpointCapabilities.Cache CAPABILITIES = new EndpointCapabilities.Cache();
    private static final int MAX_POSTS = 3;

    static void reset() {
        CAPABILITIES.reset();
    }

    static String prompt(TranslationSettings cfg, String lang) {
        return RebuildProtocol.PROMPT
                + RebuildProtocol.FIDELITY_PROMPT
                + RebuildApi.SENTENCE
                + " Target language: "
                + lang
                + ". User translation preferences: "
                + cfg.prompt;
    }

    static final String NEUTRAL_PROMPT = RebuildProtocol.PROMPT;
    static final String ENGLISH_DEPENDENCY_PROMPT =
            " The source is explicitly English. Keep modifier+noun, number+unit, verb+object and"
                + " dependent phrases together; use context to understand a continuation without"
                + " importing its words. Articles, auxiliaries and conjunctions are lexical hints,"
                + " not proven sentence boundaries.";

    static String prompt(TranslationSettings cfg, String lang, CaptionLanguageContext context) {
        return prompt(cfg, lang, context, null);
    }

    /**
     * The same quality instructions for automatic and authored sources. An authored block only
     * appends its fixed display-cue contract; it does not replace the sentence/quality guidance.
     */
    static String prompt(
            TranslationSettings cfg,
            String lang,
            CaptionLanguageContext context,
            RebuildPlanner.Block block) {
        String base;
        if (context.canApplyEnglishToChinese) base = prompt(cfg, lang);
        else
            base =
                    NEUTRAL_PROMPT
                            + (context.englishSource ? ENGLISH_DEPENDENCY_PROMPT : "")
                            + RebuildApi.SENTENCE
                            + " Source language: "
                            + context.sourceCode
                            + ". Target language: "
                            + context.targetCode
                            + ". User translation preferences: "
                            + context.preference(cfg);
        return block != null && block.authored
                ? base + RebuildApi.displayCueRule(block)
                : base;
    }

    static RebuildProtocol.Plan translate(
            RebuildSource s,
            RebuildPlanner.Block b,
            TranslationSettings cfg,
            String lang,
            CaptionApiClient.RequestControl control,
            boolean priority,
            String repair,
            CaptionLanguageContext context)
            throws Exception {
        return translate(s, b, cfg, lang, control, priority, repair, context, false).plan;
    }

    private record Accepted(RebuildProtocol.Plan plan, EndpointCapabilities capabilities) {}

    private static Accepted translate(
            RebuildSource s, RebuildPlanner.Block b, TranslationSettings cfg, String lang,
            CaptionApiClient.RequestControl control, boolean priority, String repair,
            CaptionLanguageContext context, boolean test) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(priority ? 10 : 16);
        JSONObject payload = RebuildProtocol.payload(s, b, lang, repair, context);
        CaptionPresentationBudget layout = TranslationOutput.budget();
        if (layout != null && context.canApplyEnglishToChinese)
            payload.put(
                    "display_hint",
                    new JSONObject()
                            .put("max_lines", 2)
                            .put("approx_cjk_columns_per_line", layout.preferredColumns())
                            .put("minimum_size_columns_per_line", layout.approximateColumns())
                            .put(
                                    "note",
                                    "budget at preferred user font; split only at coherent source"
                                        + " clauses, never summarize; minimum_size_columns is"
                                        + " emergency capacity, not the target; source IDs"
                                        + " determine timing"));
        if (layout != null && !context.canApplyEnglishToChinese)
            payload.put(
                    "display_hint",
                    new JSONObject()
                            .put("max_lines", 2)
                            .put("available_width_px", layout.width)
                            .put("profile_id", context.profile.id)
                            .put("direction", context.profile.direction)
                            .put("presentation_policy", "legacy_n26")
                            .put(
                                    "note",
                                    "Measured width only; reference counters do not control"
                                        + " pagination in this policy."));
        String prompt = prompt(cfg, lang, context, b);

        String identity = RebuildCache.hash(ProviderEndpoint.chat(cfg.baseUrl) + "\n" + cfg.model + "\n" + cfg.apiKey);
        ProviderRequestPolicy policy = new ProviderRequestPolicy(cfg);
        RebuildRequestObserver.Sink observer = RebuildRequestObserver.observer();
        observer.begin(cfg);

        EndpointCapabilities.Cache.Ticket ticket = null;
        Accepted accepted = null;
        int attempt = 0;
        try {
            ticket = CAPABILITIES.acquire(identity, control, deadline, test);
            if (!test && ticket.base() != null && ticket.base().blocked() != null)
                throw new Failure(ticket.base().blocked(), true, 0);
            boolean probing = test || ticket.base() == null;
            EndpointCapabilities current = probing ? policy.initial() : ticket.base().capabilities();
            boolean plainFallback = false;
            boolean budgetRescue = false;
            int regularLimit = Math.min(3072, Math.max(1000, s.text(b.from, b.to).length() * 2 + 600));
            while (attempt < MAX_POSTS) {
                current = current.beforePost();
                var thinking = current.thinkingPolicy();
                boolean streaming = !plainFallback && RebuildStream.wanted(cfg, current);
                JSONObject request = policy.request(cfg, prompt, payload,
                        current.elevatedBudget() ? 4096 : regularLimit, current, streaming);
                RebuildStream.Reader reader = streaming
                        ? new RebuildStream.Reader(RebuildStream.provisional(control, s, b, context))
                        : null;
                String body = request.toString();
                TranslationSourceAccess.checkActive(control);
                TranslationSourceAccess.remaining(deadline);
                if (control != null && !control.tryBeginAttempt()) throw new InterruptedException("cancelled");
                TranslationSourceAccess.remaining(deadline);
                observer.attempt();
                attempt++;
                trace(control, "REBUILD_HTTP_BEGIN", "attempt=" + attempt);

                Response response = send(cfg, body, control, deadline, reader);
                trace(control, "REBUILD_POLICY_REQUEST",
                        context.diagnosticFields() + ";prompt_hash=" + RebuildCache.hash(prompt));
                trace(control, "REBUILD_HTTP_RESPONSE", "attempt=" + attempt + ";status=" + response.status);
                boolean canRetry = accepted == null && attempt < MAX_POSTS;
                if (response.status == 400 || response.status == 422) {
                    var decision = new ProviderRequestError(response.body)
                            .negotiate(request, policy, current, probing && attempt == 1);
                    if ("content_filter".equals(decision.reason()))
                        throw new Failure(decision.reason(), false, 0);
                    if (canRetry && decision.retry()) {
                        current = decision.next();
                        observer.failure(RebuildRequestObserver.FailureCategory.HTTP_CONFIG, "http_" + response.status);
                        continue;
                    }
                    boolean configuration = !"quota_rejected".equals(decision.reason());
                    throw new Failure("configuration_" + decision.reason(), configuration, response.retryAfter);
                }
                if (response.status < 200 || response.status >= 300) {
                    if (new ProviderRequestError(response.body).inspected())
                        throw new Failure("content_filter", false, 0);
                    throw new Failure("http_" + response.status,
                            response.status == 401 || response.status == 403 || response.status == 404,
                            response.retryAfter);
                }

                if (reader != null && !reader.error().isEmpty()) {
                    if (reader.inspected()) throw new Failure("content_filter", false, 0);
                    String reason = "stream_" + reader.error();
                    if (!canRetry) throw new Failure(reason, false, 0);
                    observer.failure(RebuildRequestObserver.failureCategory(reason), reason);
                    plainFallback = true;
                    continue;
                }

                boolean sse = reader != null && reader.streamed();
                JSONObject root = sse ? reader.response() : new JSONObject(response.body);
                observer.response(attempt, root);
                JSONObject choice = root.getJSONArray("choices").getJSONObject(0);
                String finish = choice.optString("finish_reason");
                ProviderReply reply;
                if (sse) {
                    reply = reader.reply();
                } else {
                    reply = new ProviderReply();
                    reply.accept(choice.getJSONObject("message"));
                    reply.usage(root.optJSONObject("usage"));
                }
                boolean truncated = "length".equals(finish);
                if ("content_filter".equals(finish)) throw new Failure("content_filter", false, 0);
                boolean elevated = current.elevatedBudget();
                var nextThinking = reply.reasoning() ? policy.afterObservation(thinking) : thinking;
                current = current.observed(nextThinking, reply.reasoning(), truncated);
                if (truncated) {
                    if (canRetry && reply.reasoning() && !budgetRescue
                            && (!elevated || nextThinking.next() != null)) {
                        budgetRescue = true;
                        continue;
                    }
                    throw new RebuildProtocol.Invalid("output_truncated");
                }
                if (reply.unclosed()) throw new RebuildProtocol.Invalid("unclosed_thinking_block");
                RebuildProtocol.Plan plan = RebuildProtocol.parseBestEffort(reply.content(), s, b, context);
                if (test && plan.events.isEmpty()) throw new RebuildProtocol.Invalid("empty_translation");
                if (plan.reboundEvents > 0)
                    trace(control, "REBUILD_SOURCE_REBOUND",
                            "block=" + b.index + ";events_rebound=" + plan.reboundEvents
                                    + ";rule=exact_owned_source_v1");
                accepted = new Accepted(RebuildReview.withLayoutReview(plan, layout, context), current);
                if (!test || !canRetry || nextThinking.next() == null) break;
            }
        } catch (Exception error) {
            if (!(error instanceof RebuildProtocol.Invalid)) reportFailure(error, control, observer, attempt);
            if (accepted == null) {
                if (ticket != null) {
                    if (error instanceof Failure failure && failure.configuration && attempt > 0)
                        CAPABILITIES.block(ticket, failure.code);
                    else if (test) CAPABILITIES.invalidate(ticket);
                }
                throw error;
            }
        } finally {
            if (ticket != null) {
                // Empty salvage plans go to playback for repair, without validating the strategy.
                if (accepted != null && !accepted.plan.events.isEmpty())
                    CAPABILITIES.commit(ticket, accepted.capabilities, test);
                CAPABILITIES.release(ticket);
            }
        }
        return accepted;
    }

    private static void reportFailure(Exception error, CaptionApiClient.RequestControl control,
                                      RebuildRequestObserver.Sink observer, int attempt) {
        TransportFailure transport =
                error instanceof TransportFailure ? (TransportFailure) error : null;
        Failure failure = error instanceof Failure ? (Failure) error : null;
        String kind = error.getClass().getSimpleName();
        String reason =
                failure != null
                        ? failure.code
                        : transport != null ? transport.reason
                        : "deadline_expired".equals(error.getMessage()) ? "deadline_expired" : kind;
        RebuildRequestObserver.FailureCategory category =
                transport != null
                        ? transport.category
                        : failure != null
                                ? RebuildRequestObserver.FailureCategory.HTTP_CONFIG
                                : RebuildRequestObserver.failureCategory(reason);
        trace(
                control,
                "REBUILD_HTTP_FAILURE",
                "attempt="
                        + attempt
                        + ";reason="
                        + reason
                        + ";category="
                        + category.name()
                        + (transport != null
                                ? ";phase="
                                        + transport.phase
                                        + ";elapsed_ms="
                                        + transport.elapsedMs
                                        + ";remaining_deadline_ms="
                                        + transport.remainingMs
                                : ""));
        observer.failure(category, reason);
    }

    private static void trace(
            CaptionApiClient.RequestControl control, String stage, String detail) {
        if (control instanceof RebuildController.Job)
            ((RebuildController.Job) control).trace(stage, detail);
    }

    private record Response(int status, String body, long retryAfter) {}

    private static Response send(
            TranslationSettings cfg,
            String body,
            CaptionApiClient.RequestControl control,
            long deadline,
            RebuildStream.Reader reader)
            throws Exception {
        long started = System.nanoTime();
        String phase = "connect";
        HttpURLConnection c =
                (HttpURLConnection) new URL(ProviderEndpoint.chat(cfg.baseUrl)).openConnection();
        // Declared outside the resource clause so the catch block can read the deadline's own timer
        // fact.
        NetworkDeadline guard = new NetworkDeadline(c, deadline);
        try (NetworkDeadline armed = guard) {
            if (control != null) control.onConnection(c);
            TranslationSourceAccess.checkActive(control);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setUseCaches(false);
            c.setInstanceFollowRedirects(false);
            c.setConnectTimeout(Math.min(4000, TranslationSourceAccess.remaining(deadline)));
            c.setReadTimeout(TranslationSourceAccess.remaining(deadline));
            ProviderEndpoint.authenticate(c, cfg.baseUrl, cfg.apiKey);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            c.setRequestProperty("Accept", "application/json");
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            c.setFixedLengthStreamingMode(bytes.length);
            try (OutputStream out = c.getOutputStream()) {
                out.write(bytes);
            }
            phase = "read";
            if (control != null) control.onRequestBodySent();
            TranslationSourceAccess.checkActive(control);
            c.setReadTimeout(TranslationSourceAccess.remaining(deadline));
            int code = c.getResponseCode();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            InputStream stream = code >= 400 ? c.getErrorStream() : c.getInputStream();
            if (stream != null)
                try (InputStream in = stream) {
                    byte[] buf = new byte[4096];
                    while (true) {
                        TranslationSourceAccess.checkActive(control);
                        c.setReadTimeout(TranslationSourceAccess.remaining(deadline));
                        int n = in.read(buf);
                        if (n < 0) break;
                        if (out.size() + n > 2 * 1024 * 1024)
                            throw new IOException("response_too_large");
                        out.write(buf, 0, n);
                        if (reader != null && code < 400) reader.feed(buf, 0, n);
                    }
                }
            // HTTP dates use wall time; the controller converts this delay to elapsed time.
            long retry =
                    RetryAfter.delayMs(c.getHeaderField("Retry-After"), System.currentTimeMillis());
            return new Response(code, new String(out.toByteArray(), StandardCharsets.UTF_8), retry);
        } catch (IOException failure) {
            // Do not reinterpret transport failures as semantic or structural repair errors. A
            // connection
            // this controller itself stopped or retired is an intentional cancellation, not a wire
            // fault;
            // a real deadline expiry is reported from the deadline's own timer fact.
            boolean intentional = false;
            try {
                TranslationSourceAccess.checkActive(control);
            } catch (Exception cancelled) {
                intentional = true;
            }
            throw new TransportFailure(failure, phase, started, deadline, guard, intentional);
        } finally {
            c.disconnect();
            if (control != null) control.onConnection(null);
        }
    }

    public record TestResult(String translation, boolean reasoningObserved) {}

    public static TestResult test(TranslationSettings cfg) throws Exception {
        List<RebuildSource.Word> words = new ArrayList<>();
        String[] text = {"This", "is", "a", "subtitle", "test."};
        for (int i = 0; i < text.length; i++)
            words.add(
                    new RebuildSource.Word(
                            text[i], i * 600, (i + 1) * 600, 0, RebuildSource.Precision.NATIVE));
        RebuildSource s = new RebuildSource(words);
        CaptionLanguageContext context = CaptionLanguageContext.explicit("en", "zh-Hans");
        RebuildPlanner.Block b = RebuildPlanner.plan(s, context).get(0);
        Accepted accepted = translate(s, b, cfg, "zh-Hans", null, true, "", context, true);
        StringBuilder out = new StringBuilder();
        for (RebuildProtocol.Event e : accepted.plan.events) out.append(e.text);
        return new TestResult(out.toString(), accepted.capabilities.reasoningObservation()
                == EndpointCapabilities.ReasoningObservation.OBSERVED);
    }

    /**
     * Appended only for a manually authored track. It does not replace {@link #SENTENCE}: the
     * translation quality instructions stay the same as an automatic track. It states that the
     * author's cue ranges are the preferred display boundaries, while a sentence that the author
     * cut in half may stay whole in one event: the display projection publishes such an event as
     * its own page instead of discarding it.
     */
    static String displayCueRule(RebuildPlanner.Block block) {
        return " Authored display groups are the preferred page boundaries. The display_cues field"
                + " lists each group's first-last owned token ids. Prefer keeping every event"
                + " inside one group, and use several natural events for a group when that keeps"
                + " the sentence intact. When the author's boundary cuts a sentence, a complete"
                + " sentence wins: an event may span the boundary. Cover every group's text.";
    }

    static final String SENTENCE =
            " Event sizing: one event is one complete clause or sentence that reads naturally on its"
                + " own. Local presentation handles line count and page size. Punctuate every event's text for its own"
                + " range: end with a full stop when that range ends a sentence, a comma when the"
                + " clause continues into the next event, and never drop the closing punctuation."
                + " A long source sentence may stay in one event, or be split only where each side"
                + " keeps its own subject and predicate. Never leave a prepositional phrase, a verb"
                + " and its object, a comparison such as 'more A than B', or a correlative pair on"
                + " opposite sides of an event boundary, and never shorten an event merely to make it"
                + " fit: shorter is only better when the meaning is still complete.";
}



/** Request lifecycle observer for offline fixtures and opt-in live test budgets. */
final class RebuildRequestObserver {
    enum FailureCategory {
        CANCELLED,
        DEADLINE_EXPIRED,
        CONNECT_TIMEOUT,
        READ_TIMEOUT,
        NETWORK_IO,
        HTTP_CONFIG,
        OTHER
    }

    interface Sink {
        default void begin(TranslationSettings config) {}

        default void attempt() {}

        default void response(int attempt, JSONObject reply) {}

        default void failure(FailureCategory category, String reason) {}
    }

    private static volatile Sink sink = new Sink() {};

    static void install(Sink value) {
        sink = java.util.Objects.requireNonNull(value);
    }

    static Sink observer() {
        return sink;
    }

    static FailureCategory failureCategory(String kind) {
        if (kind == null) return FailureCategory.OTHER;
        String s = kind.toLowerCase(java.util.Locale.ROOT);
        if (s.contains("cancel")) return FailureCategory.CANCELLED;
        if (s.contains("deadline_expired")) return FailureCategory.DEADLINE_EXPIRED;
        if (s.startsWith("http")) return FailureCategory.HTTP_CONFIG;
        if (s.contains("timeout"))
            return s.contains("connect")
                    ? FailureCategory.CONNECT_TIMEOUT
                    : FailureCategory.READ_TIMEOUT;
        if (s.contains("network") || s.contains("socket") || s.contains("interrupt"))
            return FailureCategory.NETWORK_IO;
        return FailureCategory.OTHER;
    }
}
