package e.e.a;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.ResolveInfo;
import android.net.Uri;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import com.sauzask.nicoid.NicoidVideoActivity;
import com.sauzask.nicoid.NicoidVideoFragment;
import com.sauzask.nicoid.NicoidVideoInfoActivity;
import com.sauzask.nicoid.NicoidVideoPlayerMenuFragment;
import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/** Video identity is read from the visible owner's page, never the global/background queue. */
public final class VideoLinks267 implements MenuItem.OnMenuItemClickListener, View.OnClickListener {
    private static final int COPY=0, OPEN=1, SHARE=2, FIRST=0x67d1;
    private static final int STOCK_OPEN=0x7f0f00cf, STOCK_SHARE=0x7f0f00d2;
    // Stock 6.49 creates these two MenuItems only in NicoidVideoInfoActivity and dispatches
    // through onOptionsItemSelected, not an existing click listener. Never leave a visible
    // previously bound row on a page without a valid video, or retain an obsolete Activity.
    private static final WeakHashMap<MenuItem,Boolean> hiddenStock=new WeakHashMap<>();
    private static final VideoLinks267 INACTIVE=new VideoLinks267(null,null,null,null,0,-1);
    // Caller-visible MenuItems from the platform/AppCompat are retained (incl. popup styling).
    private final Activity activity;
    private final Object owner;
    private final String id, title;
    private final int generation, page, action;
    private final NicoidVideoPlayerMenuFragment panel;
    private VideoLinks267(Activity a, Object o, String i, String t, int g, int p) {
        activity=a; owner=o; id=i; title=t; generation=g; page=p; action=-1; panel=null;
    }
    private VideoLinks267(NicoidVideoPlayerMenuFragment f, int op) {
        activity=null; owner=null; id=title=null; generation=page=-1; panel=f; action=op;
    }
    private static boolean live(Activity a) { return a!=null && !a.isDestroyed() && !a.isFinishing(); }
    private static VideoLinks267 current(Activity a) {
        if (!live(a)) return null;
        MultiTabs227.Host host=(MultiTabs227.Host)MultiTabs227.HOSTS.get(a);
        int gen=host==null ? 0 : host.generation;
        Object owner=a;
        String id=null,title=null; int page;
        if (VideoTabInlineController248.videoChromeActive(a)) {
            if (host==null) return null;
            SavedTabs227.Tab t=MultiTabs227.data().find(host.currentId);
            if (t==null || t.videoHistory248==null) return null;
            VideoTabHistory248.Entry e=t.videoHistory248.current();
            if (e==null || (e.page!=0 && e.page!=1)) return null;
            owner=t; id=e.videoId; title=e.title; page=e.page;
            if (page==0) {
                Object f=VideoTabInlineController248.switchPlayer248(a);
                if (f instanceof NicoidVideoFragment) {
                    NicoidVideoFragment player=(NicoidVideoFragment)f;
                    if (VideoTabHistory248.isVideoId(player.b0)) { id=player.b0; title=player.c0; }
                }
            }
        } else if (a instanceof NicoidVideoInfoActivity || a instanceof NicoidVideoActivity) {
            String nativeSlot=a.getIntent()==null ? null : a.getIntent().getStringExtra("nicoid_saved_tab_id");
            if (host!=null && nativeSlot!=null && !nativeSlot.equals(host.currentId)) return null;
            if (a instanceof NicoidVideoInfoActivity) {
                NicoidVideoInfoActivity info=(NicoidVideoInfoActivity)a;
                id=info.E; title=info.F; page=1;
            } else {
                NicoidVideoActivity playback=(NicoidVideoActivity)a;
                NicoidVideoFragment player=playback.v;
                if (player!=null && VideoTabHistory248.isVideoId(player.b0)) { id=player.b0; title=player.c0; }
                else id=playback.u;
                page=0;
            }
        } else return null;
        return VideoTabHistory248.isVideoId(id) ? new VideoLinks267(a,owner,id,title,gen,page) : null;
    }
    public static void prepare(Activity a, Menu m) {
        if (m==null) return;
        VideoLinks267 snapshot=current(a);
        for (int op=COPY; op<=SHARE; op++) {
            int key=FIRST+op;
            MenuItem existing=m.findItem(key);
            // Reuse only the native video-information menu's known stock rows. Do not
            // replace another screen's listeners even if it happens to use the same IDs.
            MenuItem stock=op==COPY || !(a instanceof NicoidVideoInfoActivity)
                    ? null : m.findItem(op==OPEN ? STOCK_OPEN : STOCK_SHARE);
            if (stock!=null) {
                if (snapshot==null) {
                    if (stock.isVisible()) {
                        hiddenStock.put(stock,Boolean.TRUE);
                        stock.setVisible(false);
                    }
                    // A late click on a dismissed popup must not fall through to stock dispatch.
                    stock.setOnMenuItemClickListener(INACTIVE);
                } else if (hiddenStock.remove(stock)!=null) stock.setVisible(true);
            }
            if (snapshot==null || stock!=null && stock.isVisible()) {
                if (existing!=null) m.removeItem(key);
                if (snapshot!=null && stock!=null && stock.isVisible()) stock.setOnMenuItemClickListener(snapshot);
                continue;
            }
            if (existing==null) {
                String label=op==COPY ? PanelUi.tr(a,"URLをコピー","Copy URL","複製網址")
                           : op==OPEN ? PanelUi.tr(a,"他のアプリで開く","Open in another app","用其他應用程式開啟")
                                      : PanelUi.tr(a,"共有","Share","分享");
                existing=m.add(0,key,0,label);
                existing.setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
            }
            existing.setOnMenuItemClickListener(snapshot);
        }
    }
    public boolean onMenuItemClick(MenuItem item) {
        int key=item.getItemId();
        int op=key==STOCK_OPEN ? OPEN : key==STOCK_SHARE ? SHARE : key-FIRST;
        VideoLinks267 now=current(activity);
        if (op>=COPY && op<=SHARE && now!=null && now.owner==owner && now.page==page
                && now.generation==generation && now.id.equals(id))
            dispatch(activity,op,now.id,now.title);
        // Consume a stale menu. Never hand it to an old Activity's options handler.
        return true;
    }
    // The in-player panel keeps its existing copy/title/URL dialog. Its URL action uses v0.a as below.
    public static void shareButton(View v, NicoidVideoPlayerMenuFragment p, View.OnClickListener original) { bind(v,p,original,SHARE); }
    public static void openButton(View v, NicoidVideoPlayerMenuFragment p, View.OnClickListener original) { bind(v,p,original,OPEN); }
    private static void bind(View v, NicoidVideoPlayerMenuFragment p, View.OnClickListener original,int op) {
        if (!(p.a0 instanceof NicoidVideoFragment)) v.setOnClickListener(original);
        else v.setOnClickListener(new VideoLinks267(p,op));
    }
    public void onClick(View v) {
        if (!v.isShown() || !v.isAttachedToWindow() || panel==null || !(panel.a0 instanceof NicoidVideoFragment)) return;
        NicoidVideoFragment f=(NicoidVideoFragment)panel.a0;
        Activity a=panel.Z;
        if (!live(a) || !VideoTabHistory248.isVideoId(f.b0)) return;
        if (VideoTabInlineController248.videoChromeActive(a)) {
            if (VideoTabInlineController248.switchPlayer248(a)!=f) return;
        } else if (a instanceof NicoidVideoActivity) {
            if (((NicoidVideoActivity)a).v!=f) return;
        } else return;
        // Also reject a native child whose saved slot is no longer selected, even if
        // its old view remains attached during an outgoing transition.
        VideoLinks267 now=current(a);
        if (now==null || now.page!=0 || !f.b0.equals(now.id)) return;
        dispatch(a,action,now.id,now.title);
    }
    private static void dispatch(Activity a,int op,String id,String title) {
        // Never forward a playback URL, Intent extras, referrer, query string, or media access token.
        if (!VideoTabHistory248.isVideoId(id)) return;
        String url="https://nico.ms/"+id;
        try {
            if (op==COPY) { v0.a(url,a); return; }
            Intent target;
            if (op==OPEN) target=new Intent(Intent.ACTION_VIEW,Uri.parse(url));
            else target=new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT,
                        (title==null || title.length()==0 ? "" : title+" ")+url+" #nicoid #"+id);
            Intent chooser=Intent.createChooser(target,null);
            // Query *only our own package*; package visibility must not hide external apps from the system chooser.
            String pkg=a.getPackageName();
            Intent self=new Intent(target).setPackage(pkg);
            List<ResolveInfo> matches=a.getPackageManager().queryIntentActivities(self,0);
            ArrayList<ComponentName> excluded=new ArrayList<ComponentName>();
            for (ResolveInfo r:matches) if (r.activityInfo!=null && pkg.equals(r.activityInfo.packageName))
                excluded.add(new ComponentName(pkg,r.activityInfo.name));
            if (!excluded.isEmpty()) chooser.putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS,excluded.toArray(new ComponentName[excluded.size()]));
            a.startActivity(chooser);
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(a,PanelUi.tr(a,"操作できるアプリがありません","No app available for this action","沒有可處理此操作的應用程式"),Toast.LENGTH_SHORT).show();
        }
    }
}
