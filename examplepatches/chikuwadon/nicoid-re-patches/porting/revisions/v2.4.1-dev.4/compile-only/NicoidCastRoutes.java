package app.nicoid.castmigration;

import android.content.Context;
import com.google.android.gms.cast.framework.CastContext;
import java.util.List;

public final class NicoidCastRoutes {
    public interface Listener {
        void onRoutesChanged(List<Device> devices);
    }
    public static final class Device {
        public String routeId;
        public String label;
    }
    public NicoidCastRoutes(Context context, CastContext cast, Listener listener) {}
    public void start() {}
    public void close() {}
    public boolean canSelect(String routeId) { return false; }
}
