package e.e.a;

import android.app.Activity;
import android.app.Fragment;
import android.app.FragmentManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.net.Uri;
import android.widget.Toast;
import java.io.*;
import java.util.List;

/** Export only after an explicit SAF destination; never send the private ledger as a Binder extra. */
public final class WatchStatsExport270 extends Fragment {
    private static final String TAG="nicoid-watchstats-export-270";
    private static final int CREATE=270;
    private List<WatchStats268.Entry> snapshot;
    private long retained;
    private boolean writing;
    public WatchStatsExport270(){}
    static void open(Activity a){
        FragmentManager fm=a.getFragmentManager();if(fm.isStateSaved()||fm.findFragmentByTag(TAG)!=null)return;
        if(WatchStats268.loading()||WatchStats268.unreadable()){Toast.makeText(a,PanelUi.tr(a,"統計をエクスポートできませんでした","Could not export statistics","無法匯出統計"),Toast.LENGTH_SHORT).show();return;}
        WatchStatsExport270 f=new WatchStatsExport270();
        f.snapshot=WatchStats268.entries(a);f.retained=WatchStats268.retainedAfter();
        fm.beginTransaction().add(f,TAG).commitNow();
        try{f.startActivityForResult(new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("application/json").putExtra(Intent.EXTRA_TITLE,"nicoid-viewing-statistics.json"),CREATE);}
        catch(RuntimeException e){f.notice(false);f.finish();}
    }
    public void onCreate(Bundle b){super.onCreate(b);setRetainInstance(true);}
    public void onResume(){super.onResume();if(snapshot==null&&!writing)finish();}
    private void finish(){snapshot=null;if(isAdded())getFragmentManager().beginTransaction().remove(this).commitAllowingStateLoss();}
    private void notice(boolean ok){Activity a=getActivity();if(a!=null)Toast.makeText(a,PanelUi.tr(a,ok?"統計をエクスポートしました":"統計をエクスポートできませんでした",ok?"Statistics exported":"Could not export statistics",ok?"統計已匯出":"無法匯出統計"),Toast.LENGTH_SHORT).show();}
    public void onActivityResult(int req,int result,Intent data){
        super.onActivityResult(req,result,data);if(req!=CREATE||writing)return;if(result!=Activity.RESULT_OK){finish();return;}
        Uri uri=data==null?null:data.getData();Activity a=getActivity();
        if(a==null||uri==null||!"content".equals(uri.getScheme())||snapshot==null){notice(false);finish();return;}
        Context app=a.getApplicationContext();List<WatchStats268.Entry> rows=snapshot;long trim=retained;snapshot=null;writing=true;
        new Thread(()->{boolean success=false;try{String json=WatchStats268.exportRows(rows,trim);try(OutputStream out=app.getContentResolver().openOutputStream(uri,"wt")){if(out==null)throw new IOException("Missing output");try(OutputStreamWriter writer=new OutputStreamWriter(out,"UTF-8")){writer.write(json);}}success=true;}catch(Exception ignored){}
            boolean ok=success;new android.os.Handler(android.os.Looper.getMainLooper()).post(()->{writing=false;notice(ok);finish();});},"nicoid-stats-export").start();
    }
}
