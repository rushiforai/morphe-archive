package dev.filmcraft.extension.neofilm;

import android.content.Context;
import java.util.function.UnaryOperator;

// NeoFilmPrefs references this constant when it loads unrelated camera defaults.
class CameraFeedbackHook {
    static final int HAPTIC_DEFAULT = 0;
}

public class PrefsTest {
    public static void main(String[] args) {
        Context context = new Context();
        NeoFilmPrefs.init(context);
        String[] recipes = {"RAIN_GLASS,70,-3,6", "SOFT_JADE,34,23,27", "SILVER_SALT,100,0,0"};
        for (int slot = 0; slot < recipes.length; slot++) {
            assert NeoFilmPrefs.getColorLabRecipe(context, slot) == null;
            NeoFilmPrefs.saveColorLabRecipe(context, slot, ColorLab.Settings.decode(recipes[slot]));
        }
        NeoFilmPrefs.setColorLab(context, NeoFilmPrefs.getColorLabRecipe(context, 1));
        NeoFilmPrefs.setColorLabEnabled(context, false);
        NeoFilmPrefs.reloadCache(context);
        assert !NeoFilmPrefs.isColorLabEnabled();
        assert NeoFilmPrefs.getColorLab().encode().equals(recipes[1]);

        NeoFilmPrefs.setColorLabVisible(context, false);
        NeoFilmPrefs.reloadCache(context);
        assert !NeoFilmPrefs.isColorLabVisible();
        NeoFilmPrefs.onNativeFilmSelected("fc_amber_dusk");
        assert NeoFilmPrefs.getColorLab().encode().equals("AMBER_DUSK,34,23,27");
        // A pending slider edit must respect the selection at the time it commits.
        UnaryOperator<ColorLab.Settings> changeStrength = latest ->
            new ColorLab.Settings(latest.look, 81, latest.warmth, latest.fade);
        NeoFilmPrefs.onNativeFilmSelected("official");
        NeoFilmPrefs.updateColorLab(context, changeStrength);
        NeoFilmPrefs.reloadCache(context);
        assert NeoFilmPrefs.getColorLab().encode().equals("OFF,81,23,27");

        NeoFilmPrefs.saveColorLabRecipe(context, 2, NeoFilmPrefs.getColorLab());
        recipes[2] = "OFF,81,23,27";
        NeoFilmPrefs.resetColorLab(context);
        assert NeoFilmPrefs.isColorLabEnabled();
        assert NeoFilmPrefs.showColorLabStocks();
        assert NeoFilmPrefs.getColorLab().encode().equals("OFF,75,0,0");
        for (int slot = 0; slot < recipes.length; slot++) {
            assert NeoFilmPrefs.getColorLabRecipe(context, slot).encode().equals(recipes[slot]);
        }
        System.out.println("Color Lab preference and recipe checks passed.");
    }
}
