package dev.jason.gboardpatches.extension.quickjs;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import org.junit.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class QuickJsNgBridgeHardeningTest {

    @Test
    public void parseContentLengthHandlesIdenticalDuplicatesAndRejectsConflicts() throws Exception {
        assertEquals(0L, QuickJsNgBridge.parseContentLengthHeader("0"));
        assertEquals(42L, QuickJsNgBridge.parseContentLengthHeader("42"));
        assertEquals(42L, QuickJsNgBridge.parseContentLengthHeader("42, 42"));
        assertEquals(42L, QuickJsNgBridge.parseContentLengthHeader(" 42 , 42 , 42 "));

        for (String invalid : new String[] {"42, 43", "-1", "+5", "abc", "10, ", "", " ,10"}) {
            try {
                QuickJsNgBridge.parseContentLengthHeader(invalid);
                fail("Expected IOException for Content-Length: " + invalid);
            } catch (IOException expected) {
                // Expected.
            }
        }
    }

    @Test
    public void timeoutMillisClampsUpperBoundAndRejectsNonPositive() throws Exception {
        assertEquals(500, QuickJsNgBridge.timeoutMillis(500L));
        assertEquals(QuickJsNgBridge.MAX_HTTP_TIMEOUT_MS,
                QuickJsNgBridge.timeoutMillis(QuickJsNgBridge.MAX_HTTP_TIMEOUT_MS));
        assertEquals(QuickJsNgBridge.MAX_HTTP_TIMEOUT_MS,
                QuickJsNgBridge.timeoutMillis(120_000L));
        assertEquals(QuickJsNgBridge.MAX_HTTP_TIMEOUT_MS,
                QuickJsNgBridge.timeoutMillis(Long.MAX_VALUE));

        try {
            QuickJsNgBridge.timeoutMillis(0L);
            fail("Expected IOException for 0 timeout");
        } catch (IOException expected) {
            // Expected.
        }
    }

    @Test
    public void redirectValidationBlocksNonHttpSchemesAndHttpsDowngrade() throws Exception {
        URL httpsBase = new URL("https://example.com/start");
        URL httpBase = new URL("http://example.com/start");

        assertEquals("https://example.com/next",
                QuickJsNgBridge.resolveAndValidateRedirectUrl(httpsBase, "/next").toExternalForm());
        assertEquals("https://other.example/path",
                QuickJsNgBridge.resolveAndValidateRedirectUrl(httpBase, "https://other.example/path")
                        .toExternalForm());

        try {
            QuickJsNgBridge.resolveAndValidateRedirectUrl(httpsBase, "http://example.com/insecure");
            fail("Expected HTTPS -> HTTP downgrade to be blocked");
        } catch (IOException expected) {
            assertTrue(expected.getMessage().contains("downgrade"));
        }

        for (String badTarget : new String[] {"file:///etc/passwd", "ftp://example.com/a", "javascript:alert(1)"}) {
            try {
                QuickJsNgBridge.resolveAndValidateRedirectUrl(httpBase, badTarget);
                fail("Expected non-http(s) redirect to fail: " + badTarget);
            } catch (IOException expected) {
                // Expected.
            }
        }
    }

    @Test
    public void httpGetFollowsUpToFiveRedirectsAndRejectsSix() throws Exception {
        AtomicInteger redirectTotal = new AtomicInteger(0);
        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread serverThread = new Thread(() -> {
                while (!server.isClosed()) {
                    try (Socket client = server.accept()) {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(
                                client.getInputStream(), StandardCharsets.ISO_8859_1));
                        String requestLine = reader.readLine();
                        if (requestLine == null) {
                            continue;
                        }
                        String line;
                        while ((line = reader.readLine()) != null && !line.isEmpty()) {
                            // Drain headers.
                        }
                        String path = requestLine.split(" ")[1];
                        OutputStream out = client.getOutputStream();
                        if (path.startsWith("/hop/")) {
                            int remaining = Integer.parseInt(path.substring("/hop/".length()));
                            if (remaining > 0) {
                                redirectTotal.incrementAndGet();
                                String resp = "HTTP/1.1 302 Found\r\n"
                                        + "Location: /hop/" + (remaining - 1) + "\r\n"
                                        + "Content-Length: 0\r\n"
                                        + "Connection: close\r\n\r\n";
                                out.write(resp.getBytes(StandardCharsets.ISO_8859_1));
                            } else {
                                byte[] body = "arrived".getBytes(StandardCharsets.UTF_8);
                                String resp = "HTTP/1.1 200 OK\r\n"
                                        + "Content-Length: " + body.length + "\r\n"
                                        + "Connection: close\r\n\r\n";
                                out.write(resp.getBytes(StandardCharsets.ISO_8859_1));
                                out.write(body);
                            }
                            out.flush();
                        }
                    } catch (IOException ignored) {
                    }
                }
            });
            serverThread.setDaemon(true);
            serverThread.start();

            String ok = QuickJsNgBridge.httpGetForScript(
                    "http://127.0.0.1:" + port + "/hop/5", 5_000L);
            assertEquals("arrived", ok);
            assertEquals(5, redirectTotal.get());

            try {
                QuickJsNgBridge.httpGetForScript(
                        "http://127.0.0.1:" + port + "/hop/6", 5_000L);
                fail("Expected 6 redirects to exceed limit");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().contains("redirect limit"));
            }
        }
    }

    @Test
    public void rawPatchAcceptsIdenticalDuplicateContentLengthAndRejectsConflicting()
            throws Exception {
        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread serverThread = new Thread(() -> {
                while (!server.isClosed()) {
                    try (Socket client = server.accept()) {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(
                                client.getInputStream(), StandardCharsets.ISO_8859_1));
                        String requestLine = reader.readLine();
                        if (requestLine == null) {
                            continue;
                        }
                        String line;
                        while ((line = reader.readLine()) != null && !line.isEmpty()) {
                            // Drain headers.
                        }
                        String path = requestLine.split(" ")[1];
                        OutputStream out = client.getOutputStream();
                        if ("/same".equals(path)) {
                            String resp = "HTTP/1.1 200 OK\r\n"
                                    + "Content-Length: 5\r\n"
                                    + "Content-Length: 5\r\n"
                                    + "Connection: close\r\n\r\nhello";
                            out.write(resp.getBytes(StandardCharsets.ISO_8859_1));
                        } else {
                            String resp = "HTTP/1.1 200 OK\r\n"
                                    + "Content-Length: 5\r\n"
                                    + "Content-Length: 6\r\n"
                                    + "Connection: close\r\n\r\nhello!";
                            out.write(resp.getBytes(StandardCharsets.ISO_8859_1));
                        }
                        out.flush();
                    } catch (IOException ignored) {
                    }
                }
            });
            serverThread.setDaemon(true);
            serverThread.start();

            String body = QuickJsNgBridge.httpRequestForScript(
                    "PATCH", "http://127.0.0.1:" + port + "/same", (String[]) null, null, "", 5_000L);
            assertEquals("hello", body);

            try {
                QuickJsNgBridge.httpRequestForScript(
                        "PATCH", "http://127.0.0.1:" + port + "/conflict", (String[]) null, null, "", 5_000L);
                fail("Expected conflicting Content-Length to fail");
            } catch (IOException expected) {
                assertTrue(expected.getMessage().contains("Conflicting"));
            }
        }
    }

    @Test
    public void cancelActiveIoForThreadUnblocksStalledRequestPromptly() throws Exception {
        CountDownLatch accepted = new CountDownLatch(1);
        CountDownLatch releaseServer = new CountDownLatch(1);
        CountDownLatch workerDone = new CountDownLatch(1);
        AtomicReference<Throwable> workerError = new AtomicReference<>();

        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread stallServer = new Thread(() -> {
                try (Socket client = server.accept()) {
                    accepted.countDown();
                    // Hold connection open without replying until test releases or closes.
                    releaseServer.await(10, TimeUnit.SECONDS);
                } catch (IOException | InterruptedException ignored) {
                }
            });
            stallServer.setDaemon(true);
            stallServer.start();

            Thread worker = new Thread(() -> {
                try {
                    QuickJsNgBridge.httpRequestForScript(
                            "PATCH",
                            "http://127.0.0.1:" + port + "/hang",
                            (String[]) null,
                            null,
                            "",
                            30_000L);
                } catch (Throwable failure) {
                    workerError.set(failure);
                } finally {
                    workerDone.countDown();
                }
            });
            worker.start();

            assertTrue("Server should accept request", accepted.await(3, TimeUnit.SECONDS));
            QuickJsNgBridge.cancelActiveIoForThread(worker);
            assertTrue("Blocked worker should unblock quickly on IO cancel",
                    workerDone.await(3, TimeUnit.SECONDS));
            assertTrue("Cancelled IO should throw IOException",
                    workerError.get() instanceof IOException);
        } finally {
            releaseServer.countDown();
        }
    }

    @Test
    public void preInterruptedThreadFailsBeforeHttpHopAndRegisterCancellerThrows()
            throws Exception {
        AtomicInteger acceptedConnections = new AtomicInteger(0);
        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread serverThread = new Thread(() -> {
                while (!server.isClosed()) {
                    try (Socket client = server.accept()) {
                        acceptedConnections.incrementAndGet();
                    } catch (IOException ignored) {
                    }
                }
            });
            serverThread.setDaemon(true);
            serverThread.start();

            AtomicReference<Throwable> httpError = new AtomicReference<>();
            Thread worker = new Thread(() -> {
                Thread.currentThread().interrupt();
                try {
                    QuickJsNgBridge.httpGetForScript(
                            "http://127.0.0.1:" + port + "/never", 5_000L);
                } catch (Throwable failure) {
                    httpError.set(failure);
                }
            });
            worker.start();
            worker.join(3_000L);

            assertTrue("Pre-interrupted GET must throw IOException",
                    httpError.get() instanceof IOException);
            assertTrue(httpError.get().getMessage().contains("cancelled"));
            assertEquals("Pre-interrupted GET must not connect to server",
                    0, acceptedConnections.get());
        }

        // Direct check on registerActiveIoCanceller: removes entry, runs canceller, throws IOException.
        Method registerMethod = QuickJsNgBridge.class.getDeclaredMethod(
                "registerActiveIoCanceller", Runnable.class);
        registerMethod.setAccessible(true);
        Field mapField = QuickJsNgBridge.class.getDeclaredField("ACTIVE_IO_CANCELLERS");
        mapField.setAccessible(true);
        Map<?, ?> activeMap = (Map<?, ?>) mapField.get(null);

        AtomicInteger cancellerCalls = new AtomicInteger(0);
        AtomicReference<Throwable> registerError = new AtomicReference<>();
        AtomicReference<Boolean> entryStillPresent = new AtomicReference<>(Boolean.TRUE);
        Thread directWorker = new Thread(() -> {
            Thread.currentThread().interrupt();
            try {
                registerMethod.invoke(null, (Runnable) cancellerCalls::incrementAndGet);
            } catch (Throwable failure) {
                registerError.set(failure);
            } finally {
                entryStillPresent.set(activeMap.containsKey(Thread.currentThread()));
            }
        });
        directWorker.start();
        directWorker.join(3_000L);

        assertTrue(registerError.get() instanceof InvocationTargetException);
        Throwable cause = ((InvocationTargetException) registerError.get()).getCause();
        assertTrue("registerActiveIoCanceller must throw IOException when interrupted",
                cause instanceof IOException);
        assertTrue(cause.getMessage().contains("cancelled"));
        assertEquals("Canceller must be invoked once on pre-interrupted registration",
                1, cancellerCalls.get());
        assertFalse("Interrupted registration must not remain in ACTIVE_IO_CANCELLERS",
                entryStillPresent.get());
    }

    @Test
    public void redirectLoopChecksCancellationBeforeFollowingNextHop() throws Exception {
        AtomicInteger hop1Hits = new AtomicInteger(0);
        AtomicInteger hop2Hits = new AtomicInteger(0);
        AtomicReference<Thread> workerRef = new AtomicReference<>();

        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread serverThread = new Thread(() -> {
                while (!server.isClosed()) {
                    try (Socket client = server.accept()) {
                        BufferedReader reader = new BufferedReader(new InputStreamReader(
                                client.getInputStream(), StandardCharsets.ISO_8859_1));
                        String requestLine = reader.readLine();
                        if (requestLine == null) {
                            continue;
                        }
                        String line;
                        while ((line = reader.readLine()) != null && !line.isEmpty()) {
                            // Drain headers.
                        }
                        String path = requestLine.split(" ")[1];
                        OutputStream out = client.getOutputStream();
                        if ("/start".equals(path)) {
                            hop1Hits.incrementAndGet();
                            Thread worker = workerRef.get();
                            if (worker != null) {
                                worker.interrupt();
                            }
                            String resp = "HTTP/1.1 302 Found\r\n"
                                    + "Location: /next\r\n"
                                    + "Content-Length: 0\r\n"
                                    + "Connection: close\r\n\r\n";
                            out.write(resp.getBytes(StandardCharsets.ISO_8859_1));
                        } else {
                            hop2Hits.incrementAndGet();
                            String resp = "HTTP/1.1 200 OK\r\n"
                                    + "Content-Length: 2\r\n"
                                    + "Connection: close\r\n\r\nok";
                            out.write(resp.getBytes(StandardCharsets.ISO_8859_1));
                        }
                        out.flush();
                    } catch (IOException ignored) {
                    }
                }
            });
            serverThread.setDaemon(true);
            serverThread.start();

            AtomicReference<Throwable> error = new AtomicReference<>();
            Thread worker = new Thread(() -> {
                try {
                    QuickJsNgBridge.httpGetForScript(
                            "http://127.0.0.1:" + port + "/start", 5_000L);
                } catch (Throwable failure) {
                    error.set(failure);
                }
            });
            workerRef.set(worker);
            worker.start();
            worker.join(3_000L);

            assertEquals(1, hop1Hits.get());
            assertEquals("Cancelled redirect loop must not issue second hop", 0, hop2Hits.get());
            assertTrue(error.get() instanceof IOException);
            assertTrue(error.get().getMessage().contains("cancelled"));
        }
    }

    @Test
    public void tokenScopedCancellationDoesNotCancelNewTaskOnReusedPooledThread()
            throws Exception {
        ExecutorService singleThreadPool = Executors.newSingleThreadExecutor();
        CountDownLatch task1Done = new CountDownLatch(1);
        CountDownLatch task2Accepted = new CountDownLatch(1);
        CountDownLatch releaseServer = new CountDownLatch(1);
        CountDownLatch task2Done = new CountDownLatch(1);
        AtomicReference<Thread> pooledThreadRef = new AtomicReference<>();
        AtomicReference<Throwable> task2Error = new AtomicReference<>();
        Object token1 = new Object();
        Object token2 = new Object();

        try (ServerSocket server = new ServerSocket(0)) {
            int port = server.getLocalPort();
            Thread stallServer = new Thread(() -> {
                try (Socket client = server.accept()) {
                    task2Accepted.countDown();
                    releaseServer.await(10, TimeUnit.SECONDS);
                } catch (IOException | InterruptedException ignored) {
                }
            });
            stallServer.setDaemon(true);
            stallServer.start();

            // Task 1 finishes on the pooled thread and exits its execution scope.
            singleThreadPool.execute(() -> {
                pooledThreadRef.set(Thread.currentThread());
                QuickJsNgBridge.beginExecutionScope(token1);
                try {
                    // Simulate quick completion before a stale timeout fires.
                } finally {
                    QuickJsNgBridge.endExecutionScope(token1);
                    task1Done.countDown();
                }
            });
            assertTrue(task1Done.await(3, TimeUnit.SECONDS));

            // Task 2 reuses the exact same pooled thread with a new execution token.
            singleThreadPool.execute(() -> {
                assertEquals(pooledThreadRef.get(), Thread.currentThread());
                QuickJsNgBridge.beginExecutionScope(token2);
                try {
                    QuickJsNgBridge.httpRequestForScript(
                            "PATCH",
                            "http://127.0.0.1:" + port + "/hang",
                            (String[]) null,
                            null,
                            "",
                            30_000L);
                } catch (Throwable failure) {
                    task2Error.set(failure);
                } finally {
                    QuickJsNgBridge.endExecutionScope(token2);
                    task2Done.countDown();
                }
            });

            assertTrue("Task 2 request should be accepted",
                    task2Accepted.await(3, TimeUnit.SECONDS));

            // Stale timeout for token1 must NOT cancel task 2 running on the same pooled thread.
            QuickJsNgBridge.cancelActiveIoForThread(pooledThreadRef.get(), token1);
            QuickJsNgBridge.cancelActiveIoForExecution(token1);
            assertFalse("Stale token must not cancel new task on reused thread",
                    task2Done.await(150, TimeUnit.MILLISECONDS));

            // Matching token2 cancels task 2 promptly.
            QuickJsNgBridge.cancelActiveIoForExecution(token2);
            assertTrue("Matching token must unblock active IO promptly",
                    task2Done.await(3, TimeUnit.SECONDS));
            assertTrue("Cancelled task 2 should fail with IOException",
                    task2Error.get() instanceof IOException);
        } finally {
            releaseServer.countDown();
            singleThreadPool.shutdownNow();
        }
    }
}
