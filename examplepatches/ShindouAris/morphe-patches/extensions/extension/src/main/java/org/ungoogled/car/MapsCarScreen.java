package org.ungoogled.car;

import android.app.AppOpsManager;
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
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputConnection;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.car.app.AppManager;
import androidx.car.app.CarContext;
import androidx.car.app.CarToast;
import androidx.car.app.HostInfo;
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
    private final CarWazeSession waze;
    private final Runnable reconnectWaze;
    private boolean wazeNoticeShown;
    private boolean destroyed;
    private final XadasClient xadas;
    private final OverlaySettings settings;
    private final WazeOverlay overlay;
    private final OverspeedBorder overspeedBorder;
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean hasSurface;
    private boolean showRotaryControls;
    private final boolean nativeRotary;
    private boolean needsInitialFocus;
    private boolean moving;
    private boolean zooming;

    /** Refreshes overlay placement when Maps adds, moves or removes a card. */
    private final Runnable watchPanels = new Runnable() {
        @Override
        public void run() {
            if (needsInitialFocus && hasSurface && maps.focusNativeControl()) needsInitialFocus = false;
            if (nativeRotary && hasSurface) {
                boolean move = maps.moveOpen();
                boolean zoom = move || maps.zoomOpen();
                if (moving != move || zooming != zoom) {
                    moving = move;
                    zooming = zoom;
                    invalidate();
                }
            }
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
            needsInitialFocus = nativeRotary;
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

    MapsCarScreen(@NonNull CarContext context, @NonNull LifecycleOwner session) {
        super(context);
        // CarUiInfo is negotiated once, when Maps creates the projected display.
        nativeRotary = defaultRotaryControls() && OverlaySettings.nativeRotary(context);
        maps = new ProjectionHost(context, nativeRotary);
        if (nativeRotary) {
            var dispatcher = context.getOnBackPressedDispatcher();
            dispatcher.addCallback(this, new OnBackPressedCallback(true) {
                @Override
                public void handleOnBackPressed() {
                    if (getScreenManager().getTop() == MapsCarScreen.this && (maps.zoomOpen() || maps.moveOpen())) {
                        maps.key(KeyEvent.KEYCODE_BACK);
                        return;
                    }
                    setEnabled(false);
                    try {
                        dispatcher.onBackPressed();
                    } finally {
                        setEnabled(true);
                    }
                }
            });
        }
        guidance = new MapsCarNavigation(context, maps::stopNavigation);
        overspeedBorder = new OverspeedBorder(maps::redraw);
        settings = new OverlaySettings(context, this::onOverlaySettingsChanged);
        showRotaryControls = OverlaySettings.rotaryControls(context, defaultRotaryControls());
        overlay = new WazeOverlay(context.getAssets(), settings);
        maps.overlay((canvas, area, safe, density) -> {
            overspeedBorder.draw(canvas, area);
            return overlay.draw(canvas, area, safe, density);
        });
        // Search and split-screen changes can replace a surface within the same car session.
        waze = new CarWazeSession(context, session, new WazeModClient.Listener() {
            private String source;

            @Override public void onSourceChanged(String pkg) {
                source = pkg;
                main.post(MapsCarScreen.this::clearWazeNotice);
            }

            @Override public void onStartupState(String state) {
                String pkg = source;
                if (!WazeModSource.isWaze(pkg)) return;
                if ("consent_required".equals(state)) {
                    main.post(() -> askAccess(WazeModSource.requestAccess(pkg)));
                } else if ("start_blocked".equals(state) || "permission_required".equals(state)) {
                    main.post(() -> offerWazeLaunch(pkg, "permission_required".equals(state)));
                } else if ("running".equals(state) || "off".equals(state)) {
                    main.post(MapsCarScreen.this::clearWazeNotice);
                }
            }

            @Override
            public void onData(WazeData data) {
                overlay.set(data);
                maps.redraw();
            }

            @Override
            public void onAccessNeeded(Intent request) {
                main.post(() -> askAccess(request));
            }
        }, isAndroidAutoHost(context), this::clearWazeNotice);
        reconnectWaze = () -> {
            clearWazeNotice();
            waze.reconnect();
        };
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
                WazeModAccessActivity.onGranted = reconnectWaze;
                main.post(watchPanels);
                waze.start();
                xadas.start();
            }

            @Override
            public void onDestroy(@NonNull LifecycleOwner owner) {
                Log.i(TAG, "screen destroyed");
                CarVehicle.detach(MapsCarScreen.this);
                guidance.close();
                destroyed = true;
                if (WazeModAccessActivity.onGranted == reconnectWaze) {
                    clearWazeNotice();
                    WazeModAccessActivity.onGranted = null;
                }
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

    // CarAppService accepts other projection hosts too. Only the Android Auto host may
    // initiate a background session. Verify the Binder UID as well as the handshake name.
    private static boolean isAndroidAutoHost(CarContext context) {
        HostInfo host = context.getHostInfo();
        if (host == null || !"com.google.android.projection.gearhead".equals(host.getPackageName())) return false;
        try {
            context.getApplicationContext().getSystemService(AppOpsManager.class)
                    .checkPackage(host.getUid(), host.getPackageName());
            return true;
        } catch (RuntimeException unavailable) {
            Log.w(TAG, "Cannot verify Android Auto host, keeping alert access read-only", unavailable);
            return false;
        }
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
        if (nativeRotary) return;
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
        if (destroyed || !waze.isActive() || wazeNoticeShown) return;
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
        wazeNoticeShown = true;
        CarToast.makeText(getCarContext(), org.ungoogled.ui.Vi.t(wyn ? "Open the phone to let Maps read WYN alerts"
                        : "Open the phone to let Maps read Waze Mod data"),
                CarToast.LENGTH_LONG).show();
    }

    /** Never bring a phone activity to the foreground without a user tap. */
    private void offerWazeLaunch(String pkg, boolean needsLocation) {
        if (destroyed || !waze.isActive() || wazeNoticeShown) return;
        Context app = getCarContext().getApplicationContext();
        if (!pkg.equals(WazeModSource.host(app)) || !PhoneSpeedLimit.autoStartWaze(app)) return;
        Intent launch = app.getPackageManager().getLaunchIntentForPackage(pkg);
        if (launch == null) return;
        NotificationManager notifications = app.getSystemService(NotificationManager.class);
        notifications.createNotificationChannel(new NotificationChannel(
                ACCESS_CHANNEL, Vi.t("Alert source"), NotificationManager.IMPORTANCE_HIGH));
        PendingIntent open = PendingIntent.getActivity(app, ACCESS_NOTIFICATION, launch,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        notifications.notify(ACCESS_NOTIFICATION, new Notification.Builder(app, ACCESS_CHANNEL)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(Vi.t("Open Waze Mod for Android Auto alerts"))
                .setContentText(Vi.t(needsLocation ? "Allow location access in Waze Mod when parked"
                        : "Waze Mod could not start automatically. Tap when parked to open it."))
                .setContentIntent(open)
                .setOnlyAlertOnce(true)
                .setLocalOnly(true)
                .setAutoCancel(true)
                .build());
        wazeNoticeShown = true;
    }

    private void clearWazeNotice() {
        if (!wazeNoticeShown) return;
        getCarContext().getApplicationContext().getSystemService(NotificationManager.class)
                .cancel(ACCESS_NOTIFICATION);
        wazeNoticeShown = false;
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        // The old map-controls preference only governs the touch-based fallback.
        if (nativeRotary) return nativeControls();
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

    // CAL hosts can consume rotation and center before Maps sees them. Keep explicit
    // actions for those hosts, and leave focus traversal and zoom state to Maps.
    private Template nativeControls() {
        ActionStrip actions = new ActionStrip.Builder()
                .addAction(zooming ? zoomAction(true) : command("gs_chevron_left_vd_theme_24", android.R.drawable.ic_media_previous,
                        () -> maps.rotate(1)))
                .addAction(zooming ? zoomAction(false) : command("gs_chevron_right_vd_theme_24", android.R.drawable.ic_media_next,
                        () -> maps.rotate(-1)))
                .addAction(command("gs_check_vd_theme_24", android.R.drawable.checkbox_on_background,
                        () -> maps.key(KeyEvent.KEYCODE_DPAD_CENTER)))
                .addAction(command("gs_arrow_back_vd_theme_24", android.R.drawable.ic_menu_revert,
                        () -> maps.key(KeyEvent.KEYCODE_BACK)))
                .build();
        // Action.PAN hides the action strips on some hosts without forwarding input or Back.
        // Keep navigation in the template and send individual directions to Maps instead.
        ActionStrip.Builder tools = new ActionStrip.Builder();
        if (moving) {
            tools.addAction(direction("gs_keyboard_arrow_up_vd_theme_24", KeyEvent.KEYCODE_DPAD_UP))
                    .addAction(direction("gs_chevron_left_vd_theme_24", KeyEvent.KEYCODE_DPAD_LEFT))
                    .addAction(direction("gs_chevron_right_vd_theme_24", KeyEvent.KEYCODE_DPAD_RIGHT))
                    .addAction(direction("gs_keyboard_arrow_down_vd_theme_24", KeyEvent.KEYCODE_DPAD_DOWN));
        } else {
            tools.addAction(command("traffic_widget_icon_zoom_in", android.R.drawable.ic_menu_zoom,
                    () -> maps.openNativeControl(false)))
                    .addAction(command("car_only_ic_pan", android.R.drawable.ic_menu_directions,
                            () -> maps.openNativeControl(true)));
        }
        return new NavigationTemplate.Builder().setActionStrip(actions).setMapActionStrip(tools.build()).build();
    }

    private Action zoomAction(boolean in) {
        return command(in ? "gs_add_vd_theme_24" : "quantum_gm_ic_remove_black_24",
                in ? android.R.drawable.ic_menu_add : android.R.drawable.ic_menu_zoom, () -> {
            if (maps.zoomOpen() || maps.moveOpen()) maps.rotate(in ? 1 : -1);
        });
    }

    private Action direction(String name, int keyCode) {
        return command(name, android.R.drawable.ic_menu_directions, () -> maps.moveMap(keyCode));
    }

    private Action command(String name, int fallback, Runnable handler) {
        return new Action.Builder().setIcon(icon(name, fallback)).setOnClickListener(handler::run).build();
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
