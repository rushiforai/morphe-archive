package dev.rikunode.futatabi.settings;

import android.app.Activity;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** Private bootstrap independent of the optional image-NG provider. */
public final class SettingsSearchProvider extends ContentProvider {
    @Override public boolean onCreate(){
        if(getContext()==null||!(getContext().getApplicationContext() instanceof Application))return true;
        Application app=(Application)getContext().getApplicationContext();
        List<SettingsSearch.Row> rows=new ArrayList<>();
        Set<String> cats=new LinkedHashSet<>();
        boolean ng=app.getPackageManager().resolveContentProvider(app.getPackageName()+".futatabi.imageng",0)!=null;
        try(BufferedReader r=new BufferedReader(new InputStreamReader(app.getAssets().open(
                "futatabi-settings-search/index.tsv"),StandardCharsets.UTF_8))){
            String line;
            while((line=r.readLine())!=null){
                String[] a=line.split("\t",-1);
                if(a.length!=2||a[0].isEmpty())continue;
                if(cats.add(a[0]))rows.add(new SettingsSearch.Row(a[0],a[0]));
                if(!a[1].isEmpty()&&(ng||!a[1].equals("NG画像（画像NG）")))
                    rows.add(new SettingsSearch.Row(a[0],a[1]));
            }
        }catch(IOException e){return true;}
        app.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks(){
            private SettingsSearch session;
            private Activity owner;
            @Override public void onActivityResumed(Activity a){
                if(!"com.Nanasaki.ftutter.MainActivity".equals(a.getClass().getName()))return;
                if(session!=null)session.close();
                owner=a;session=new SettingsSearch(a,rows);session.start();
            }
            @Override public void onActivityPaused(Activity a){if(a==owner&&session!=null){session.close();session=null;owner=null;}}
            @Override public void onActivityDestroyed(Activity a){onActivityPaused(a);}
            @Override public void onActivityCreated(Activity a,Bundle b){}
            @Override public void onActivityStarted(Activity a){}
            @Override public void onActivityStopped(Activity a){}
            @Override public void onActivitySaveInstanceState(Activity a,Bundle b){}
        });
        return true;
    }
    @Override public String getType(Uri u){return null;}
    @Override public Cursor query(Uri u,String[] p,String s,String[] a,String sort){return null;}
    @Override public Uri insert(Uri u,ContentValues v){return null;}
    @Override public int update(Uri u,ContentValues v,String s,String[] a){return 0;}
    @Override public int delete(Uri u,String s,String[] a){return 0;}
}
