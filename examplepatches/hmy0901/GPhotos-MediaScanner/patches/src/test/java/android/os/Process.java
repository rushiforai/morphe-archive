package android.os;

public class Process {
    public static final int THREAD_PRIORITY_BACKGROUND = 10;

    public static int myPid() {
        return 1000;
    }

    public static int myUid() {
        return 10000;
    }

    public static void setThreadPriority(int priority) {
    }
}
