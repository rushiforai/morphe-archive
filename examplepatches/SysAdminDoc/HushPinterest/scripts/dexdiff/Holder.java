package dexdiff;

import com.android.tools.smali.dexlib2.iface.Method;

/**
 * A method outside the bundle's own code that loads every string of a start-call, next-call,
 * sole-call or once-call rule: its signature, whether it has the rule's shape, and the method
 * itself, which the rule reads again once it knows which one it picked.
 */
final class Holder {
    final String method;
    final boolean shaped;
    final Method m;

    Holder(String method, boolean shaped, Method m) {
        this.method = method;
        this.shaped = shaped;
        this.m = m;
    }
}
