// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.web.previews;

import java.io.IOException;

/**
 * A website preview that failed with an answer: a page with nothing to show, one that refused or was too slow, or a
 * page, image or redirect a preview may not ask. {@code WebsitePreviews} remembers it, so the preview isn't tried again
 * each time it scrolls into view.
 */
public final class Refused extends IOException {
    public Refused(String message) {
        super(message);
    }

    public Refused(String message, Throwable cause) {
        super(message, cause);
    }
}
