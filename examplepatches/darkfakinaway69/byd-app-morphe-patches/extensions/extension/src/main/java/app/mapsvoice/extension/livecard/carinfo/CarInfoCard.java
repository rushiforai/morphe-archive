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

        /** Its split button: show the music card too, the two at a time (owner, 2026-12-20). */
        void onCarInfoSplit();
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
    private boolean loading, active, reading, again, canSplit;
    /**
     * BYD Destroyer Services 1.4.10 or newer says when the gear, lights, doors or windows change (it listens to the car
     * while this card reads it): read again at once instead of on the next 2-second reading (owner, 2026-12-19).
     */
    private static final android.net.Uri CHANGES = android.net.Uri.parse("content://com.gil.byd.destroyer.services.car/car_info");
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

    /**
     * Google Sans for every card (owner, 2026-12-21): loads the card module on the worker and gives its fonts (400, 500,
     * 700) to [done] on the main thread; nothing if they can't be loaded (the cards keep Maps' font).
     */
    public static void loadFonts(Context context, java.util.function.Consumer<android.graphics.Typeface[]> done) {
        final Context app = context.getApplicationContext();
        worker.execute(() -> {
            try {
                CardModule m = CardModule.load(app);
                final android.graphics.Typeface[] fonts = {m.googleSans(400), m.googleSans(500), m.googleSans(700)};
                if (fonts[0] == null || fonts[1] == null || fonts[2] == null) {
                    Log.w(CarInfo.TAG, "Google Sans not in the card module");
                    return;
                }
                new Handler(Looper.getMainLooper()).post(() -> done.accept(fonts));
            } catch (Throwable error) {
                Log.w(CarInfo.TAG, "could not load Google Sans", error);
            }
        });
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
        else if ("split".equals(action)) host.onCarInfoSplit();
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

    /** Whether its split button shows (a song plays and the music card isn't shown with it yet). */
    public void setCanSplit(boolean on) {
        if (canSplit == on) return;
        canSplit = on;
        show();
    }

    /** The card's size (owner, 2026-12-21): "third", "two_thirds" or "full" of the card's full height. */
    public void setSize(String to) {
        if (to.equals(size)) return;
        size = to;
        show();
    }

    private String size = "full";
    private boolean wide, pair;

    /** Portrait: [wide], one card across the screen's bottom; [pair], half of that, beside the music card. */
    public void setShape(boolean wide, boolean pair) {
        if (this.wide == wide && this.pair == pair) return;
        this.wide = wide;
        this.pair = pair;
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

    private static String colorOf;
    private static int colorNow;

    /** In the colours chosen in BYD Destroyer Services. Asked for on every frame of a change of shape: kept. Main thread. */
    static int color(boolean dark) {
        String of = CarInfo.theme + "|" + dark;
        if (of.equals(colorOf)) return colorNow;
        int color = CardModule.background(CarInfo.theme, dark, 0);
        if (color == 0) return dark ? 0xFF1C1B23 : 0xFFEBE6F2;   // not loaded yet
        colorOf = of;
        return colorNow = color;
    }

    /** The battery's percent from the last reading, -1 without one (the closed tab, owner 2026-12-21). */
    public int battery() {
        return level("battery");
    }

    /** The fuel's percent from the last reading, -1 without one. */
    public int fuel() {
        return level("fuel");
    }

    private int level(String key) {
        Bundle car = values == null ? null : values.getBundle("car");
        if (car == null || !car.containsKey(key)) return -1;
        return car.getInt(key, -1);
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

    /** The icon drawn for each look: [0] by day, [1] at night. */
    private final android.graphics.Bitmap[] appIcons = new android.graphics.Bitmap[2];

    /**
     * BYD Destroyer Services' steering wheel for the card's top row (owner, 2026-12-21: like the music card's app icon;
     * a vector that follows dark mode, no tile behind it): Services' own one-colour icon (drawable ic_mono), in the
     * card's text colour, dark by day and white at night, the wheel about 30 dp across in a 32 dp square. An older
     * Services without it: its launcher icon. Null without the app.
     */
    private android.graphics.Bitmap appIcon() {
        int look = dark() ? 1 : 0;
        if (appIcons[look] != null) return appIcons[look];
        try {
            Context c = view.getContext();
            float density = c.getResources().getDisplayMetrics().density;
            int size = Math.round(32 * density);
            android.graphics.Bitmap b = android.graphics.Bitmap.createBitmap(size, size, android.graphics.Bitmap.Config.ARGB_8888);
            android.graphics.Canvas canvas = new android.graphics.Canvas(b);
            android.graphics.drawable.Drawable d = c.getPackageManager().getApplicationIcon(CarInfo.SERVICES);
            d.setBounds(0, 0, size, size);
            d.draw(canvas);
            appIcons[look] = b;
        } catch (Throwable t) {
            return null;
        }
        return appIcons[look];
    }

    private void show() {
        if (view == null || module == null) return;
        try {
            Bundle all = new Bundle(values);
            all.putBoolean("dark", dark());
            all.putString("size", size);
            all.putBoolean("can_split", canSplit);
            all.putBoolean("wide", wide);
            all.putBoolean("pair", pair);
            android.graphics.Bitmap icon = appIcon();
            if (icon != null) all.putParcelable("app_icon", icon);
            Bundle info = values.getBundle("info");
            if (Destroyer05.is(info)) all.putBundle("destroyer05", Destroyer05.values(preferences, info));
            module.update(view, all);
        } catch (Throwable error) {
            Log.w(CarInfo.TAG, "could not update the card", error);
        }
    }
}
