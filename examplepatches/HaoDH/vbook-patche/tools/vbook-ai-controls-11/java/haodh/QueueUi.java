package haodh;
import android.content.SharedPreferences;

/** Presentation/actions only. Rendering stays in the app's own Compose menu rows. */
public final class QueueUi {
    private static final java.util.WeakHashMap<Object, Boolean> watchers = new java.util.WeakHashMap<>();
    private static final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
    private static boolean posted;
    public static synchronized void watch(Object state) { watchers.put(state, Boolean.TRUE); }
    public static synchronized void unwatch(Object state) { watchers.remove(state); }
    public static synchronized void statusChanged() {
        if (posted || watchers.isEmpty()) return;
        posted = true;
        main.post(new Runnable() { public void run() {
            Object[] states;
            synchronized (QueueUi.class) { posted = false; states = watchers.keySet().toArray(); }
            for (Object state : states) {
                try {
                    Class<?> mutable = Class.forName("f5c");
                    int value = ((Number) mutable.getMethod("getValue").invoke(state)).intValue();
                    synchronized (QueueUi.class) { if (!watchers.containsKey(state)) continue; }
                    if (value == 0) { unwatch(state); continue; }
                    mutable.getMethod("setValue", Object.class).invoke(state, Integer.valueOf(value == Integer.MAX_VALUE ? 1 : value + 1));
                } catch (Exception error) { unwatch(state); }
            }
        }});
    }
    private static SharedPreferences prefs() throws Exception { return NativeAiQueue.preferences(); }
    private static boolean enabled() throws Exception { return prefs().getBoolean("enabled", false); }
    private static int count() throws Exception { return Math.max(1, Math.min(5, prefs().getInt("count", 3))); }
    private static boolean wifi() throws Exception { return prefs().getBoolean("wifi", true); }
    public static String title(int action) {
        switch (action) {
            case -1: return "‹ Cài đặt chương";
            case 0: case 9: return "Hàng đợi AI";
            case 1: return "Tự chuẩn bị chương tiếp";
            case 3: return "Chuẩn bị 3 chương";
            case 5: return "Chuẩn bị 5 chương";
            case 6: return "Chỉ dùng Wi-Fi";
            case 7: return NativeAiQueue.isPaused() ? "Tiếp tục" : "Tạm dừng";
            case 8: return "Hủy hàng đợi hiện tại";
            case 10: return "Biên tập lại chương này";
            case 11: case 15: return "Lỗi / thống kê AI";
            case 12: return "Bắt đầu biên tập lại";
            case 14: return "Thông tin AI";
            default: throw new IllegalArgumentException("Unknown queue menu action");
        }
    }
    public static String subtitle(int action) {
        if (action != 9) return null;
        try { return (enabled() ? NativeAiQueue.status() : "Đã tắt"); }
        catch (Exception error) { return "Không đọc được cài đặt hàng đợi"; }
    }
    public static String subtitle(int action, Object state) {
        if (action == 14) return NativeAiActions.message(state);
        if (action == 12) return "Có thể tính phí API. Giữ bản cũ nếu lỗi.";
        return subtitle(action);
    }
    public static int screen(Object state) { return NativeAiActions.screen(state); }
    public static Boolean checked(int action) {
        try {
            if (action == 1) return enabled();
            if (action == 3 || action == 5) return count() == action;
            if (action == 6) return wifi();
        } catch (Exception error) { android.util.Log.w("HaoDHQueue", error.getClass().getName()); }
        return null;
    }
    public static void perform(Object state, int action) {
        try {
            Class<?> mutable = Class.forName("f5c");
            int revision = ((Number) mutable.getMethod("getValue").invoke(state)).intValue();
            if (action == 0 || action == -1) NativeAiActions.close(state);
            if (action == 10) NativeAiActions.open(state, false);
            else if (action == 11 || action == 15) NativeAiActions.open(state, true);
            else if (action == 12) NativeAiActions.confirm(state);
            else if (action == 14) { }
            else if (action == 1) NativeAiQueue.configure(!enabled(), count(), wifi());
            else if (action == 3 || action == 5) NativeAiQueue.configure(enabled(), action, wifi());
            else if (action == 6) NativeAiQueue.configure(enabled(), count(), !wifi());
            else if (action == 7) { if (NativeAiQueue.isPaused()) NativeAiQueue.resume(); else NativeAiQueue.pause(); }
            else if (action == 8) NativeAiQueue.cancel();
            else if (action != -1 && action != 0 && action != 9) throw new IllegalArgumentException("Unknown queue menu action");
            mutable.getMethod("setValue", Object.class).invoke(state, Integer.valueOf(action == -1 ? 0 : revision == Integer.MAX_VALUE ? 1 : revision + 1));
        } catch (Exception error) { android.util.Log.w("HaoDHQueue", error.getClass().getName()); }
    }
}
