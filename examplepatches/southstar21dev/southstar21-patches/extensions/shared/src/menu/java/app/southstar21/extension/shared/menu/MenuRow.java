package app.southstar21.extension.shared.menu;

import android.app.Activity;

import java.util.function.Consumer;
import java.util.function.Supplier;

import app.southstar21.extension.shared.bar.Setting;

/** A row an app adds to the menu's first page: one of its settings, or something that opens. */
public final class MenuRow {
    /** A setting of the kit's types, shown the way they are everywhere; null for a row that opens something. */
    final Setting setting;
    final String icon, title, line;
    final Consumer<Activity> opens;
    Supplier<String> value;
    String heading = "";

    private MenuRow(Setting setting, String icon, String title, String line, Consumer<Activity> opens) {
        this.setting = setting;
        this.icon = icon;
        this.title = title;
        this.line = line;
        this.opens = opens;
    }

    /** A setting: a switch, a slider or a choice, by its type. */
    public static MenuRow of(Setting setting) {
        return new MenuRow(setting, null, setting.title, setting.summary, null);
    }

    /**
     * A row that does something when tapped.
     *
     * @param icon one of {@link MenuIcons}' line icons, by name
     * @param line a grey line under its name, or null
     */
    public static MenuRow opening(String icon, String title, String line, Consumer<Activity> opens) {
        return new MenuRow(null, icon, title, line, opens);
    }

    /** What it is set to now, under its name instead of its line. */
    public MenuRow value(Supplier<String> value) {
        this.value = value;
        return this;
    }

    /** Over the card it is on. Rows after each other with the same heading share a card. */
    public MenuRow under(String heading) {
        this.heading = heading == null ? "" : heading;
        return this;
    }

    /** What search and the menu know it by. */
    String key() {
        return setting != null ? setting.key : "row_" + title;
    }
}
