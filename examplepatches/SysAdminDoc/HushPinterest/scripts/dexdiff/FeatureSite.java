package dexdiff;

import com.android.tools.smali.dexlib2.iface.Method;

final class FeatureSite {
    final Method method;
    final int at;
    FeatureSite(Method method, int at) { this.method = method; this.at = at; }
    String key() { return method + "@" + at; }
}
