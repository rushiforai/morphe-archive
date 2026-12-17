/*
 * Copyright (C) 2026 lavin33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04
 * Written by lavin33, 2026-12-04
 */

package app.morphe.extension.music.patches.casting;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.InetAddress;
import java.net.Proxy;
import java.net.Socket;
import java.net.SocketAddress;
import java.net.SocketException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import javax.net.SocketFactory;

import rvx.http.okhttp3.Call;
import rvx.http.okhttp3.EventListener;
import rvx.http.okhttp3.OkHttpClient;

public class SonosDiscoveryCancellationTest {
    @Test
    public void closingDiscoveryCancelsTcpConnectsWithoutInterruptingWorkersOrStartingQueuedDescriptions()
            throws InterruptedException {
        // One address probe plus all four description workers wait for OkHttp's Fast Fallback TCP tasks.
        int concurrentCalls = 5;
        BlockingSocketFactory sockets = new BlockingSocketFactory(concurrentCalls);
        AtomicInteger callsStarted = new AtomicInteger();
        OkHttpClient client = new OkHttpClient.Builder()
                .proxy(Proxy.NO_PROXY)
                .fastFallback(true)
                .socketFactory(sockets)
                .eventListener(new EventListener() {
                    @Override
                    public void callStart(Call call) {
                        callsStarted.incrementAndGet();
                    }
                })
                .build();
        SonosDiscovery.Search search = new SonosDiscovery.Search();
        AtomicReference<Throwable> workerFailure = new AtomicReference<>();
        CountDownLatch workersExited = new CountDownLatch(concurrentCalls);
        ThreadFactory observeWorkerExit = worker -> new Thread(() -> {
            try {
                worker.run();
            } catch (Throwable failure) {
                // Capture what would be an AndroidRuntime fatal exception on a discovery worker.
                workerFailure.compareAndSet(null, failure);
            } finally {
                workersExited.countDown();
            }
        }, "Sonos cancellation test worker");
        search.probes.setThreadFactory(observeWorkerExit);
        search.fetches.setThreadFactory(observeWorkerExit);

        try {
            search.probes.execute(() -> search.fetch(client, location(0), false));
            for (int index = 1; index < concurrentCalls; index++) {
                search.enqueueDescription(client, location(index));
            }
            assertTrue("Discovery attempts should be waiting for TCP", sockets.connecting.await(5, TimeUnit.SECONDS));
            search.enqueueDescription(client, location(concurrentCalls));

            search.close();
            search.enqueueDescription(client, location(concurrentCalls + 1));

            assertTrue("Cancel should close the sockets waiting for TCP", sockets.canceled.await(5, TimeUnit.SECONDS));
            assertTrue("Discovery workers should exit after cancellation", workersExited.await(5, TimeUnit.SECONDS));
            assertNull("Cancellation must not escape Call.execute() as a worker failure", workerFailure.get());
            assertEquals("Queued and late descriptions must not start", concurrentCalls, callsStarted.get());
        } finally {
            search.close();
        }
    }

    private static URI location(int device) {
        return URI.create("http://127.0.0.1:1400/device/" + device);
    }

    /** Holds the actual OkHttp connection attempts in TCP connect until Call.cancel() closes the sockets. */
    private static final class BlockingSocketFactory extends SocketFactory {
        final CountDownLatch connecting;
        final CountDownLatch canceled;

        BlockingSocketFactory(int sockets) {
            connecting = new CountDownLatch(sockets);
            canceled = new CountDownLatch(sockets);
        }

        @Override
        public Socket createSocket() {
            return new Socket() {
                private final CountDownLatch closed = new CountDownLatch(1);

                @Override
                public void connect(SocketAddress address, int timeout) throws IOException {
                    connecting.countDown();
                    try {
                        if (!closed.await(15, TimeUnit.SECONDS)) {
                            throw new SocketTimeoutException("Test did not cancel the pending TCP connection");
                        }
                    } catch (InterruptedException ex) {
                        Thread.currentThread().interrupt();
                        throw new InterruptedIOException("Test TCP worker was interrupted");
                    }
                    canceled.countDown();
                    throw new SocketException("Closed");
                }

                @Override
                public void close() throws IOException {
                    closed.countDown();
                    super.close();
                }
            };
        }

        @Override
        public Socket createSocket(String host, int port) {
            throw new AssertionError("The caller must create an unconnected socket");
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress local, int localPort) {
            throw new AssertionError("The caller must create an unconnected socket");
        }

        @Override
        public Socket createSocket(InetAddress host, int port) {
            throw new AssertionError("The caller must create an unconnected socket");
        }

        @Override
        public Socket createSocket(InetAddress host, int port, InetAddress local, int localPort) {
            throw new AssertionError("The caller must create an unconnected socket");
        }
    }
}
