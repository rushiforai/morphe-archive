package app.lowmist.extension.telegramx.tdlib;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.drinkless.tdlib.Client;
import org.drinkless.tdlib.TdApi;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicReference;

public class TdlibHookTest {

    private static final int CLIENT = 1;
    private static final long CHANNEL = -1001234567890L;

    private final int[] clientIds = new int[10];
    private final long[] eventIds = new long[10];
    private final TdApi.Object[] events = new TdApi.Object[10];

    @Before
    public void setUp() throws Exception {
        Client.reset();
        intercept(new TdlibInterceptor() {
        });
    }

    private static void intercept(TdlibInterceptor interceptor) throws Exception {
        Field field = TdlibHook.class.getDeclaredField("interceptors");
        field.setAccessible(true);
        ((TdlibInterceptor[]) field.get(null))[0] = interceptor;
    }

    private int receive() {
        return TdlibHook.receive(clientIds, eventIds, events, 0);
    }

    @Test
    public void requestsAndResultsAreNotChangedByDefault() {
        TdApi.Function<?> request = new TdApi.GetChatSponsoredMessages();
        TdlibHook.send(CLIENT, 5, request);

        assertSame(request, Client.sent.get(0));
        assertEquals(1, receive());
        assertEquals(5, eventIds[0]);
        assertTrue(events[0] instanceof TdApi.Ok);
    }

    @Test
    public void answeredRequestIsNotSentAndKeepsItsId() throws Exception {
        TdApi.Messages answer = new TdApi.Messages(0, new TdApi.Message[0]);
        intercept(new TdlibInterceptor() {
            @Override
            public void onRequest(TdlibRequest request) {
                request.answer(answer);
            }
        });
        TdlibHook.send(CLIENT, 6, new TdApi.GetMessages());

        assertEquals(1, Client.sent.size());
        assertTrue(Client.sent.get(0) instanceof TdApi.SetAlarm);
        assertEquals(1, receive());
        assertEquals(6, eventIds[0]);
        assertSame(answer, events[0]);
    }

    private HeldRequest sendAndHold(TdApi.Function<?> function) throws Exception {
        HeldRequest[] held = new HeldRequest[1];
        intercept(new TdlibInterceptor() {
            @Override
            public void onRequest(TdlibRequest request) {
                request.hold(heldRequest -> held[0] = heldRequest);
            }
        });
        TdlibHook.send(CLIENT, 7, function);
        return held[0];
    }

    @Test
    public void heldRequestIsSentOnceAndOnlyWhenDecided() throws Exception {
        TdApi.Function<?> function = new TdApi.GetMessages();
        HeldRequest held = sendAndHold(function);
        assertTrue(Client.sent.isEmpty());

        held.send();
        held.send();
        held.answer(new TdApi.Ok());
        assertEquals(1, Client.sent.size());
        assertSame(function, Client.sent.get(0));
        assertEquals(1, receive());
        assertEquals(7, eventIds[0]);
    }

    @Test
    public void heldRequestCanBeAnswered() throws Exception {
        HeldRequest held = sendAndHold(new TdApi.GetMessages());
        TdApi.Error error = new TdApi.Error(406, "");
        held.answer(error);

        assertTrue(Client.sent.get(0) instanceof TdApi.SetAlarm);
        assertEquals(1, receive());
        assertEquals(7, eventIds[0]);
        assertSame(error, events[0]);
    }

    @Test
    public void requestIsSentIfTheDecisionFails() throws Exception {
        intercept(new TdlibInterceptor() {
            @Override
            public void onRequest(TdlibRequest request) {
                request.hold(held -> {
                    throw new IllegalStateException();
                });
            }
        });
        TdlibHook.send(CLIENT, 8, new TdApi.GetMessages());
        assertTrue(Client.sent.get(0) instanceof TdApi.GetMessages);
    }

    @Test
    public void removedUpdateIsIgnoredByTheApp() throws Exception {
        intercept(new TdlibInterceptor() {
            @Override
            public boolean onUpdate(int clientId, TdApi.Object update) {
                return false;
            }
        });
        Client.events.add(new Client.Event(CLIENT, 0, new TdApi.UpdateDeleteMessages()));

        assertEquals(1, receive());
        // 0 is an update, and the ids of requests are positive.
        assertTrue(eventIds[0] < 0);
    }

    @Test
    public void failingInterceptorDoesNotBreakTheApp() throws Exception {
        intercept(new TdlibInterceptor() {
            @Override
            public boolean onUpdate(int clientId, TdApi.Object update) {
                throw new IllegalStateException("Expected by the test");
            }
        });
        Client.events.add(new Client.Event(CLIENT, 0, new TdApi.UpdateDeleteMessages()));

        assertEquals(1, receive());
        assertEquals(0, eventIds[0]);
    }

    @Test
    public void injectedUpdateIsAddedAfterTheOthers() {
        TdApi.Object update = new TdApi.UpdateChatTitle(CHANNEL, "Name");
        TdlibHook.injectUpdate(CLIENT, update);

        int count = receive();
        assertSame(update, events[count - 1]);
        assertEquals(0, eventIds[count - 1]);
        assertEquals(CLIENT, clientIds[count - 1]);
    }

    @Test
    public void injectedUpdatesThatDoNotFitAreKept() {
        for (int i = 0; i < 15; i++) {
            TdlibHook.injectUpdate(CLIENT, new TdApi.UpdateChatTitle(CHANNEL, "Name " + i));
        }

        int updates = 0;
        for (int i = 0; i < 20; i++) {
            int count = receive();
            for (int event = 0; event < count; event++) {
                if (events[event] instanceof TdApi.UpdateChatTitle title) {
                    assertEquals("Name " + updates++, title.title);
                }
            }
        }
        assertEquals(15, updates);
    }

    @Test
    public void ownRequestReturnsItsResult() throws Exception {
        AtomicReference<TdApi.Object> result = new AtomicReference<>();
        Thread thread = new Thread(() -> {
            try {
                result.set(TdlibHook.requestAndWait(CLIENT, new TdApi.GetMessages(), 1));
            } catch (InterruptedException ex) {
                throw new AssertionError(ex);
            }
        });
        thread.start();
        for (int i = 0; i < 100 && thread.isAlive(); i++) {
            receive();
            thread.join(20);
        }

        assertNotNull(result.get());
        assertTrue(result.get() instanceof TdApi.Ok);
    }

    @Test
    public void appOnlyGetsTheResultOfTheLastRequest() throws Exception {
        intercept(new TdlibInterceptor() {
            @Override
            public TdApi.Function<?> getNextRequest(int clientId, TdApi.Function<?> request, TdApi.Object result) {
                return ((TdApi.GetChatHistory) request).fromMessageId > 0
                        ? new TdApi.GetChatHistory(CHANNEL, 0, 0, 10, false)
                        : null;
            }
        });
        TdlibHook.send(CLIENT, 7, new TdApi.GetChatHistory(CHANNEL, 100, 0, 10, false));

        assertEquals(1, receive());
        assertTrue(eventIds[0] < 0);
        assertEquals(1, receive());
        assertEquals(7, eventIds[0]);
        assertEquals(0, receive());
        assertEquals(2, Client.sent.size());
    }

    @Test
    public void lookingFurtherEnds() throws Exception {
        intercept(new TdlibInterceptor() {
            @Override
            public TdApi.Function<?> getNextRequest(int clientId, TdApi.Function<?> request, TdApi.Object result) {
                return request;
            }
        });
        TdlibHook.send(CLIENT, 8, new TdApi.GetMessages());

        int attempts = 0;
        do {
            assertEquals(1, receive());
            assertTrue(++attempts < 100);
        } while (eventIds[0] < 0);
        assertEquals(8, eventIds[0]);
    }
}
