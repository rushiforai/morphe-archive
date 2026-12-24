// SPDX-License-Identifier: AGPL-3.0-or-later
package app.edbfi.behaviour.web.previews;

import java.io.IOException;

/**
 * A website preview refused for good: a host or address previews must never reach, or a page too slow to read. Each
 * edition remembers it as it remembers an answer, so the preview isn't tried again each time it scrolls into view.
 */
public final class Refused extends IOException {
    public Refused(String message) {
        super(message);
    }

    public Refused(String message, Throwable cause) {
        super(message, cause);
    }
}
