package app.x70ny0.extension.pressreader;

import android.app.Activity;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;

import java.io.File;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Layout fixes for the Android 15 edge-to-edge layout in PressReader 7.3 (Jornal de Notícias and
 * O Jogo).
 *
 * The stock MainActivity inset listener pads the bottom navigation container and gives that
 * container a fixed height from values-v35, which leaves too little room for the tab buttons.
 * It also pads the main fragment container on top, pushing the Home app bar down and leaving a
 * blank band above it, and pads the dialog container while article fragments pad themselves
 * again, so the article toolbar and bottom bar sit away from the screen edges.
 *
 * This helper keeps the app's existing per-fragment inset handling. It gives the bottom
 * navigation its normal 56dp content height plus the system navigation inset, moves the main
 * fragment container out of the way of that bar, removes the extra top padding only while the
 * Home fragment is shown, and lets the dialog container own the insets for fragments inside it
 * instead of the fragments adding the same padding a second time.
 */
@SuppressWarnings("unused")
public final class Layout {
    private static final float NAV_BAR_CONTENT_DP = 56f;
    private static final Map<View, Integer> TOP_INSETS = new WeakHashMap<>();
    private static final Set<View> LISTENING = Collections.newSetFromMap(new WeakHashMap<View, Boolean>());

    /** Called after the stock inset listener in jq.f.a has applied its paddings. */
    public static void applyInsets(Object mainObj, Object insetsObj) {
        if (!(mainObj instanceof Activity)) return;
        Activity activity = (Activity) mainObj;
        int top = readInset(insetsObj, "b");
        int bottom = readInset(insetsObj, "d");
        if (top < 0 || bottom < 0) return;

        Resources res = activity.getResources();
        String pkg = activity.getPackageName();
        View nav = activity.findViewById(res.getIdentifier("navigation_bar_container", "id", pkg));
        View fragmentContainer = activity.findViewById(res.getIdentifier("fragment_container_view", "id", pkg));
        if (nav != null) {
            ViewGroup.LayoutParams lp = nav.getLayoutParams();
            if (lp != null) {
                if (lp.height == ViewGroup.LayoutParams.MATCH_PARENT) {
                    nav.setPadding(0, top, 0, 0);
                } else {
                    int navHeight = Math.round(NAV_BAR_CONTENT_DP * res.getDisplayMetrics().density) + bottom;
                    lp.height = navHeight;
                    nav.setLayoutParams(lp);
                    nav.setPadding(0, 0, 0, bottom);
                    if (fragmentContainer != null) {
                        ViewGroup.LayoutParams flp = fragmentContainer.getLayoutParams();
                        if (flp instanceof ViewGroup.MarginLayoutParams) {
                            ((ViewGroup.MarginLayoutParams) flp).bottomMargin = navHeight;
                            fragmentContainer.setLayoutParams(flp);
                        }
                    }
                }
            }
        }
        if (fragmentContainer != null) {
            TOP_INSETS.put(fragmentContainer, top);
            if (LISTENING.add(fragmentContainer)) {
                fragmentContainer.getViewTreeObserver().addOnGlobalLayoutListener(
                    new ViewTreeObserver.OnGlobalLayoutListener() {
                        @Override
                        public void onGlobalLayout() {
                            Integer inset = TOP_INSETS.get(fragmentContainer);
                            if (inset != null) applyMainTopPadding(fragmentContainer, inset);
                        }
                    });
            }
            applyMainTopPadding(fragmentContainer, top);
        }
    }

    /**
     * Replacement for tw.h.a. Fragments hosted in MainActivity's fragment containers already get
     * the system bar insets from those containers, so only views in their own windows need the
     * per-view padding listener.
     */
    public static void applyInsetPadding(View view) {
        if (view == null) return;
        if (isInContainer(view, "fragment_container_view") || isInContainer(view, "dialog_fragment_container")) {
            return;
        }
        view.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @SuppressWarnings("deprecation")
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                v.setPadding(
                    insets.getSystemWindowInsetLeft(),
                    insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(),
                    insets.getSystemWindowInsetBottom()
                );
                return insets;
            }
        });
        view.requestApplyInsets();
    }

    private static void applyMainTopPadding(View fragmentContainer, int topInset) {
        Resources res = fragmentContainer.getResources();
        String pkg = fragmentContainer.getContext().getPackageName();
        int homeLogoId = res.getIdentifier("toolbar_logo", "id", pkg);
        int swipeId = res.getIdentifier("swipe_refresh_layout", "id", pkg);
        boolean isHome = homeLogoId != 0 && swipeId != 0
            && fragmentContainer.findViewById(homeLogoId) != null
            && fragmentContainer.findViewById(swipeId) != null;
        int wanted = isHome ? 0 : topInset;
        if (fragmentContainer.getPaddingTop() != wanted) {
            fragmentContainer.setPadding(0, wanted, 0, 0);
        }
    }

    private static boolean isInContainer(View view, String idName) {
        Resources res = view.getResources();
        String pkg = view.getContext().getPackageName();
        int id = res.getIdentifier(idName, "id", pkg);
        int mainRoot = res.getIdentifier("main_root_view", "id", pkg);
        if (id == 0 || mainRoot == 0) return false;
        ViewParent parent = view.getParent();
        while (parent instanceof View) {
            View current = (View) parent;
            if (current.getId() == id) {
                ViewParent grand = current.getParent();
                if (grand instanceof View && ((View) grand).getId() == mainRoot) return true;
            }
            parent = current.getParent();
        }
        return false;
    }

    /** Reads top or bottom from the WindowInsetsCompat Type.systemBars() insets. */
    private static int readInset(Object insetsObj, String fieldName) {
        if (insetsObj == null) return -1;
        try {
            Object impl = readField(insetsObj, "a").get(insetsObj);
            if (impl == null) return -1;
            Method getInsets = impl.getClass().getMethod("g", int.class);
            Object bars = getInsets.invoke(impl, 7);
            if (bars == null) return -1;
            return readField(bars, fieldName).getInt(bars);
        } catch (Throwable ignored) {
            return -1;
        }
    }

    private static Field readField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    /**
     * Some newer print PDFs (and the JN PDFs) open and report success in the native renderer
     * but come back as an all-white page. Slice callers have their own fallback, so a blank
     * render can simply be reported as a failure. Whole-page callers such as the article page
     * preview have no fallback and would throw, so fill the bitmap from the issue pages zip
     * instead and keep the call successful.
     */
    public static boolean pdfPageFallback(Object doc, Bitmap bitmap, int page, boolean result) {
        if (!result || bitmap == null || bitmap.isRecycled()) return result;
        if (pdfRenderUseful(bitmap, true)) return true;
        return fillPageFromZip(doc, bitmap, page);
    }

    private static boolean fillPageFromZip(Object doc, Bitmap target, int page) {
        if (doc == null || target == null) return false;
        String pdfPath;
        try {
            Method m = doc.getClass().getMethod("getPdfPath");
            Object value = m.invoke(doc);
            if (!(value instanceof String)) return false;
            pdfPath = (String) value;
        } catch (Throwable t) {
            return false;
        }
        File pdf = new File(pdfPath);
        File pages = pdf.isDirectory() ? new File(pdf, "pages") : new File(pdf.getParentFile(), "pages");
        if (!pages.isFile()) return false;
        ZipFile zip = null;
        Bitmap pageBitmap = null;
        try {
            zip = new ZipFile(pages);
            String base = "p" + page;
            ZipEntry entry = firstEntry(zip, base + ".png", base + ".jpg", base + "_bg.jpg");
            if (entry == null) return false;
            pageBitmap = decodeEntry(zip, entry);
            if (pageBitmap == null) return false;
            Canvas canvas = new Canvas(target);
            Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
            Rect src = new Rect(0, 0, pageBitmap.getWidth(), pageBitmap.getHeight());
            Rect dst = new Rect(0, 0, target.getWidth(), target.getHeight());
            canvas.drawBitmap(pageBitmap, src, dst, paint);
            ZipEntry fg = zip.getEntry(base + "_fg.png");
            if (fg != null) {
                Bitmap fgBitmap = decodeEntry(zip, fg);
                if (fgBitmap != null) {
                    Rect fgDst = new Rect(0, 0, target.getWidth(), target.getHeight());
                    canvas.drawBitmap(fgBitmap, new Rect(0, 0, fgBitmap.getWidth(), fgBitmap.getHeight()), fgDst, paint);
                    fgBitmap.recycle();
                }
            }
            canvas.setBitmap(null);
            return true;
        } catch (Throwable t) {
            return false;
        } finally {
            if (pageBitmap != null) pageBitmap.recycle();
            if (zip != null) {
                try { zip.close(); } catch (Throwable ignored) { }
            }
        }
    }

    private static ZipEntry firstEntry(ZipFile zip, String... names) {
        for (String name : names) {
            ZipEntry entry = zip.getEntry(name);
            if (entry != null) return entry;
        }
        return null;
    }

    private static Bitmap decodeEntry(ZipFile zip, ZipEntry entry) {
        InputStream in = null;
        try {
            in = zip.getInputStream(entry);
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inPreferredConfig = Bitmap.Config.RGB_565;
            return BitmapFactory.decodeStream(in, null, options);
        } catch (Throwable t) {
            return null;
        } finally {
            if (in != null) {
                try { in.close(); } catch (Throwable ignored) { }
            }
        }
    }

    /**
     * Detect a uniform render, so a slice or page can be reported as blank.
     */
    public static boolean pdfRenderUseful(Bitmap bitmap, boolean result) {
        if (!result || bitmap == null || bitmap.isRecycled()) return result;
        int w = bitmap.getWidth();
        int h = bitmap.getHeight();
        if (w <= 0 || h <= 0) return false;
        int steps = 24;
        int[] row = new int[w];
        int first = 0;
        boolean hasFirst = false;
        for (int gy = 0; gy < steps; gy++) {
            int y = Math.min(h - 1, (gy * h) / steps + (h / (steps * 2)));
            bitmap.getPixels(row, 0, w, 0, y, w, 1);
            for (int gx = 0; gx < steps; gx++) {
                int x = Math.min(w - 1, (gx * w) / steps + (w / (steps * 2)));
                int pixel = row[x];
                if (!hasFirst) {
                    first = pixel;
                    hasFirst = true;
                } else {
                    int dr = Math.abs(((pixel >> 16) & 255) - ((first >> 16) & 255));
                    int dg = Math.abs(((pixel >> 8) & 255) - ((first >> 8) & 255));
                    int db = Math.abs((pixel & 255) - (first & 255));
                    if (dr > 6 || dg > 6 || db > 6) return true;
                }
            }
        }
        return false;
    }

}
