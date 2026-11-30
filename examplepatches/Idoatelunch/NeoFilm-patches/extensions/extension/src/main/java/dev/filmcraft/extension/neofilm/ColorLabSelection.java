package dev.filmcraft.extension.neofilm;

import java.lang.ref.WeakReference;
import java.lang.reflect.Method;

/** View models and their select methods are resolved from the target dex by the patch. */
public final class ColorLabSelection {
    private static final ColorLabSelection camera = new ColorLabSelection();
    private static final ColorLabSelection darkroom = new ColorLabSelection();
    private WeakReference<Object> model = new WeakReference<>(null);
    private Method select;
    private boolean filmCraftSelected;

    public static void bindCamera(Object model, String name) { camera.bind(model, name); }
    public static void bindDarkroom(Object model, String name) { darkroom.bind(model, name); }

    private void bind(Object target, String name) {
        try {
            select = target.getClass().getMethod(name, Class.forName("com.zerodev.neofilm.data.film.FilmStockItem"));
            model = new WeakReference<>(target);
            // Camera may restore its DataStore selection without a picker callback.
            filmCraftSelected = this == camera && NeoFilmPrefs.getColorLab().look != ColorLab.Look.OFF;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Incompatible NeoFilm selection method", e);
        }
    }

    public static void cameraSelected(Object stock) { camera.selected(stock); }
    public static void darkroomSelected(Object stock) { darkroom.selected(stock); }

    private void selected(Object stock) {
        try {
            String id = stock == null ? "ORIGINAL" : (String) stock.getClass().getMethod("getId").invoke(stock);
            filmCraftSelected = ColorLab.Look.fromStock(id) != ColorLab.Look.OFF;
            NeoFilmPrefs.onNativeFilmSelected(id);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Incompatible NeoFilm stock ID", e);
        }
    }

    private static final android.os.Handler main = new android.os.Handler(android.os.Looper.getMainLooper());
    private static final Runnable refresh = ColorLabSelection::applySettings;

    static void scheduleRefresh() {
        main.removeCallbacks(refresh);
        main.postDelayed(refresh, 150);
    }

    static void applySettings() {
        ColorLab.Look look = NeoFilmPrefs.isColorLabEnabled() ? NeoFilmPrefs.getColorLab().look : ColorLab.Look.OFF;
        camera.apply(look);
        darkroom.apply(look);
    }

    private void apply(ColorLab.Look look) {
        Object target = model.get();
        if (target == null || (look == ColorLab.Look.OFF && !filmCraftSelected)) return;
        try {
            Object stock = look != ColorLab.Look.OFF ? ColorLabCatalog.find(look.stockId())
                : this == camera ? ColorLabCatalog.original() : null;
            select.invoke(target, stock);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Cannot select NeoFilm stock", e);
        }
    }
}
