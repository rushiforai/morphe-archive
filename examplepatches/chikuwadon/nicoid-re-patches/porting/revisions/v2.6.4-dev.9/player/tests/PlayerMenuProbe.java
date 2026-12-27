package e.e.a;
import android.view.View;
import android.content.SharedPreferences;
import com.sauzask.nicoid.NicoidVideoFragment;
import org.json.*;
import java.util.*;
public class PlayerMenuProbe {
    static int count;
    static void ok(boolean b){++count;if(!b)throw new AssertionError("assertion "+count);}
    static class Prefs implements SharedPreferences {
        boolean saved;int writes;
        public Editor edit(){return new Editor(){boolean pending;public Editor putBoolean(String k,boolean b){ok("player_isloop".equals(k));pending=b;return this;}public void apply(){saved=pending;writes++;}};}
    }
    static class Trigger implements Runnable {int n;public void run(){n++;}}
    public static void main(String[]args)throws Exception{
        View root=new View(),group=new View(),row=new View(),button=new View();
        group.parent=root;row.parent=group;button.parent=row;
        ok(LocalPlaylists.ownsPlayerButton309(button,root));
        ok(LocalPlaylists.ownsPlayerButton309(row,root));
        ok(!LocalPlaylists.ownsPlayerButton309(root,root));
        ok(!LocalPlaylists.ownsPlayerButton309(button,new View()));
        ok(!LocalPlaylists.ownsPlayerButton309(button,null));
        button.shown=false;ok(!LocalPlaylists.ownsPlayerButton309(button,root));button.shown=true;
        button.parent=null;ok(!LocalPlaylists.ownsPlayerButton309(button,root));
        NicoidVideoFragment f=new NicoidVideoFragment(),other=new NicoidVideoFragment();
        f.a0.duration=90123;
        x1 info=LocalPlaylists.currentPlayerRow309(f);
        ok("1:30".equals(info.a("length")));
        f.a0.duration=-1;ok(LocalPlaylists.currentPlayerRow309(f)==null);
        f.a0.duration=999;ok(LocalPlaylists.currentPlayerRow309(f)==null);
        f.a0.fail=true;ok(LocalPlaylists.currentPlayerRow309(f)==null);f.a0.fail=false;
        f.a0.duration=49000;f.x1.child=other.a0;ok(LocalPlaylists.currentPlayerRow309(f)==null);
        f.x1.child=f.a0;f.cast=true;ok(LocalPlaylists.currentPlayerRow309(f)==null);f.cast=false;
        LocalPlaylistData data=new LocalPlaylistData("{\"folders\":[],\"videos\":[],\"groups\":[]}");
        String id=data.folder("Fixture Playlist");
        java.lang.reflect.Method edit=LocalPlaylists.class.getDeclaredMethod("lambda$10",String.class,String.class,String.class,String.class,String.class,Object.class,LocalPlaylistData.class);edit.setAccessible(true);
        edit.invoke(null,id,"https://www.nicovideo.jp/watch/sm123","Sample","Owner","",info,data);
        ok(data.videos.length()==1);
        JSONObject entry=data.videos.getJSONObject(0);
        ok(entry.optString("length").equals("1:30"));
        entry.put("posttime","2026/12/24 09:30");entry.put("postedAt",1798072200000L);entry.put("videoinfo","preserved");
        edit.invoke(null,id,"https://www.nicovideo.jp/watch/sm123","Sample","Owner","",info,data);
        ok(data.videos.length()==1);ok(entry.optString("posttime").equals("2026/12/24 09:30"));
        ok(entry.optLong("postedAt")==1798072200000L);ok(entry.optString("videoinfo").equals("preserved"));
        LocalPlaylists.retainMetadata309(entry,"posttime"," null ");ok(entry.optString("posttime").equals("2026/12/24 09:30"));
        String second=data.folder("Other Playlist");edit.invoke(null,second,"https://www.nicovideo.jp/watch/sm123","Sample","Owner","",null,data);ok(data.videos.length()==2);
        Prefs prefs=new Prefs();f.H1=prefs;other.H1=new Prefs();
        Trigger t=new Trigger(),replacement=new Trigger(),notOwner=new Trigger();
        SeriesPlayback.registerLoop309(f,t);SeriesPlayback.registerLoop309(other,notOwner);
        java.lang.reflect.Field queues=SeriesPlayback.class.getDeclaredField("QUEUES");queues.setAccessible(true);
        Map queue=(Map)queues.get(null);java.lang.reflect.Constructor<?> ctor=Class.forName("e.e.a.SeriesPlayback$QueueState").getDeclaredConstructor(boolean.class);ctor.setAccessible(true);Object state=ctor.newInstance(false);queue.put(f,state);
        java.lang.reflect.Field touched=state.getClass().getDeclaredField("touched");touched.setAccessible(true);
        for(int i=0;i<64;i++){
            boolean goal=(i&1)==0;
            SeriesPlayback.toggleRepeat(f);ok(f.F0==goal);ok(f.a0.repeat==(goal?1:0));ok(f.p1.icon==(goal?0x7f07019d:0x7f07019c));ok(prefs.saved==goal);ok(prefs.writes==i+1);ok(t.n==i+1);ok(notOwner.n==0);ok(touched.getBoolean(state));
        }
        SeriesPlayback.registerLoop309(f,replacement);SeriesPlayback.unregisterLoop309(f,t);SeriesPlayback.toggleRepeat(f);ok(replacement.n==1&&t.n==64);
        SeriesPlayback.unregisterLoop309(f,replacement);SeriesPlayback.toggleRepeat(f);ok(replacement.n==1);
        // Existing native loop override remains available in a continuous/series queue.
        boolean before=f.F0;f.U0=true;SeriesPlayback.toggleRepeat(f);
        ok(f.F0!=before);ok(f.a0.repeat==(f.F0?1:0));ok(prefs.saved==f.F0);f.U0=false;
        int prev=f.a0.calls;boolean old=f.F0;
        f.z0=true;SeriesPlayback.toggleRepeat(f);f.z0=false;
        f.cast=true;SeriesPlayback.toggleRepeat(f);f.cast=false;
        f.a0.fail=true;SeriesPlayback.toggleRepeat(f);f.a0.fail=false;
        ok(f.F0==old&&f.a0.calls==prev);ok(prefs.saved==old);
        SeriesPlayback.registerLoop309(f,t);f.F0=true;SeriesPlayback.applyRepeat(f);ok(f.a0.repeat==1&&f.p1.icon==0x7f07019d&&t.n==65);
        System.out.println("Player menu DEX "+count+" assertions passed");
    }
}
