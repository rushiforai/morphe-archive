package app.tweakbox.extension.reddit;

import android.graphics.Bitmap;
import android.graphics.Rect;
import android.os.Handler;
import android.os.HandlerThread;
import android.view.PixelCopy;
import android.view.View;
import android.view.Window;

/** A single read of the last chat frame. It can finish while the main thread rebuilds results. */
final class ChatRoomCapture {
    private static Handler worker;
    private Bitmap image;
    private boolean done, claimed;

    private static synchronized Handler worker() {
        if (worker == null) {
            HandlerThread thread = new HandlerThread("tweakbox-chat-capture");
            thread.start();
            worker = new Handler(thread.getLooper());
        }
        return worker;
    }

    ChatRoomCapture(Window window, View content) {
        final int[] location = new int[2];
        content.getLocationInWindow(location);
        final Rect bounds = new Rect(location[0], location[1],
                location[0] + content.getWidth(), location[1] + content.getHeight());
        if (bounds.isEmpty()) {
            done = true;
            return;
        }
        final Handler handler = worker();
        handler.post(() -> copy(window, content, bounds, handler));
    }

    private void copy(Window window, View content, Rect bounds, Handler handler) {
        synchronized (this) {
            if (claimed) return;
        }
        Bitmap allocated = null;
        try {
            allocated = Bitmap.createBitmap(bounds.width(), bounds.height(), Bitmap.Config.ARGB_8888);
            final Bitmap target = allocated;
            PixelCopy.request(window, bounds, target, result -> {
                if (result == PixelCopy.SUCCESS) {
                    target.prepareToDraw();
                    finish(content, target);
                } else {
                    target.recycle();
                    finish(content, null);
                }
            }, handler);
        } catch (RuntimeException | OutOfMemoryError failed) {
            if (allocated != null) allocated.recycle();
            finish(content, null);
        }
    }

    private synchronized void finish(View content, Bitmap bitmap) {
        done = true;
        if (claimed) {
            if (bitmap != null) bitmap.recycle();
            return;
        }
        image = bitmap;
        content.postInvalidateOnAnimation();
    }

    synchronized boolean ready() { return done; }

    /** Closing, timeout and success all claim once. A late callback disposes its own copy. */
    synchronized Bitmap take() {
        claimed = true;
        final Bitmap result = image;
        image = null;
        return result;
    }
}
