package app.template.extension.downloads;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.LinearLayout;
import java.util.Arrays;
import java.util.HashSet;

/** Device fixture. Intercept only this test activity's outbound intents. */
public final class DownloadSmoke extends Activity {
    int calls, attempts;
    boolean missingAlias;
    Intent sent;
    private void check(boolean pass) {
        if (!pass) throw new AssertionError("Download smoke failed");
    }
    private LinearLayout panel(Context c) {
        LinearLayout root = new LinearLayout(c);
        root.setOrientation(LinearLayout.VERTICAL);
        return root;
    }

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        String origin = "https://example.org";
        String url = origin + "/public.pdf";
        Object profile = new Object();
        Object sheet = new Object();
        Context capture = new ContextWrapper(this) {
            @Override public Context getApplicationContext() { return this; }
            @Override public void startActivity(Intent i) {
                attempts++;
                if (missingAlias && i.getComponent() != null)
                    throw new android.content.ActivityNotFoundException();
                calls++;
                sent = new Intent(i);
            }
        };
        LinearLayout view = panel(capture);
        setContentView(view);
        ExternalDownload.bind(sheet,view,profile,url);
        check(view.getChildCount() == 0);
        ExternalDownload.profile(profile,true);
        ExternalDownload.bind(sheet,view,profile,url);
        check(view.getChildCount() == 0);
        ExternalDownload.profile(profile,false);
        ExternalDownload.bind(sheet,view,profile,url + "?key=private");
        check(view.getChildCount() == 0);
        ExternalDownload.bind(sheet,view,profile,url);
        check(view.getChildCount() == 1 && !ExternalDownload.handoff(sheet,"public.pdf"));
        for (String pkg : new String[]{DownloadPolicy.ADM, DownloadPolicy.ONE_DM}) {
            getSharedPreferences("vogelkop.downloads",0).edit().putString(origin,pkg).commit();
            Object other = new Object();
            ExternalDownload.bind(other,panel(capture),profile,"https://other.example/file.pdf");
            check(!ExternalDownload.handoff(other,"file.pdf"));
            for (int i = 0; i < 2; i++) {
                Object next = new Object();
                ExternalDownload.bind(next,panel(capture),profile,url);
                boolean one = DownloadPolicy.ONE_DM.equals(pkg);
                missingAlias = one && i == 1;
                int previous = attempts;
                int before = calls;
                check(ExternalDownload.handoff(next,"public.pdf"));
                check(ExternalDownload.handoff(next,"public.pdf"));
                check(calls == before+1 && pkg.equals(sent.getPackage()));
                check(attempts == previous + (missingAlias ? 2 : 1));
                if (one && !missingAlias) {
                    check(pkg.equals(sent.getComponent().getPackageName()));
                    check("idm.internet.download.manager.UrlHandlerDownloader".equals(
                        sent.getComponent().getClassName()));
                } else {
                    check(sent.getComponent() == null);
                }
                check(Intent.ACTION_SEND.equals(sent.getAction()) && "text/plain".equals(sent.getType()));
                check(sent.getExtras().keySet().equals(new HashSet<>(Arrays.asList(Intent.EXTRA_TITLE, Intent.EXTRA_TEXT))));
                check(url.equals(sent.getStringExtra(Intent.EXTRA_TEXT)));
                check("public.pdf".equals(sent.getStringExtra(Intent.EXTRA_TITLE)));
            }
            Object missing = new Object();
            ExternalDownload.bind(missing,panel(this),profile,url);
            check(!ExternalDownload.handoff(missing,"public.pdf"));
        }
        getSharedPreferences("vogelkop.downloads",0).edit().clear().commit();
        check(!ExternalDownload.handoff(sheet,"public.pdf"));
        Log.i("VogelkopTest","PASS two managers, persistence, extras, isolation, missing app, reset");
        finish();
    }
}
