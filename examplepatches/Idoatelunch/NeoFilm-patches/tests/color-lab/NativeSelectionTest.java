package dev.filmcraft.extension.neofilm;

import android.content.Context;
import com.zerodev.neofilm.data.film.FilmStockItem;
import java.util.List;

public class NativeSelectionTest {
    enum Mood { ALL, FILMCRAFT }

    public static class Model {
        FilmStockItem current;
        final boolean camera;
        Model(boolean camera) { this.camera = camera; }
        public void select(FilmStockItem stock) {
            current = stock;
            if (camera) ColorLabSelection.cameraSelected(stock);
            else ColorLabSelection.darkroomSelected(stock);
        }
    }

    public static void main(String[] args) throws Exception {
        var ctx = new Context();
        NeoFilmPrefs.init(ctx);
        var original = (FilmStockItem) ColorLabCatalog.original();
        var base = List.of(original);
        var entries = ColorLabCatalog.registerMood(new Mood[]{Mood.ALL}, Mood.FILMCRAFT);
        assert entries.getClass() == Mood[].class && entries[1] == Mood.FILMCRAFT;
        assert ColorLabCatalog.availableMoods(List.of(Mood.ALL)).equals(List.of(Mood.ALL, Mood.FILMCRAFT));
        var catalog = ColorLabCatalog.append(base);
        assert catalog.size() == 6 && ColorLabCatalog.append(catalog) == catalog;
        assert ColorLabCatalog.moodFor(original) == null;
        var camera = new Model(true);
        var darkroom = new Model(false);
        ColorLabSelection.bindCamera(camera, "select");
        ColorLabSelection.bindDarkroom(darkroom, "select");
        for (Object item : catalog.subList(1, 6)) {
            var stock = (FilmStockItem) item;
            assert !stock.pro && stock.matrix[0] == 1 && stock.matrix[18] == 1;
            assert stock.getDefaultRecipe() == original.getDefaultRecipe();
            assert ColorLabCatalog.find(stock.getId()) == stock;
            assert ColorLabCatalog.moodFor(stock) == Mood.FILMCRAFT;
            darkroom.select(stock);
            assert NeoFilmPrefs.getColorLab().look.stockId().equals(stock.getId());
        }
        darkroom.select(null);
        assert NeoFilmPrefs.getColorLab().look == ColorLab.Look.OFF;
        NeoFilmPrefs.setColorLab(ctx, new ColorLab.Settings(ColorLab.Look.SOFT_JADE, 42, -10, 7));
        ColorLabSelection.applySettings();
        assert camera.current == darkroom.current && camera.current.getId().equals("fc_soft_jade");
        assert ColorLabCatalog.pickerStocks(catalog).size() == 6;
        var cubes = com.zerodev.neofilm.data.film.lut3d.Lut3DManager.INSTANCE.cubes;
        String first = ColorLabCatalog.lut(camera.current.getId());
        Object data = cubes.get(first);
        assert data != null && ColorLabCatalog.lut(camera.current.getId()).equals(first) && cubes.get(first) == data;
        NeoFilmPrefs.setColorLab(ctx, new ColorLab.Settings(ColorLab.Look.SOFT_JADE, 71, -10, 7));
        String next = ColorLabCatalog.lut(camera.current.getId());
        assert !next.equals(first) && cubes.size() == 1 && cubes.containsKey(next);
        assert ColorLabCatalog.lut("official") == null;
        NeoFilmPrefs.setColorLabVisible(ctx, false);
        assert ColorLabCatalog.pickerStocks(catalog).equals(base);
        assert ColorLabCatalog.availableMoods(List.of(Mood.ALL)).equals(List.of(Mood.ALL));
        NeoFilmPrefs.setColorLabEnabled(ctx, false);
        ColorLabSelection.applySettings();
        assert camera.current == original && darkroom.current == null;
        assert ColorLabCatalog.append(catalog).equals(base);
        assert ColorLabCatalog.find("fc_soft_jade") == original;
        System.out.println("Native catalog, category and selection fixture checks passed.");
    }
}
