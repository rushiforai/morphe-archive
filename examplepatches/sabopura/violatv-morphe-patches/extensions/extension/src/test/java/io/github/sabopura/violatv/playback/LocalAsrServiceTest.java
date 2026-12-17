package io.github.sabopura.violatv.playback;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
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
import java.io.IOException;
import java.io.InputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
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
    private Function<ParcelFileDescriptor, InputStream> savedPipe;
    private Supplier<Parcel> savedParcel;
    private LocalAsrEngine.OpenFn openMock;
    private LocalAsrEngine.TranscribeFn trMock;
    private LocalAsrEngine.CloseFn closeMock;

    @Before
    public void setUp() {
        savedLoader = LocalAsrEngine.libLoader;
        savedOpen = LocalAsrEngine.openFn;
        savedAbort = LocalAsrEngine.abortFn;
        savedTranscribe = LocalAsrEngine.transcribeFn;
        savedClose = LocalAsrEngine.closeFn;
        savedVersion = LocalAsrEngine.versionFn;
        savedPipe = LocalAsrService.pipeInput;
        savedParcel = LocalAsrService.parcelObtain;
        openMock = mock(LocalAsrEngine.OpenFn.class);
        trMock = mock(LocalAsrEngine.TranscribeFn.class);
        closeMock = mock(LocalAsrEngine.CloseFn.class);
        LocalAsrEngine.libLoader = name -> {};
        LocalAsrEngine.versionFn = () -> "0.6.0-test";
        LocalAsrEngine.openFn = openMock;
        LocalAsrEngine.abortFn = ptr -> {};
        LocalAsrEngine.transcribeFn = trMock;
        LocalAsrEngine.closeFn = closeMock;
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
    public void serviceProcessesPartialsFinalsRecapAndShutdown() throws Exception {
        // Exercise openPipeInput directly with FileDescriptor.in
        ParcelFileDescriptor inPfd = mock(ParcelFileDescriptor.class);
        when(inPfd.getFileDescriptor()).thenReturn(FileDescriptor.in);
        assertNotNull(LocalAsrService.openPipeInput(inPfd));

        LocalAsrService service = new LocalAsrService();
        IBinder binder = service.onBind(mock(Intent.class));
        assertNotNull(binder);

        File model = temp.newFile("cohere.gguf");
        CountDownLatch captionLatch = new CountDownLatch(2); // partial + final
        CountDownLatch recapEmptyLatch = new CountDownLatch(1);
        CountDownLatch recapAudioLatch = new CountDownLatch(1);
        int[] recapCalls = {0};

        when(openMock.open(anyString(), anyInt())).thenReturn(11L);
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
        PipedInputStream pipeIn = new PipedInputStream(pipeOut, 131072);
        LocalAsrService.pipeInput = pfd -> pipeIn;

        try (MockedStatic<ParcelFileDescriptor> pfdStatic = mockStatic(ParcelFileDescriptor.class)) {
            pfdStatic.when(ParcelFileDescriptor::createPipe).thenReturn(new ParcelFileDescriptor[]{readEnd, writeEnd});

            // 1. TX_START_SESSION with missing model -> STATE_NO_MODEL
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

            // 4. Feed 2.0s speech (emits partial!) then 1.0s silence (emits final!)
            pipeOut.write(tonePcm16(2.0f, 0.25f));
            pipeOut.flush();
            Thread.sleep(150);
            pipeOut.write(new byte[AudioChunker.SAMPLE_RATE * 2]);
            pipeOut.flush();
            assertTrue(captionLatch.await(5, TimeUnit.SECONDS));

            // 5. TX_UPDATE_CONFIG
            Parcel dataCfg = mock(Parcel.class);
            when(dataCfg.readString()).thenReturn("ja");
            when(dataCfg.readInt()).thenReturn(0, 0);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_UPDATE_CONFIG, dataCfg, mock(Parcel.class)));

            // 6. Close engine so runRecap exercises self-healing ensureOpen + recap with audio
            LocalAsrEngine.close();
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_REQUEST_RECAP, mock(Parcel.class), mock(Parcel.class)));
            assertTrue(recapAudioLatch.await(5, TimeUnit.SECONDS));

            // 7. TX_RESET_STREAM
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_RESET_STREAM, mock(Parcel.class), mock(Parcel.class)));

            // 8. Exercise DeathRecipient + throwing unlinkToDeath & readPipe.close
            ArgumentCaptor<IBinder.DeathRecipient> drCap = ArgumentCaptor.forClass(IBinder.DeathRecipient.class);
            verify(cb).linkToDeath(drCap.capture(), anyInt());
            doThrow(new RuntimeException("unlink err")).when(cb).unlinkToDeath(any(), anyInt());
            doThrow(new IOException("close err")).when(readEnd).close();
            pipeOut.write(tonePcm16(0.8f, 0.25f));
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
    public void handlesErrorsDeathLinkFailReaderThrowWorkerThrowAndSendThrow() throws Exception {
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

            // Worker hits caption & recap send errors via throwCb
            org.mockito.Mockito.doReturn(22L).when(openMock).open(anyString(), anyInt());
            when(trMock.transcribe(anyLong(), any(float[].class), any(), anyBoolean())).thenReturn("ok");
            LocalAsrService.pipeInput = pfd -> new ByteArrayInputStream(tonePcm16(1.0f, 0.25f));
            Parcel data3 = mock(Parcel.class);
            when(data3.readString()).thenReturn(model.getAbsolutePath(), "en");
            when(data3.readInt()).thenReturn(4, 1, 0);
            when(data3.readStrongBinder()).thenReturn(throwCb);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_START_SESSION, data3, mock(Parcel.class)));
            Thread.sleep(150);
            assertTrue(invokeOnTransact(binder, LocalAsrService.TX_REQUEST_RECAP, mock(Parcel.class), mock(Parcel.class)));
            Thread.sleep(150);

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
