package dev.jason.gboardpatches.extension.customstickers;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.graphics.Bitmap;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public final class GboardCustomStickersPackFeatureTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private boolean closed;
    private final GboardPatchesSettingsTestHost host =
            new GboardPatchesSettingsTestHost(context) {
                @Override public void closeFeature() {
                    closed = true;
                }
            };

    @Test public void emptyPackShowsOnlyRowsThatWork() throws Exception {
        List<String> titles = titles(feature(0).buildScreen(host));
        assertFalse(titles.contains("Select stickers"));
        assertFalse(titles.contains("Default edits for new stickers"));
        assertFalse(titles.contains("Tag stickers"));
        assertFalse(titles.contains("Export pack"));
        assertTrue(titles.contains("Import from file"));
        assertTrue(titles.contains("Import from web page"));
        assertTrue(titles.contains("Rename pack"));
        assertTrue(titles.contains("Delete pack"));
    }

    @Test public void selectingShowsItsActionsAboveTheGridAndHidesPackRows() throws Exception {
        GboardCustomStickersPackFeature feature = feature(2);
        GboardPatchesSettingsContract.Screen screen = feature.buildScreen(host);
        assertEquals("Add stickers", screen.getPrimaryAction().getTitle());
        GboardPatchesSettingsContract.ActionRow select =
                (GboardPatchesSettingsContract.ActionRow) screen.getSections().get(0)
                        .getItems().get(0);
        assertEquals("Select stickers", select.getTitle());

        select.getAction().run();
        screen = feature.buildScreen(host);
        assertEquals(2, screen.getSections().size());
        assertEquals("0 selected", screen.getSections().get(0).getTitle());
        assertEquals(List.of("Select all", "Move selected to another pack", "Delete selected",
                "Done"), titles(screen).subList(0, 4));
        assertFalse(titles(screen).contains("Delete pack"));
        assertEquals("Edit selected", screen.getPrimaryAction().getTitle());
        assertFalse(screen.getPrimaryAction().isEnabled());

        ((GboardPatchesSettingsContract.ActionRow) screen.getSections().get(0).getItems().get(0))
                .getAction().run();
        assertTrue(feature.buildScreen(host).getPrimaryAction().isEnabled());

        assertTrue(feature.onBackRequested(host));
        assertEquals("Add stickers", feature.buildScreen(host).getPrimaryAction().getTitle());
    }

    @Test public void deletingThePackLeavesItsPage() throws Exception {
        GboardCustomStickersPackFeature feature = feature(1);
        for (GboardPatchesSettingsContract.Row row : feature.buildScreen(host).getRows()) {
            if (row instanceof GboardPatchesSettingsContract.DangerRow delete) {
                delete.getAction().run();
            }
        }
        assertTrue(closed);
        assertNull(GboardCustomStickersStore.findPack(context, packId));
    }

    private String packId;

    private GboardCustomStickersPackFeature feature(int stickers) throws Exception {
        packId = GboardCustomStickersStore.createPack(context, "Cats").id;
        for (int i = 0; i < stickers; i++) {
            Bitmap bitmap = Bitmap.createBitmap(16 + i, 16, Bitmap.Config.ARGB_8888);
            ByteArrayOutputStream png = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, png);
            GboardCustomStickersStore.addSticker(context, packId, png.toByteArray());
        }
        return new GboardCustomStickersPackFeature(new GboardCustomStickersUi(context), packId);
    }

    private static List<String> titles(GboardPatchesSettingsContract.Screen screen) {
        List<String> titles = new ArrayList<>();
        for (GboardPatchesSettingsContract.Row row : screen.getRows()) {
            titles.add(String.valueOf(row.getTitle()));
        }
        return titles;
    }
}
