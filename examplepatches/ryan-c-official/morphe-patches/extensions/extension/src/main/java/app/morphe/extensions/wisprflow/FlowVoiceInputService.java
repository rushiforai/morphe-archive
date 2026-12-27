package app.morphe.extensions.wisprflow;

import android.app.Service;
import android.content.AttributionSource;
import android.content.Intent;
import android.os.Binder;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import android.util.Log;

/**
 * Registers Wispr Flow as the system "Voice input" method.
 *
 * <p>This used to extend {@code android.speech.RecognitionService}, but that base class runs its
 * own {@code PermissionChecker} call before {@code onStartListening()}. When the recognition
 * service lives in a different app than the caller (the normal keyboard case), that check runs
 * under the service's uid with the caller's attribution source and fails on stock Android 13/14
 * (A13: {@code IllegalArgumentException: <caller> not found from <service uid>} from
 * AppOpsService.verifyIncomingPackage, killing the process; A14: logs "caller without permission"
 * and answers ERROR_INSUFFICIENT_PERMISSIONS). The platform only checks microphone permission,
 * which Wispr Flow already holds for itself, so this class speaks the same
 * {@code android.speech.IRecognitionService} Binder protocol directly and skips that broken
 * framework check.
 *
 * <p>The Binder protocol is hand-rolled (raw {@link Binder#onTransact}) because
 * {@code IRecognitionService} / {@code IRecognitionListener} are hidden interfaces. Transaction
 * numbers are stable AIDL positional codes:
 * startListening=1, stopListening=2, cancel=3, checkRecognitionSupport=4, triggerModelDownload=5;
 * listener callbacks: onReadyForSpeech=1, onError=6.
 *
 * <p>Behaviour: {@code startListening} starts Wispr Flow's {@code FlowService} with
 * {@code ACTION_SHOW} so the dictation bubble appears, then signals {@code onReadyForSpeech} to
 * the caller. {@code stopListening}/{@code cancel} send {@code ACTION_HIDE} and answer
 * {@code onError(ERROR_CLIENT)} (the text was inserted through Wispr's accessibility pipeline,
 * not through recognition results).
 */
public class FlowVoiceInputService extends Service {

    private static final String TAG = "FlowVoiceInput";

    private static final String SERVICE_DESCRIPTOR = "android.speech.IRecognitionService";
    private static final String LISTENER_DESCRIPTOR = "android.speech.IRecognitionListener";
    private static final String SUPPORT_DESCRIPTOR = "android.speech.IRecognitionSupportCallback";

    private static final int TX_START_LISTENING = 1;
    private static final int TX_STOP_LISTENING = 2;
    private static final int TX_CANCEL = 3;
    private static final int TX_CHECK_RECOGNITION_SUPPORT = 4;
    private static final int TX_TRIGGER_MODEL_DOWNLOAD = 5;

    private static final int CB_ON_READY_FOR_SPEECH = 1;
    private static final int CB_ON_ERROR = 6;

    private static final int SUPPORT_CB_ON_ERROR = 2;

    private static final int ERROR_CLIENT = 5;

    private static final String FLOW_SERVICE_CLASS =
            "com.wispr.flowapp.service.FlowService";
    private static final String ACTION_SHOW = "com.wispr.flowapp.ACTION_SHOW";
    private static final String ACTION_HIDE = "com.wispr.flowapp.ACTION_HIDE";
    private static final String EXTRA_SOURCE = "com.wispr.flowapp.extra.SOURCE";
    private static final String SOURCE_VOICE_INPUT = "voice_input";

    private final RecognitionBinder mBinder = new RecognitionBinder();

    @Override
    public IBinder onBind(Intent intent) {
        Log.i(TAG, "onBind: " + intent);
        return mBinder;
    }

    @Override
    public boolean onUnbind(Intent intent) {
        Log.i(TAG, "onUnbind");
        hideFlow();
        return false;
    }

    private final class RecognitionBinder extends Binder {
        @Override
        protected boolean onTransact(int code, Parcel data, Parcel reply, int flags)
                throws RemoteException {
            if (code == 0x5f4e5446 /* INTERFACE_TRANSACTION */) {
                reply.writeString(SERVICE_DESCRIPTOR);
                return true;
            }
            data.enforceInterface(SERVICE_DESCRIPTOR);
            switch (code) {
                case TX_START_LISTENING: {
                    Intent recognizerIntent = readTyped(data, Intent.CREATOR);
                    IBinder listener = data.readStrongBinder();
                    AttributionSource source = readTyped(data, AttributionSource.CREATOR);
                    Log.i(TAG, "startListening intent=" + recognizerIntent + " source=" + source);
                    handleStartListening(listener);
                    return true;
                }
                case TX_STOP_LISTENING: {
                    IBinder listener = data.readStrongBinder();
                    Log.i(TAG, "stopListening");
                    handleStopListening(listener);
                    return true;
                }
                case TX_CANCEL: {
                    IBinder listener = data.readStrongBinder();
                    boolean restart = data.readInt() != 0;
                    Log.i(TAG, "cancel restart=" + restart);
                    handleStopListening(listener);
                    return true;
                }
                case TX_CHECK_RECOGNITION_SUPPORT: {
                    handleCheckRecognitionSupport(data);
                    return true;
                }
                case TX_TRIGGER_MODEL_DOWNLOAD: {
                    Log.i(TAG, "triggerModelDownload (ignored)");
                    return true;
                }
                default:
                    return super.onTransact(code, data, reply, flags);
            }
        }
    }

    private void handleStartListening(IBinder listener) {
        // Signal readiness to the caller first so the keyboard marks the session started.
        sendReadyForSpeech(listener);
        try {
            Intent svc = new Intent();
            svc.setClassName(this, FLOW_SERVICE_CLASS);
            svc.setAction(ACTION_SHOW);
            svc.putExtra(EXTRA_SOURCE, SOURCE_VOICE_INPUT);
            startFlowService(svc);
        } catch (Exception e) {
            Log.e(TAG, "startListening: failed to start FlowService", e);
            sendError(listener, ERROR_CLIENT);
        }
    }

    private void handleStopListening(IBinder listener) {
        hideFlow();
        sendError(listener, ERROR_CLIENT);
    }

    /**
     * {@code checkRecognitionSupport(Intent, [AttributionSource,] IRecognitionSupportCallback)}:
     * Android 13 has two arguments, Android 14+ three. Peek at the next word to tell them apart.
     */
    private void handleCheckRecognitionSupport(Parcel data) {
        readTyped(data, Intent.CREATOR);
        int pos = data.dataPosition();
        int next = data.readInt();
        data.setDataPosition(pos);
        IBinder callback;
        if (next == 0 || next == 1) {
            readTyped(data, AttributionSource.CREATOR);
            callback = data.readStrongBinder();
        } else {
            callback = data.readStrongBinder();
        }
        Log.i(TAG, "checkRecognitionSupport -> error callback");
        sendSupportError(callback, ERROR_CLIENT);
    }

    private static <T extends Parcelable> T readTyped(Parcel p, Parcelable.Creator<T> creator) {
        return p.readInt() != 0 ? creator.createFromParcel(p) : null;
    }

    private void hideFlow() {
        try {
            Intent svc = new Intent();
            svc.setClassName(this, FLOW_SERVICE_CLASS);
            svc.setAction(ACTION_HIDE);
            startFlowService(svc);
        } catch (Exception e) {
            Log.e(TAG, "failed to hide FlowService", e);
        }
    }

    /**
     * Starts the FlowService foreground service, preferring {@code startForegroundService}
     * on API 26+ and falling back to {@code startService} if the foreground start is
     * blocked by Android 12+ FGS launch restrictions.
     */
    private void startFlowService(Intent svc) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                startForegroundService(svc);
                return;
            } catch (RuntimeException e) {
                Log.w(TAG, "startForegroundService blocked, falling back to startService", e);
            }
        }
        startService(svc);
    }

    private void sendReadyForSpeech(IBinder listener) {
        if (listener == null) {
            return;
        }
        Parcel data = Parcel.obtain();
        try {
            data.writeInterfaceToken(LISTENER_DESCRIPTOR);
            // writeTypedObject(Bundle await)
            data.writeInt(1);
            new Bundle().writeToParcel(data, 0);
            listener.transact(CB_ON_READY_FOR_SPEECH, data, null, IBinder.FLAG_ONEWAY);
        } catch (RemoteException e) {
            Log.w(TAG, "onReadyForSpeech failed", e);
        } finally {
            data.recycle();
        }
    }

    private void sendError(IBinder listener, int errorCode) {
        if (listener == null) {
            return;
        }
        Parcel data = Parcel.obtain();
        try {
            data.writeInterfaceToken(LISTENER_DESCRIPTOR);
            data.writeInt(errorCode);
            listener.transact(CB_ON_ERROR, data, null, IBinder.FLAG_ONEWAY);
        } catch (RemoteException e) {
            Log.w(TAG, "onError failed", e);
        } finally {
            data.recycle();
        }
    }

    private void sendSupportError(IBinder callback, int errorCode) {
        if (callback == null) {
            return;
        }
        Parcel data = Parcel.obtain();
        try {
            data.writeInterfaceToken(SUPPORT_DESCRIPTOR);
            data.writeInt(errorCode);
            callback.transact(SUPPORT_CB_ON_ERROR, data, null, IBinder.FLAG_ONEWAY);
        } catch (RemoteException e) {
            Log.w(TAG, "support onError failed", e);
        } finally {
            data.recycle();
        }
    }
}
