package app.voidhack.extension.applemusic.shared;

import org.junit.Test;

import java.io.IOException;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class AmpCatalogTest {
    @Test public void acceptsOnlyAppleHttpsTokenEndpoints() throws IOException {
        AmpCatalog.validateTokenServiceUrl("https://apple.com/token");
        AmpCatalog.validateTokenServiceUrl("https://api.music.apple.com:443/token?clientId=musicAndroid&version=1");
        for (String url : new String[]{null, "", "null", "http://api.apple.com/token",
                "https://notapple.com/token", "https://apple.com.example.org/token",
                "https://user@api.apple.com/token", "https://api.apple.com/token#fragment",
                "https://api.apple.com:444/token", "https://api.apple.com/bad path"}) {
            LibraryDaap.Failure error = assertThrows(LibraryDaap.Failure.class,
                    () -> AmpCatalog.validateTokenServiceUrl(url));
            assertEquals(LibraryDaap.Kind.INVALID_URL, error.kind);
        }
    }
}
