package app.nicoid.castmigration;

import android.content.Context;
import com.google.android.gms.cast.framework.CastOptions;
import com.google.android.gms.cast.framework.OptionsProvider;
import com.google.android.gms.cast.framework.SessionProvider;
import java.util.Collections;
import java.util.List;

/** Configures the existing nicoid receiver and its custom transport. */
public final class NicoidCastOptionsProvider implements OptionsProvider {
    static final String NAMESPACE = "urn:x-cast:com.sauzask.nicoid";
    static final String RECEIVER = "FAB5A9D8";

    @Override
    public CastOptions getCastOptions(Context context) {
        return new CastOptions.Builder()
            .setReceiverApplicationId(RECEIVER)
            .setSupportedNamespaces(Collections.singletonList(NAMESPACE))
            .setStopReceiverApplicationWhenEndingSession(true)
            .setCastMediaOptions(null)
            .build();
    }

    @Override
    public List<SessionProvider> getAdditionalSessionProviders(Context context) {
        return Collections.emptyList();
    }
}
