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

import java.util.List;

/**
 * Main Android Auto screen listing all paired HotWired gear zones.
 */
public class HotWiredMainScreen extends Screen implements HotWiredStateManager.Listener, DefaultLifecycleObserver {

    private final HotWiredStateManager stateManager;

    public HotWiredMainScreen(@NonNull CarContext carContext) {
        super(carContext);
        this.stateManager = HotWiredStateManager.getInstance(carContext);
        getLifecycle().addObserver(this);
    }

    @Override
    public void onStart(@NonNull LifecycleOwner owner) {
        stateManager.addListener(this);
        stateManager.reloadPairedDevices();
        stateManager.connectAllDisconnected();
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
        List<HotWiredStateManager.GearZone> zones = stateManager.getZones();
        String error = stateManager.getLastError();

        if (zones.isEmpty()) {
            return new MessageTemplate.Builder(
                    "No paired HotWired gear found.\nPair your gear in the HotWired app on your phone first."
            )
                    .setTitle("HotWired")
                    .setHeaderAction(Action.APP_ICON)
                    .addAction(new Action.Builder()
                            .setTitle("Refresh")
                            .setOnClickListener(() -> {
                                stateManager.reloadPairedDevices();
                                stateManager.connectAllDisconnected();
                                invalidate();
                            })
                            .build())
                    .build();
        }

        ItemList.Builder listBuilder = new ItemList.Builder();
        for (final HotWiredStateManager.GearZone zone : zones) {
            Row.Builder row = new Row.Builder()
                    .setTitle(zone.displayName)
                    .addText(stateManager.formatZoneSummary(zone))
                    .setBrowsable(true)
                    .setOnClickListener(() -> {
                        if (!stateManager.isZoneConnected(zone)) {
                            stateManager.connectZone(zone);
                            CarToast.makeText(getCarContext(), "Connecting " + zone.displayName + "...", CarToast.LENGTH_SHORT).show();
                        }
                        getScreenManager().push(new HotWiredZoneScreen(getCarContext(), zone.id));
                    });
            listBuilder.addItem(row.build());
        }

        ActionStrip.Builder strip = new ActionStrip.Builder()
                .addAction(new Action.Builder()
                        .setTitle("All Off")
                        .setOnClickListener(() -> {
                            stateManager.turnAllOff();
                            CarToast.makeText(getCarContext(), "All gear turned OFF", CarToast.LENGTH_SHORT).show();
                        })
                        .build())
                .addAction(new Action.Builder()
                        .setTitle("Reconnect")
                        .setOnClickListener(() -> {
                            stateManager.reloadPairedDevices();
                            stateManager.connectAllDisconnected();
                            CarToast.makeText(getCarContext(), "Reconnecting gear...", CarToast.LENGTH_SHORT).show();
                        })
                        .build());

        String title = error != null ? ("HotWired — " + error) : "HotWired";

        return new ListTemplate.Builder()
                .setTitle(title)
                .setHeaderAction(Action.APP_ICON)
                .setActionStrip(strip.build())
                .setSingleList(listBuilder.build())
                .build();
    }
}
