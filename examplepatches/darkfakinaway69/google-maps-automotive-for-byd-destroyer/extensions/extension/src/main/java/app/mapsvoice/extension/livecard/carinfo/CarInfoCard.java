package app.mapsvoice.extension.livecard.carinfo;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * The "Car info" page of the Live card: its contents (drawn with Compose, see {@link CardModule}) and its readings. The
 * card around it (its place, sizes, closing, swipes) is the one Now playing has.
 * <p>
 * The car is read only while the page is on the screen, every {@link #READ_MS}.
 */
public final class CarInfoCard {
    /** What the card around it does. */
    public interface Host {
        /** The page is ready to be added to the card. */
        void onCarInfoReady(View view);

        /** One of the page's buttons was pressed: this touch isn't a tap on the card. */
        void onCarInfoButton();

        void onCarInfoClose();
    }

    private static final long READ_MS = 2_000;
    static final ExecutorService worker = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "MapsCarInfo");
        t.setDaemon(true);
        return t;
    });

    private final Context context;
    private final SharedPreferences preferences;
    private final Host host;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable read = this::read;
    private CardModule module;
    private View view;
    private boolean loading, active, reading, again, compact;
    /**
     * BYD Destroyer Services 1.4.10 or newer says when the gear, lights, doors or windows change (it listens to the car
     * while this card reads it): read again at once instead of on the next 2-second reading (owner, 2026-12-19).
     */
    private static final android.net.Uri CHANGES = android.net.Uri.parse("content://com.overlay.byd.destroyer.services.car/car_info");
    private final android.database.ContentObserver changes = new android.database.ContentObserver(main) {
        @Override
        public void onChange(boolean self) {
            if (!active) return;
            if (reading) { again = true; return; }
            main.removeCallbacks(read);
            read();
        }
    };
    private Bundle values = new Bundle();
    private String logged;

    public CarInfoCard(Context context, SharedPreferences preferences, Host host) {
        this.context = context;
        this.preferences = preferences;
        this.host = host;
    }

    /** Loads the page, once; {@link Host#onCarInfoReady} follows. If it can't load, the card stays as without it. */
    public void load() {
        if (loading) return;
        loading = true;
        worker.execute(() -> {
            try {
                final CardModule m = CardModule.load(context);
                main.post(() -> create(m));
            } catch (Throwable error) {
                Log.e(CarInfo.TAG, "could not load the card", error);
            }
        });
    }

    private void create(CardModule m) {
        try {
            view = m.createCarCard(context, this::onAction);
            module = m;
            show();
            host.onCarInfoReady(view);
        } catch (Throwable error) {
            view = null;
            Log.e(CarInfo.TAG, "could not create the card", error);
        }
    }

    private void onAction(String action) {
        host.onCarInfoButton();
        if ("close".equals(action)) host.onCarInfoClose();
        else if ("open".equals(action)) CarInfo.openApp(context);
        else if ("allow".equals(action)) worker.execute(() -> CarInfo.requestAccess(context));
    }

    /** On the screen now: read the car, and keep reading it. */
    public void setActive(boolean on) {
        if (active == on) return;
        active = on;
        main.removeCallbacks(read);
        try {
            if (on) context.getContentResolver().registerContentObserver(CHANGES, false, changes);
            else context.getContentResolver().unregisterContentObserver(changes);
        } catch (Throwable missing) {   // BYD Destroyer Services isn't installed: the 2-second readings alone
            Log.i(CarInfo.TAG, "no change signal: " + missing);
        }
        if (on) read();
    }

    public void setCompact(boolean on) {
        if (compact == on) return;
        compact = on;
        show();
    }

    /** The font of Maps' own text, which the music card uses too. */
    public void setFont(Typeface regular, Typeface medium) {
        if (view == null || module == null) return;
        try {
            module.setFont(view, regular, medium);
        } catch (Throwable error) {
            Log.w(CarInfo.TAG, "could not set the font", error);
        }
    }

    /** A preference changed: one of the page's? */
    public void onPreferenceChanged(String key) {
        if (Destroyer05.isKey(key)) show();
    }

    /** Maps' screen changed: its density, text size, day or night. */
    public void onConfigurationChanged() {
        if (module != null) module.configure(context);
        show();
    }

    /** The page's background (its surfaceContainer, see the module's Theme): the card's while it changes shape. */
    public int color() {
        return color(dark());
    }

    static int color(boolean dark) {
        return dark ? 0xFF1E1F25 : 0xFFEEEDF4;
    }

    public boolean dark() {
        return (context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private void read() {
        if (!active || reading) return;
        reading = true;
        worker.execute(() -> {
            final Bundle result = CarInfo.read(context);
            main.post(() -> {
                reading = false;
                values = result;
                String status = result.getString("status");
                if (!status.equals(logged)) {
                    logged = status;
                    Log.i(CarInfo.TAG, "car: " + status);
                }
                show();
                main.removeCallbacks(read);
                if (active && again) { again = false; read(); }
                else if (active) main.postDelayed(read, READ_MS);
            });
        });
    }

    private void show() {
        if (view == null || module == null) return;
        try {
            Bundle all = new Bundle(values);
            all.putBoolean("dark", dark());
            all.putBoolean("compact", compact);
            Bundle info = values.getBundle("info");
            if (Destroyer05.is(info)) all.putBundle("destroyer05", Destroyer05.values(preferences, info));
            module.update(view, all);
        } catch (Throwable error) {
            Log.w(CarInfo.TAG, "could not update the card", error);
        }
    }
}
