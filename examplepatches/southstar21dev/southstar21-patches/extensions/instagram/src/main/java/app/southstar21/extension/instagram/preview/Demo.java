package app.southstar21.extension.instagram.preview;

import java.util.function.Consumer;

import app.southstar21.extension.instagram.settings.BooleanSetting;

/**
 * A "?" sheet's demo that shows a switch off or on, as the sheet's Off and On pick it. A touch on
 * the demo may flip it too, and tells the sheet.
 */
public interface Demo {
    void force(BooleanSetting setting, boolean on);

    void setOnToggled(Consumer<Boolean> listener);
}
