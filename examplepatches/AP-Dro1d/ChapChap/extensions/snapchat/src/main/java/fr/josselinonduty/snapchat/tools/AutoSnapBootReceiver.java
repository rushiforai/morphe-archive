package fr.josselinonduty.snapchat.tools;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import fr.josselinonduty.snapchat.ModOverlay;
import fr.josselinonduty.snapchat.Prefs;

/**
 * Re-arms the daily Auto-Snap alarm and resumes Fake Traveler after a reboot or app update.
 * Registered with BOOT_COMPLETED, LOCKED_BOOT_COMPLETED and MY_PACKAGE_REPLACED.
 */
public final class AutoSnapBootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Context app = context.getApplicationContext();
        try {
            AutoSnapScheduler.rescheduleIfEnabled(app);
        } catch (Throwable ignored) {
        }
        try {
            AutoSpotlightScheduler.rescheduleIfEnabled(app);
        } catch (Throwable ignored) {
        }
        try {
            Prefs.init(app);
            fr.josselinonduty.snapchat.travel.TravelSchedules.rescheduleAll(app);
        } catch (Throwable ignored) {
        }
        try {
            Prefs.init(app);
            if (Prefs.getBool(Prefs.SPOOFER_ENABLED, false)) {
                ModOverlay.ensureInit(app);
                // resumeNow() re-registers the mock providers; the 1.5 s app-start delay would
                // outlive this broadcast's process priority, so start immediately here.
                new Thread(() -> {
                    try {
                        fr.josselinonduty.snapchat.travel.LocationSpoofer.resumeNow(app);
                    } catch (Throwable ignored) {
                    }
                }, "SnapTweaksBootSpoof").start();
            }
        } catch (Throwable ignored) {
        }
    }
}
