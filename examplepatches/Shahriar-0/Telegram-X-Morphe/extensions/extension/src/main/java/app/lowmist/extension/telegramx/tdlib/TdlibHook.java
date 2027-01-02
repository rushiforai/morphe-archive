package app.lowmist.extension.telegramx.tdlib;

import androidx.annotation.Nullable;

import org.drinkless.tdlib.Client;
import org.drinkless.tdlib.TdApi;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import app.morphe.extension.shared.Logger;

/**
 * Sits between Telegram X and the native TDLib library.
 * <p>
 * TDLib does everything that involves Telegram, and the app only shows the result. The app sends requests with an event
 * id, and a single thread of the app receives the results with the same id, and updates with the id 0. Both go through
 * here. Nothing of this is obfuscated, which makes it far more reliable than changing the code that uses the data.
 */
@SuppressWarnings("unused")
public final class TdlibHook {

    public interface ResultCallback {
        /**
         * Called on the TDLib thread, which must not be blocked.
         */
        void onResult(TdApi.Object result);
    }

    private static final class InjectedUpdate {
        final int clientId;
        final TdApi.Object update;

        InjectedUpdate(int clientId, TdApi.Object update) {
            this.clientId = clientId;
            this.update = update;
        }
    }

    private static final class PendingRequest {
        final TdApi.Function<?> function;
        /**
         * How many requests were sent for the one of the app.
         */
        final int count;

        PendingRequest(TdApi.Function<?> function, int count) {
            this.function = function;
            this.count = count;
        }
    }

    /**
     * Stops {@link TdlibInterceptor#getNextRequest} from going on forever.
     */
    private static final int MAXIMUM_REQUESTS = 50;

    /**
     * The app ignores a result with an id that it did not send.
     */
    private static final long IGNORED_EVENT_ID = -1;

    /**
     * The app counts up from 1 and never gets this far.
     */
    private static final long FIRST_OWN_EVENT_ID = 1L << 48;

    private static final AtomicLong lastOwnEventId = new AtomicLong(FIRST_OWN_EVENT_ID);

    /**
     * Requests of the app that are not answered yet. TDLib answers every request, so these are always removed again.
     */
    private static final Map<Long, PendingRequest> pendingRequests = new ConcurrentHashMap<>();
    private static final Map<Long, TdApi.Object> pendingAnswers = new ConcurrentHashMap<>();
    private static final Map<Long, ResultCallback> ownRequests = new ConcurrentHashMap<>();
    private static final Queue<InjectedUpdate> injectedUpdates = new ConcurrentLinkedQueue<>();

    private static final TdlibInterceptor[] interceptors = createInterceptors();

    @Nullable
    private static volatile Thread tdlibThread;

    private TdlibHook() {
    }

    private static TdlibInterceptor[] createInterceptors() {
        List<TdlibInterceptor> list = new ArrayList<>();
        // These only remember what the app was sent, and must see it before anything is changed.
        list.add(new ChatStore());
        list.add(new UserStore());
        list.add(new MessageStore());
        addInterceptors(list);
        return list.toArray(new TdlibInterceptor[0]);
    }

    /**
     * Each applied patch adds its interceptor here.
     */
    private static void addInterceptors(List<TdlibInterceptor> list) {
        // Modified during patching.
    }

    /**
     * Injection point. Called instead of {@link Client#nativeClientSend}.
     */
    public static void send(int clientId, long eventId, TdApi.Function<?> function) {
        process(new TdlibRequest(clientId, eventId, function), 0);
    }

    /**
     * Shows the request to the interceptors, starting with the one at the index, and then sends it.
     */
    static void process(TdlibRequest request, int firstInterceptor) {
        for (int i = firstInterceptor; i < interceptors.length; i++) {
            TdlibInterceptor interceptor = interceptors[i];
            try {
                interceptor.onRequest(request);

                TdlibRequest.Decision decision = request.takeDecision();
                if (decision != null) {
                    hold(new HeldRequest(request, i + 1), decision);
                    return;
                }
            } catch (Exception ex) {
                Logger.printException(() -> "onRequest failure: " + interceptor.getClass().getSimpleName(), ex);
            }

            TdApi.Object answer = request.getAnswer();
            if (answer != null) {
                answer(request, answer);
                return;
            }
        }

        pendingRequests.put(request.eventId, new PendingRequest(request.function, 1));
        Client.nativeClientSend(request.clientId, request.eventId, request.function);
    }

    private static void hold(HeldRequest held, TdlibRequest.Decision decision) {
        try {
            decision.decide(held);
        } catch (Exception ex) {
            Logger.printException(() -> "hold failure", ex);
            held.send();
        }
    }

    /**
     * Results can only be given to the app by the TDLib thread. This sends something that does nothing with the same
     * id, and the result of that is replaced.
     */
    static void answer(TdlibRequest request, TdApi.Object result) {
        pendingAnswers.put(request.eventId, result);
        wakeUp(request.clientId, request.eventId);
    }

    /**
     * Injection point. Called instead of {@link Client#nativeClientReceive}, always by the same thread.
     *
     * @return How many events there are in the arrays.
     */
    public static int receive(int[] clientIds, long[] eventIds, TdApi.Object[] events, double timeout) {
        tdlibThread = Thread.currentThread();

        int count = Client.nativeClientReceive(clientIds, eventIds, events, timeout);

        for (int i = 0; i < count; i++) {
            final long eventId = eventIds[i];
            if (eventId == 0) {
                if (!onUpdate(clientIds[i], events[i])) {
                    eventIds[i] = IGNORED_EVENT_ID;
                }
            } else if (eventId >= FIRST_OWN_EVENT_ID) {
                onOwnResult(eventId, events[i]);
            } else {
                TdApi.Object result = onResult(clientIds[i], eventId, events[i]);
                if (result == null) {
                    eventIds[i] = IGNORED_EVENT_ID;
                } else {
                    events[i] = result;
                }
            }
        }

        while (count < events.length) {
            InjectedUpdate injected = injectedUpdates.poll();
            if (injected == null) break;

            clientIds[count] = injected.clientId;
            eventIds[count] = 0;
            events[count] = injected.update;
            count++;
        }

        InjectedUpdate remaining = injectedUpdates.peek();
        if (remaining != null) {
            wakeUp(remaining.clientId, FIRST_OWN_EVENT_ID);
        }

        return count;
    }

    private static boolean onUpdate(int clientId, TdApi.Object update) {
        for (TdlibInterceptor interceptor : interceptors) {
            try {
                if (!interceptor.onUpdate(clientId, update)) return false;
            } catch (Exception ex) {
                Logger.printException(() -> "onUpdate failure: " + interceptor.getClass().getSimpleName(), ex);
            }
        }
        return true;
    }

    /**
     * @return The result for the app, or null if it gets the result of another request later.
     */
    @Nullable
    private static TdApi.Object onResult(int clientId, long eventId, TdApi.Object result) {
        TdApi.Object answer = pendingAnswers.remove(eventId);
        if (answer != null) return answer;

        PendingRequest pending = pendingRequests.remove(eventId);
        if (pending == null) return result;

        for (TdlibInterceptor interceptor : interceptors) {
            try {
                interceptor.onResult(clientId, pending.function, result);

                TdApi.Function<?> next = pending.count < MAXIMUM_REQUESTS
                        ? interceptor.getNextRequest(clientId, pending.function, result)
                        : null;
                if (next != null) {
                    pendingRequests.put(eventId, new PendingRequest(next, pending.count + 1));
                    Client.nativeClientSend(clientId, eventId, next);
                    return null;
                }
            } catch (Exception ex) {
                Logger.printException(() -> "onResult failure: " + interceptor.getClass().getSimpleName(), ex);
            }
        }
        return result;
    }

    private static void onOwnResult(long eventId, TdApi.Object result) {
        ResultCallback callback = ownRequests.remove(eventId);
        if (callback == null) return;

        try {
            callback.onResult(result);
        } catch (Exception ex) {
            Logger.printException(() -> "onOwnResult failure", ex);
        }
    }

    /**
     * Makes TDLib return an event, as {@link Client#nativeClientReceive} waits until there is one.
     */
    private static void wakeUp(int clientId, long eventId) {
        Client.nativeClientSend(clientId, eventId, new TdApi.SetAlarm(0));
    }

    /**
     * Gives an update to the app as if it came from TDLib. Interceptors do not see it.
     */
    public static void injectUpdate(int clientId, TdApi.Object update) {
        injectedUpdates.add(new InjectedUpdate(clientId, update));

        // The updates are added after all events are handled, so there is nothing to wake up when it's called there.
        if (Thread.currentThread() != tdlibThread) {
            wakeUp(clientId, FIRST_OWN_EVENT_ID);
        }
    }

    /**
     * Sends a request that the app does not know of. Interceptors see neither the request nor the result.
     */
    public static void request(int clientId, TdApi.Function<?> function, ResultCallback callback) {
        final long eventId = lastOwnEventId.incrementAndGet();
        ownRequests.put(eventId, callback);
        Client.nativeClientSend(clientId, eventId, function);
    }

    /**
     * Runs something on the TDLib thread, between two updates.
     */
    public static void post(int clientId, Runnable task) {
        request(clientId, new TdApi.SetAlarm(0), result -> task.run());
    }

    /**
     * The same as {@link #request}, but waits for the result. Must be called on a background thread.
     *
     * @return The result, or an {@link TdApi.Error} if it takes too long.
     */
    public static TdApi.Object requestAndWait(int clientId, TdApi.Function<?> function, long timeoutMinutes)
            throws InterruptedException {
        if (Thread.currentThread() == tdlibThread) {
            throw new IllegalStateException("Waiting here would never end");
        }

        TdApi.Object[] result = new TdApi.Object[1];
        CountDownLatch latch = new CountDownLatch(1);
        request(clientId, function, object -> {
            result[0] = object;
            latch.countDown();
        });

        return latch.await(timeoutMinutes, TimeUnit.MINUTES)
                ? result[0]
                : new TdApi.Error(408, "Timeout");
    }
}
