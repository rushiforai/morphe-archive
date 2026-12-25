/*
 * Copyright 2026 Duy-D3v
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.extension.smartlife;

import android.annotation.TargetApi;
import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.controls.Control;
import android.service.controls.ControlsProviderService;
import android.service.controls.DeviceTypes;
import android.service.controls.actions.ControlAction;
import android.service.controls.templates.StatelessTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Flow;
import java.util.function.Consumer;

/**
 * Exposes Close / Pause / Open rolling-door buttons in Android 11+ Lock Screen Device Controls,
 * allowing instant one-tap operation right from the lock screen without opening Smart Life.
 */
@TargetApi(Build.VERSION_CODES.R)
@SuppressWarnings("unused")
public final class RollingDoorControlsService extends ControlsProviderService {
    private static final String ID_PREFIX = "fakh_door_";

    @Override
    public Flow.Publisher<Control> createPublisherForAllAvailable() {
        return subscriber -> subscriber.onSubscribe(new Flow.Subscription() {
            private boolean done;

            @Override
            public void request(long n) {
                if (done || n <= 0) return;
                done = true;
                for (String slot : Arrays.asList(
                        RollingDoorStore.SLOT_OPEN,
                        RollingDoorStore.SLOT_PAUSE,
                        RollingDoorStore.SLOT_CLOSE
                )) {
                    subscriber.onNext(buildStateless(slot));
                }
                subscriber.onComplete();
            }

            @Override
            public void cancel() {
                done = true;
            }
        });
    }

    @Override
    public Flow.Publisher<Control> createPublisherFor(List<String> controlIds) {
        return subscriber -> subscriber.onSubscribe(new Flow.Subscription() {
            private boolean done;

            @Override
            public void request(long n) {
                if (done || n <= 0) return;
                done = true;
                for (String cid : controlIds) {
                    String slot = slotFromControlId(cid);
                    if (slot != null) {
                        subscriber.onNext(buildStateful(slot, null));
                    }
                }
                subscriber.onComplete();
            }

            @Override
            public void cancel() {
                done = true;
            }
        });
    }

    @Override
    public void performControlAction(String controlId, ControlAction action, Consumer<Integer> consumer) {
        String slot = slotFromControlId(controlId);
        if (slot == null) {
            consumer.accept(ControlAction.RESPONSE_FAIL);
            return;
        }
        if (RollingDoorStore.getCommand(this, slot) == null) {
            consumer.accept(ControlAction.RESPONSE_FAIL);
            return;
        }
        RollingDoorExecutor.executeAsync(this, slot, (ok, msg) -> {
            consumer.accept(ok ? ControlAction.RESPONSE_OK : ControlAction.RESPONSE_FAIL);
            RollingDoorWidgetProvider.refreshAll(this, ok ? ("Đã " + RollingDoorStore.slotLabelVi(slot).toLowerCase(Locale.ROOT)) : msg);
        });
    }

    private Control buildStateless(String slot) {
        String title = RollingDoorStore.getTitle(this) + " · " + RollingDoorStore.slotLabelVi(slot);
        return new Control.StatelessBuilder(ID_PREFIX + slot, configIntent())
                .setTitle(title)
                .setSubtitle(RollingDoorStore.getTitle(this))
                .setDeviceType(DeviceTypes.TYPE_GARAGE)
                .build();
    }

    private Control buildStateful(String slot, String statusOverride) {
        String title = RollingDoorStore.getTitle(this) + " · " + RollingDoorStore.slotLabelVi(slot);
        boolean ready = RollingDoorStore.getCommand(this, slot) != null;
        String status = statusOverride != null ? statusOverride : (ready ? "Sẵn sàng" : "Chưa ghi lệnh");
        Control.StatefulBuilder builder = new Control.StatefulBuilder(ID_PREFIX + slot, configIntent())
                .setTitle(title)
                .setSubtitle(RollingDoorStore.getTitle(this))
                .setDeviceType(DeviceTypes.TYPE_GARAGE)
                .setStatus(ready ? Control.STATUS_OK : Control.STATUS_DISABLED)
                .setStatusText(status)
                .setControlTemplate(new StatelessTemplate(ID_PREFIX + slot));
        // On Android 13+ (API 33), allow pressing directly from Lock Screen without unlocking.
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                Control.StatefulBuilder.class.getMethod("setAuthRequired", boolean.class).invoke(builder, false);
            } catch (Throwable ignored) {
            }
        }
        return builder.build();
    }

    private PendingIntent configIntent() {
        Intent i = new Intent(this, RollingDoorConfigActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        return PendingIntent.getActivity(
                this,
                301,
                i,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private static String slotFromControlId(String controlId) {
        if (controlId == null || !controlId.startsWith(ID_PREFIX)) return null;
        String slot = controlId.substring(ID_PREFIX.length());
        return RollingDoorStore.isValidSlot(slot) ? slot : null;
    }
}
