package app.geminipatch.routing;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.os.Bundle;

/** Exercises public Android resolution and change notification APIs without an account. */
public final class RouteProbe extends Instrumentation {
    private static final String STOCK = "com.google.android.gms";
    private String micro;
    private final Bundle results = new Bundle();

    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        micro = args.getString("provider");
        start();
    }

    private void service(PackageManager pm, String namespace, String type, String expected) {
        String action = namespace + "." + type + ".service.START";
        ResolveInfo match = pm.resolveService(new Intent(action).setPackage(micro), 0);
        String actual = match == null ? "none" : match.serviceInfo.packageName + "/" + match.serviceInfo.name;
        results.putString(action, actual);
        if (expected != null && !actual.equals(micro + "/org.microg.gms." + expected))
            throw new AssertionError(action + " resolved to " + actual);
    }

    private void notify(Context context, String namespace) {
        String authority = namespace + ".phenotype";
        ProviderInfo provider = context.getPackageManager().resolveContentProvider(authority, 0);
        results.putString(authority, provider == null ? "none" : provider.packageName);
        Uri uri = new Uri.Builder().scheme("content").authority(authority)
                .appendPath(context.getPackageName()).build();
        boolean missing = namespace.equals(STOCK) && provider == null;
        try {
            context.getContentResolver().notifyChange(uri, null, 0);
            if (missing) throw new AssertionError("Missing authority did not fail as expected");
            results.putString(authority + ".notifyChange", "OK");
        } catch (SecurityException e) {
            if (!missing || !String.valueOf(e.getMessage()).contains("Failed to find provider " + authority)) throw e;
            results.putString(authority + ".notifyChange", "SecurityException: " + e.getMessage());
        }
        if (namespace.equals(micro) && (provider == null || !micro.equals(provider.packageName)))
            throw new AssertionError("Missing microG provider");
    }

    @Override public void onStart() {
        try {
            Context context = getTargetContext();
            PackageManager pm = context.getPackageManager();
            // Provider resolution alone does not imply the legacy Google flag reader will use it.
            int flags = pm.getApplicationInfo(micro, 0).flags;
            int systemFlags = ApplicationInfo.FLAG_SYSTEM | ApplicationInfo.FLAG_UPDATED_SYSTEM_APP;
            results.putString("microG.systemOrUpdatedSystemApp", Boolean.toString((flags & systemFlags) != 0));
            for (String ns : new String[] {STOCK, micro}) {
                boolean target = ns.equals(micro);
                service(pm, ns, "people", "people.PeopleService");
                service(pm, ns, "phenotype", target ? "phenotype.PhenotypeService" : null);
                service(pm, ns, "clearcut", target ? "clearcut.ClearcutLoggerService" : null);
                service(pm, ns, "clearcut.sampler", null);
                notify(context, ns);
            }
            finish(Activity.RESULT_OK, results);
        } catch (Throwable failure) {
            results.putString("error", failure.toString());
            finish(Activity.RESULT_CANCELED, results);
        }
    }
}
