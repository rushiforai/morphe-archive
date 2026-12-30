// From bearinmindcat/morphe-patches (GPL-3.0), https://github.com/bearinmindcat/morphe-patches, same path. See NOTICE.

package com.samsung.android.cover;

/** Generated stand-in (generator: .github/scripts/samsung-standins in bearinmindcat/morphe-patches, not copied here): names and signatures Samsung Keyboard uses, answering "absent" off One UI (no Samsung code). */
public interface ICoverManager {
    com.samsung.android.cover.CoverState getCoverState();
    public static abstract class Stub extends android.os.Binder implements com.samsung.android.cover.ICoverManager {
        public Stub() {
        }
        public static com.samsung.android.cover.ICoverManager asInterface(android.os.IBinder p0) {
            return null;
        }
    }
}
