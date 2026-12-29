package app.agcclean.extension.heic;

import static app.agcclean.extension.heic.HeicPhoto.TAG;
import static app.agcclean.extension.heic.HeicPhoto.ms;

import android.util.Log;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Compresses photos one after the other on its own thread. Fill an `emptyPhoto`, pass it to `compress`, and fetch the `result` with the returned ticket.
 * A photo's pixels are kept until it is compressed, so that a new encoder can try again if the first one fails.
 */
final class BackgroundEncoder {
    /** One photo is compressed while the next one is filled. */
    private static final int PHOTOS = 2;
    /** An open encoder makes the next photo faster but holds memory. */
    private static final int KEEP_OPEN_SECONDS = 5;
    private static final int LONGEST_WAIT_SECONDS = 15;

    private final BlockingQueue<YuvPhoto> empty = new ArrayBlockingQueue<>(PHOTOS);
    private final Map<Integer, Future<HevcPicture>> results = new ConcurrentHashMap<>();
    private final ScheduledThreadPoolExecutor thread = new ScheduledThreadPoolExecutor(1);
    private int tickets;
    // Only used on the thread.
    private HevcEncoder encoder;
    private ScheduledFuture<?> closing;

    BackgroundEncoder() {
        for (int i = 0; i < PHOTOS; i++) empty.add(new YuvPhoto());
    }

    /** Waits until an earlier photo is compressed if there is no room. Pass the photo to `compress` or `giveBack`. */
    YuvPhoto emptyPhoto(int width, int height) throws InterruptedException, TimeoutException {
        YuvPhoto photo = empty.poll(LONGEST_WAIT_SECONDS, TimeUnit.SECONDS);
        if (photo == null) throw new TimeoutException("the encoder is stuck");
        try {
            photo.resize(width, height);
        } catch (OutOfMemoryError e) {
            giveBack(photo);
            throw new IllegalStateException(e);
        }
        return photo;
    }

    void giveBack(YuvPhoto photo) { empty.add(photo); }

    synchronized int compress(YuvPhoto photo) {
        int ticket = ++tickets;
        results.put(ticket, thread.submit(() -> {
            try {
                return compressNow(photo);
            } finally {
                giveBack(photo);
            }
        }));
        return ticket;
    }

    /** Waits for the photo. Each ticket works once. */
    HevcPicture result(int ticket) throws Exception {
        Future<HevcPicture> result = results.remove(ticket);
        if (result == null) throw new IllegalStateException("no photo for ticket " + ticket);
        return result.get(LONGEST_WAIT_SECONDS, TimeUnit.SECONDS);
    }

    private HevcPicture compressNow(YuvPhoto photo) throws Exception {
        if (closing != null) closing.cancel(false);
        try {
            return tryToCompress(photo);
        } catch (Exception e) {
            Log.w(TAG, "trying again with a new encoder", e);
            closeEncoder();
            return tryToCompress(photo);
        } finally {
            closing = thread.schedule(this::freeMemory, KEEP_OPEN_SECONDS, TimeUnit.SECONDS);
        }
    }

    private HevcPicture tryToCompress(YuvPhoto photo) throws Exception {
        long start = System.nanoTime();
        if (encoder != null && (encoder.width != photo.width || encoder.height != photo.height)) closeEncoder();
        if (encoder == null) encoder = new HevcEncoder(photo.width, photo.height);
        long opened = System.nanoTime();
        HevcPicture picture = encoder.encode(photo);
        Log.i(TAG, "compressed to " + picture.data.length / 1000 + " kB, open " + ms(start, opened) + ", photo " + ms(opened, System.nanoTime()) + " ms");
        return picture;
    }

    private void freeMemory() {
        closeEncoder();
        // Taken out one by one, so that a photo being filled right now keeps its memory.
        for (int i = 0; i < PHOTOS; i++) {
            YuvPhoto photo = empty.poll();
            if (photo == null) return;
            photo.freeMemory();
            giveBack(photo);
        }
    }

    private void closeEncoder() {
        if (encoder != null) encoder.close();
        encoder = null;
    }
}
