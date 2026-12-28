/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 * Written by lavinhoque33, 2026-12-27.
 */

package app.morphe.extension.shared.spoof;

import java.net.HttpURLConnection;
import java.nio.ByteBuffer;

/** Tracks one plain stream range on the thread that opened it. */
final class PlainStreamResponse {
    private static final byte UMP_PART_SABR_ERROR = 44;
    private static final int ATTESTATION_REQUIRED = 3;

    private boolean checkFirstPart;
    private boolean checkDenied;
    private int readStart;
    private boolean sabrError;
    private boolean denied;
    private SabrResponseReader reader;

    void reset(boolean checkUmp, boolean checkDenied) {
        checkFirstPart = checkUmp;
        this.checkDenied = checkUmp && checkDenied;
        sabrError = false;
        denied = false;
        reader = null;
    }

    void beforeRead(ByteBuffer buffer) {
        if (checkFirstPart || reader != null) {
            readStart = buffer.position();
        }
    }

    void afterRead(ByteBuffer buffer) {
        if ((!checkFirstPart && reader == null) || buffer.position() <= readStart) {
            return;
        }

        if (checkFirstPart) {
            checkFirstPart = false;
            sabrError = buffer.get(readStart) == UMP_PART_SABR_ERROR;
            if (sabrError || !checkDenied) {
                return;
            }

            reader = new SabrResponseReader();
        }

        try {
            int status = reader.read(buffer, readStart, buffer.position());
            if (reader.sawMedia()) {
                reader = null;
            } else if (status >= 0) {
                denied = status == ATTESTATION_REQUIRED;
            }
        } catch (IllegalStateException oversizedStatus) {
            // An unsupported status part is not evidence of denial.
            reader = null;
        }
    }

    /** A SABR error is transient. An explicit refusal is not an HTTP error and must not trigger a retry. */
    int takeError(long remainingBytes) throws StreamAccessDeniedException {
        if (sabrError) {
            sabrError = false;
            return HttpURLConnection.HTTP_UNAVAILABLE;
        }

        // A later chunk can still contain media, even after a complete denial status.
        if (remainingBytes == 0 && reader != null && denied && reader.isComplete()) {
            reader = null;
            throw new StreamAccessDeniedException();
        }

        return 0;
    }
}
