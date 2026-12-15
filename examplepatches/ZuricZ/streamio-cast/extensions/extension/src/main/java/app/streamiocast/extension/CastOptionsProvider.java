package app.streamiocast.extension;

import android.content.Context;

import com.google.android.gms.cast.framework.CastOptions;
import com.google.android.gms.cast.framework.OptionsProvider;
import com.google.android.gms.cast.framework.SessionProvider;
import com.google.android.gms.cast.framework.media.CastMediaOptions;

import java.util.List;

/**
 * Named in the manifest by the OPTIONS_PROVIDER_CLASS_NAME meta-data that the patch adds.
 * <p>
 * The media notification, media session and reconnection service are off: they need drawables,
 * layouts and manifest components of the Cast library that are not in the patched app.
 * {@link CastActivity} is the remote control instead.
 */
@SuppressWarnings("unused")
public class CastOptionsProvider implements OptionsProvider {
    @Override
    public CastOptions getCastOptions(Context context) {
        CastMediaOptions mediaOptions = new CastMediaOptions.Builder()
                .setNotificationOptions(null)
                .setMediaSessionEnabled(false)
                .build();
        String receiverId = ReceiverChoice.current(context);
        ReceiverChoice.applied(receiverId);
        return new CastOptions.Builder()
                .setReceiverApplicationId(receiverId)
                .setResumeSavedSession(true)
                .setEnableReconnectionService(false)
                .setCastMediaOptions(mediaOptions)
                .build();
    }

    @Override
    public List<SessionProvider> getAdditionalSessionProviders(Context context) {
        return null;
    }
}
