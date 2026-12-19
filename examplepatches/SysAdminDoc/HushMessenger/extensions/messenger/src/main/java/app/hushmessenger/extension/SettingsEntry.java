package app.hushmessenger.extension;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;

/**
 * The way into settings for other apps and adb. SettingsActivity itself isn't exported: the extras that open its sheets
 * (the message log on a chat, Schedule a message to a chat) may only come from Messenger's own code. This screen passes
 * on a page and a section and nothing else, then closes without drawing. Launches through the app drawer entry, an
 * alias other apps can start too, get the same trim inside SettingsActivity.
 */
public final class SettingsEntry extends Activity {
    /** Longer than any section id the settings page uses, and short enough that the section store stays small. */
    static final int MAX_SECTION = 48;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        try {
            if (state == null) {
                Intent launch = getIntent();
                Intent settings = HostScreens.intentFor(this, HostScreens.SETTINGS).putExtras(allowedExtras(launch));
                // A start that empties the settings task, as the release walk's does, gets a fresh settings screen too.
                if (launch != null && (launch.getFlags() & Intent.FLAG_ACTIVITY_CLEAR_TASK) != 0) {
                    settings.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK);
                }
                startActivity(settings);
            }
        } catch (RuntimeException error) {
            Log.e("HushMessenger", "Can't open settings", error);
        }
        finish();
        overridePendingTransition(0, 0);
    }

    /**
     * True for a launch only Messenger's own code can make: by the settings screen's own name, which isn't exported, or
     * inside the stock host a Root Mount install runs settings in, which isn't either.
     */
    static boolean fromInside(Intent launch) {
        ComponentName component = launch == null ? null : launch.getComponent();
        if (component == null) return false;
        String name = component.getClassName();
        return SettingsActivity.class.getName().equals(name) || HostScreens.SCREEN_HOST.equals(name);
    }

    /** [launch] as settings read it when it came from outside: the same intent with only the page and a section. */
    static Intent trimmed(Intent launch) {
        return (launch == null ? new Intent() : new Intent(launch)).replaceExtras(allowedExtras(launch));
    }

    /** The page and a well-formed section from [launch], the only extras a launch from outside Messenger keeps. */
    static Bundle allowedExtras(Intent launch) {
        Bundle allowed = new Bundle();
        if (launch == null) return allowed;
        String page = null, section = null;
        try {
            page = launch.getStringExtra(SettingsReopen.EXTRA);
            section = launch.getStringExtra(SettingsActivity.OPEN_EXTRA);
        } catch (RuntimeException unreadable) {
            // Extras another app wrote can fail to unpack. Settings then open as if none were sent.
            Log.w("HushMessenger", "Ignoring the extras settings were opened with", unreadable);
        }
        if (page != null) allowed.putString(SettingsReopen.EXTRA, SettingsReopen.page(page));
        if (sectionId(section)) allowed.putString(SettingsActivity.OPEN_EXTRA, section);
        return allowed;
    }

    /** Whether [id] can be a section id at all: lower-case letters and underscores, short. Settings check it's real. */
    static boolean sectionId(String id) {
        if (id == null || id.isEmpty() || id.length() > MAX_SECTION) return false;
        for (int i = 0; i < id.length(); i++) {
            char c = id.charAt(i);
            if ((c < 'a' || c > 'z') && c != '_') return false;
        }
        return true;
    }
}
