package e.e.a;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import com.sauzask.nicoid.NicoidNicorepoActivity;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Two explicitly opened local-library pages using the existing native tab host. */
final class LocalLibraryRoutes272 {
    static final String BOOK="videobookmarks", SERIES="registeredseries";
    static final String EXTRA="nicoid_local_library_page";
    private static final String HOST="com.sauzask.nicoid.NicoidNicorepoActivity";
    private LocalLibraryRoutes272(){}
    static boolean isPage(String s){return BOOK.equals(s)||SERIES.equals(s);}
    static String screen(Intent i){
        if(i==null||i.getComponent()==null||!HOST.equals(i.getComponent().getClassName()))return null;
        try{String s=i.getStringExtra(EXTRA);return isPage(s)?s:null;}catch(RuntimeException bad){return null;}
    }
    static String screen(Activity a){return a instanceof NicoidNicorepoActivity?screen(a.getIntent()):null;}
    static boolean active(Activity a){return screen(a)!=null;}
    static boolean same(Intent a,Intent b){return Objects.equals(screen(a),screen(b));}
    static String title(Context c,String s){
        return BOOK.equals(s)?PanelUi.tr(c,"ブックマーク","Bookmarks","書籤"):PanelUi.tr(c,"シリーズ","Series","系列");
    }
    static String subtitle(Context c,String s){
        return BOOK.equals(s)?PanelUi.tr(c,"動画内の再生位置を保存","Save positions within videos","儲存影片內的播放位置"):
                PanelUi.tr(c,"登録したシリーズの視聴進捗","Viewing progress of registered series","已登錄系列的觀看進度");
    }
    static Intent intent(Context c,String s){
        if(!isPage(s))throw new IllegalArgumentException("Unknown local page");
        return new Intent(Intent.ACTION_VIEW).setClassName(c,HOST).putExtra(EXTRA,s).putExtra("name",title(c,s));
    }
    static void restore(Intent i,SavedTabs227.Tab t){if(i!=null&&t!=null&&isPage(t.screen))i.putExtra(EXTRA,t.screen);}
    static boolean choice(SavedTabs227.Tab t,int index){
        // Existing ranked option is handled separately; indices 1..8 are the stock routes.
        if(index!=9&&index!=10)return false;
        t.screen=index==9?BOOK:SERIES;t.kind=3;return true;
    }
    static String[] labels(Activity a,String[] original){
        if(original==null||original.length!=10)return original;
        String[] out=Arrays.copyOf(original,12);out[10]=title(a,BOOK);out[11]=title(a,SERIES);return out;
    }
    static boolean label(Activity a,SavedTabs227.Tab t){if(t==null||!isPage(t.screen))return false;t.label=title(a,t.screen);return true;}
    static boolean page(Activity a){
        String s=screen(a);if(s==null)return false;
        NicoidNicorepoActivity host=(NicoidNicorepoActivity)a;
        if(host.y!=null&&s.equals(host.y.getTag(EXTRA_HASH))&&host.y.getParent()!=null)return true;
        View view;
        try{view=BOOK.equals(s)?BookmarkUi268.global(a):SeriesProgressUi268.global(a);}
        catch(RuntimeException failure){view=null;}
        if(view==null){
            android.widget.LinearLayout unavailable=PanelUi.column(a);
            unavailable.addView(PanelUi.text(a,PanelUi.tr(a,"保存した一覧を読み込めませんでした","Could not read saved items","無法讀取已儲存項目"),16));
            view=unavailable;
        }
        view.setTag(EXTRA_HASH,s);
        ThemeChoice.background(view);
        host.y=view;host.H=false;host.I=true;a.setTitle(title(a,s));
        Object bar=MultiTabs227.get(a,"O");TabChrome228.bar(bar,"b",title(a,s));TabChrome228.bar(bar,"a","");
        return true;
    }
    // A resource-ID-shaped tag avoids replacing either page's own ordinary tag.
    private static final int EXTRA_HASH=0x7e0a0272;
    @SuppressWarnings({"rawtypes","unchecked"})
    static void drawer(Context c,ArrayList rows){
        int history=-1;
        for(int n=rows.size()-1;n>=0;n--){
            Object row=rows.get(n);if(!(row instanceof Map))continue;
            Object raw=((Map)row).get("intent");if(!(raw instanceof Intent))continue;
            Intent i=(Intent)raw;
            if(screen(i)!=null){rows.remove(n);if(history>n)history--;continue;}
            if(i.getComponent()!=null&&"com.sauzask.nicoid.NicoidVideoListActivity".equals(i.getComponent().getClassName())&&i.getIntExtra("type",0)==8)history=n;
        }
        if(history<0)return;
        for(String s:new String[]{BOOK,SERIES}){
            Map row=new HashMap();row.put("title",title(c,s));row.put("subtitle",subtitle(c,s));row.put("islabel",Boolean.FALSE);
            row.put("type",Integer.valueOf(0));row.put("id",s);row.put("intent",intent(c,s));rows.add(++history,row);
        }
    }
    static int badge(Object raw){if(!(raw instanceof SavedTabs227.Tab))return 0;String s=((SavedTabs227.Tab)raw).screen;return BOOK.equals(s)?14:SERIES.equals(s)?15:0;}
    static boolean describe(View v,int kind){if(v==null||kind<14||kind>15)return false;v.setContentDescription(title(v.getContext(),kind==14?BOOK:SERIES));return true;}
    static boolean drawBadge(Canvas c,int kind,Paint p){
        // The native badge owner has already normalized the supplied canvas to 16x16.
        if(kind==14){c.drawLine(4,2.6f,12,2.6f,p);c.drawLine(12,2.6f,12,13.4f,p);c.drawLine(12,13.4f,8,10.1f,p);c.drawLine(8,10.1f,4,13.4f,p);c.drawLine(4,13.4f,4,2.6f,p);return true;}
        if(kind==15){c.drawRoundRect(2.8f,4.5f,13.2f,13.2f,1.5f,1.5f,p);c.drawLine(4,2.5f,12,2.5f,p);c.drawLine(6.7f,7,10.1f,8.9f,p);c.drawLine(10.1f,8.9f,6.7f,10.8f,p);c.drawLine(6.7f,10.8f,6.7f,7,p);return true;}
        return false;
    }
}
