package app.nicoid.castmigration;

import android.content.Context;
import androidx.mediarouter.media.MediaRouter;
import com.google.android.gms.cast.CastDevice;
import com.google.android.gms.cast.framework.CastContext;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Routes for the existing device picker. Use route IDs to distinguish equal display names. */
public final class NicoidCastRoutes implements AutoCloseable {
    public interface Listener {
        void onRoutesChanged(List<Device> devices);
    }

    public static final class Device {
        public final String routeId;
        public final String label;
        public final String subtitle;

        private Device(String routeId, String label, String subtitle) {
            this.routeId = routeId;
            this.label = label;
            this.subtitle = subtitle;
        }
    }

    private final CastContext cast;
    private final MediaRouter router;
    private final Listener listener;
    private final Map<String, MediaRouter.RouteInfo> available = new LinkedHashMap<>();
    private boolean watching;
    private final MediaRouter.Callback callback = new MediaRouter.Callback() {
        @Override
        public void onRouteAdded(MediaRouter router, MediaRouter.RouteInfo route) {
            refresh();
        }

        @Override
        public void onRouteChanged(MediaRouter router, MediaRouter.RouteInfo route) {
            refresh();
        }

        @Override
        public void onRouteRemoved(MediaRouter router, MediaRouter.RouteInfo route) {
            refresh();
        }
    };

    public NicoidCastRoutes(Context context, CastContext cast, Listener listener) {
        router = MediaRouter.getInstance(context);
        this.cast = Objects.requireNonNull(cast);
        this.listener = Objects.requireNonNull(listener);
    }

    public void start() {
        if (watching) return;
        router.addCallback(cast.getMergedSelector(), callback, MediaRouter.CALLBACK_FLAG_REQUEST_DISCOVERY);
        watching = true;
        refresh();
    }

    public boolean canSelect(String routeId) {
        for (MediaRouter.RouteInfo route : router.getRoutes()) {
            if (route.getId().equals(routeId) && isEligible(route)) return true;
        }
        return false;
    }

    public boolean isSelected(String routeId) {
        return router.getSelectedRoute().getId().equals(routeId);
    }

    public boolean select(String routeId) {
        for (MediaRouter.RouteInfo route : router.getRoutes()) {
            if (route.getId().equals(routeId) && isEligible(route)) {
                route.select();
                return true;
            }
        }
        return false;
    }

    @Override
    public void close() {
        if (!watching) return;
        watching = false;
        router.removeCallback(callback);
        available.clear();
    }

    private boolean isEligible(MediaRouter.RouteInfo route) {
        return !route.isDefaultOrBluetooth() && route.isEnabled()
            && route.matchesSelector(cast.getMergedSelector())
            && CastDevice.getFromBundle(route.getExtras()) != null;
    }

    private void refresh() {
        if (!watching) return;
        available.clear();
        List<Device> devices = new ArrayList<>();
        for (MediaRouter.RouteInfo route : router.getRoutes()) {
            if (!isEligible(route) || available.containsKey(route.getId())) continue;
            available.put(route.getId(), route);
            devices.add(new Device(route.getId(), route.getName(), route.getDescription()));
        }
        listener.onRoutesChanged(devices);
    }
}
