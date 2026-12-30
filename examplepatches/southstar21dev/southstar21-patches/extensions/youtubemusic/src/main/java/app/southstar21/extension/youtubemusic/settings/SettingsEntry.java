package app.southstar21.extension.youtubemusic.settings;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.util.AttributeSet;
import android.widget.FrameLayout;

import app.southstar21.extension.shared.settings.PatchesEntry;
import app.southstar21.extension.shared.settings.Tr;

/**
 * The menu's card at the top of YouTube Music's own Settings: the layout of a Preference that the
 * extension patch puts first in settings_headers.xml. It stands in the row, which has a background
 * and room of its own, so the card is the only button.
 */
@SuppressWarnings("unused") // By its name, from the layout.
public final class SettingsEntry extends FrameLayout {
    public SettingsEntry(Context context, AttributeSet attrs) {
        super(context, attrs);
        Activity activity = activity(context);
        if (activity == null) return;
        Settings.init(activity);
        Settings.applyMenuLanguage(activity);
        PatchesEntry entry = new PatchesEntry(activity);
        // YouTube Music's pages are black, in a light theme too.
        entry.setColors(0xFFFF0033, 0xFF000000, true);
        entry.setLine(SettingsEntry::line);
        entry.setOnClickListener(v -> SettingsMenu.show(activity, v));
        addView(entry, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
    }

    /** How many patches are on, as the menu's first page says it. */
    private static CharSequence line() {
        int on = 0, all = 0;
        for (PatchSettings patch : Patches.included()) {
            all++;
            if (patch.isOn()) on++;
        }
        return Tr.f(all == 1 ? "%1$s of %2$s patch on" : "%1$s of %2$s patches on", on, all);
    }

    private static Activity activity(Context context) {
        while (context instanceof ContextWrapper) {
            if (context instanceof Activity) return (Activity) context;
            context = ((ContextWrapper) context).getBaseContext();
        }
        return null;
    }
}
