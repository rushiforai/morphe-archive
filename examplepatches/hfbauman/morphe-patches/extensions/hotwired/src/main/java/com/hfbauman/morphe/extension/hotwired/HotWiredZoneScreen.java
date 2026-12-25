package com.hfbauman.morphe.extension.hotwired;

import androidx.annotation.NonNull;
import androidx.car.app.CarContext;
import androidx.car.app.CarToast;
import androidx.car.app.Screen;
import androidx.car.app.model.Action;
import androidx.car.app.model.ActionStrip;
import androidx.car.app.model.ItemList;
import androidx.car.app.model.ListTemplate;
import androidx.car.app.model.MessageTemplate;
import androidx.car.app.model.Row;
import androidx.car.app.model.Template;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;

/**
 * Zone heat control screen with glove-friendly presets (Off / Low / Med / High / Max)
 * plus -1 / +1 fine control in the ActionStrip.
 */
public class HotWiredZoneScreen extends Screen implements HotWiredStateManager.Listener, DefaultLifecycleObserver {

    private final HotWiredStateManager stateManager;
    private final String zoneId;

    public HotWiredZoneScreen(@NonNull CarContext carContext, @NonNull String zoneId) {
        super(carContext);
        this.stateManager = HotWiredStateManager.getInstance(carContext);
        this.zoneId = zoneId;
        getLifecycle().addObserver(this);
    }

    @Override
    public void onStart(@NonNull LifecycleOwner owner) {
        stateManager.addListener(this);
        HotWiredStateManager.GearZone zone = stateManager.findZone(zoneId);
        if (zone != null && !stateManager.isZoneConnected(zone)) {
            stateManager.connectZone(zone);
        }
        invalidate();
    }

    @Override
    public void onStop(@NonNull LifecycleOwner owner) {
        stateManager.removeListener(this);
    }

    @Override
    public void onStateChanged() {
        invalidate();
    }

    @NonNull
    @Override
    public Template onGetTemplate() {
        final HotWiredStateManager.GearZone zone = stateManager.findZone(zoneId);
        if (zone == null) {
            return new MessageTemplate.Builder("Gear zone no longer paired.")
                    .setTitle("HotWired")
                    .setHeaderAction(Action.BACK)
                    .build();
        }

        final boolean connected = stateManager.isZoneConnected(zone);
        final boolean isOn = stateManager.isZoneOn(zone);
        final int currentLevel = stateManager.getZoneLevel(zone);

        String title;
        if (!connected) {
            title = zone.displayName + " (Disconnected)";
        } else if (isOn) {
            title = zone.displayName + " — Level " + currentLevel + "/10";
        } else {
            title = zone.displayName + " — OFF";
        }

        if (!connected) {
            return new MessageTemplate.Builder(
                    stateManager.isConnecting()
                            ? "Connecting to " + zone.displayName + "..."
                            : zone.displayName + " is not connected.\nMake sure your gear is powered on."
            )
                    .setTitle(title)
                    .setHeaderAction(Action.BACK)
                    .addAction(new Action.Builder()
                            .setTitle("Connect")
                            .setOnClickListener(() -> {
                                stateManager.connectZone(zone);
                                invalidate();
                            })
                            .build())
                    .build();
        }

        ItemList.Builder listBuilder = new ItemList.Builder();
        listBuilder.addItem(buildPresetRow(zone, "Off", !isOn, false, 0));
        listBuilder.addItem(buildPresetRow(zone, "Low (Level 2)", isOn && currentLevel == 2, true, 2));
        listBuilder.addItem(buildPresetRow(zone, "Medium (Level 5)", isOn && currentLevel == 5, true, 5));
        listBuilder.addItem(buildPresetRow(zone, "High (Level 8)", isOn && currentLevel == 8, true, 8));
        listBuilder.addItem(buildPresetRow(zone, "Max (Level 10)", isOn && currentLevel == 10, true, 10));

        ActionStrip.Builder strip = new ActionStrip.Builder()
                .addAction(new Action.Builder()
                        .setTitle("- 1")
                        .setOnClickListener(() -> {
                            int next = isOn ? currentLevel - 1 : 0;
                            if (next <= 0) {
                                stateManager.setZoneLevel(zone, false, 0);
                            } else {
                                stateManager.setZoneLevel(zone, true, next);
                            }
                        })
                        .build())
                .addAction(new Action.Builder()
                        .setTitle("+ 1")
                        .setOnClickListener(() -> {
                            int next = isOn ? Math.min(10, currentLevel + 1) : 1;
                            stateManager.setZoneLevel(zone, true, next);
                        })
                        .build());

        return new ListTemplate.Builder()
                .setTitle(title)
                .setHeaderAction(Action.BACK)
                .setActionStrip(strip.build())
                .setSingleList(listBuilder.build())
                .build();
    }

    private Row buildPresetRow(
            final HotWiredStateManager.GearZone zone,
            final String label,
            final boolean active,
            final boolean on,
            final int level
    ) {
        Row.Builder row = new Row.Builder()
                .setTitle(active ? ("• " + label) : label)
                .setOnClickListener(() -> {
                    boolean sent = stateManager.setZoneLevel(zone, on, level);
                    if (!sent) {
                        CarToast.makeText(getCarContext(), "Not connected", CarToast.LENGTH_SHORT).show();
                    }
                });
        if (active) {
            row.addText("Active");
        }
        return row.build();
    }
}
