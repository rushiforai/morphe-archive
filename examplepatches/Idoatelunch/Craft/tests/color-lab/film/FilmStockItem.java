package com.zerodev.neofilm.data.film;

// Minimal host fixture for the constructor shape reported from 1.6.5.
public class FilmStockItem {
    private final String id;
    private final CustomRecipe recipe;
    public final boolean pro;
    public final float[] matrix;
    public FilmStockItem(String id, String name, String brand, String speed, String iso, String category,
            String description, long color, float[] matrix, String code, CustomRecipe recipe, boolean pro,
            boolean user, String userId, String baseId, String file, Object marker) {
        this.id = id;
        this.recipe = recipe;
        this.matrix = matrix;
        this.pro = pro;
    }
    public String getId() { return id; }
    public CustomRecipe getDefaultRecipe() { return recipe; }
}
