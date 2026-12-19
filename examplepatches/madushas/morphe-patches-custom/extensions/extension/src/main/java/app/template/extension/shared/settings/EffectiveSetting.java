package app.template.extension.shared.settings;

/** Saved preference alongside the value a hook must actually use now. */
public final class EffectiveSetting<T> {
    private final T saved;
    private final T effective;
    private final boolean installed;
    private final boolean ready;
    private final boolean paused;

    EffectiveSetting(T saved, T effective, boolean installed, boolean ready, boolean paused) {
        this.saved = saved;
        this.effective = effective;
        this.installed = installed;
        this.ready = ready;
        this.paused = paused;
    }

    public T saved() {
        return saved;
    }

    public T effective() {
        return effective;
    }

    public boolean installed() {
        return installed;
    }

    public boolean ready() {
        return ready;
    }

    public boolean paused() {
        return paused;
    }
}
