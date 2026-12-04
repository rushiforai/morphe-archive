package e.e.a;

import android.preference.ListPreference;
import android.preference.Preference;
import android.preference.PreferenceActivity;
import android.util.Log;
import android.util.Pair;
import androidx.media3.common.Format;
import androidx.media3.common.TrackSelectionOverride;
import androidx.media3.common.TrackSelectionParameters;
import androidx.media3.common.Tracks;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.trackselection.ExoTrackSelection;
import java.util.List;

public final class Quality271 {
    private Quality271() {}
    private static ExoPlayer player271(Object video) throws Exception {
        Object impl=Playback214.get(video,"videoViewImpl");
        Object delegate=Playback214.get(impl,"delegate");
        return Media3VideoPlayer.access$2((Media3VideoPlayer)Playback214.get(delegate,"media3Player"));
    }
    public static boolean better271(int height,int bitrate,int bestHeight,int bestBitrate,int cap) {
        if(height<=0)return false;
        if(bestHeight<=0)return true;
        boolean within=height<=cap, bestWithin=bestHeight<=cap;
        if(within!=bestWithin)return within;
        if(height!=bestHeight)return within?height>bestHeight:height<bestHeight;
        return bitrate>bestBitrate;
    }
    private static TrackSelectionParameters.Builder parameters271(ExoPlayer player,int mode,int target) {
        TrackSelectionParameters.Builder b=player.getTrackSelectionParameters().buildUpon();
        b.clearOverridesOfType(2);
        if(mode==5) {
            b.setMinVideoSize(0,0).setMaxVideoSize(Integer.MAX_VALUE,Integer.MAX_VALUE);
            b.setViewportSizeToPhysicalDisplaySize(true);
        } else {
            int cap=target>0?target:Playback214.ceiling270(mode);
            b.setMinVideoSize(0,target>0?target:1).setMaxVideoSize(Integer.MAX_VALUE,cap);
            b.clearViewportSizeConstraints();
        }
        return b;
    }
    private static void apply271(ExoPlayer player,TrackSelectionParameters.Builder b) {
        TrackSelectionParameters next=b.build();
        if(!next.equals(player.getTrackSelectionParameters()))player.setTrackSelectionParameters(next);
    }
    public static void initial271(Object owner,Object video) {
        try {
            Object model=Playback214.get(owner,owner.getClass().getName().contains("Popup")?"z":"h1");
            int mode=Playback214.number(model,"e");
            int target=mode==5?0:Playback214.targetHeight(model,mode);
            ExoPlayer player=player271(video);
            if(player==null)throw new IllegalStateException("No Media3 player");
            apply271(player,parameters271(player,mode,target));
            Log.i("nicoid-quality271","initial mode="+mode+" height="+target);
        } catch(Exception e) {
            Log.w("nicoid-quality271","initial fallback "+e.getClass().getSimpleName());
            Playback214.initialLegacy271(owner,video);
        }
    }
    public static Pair<?,?> fixedDefinition271(Pair<?,?> pair,TrackSelectionParameters params) {
        // minVideoHeight is zero for Auto; a positive minimum marks our fixed mode.
        // Narrow video definitions only, without changing audio selection.
        if(pair==null||params.minVideoHeight<=0||!(pair.second instanceof ExoTrackSelection.Definition))return pair;
        ExoTrackSelection.Definition d=(ExoTrackSelection.Definition)pair.second;
        if(d.tracks.length<=1)return pair;
        int best=-1,h=0,rate=-1;
        for(int index:d.tracks) {
            Format f=d.group.getFormat(index);
            if(best<0||better271(f.height,f.bitrate,h,rate,params.maxVideoHeight)) {
                best=index;h=f.height;rate=f.bitrate;
            }
        }
        return best<0?pair:Pair.create(pair.first,new ExoTrackSelection.Definition(d.group,new int[]{best},d.type));
    }
    public static boolean select271(Object video,Object model) {
        try {
            int mode=Playback214.number(model,"e");
            ExoPlayer player=player271(video);
            if(player==null)return false;
            if(mode==5) {
                apply271(player,parameters271(player,mode,0));
                ModernControls.selectedVideo=null;
                Log.i("nicoid-quality271","in-place Auto");
                return true;
            }
            int target=Playback214.targetHeight(model,mode);
            int cap=target>0?target:Playback214.ceiling270(mode);
            Tracks.Group bestGroup=null;
            int best=-1,h=0,rate=-1;
            List<Tracks.Group> groups=player.getCurrentTracks().getGroups();
            for(int g=0;g<groups.size();g++) {
                Tracks.Group group=groups.get(g);
                if(group.getType()!=2)continue;
                for(int i=0;i<group.length;i++) {
                    if(!group.isTrackSupported(i))continue;
                    Format f=group.getTrackFormat(i);
                    if(better271(f.height,f.bitrate,h,rate,cap)) {
                        bestGroup=group;best=i;h=f.height;rate=f.bitrate;
                    }
                }
            }
            // A requested variant known to the watch response but missing from
            // the loaded master playlist requires the original reload fallback.
            if(bestGroup==null||(target>0&&h!=target)) {
                Log.i("nicoid-quality271","variant unavailable target="+target+" best="+h);
                return false;
            }
            TrackSelectionParameters.Builder b=parameters271(player,mode,h);
            b.setOverrideForType(new TrackSelectionOverride(bestGroup.getMediaTrackGroup(),best));
            apply271(player,b);
            ModernControls.selectedVideo=h+"p";
            Log.i("nicoid-quality271","in-place fixed height="+h);
            return true;
        } catch(Exception e) {
            Log.w("nicoid-quality271","selection fallback "+e.getClass().getSimpleName());
            return false;
        }
    }
    private static int index271(CharSequence[] values,String value) {
        for(int i=0;i<values.length;i++)if(value.contentEquals(values[i]))return i;
        return -1;
    }
    public static CharSequence[] insert271(CharSequence[] old,int at,CharSequence item) {
        CharSequence[] result=new CharSequence[old.length+1];
        System.arraycopy(old,0,result,0,at);
        result[at]=item;
        System.arraycopy(old,at,result,at+1,old.length-at);
        return result;
    }
    public static CharSequence[] remove271(CharSequence[] old,int at) {
        CharSequence[] result=new CharSequence[old.length-1];
        System.arraycopy(old,0,result,0,at);
        System.arraycopy(old,at+1,result,at,old.length-at-1);
        return result;
    }
    public static void normalEntries271(ListPreference pref,CharSequence[] dynamic) {
        CharSequence[] values=pref.getEntryValues();
        if(values==null||dynamic==null)return;
        int auto=index271(values,"5");
        if(auto>=0)values=remove271(values,auto);
        if(values.length!=dynamic.length||index271(values,"5")>=0) {
            Log.w("nicoid-quality271","normal entries mismatch");
            return;
        }
        pref.setEntries(insert271(dynamic,0,UiStrings.translate("自動")));
        pref.setEntryValues(insert271(values,0,"5"));
        pref.setSummary("%s");
    }
    public static void installAuto271(PreferenceActivity a) {
        Preference p=a.findPreference("quality_mode");
        if(p instanceof ListPreference) {
            ListPreference q=(ListPreference)p;
            CharSequence[] e=q.getEntries(),v=q.getEntryValues();
            if(e!=null&&v!=null) {
                int auto=index271(v,"5");
                if(auto>=0&&e.length==v.length)e=remove271(e,auto);
                normalEntries271(q,e);
            }
        }
        p=a.findPreference("mobile_quality_mode");
        if(!(p instanceof ListPreference))return;
        ListPreference q=(ListPreference)p;
        CharSequence[] e=q.getEntries(),v=q.getEntryValues();
        if(e==null||v==null||e.length!=v.length)return;
        int auto=index271(v,"4");
        if(auto>=0){e=remove271(e,auto);v=remove271(v,auto);}
        int inherit=index271(v,"-1");
        if(inherit<0||index271(v,"4")>=0)return;
        q.setEntries(insert271(e,inherit+1,UiStrings.translate("自動")));
        q.setEntryValues(insert271(v,inherit+1,"4"));
    }
}
