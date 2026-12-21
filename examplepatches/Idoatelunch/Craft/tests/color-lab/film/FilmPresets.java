package com.zerodev.neofilm.data.film;

public final class FilmPresets {
    public static final FilmPresets INSTANCE = new FilmPresets();
    private final FilmStockItem original = new FilmStockItem("ORIGINAL", "", "", "", "", "", "",
        0, null, "", new CustomRecipe(), false, false, null, null, null, null);
    public FilmStockItem getORIGINAL_FILM_STOCK() { return original; }
}
