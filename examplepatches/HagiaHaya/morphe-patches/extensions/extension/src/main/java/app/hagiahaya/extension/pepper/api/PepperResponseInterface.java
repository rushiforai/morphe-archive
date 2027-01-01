package app.hagiahaya.extension.pepper.api;

import androidx.annotation.Nullable;

import java.io.IOException;

/**
 * Added to the HTTP response class returned by {@link PepperApiInterface#patch_execute(Object)}.
 */
public interface PepperResponseInterface {
    int patch_getResponseCode();

    /**
     * @return The body of the response, or null if it has none.
     */
    @Nullable
    String patch_getResponseBody() throws IOException;
}
