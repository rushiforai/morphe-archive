// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.extension.rifisfun;

import android.net.Uri;
import app.edbfi.runtime.rifisfun.api.CommentRequest;
import app.reseam.runtime.Export;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

/** Called by rif's more-comments loader, which keeps its {@link CommentRequest} in a field the patch adds. */
public final class MoreComments {
    private MoreComments() {}

    @Export
    public static Object request(List<?> form) {
        return new CommentRequest(form);
    }

    @Export
    public static Uri uri(Object request, Uri endpoint) {
        return ((CommentRequest) request).uri(endpoint);
    }

    @Export
    public static List<?> form(Object request) {
        return ((CommentRequest) request).form();
    }

    @Export
    public static void sending(Object request, String token, Uri uri) {
        ((CommentRequest) request).sending(token, uri);
    }

    @Export
    public static InputStream answer(Object request, Object loader, InputStream body, String userAgent)
            throws IOException {
        return ((CommentRequest) request).answer(body, userAgent, () -> isLoadCanceled(loader));
    }

    /** The patch makes this call rif's AsyncTaskLoader.isLoadInBackgroundCanceled(), renamed by R8. */
    @Export
    private static native boolean isLoadCanceled(Object loader);
}
