package app.dutchpharaoh.extension.maps;

import android.content.res.AssetFileDescriptor;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.os.SystemClock;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * Satellite pictures, which come along in the app: NASA Earth Observatory's Blue Marble, which is free to use.
 * They go as far as the globe needs, so nothing is fetched. Everything but Request is on the GL thread.
 */
final class Tiles {
    static final int HIGHEST = 6;
    /** Not one picture but all of them; the name keeps it from being compressed, so that it can be read in place. */
    private static final String PACK = "globe.webp";
    private static final int KEEP = 380, UPLOADS_PER_FRAME = 8;
    private static final long RETRY_AFTER = 5000;

    private static final class Tile {
        final int level, x, y;
        int texture;
        boolean loading;
        long failedAt;
        /** The last frame that asked for it. */
        volatile int wantedIn;
        volatile Bitmap bitmap;
        volatile boolean done, skipped;

        Tile(int level, int x, int y) {
            this.level = level;
            this.x = x;
            this.y = y;
        }
    }

    /** Coarse pictures first, as they fill the screen soonest; then the newest, as that is what is looked at now. */
    private final class Request implements Runnable, Comparable<Request> {
        final Tile tile;
        final int number;

        Request(Tile tile, int number) {
            this.tile = tile;
            this.number = number;
        }

        @Override
        public void run() {
            load(tile);
        }

        @Override
        public int compareTo(Request other) {
            return tile.level != other.tile.level ? tile.level - other.tile.level : other.number - number;
        }
    }

    private final File cache;
    private final AssetManager assets;
    private FileChannel pack;
    private long packStart;
    /** Its file closes along with it. */
    private AssetFileDescriptor keep;
    private volatile String problem = "";
    private final Runnable changed, changedLater;
    private final Map<Integer, Tile> tiles = new LinkedHashMap<>(64, 0.75f, true);
    private final ExecutorService loaders;
    private int uploads, requests;
    private volatile int frame;

    Tiles(AssetManager assets, File cache, Runnable changed, Runnable changedLater) {
        this.assets = assets;
        this.cache = cache;
        this.changed = changed;
        this.changedLater = changedLater;
        ThreadPoolExecutor pool = new ThreadPoolExecutor(3, 3, 20, TimeUnit.SECONDS, new PriorityBlockingQueue<>(), task -> {
            Thread thread = new Thread(task, "globe-tiles");
            thread.setDaemon(true);
            return thread;
        });
        pool.allowCoreThreadTimeOut(true);
        loaders = pool;
    }

    /** The GL context is new, and all textures went with the old one. */
    void forgetTextures() {
        tiles.clear();
    }

    /** Before each frame. Makes room when too much is kept. */
    void startFrame() {
        uploads = 0;
        frame++;
        Iterator<Tile> oldest = tiles.values().iterator();
        while (tiles.size() > KEEP && oldest.hasNext()) {
            Tile tile = oldest.next();
            if (tile.level <= 2 || tile.loading) continue;
            if (tile.texture != 0) GLES20.glDeleteTextures(1, new int[] {tile.texture}, 0);
            oldest.remove();
        }
    }

    /** The tile's texture, or 0 while there is none; then asks for it if told to. */
    int texture(int level, int x, int y, boolean want) {
        int key = level << 24 | x << 12 | y;
        Tile tile = tiles.get(key);
        if (tile == null) {
            if (!want) return 0;
            tile = new Tile(level, x, y);
            tiles.put(key, tile);
        }
        if (tile.texture != 0) return tile.texture;
        long now = SystemClock.uptimeMillis();
        if (tile.loading && tile.done) {
            Bitmap bitmap = tile.bitmap;
            if (bitmap != null) {
                if (uploads >= UPLOADS_PER_FRAME) {
                    changed.run();
                    return 0;
                }
                uploads++;
                tile.texture = upload(bitmap);
                bitmap.recycle();
                tile.bitmap = null;
                tile.loading = false;
                return tile.texture;
            }
            tile.loading = false;
            tile.failedAt = tile.skipped ? 0 : now;
        }
        if (want) {
            tile.wantedIn = frame;
            if (!tile.loading && (tile.failedAt == 0 || now - tile.failedAt > RETRY_AFTER)) {
                tile.loading = true;
                tile.done = false;
                tile.skipped = false;
                loaders.execute(new Request(tile, ++requests));
            }
        }
        return 0;
    }

    static int upload(Bitmap bitmap) {
        int[] texture = new int[1];
        GLES20.glGenTextures(1, texture, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture[0]);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);
        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0);
        return texture[0];
    }

    private void load(Tile tile) {
        try {
            if (tile.level > 2 && frame - tile.wantedIn > 2) {
                tile.skipped = true;
                return;
            }
            tile.bitmap = picture(tile);
            problem = "";
        } catch (Throwable t) {
            Log.w("MapsGlobe", "tile " + tile.level + "/" + tile.y + "/" + tile.x, t);
            problem = String.valueOf(t);
            if (problem.length() > 50) problem = problem.substring(0, 50);
            // Nothing else may ask for a new frame, and without one there is no new try.
            changedLater.run();
        } finally {
            tile.done = true;
            changed.run();
        }
    }

    private Bitmap picture(Tile tile) throws IOException {
        open();
        // Levels 1 up to the one before hold 4 + 16 + ... tiles.
        int number = ((1 << 2 * tile.level) - 4) / 3 + (tile.y << tile.level) + tile.x;
        ByteBuffer place = read(number * 8L, 8).order(ByteOrder.LITTLE_ENDIAN);
        int from = place.getInt(0), length = place.getInt(4);
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap bitmap = BitmapFactory.decodeByteArray(read(from, length).array(), 0, length, options);
        if (bitmap == null) throw new IOException("no picture");
        return bitmap;
    }

    /** Safe from several threads at once, as it names its place instead of moving to it. */
    private ByteBuffer read(long from, int length) throws IOException {
        ByteBuffer data = ByteBuffer.allocate(length);
        while (data.hasRemaining()) {
            if (pack.read(data, packStart + from + data.position()) < 0) throw new IOException("pack too short");
        }
        return data;
    }

    private synchronized void open() throws IOException {
        if (pack != null) return;
        try {
            AssetFileDescriptor inside = assets.openFd(PACK);
            packStart = inside.getStartOffset();
            pack = new FileInputStream(inside.getFileDescriptor()).getChannel();
            keep = inside;
        } catch (IOException compressed) {
            // Something packed the app anew with this compressed, so that it can't be read in place.
            File copy = new File(cache, PACK), part = new File(cache, PACK + ".part");
            try (InputStream in = assets.open(PACK)) {
                // An asset says at once how long all of it is.
                if (copy.length() != in.available()) {
                    try (FileOutputStream out = new FileOutputStream(part)) {
                        byte[] buffer = new byte[65536];
                        for (int n; (n = in.read(buffer)) > 0; ) out.write(buffer, 0, n);
                    }
                    if (!part.renameTo(copy)) throw new IOException("no room for pack");
                }
            }
            packStart = 0;
            pack = new FileInputStream(copy).getChannel();
        }
    }

    /** Who made the pictures, and what is wrong if anything is. */
    String credit() {
        return problem.isEmpty() ? "NASA Earth Observatory" : "NASA Earth Observatory [" + problem + "]";
    }
}
