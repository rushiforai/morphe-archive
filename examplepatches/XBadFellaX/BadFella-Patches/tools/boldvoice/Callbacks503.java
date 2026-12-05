// Restores the Phenotype update receiver from play-services-measurement-impl 23.2.0.
// The callback is inlined by R8 into mlc.onReceive in BoldVoice build 503.
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import java.util.concurrent.ConcurrentHashMap;

class mlc extends BroadcastReceiver {
    static volatile qx9 a;

    @Override public void onReceive(Context context, Intent intent) {
        String name = intent.getStringExtra("com.google.android.gms.phenotype.PACKAGE_NAME");
        if (name == null) return;
        if (name.contains("../") || name.contains("/..")) {
            Log.w("PhUpdateBroadcastRecv", "Invalid config package; ignoring update.");
            return;
        }
        qx9 callback = a;
        if (callback == null) {
            Log.w("PhUpdateBroadcastRecv", "No callback registered; ignoring update.");
            return;
        }
        c39 registry = (c39) callback.a;
        yfc entry = (yfc) ((ConcurrentHashMap<?, ?>) registry.a).get(name);
        if (entry != null) entry.a.b();
    }
}

// Compile-time descriptors only; the resource generator excludes these stubs.
class qx9 { Object a; }
class c39 { Object a; }
class yfc { jic a; }
class jic { public void b() {} }
