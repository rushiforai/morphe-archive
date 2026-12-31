package me.toidicakhia.extension.locket.ui;

import static android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT;
import static android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED;
import static android.content.pm.ActivityInfo.SCREEN_ORIENTATION_USER;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class LocketLandscapeModeTest {
    @Test
    void historyAndEditorKeepRotationUnlockedUntilBothClose() {
        var orientation = new LocketLandscapeMode.OrientationRequest();
        var current = new AtomicInteger(SCREEN_ORIENTATION_PORTRAIT);
        var requests = new ArrayList<Integer>();

        orientation.update(false, false, current::get, requests::add);
        orientation.update(true, false, current::get, requests::add);
        current.set(SCREEN_ORIENTATION_USER);
        orientation.update(true, true, current::get, requests::add);
        orientation.update(false, true, current::get, requests::add);
        assertEquals(List.of(SCREEN_ORIENTATION_USER), requests);

        orientation.update(false, false, current::get, requests::add);
        orientation.update(false, false, current::get, requests::add);
        assertEquals(List.of(SCREEN_ORIENTATION_USER, SCREEN_ORIENTATION_PORTRAIT), requests);
    }

    @Test
    void editorAloneRestoresTheMultiWindowOrientation() {
        var orientation = new LocketLandscapeMode.OrientationRequest();
        var current = new AtomicInteger(SCREEN_ORIENTATION_UNSPECIFIED);
        orientation.update(false, true, current::get, current::set);
        assertEquals(SCREEN_ORIENTATION_USER, current.get());
        orientation.update(false, false, current::get, current::set);
        assertEquals(SCREEN_ORIENTATION_UNSPECIFIED, current.get());
    }

    @Test
    void historySquareUsesOnlyTheHeightLeftAfterInsetsAndControls() {
        assertEquals(88f, LocketLandscapeMode.fitHistorySquare(360f, 720f, 24f, 42f, 0f));
        assertEquals(100f, LocketLandscapeMode.fitHistorySquare(600f, 100f, 24f, 42f, 16f));
        assertEquals(1f, LocketLandscapeMode.fitHistorySquare(200f, 720f, 24f, 42f, 16f));
        assertEquals(720f, LocketLandscapeMode.fitHistorySquare(Float.POSITIVE_INFINITY, 720f, 24f, 42f, 16f));
    }
}
