package haodh;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
public final class ReaderNotice {
    public static void failed(final Context context) {
        new Handler(Looper.getMainLooper()).post(new Runnable() {
            public void run() {
                Toast.makeText(context, "Biên tập AI chưa thành công. Đã giữ nguyên bản gốc; bạn có thể thử lại.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
