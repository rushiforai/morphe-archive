package app.nicoid.castmigration;
import android.content.Context;
import android.os.Bundle;
import com.google.android.gms.cast.Cast;
import com.google.android.gms.cast.CastDevice;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.PendingResult;
import com.google.android.gms.common.api.Status;
import com.google.android.gms.common.api.ResultCallback;
import java.io.IOException;

/**
 * Compile-time migration boundary only. Not included in dev.23 MPP.
 * Preserves the legacy custom receiver protocol rather than replacing it with
 * the standard Cast media namespace. Uses public (legacy/deprecated) SDK API.
 */
@SuppressWarnings("deprecation")
public final class CastSdkBridge {
    private CastSdkBridge() {}
    public static CastDevice device(Bundle bundle) {
        return bundle == null ? null : CastDevice.getFromBundle(bundle);
    }
    public static GoogleApiClient build(Context context, CastDevice device,
        Cast.Listener listener, GoogleApiClient.ConnectionCallbacks connected,
        GoogleApiClient.OnConnectionFailedListener failed) {
        Cast.CastOptions options = new Cast.CastOptions.Builder(device, listener)
            .setVerboseLoggingEnabled(true).build();
        return new GoogleApiClient.Builder(context)
            .addApi(Cast.API, options)
            .addConnectionCallbacks(connected)
            .addOnConnectionFailedListener(failed).build();
    }
    public static void connect(GoogleApiClient client) { client.connect(); }
    public static boolean isConnected(GoogleApiClient client) {
        return client != null && client.isConnected();
    }
    public static void disconnect(GoogleApiClient client) { client.disconnect(); }
    public static PendingResult<Status> send(GoogleApiClient client, String namespace, String json) {
        return Cast.CastApi.sendMessage(client, namespace, json);
    }
    public static PendingResult<Status> stop(GoogleApiClient client, String sessionId) {
        return Cast.CastApi.stopApplication(client, sessionId);
    }
    public static PendingResult<Cast.ApplicationConnectionResult> launch(
        GoogleApiClient client, String receiverId, boolean relaunch,
        ResultCallback<Cast.ApplicationConnectionResult> callback) {
        PendingResult<Cast.ApplicationConnectionResult> result =
            Cast.CastApi.launchApplication(client, receiverId, relaunch);
        result.setResultCallback(callback);
        return result;
    }
    public static void listen(GoogleApiClient client, String namespace,
        Cast.MessageReceivedCallback callback) throws IOException {
        Cast.CastApi.setMessageReceivedCallbacks(client, namespace, callback);
    }
    public static double volume(GoogleApiClient client) {
        return Cast.CastApi.getVolume(client);
    }
    public static void volume(GoogleApiClient client, double value) throws IOException {
        Cast.CastApi.setVolume(client, value);
    }
}
