package android.os;

public class Handler {
    public Handler(Looper looper) {}
    public void removeCallbacks(Runnable callback) {}
    public boolean postDelayed(Runnable callback, long delay) {
        callback.run();
        return true;
    }
}
