package app.southstar21.extension.instagram.preview;

import app.southstar21.extension.instagram.settings.Setting;

/** A page's header that's told about each change made in the menu, so it can act it out. */
public interface Changes {
    void changed(Setting setting);
}
