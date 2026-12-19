package app.pebblepatches.extension.udisc;

import java.util.UUID;

import app.pebblepatches.extension.pebble.PebbleDictionary;
import app.pebblepatches.extension.pebble.PebbleListenerService;

/**
 * Receives messages from the UDisc watchapp. Declared in the manifest by the "Pebble support" patch.
 */
public final class UDiscPebbleListenerService extends PebbleListenerService {
    @Override
    protected boolean onMessageReceived(UUID watchappUuid, PebbleDictionary data, String watchId) {
        return UDiscPebbleProtocol.WATCHAPP_UUID.equals(watchappUuid) && PebbleBridge.onWatchMessage(data);
    }

    @Override
    protected void onAppOpened(UUID watchappUuid, String watchId) {
        if (UDiscPebbleProtocol.WATCHAPP_UUID.equals(watchappUuid)) PebbleBridge.onWatchAppOpened();
    }

    @Override
    protected void onAppClosed(UUID watchappUuid, String watchId) {
        if (UDiscPebbleProtocol.WATCHAPP_UUID.equals(watchappUuid)) PebbleBridge.onWatchAppClosed();
    }
}
