package e.e.a;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;
import java.util.regex.Pattern;
import org.json.*;

/** Offline, non-mutating preview. The existing strict parser remains the final authority. */
final class PlaylistRepair268 {
    static final String KEY="nicoid_local_playlists_v1";
    static final String BACK="nicoid_playlist_repair_original_268", AFTER="nicoid_playlist_repair_after_268";
    private static final Pattern VIDEO=Pattern.compile("(?:sm|nm|so|ss)?[0-9]+");
    private static final Pattern HINT=Pattern.compile("(?i)(?:https?://|/watch/|/shorts/|(?:sm|so|nm|ss)[0-9]+)");
    private static final Set<String> KNOWN=new HashSet<>(Arrays.asList("id","videoId","url","folder","title","owner","thumbnail","length","videoinfo","posttime","postedAt","date"));
    static final class Plan {
        final String before, after;
        final int restored, cleared;
        Plan(String a,String b,int r,int c){before=a;after=b;restored=r;cleared=c;}
    }
    private static String scalar(JSONObject row,String key)throws JSONException{
        Object value=row.opt(key);
        if(value==null||value==JSONObject.NULL)return "";
        if(!(value instanceof String))throw new JSONException("Unsupported playlist identity type");
        return (String)value;
    }
    private static boolean video(String s){return VIDEO.matcher(s).matches();}
    private static String official(String s) {
        if(video(s))return s;
        try {
            URI u=new URI(s);
            if(!("https".equalsIgnoreCase(u.getScheme())||"http".equalsIgnoreCase(u.getScheme()))||u.getUserInfo()!=null||u.getPort()!=-1)return "";
            String h=u.getHost(),p=u.getRawPath(); if(h==null||p==null)return "";
            if(h.equalsIgnoreCase("nico.ms"))p=p.startsWith("/")?p.substring(1):"";
            else if(h.equalsIgnoreCase("www.nicovideo.jp")||h.equalsIgnoreCase("nicovideo.jp")||h.equalsIgnoreCase("sp.nicovideo.jp")) {
                if(p.startsWith("/watch/"))p=p.substring(7);else if(p.startsWith("/shorts/"))p=p.substring(8);else return "";
            }else return "";
            return video(p)?p:"";
        }catch(Exception bad){return "";}
    }
    static Plan inspect(String raw)throws Exception {
        // Refuse to touch valid stores, including complete playlists hidden by NG/search.
        try{new LocalPlaylistData(raw);return new Plan(raw,raw,0,0);}catch(Exception expected){}
        JSONObject obj=new JSONObject(raw);JSONArray rows=obj.getJSONArray("videos"), keep=new JSONArray();
        obj.put("videos",keep);
        LocalPlaylistData structure=new LocalPlaylistData(obj.toString()); // Invalid/unknown folder or group definitions are not disposable.
        HashSet<String> keys=new HashSet<>();int recovered=0,removed=0;
        for(int i=0;i<rows.length();i++){
            JSONObject r=rows.getJSONObject(i);
            String row=scalar(r,"id"),id=scalar(r,"videoId"),url=scalar(r,"url");
            if(!row.isEmpty()&&!keys.add(row))throw new JSONException("Ambiguous record identity");
            String folder=scalar(r,"folder");
            if(!structure.hasFolder(folder))throw new JSONException("Unknown playlist membership");
            if(!id.isEmpty()&&!video(id))throw new JSONException("Unknown video identifier");
            if(id.isEmpty()&&url.isEmpty()){
                // Unknown/alternate fields might carry an identity; never throw those entries away.
                for(Iterator<String> it=r.keys();it.hasNext();)if(!KNOWN.contains(it.next()))throw new JSONException("Unknown legacy fields");
                if(video(row))throw new JSONException("Ambiguous legacy identity");
                for(String key:new String[]{"title","owner","thumbnail","length","videoinfo","posttime"}){
                    String text=scalar(r,key); // structured metadata could contain a legacy video identity
                    if(key.equals("thumbnail")&&!text.trim().isEmpty())throw new JSONException("Artwork may identify the video");
                    if((key.equals("videoinfo")||key.equals("title")) &&
                        (video(text.trim())||HINT.matcher(text).find()||text.trim().startsWith("{")||text.trim().startsWith("[")))
                        throw new JSONException("Metadata may identify the video");
                }
                removed++;
                continue;
            }
            boolean changed=false;
            if(id.isEmpty()){
                id=official(url);if(id.isEmpty())throw new JSONException("Unrecognised URL");
                r.put("videoId",id);changed=true;
            }
            if(url.isEmpty()||!id.equals(HistoryRules.id(url))){
                if(!url.isEmpty()&&!id.equals(official(url)))throw new JSONException("Conflicting URL and video ID");
                r.put("url","https://www.nicovideo.jp/watch/"+id);changed=true;
            }
            if(row.isEmpty()){
                // A new internal row key, never a new video ID. Order/folder/metadata are untouched.
                do{row=UUID.randomUUID().toString();}while(!keys.add(row));
                r.put("id",row);changed=true;
            }
            if(changed){
                if(!id.equals(official(r.getString("url"))))throw new JSONException("Unverified URL in repaired row");
                if(video(r.getString("url")))r.put("url","https://www.nicovideo.jp/watch/"+id);
                recovered++;
            }
            keep.put(r);
        }
        if(recovered==0&&removed==0)throw new JSONException("No safe repair");
        String result=obj.toString();
        new LocalPlaylistData(result); // all identities, types, duplicates and memberships
        return new Plan(raw,result,recovered,removed);
    }
    /** A valid unfiled membership is explicit legacy data, not corruption. Only a confirmed
     * snapshot may be moved to a normal playlist or cleared; preserve unrelated rows. */
    static Plan unfiled(String raw,String recoveredName,boolean clear)throws Exception {
        LocalPlaylistData data=new LocalPlaylistData(raw);Set<String> ids=new LinkedHashSet<>();
        for(int i=0;i<data.videos.length();i++){JSONObject row=data.videos.getJSONObject(i);if(row.optString("folder").isEmpty())ids.add(row.getString("id"));}
        if(ids.isEmpty())return new Plan(raw,raw,0,0);
        if(clear)data.delete(ids);else{
            String target=data.folder(recoveredName);
            for(int i=0;i<data.videos.length();i++){JSONObject row=data.videos.getJSONObject(i);if(ids.contains(row.getString("id")))row.put("folder",target);}
        }
        String result=data.toString();new LocalPlaylistData(result);
        return new Plan(raw,result,clear?0:ids.size(),clear?ids.size():0);
    }
    static Plan reset(String raw)throws Exception {
        if(raw==null)throw new JSONException("Missing store");
        String empty=new JSONObject().put("groups",new JSONArray()).put("folders",new JSONArray()).put("videos",new JSONArray()).toString();
        new LocalPlaylistData(empty);
        return new Plan(raw,empty,0,0);
    }
    static String digest(String s)throws Exception{
        byte[] bytes=MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8));
        char[] hex="0123456789abcdef".toCharArray(),result=new char[64];int k=0;
        for(byte b:bytes){result[k++]=hex[(b&255)>>>4];result[k++]=hex[b&15];}return new String(result);
    }
    interface Store {
        String get(String k);
        boolean set(String live,String back,String after);
    }
    static boolean canUndo(Store s){try{String live=s.get(KEY),back=s.get(BACK),hash=s.get(AFTER);return live!=null&&back!=null&&hash!=null&&digest(live).equals(hash);}catch(Exception failure){return false;}}
    // Caller uses the playlist serial writer, with the same lock as ordinary edits.
    static boolean write(Store s,Plan plan,boolean undo)throws Exception{
        String live=s.get(KEY),oldBack=s.get(BACK),oldHash=s.get(AFTER);
        if(live==null)return false;
        String target,backup,stamp;
        if(undo){
            if(oldBack==null||oldHash==null||!digest(live).equals(oldHash))return false;
            target=oldBack;backup=null;stamp=null;
        }else{
            if(plan==null||plan.before.equals(plan.after)||!plan.before.equals(live))return false;
            new LocalPlaylistData(plan.after);
            target=plan.after;backup=live;stamp=digest(target);
        }
        try{
            if(s.set(target,backup,stamp))return true;
        }catch(RuntimeException failure){
            s.set(live,oldBack,oldHash);throw failure;
        }
        s.set(live,oldBack,oldHash);return false;
    }
    private PlaylistRepair268(){}
}
