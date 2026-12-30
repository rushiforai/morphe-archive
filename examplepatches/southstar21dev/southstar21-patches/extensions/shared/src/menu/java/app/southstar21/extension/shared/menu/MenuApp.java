package app.southstar21.extension.shared.menu;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;

import java.util.Collections;
import java.util.List;

import app.southstar21.extension.shared.bar.BarApp;
import app.southstar21.extension.shared.bar.Setting;
import app.southstar21.extension.shared.community.CommunityApp;

/** What the settings menu has to know about the app it is in. Only the bar and the version are needed. */
public class MenuApp {
    /** The app as the bar kit knows it: its name, its theme, where its settings are. */
    public final BarApp bar;
    /** The patches' version, e.g. {@code BuildConfig.PATCHES_VERSION}. */
    public final String version;

    public MenuApp(BarApp bar, String version) {
        this.bar = bar;
        this.version = version == null || version.isEmpty() ? "" : version.startsWith("v") ? version : "v" + version;
    }

    /** The app's name as its users know it. */
    public final String name() {
        return bar.name();
    }

    /** The app's icon, on the About page. Null for none. */
    public Drawable icon(Context context) {
        try {
            return context.getPackageManager().getApplicationIcon(context.getPackageName());
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * What other patch bundles do that this one does too, clashing now or not, or null for no
     * Compatibility page. Asked each time a page that shows it is built, so it has to be quick.
     */
    public List<Overlap> overlaps(Context context) {
        return null;
    }

    /** Which versions of the other bundles the overlaps were checked with, under them. Null for no such line. */
    public String checkedWith() {
        return null;
    }

    /** The app's own rows, on the first page under the bar's. */
    public List<MenuRow> rows() {
        return Collections.emptyList();
    }

    /**
     * Whether this build has {@code setting}: no when the patch behind it isn't in the app. The menu, its search
     * and Reset all leave out what it doesn't have. What the bar doesn't offer ({@link BarApp#offers}) is out too.
     */
    public boolean has(Setting setting) {
        return true;
    }

    /**
     * Why {@code setting} does nothing right now, whatever it's set to, in a sentence ("Morphe hides the bar on
     * scroll already."), or null while it works. Its row says so with a warning sign. The setting can still be
     * changed: it counts once the reason is gone. Asked often, so it has to be quick.
     */
    public String withoutEffect(Context context, Setting setting) {
        return null;
    }

    /** What Community is told about the app, or null while it has no reports. */
    protected CommunityApp community() {
        return null;
    }

    final boolean shows(Setting setting) {
        return bar.offers(setting.key) && has(setting);
    }

    /** What its row warns of: that it does nothing now, or else the setting's own caution. Null for nothing. */
    final String warning(Context context, Setting setting) {
        String reason = withoutEffect(context, setting);
        if (reason != null) return reason;
        return setting.caution != null && setting.cautionWhen != null && setting.cautionWhen.getAsBoolean() ? setting.caution : null;
    }

    final SharedPreferences state(Context context) {
        return bar.state(context.getApplicationContext());
    }
}
