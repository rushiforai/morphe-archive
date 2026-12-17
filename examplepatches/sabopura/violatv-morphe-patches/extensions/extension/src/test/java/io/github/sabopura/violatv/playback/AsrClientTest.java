package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.IBinder;
import android.os.Parcel;
import android.os.ParcelFileDescriptor;
import android.os.RemoteException;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileDescriptor;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

public class AsrClientTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private Function<Parcel, ParcelFileDescriptor> savedReader;
    private Function<ParcelFileDescriptor, OutputStream> savedPipeOut;
    private CloudAsr.HttpOpener savedHttp;

    @Before
    public void setUp() {
        savedReader = AsrClient.pfdReader;
        savedPipeOut = AsrClient.pipeOutput;
        savedHttp = CloudAsr.httpOpener;
    }

    @After
    public void tearDown() {
        AsrClient.pfdReader = savedReader;
        AsrClient.pipeOutput = savedPipeOut;
        CloudAsr.httpOpener = savedHttp;
    }

    private static boolean invokeOnTransact(Object binder, int code, Parcel data, Parcel reply) {
        try {
            java.lang.reflect.Method m = binder.getClass().getDeclaredMethod(
                    "onTransact", int.class, Parcel.class, Parcel.class, int.class);
            m.setAccessible(true);
            return (Boolean) m.invoke(binder, code, data, reply, 0);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void callbackBinderDispatchesAllTransactions() throws RemoteException {
        List<String> events = new ArrayList<>();
        AsrClient client = new AsrClient(new AsrClient.Listener() {
            @Override public void onConnected() { events.add("connected"); }
            @Override public void onDisconnected() { events.add("disconnected"); }
            @Override public void onStateChanged(int state, String detail) { events.add("state:" + state + ":" + detail); }
            @Override public void onCaption(String text, boolean isFinal, long seq) { events.add("cap:" + text + ":" + isFinal + ":" + seq); }
            @Override public void onRecapResult(String text, long durationMs, String error) { events.add("recap:" + text + ":" + durationMs + ":" + error); }
        });

        Parcel stateP = mock(Parcel.class);
        when(stateP.readInt()).thenReturn(LocalAsrService.STATE_RUNNING);
        when(stateP.readString()).thenReturn("ok");
        assertTrue(invokeOnTransact(client.callbackBinder, LocalAsrService.CB_ON_STATE, stateP, null));

        Parcel capP = mock(Parcel.class);
        when(capP.readString()).thenReturn("Hello");
        when(capP.readInt()).thenReturn(1);
        when(capP.readLong()).thenReturn(7L);
        assertTrue(invokeOnTransact(client.callbackBinder, LocalAsrService.CB_ON_CAPTION, capP, null));

        Parcel recapP = mock(Parcel.class);
        when(recapP.readString()).thenReturn("Recap", "");
        when(recapP.readLong()).thenReturn(30_000L);
        assertTrue(invokeOnTransact(client.callbackBinder, LocalAsrService.CB_ON_RECAP, recapP, null));

        invokeOnTransact(client.callbackBinder, 999, mock(Parcel.class), null);

        assertEquals("state:2:ok", events.get(0));
        assertEquals("cap:Hello:true:7", events.get(1));
        assertEquals("recap:Recap:30000:", events.get(2));
    }

    @Test
    public void bindLocalSessionPipeDrainErrorsAndCloudCallbacksWork() throws Exception {
        List<String> events = Collections.synchronizedList(new ArrayList<>());
        CountDownLatch cloudCapLatch = new CountDownLatch(1);
        CountDownLatch cloudRecapLatch = new CountDownLatch(1);
        AsrClient client = new AsrClient(new AsrClient.Listener() {
            @Override public void onConnected() { events.add("connected"); }
            @Override public void onDisconnected() { events.add("disconnected"); }
            @Override public void onStateChanged(int state, String detail) { events.add("state:" + state + ":" + detail); }
            @Override public void onCaption(String text, boolean isFinal, long seq) {
                events.add("cap:" + text);
                cloudCapLatch.countDown();
            }
            @Override public void onRecapResult(String text, long durationMs, String error) {
                events.add("recap:" + text + ":" + error);
                cloudRecapLatch.countDown();
            }
        });

        // Exercise default pfdReader (CREATOR is null in JVM stub) & openPipeOutput with FileDescriptor.out
        try { savedReader.apply(mock(Parcel.class)); } catch (NullPointerException ignored) {}
        ParcelFileDescriptor realFdPfd = mock(ParcelFileDescriptor.class);
        when(realFdPfd.getFileDescriptor()).thenReturn(FileDescriptor.out);
        assertNotNull(AsrClient.openPipeOutput(realFdPfd));

        // Exercise waitLocked interrupted branch
        Object mon = new Object();
        Thread.currentThread().interrupt();
        synchronized (mon) {
            assertFalse(AsrClient.waitLocked(mon, 50L));
        }

        assertFalse(client.bindLocal(null));
        assertFalse(client.isConnected());
        assertFalse(client.isSessionOpen());

        Context ctx = mock(Context.class);
        when(ctx.getApplicationContext()).thenReturn(ctx);
        when(ctx.bindService(any(Intent.class), any(ServiceConnection.class), anyInt())).thenReturn(true);
        assertTrue(client.bindLocal(ctx));
        assertTrue(client.bindLocal(ctx));

        ArgumentCaptor<ServiceConnection> connCap = ArgumentCaptor.forClass(ServiceConnection.class);
        verify(ctx).bindService(any(Intent.class), connCap.capture(), anyInt());

        IBinder remote = mock(IBinder.class);
        when(remote.transact(anyInt(), any(Parcel.class), any(Parcel.class), eq(0))).thenReturn(true);
        connCap.getValue().onServiceConnected(mock(ComponentName.class), remote);
        assertTrue(client.isConnected());

        File model = temp.newFile("m.gguf");
        ParcelFileDescriptor pfd = mock(ParcelFileDescriptor.class);
        CountDownLatch pipeOpened = new CountDownLatch(1);
        CountDownLatch wrote = new CountDownLatch(1);
        ByteArrayOutputStream sink = new ByteArrayOutputStream() {
            @Override public synchronized void write(byte[] b, int off, int len) {
                super.write(b, off, len);
                wrote.countDown();
            }
        };
        AsrClient.pfdReader = r -> pfd;
        AsrClient.pipeOutput = p -> {
            pipeOpened.countDown();
            return sink;
        };

        try (MockedStatic<Parcel> parcelStatic = mockStatic(Parcel.class)) {
            Parcel dataP = mock(Parcel.class);
            Parcel replyP = mock(Parcel.class);
            parcelStatic.when(Parcel::obtain).thenAnswer(i -> new Parcel[]{dataP, replyP}[0]);
            // Return alternating dataP / replyP
            int[] idx = {0};
            parcelStatic.when(Parcel::obtain).thenAnswer(i -> (idx[0]++ % 2 == 0) ? dataP : replyP);

            // 1. Successful startLocalSession -> starts pipe writer thread + empty-queue wait + updateConfig + resetStream + clean stopSession
            when(replyP.readInt()).thenReturn(1);
            assertTrue(client.startLocalSession(model, 4, "en", true, false));
            assertTrue(pipeOpened.await(3, TimeUnit.SECONDS));
            Thread.sleep(30);
            assertTrue(client.isSessionOpen());
            client.updateConfig("ja", false, true);
            client.resetStream();
            for (int i = 0; i < AsrClient.MAX_QUEUE + 4; i++) {
                client.offerPcm(new byte[]{1, 2, 3, 4});
            }
            assertTrue(wrote.await(3, TimeUnit.SECONDS));
            client.stopSession(); // exercises normal non-throwing pfd.close()

            // 2. Pipe IOException in drainPipe & pfd.close() IOException in stopPipe
            CountDownLatch ioErr = new CountDownLatch(1);
            AsrClient.pipeOutput = p -> new OutputStream() {
                @Override public void write(int b) throws IOException {
                    ioErr.countDown();
                    throw new IOException("broken pipe");
                }
                @Override public void write(byte[] b, int off, int len) throws IOException {
                    ioErr.countDown();
                    throw new IOException("broken pipe");
                }
            };
            doThrow(new IOException("close fail")).when(pfd).close();
            assertTrue(client.startLocalSession(model, 4, "en", true, false));
            client.offerPcm(new byte[]{5, 6});
            assertTrue(ioErr.await(3, TimeUnit.SECONDS));
            Thread.sleep(30);
            client.stopSession();

            // 3. updateConfig and sendSimple catching RemoteException
            when(remote.transact(anyInt(), any(), any(), eq(0))).thenThrow(new RemoteException("err"));
            client.updateConfig("ja", false, true);
            assertFalse(client.requestRecap30s());
            assertFalse(client.startLocalSession(model, 4, "en", true, false));

            // 4. Null/missing model and transact==false / reply==0
            org.mockito.Mockito.doReturn(true).when(remote).transact(anyInt(), any(), any(), eq(0));
            when(replyP.readInt()).thenReturn(0);
            assertFalse(client.startLocalSession(model, 4, "en", true, false));
            assertFalse(client.startLocalSession(null, 4, "en", true, false));
            org.mockito.Mockito.doReturn(false).when(remote).transact(eq(LocalAsrService.TX_START_SESSION), any(), any(), eq(0));
            assertFalse(client.startLocalSession(model, 4, "en", true, false));

            // Normal unbind (non-throwing) then re-bind + throwing unbind
            client.release();
        }
        assertTrue(client.bindLocal(ctx));
        connCap.getValue().onServiceDisconnected(mock(ComponentName.class));
        doThrow(new IllegalArgumentException("already unbound")).when(ctx).unbindService(any());
        client.release();

        // Cloud dispatch: exercise CloudAsr.Callback onCaption + onRecap
        HttpURLConnection ok = mock(HttpURLConnection.class);
        when(ok.getOutputStream()).thenAnswer(i -> new ByteArrayOutputStream());
        when(ok.getResponseCode()).thenReturn(200);
        when(ok.getInputStream()).thenAnswer(i -> new ByteArrayInputStream(
                "{\"text\":\"Cloud hello\"}".getBytes(StandardCharsets.UTF_8)));
        CloudAsr.httpOpener = u -> ok;

        assertFalse(client.startCloud(AsrClient.SVC_OPENAI, "", "en"));
        assertTrue(client.startCloud(AsrClient.SVC_OPENAI, "sk-key", "en"));
        assertTrue(client.isConnected());
        assertTrue(client.isSessionOpen());
        client.updateConfig("ja", true, false);
        client.requestRecap30s();
        assertTrue(cloudRecapLatch.await(3, TimeUnit.SECONDS));

        // Feed 1s tone + 1s silence to trigger OpenAI onCaption callback
        byte[] tone = new byte[AudioChunker.SAMPLE_RATE * 2];
        for (int i = 0; i < AudioChunker.SAMPLE_RATE; i++) {
            int s = (int) (8000 * Math.sin(2.0 * Math.PI * 440.0 * i / AudioChunker.SAMPLE_RATE));
            tone[i * 2] = (byte) (s & 0xFF);
            tone[i * 2 + 1] = (byte) ((s >> 8) & 0xFF);
        }
        client.offerPcm(tone);
        client.offerPcm(new byte[AudioChunker.SAMPLE_RATE * 2]);
        assertTrue(cloudCapLatch.await(3, TimeUnit.SECONDS));
        client.resetStream();
        client.release();
    }
}
