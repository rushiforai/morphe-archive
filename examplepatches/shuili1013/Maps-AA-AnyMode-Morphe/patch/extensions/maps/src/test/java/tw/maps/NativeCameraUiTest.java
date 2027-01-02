package tw.maps;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotSame;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.annotation.Config;

import java.util.Collections;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class NativeCameraUiTest {
    private static NativeCameraEventsTest.Card card(long id) {
        NativeCameraEventsTest.Prompt prompt = new NativeCameraEventsTest.Prompt();
        prompt.f = new NativeCameraEventsTest.bmra();
        prompt.f.a = id;
        NativeCameraEventsTest.Card card = new NativeCameraEventsTest.Card();
        card.s = prompt;
        return card;
    }

    private static long remembered(String kind) {
        SpeedCameraData data = SpeedCameraDataTest.parseTech(RouteCamerasTest.row(0, 0, -1, 180, kind, "甲路"));
        long id = CameraEvents.id(data.cameras.get(0).id, 1);
        NativeCameraEvents.remember(Collections.singletonMap(id, new CameraPlace(0, data.cameras)));
        return id;
    }

    /** By reflection, as classes in a package cannot name those in none. */
    private static Object get(Object of, String name) throws ReflectiveOperationException {
        return of.getClass().getField(name).get(of);
    }

    @Test public void theCarsCardGetsOurPictureInLightAndDark() throws ReflectiveOperationException {
        long id = remembered("red");
        Object picture = NativeCameraUi.olderPicture(card(id), "Google's");
        assertEquals("pay", picture.getClass().getName());
        CameraPlace.Kind kind = NativeCameraEvents.placeOf(id).kind;
        for (boolean dark : new boolean[] {false, true}) {
            assertSame(NativeCameraIcons.icon(kind, NativeCameraIcons.CARD_DP, 1, false, dark),
                    get(get(picture, dark ? "dark" : "light"), "bitmap"));
        }
        assertNotSame(get(get(picture, "light"), "bitmap"), get(get(picture, "dark"), "bitmap"));
    }

    @Test public void googlesCardsKeepTheirs() {
        assertEquals("Google's", NativeCameraUi.olderPicture(card(77), "Google's"));
        // Cards for anything but an event, and what cannot be read.
        NativeCameraEventsTest.Card other = new NativeCameraEventsTest.Card();
        other.s = new Object();
        assertEquals("Google's", NativeCameraUi.olderPicture(other, "Google's"));
        assertEquals("Google's", NativeCameraUi.olderPicture(new Object(), "Google's"));
        assertEquals("Google's", NativeCameraUi.olderPicture(new NativeCameraEventsTest.Card(), "Google's"));
        assertNull(NativeCameraUi.olderPicture(card(77), null));
    }
}
