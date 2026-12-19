package app.packpatches.extension.deliveries;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.junit.Test;

public class CategorySortPatchTest {
    @Test
    public void accentsSortWithTheirLetter() {
        List<String> names = new ArrayList<>(Arrays.asList(
                "Produits pour les animaux", "Épicerie fine", "Jeux", "Cadeau", "Maison & jardin", "Électronique"));
        names.sort((a, b) -> CategorySortPatch.compare(a, b, Locale.FRENCH));
        assertEquals(Arrays.asList(
                "Cadeau", "Électronique", "Épicerie fine", "Jeux", "Maison & jardin", "Produits pour les animaux"), names);
    }

    @Test
    public void caseDoesNotChangeTheOrder() {
        assertTrue(CategorySortPatch.compare("bijoux", "Cadeau", Locale.FRENCH) < 0);
        assertTrue(CategorySortPatch.compare("Bijoux", "cadeau", Locale.FRENCH) < 0);
    }
}
