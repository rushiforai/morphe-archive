package io.github.sabopura.violatv.fix;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.URL;
import java.net.URLConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.core.Features;
import io.github.sabopura.violatv.core.Guard;

public class PushNotificationsTest {
    /** Records the headers it is given. */
    private static final class Recording extends URLConnection {
        final List<String> headers = new ArrayList<>();

        Recording() throws IOException {
            super(new URL("https://firebaseinstallations.googleapis.com/"));
        }

        @Override public void connect() {
        }

        @Override public void addRequestProperty(String key, String value) {
            headers.add(key + ": " + value);
        }
    }

    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
    }

    @Test
    public void aStoppedFeatureSendsTwitchsOwnValues() throws IOException, ReflectiveOperationException {
        Field failed = Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        ((boolean[]) failed.get(null))[Features.FIX_PUSH_NOTIFICATIONS] = true;
        Recording connection = new Recording();
        PushNotifications.addRequestProperty(connection, "X-Android-Package", "tv.twitch.android.app.violatv");
        assertEquals("X-Android-Package: tv.twitch.android.app.violatv", connection.headers.get(0));
    }

    @Test
    public void theOfficialPackageAndCertificateAreSent() throws IOException {
        Recording connection = new Recording();
        PushNotifications.addRequestProperty(connection, "X-Android-Package", "tv.twitch.android.app.violatv");
        PushNotifications.addRequestProperty(connection, "X-Android-Cert", "0A1B2C");
        PushNotifications.addRequestProperty(connection, "x-android-cert", "0a1b2c");
        PushNotifications.addRequestProperty(connection, "x-goog-api-key", "key");
        assertEquals(List.of(
                "X-Android-Package: tv.twitch.android.app",
                "X-Android-Cert: 8C68C13822723A2B1FA844BED340031BEB1F9463",
                "x-android-cert: 8c68c13822723a2b1fa844bed340031beb1f9463",
                "x-goog-api-key: key"), connection.headers);
    }

    @Test
    public void aMalformedCallReachesTheConnectionUnchanged() throws IOException {
        Recording connection = new Recording();
        PushNotifications.addRequestProperty(connection, null, "value");
        assertEquals(List.of("null: value"), connection.headers);
    }
}
