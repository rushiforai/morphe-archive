package app.zaxor.extension.zalo.backup;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;

/** Zalo's picker, its place item and listener are renamed per release, so only their shapes are used. */
@RunWith(RobolectricTestRunner.class)
public class OsmSendTest {
    public static final class Place {
        final double longitude;
        final double latitude;
        final String id;
        final String address;

        public Place(double longitude, double latitude, String id, String name, String address, String placeId) {
            this.longitude = longitude;
            this.latitude = latitude;
            this.id = id;
            this.address = address;
        }
    }

    public interface Listener {
        void send(Place place, String a, String b, int c, Object d);
    }

    public static class Picker {
        Listener listener;
        Place sent;

        public void pick(Place place) {
            sent = place;
        }

        public void unrelated(String value) {}
    }

    @Test
    public void sendsThroughThePickerWithLongitudeFirst() {
        Picker picker = new Picker();
        picker.listener = (place, a, b, c, d) -> {};
        OsmLocationPicker.sender(picker, new double[] { 21.5, 105.25 }, "Vị trí đã chọn").run();

        assertEquals(105.25, picker.sent.longitude, 0);
        assertEquals(21.5, picker.sent.latitude, 0);
        assertEquals("vitrihientai", picker.sent.id);
        assertEquals("21.500000, 105.250000", picker.sent.address);
    }

    @Test
    public void offersNothingWhenNoChatIsListening() {
        assertNull(OsmLocationPicker.sender(new Picker(), new double[] { 1, 2 }, "x"));
        assertNull(OsmLocationPicker.sender(null, new double[] { 1, 2 }, "x"));
    }
}
