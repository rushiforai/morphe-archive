package android.os;

public class StatFs {
    public static volatile long mockAvailableBytes = 64L * 1024L * 1024L * 1024L;

    public StatFs(String path) {}

    public long getAvailableBytes() {
        return mockAvailableBytes;
    }
}
