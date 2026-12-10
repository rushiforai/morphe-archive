package app.template.extension.forwarding;

import android.util.Log;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Event-driven, account-scoped forwarding coordinator. The supplied executor serializes
 * incoming events, while each rule/destination has an independent de-duplication key.
 */
public final class ForwardingCoordinator {
    private static final String TAG = "MorpheForwarding";
    private final ForwardingRuleStore store;
    private final TelegramMessageGateway gateway;
    private final Executor executor;
    private final Executor forwardExecutor;
    private final Executor copyExecutor;
    private final Set<String> inFlight = Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());
    private final LinkedHashSet<String> recentlyDispatched = new LinkedHashSet<>();
    private static final int MAX_RECENT_KEYS = 8192;
    private volatile boolean running;

    /** Backward-compatible constructor; older callers intentionally share one delivery queue. */
    public ForwardingCoordinator(ForwardingRuleStore store, TelegramMessageGateway gateway, Executor executor) {
        this(store, gateway, executor, executor, executor);
    }

    /**
     * Event matching, FORWARD delivery and COPY delivery have independent queues. A slow
     * media/forward operation can therefore no longer block text-copy automations (or vice versa).
     */
    public ForwardingCoordinator(ForwardingRuleStore store, TelegramMessageGateway gateway,
                                 Executor eventExecutor, Executor forwardExecutor, Executor copyExecutor) {
        if (store == null || gateway == null || eventExecutor == null
                || forwardExecutor == null || copyExecutor == null)
            throw new IllegalArgumentException("Dependencies are required");
        this.store = store;
        this.gateway = gateway;
        this.executor = eventExecutor;
        this.forwardExecutor = forwardExecutor;
        this.copyExecutor = copyExecutor;
    }

    public void start() { running = true; }

    /** Stops accepting queued work; already-started native sends may complete. */
    public void stop() { running = false; }

    public boolean isRunning() { return running; }

    public void onIncomingMessage(final ForwardingMessage message) {
        if (!running || message == null || message.isOutgoing() || message.isSecretChat()
                || message.isServiceMessage()) return;
        try {
            executor.execute(new Runnable() {
                @Override public void run() {
                    if (!running) return;
                    final List<ForwardingRule> rules;
                    try { rules = store.loadRules(); }
                    catch (Throwable error) {
                        reportFailure(null, "Could not load forwarding rules", error);
                        return;
                    }
                    if (rules == null) {
                        reportFailure(null, "Rule store returned no rule list", null);
                        return;
                    }
                    boolean matchedAnyRule = false;
                    Log.i(TAG, "RULE evaluation account=" + message.getAccountId()
                            + " source=" + message.getSourceChatId() + " message=" + message.getMessageId()
                            + " loadedRules=" + rules.size());
                    for (ForwardingRule rule : rules) {
                        if (!running) return;
                        if (rule == null) {
                            reportFailure(null, "Rule store contains a null rule; that entry was ignored", null);
                            Log.e(TAG, "RULE invalid null rule entry account=" + message.getAccountId()
                                    + " source=" + message.getSourceChatId() + " message=" + message.getMessageId());
                            continue;
                        }
                        try {
                            Log.i(TAG, "RULE candidate id=" + rule.getId()
                                    + " enabled=" + rule.isEnabled()
                                    + " configuredSources=" + rule.getSourceChatIds()
                                    + " includeCount=" + rule.getIncludeKeywords().size()
                                    + " excludeCount=" + rule.getExcludeKeywords().size());
                            final boolean matches = ForwardingRuleMatcher.matches(rule, message);
                            if (!matches) continue;
                            matchedAnyRule = true;
                            Log.i(TAG, "RULE matched account=" + message.getAccountId()
                                    + " source=" + message.getSourceChatId() + " message=" + message.getMessageId()
                                    + " rule=" + rule.getId() + " mode=" + rule.getDeliveryMode()
                                    + " destinations=" + (rule.getDestinationChatIds() == null
                                        ? "null" : rule.getDestinationChatIds().size()));
                            setRuntimeStatus("Incoming message matched rule: " + rule.getName());
                            if (store instanceof app.template.extension.telegram.SharedPreferencesForwardingRuleStore) {
                                try { ((app.template.extension.telegram.SharedPreferencesForwardingRuleStore) store).recordAutomation(rule.getId()); }
                                catch (Throwable statsError) {
                                    Log.w(TAG, "RULE automation counter update failed rule=" + rule.getId(), statsError);
                                }
                            }
                            Set<Long> destinations = rule.getDestinationChatIds();
                            if (destinations == null || destinations.isEmpty()) {
                                reportFailure(rule.getId(), "Matched rule has no configured destination chats", null);
                                Log.e(TAG, "RULE matched without destinations rule=" + rule.getId()
                                        + " message=" + message.getMessageId());
                                continue;
                            }
                            for (Long destination : destinations) {
                                if (!running) return;
                                if (destination == null) {
                                    reportFailure(rule.getId(), "Matched rule contains a null destination", null);
                                    Log.e(TAG, "RULE null destination rule=" + rule.getId()
                                            + " message=" + message.getMessageId());
                                    continue;
                                }
                                if (destination.longValue() == message.getSourceChatId()) {
                                    Log.w(TAG, "RULE destination equals source; explicit self-target skipped rule="
                                            + rule.getId() + " destination=" + destination
                                            + " message=" + message.getMessageId());
                                    continue;
                                }
                                // Each destination is isolated. A failure for one target
                                // cannot abort later destinations or subsequent matching rules.
                                try {
                                    dispatch(rule, message, destination.longValue());
                                } catch (Throwable destinationError) {
                                    reportFailure(rule.getId(),
                                            "Could not schedule delivery for destination " + destination,
                                            destinationError);
                                    Log.e(TAG, "RULE destination scheduling failed rule=" + rule.getId()
                                            + " destination=" + destination, destinationError);
                                }
                            }
                        } catch (Throwable ruleError) {
                            // A malformed rule must never terminate evaluation of later rules.
                            reportFailure(rule.getId(), "Rule evaluation/dispatch failed", ruleError);
                            Log.e(TAG, "RULE processing failed; continuing with later rules id="
                                    + rule.getId() + " message=" + message.getMessageId(), ruleError);
                        }
                    }
                    if (!matchedAnyRule) {
                        Log.i(TAG, "RULE no-match account=" + message.getAccountId()
                                + " source=" + message.getSourceChatId() + " message=" + message.getMessageId()
                                + " captionChars=" + message.getText().length());
                        setRuntimeStatus("Incoming message from " + message.getSourceChatId()
                                + " did not match an enabled rule");
                    }
                }
            });
        } catch (RuntimeException rejected) {
            // The event queue can reject before the worker has matched rules. Attribute
            // this lost event to every enabled rule that would have matched it, rather
            // than updating only a global status string (which left per-rule Failed at 0).
            try {
                List<ForwardingRule> rules = store.loadRules();
                if (rules != null && store instanceof app.template.extension.telegram.SharedPreferencesForwardingRuleStore) {
                    app.template.extension.telegram.SharedPreferencesForwardingRuleStore prefs =
                            (app.template.extension.telegram.SharedPreferencesForwardingRuleStore) store;
                    for (ForwardingRule rule : rules) {
                        if (rule == null) continue;
                        try {
                            if (ForwardingRuleMatcher.matches(rule, message)) {
                                prefs.recordAutomation(rule.getId());
                                prefs.recordQueueFailure(rule.getId());
                            }
                        } catch (Throwable ignored) { }
                    }
                }
            } catch (Throwable ignored) { }
            reportFailure(null, "Automation queue is full; incoming event was not queued", rejected);
        }
    }

    private void setRuntimeStatus(String status) {
        if (store instanceof app.template.extension.telegram.SharedPreferencesForwardingRuleStore) {
            try { ((app.template.extension.telegram.SharedPreferencesForwardingRuleStore) store).setRuntimeStatus(status); }
            catch (Throwable ignored) { }
        }
    }

    private void reportFailure(String ruleId, String message, Throwable error) {
        String detail = message;
        if (error != null) detail += " (" + error.getClass().getSimpleName() + ")";
        if (store instanceof app.template.extension.telegram.SharedPreferencesForwardingRuleStore) {
            app.template.extension.telegram.SharedPreferencesForwardingRuleStore prefs =
                    (app.template.extension.telegram.SharedPreferencesForwardingRuleStore) store;
            if (ruleId != null) {
                try { prefs.recordQueueFailure(ruleId); } catch (Throwable ignored) { }
            }
            try { prefs.setRuntimeStatus(detail); } catch (Throwable ignored) { }
        }
    }

    private void dispatch(final ForwardingRule rule, final ForwardingMessage message, final long destination) {
        final String key = message.getAccountId() + ":" + rule.getId() + ":" + message.getSourceChatId()
                + ":" + message.getMessageId() + ":" + destination;

        // Claim in-flight and recent state atomically. Never poison the recent set before
        // successfully claiming the in-flight slot.
        synchronized (recentlyDispatched) {
            if (recentlyDispatched.contains(key)) {
                Log.i(TAG, "DELIVERY duplicate update suppressed account=" + message.getAccountId()
                        + " rule=" + rule.getId() + " message=" + message.getMessageId()
                        + " destination=" + destination);
                return;
            }
            if (!inFlight.add(key)) {
                Log.i(TAG, "DELIVERY already in flight account=" + message.getAccountId()
                        + " rule=" + rule.getId() + " message=" + message.getMessageId()
                        + " destination=" + destination);
                return;
            }
            recentlyDispatched.add(key);
            while (recentlyDispatched.size() > MAX_RECENT_KEYS) {
                String oldest = recentlyDispatched.iterator().next();
                recentlyDispatched.remove(oldest);
            }
        }

        final AtomicBoolean queued = new AtomicBoolean(false);
        final AtomicBoolean completed = new AtomicBoolean(false);
        TelegramMessageGateway.ResultCallback callback = new TelegramMessageGateway.ResultCallback() {
            @Override public void onQueued() {
                if (!queued.compareAndSet(false, true)) return;
                // This is a local Telegram queue acceptance, not a server delivery ACK.
                // Keep a distinct metric so the settings screen never overstates delivery.
                if (rule.getDeliveryMode() == ForwardingRule.DeliveryMode.COPY) {
                    if (store instanceof app.template.extension.telegram.SharedPreferencesForwardingRuleStore) {
                        try { ((app.template.extension.telegram.SharedPreferencesForwardingRuleStore) store).recordCopyQueued(rule.getId()); }
                        catch (Throwable ignored) { }
                    }
                    setRuntimeStatus("COPY queued for " + rule.getName() + " → " + destination);
                } else {
                    if (store instanceof app.template.extension.telegram.SharedPreferencesForwardingRuleStore) {
                        try { ((app.template.extension.telegram.SharedPreferencesForwardingRuleStore) store).recordForwardQueued(rule.getId()); }
                        catch (Throwable ignored) { }
                    }
                    setRuntimeStatus("FORWARD queued for " + rule.getName() + " → " + destination);
                }
                inFlight.remove(key);
            }
            @Override public void onSkipped(String reason) {
                if (!completed.compareAndSet(false, true)) return;
                inFlight.remove(key);
                String mode = rule.getDeliveryMode() == ForwardingRule.DeliveryMode.COPY ? "COPY" : "FORWARD";
                if (rule.getDeliveryMode() == ForwardingRule.DeliveryMode.COPY) {
                    if (store instanceof app.template.extension.telegram.SharedPreferencesForwardingRuleStore) {
                        try { ((app.template.extension.telegram.SharedPreferencesForwardingRuleStore) store).recordCopySkipped(rule.getId()); }
                        catch (Throwable ignored) { }
                    }
                } else {
                    reportFailure(rule.getId(), "Forward skipped for destination " + destination
                            + ": " + reason, null);
                }
                Log.w(TAG, mode + " skipped rule=" + rule.getId() + " destination=" + destination
                        + " message=" + message.getMessageId() + " reason=" + reason);
                setRuntimeStatus(mode + " skipped for " + rule.getName() + " → " + destination + ": " + reason);
            }
            @Override public void onSuccess() {
                if (!completed.compareAndSet(false, true)) return;
                inFlight.remove(key);
                if (store instanceof app.template.extension.telegram.SharedPreferencesForwardingRuleStore) {
                    try {
                        app.template.extension.telegram.SharedPreferencesForwardingRuleStore stats =
                                (app.template.extension.telegram.SharedPreferencesForwardingRuleStore) store;
                        if (rule.getDeliveryMode() == ForwardingRule.DeliveryMode.COPY) stats.recordCopied(rule.getId());
                        else stats.recordForwarded(rule.getId());
                    } catch (Throwable ignored) { }
                }
                // Keep recent key after local acceptance to suppress duplicate update delivery.
            }
            @Override public void onFailure(Throwable error) {
                if (!completed.compareAndSet(false, true)) return;
                inFlight.remove(key);
                synchronized (recentlyDispatched) { recentlyDispatched.remove(key); }
                reportFailure(rule.getId(),
                        (rule.getDeliveryMode() == ForwardingRule.DeliveryMode.COPY ? "Copy" : "Forward")
                                + " failed for destination " + destination, error);
            }
        };
        Executor deliveryQueue = rule.getDeliveryMode() == ForwardingRule.DeliveryMode.COPY
                ? copyExecutor : forwardExecutor;
        try {
            deliveryQueue.execute(new Runnable() {
                @Override public void run() {
                    try {
                        if (rule.getDeliveryMode() == ForwardingRule.DeliveryMode.COPY) {
                            gateway.copy(message.getAccountId(), message, destination, rule.isShowSenderName(), callback);
                        } else {
                            gateway.forward(message.getAccountId(), message, destination, rule.isShowSenderName(), callback);
                        }
                    } catch (Throwable error) {
                        callback.onFailure(error);
                    }
                }
            });
        } catch (RuntimeException rejected) {
            // Queue rejection is a real automation failure. Release the de-duplication
            // key in onFailure so a later Telegram update can retry this message.
            callback.onFailure(rejected);
        }
    }
}
