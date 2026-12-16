package org.ungoogled.car;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Rect;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import androidx.annotation.NonNull;
import androidx.car.app.AppManager;
import androidx.car.app.CarContext;
import androidx.car.app.CarToast;
import androidx.car.app.Screen;
import androidx.car.app.SurfaceCallback;
import androidx.car.app.SurfaceContainer;
import androidx.car.app.model.Action;
import androidx.car.app.model.ActionStrip;
import androidx.car.app.model.CarColor;
import androidx.car.app.model.CarIcon;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.ListTemplate;
import androidx.car.app.model.Row;
import androidx.car.app.model.Template;
import androidx.car.app.model.Toggle;
import androidx.car.app.navigation.model.NavigationTemplate;
import androidx.core.graphics.drawable.IconCompat;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

import org.ungoogled.ui.Vi;

/**
 * A navigation template whose Surface shows Maps' own car UI: the Surface goes to Maps' car projection
 * ({@link ProjectionHost}), which draws on it.
 */
final class MapsCarScreen extends Screen {
    private static final String TAG = "UA-CAR";

    private static final String ACCESS_CHANNEL = "waze_mod_access";
    private static final int ACCESS_NOTIFICATION = 0x57A2E;

    private final ProjectionHost maps;
    private final MapsCarNavigation guidance;
    private final WazeModClient waze;
    private final XadasClient xadas;
    private final OverlaySettings settings;
    private final WazeOverlay overlay;
    private final OverspeedBorder overspeedBorder;
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean hasSurface;
    private boolean showRotaryControls;

    /** Refreshes overlay placement when Maps adds, moves or removes a card. */
    private final Runnable watchPanels = new Runnable() {
        @Override
        public void run() {
            if (overlay.setCards(maps.overlayCards())) maps.redraw();
            updateOverspeedBorder();
            main.postDelayed(this, 250);
        }
    };

    private final SurfaceCallback callback = new SurfaceCallback() {
        @Override
        public void onSurfaceAvailable(@NonNull SurfaceContainer container) {
            Log.i(TAG, "surface available " + container.getWidth() + "x" + container.getHeight() + " dpi " + container.getDpi());
            maps.attach(container);
            hasSurface = container.getSurface() != null && container.getSurface().isValid();
            updateOverspeedBorder();
        }

        @Override
        public void onVisibleAreaChanged(@NonNull Rect visibleArea) {
            Log.i(TAG, "visible area " + visibleArea);
            maps.visibleArea(visibleArea);
        }

        @Override
        public void onSurfaceDestroyed(@NonNull SurfaceContainer container) {
            Log.i(TAG, "surface destroyed");
            maps.detach();
            hasSurface = false;
            updateOverspeedBorder();
        }

        @Override
        public void onClick(float x, float y) {
            maps.click(x, y);
        }

        @Override
        public void onScroll(float distanceX, float distanceY) {
            maps.scroll(distanceX, distanceY);
        }

        @Override
        public void onScale(float focusX, float focusY, float scaleFactor) {
            maps.scale(focusX, focusY, scaleFactor);
        }
    };

    MapsCarScreen(@NonNull CarContext context) {
        super(context);
        maps = new ProjectionHost(context);
        guidance = new MapsCarNavigation(context, maps::stopNavigation);
        overspeedBorder = new OverspeedBorder(maps::redraw);
        settings = new OverlaySettings(context, this::onOverlaySettingsChanged);
        showRotaryControls = OverlaySettings.rotaryControls(context, defaultRotaryControls());
        overlay = new WazeOverlay(context.getAssets(), settings);
        maps.overlay((canvas, area, safe, density) -> {
            overspeedBorder.draw(canvas, area);
            return overlay.draw(canvas, area, safe, density);
        });
        waze = new WazeModClient(context, new WazeModClient.Listener() {
            @Override
            public void onData(WazeData data) {
                overlay.set(data);
                maps.redraw();
            }

            @Override
            public void onAccessNeeded(Intent request) {
                main.post(() -> askAccess(request));
            }
        });
        xadas = new XadasClient(context, (meters, verdict) -> {
            overlay.lead(meters, verdict);
            maps.redraw();
        });
        maps.setKeyboard(new ProjectionHost.Keyboard() {
            @Override
            public boolean show(InputConnection field, EditorInfo info, Runnable onClosed) {
                var manager = getScreenManager();
                if (manager.getScreenStack().isEmpty() || manager.getTop() != MapsCarScreen.this) return false;
                manager.push(new MapsSearchScreen(getCarContext(), field, info, maps, onClosed));
                return true;
            }

            @Override
            public void hide() {
                var manager = getScreenManager();
                if (manager.getScreenStack().isEmpty()) return;
                Screen top = manager.getTop();
                if (top instanceof MapsSearchScreen) top.finish();
            }
        });
        getLifecycle().addObserver(new DefaultLifecycleObserver() {
            @Override
            public void onCreate(@NonNull LifecycleOwner owner) {
                Log.i(TAG, "screen created, registering the surface callback");
                CarVehicle.attach(MapsCarScreen.this);
                guidance.start();
                getCarContext().getCarService(AppManager.class).setSurfaceCallback(callback);
                WazeModAccessActivity.onGranted = waze::connect;
                main.post(watchPanels);
                waze.connect();
                xadas.start();
            }

            @Override
            public void onDestroy(@NonNull LifecycleOwner owner) {
                Log.i(TAG, "screen destroyed");
                CarVehicle.detach(MapsCarScreen.this);
                guidance.close();
                WazeModAccessActivity.onGranted = null;
                waze.close();
                xadas.close();
                hasSurface = false;
                overspeedBorder.clear();
                main.removeCallbacks(watchPanels);
                settings.close();
                maps.close();
            }
        });
    }

    void carConfigurationChanged() {
        maps.carConfigurationChanged();
        updateRotaryControls();
    }

    boolean rotaryControlsEnabled() {
        return showRotaryControls;
    }

    void setRotaryControlsEnabled(boolean enabled) {
        OverlaySettings.setRotaryControls(getCarContext(), enabled, defaultRotaryControls());
    }

    private boolean defaultRotaryControls() {
        Configuration configuration = getCarContext().getResources().getConfiguration();
        return configuration.touchscreen == Configuration.TOUCHSCREEN_NOTOUCH
                || (configuration.touchscreen == Configuration.TOUCHSCREEN_UNDEFINED
                        && (configuration.navigation == Configuration.NAVIGATION_DPAD
                                || configuration.navigation == Configuration.NAVIGATION_WHEEL));
    }

    private void updateRotaryControls() {
        boolean enabled = OverlaySettings.rotaryControls(getCarContext(), defaultRotaryControls());
        if (showRotaryControls == enabled) return;
        showRotaryControls = enabled;
        if (!enabled) maps.panModeChanged(false);
        invalidate();
    }

    void navigate(Intent destination) {
        getScreenManager().popToRoot();
        maps.navigate(destination);
    }

    void stopNavigation() {
        maps.stopNavigation();
    }

    void setNativeSpeedometer(Object speedometer, boolean bound) {
        overspeedBorder.setNativeSpeedometer(speedometer, bound);
    }

    private void onOverlaySettingsChanged() {
        updateRotaryControls();
        updateOverspeedBorder();
        maps.redraw();
    }

    private void updateOverspeedBorder() {
        if (!hasSurface) {
            overspeedBorder.clear();
            return;
        }
        overspeedBorder.setFlashing(settings.overspeedBorder && overspeedBorder.isOverLimit(overlay.snapshot()));
    }

    /**
     * Waze Mod asks the user, on the phone, to let Maps read its data: a notification opens its screen (an app
     * cannot open a phone screen from Android Auto itself).
     */
    private void askAccess(Intent request) {
        Context app = getCarContext().getApplicationContext();
        if (!java.util.Objects.equals(request.getPackage(), WazeModSource.host(app))) return;
        boolean wyn = WazeModSource.isWyn(request.getPackage());
        NotificationManager notifications = app.getSystemService(NotificationManager.class);
        notifications.createNotificationChannel(new NotificationChannel(
                ACCESS_CHANNEL, org.ungoogled.ui.Vi.t("Alert source"), NotificationManager.IMPORTANCE_HIGH));
        PendingIntent open = PendingIntent.getActivity(app, 0,
                new Intent(app, WazeModAccessActivity.class)
                        .putExtra(WazeModAccessActivity.EXTRA_REQUEST, request)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        notifications.notify(ACCESS_NOTIFICATION, new Notification.Builder(app, ACCESS_CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(org.ungoogled.ui.Vi.t(wyn ? "Allow Maps to read WYN alerts" : "Allow Maps to read Waze Mod data"))
                .setContentText(org.ungoogled.ui.Vi.t(wyn ? "Tap to open WYN's permission screen" : "Tap to open Waze Mod's permission screen"))
                .setContentIntent(open)
                .setAutoCancel(true)
                .build());
        CarToast.makeText(getCarContext(), org.ungoogled.ui.Vi.t(wyn ? "Open the phone to let Maps read WYN alerts"
                        : "Open the phone to let Maps read Waze Mod data"),
                CarToast.LENGTH_LONG).show();
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        ActionStrip.Builder actions = new ActionStrip.Builder();
        if (showRotaryControls || defaultRotaryControls()) {
            // Keep an entry to turn the controls back on when the head unit cannot tap Maps' settings.
            actions.addAction(new Action.Builder()
                    .setIcon(icon("gs_settings_vd_theme_24", android.R.drawable.ic_menu_preferences))
                    .setOnClickListener(() -> getScreenManager().push(new Controls(getCarContext()))).build());
        } else {
            actions.addAction(Action.PAN);
        }
        if (!showRotaryControls) {
            return new NavigationTemplate.Builder().setActionStrip(actions.build()).build();
        }
        actions
                .addAction(new Action.Builder().setIcon(icon("gs_search_vd_theme_24", android.R.drawable.ic_menu_search))
                        .setOnClickListener(maps::openSearch).build());
        ActionStrip mapActions = new ActionStrip.Builder()
                .addAction(new Action.Builder(Action.PAN)
                        .setIcon(icon("car_only_ic_pan", android.R.drawable.ic_menu_directions)).build())
                .addAction(new Action.Builder().setIcon(icon("traffic_widget_icon_zoom_in", android.R.drawable.ic_menu_add))
                        .setOnClickListener(() -> maps.zoom(true)).build())
                .addAction(new Action.Builder().setIcon(icon("traffic_widget_icon_zoom_out", android.R.drawable.ic_menu_zoom))
                        .setOnClickListener(() -> maps.zoom(false)).build())
                .build();
        return new NavigationTemplate.Builder()
                .setActionStrip(actions.build())
                .setMapActionStrip(mapActions)
                .setPanModeListener(maps::panModeChanged)
                .build();
    }

    private CarIcon icon(String name, int fallback) {
        CarContext context = getCarContext();
        int id = context.getResources().getIdentifier(name, "drawable", context.getPackageName());
        return new CarIcon.Builder(IconCompat.createWithResource(context, id == 0 ? fallback : id))
                .setTint(CarColor.DEFAULT).build();
    }

    private final class Controls extends Screen {
        Controls(CarContext context) {
            super(context);
        }

        @NonNull
        @Override
        public Template onGetTemplate() {
            ItemList.Builder items = new ItemList.Builder()
                    .addItem(new Row.Builder().setTitle(Vi.t("Rotary controls"))
                            .setToggle(new Toggle.Builder(value -> {
                                setRotaryControlsEnabled(value);
                                finish();
                            }).setChecked(showRotaryControls).build()).build());
            if (showRotaryControls) {
                items.addItem(row("Search map", maps::openSearch));
                if (maps.hasControl("recenter_button")) {
                    items.addItem(row("Recenter map", () -> maps.activateControl("recenter_button")));
                }
                String start = maps.hasControl("prenav_route_overview_navigate_button")
                        ? "prenav_route_overview_navigate_button" : "start_navigation_action_button";
                if (maps.hasControl(start)) {
                    items.addItem(row("Start navigation", () -> maps.activateControl(start)));
                } else if (guidance.isActive()) {
                    items.addItem(row("Stop navigation", maps::stopNavigation));
                }
                items.addItem(new Row.Builder().setTitle(CarVehicle.title())
                        .setOnClickListener(CarVehicle.openSettings()::run).build());
            }
            return new ListTemplate.Builder().setTitle(Vi.t("Map controls"))
                    .setHeaderAction(Action.BACK).setSingleList(items.build()).build();
        }

        private Row row(String title, Runnable action) {
            return new Row.Builder().setTitle(Vi.t(title)).setOnClickListener(() -> {
                finish();
                action.run();
            }).build();
        }
    }
}
