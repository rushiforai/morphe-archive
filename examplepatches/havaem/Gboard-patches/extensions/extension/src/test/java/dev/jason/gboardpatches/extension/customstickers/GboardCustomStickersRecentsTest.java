package dev.jason.gboardpatches.extension.customstickers;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;

import dev.jason.gboardpatches.extension.flagsettings.GboardFlagRuntimeContext;

import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.util.List;

import j$.time.Instant;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.annotation.GraphicsMode;

import static org.junit.Assert.*;

/** Gboard's own classes are the stubs in the default package, so they are used by name. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = {26, 35})
@GraphicsMode(GraphicsMode.Mode.NATIVE)
public class GboardCustomStickersRecentsTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private String from;
    private String to;
    private String file;

    @Before public void setUp() throws Exception {
        useContext(context);
        from = GboardCustomStickersStore.createPack(context, "From").id;
        to = GboardCustomStickersStore.createPack(context, "To").id;
        GboardCustomStickersStore.addSticker(context, from, png(64));
        file = GboardCustomStickersStore.findPack(context, from).stickers.get(0);
    }

    @After public void tearDown() throws Exception {
        useContext(null);
    }

    @Test public void quickInsertRebuildsAMovedStickerAndKeepsItsTime() throws Exception {
        Object stock = recent("stock");
        Object own = recent(from + "/" + file);
        assertEquals(List.of(stock, own),
                GboardCustomStickersRuntime.followRecentStickers(List.of(stock, own)));

        GboardCustomStickersStore.moveToPack(context, from, List.of(file), to);
        List<?> shown = GboardCustomStickersRuntime.followRecentStickers(List.of(stock, own));
        assertEquals(2, shown.size());
        assertSame(stock, shown.get(0));
        Object moved = shown.get(1);
        assertEquals("gtr", moved.getClass().getName());
        assertSame(field(own, "b"), field(moved, "b"));
        assertEquals(to + "/" + file, field(field(moved, "a"), "h"));
        assertEquals(Uri.fromFile(GboardCustomStickersStore.stickerFile(context, to, file)),
                field(field(moved, "a"), "j"));
    }

    @Test public void quickInsertLeavesOutRepeatsAndDeletedStickers() throws Exception {
        GboardCustomStickersStore.moveToPack(context, from, List.of(file), to);
        // Sent again after moving: Gboard now remembers both places, newest first.
        Object current = recent(to + "/" + file);
        Object old = recent(from + "/" + file);
        assertEquals(List.of(current),
                GboardCustomStickersRuntime.followRecentStickers(List.of(current, old)));

        GboardCustomStickersStore.deleteSticker(context, to, file);
        assertTrue(GboardCustomStickersRuntime.followRecentStickers(List.of(current, old))
                .isEmpty());
        // Two stock stickers may share an empty id.
        List<Object> stock = List.of(recent(""), recent(""));
        assertEquals(stock, GboardCustomStickersRuntime.followRecentStickers(stock));
    }

    @Test public void quickInsertKeepsGboardsListWhenItCannotBeRead() {
        List<Object> unknown = List.of(new Object());
        assertSame(unknown, GboardCustomStickersRuntime.followRecentStickers(unknown));
    }

    @Test public void stickerPanelRebuildsAMovedSticker() throws Exception {
        Object old = image(from + "/" + file);
        GboardCustomStickersStore.moveToPack(context, from, List.of(file), to);
        List<?> shown = GboardCustomStickersRuntime.prependSettingsTile(List.of(old));
        assertEquals(2, shown.size());
        assertEquals(GboardCustomStickersRuntime.SETTINGS_TILE_ID, field(shown.get(0), "h"));
        assertEquals(to + "/" + file, field(shown.get(1), "h"));

        GboardCustomStickersStore.deleteSticker(context, to, file);
        assertTrue(GboardCustomStickersRuntime.prependSettingsTile(List.of(old)).isEmpty());
    }

    private static Object image(String id) throws Exception {
        return Class.forName("ozf").getConstructor(String.class, Uri.class)
                .newInstance(id, Uri.parse("file:///old.png"));
    }

    private static Object recent(String id) throws Exception {
        return Class.forName("gtr").getConstructor(Class.forName("ozf"), Instant.class)
                .newInstance(image(id), new Instant(1000));
    }

    private static Object field(Object target, String name) throws Exception {
        return target.getClass().getField(name).get(target);
    }

    /** The runtime keeps the first context it finds; each test has its own. */
    private static void useContext(Context value) throws Exception {
        Field field = GboardFlagRuntimeContext.class.getDeclaredField("applicationContext");
        field.setAccessible(true);
        field.set(null, value);
    }

    private static byte[] png(int size) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                .compress(Bitmap.CompressFormat.PNG, 100, output);
        return output.toByteArray();
    }
}
