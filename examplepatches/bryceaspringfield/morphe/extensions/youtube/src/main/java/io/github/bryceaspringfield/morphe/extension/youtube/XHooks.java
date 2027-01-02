package io.github.bryceaspringfield.morphe.extension.youtube;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.patches.components.Filter;

@SuppressWarnings("unused")
public final class XHooks {

    private XHooks() {
    }

    public static boolean homePlaylists(boolean morphe) {
        try {
            return morphe || XSettings.HIDE_HOME_PLAYLISTS.get() && XSettings.APPLY_HOME.get() && XFilter.onHome();
        } catch (Exception e) {
            Logger.printException(() -> "YouTube Extras: Home playlist card filter failed", e);
            return morphe;
        }
    }

    public static Filter[] addFilters(Filter[] morphe) {
        try {
            Filter[] extra = {new XFilter(), new XLayoutFilter()};
            Filter[] out = new Filter[morphe.length + extra.length];
            System.arraycopy(morphe, 0, out, 0, morphe.length);
            System.arraycopy(extra, 0, out, morphe.length, extra.length);
            return out;
        } catch (Throwable t) {
            Logger.printException(() -> "YouTube Extras: filters not added", t);
            return morphe;
        }
    }
}
