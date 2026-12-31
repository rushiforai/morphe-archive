package app.mapsvoice.extension.maps;

import android.car.Car;
import android.content.Context;
import android.content.ServiceConnection;
import android.util.Log;

/**
 * Maps' way to the car's own service. Only Android Automotive OS has the library for it (android.car); a BYD runs plain
 * Android, where Maps would crash at the first call. Maps' calls come here instead and get no car there.
 * <p>
 * A class of its own, so that nothing else of the extension touches the missing library.
 */
@SuppressWarnings("unused")
public final class MapsCar {
    private static boolean told;

    private MapsCar() {
    }

    /** In place of {@link Car#createCar(Context)}. */
    public static Car createCar(Context context) {
        try {
            return Car.createCar(context);
        } catch (NoClassDefFoundError noLibrary) {
            return without();
        }
    }

    /** In place of the older form, which tells [connection] once the service is there: without a car, never. */
    @SuppressWarnings("deprecation")
    public static Car createCar(Context context, ServiceConnection connection) {
        try {
            return Car.createCar(context, connection);
        } catch (NoClassDefFoundError noLibrary) {
            return without();
        }
    }

    private static Car without() {
        if (!told) Log.i("MapsCar", "This Android has no car service, Maps goes on without");
        told = true;
        return null;
    }
}
