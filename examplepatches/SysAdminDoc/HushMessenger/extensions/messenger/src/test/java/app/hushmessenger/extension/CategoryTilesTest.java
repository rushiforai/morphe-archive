package app.hushmessenger.extension;

import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

/** HushGram's category tiles: the shared palette by meaning, the 30 dp row tile and the 44 dp page title tile. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 36, qualifiers = "w411dp-h891dp-xhdpi")
public class CategoryTilesTest {
    private static final List<Integer> PALETTE = Arrays.asList(0xff6c6ae8, 0xffb661e1, 0xff46cc68, 0xff44b4e8, 0xff42b7cc,
        0xffff4064, 0xffff4c42, 0xffff9e17, 0xff98989c);

    @Test public void everySectionTakesAColorFromTheSharedPalette() {
        Set<String> sections = new HashSet<>();
        for (String[] spec : SettingsActivity.CONTROLS) sections.add(spec[3]);
        for (String section : sections) assertTrue(section, PALETTE.contains(CategoryTiles.color(section)));
    }

    @Test public void theFixedRowsWearTheirAgreedColors() {
        assertEquals(CategoryTiles.INDIGO, CategoryTiles.color("privacy"));
        assertEquals(CategoryTiles.RED, CategoryTiles.color("notifications"));
        assertEquals(CategoryTiles.ORANGE, CategoryTiles.color("report_problem"));
        assertEquals(CategoryTiles.PINK, CategoryTiles.color("support"));
        assertEquals(CategoryTiles.RED, CategoryTiles.color("suspended"));
        assertEquals(CategoryTiles.GREY, CategoryTiles.color("view_list"));
        assertEquals(CategoryTiles.GREY, CategoryTiles.color("view_categories"));
        assertEquals(CategoryTiles.GREEN, CategoryTiles.color("pause"));
    }

    @Test public void aRowTileIsThirtyDpWithEightDpCornersAndItsGlyphSixDpIn() {
        checkTile(CategoryTiles.TILE_DP, CategoryTiles.GLYPH_INSET_DP, CategoryTiles.RADIUS_DP, 30, 6, 8);
    }

    @Test public void aPageTitleTileIsFortyFourDpWithTwelveDpCornersAndItsGlyphTenDpIn() {
        checkTile(CategoryTiles.HERO_TILE_DP, CategoryTiles.HERO_INSET_DP, CategoryTiles.HERO_RADIUS_DP, 44, 10, 12);
    }

    private static void checkTile(int size, int inset, int radius, int wantSize, int wantInset, int wantRadius) {
        assertEquals(wantSize, size);
        assertEquals(wantInset, inset);
        assertEquals(wantRadius, radius);
        float density = RuntimeEnvironment.getApplication().getResources().getDisplayMetrics().density;
        LayerDrawable tile = (LayerDrawable) CategoryTiles.tile(RuntimeEnvironment.getApplication(), SettingsIcons.PRIVACY,
            CategoryTiles.INDIGO, size, inset, radius);
        GradientDrawable square = (GradientDrawable) tile.getDrawable(0);
        assertEquals(CategoryTiles.INDIGO, square.getColor().getDefaultColor());
        assertEquals(wantRadius * density, square.getCornerRadius(), 0.5f);
        assertEquals(Math.round(wantSize * density), tile.getIntrinsicWidth());
        assertEquals(Math.round(wantSize * density), tile.getIntrinsicHeight());
        assertEquals(Math.round(wantInset * density), tile.getLayerInsetLeft(1));
        assertEquals(Math.round(wantInset * density), tile.getLayerInsetTop(1));
    }
}
