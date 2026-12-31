package app.morphe.extension.mapsautomotive.patches;

import android.service.notification.NotificationListenerService;

/**
 * The name that holds Android's notification access for the music card (patch "Music card"). With it, Maps may ask
 * Android which music app plays what ({@link MusicPlayer}); Android has no smaller permission for that.
 * <p>
 * The patch declares this service switched off (android:enabled="false"): Android keeps an access given to it by name,
 * but never starts it. So Maps gets no notification, and the car's start does not start Maps.
 */
public final class MusicAccess extends NotificationListenerService {
}
