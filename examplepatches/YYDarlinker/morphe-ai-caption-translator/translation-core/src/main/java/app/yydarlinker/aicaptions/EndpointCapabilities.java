package app.yydarlinker.aicaptions;

import java.net.SocketTimeoutException;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/** Immutable, validated request strategy. Each transaction stages its own changes. */
record EndpointCapabilities(
        ResponseFormat responseFormat,
        ThinkingPolicy thinkingPolicy,
        BudgetField budgetField,
        boolean budgetSwitched,
        boolean presencePenaltyDropped,
        boolean streamRejected,
        boolean elevatedBudget,
        ReasoningObservation reasoningObservation) {
    enum ResponseFormat { JSON_SCHEMA, JSON_OBJECT, OMIT }

    enum BudgetField {
        MAX_TOKENS("max_tokens"), MAX_COMPLETION_TOKENS("max_completion_tokens");

        final String field;

        BudgetField(String field) {
            this.field = field;
        }

        BudgetField other() {
            return this == MAX_TOKENS ? MAX_COMPLETION_TOKENS : MAX_TOKENS;
        }
    }

    enum ReasoningObservation { UNKNOWN, NOT_OBSERVED, OBSERVED }

    enum ThinkingAction {
        OMIT(""), NONE("reasoning_effort"), MINIMAL("reasoning_effort"), LOW("reasoning_effort"),
        DISABLED("thinking"), ENABLE_FALSE("enable_thinking"), TEMPLATE_FALSE("chat_template_kwargs"),
        ROUTER_DISABLED("reasoning"), ROUTER_LOW("reasoning");

        final String field;

        ThinkingAction(String field) {
            this.field = field;
        }
    }

    /** A silent-ignore probe schedules a candidate independently of the action that was validated. */
    record ThinkingPolicy(ThinkingAction action, Set<ThinkingAction> attempted, ThinkingAction next) {
        ThinkingPolicy(ThinkingAction action) {
            this(action, Collections.emptySet(), null);
        }

        ThinkingPolicy attemptedAction() {
            if (attempted.contains(action)) return this;
            EnumSet<ThinkingAction> tried = EnumSet.noneOf(ThinkingAction.class);
            tried.addAll(attempted);
            tried.add(action);
            return new ThinkingPolicy(action, Collections.unmodifiableSet(tried), null);
        }

        ThinkingPolicy schedule(ThinkingAction candidate) {
            return new ThinkingPolicy(action, attempted, candidate);
        }

        ThinkingPolicy activate() {
            return next == null ? this : new ThinkingPolicy(next, attempted, null);
        }
    }

    EndpointCapabilities negotiated(ResponseFormat format, ThinkingPolicy thinking, BudgetField budget,
                                    boolean dropPenalty, boolean dropStream) {
        return new EndpointCapabilities(format, thinking, budget, budgetSwitched || budget != budgetField,
                presencePenaltyDropped || dropPenalty, streamRejected || dropStream, elevatedBudget,
                reasoningObservation);
    }

    EndpointCapabilities observed(ThinkingPolicy thinking, boolean observed, boolean truncated) {
        return new EndpointCapabilities(responseFormat, thinking, budgetField, budgetSwitched,
                presencePenaltyDropped, streamRejected, elevatedBudget || truncated && observed,
                observed ? ReasoningObservation.OBSERVED : ReasoningObservation.NOT_OBSERVED);
    }

    EndpointCapabilities beforePost() {
        return negotiated(responseFormat, thinkingPolicy.activate().attemptedAction(), budgetField,
                false, false);
    }

    /** Reference identity versions snapshots, including equal-valued results from explicit retests. */
    static final class Cache {
        private static final int LIMIT = 128;
        private final ConcurrentHashMap<String, Entry> entries = new ConcurrentHashMap<>();
        private final Map<String, CountDownLatch> cold = new HashMap<>();

        // Terminal configuration errors have their own entry shape and never validate a strategy.
        record Entry(EndpointCapabilities capabilities, String blocked) {}
        record Ticket(String key, Entry base, CountDownLatch flight) {}

        Ticket acquire(String key, CaptionApiClient.RequestControl control, long deadline, boolean revalidation)
                throws InterruptedException, SocketTimeoutException {
            while (true) {
                TranslationSourceAccess.checkActive(control);
                int remaining = TranslationSourceAccess.remaining(deadline);
                Entry base = entries.get(key);
                if (base != null && base.capabilities != null) return new Ticket(key, base, null);
                CountDownLatch flight;
                synchronized (this) {
                    base = entries.get(key);
                    if (base != null && base.capabilities != null) return new Ticket(key, base, null);
                    flight = cold.get(key);
                    if (flight == null) {
                        if (base != null && !revalidation) return new Ticket(key, base, null);
                        flight = new CountDownLatch(1);
                        cold.put(key, flight);
                        return new Ticket(key, base, flight);
                    }
                }
                flight.await(Math.min(100, remaining), TimeUnit.MILLISECONDS);
            }
        }

        synchronized void commit(Ticket ticket, EndpointCapabilities result, boolean revalidation) {
            if (!revalidation && ticket.base != null && result.equals(ticket.base.capabilities)) return;
            replace(ticket, new Entry(result, null));
        }

        synchronized void block(Ticket ticket, String reason) {
            replace(ticket, new Entry(null, reason));
        }

        private void replace(Ticket ticket, Entry result) {
            if (!current(ticket)) return;
            if (ticket.base == null && entries.size() >= LIMIT) entries.remove(entries.keys().nextElement());
            entries.put(ticket.key, result);
        }

        synchronized void invalidate(Ticket ticket) {
            if (ticket.base != null && current(ticket)) entries.remove(ticket.key);
        }

        private boolean current(Ticket ticket) {
            return entries.get(ticket.key) == ticket.base
                    && (ticket.flight == null || cold.get(ticket.key) == ticket.flight);
        }

        synchronized void release(Ticket ticket) {
            if (ticket.flight != null) {
                cold.remove(ticket.key, ticket.flight);
                ticket.flight.countDown();
            }
        }

        synchronized void reset() {
            entries.clear();
            for (CountDownLatch flight : cold.values()) flight.countDown();
            cold.clear();
        }
    }
}
