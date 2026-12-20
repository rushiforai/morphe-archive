package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Intent;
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
import java.io.File;
import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.function.Supplier;

public class LocalAsrServiceTest {
    @Rule
    public TemporaryFolder temp = new TemporaryFolder();

    private java.util.function.Consumer<String> savedLoader;
    private LocalAsrEngine.OpenFn savedOpen;
    private LocalAsrEngine.AbortFn savedAbort;
    private LocalAsrEngine.TranscribeFn savedTranscribe;
    private LocalAsrEngine.CloseFn savedClose;
    private LocalAsrEngine.VersionFn savedVersion;
    private LocalAsrEngine.VadOpenFn savedVadOpen;
    private LocalAsrEngine.VadFeedFn savedVadFeed;
    private LocalAsrEngine.VadResetFn savedVadReset;
    private LocalAsrEngine.VadCloseFn savedVadClose;
    private Function<ParcelFileDescriptor, InputStream> savedPipe;
    private Supplier<Parcel> savedParcel;
    private LocalAsrEngine.OpenFn openMock;
    private LocalAsrEngine.AbortFn abortMock;
    private LocalAsrEngine.TranscribeFn trMock;
    private LocalAsrEngine.CloseFn closeMock;
    private LocalAsrEngine.VadOpenFn vadOpenMock;
    private LocalAsrEngine.VadFeedFn vadFeedMock;
    private LocalAsrEngine.VadResetFn vadResetMock;
    private LocalAsrEngine.VadCloseFn vadCloseMock;

    @Before
    public void setUp() {
        savedLoader = LocalAsrEngine.libLoader;
        savedOpen = LocalAsrEngine.openFn;
        savedAbort = LocalAsrEngine.abortFn;
        savedTranscribe = LocalAsrEngine.transcribeFn;
        savedClose = LocalAsrEngine.closeFn;
        savedVersion = LocalAsrEngine.versionFn;
        savedVadOpen = LocalAsrEngine.vadOpenFn;
        savedVadFeed = LocalAsrEngine.vadFeedFn;
        savedVadReset = LocalAsrEngine.vadResetFn;
        savedVadClose = LocalAsrEngine.vadCloseFn;
        savedPipe = LocalAsrService.pipeInput;
        savedParcel = LocalAsrService.parcelObtain;
        openMock = mock(LocalAsrEngine.OpenFn.class);
        abortMock = mock(LocalAsrEngine.AbortFn.class);
        trMock = mock(LocalAsrEngine.TranscribeFn.class);
        closeMock = mock(LocalAsrEngine.CloseFn.class);
        vadOpenMock = mock(LocalAsrEngine.VadOpenFn.class);
        vadFeedMock = mock(LocalAsrEngine.VadFeedFn.class);
        vadResetMock = mock(LocalAsrEngine.VadResetFn.class);
        vadCloseMock = mock(LocalAsrEngine.VadCloseFn.class);
        LocalAsrEngine.libLoader = name -> {};
        LocalAsrEngine.versionFn = () -> "0.6.0-test";
        LocalAsrEngine.openFn = openMock;
        LocalAsrEngine.abortFn = abortMock;
        LocalAsrEngine.transcribeFn = trMock;
        LocalAsrEngine.closeFn = closeMock;
        LocalAsrEngine.vadOpenFn = vadOpenMock;
        LocalAsrEngine.vadFeedFn = vadFeedMock;
        LocalAsrEngine.vadResetFn = vadResetMock;
        LocalAsrEngine.vadCloseFn = vadCloseMock;
        LocalAsrEngine.libLoaded = false;
        LocalAsrEngine.close();
        LocalAsrService.parcelObtain = () -> mock(Parcel.class);
    }

    @After
    public void tearDown() {
        LocalAsrEngine.close();
        LocalAsrEngine.libLoaded = false;
        LocalAsrEngine.libLoader = savedLoader;
        LocalAsrEngine.openFn = savedOpen;
        LocalAsrEngine.abortFn = savedAbort;
        LocalAsrEngine.transcribeFn = savedTranscribe;
        LocalAsrEngine.closeFn = savedClose;
        LocalAsrEngine.versionFn = savedVersion;
        LocalAsrEngine.vadOpenFn = savedVadOpen;
        LocalAsrEngine.vadFeedFn = savedVadFeed;
        LocalAsrEngine.vadResetFn = savedVadReset;
        LocalAsrEngine.vadCloseFn = savedVadClose;
        LocalAsrService.pipeInput = savedPipe;
        LocalAsrService.parcelObtain = savedParcel;
    }

    private static byte[] tonePcm16(float seconds, float amp) {
        int n = (int) (AudioChunker.SAMPLE_RATE * seconds);
        byte[] out = new byte[n * 2];
        for (int i = 0; i < n; i++) {
            float v = (float) (amp * Math.sin(2.0 * Math.PI * 440.0 * i / AudioChunker.SAMPLE_RATE));
            int s = Math.max(-32768, Math.min(32767, Math.round(v * 32767f)));
            out[i * 2] = (byte) (s & 0xFF);
            out[i * 2 + 1] = (byte) ((s >> 8) & 0xFF);
        }
        return out;
    }

    private static boolean invokeOnTransact(IBinder binder, int code, Parcel data, Parcel reply) {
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
    public void serviceProcessesPartialsFinalsVadRecapAndShutdown() throws Exception {
        // Exercise openPipeInput directly with FileDescriptor.in
        ParcelFileDescriptor inPfd = mock(ParcelFileDescriptor.class);
        when(inPfd.getFileDescriptor()).thenReturn(FileDescriptor.in);
        assertNotNull(LocalAsrService.openPipeInput(inPfd));

        LocalAsrService service = new LocalAsrService();
        IBinder binder = service.onBind(mock(Intent.class));
        assertNotNull(binder);

        File modelDir = temp.newFolder("models");
        File model = new File(modelDir, "cohere.gguf");
        try (FileOutputStream fos = new FileOutputStream(model)) {
            fos.write(1);
        }
        // Start without VAD file first so fallback (-2.0f) runs, then add silero-vad-v6.2-F32.gguf mid-session!
        assertEquals(-2.0f, service.detectSpeech(new float[320], 0, 320), 0.001f);

        CountDownLatch captionLatch = new CountDownLatch(2); // partial + final
        CountDownLatch recapEmptyLatch = new CountDownLatch(1);
        CountDownLatch recapAudioLatch = new CountDownLatch(1);
        int[] recapCalls = {0};

        when(openMock.open(anyString(), anyInt())).thenReturn(11L);
        when(vadOpenMock.open(anyString())).thenReturn(77L);
        AtomicInteger vadCalls = new AtomicInteger();
        when(vadFeedMock.feed(anyLong(), any(float[].class), anyInt(), anyInt())).thenAnswer(inv -> {
            vadCalls.incrementAndGet();
            float[] arr = inv.getArgument(1);
            // Return high speech prob for non-zero signal, 0.01f for silence
            return Math.abs(arr[10]) > 0.001f ? 0.90f : 0.01f;
        });
        when(trMock.transcribe(anyLong(), any(float[].class), any(), anyBoolean())).thenReturn("Transcribed speech.");

        IBinder cb = mock(IBinder.class);
        doAnswer(inv -> {
            int code = inv.getArgument(0);
            if (code == LocalAsrService.CB_ON_CAPTION) captionLatch.countDown();
            if (code == LocalAsrService.CB_ON_RECAP) {
                if (++recapCalls[0] == 1) recapEmptyLatch.countDown();
                else recapAudioLatch.countDown();
            }
            return true;
        }).when(cb).transact(anyInt(), any(Parcel.class), any(), anyInt());

        ParcelFileDescriptor readEnd = mock(ParcelFileDescriptor.class);
        ParcelFileDescriptor writeEnd = mock(ParcelFileDescriptor.class);
        PipedOutputStream pipeOut = new PipedOutputStream();
        PipedInputStream pipeIn = new PipedInputStream(pipeOut, 262144);
        LocalAsrService.pipeInput = pfd -> pipeIn;

        try (MockedStatic<ParcelFileDescriptor> pfdStatic = mockStatic(ParcelFileDescriptor.class)) {
            pfdStatic.when(ParcelFileDescriptor::createPipe).thenReturn(new ParcelFileDescriptor[]{readEnd, writeEnd});

            // 1. TX_START_SESSION with null & missing model -> STATE_NO_MODEL
            Parcel dataNull = mock(Parcel.class);
            when(dataNull.readString()).thenReturn(null, "en");
            when(dataNull.readInt()).thenReturn(4, 1, 0);
            when(dataNull.readStrongBinder()).thenReturn(cb);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, dataNull, mock(Parcel.class)));

            Parcel dataMissing = mock(Parcel.class);
            when(dataMissing.readString()).thenReturn(new File(temp.getRoot(), "nope.gguf").getAbsolutePath(), "en");
            when(dataMissing.readInt()).thenReturn(4, 1, 0);
            when(dataMissing.readStrongBinder()).thenReturn(cb);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, dataMissing, mock(Parcel.class)));

            // 2. TX_START_SESSION with valid model + emitPartials=true
            Parcel dataStart = mock(Parcel.class);
            when(dataStart.readString()).thenReturn(model.getAbsolutePath(), "en");
            when(dataStart.readInt()).thenReturn(4, 1, 1);
            when(dataStart.readStrongBinder()).thenReturn(cb);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, dataStart, mock(Parcel.class)));

            // 3. Recap BEFORE any audio -> NO_AUDIO
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_REQUEST_RECAP, mock(Parcel.class), mock(Parcel.class)));
            assertTrue(recapEmptyLatch.await(5, TimeUnit.SECONDS));

            // 3b. Drop silero-vad-v6.2-F32.gguf into modelsDir mid-session -> detectSpeech hot-loads VAD!
            File vadFile = new File(modelDir, AsrModels.VAD.fileName);
            try (FileOutputStream fos = new FileOutputStream(vadFile)) {
                fos.write(1);
            }

            // 4. Feed 2.0s speech (emits partial!) then 1.0s silence (emits final!)
            pipeOut.write(tonePcm16(2.0f, 0.25f));
            pipeOut.flush();
            Thread.sleep(150);
            pipeOut.write(new byte[AudioChunker.SAMPLE_RATE * 2]);
            pipeOut.flush();
            assertTrue(captionLatch.await(5, TimeUnit.SECONDS));
            assertTrue("Silero VAD must be invoked during streaming audio", vadCalls.get() > 0);

            // 5. TX_UPDATE_CONFIG (blank, null, and explicit lang + true/false clean & partials)
            Parcel dataCfg = mock(Parcel.class);
            when(dataCfg.readString()).thenReturn("");
            when(dataCfg.readInt()).thenReturn(0, 0);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_UPDATE_CONFIG, dataCfg, mock(Parcel.class)));
            Parcel dataCfg2 = mock(Parcel.class);
            when(dataCfg2.readString()).thenReturn("ja");
            when(dataCfg2.readInt()).thenReturn(1, 1);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_UPDATE_CONFIG, dataCfg2, mock(Parcel.class)));
            Parcel dataCfg3 = mock(Parcel.class);
            when(dataCfg3.readString()).thenReturn((String) null);
            when(dataCfg3.readInt()).thenReturn(1, 0);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_UPDATE_CONFIG, dataCfg3, mock(Parcel.class)));

            // 6. Close engine so runRecap exercises self-healing ensureOpen + recap with valid text & null ENGINE_ERROR
            CountDownLatch recapOkLatch = new CountDownLatch(1);
            doAnswer(inv -> {
                int code = inv.getArgument(0);
                if (code == LocalAsrService.CB_ON_RECAP) {
                    int n = ++recapCalls[0];
                    if (n == 1) recapEmptyLatch.countDown();
                    else if (n == 2) recapOkLatch.countDown();
                    else recapAudioLatch.countDown();
                }
                return true;
            }).when(cb).transact(anyInt(), any(Parcel.class), any(), anyInt());
            LocalAsrEngine.close();
            when(trMock.transcribe(anyLong(), any(float[].class), any(), anyBoolean())).thenReturn("Valid recap");
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_REQUEST_RECAP, mock(Parcel.class), mock(Parcel.class)));
            assertTrue(recapOkLatch.await(5, TimeUnit.SECONDS));

            when(trMock.transcribe(anyLong(), any(float[].class), any(), anyBoolean())).thenReturn(null);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_REQUEST_RECAP, mock(Parcel.class), mock(Parcel.class)));
            assertTrue(recapAudioLatch.await(5, TimeUnit.SECONDS));
            when(trMock.transcribe(anyLong(), any(float[].class), any(), anyBoolean())).thenReturn("[Music]");

            // Exercise unloadIfIdle while sessionActive is true (no-op)
            service.idleUnload.run();
            service.unloadIfIdle();

            // 7. Open VAD again and verify TX_RESET_STREAM resets VAD state, and starting a new session
            // while VAD is already loaded for the same path does NOT re-call openVad/reset mid-stream in worker!
            LocalAsrEngine.openVad(vadFile);
            org.mockito.Mockito.clearInvocations(vadOpenMock, vadResetMock);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_RESET_STREAM, mock(Parcel.class), mock(Parcel.class)));
            verify(vadResetMock, org.mockito.Mockito.times(1)).reset(77L);

            org.mockito.Mockito.clearInvocations(vadOpenMock, vadResetMock);
            CountDownLatch workerOpenGate = new CountDownLatch(1);
            CountDownLatch releaseWorkerOpen = new CountDownLatch(1);
            LocalAsrEngine.close(); // close ASR + VAD, then pre-load VAD for vadFile to simulate kept VAD across session
            LocalAsrEngine.openVad(vadFile);
            org.mockito.Mockito.clearInvocations(vadOpenMock, vadResetMock);
            when(openMock.open(anyString(), anyInt())).thenAnswer(inv -> {
                workerOpenGate.countDown();
                releaseWorkerOpen.await(3, TimeUnit.SECONDS);
                return 11L;
            });
            PipedOutputStream pipeOut2 = new PipedOutputStream();
            PipedInputStream pipeIn2 = new PipedInputStream(pipeOut2, 65536);
            LocalAsrService.pipeInput = pfd -> pipeIn2;
            Parcel dataRestart = mock(Parcel.class);
            when(dataRestart.readString()).thenReturn(model.getAbsolutePath(), "en");
            when(dataRestart.readInt()).thenReturn(4, 1, 0);
            when(dataRestart.readStrongBinder()).thenReturn(cb);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, dataRestart, mock(Parcel.class)));
            assertTrue(workerOpenGate.await(3, TimeUnit.SECONDS));
            // startSession reset VAD exactly once BEFORE reader started
            verify(vadResetMock, org.mockito.Mockito.times(1)).reset(77L);
            // Reader feeds live audio while worker is still inside ensureOpen
            pipeOut2.write(tonePcm16(0.2f, 0.25f));
            pipeOut2.flush();
            Thread.sleep(60);
            // Worker finishes ensureOpen and calls tryOpenVad -> must NOT call openVad or reset Silero LSTM mid-stream!
            releaseWorkerOpen.countDown();
            Thread.sleep(80);
            verify(vadOpenMock, org.mockito.Mockito.never()).open(anyString());
            verify(vadResetMock, org.mockito.Mockito.times(1)).reset(77L);
            when(openMock.open(anyString(), anyInt())).thenReturn(11L);
            pipeOut2.close();

            // 8. Exercise DeathRecipient + throwing unlinkToDeath & readPipe.close
            ArgumentCaptor<IBinder.DeathRecipient> drCap = ArgumentCaptor.forClass(IBinder.DeathRecipient.class);
            verify(cb, org.mockito.Mockito.atLeastOnce()).linkToDeath(drCap.capture(), anyInt());
            doThrow(new RuntimeException("unlink err")).when(cb).unlinkToDeath(any(), anyInt());
            doThrow(new IOException("close err")).when(readEnd).close();
            pipeOut.close();
            Thread.sleep(80);
            drCap.getValue().binderDied();

            // 8b. Also exercise TX_STOP_SESSION explicitly
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_STOP_SESSION, mock(Parcel.class), mock(Parcel.class)));

            // 9. Trigger idleUnload when inactive
            service.idleUnload.run();
            Thread.sleep(120);
            verify(closeMock, org.mockito.Mockito.atLeastOnce()).close(11L);

            assertFalse(service.onUnbind(mock(Intent.class)));
            service.onDestroy();
        }
    }

    @Test
    public void handlesQueueOverflowPartialAbortsAndErrors() throws Exception {
        LocalAsrService service = new LocalAsrService();
        IBinder binder = service.onBind(mock(Intent.class));
        File model = temp.newFile("bad.gguf");

        when(openMock.open(anyString(), anyInt())).thenReturn(0L);

        // 1. linkToDeath throws RemoteException -> startSession returns null
        IBinder deadCb = mock(IBinder.class);
        doThrow(new RemoteException("dead")).when(deadCb).linkToDeath(any(), anyInt());
        Parcel dDead = mock(Parcel.class);
        when(dDead.readString()).thenReturn(model.getAbsolutePath(), "en");
        when(dDead.readInt()).thenReturn(4, 1, 0);
        when(dDead.readStrongBinder()).thenReturn(deadCb);
        assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, dDead, mock(Parcel.class)));

        // 2. Callback transact throws RemoteException -> sendState/sendCaption/sendRecap catch cleanly
        IBinder throwCb = mock(IBinder.class);
        doThrow(new RemoteException("oneway fail")).when(throwCb).transact(anyInt(), any(), any(), anyInt());

        try (MockedStatic<ParcelFileDescriptor> pfdStatic = mockStatic(ParcelFileDescriptor.class)) {
            // 1. TX_START_SESSION with null callback & clean=0 exercises cb==null branches in sendState/sendCaption/runRecap
            org.mockito.Mockito.doReturn(21L).when(openMock).open(anyString(), anyInt());
            when(trMock.transcribe(anyLong(), any(float[].class), any(), anyBoolean())).thenReturn("no-cb-caption");
            ParcelFileDescriptor r0 = mock(ParcelFileDescriptor.class);
            ParcelFileDescriptor w0 = mock(ParcelFileDescriptor.class);
            pfdStatic.when(ParcelFileDescriptor::createPipe).thenReturn(new ParcelFileDescriptor[]{r0, w0});
            byte[] oneSpeech = new byte[tonePcm16(0.7f, 0.25f).length + AudioChunker.SAMPLE_RATE * 2];
            byte[] sp0 = tonePcm16(0.7f, 0.25f);
            System.arraycopy(sp0, 0, oneSpeech, 0, sp0.length);
            LocalAsrService.pipeInput = pfd -> new ByteArrayInputStream(oneSpeech);
            Parcel dataNoCb = mock(Parcel.class);
            when(dataNoCb.readString()).thenReturn(model.getAbsolutePath(), "en");
            when(dataNoCb.readInt()).thenReturn(4, 0, 0);
            when(dataNoCb.readStrongBinder()).thenReturn(null);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, dataNoCb, mock(Parcel.class)));
            Thread.sleep(100);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_REQUEST_RECAP, mock(Parcel.class), mock(Parcel.class)));
            Thread.sleep(100);

            // Second service active while first runs unloadIfIdle covers GLOBAL_ACTIVE > 0 branch
            LocalAsrService idleSvc = new LocalAsrService();
            idleSvc.unloadIfIdle();
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_STOP_SESSION, mock(Parcel.class), mock(Parcel.class)));

            // Same data3 with throwCb also exercises sendCaption catch(Throwable) when non-empty caption is produced
            LocalAsrService.pipeInput = pfd -> new ByteArrayInputStream(oneSpeech);
            Parcel dataThrowCap = mock(Parcel.class);
            when(dataThrowCap.readString()).thenReturn(model.getAbsolutePath(), "en");
            when(dataThrowCap.readInt()).thenReturn(4, 1, 0);
            when(dataThrowCap.readStrongBinder()).thenReturn(throwCb);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, dataThrowCap, mock(Parcel.class)));
            Thread.sleep(120);

            // Session stopped during ensureOpen covers sessionGen.get() != myGen early return in worker
            LocalAsrEngine.close();
            when(openMock.open(anyString(), anyInt())).thenAnswer(inv -> {
                invokeOnTransact(binder, LocalAsrService.TX_STOP_SESSION, mock(Parcel.class), mock(Parcel.class));
                return 31L;
            });
            LocalAsrService.pipeInput = pfd -> new ByteArrayInputStream(new byte[0]);
            Parcel dataRace = mock(Parcel.class);
            when(dataRace.readString()).thenReturn(model.getAbsolutePath(), "en");
            when(dataRace.readInt()).thenReturn(4, 1, 0);
            when(dataRace.readStrongBinder()).thenReturn(throwCb);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, dataRace, mock(Parcel.class)));
            Thread.sleep(100);
            LocalAsrEngine.close();
            when(openMock.open(anyString(), anyInt())).thenReturn(0L);

            // createPipe throws IOException
            pfdStatic.when(ParcelFileDescriptor::createPipe).thenThrow(new IOException("pipe full"));
            Parcel data = mock(Parcel.class);
            when(data.readString()).thenReturn(model.getAbsolutePath(), "");
            when(data.readInt()).thenReturn(0, 1, 0);
            when(data.readStrongBinder()).thenReturn(throwCb);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, data, mock(Parcel.class)));

            // Worker ensureOpen returns false (openMock returns 0L) -> STATE_ERROR
            ParcelFileDescriptor r = mock(ParcelFileDescriptor.class);
            ParcelFileDescriptor w = mock(ParcelFileDescriptor.class);
            pfdStatic.when(ParcelFileDescriptor::createPipe).thenReturn(new ParcelFileDescriptor[]{r, w});
            LocalAsrService.pipeInput = pfd -> new ByteArrayInputStream(new byte[0]);
            Parcel dataZero = mock(Parcel.class);
            when(dataZero.readString()).thenReturn(model.getAbsolutePath(), "en");
            when(dataZero.readInt()).thenReturn(4, 1, 0);
            when(dataZero.readStrongBinder()).thenReturn(throwCb);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, dataZero, mock(Parcel.class)));
            Thread.sleep(120);

            // Worker catches runtime error from LocalAsrEngine.ensureOpen & reader catches IOException
            LocalAsrService.pipeInput = pfd -> new InputStream() {
                @Override public int read() throws IOException { throw new IOException("broken"); }
            };
            when(openMock.open(anyString(), anyInt())).thenThrow(new RuntimeException("worker boom"));

            Parcel data2 = mock(Parcel.class);
            when(data2.readString()).thenReturn(model.getAbsolutePath(), "en");
            when(data2.readInt()).thenReturn(4, 1, 0);
            when(data2.readStrongBinder()).thenReturn(throwCb);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, data2, mock(Parcel.class)));
            Thread.sleep(150);

            // Slow partial decode + 4 rapid utterances exercises runningPartial abort & pendingFinals >= 3 drop & zero-byte read
            CountDownLatch inPartial = new CountDownLatch(1);
            CountDownLatch releasePartial = new CountDownLatch(1);
            org.mockito.Mockito.doReturn(22L).when(openMock).open(anyString(), anyInt());
            when(trMock.transcribe(anyLong(), any(float[].class), any(), anyBoolean())).thenAnswer(inv -> {
                if (inPartial.getCount() > 0) {
                    inPartial.countDown();
                    releasePartial.await(2, TimeUnit.SECONDS);
                    return "[Music]"; // exercises empty sanitized text return
                }
                return "ok";
            });
            byte[] burst = new byte[tonePcm16(2.0f, 0.25f).length + (AudioChunker.SAMPLE_RATE * 2 + tonePcm16(0.6f, 0.25f).length) * 4];
            int pos = 0;
            byte[] p1 = tonePcm16(2.0f, 0.25f);
            System.arraycopy(p1, 0, burst, pos, p1.length);
            pos += p1.length;
            byte[] shortSpeech = tonePcm16(0.6f, 0.25f);
            for (int k = 0; k < 4; k++) {
                pos += AudioChunker.SAMPLE_RATE * 2; // 1s silence
                System.arraycopy(shortSpeech, 0, burst, pos, shortSpeech.length);
                pos += shortSpeech.length;
            }
            LocalAsrService.pipeInput = pfd -> new InputStream() {
                int idx = 0;
                boolean zeroSent = false;
                @Override public int read() { return idx < burst.length ? (burst[idx++] & 0xFF) : -1; }
                @Override public int read(byte[] b, int off, int len) {
                    if (!zeroSent) { zeroSent = true; return 0; }
                    if (idx >= burst.length) return -1;
                    int n = Math.min(len, burst.length - idx);
                    System.arraycopy(burst, idx, b, off, n);
                    idx += n;
                    return n;
                }
            };
            Parcel data3 = mock(Parcel.class);
            when(data3.readString()).thenReturn(model.getAbsolutePath(), "en");
            when(data3.readInt()).thenReturn(4, 1, 1);
            when(data3.readStrongBinder()).thenReturn(throwCb);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, data3, mock(Parcel.class)));
            assertTrue(inPartial.await(5, TimeUnit.SECONDS));
            Thread.sleep(80);
            // Request recap and reset while runningPartial == true -> triggers LocalAsrEngine.requestAbort()
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_REQUEST_RECAP, mock(Parcel.class), mock(Parcel.class)));
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_RESET_STREAM, mock(Parcel.class), mock(Parcel.class)));
            releasePartial.countDown();
            Thread.sleep(150);
            verify(abortMock, org.mockito.Mockito.atLeastOnce()).abort(22L);

            // Worker missing-model branch: delete model immediately after startSession checks isFile()
            File ephemeral = temp.newFile("eph.gguf");
            IBinder slowCb = mock(IBinder.class);
            doAnswer(inv -> {
                ephemeral.delete();
                return null;
            }).when(slowCb).linkToDeath(any(), anyInt());
            LocalAsrService.pipeInput = pfd -> new ByteArrayInputStream(new byte[0]);
            Parcel data4 = mock(Parcel.class);
            when(data4.readString()).thenReturn(ephemeral.getAbsolutePath(), "en");
            when(data4.readInt()).thenReturn(4, 1, 0);
            when(data4.readStrongBinder()).thenReturn(slowCb);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, data4, mock(Parcel.class)));
            Thread.sleep(150);

            invokeOnTransact(binder, 999, mock(Parcel.class), mock(Parcel.class));
            service.onDestroy();
        }
    }
}
