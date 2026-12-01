package dev.rikunode.futatabi.imageng;

import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

/** Installed only by the optional image NG patch. No exported endpoint. */
public final class ImageNgRuntimeProvider extends ContentProvider {
    @Override public boolean onCreate(){
        try{
            if(getContext()!=null&&android.os.Build.VERSION.SDK_INT>=29&&
                    getContext().getApplicationContext() instanceof Application&&ImageNgNative.load(getContext()))
                { new ImageNgRuntimeController((Application)getContext().getApplicationContext()).start(); android.util.Log.i("FutatabiImageNg","Controller started"); }
            else android.util.Log.w("FutatabiImageNg","Controller prerequisites unavailable");
        }catch(RuntimeException|LinkageError e){android.util.Log.w("FutatabiImageNg","Controller startup failed: "+e.getClass().getSimpleName());}
        return true;
    }
    @Override public String getType(Uri u){return null;}
    @Override public Cursor query(Uri u,String[] p,String s,String[] a,String sort){return null;}
    @Override public Uri insert(Uri u,ContentValues v){return null;}
    @Override public int update(Uri u,ContentValues v,String s,String[] a){return 0;}
    @Override public int delete(Uri u,String s,String[] a){return 0;}
}
