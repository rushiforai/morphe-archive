// Copied from PebbleKit Android 2 (https://github.com/pebble-dev/PebbleKitAndroid2, MIT).
// The package and name must stay unchanged: they form the binder interface descriptor.
package io.rebble.pebblekit2.common;

import io.rebble.pebblekit2.common.SendDataCallback;

interface UniversalRequestResponse {
    void request(in Bundle data, in SendDataCallback callback);
}
