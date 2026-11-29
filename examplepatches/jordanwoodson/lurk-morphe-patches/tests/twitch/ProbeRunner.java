import java.lang.reflect.InvocationTargetException;
import java.util.Arrays;

/**
 * Runs a probe's main and prints what it threw. Under app_process an uncaught exception goes to logcat and the
 * process is killed, so the shell shows "Killed" and nothing else; through this class the probe's own stack trace is
 * on standard output and the exit status is 1.
 * Usage: app_process /system/bin ProbeRunner <Probe class> [arguments]
 */
public final class ProbeRunner {
    public static void main(String[] args) {
        try {
            Class.forName(args[0]).getMethod("main", String[].class).invoke(null, (Object) Arrays.copyOfRange(args, 1, args.length));
        } catch (InvocationTargetException e) {
            fail(args[0], e.getCause());
        } catch (Throwable e) {
            fail(args[0], e);
        }
    }

    private static void fail(String probe, Throwable failure) {
        System.out.println("FAILED " + probe + ": " + failure);
        failure.printStackTrace(System.out);
        System.out.flush();
        System.exit(1);
    }
}
