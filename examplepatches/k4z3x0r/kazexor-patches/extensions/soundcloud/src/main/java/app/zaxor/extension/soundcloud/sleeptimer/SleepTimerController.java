// extensions/soundcloud/src/main/java/app/zaxor/extension/soundcloud/sleeptimer/SleepTimerController.java
// Java / Pure JVM / State controller for sleep timer dialog
// Derived from 2kshoka/morphe-patches (GPL-3.0).

package app.zaxor.extension.soundcloud.sleeptimer;

public final class SleepTimerController {
    public static final int ADD_MINUTES = 5;

    public interface Backend {
        boolean isRunning();
        void start(int minutes);
        void stop();
        void extend(int minutes);
    }

    private final Backend backend;
    private int startedPreset;

    public SleepTimerController(Backend backend) {
        this.backend = backend;
    }

    public boolean onCenterTap(int selectedMinutes) {
        if (backend.isRunning()) {
            backend.stop();
            startedPreset = 0;
            return false;
        }
        if (selectedMinutes < SleepTimerMath.MIN_MINUTES || selectedMinutes > SleepTimerMath.MAX_MINUTES) {
            return false;
        }
        backend.start(selectedMinutes);
        startedPreset = 0;
        return true;
    }

    public boolean onPreset(int minutes) {
        if (minutes < SleepTimerMath.MIN_MINUTES || minutes > SleepTimerMath.MAX_MINUTES) {
            return false;
        }
        backend.start(minutes);
        startedPreset = minutes;
        return true;
    }

    public boolean onAddTime() {
        if (!backend.isRunning()) return false;
        backend.extend(ADD_MINUTES);
        startedPreset = 0;
        return true;
    }

    public void sync() {
        if (!backend.isRunning()) startedPreset = 0;
    }

    public int startedPreset() {
        return backend.isRunning() ? startedPreset : 0;
    }
}
