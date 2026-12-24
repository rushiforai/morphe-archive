package android.content;
import android.content.pm.PackageManager;
import android.os.*;
import java.util.*;
public class Context {
    public final PackageManager packages = new PackageManager();
    public final Set<String> granted = new HashSet<>();
    public String sentTo;
    public String getPackageName() { return "shop.copy"; }
    public PackageManager getPackageManager() { return packages; }
    public int checkSelfPermission(String name) { return granted.contains(name) ? 0 : -1; }
    public void sendBroadcast(Intent i, String p) { sentTo = p; }
    public void sendBroadcastAsUser(Intent i, UserHandle u, String p) { sentTo = p; }
    public void sendOrderedBroadcast(Intent i, String p, BroadcastReceiver r, Handler h, int c, String d, Bundle e) { sentTo = p; }
    public void sendOrderedBroadcastAsUser(Intent i, UserHandle u, String p, BroadcastReceiver r, Handler h, int c, String d, Bundle e) { sentTo = p; }
}
