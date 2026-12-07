package io.github.bryceaspringfield.morphe.extension.reddit;

import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.DISABLE_QUIC;
import static io.github.bryceaspringfield.morphe.extension.reddit.FilterSettings.getBoolean;

final class Network {

    private Network() {
    }

    static boolean quicEnabled(boolean requested) {
        return requested && !getBoolean(DISABLE_QUIC);
    }
}
