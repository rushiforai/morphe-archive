package dev.rikunode.futatabi.morpheprobe;

import android.app.Instrumentation;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.io.FileInputStream;
import java.io.ByteArrayOutputStream;
import java.util.LinkedHashSet;
import org.json.JSONArray;
import org.json.JSONObject;

/** Isolated clone only. Does not send posts or modify persistent NG rules. */
public final class NgRuntimeGate extends Instrumentation {
    private static native int publish(byte[] rows);
    private static native long counters();
    private static native byte[] selected();
    private Bundle arguments;
    @Override public void onCreate(Bundle b){super.onCreate(b);arguments=b;start();}
    private byte[] actualImgRows() throws Exception {
        File ledger=new File(getTargetContext().getFilesDir(),"MyJsonCacheManager.json");
        if(!ledger.isFile()||ledger.length()>8*1024*1024)return new byte[0];
        ByteArrayOutputStream raw=new ByteArrayOutputStream();
        try(FileInputStream in=new FileInputStream(ledger)){
            byte[] b=new byte[8192];int n;
            while((n=in.read(b))!=-1){if(raw.size()+n>8*1024*1024)throw new IllegalStateException("ledger bound");raw.write(b,0,n);}
        }
        JSONArray entries=new JSONArray(new String(raw.toByteArray(),StandardCharsets.UTF_8));
        LinkedHashSet<String> ids=new LinkedHashSet<>();
        for(int i=0;i<Math.min(entries.length(),50000)&&ids.size()<64;i++){
            JSONObject e=entries.optJSONObject(i);if(e==null)continue;
            String url=e.optString("url","");
            String prefix=url.startsWith("https://")?"https://img.2chan.net/b/thumb/":"http://img.2chan.net/b/thumb/";
            if(!url.startsWith(prefix)||!url.endsWith("s.jpg"))continue;
            String number=url.substring(prefix.length(),url.length()-5);
            if(number.matches("[0-9]{10,20}"))ids.add(number);
        }
        byte[] rows=new byte[ids.size()*24];int off=0;
        for(String id:ids){rows[off]=1;rows[off+1]=1;rows[off+2]=(byte)id.length();
            System.arraycopy(id.getBytes(StandardCharsets.US_ASCII),0,rows,off+3,id.length());off+=24;}
        return rows;
    }
    @Override public void onStart(){
        Bundle result=new Bundle();
        boolean loaded=false;
        try {
            if(!"com.nanasaki.ftutter.videogate".equals(getTargetContext().getPackageName()))
                throw new IllegalStateException("isolated clone required");
            System.load(new File(getContext().getApplicationInfo().nativeLibraryDir,"libngruntimeprobe.so").getAbsolutePath());
            loaded=true;
            Intent launch=getTargetContext().getPackageManager().getLaunchIntentForPackage(getTargetContext().getPackageName());
            if(launch==null)throw new IllegalStateException("no clone launcher");
            launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            android.app.Activity activity=startActivitySync(launch);
            long initial=-1;
            for(int i=0;i<30;i++){initial=counters();if(initial!=-1)break;SystemClock.sleep(500);}
            if(initial==-1)throw new IllegalStateException("guarded loaded libapp not found");
            int first=publish(new byte[0]);
            if(first<=0||(first&1)!=0)throw new IllegalStateException("initial publication failed: "+first);
            if(publish(new byte[1])!=-2||publish(new byte[24])!=-4)
                throw new IllegalStateException("invalid row was not rejected");
            if ("selection".equals(arguments.getString("feature_mode"))||"menu".equals(arguments.getString("feature_mode"))) {
                Bundle ready=new Bundle();ready.putString("stage","WAITING_FOR_REAL_LONG_PRESS");
                sendStatus(1,ready);
                byte[] event=null;
                for(int i=0;i<160;i++){
                    event=selected();
                    if(event!=null)break;
                    SystemClock.sleep(250);
                }
                if(event==null)throw new IllegalStateException("no exact rendered selection event");
                int board=event[4]&255, variant=event[5]&255, n=event[6]&255;
                String[] bases={"https://img.2chan.net/b/","https://may.2chan.net/b/","https://jun.2chan.net/jun/",
                    "http://127.0.0.1:18765/aimoge/","http://127.0.0.1:18765/animanch/","http://127.0.0.1:18765/mebuki/"};
                if(board<1||board>6||variant>1||n<10||n>20)throw new IllegalStateException("invalid selection");
                dev.rikunode.futatabi.imageng.ImageNgCatalogIndex.Key key=dev.rikunode.futatabi.imageng.ImageNgCatalogIndex.key(
                    bases[board-1],new String(event,7,n,StandardCharsets.US_ASCII),
                    dev.rikunode.futatabi.imageng.ImageNgCatalogIndex.Variant.values()[variant]);
                if(key==null)throw new IllegalStateException("invalid selected key");
                dev.rikunode.futatabi.imageng.ImageNgFeatures f=null;
                for(int i=0;i<12&&f==null;i++){
                    f=dev.rikunode.futatabi.imageng.ImageNgCacheLookup.extract(getTargetContext(),key);
                    if(f==null)SystemClock.sleep(500);
                }
                result.putString("selected_board",key.board);
                result.putString("selected_variant",key.variant.name());
                result.putBoolean("selected_features_present",f!=null);
                if(f==null)throw new IllegalStateException("selected image unavailable in exact cache");
                if("menu".equals(arguments.getString("feature_mode"))) {
                    dev.rikunode.futatabi.imageng.NgRuntimeUiGate.run(this,activity,key,f,actualImgRows(),
                        rows->{int seq=publish(rows);return seq>0&&(seq&1)==0;},NgRuntimeGate::counters,result);
                }else result.putString("gate","REAL_LONG_PRESS_FEATURE_CAPTURE_PASS");
                finish(0,result);
                return;
            }
            byte[] rows=actualImgRows();
            if(rows.length==0)throw new IllegalStateException("no img/THUMB cache fixture");
            if ("exact".equals(arguments.getString("feature_mode"))) {
                dev.rikunode.futatabi.imageng.NgRuntimeFeatureRows.Result features =
                    dev.rikunode.futatabi.imageng.NgRuntimeFeatureRows.build(getTargetContext(),rows);
                result.putInt("actual_features_decoded",features.decoded);
                rows=features.rows;
            }
            int second=publish(rows);
            result.putInt("fixture_rows",rows.length/24);
            if(second!=first+2)throw new IllegalStateException("row publication failed: "+second);
            Bundle stage=new Bundle();
            stage.putInt("published_sequence",second);
            stage.putInt("fixture_rows",rows.length/24);
            sendStatus(1,stage);
            int wait=Integer.parseInt(arguments.getString("wait_ms","5000"));
            SystemClock.sleep(Math.max(0,Math.min(wait,60000)));
            long after=counters();
            int clear=publish(new byte[0]);
            if(clear!=second+2||after==-1)throw new IllegalStateException("clear failed");
            result.putLong("predicate_visits_delta",(after>>>32)-(initial>>>32));
            result.putLong("predicate_matches_delta",(after&0xffffffffL)-(initial&0xffffffffL));
            result.putInt("publish_sequence",second);result.putInt("clear_sequence",clear);
            result.putString("gate","JNI_PUBLISH_AND_CLEAR_PASS");
            finish(0,result);
        }catch(Throwable e){
            if(loaded)try{publish(new byte[0]);}catch(Throwable ignored){}
            result.putString("error",e.getClass().getSimpleName()+": "+String.valueOf(e.getMessage()));
            finish(2,result);
        }
    }
}
