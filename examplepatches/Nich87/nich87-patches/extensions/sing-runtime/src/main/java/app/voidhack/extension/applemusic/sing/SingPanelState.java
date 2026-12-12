package app.voidhack.extension.applemusic.sing;

final class SingPanelState<T> {
    enum Panel { MIX, SETUP, PREPARING, ERROR, FORMAT }

    // A tap on another Sing control transfers the pending activation to that control.
    private T activationOwner;

    static Panel current(boolean ready, boolean supported, boolean preparing, boolean failed) {
        if (ready) return supported ? Panel.MIX : Panel.FORMAT;
        if (preparing) return Panel.PREPARING;
        return failed ? Panel.ERROR : Panel.SETUP;
    }

    Panel onTap(T control, Panel current, boolean installed) {
        if (current == Panel.PREPARING || (current == Panel.SETUP && installed)) {
            activationOwner = control;
            return Panel.PREPARING;
        }
        activationOwner = null;
        return current;
    }

    void cancelActivation(T control) {
        if (activationOwner == control) activationOwner = null;
    }

    boolean consumeActivation(T control, Panel next) {
        if (activationOwner != control || next == Panel.PREPARING) return false;
        activationOwner = null;
        return next == Panel.MIX;
    }
}
