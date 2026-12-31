package app.hushmessenger.extension;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewGroup;
import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * #326 Your own Chats background. A picture picked in HushMessenger's settings shows behind the chat list, with a dim
 * layer over it so names and previews stay readable in dark and light mode. Messenger's tab pages have no background of
 * their own: the solid colour behind them belongs to a view further out. The home screen's view already goes inside
 * Swipe between tabs' frame, so the picture becomes that frame's background, and while Chats is the open tab the solid
 * colours on the full-size views between the frame and the list come off, each put back when another tab opens. The
 * header and the tab bar keep theirs, since neither covers the screen. A page Messenger opens over Chats in the same
 * place (Marketplace, Message requests, Spam) keeps its colour too, so the chat list under it stays hidden (#445).
 */
public final class ChatsBackground {
    static final String KEY = "chats_background";
    /** The dim picked, one of [DIMS], as a percentage of black or white over the picture. Nothing saved means [STANDARD]. */
    static final String DIM = "chats_background_dim";
    static final String[] DIMS = {"20", "40", "60", "80"};
    static final String STANDARD = "40";
    static final String PICTURE = "hushmessenger-chats-background.png";
    /** A phone screen's worth: sharp enough behind dimmed rows, and a small file. */
    static final int MAX_WIDTH = 1080, MAX_HEIGHT = 1920;
    /** Messenger's own name for the Chats tab in its bottom-bar tab enum. */
    static final String CHATS_TAB = "INBOX";
    /** A view stands between the picture and the list when it's about as wide as the frame and at least half as tall. */
    private static final float WIDE = 0.9f, TALL = 0.5f;
    private static final int DEPTH = 16;
    private static volatile boolean shown;

    private ChatsBackground() {}

    /** The tab on screen, as the home screen's own route reads it. */
    interface OpenTab {
        Object get() throws Throwable;
    }

    static boolean on() {
        return Settings.enabled(KEY);
    }

    static File file(Context context) {
        return new File(context.getFilesDir(), PICTURE);
    }

    static String picked() {
        String saved = Settings.preferences == null ? null : Settings.preferences.getString(DIM, null);
        for (String dim : DIMS) if (dim.equals(saved)) return dim;
        return STANDARD;
    }

    /** What the restart row compares: the picture's copy and the dim, which Messenger reads once as Chats opens. */
    static String inUse(Context context) {
        if (!Settings.wouldUse(KEY)) return "";
        String signature = TabIcons.signature(file(context));
        return (signature == null ? "none" : signature) + "\n" + DIM + "=" + picked() + "\n";
    }

    /** The home screen frame read its picture as it was built, so nothing is held between runs. */
    static void forget() {}

    /**
     * Puts the picture on [frame], the view around the home screen's [root], and hands back what keeps the list
     * see-through as tabs change. Null with the switch off, Pause, safe mode or no picture picked, which leaves every
     * background as Messenger set it. [openTab] answers the tab on screen.
     */
    static Keeper dress(ViewGroup frame, View root, OpenTab openTab) {
        try {
            if (!on()) return null;
            File copy = file(frame.getContext());
            if (!copy.isFile()) {
                android.util.Log.i("HushMessenger", KEY + ": no picture picked yet, so Chats keeps Messenger's background");
                return null;
            }
            Keeper keeper = new Keeper(frame, root, openTab, new Backdrop(Integer.parseInt(picked()), night(frame)));
            frame.setBackground(keeper.backdrop);
            load(copy, frame, keeper.backdrop);
            return keeper;
        } catch (Throwable error) {
            Settings.hookFailed(KEY, "Can't put your picture behind the chat list", error);
            return null;
        }
    }

    private static boolean night(View view) {
        int mode = view.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    /**
     * Reads the copy off the main thread, then lets the frame draw it. A copy that won't decode leaves the stock look.
     * The answer goes through the main looper, not the frame: Messenger builds the frame before it attaches it, and a
     * detached view holds its posts until it's attached, which a frame Messenger drops never is.
     */
    private static void load(File copy, View frame, Backdrop backdrop) {
        Thread reader = new Thread(() -> {
            Bitmap read = null;
            try {
                read = BitmapFactory.decodeFile(copy.getPath());
            } catch (RuntimeException | OutOfMemoryError error) {
                android.util.Log.w("HushMessenger", KEY + ": can't read the picture: " + error.getClass().getSimpleName());
            }
            Bitmap picture = read == null || read.getWidth() <= 0 || read.getHeight() <= 0 ? null : read;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                if (picture == null) {
                    Settings.hookFailed(KEY, "Can't read your Chats background", new IllegalStateException("the picture didn't decode"));
                    return;
                }
                backdrop.picture = picture;
                frame.invalidate();
            });
        }, "HushMessengerChatsBackground");
        reader.setDaemon(true);
        reader.start();
    }

    /** Whether [tab] is the Chats tab. */
    static boolean chats(Object tab) {
        return tab instanceof Enum && CHATS_TAB.equals(((Enum<?>) tab).name());
    }

    /**
     * Keeps the list see-through while Chats is open. The frame calls [laidOut] after each layout, which is when a tab's
     * page comes or goes.
     */
    static final class Keeper {
        final ViewGroup frame;
        final View root;
        final OpenTab openTab;
        final Backdrop backdrop;
        /** The solid backgrounds taken off, each with its view, to put back when another tab opens. */
        final Map<View, Drawable> taken = new LinkedHashMap<>();

        Keeper(ViewGroup frame, View root, OpenTab openTab, Backdrop backdrop) {
            this.frame = frame;
            this.root = root;
            this.openTab = openTab;
            this.backdrop = backdrop;
        }

        void laidOut() {
            try {
                boolean wanted = on() && chats(openTab.get());
                if (!wanted) {
                    putBack();
                    return;
                }
                int width = frame.getWidth(), height = frame.getHeight();
                if (width <= 0 || height <= 0) return;
                int before = taken.size();
                clear(root, width, height, 0);
                boolean changed = !backdrop.showing || taken.size() != before;
                backdrop.showing = true;
                if (changed) frame.invalidate();
                Settings.activeAt.put(KEY, System.currentTimeMillis());
                if (!shown) {
                    shown = true;
                    android.util.Log.i("HushMessenger", KEY + ": put your picture behind the chat list, " + taken.size()
                        + " solid backgrounds taken off");
                }
            } catch (Throwable error) {
                putBack();
                Settings.hookFailed(KEY, "Can't keep your picture behind the chat list", error);
            }
        }

        /** Takes the solid colour off [view] and the views in it that cover the screen, keeping each to put back. */
        private void clear(View view, int width, int height, int depth) {
            if (depth > DEPTH || view.getVisibility() != View.VISIBLE) return;
            if (view.getWidth() < width * WIDE || view.getHeight() < height * TALL) return;
            Drawable background = view.getBackground();
            if (background instanceof ColorDrawable && Color.alpha(((ColorDrawable) background).getColor()) == 255) {
                taken.put(view, background);
                if (backdrop.surface == 0) backdrop.surface = ((ColorDrawable) background).getColor();
                view.setBackground(null);
            }
            if (!(view instanceof ViewGroup)) return;
            ViewGroup group = (ViewGroup) view;
            List<View> pages = new ArrayList<>();
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                if (!page(child, width, height)) {
                    clear(child, width, height, depth + 1);
                } else if (stackedOver(child, pages, width, height)) {
                    // #445: Marketplace, Message requests and Spam open as a page over Chats while the route still says
                    // Chats. That page keeps Messenger's colour, or the chat list under it shows through.
                    giveBack(child);
                } else {
                    pages.add(child);
                    clear(child, width, height, depth + 1);
                }
            }
        }

        /** A full-size view with views inside it, the shape of a tab's page or a page opened over one. */
        private static boolean page(View view, int width, int height) {
            return view instanceof ViewGroup && ((ViewGroup) view).getChildCount() > 0 && view.getVisibility() == View.VISIBLE
                && view.getWidth() >= width * WIDE && view.getHeight() >= height * TALL;
        }

        /** Whether [view] is laid out in the same place as a page drawn before it, so it covers that page. */
        private static boolean stackedOver(View view, List<View> pages, int width, int height) {
            for (View below : pages) {
                if (Math.abs(view.getLeft() - below.getLeft()) < width * (1 - WIDE)
                    && Math.abs(view.getTop() - below.getTop()) < height * (1 - WIDE)) return true;
            }
            return false;
        }

        /** The colours taken off [view] and the views in it go back. */
        private void giveBack(View view) {
            java.util.Iterator<Map.Entry<View, Drawable>> each = taken.entrySet().iterator();
            while (each.hasNext()) {
                Map.Entry<View, Drawable> entry = each.next();
                if (!inside(entry.getKey(), view)) continue;
                if (entry.getKey().getBackground() == null) entry.getKey().setBackground(entry.getValue());
                each.remove();
            }
        }

        private static boolean inside(View view, View outer) {
            for (Object at = view; at instanceof View; at = ((View) at).getParent()) {
                if (at == outer) return true;
            }
            return false;
        }

        /** Every background taken off goes back, and the frame stops drawing the picture. */
        void putBack() {
            boolean was = backdrop.showing || !taken.isEmpty();
            for (Map.Entry<View, Drawable> each : taken.entrySet()) {
                if (each.getKey().getBackground() == null) each.getKey().setBackground(each.getValue());
            }
            taken.clear();
            backdrop.showing = false;
            if (was) frame.invalidate();
        }
    }

    /**
     * The frame's background: the picture cropped to fill it, with black or white over it by the dim picked. Before the
     * picture is read it draws the colour it took the place of, so Chats doesn't flash the window behind it.
     */
    static final class Backdrop extends Drawable {
        final int dim;
        final boolean night;
        volatile Bitmap picture;
        boolean showing;
        /** The first solid colour taken off on the way to the list, or 0 before one was. */
        int surface;
        private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG);
        private final Rect source = new Rect();

        Backdrop(int dimPercent, boolean night) {
            this.dim = Math.max(0, Math.min(100, dimPercent));
            this.night = night;
        }

        /** The layer over the picture: black in dark mode, white in light, as Messenger's own background would be. */
        int veil() {
            boolean dark = surface != 0 ? luminance(surface) < 0.5f : night;
            int alpha = Math.round(dim * 255 / 100f);
            return dark ? Color.argb(alpha, 0, 0, 0) : Color.argb(alpha, 255, 255, 255);
        }

        private static float luminance(int color) {
            return (0.2126f * Color.red(color) + 0.7152f * Color.green(color) + 0.0722f * Color.blue(color)) / 255f;
        }

        @Override
        public void draw(Canvas canvas) {
            if (!showing) return;
            Rect bounds = getBounds();
            Bitmap drawn = picture;
            if (drawn == null || drawn.isRecycled()) {
                if (surface != 0) canvas.drawColor(surface);
                return;
            }
            crop(drawn.getWidth(), drawn.getHeight(), bounds.width(), bounds.height(), source);
            canvas.drawBitmap(drawn, source, bounds, paint);
            canvas.drawColor(veil());
        }

        /** The middle part of a [width] by [height] picture with the shape of the [boxWidth] by [boxHeight] it fills. */
        static void crop(int width, int height, int boxWidth, int boxHeight, Rect into) {
            if (boxWidth <= 0 || boxHeight <= 0) {
                into.set(0, 0, width, height);
                return;
            }
            float scale = Math.max(boxWidth / (float) width, boxHeight / (float) height);
            int keptWidth = Math.min(width, Math.round(boxWidth / scale));
            int keptHeight = Math.min(height, Math.round(boxHeight / scale));
            int left = (width - keptWidth) / 2, top = (height - keptHeight) / 2;
            into.set(left, top, left + keptWidth, top + keptHeight);
        }

        @Override
        public void setAlpha(int alpha) {}

        @Override
        public void setColorFilter(ColorFilter filter) {}

        @Override
        public int getOpacity() {
            return PixelFormat.TRANSLUCENT;
        }
    }
}
