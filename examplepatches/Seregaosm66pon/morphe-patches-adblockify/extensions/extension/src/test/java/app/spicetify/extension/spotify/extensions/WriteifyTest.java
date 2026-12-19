package app.spicetify.extension.spotify.extensions;

import static app.spicetify.extension.spotify.extensions.ExtensionMenusTest.tap;
import static app.spicetify.extension.spotify.extensions.ExtensionMenusTest.texts;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import java.util.Arrays;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class WriteifyTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private Activity activity;

    @Before
    public void setUp() {
        Extensions.setAppContext(context);
        Writeify.NOTES.clear(context);
        ActivityTracker.install(context);
        activity = Robolectric.buildActivity(Activity.class).setup().get();
    }

    @After
    public void tearDown() {
        Extensions.setOn(context, Writeify.ID, false);
        Writeify.NOTES.clear(context);
    }

    @Test
    public void portsWriteify() {
        assertEquals(Writeify.ID, Extensions.port("rxri/spicetify-extensions/writeify/writeify.js"));
    }

    @Test
    public void anArtistsNoteIsWrittenEditedAndDeletedFromItsMenu() throws JSONException {
        Extensions.setOn(context, Writeify.ID, true);
        ExtensionMenus.onArtistItem("more", new ExtensionMenusTest.Artist(
                new ExtensionMenusTest.NamedMetadata("spotify:artist:z", "Band", null)));
        shadowOf(Looper.getMainLooper()).idle();
        tap(ShadowDialog.getLatestDialog(), "Add note");
        Dialog sheet = ShadowDialog.getLatestDialog();
        input(sheet).setText("  Great live  ");
        tap(sheet, "Save");

        assertEquals("Great live", Writeify.NOTES.get(context, "spotify:artist:z").getString("text"));
        assertEquals("Band", Writeify.NOTES.get(context, "spotify:artist:z").getString("name"));
        assertEquals("Edit note", new Writeify().artistActions("spotify:artist:z").get(0).title);

        new Writeify().artistActions("spotify:artist:z").get(0).run.accept(activity);
        Dialog again = ShadowDialog.getLatestDialog();
        assertEquals("Great live", input(again).getText().toString());
        input(again).setText("");
        tap(again, "Save");

        assertNull("an empty note is deleted", Writeify.NOTES.get(context, "spotify:artist:z"));
        assertEquals("Add note", new Writeify().trackActions("spotify:track:a").get(0).title);
        assertTrue("songs and artists only", new Writeify().trackActions("spotify:episode:e").isEmpty());
        assertTrue(new Writeify().playlistActions("spotify:playlist:p").isEmpty());
    }

    @Test
    public void whenThereIsNoRoomTheSheetStaysWithTheWords() throws JSONException {
        for (int i = 0; i < 500; i++) {
            Writeify.NOTES.put(context, "spotify:track:" + i, new JSONObject().put("text", "x"));
        }
        new Writeify().trackActions("spotify:track:new").get(0).run.accept(activity);
        Dialog sheet = ShadowDialog.getLatestDialog();
        input(sheet).setText("Words I'd hate to lose");

        tap(sheet, "Save");

        assertTrue(sheet.isShowing());
        assertEquals("Words I'd hate to lose", input(sheet).getText().toString());
        assertEquals(500, Writeify.NOTES.all(context).size());
    }

    @Test
    public void itsSheetListsTheNotesLatestFirstAndDeletesThemAll() throws JSONException {
        Writeify.NOTES.put(context, "spotify:track:a",
                new JSONObject().put("text", "Old\nnote").put("name", "Song").put("by", "Singer"));
        Writeify.NOTES.put(context, "spotify:artist:z", new JSONObject().put("text", "New").put("name", "Band"));
        LinearLayout rows = new LinearLayout(activity);
        new Writeify().settingsRows(rows, new LinearLayout(activity));

        tap(rows, "Your notes");
        assertEquals(Arrays.asList("Your notes", "Band", "New", "Song by Singer", "Old note", "Close"),
                texts(ShadowDialog.getLatestDialog()));
        tap(rows, "Delete all notes");
        tap(ShadowDialog.getLatestDialog(), "Clear");

        assertEquals(0, Writeify.NOTES.all(context).size());
        assertEquals("0 notes", texts(rows).get(1));
    }

    private static EditText input(Dialog sheet) {
        return find(sheet.getWindow().getDecorView());
    }

    private static EditText find(View view) {
        if (view instanceof EditText) return (EditText) view;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                EditText found = find(group.getChildAt(i));
                if (found != null) return found;
            }
        }
        return null;
    }
}
