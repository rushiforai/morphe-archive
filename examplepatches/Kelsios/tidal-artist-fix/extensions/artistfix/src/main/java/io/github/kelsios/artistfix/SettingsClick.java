package io.github.kelsios.artistfix;

/** A tap on {@link SettingsRow}. The patch makes this one of TIDAL's own functions without parameters. */
@SuppressWarnings("unused")
public final class SettingsClick {

    public Object invoke() {
        Hooks.openSettings();
        return Hooks.createNothing();
    }
}
