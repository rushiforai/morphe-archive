// Copied from PebbleKit Android 2 (https://github.com/pebble-dev/PebbleKitAndroid2, MIT).
// The package and name must stay unchanged: they form the binder interface descriptor.
package io.rebble.pebblekit2.common;

interface SendDataCallback {
    void onResult(in Bundle bundle);
}
