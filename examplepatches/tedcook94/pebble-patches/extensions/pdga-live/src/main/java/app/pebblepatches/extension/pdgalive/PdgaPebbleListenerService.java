package app.pebblepatches.extension.pdgalive;

import java.util.UUID;

import app.pebblepatches.extension.pebble.PebbleDictionary;
import app.pebblepatches.extension.pebble.PebbleListenerService;

/**
 * Receives messages from the PDGA Live watchapp. Declared in the manifest by the "Pebble support" patch.
 */
public final class PdgaPebbleListenerService extends PebbleListenerService {
    @Override
    protected boolean onMessageReceived(UUID watchappUuid, PebbleDictionary data, String watchId) {
        return PdgaPebbleProtocol.WATCHAPP_UUID.equals(watchappUuid) && PdgaBridge.onWatchMessage(this, data);
    }

    @Override
    protected void onAppOpened(UUID watchappUuid, String watchId) {
        if (PdgaPebbleProtocol.WATCHAPP_UUID.equals(watchappUuid)) PdgaBridge.onWatchAppOpened(this);
    }

    @Override
    protected void onAppClosed(UUID watchappUuid, String watchId) {
        if (PdgaPebbleProtocol.WATCHAPP_UUID.equals(watchappUuid)) PdgaBridge.onWatchAppClosed();
    }
}
