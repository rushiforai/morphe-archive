package e.e.a;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;
import android.os.Handler;
import android.os.Looper;
import java.util.*;
import org.json.*;

/** Local, presentation-only enforcement. Never fetches, never filters by the rendered default color. */
@SuppressWarnings({"rawtypes","unchecked"})
public final class CommentNg255 {
    private static final String KEY="saveNGList";
    private static final String[] COLORS="white red pink orange yellow green cyan blue purple black white2 red2 pink2 orange2 yellow2 green2 cyan2 blue2 purple2 black2".split(" ");
    private static final String[] POS={"naka","shita","ue"}, SIZE={"medium","small","big"}, FONT={"defont","mincho","gothic"};
    static final class Rules {
        final ArrayList<String> cmd=new ArrayList<>(), word=new ArrayList<>(), id=new ArrayList<>();
        boolean all;
        Rules(String saved) {
            JSONArray items=NgCommentData.items(saved);
            for(int i=0;i<items.length();i++){
                JSONObject item=items.optJSONObject(i); if(item==null)continue;
                String raw=item.optString("source",""),type=item.optString("type","");
                if(raw.isEmpty())continue;
                h0 rule=new h0(new String[]{type,raw,"0"}); // same HTML decoding / rule types as stock
                if(rule.b==null||rule.b.isEmpty())continue;
                if(rule.a==1){ if(rule.b.trim().isEmpty())continue; cmd.add(rule.b); all|="all".equalsIgnoreCase(rule.b); }
                else if(rule.a==0) word.add(rule.b);
                else if(rule.a==2) id.add(rule.b);
            }
        }
        static boolean matches(String field,ArrayList<String> rules){
            if(field==null)return false;
            for(int i=0;i<rules.size();i++)if(field.indexOf(rules.get(i))>=0)return true;
            return false;
        }
        boolean blocked(q row){return (all&&!row.q)||matches(row.b,cmd)||matches(row.a,word)||matches(row.c,id);}
        ArrayList visible(ArrayList raw){
            if(raw==null||cmd.isEmpty()&&word.isEmpty()&&id.isEmpty())return raw;
            ArrayList out=null;
            for(int i=0;i<raw.size();i++){
                Object item=raw.get(i);
                if(item instanceof q && blocked((q)item)){
                    if(out==null){out=new ArrayList(raw.size()-1);out.addAll(raw.subList(0,i));}
                } else if(out!=null)out.add(item);
            }
            return out==null?raw:out;
        }
    }
    static final class Batch {
        final ArrayList raw,visible;
        final Object ticket;
        Batch(ArrayList r,ArrayList v,Object t){raw=r;visible=v;ticket=t;}
    }
    private static final WeakHashMap<Object,Batch> batches=new WeakHashMap<>();
    private static final WeakHashMap<SharedPreferences,Rules> rules=new WeakHashMap<>();
    private static final SharedPreferences.OnSharedPreferenceChangeListener listener=new SharedPreferences.OnSharedPreferenceChangeListener(){
        public void onSharedPreferenceChanged(SharedPreferences p,String key){
            if(key!=null&&!KEY.equals(key))return;
            synchronized(CommentNg255.class){rules.remove(p);}
            // Posted once per edit, not per frame or packet; coalesce rapid edits.
            Handler h=main(); h.removeCallbacks(refresh);h.post(refresh);
        }
    };
    private static Handler handler;
    static synchronized Handler main(){if(handler==null)handler=new Handler(Looper.getMainLooper());return handler;}
    private static synchronized Rules current(SharedPreferences p){
        Rules r=rules.get(p);if(r==null){
            p.registerOnSharedPreferenceChangeListener(listener);
            r=new Rules(p.getString(KEY,"{}"));rules.put(p,r);
        }return r;
    }
    static final Runnable refresh=new Runnable(){
        public void run(){
            ArrayList<Object> owners; synchronized(CommentNg255.class){owners=new ArrayList<>(batches.keySet());}
            for(Object owner:owners){
                Batch b; synchronized(CommentNg255.class){b=batches.get(owner);}
                if(owner==null||b==null||!Dev121.valid(b.ticket))continue;
                Batch updated=refilter(owner,b);
                if(updated!=null)CommentUi.publish(owner,updated.visible,updated.ticket);
            }
            NicoliveService service=NicoliveService.active;
            if(service==null||service.ng==null)return;
            service.ng.reload();
            boolean removed=false;
            for(Iterator<NicoliveData.Chat> i=service.history.iterator();i.hasNext();)if(service.ng.blocked(i.next())){i.remove();removed=true;}
            prune(service.frame,service.ng);
            if(service.popup!=service.frame)prune(service.popup,service.ng);
            if(removed){
                service.historyDirty=true; service.notifyObservers();
            }
        }
    };
    private static void prune(NicolivePlayerFrame frame,NicoliveNg ng){
        if(frame==null||frame.comments==null)return;
        boolean changed=false;
        for(Iterator<NicoliveCommentsView.Item> i=frame.comments.items.iterator();i.hasNext();)
            if(ng.blocked(i.next().chat)){i.remove();changed=true;}
        if(changed)frame.comments.invalidate();
    }
    private static SharedPreferences prefs(Object owner){
        if(!(owner instanceof d0))return null;
        d0 m=(d0)owner;
        SharedPreferences p=m.c==null?null:m.c.h;
        return p==null&&m.K!=null?PreferenceManager.getDefaultSharedPreferences(m.K):p;
    }
    private static synchronized Batch refilter(Object owner,Batch expected){
        // A loader that replaced expected has already applied the new rules. Do not
        // send an old raw batch through continuity or overwrite a newer result.
        if(batches.get(owner)!=expected)return null;
        SharedPreferences p=prefs(owner);
        if(p==null)return null;
        ArrayList visible=current(p).visible(expected.raw);
        if(visible==expected.visible)return null;
        Batch next=new Batch(expected.raw,visible,expected.ticket);
        batches.put(owner,next);
        return next;
    }
    public static synchronized ArrayList filter(Object owner, ArrayList raw,Object ticket){
        SharedPreferences p=prefs(owner);
        if(p==null)return raw;
        ArrayList visible=current(p).visible(raw);
        batches.put(owner,new Batch(raw,visible,ticket));
        return visible;
    }
    public static synchronized boolean applicable(Object owner,ArrayList shown){ Batch b=batches.get(owner);return b==null||shown==b.visible; }
    public static String named(int i){return i>=0&&i<COLORS.length?COLORS[i]:null;}
    public static String rgb(int i){return "#"+Integer.toHexString(0x1000000|(i&0xffffff)).substring(1);}
    static String en(String[] tokens,int v){return v>=0&&v<tokens.length?tokens[v]:null;}
    static String join(String a,String b){return b==null?a:a.length()==0?b:a+" "+b;}
    public static String commands(NicoliveData.Chat c){
        String s="";
        if((c.ngFlags255&1)!=0)s=join(s,en(POS,c.position));
        if((c.ngFlags255&2)!=0)s=join(s,en(SIZE,c.size));
        s=join(s,c.ngColor255);
        if((c.ngFlags255&4)!=0)s=join(s,en(FONT,c.ngFont255));
        if(c.translucent)s=join(s,"translucent");
        return s;
    }
    public static void reload(NicoliveNg ng){ng.ngRules255=current(ng.prefs);}
    public static boolean live(NicoliveNg ng,NicoliveData.Chat c){
        Rules r=ng.ngRules255;
        if(r==null||r.cmd.isEmpty())return false;
        // Stock q.q is true when no parsed size/position/color is present; not an operator flag.
        if(r.all&&(c.ngColor255!=null||((c.ngFlags255&1)!=0&&en(POS,c.position)!=null)
               ||((c.ngFlags255&2)!=0&&en(SIZE,c.size)!=null)))return true;
        if(c.ngMail255==null)c.ngMail255=commands(c);
        if(Rules.matches(c.ngMail255,r.cmd))return true;
        // RGB is a numeric wire field; it has no original letter case.
        if(c.ngColor255!=null&&c.ngColor255.startsWith("#")){
            for(int i=0;i<r.cmd.size();i++){
                String s=r.cmd.get(i);
                if(s.startsWith("#")&&c.ngColor255.startsWith(s.toLowerCase(Locale.ROOT)))return true;
            }
        }
        return false;
    }
    /** Only after the existing in-player server mutation confirmed success. Preserve response metadata. */
    public static synchronized void mutation(SharedPreferences p,h0 item,boolean add){
        if(p==null||item==null||item.a<0||item.a>2||item.b==null)return;
        try{
            String s=p.getString(KEY,null);
            JSONObject root=s==null||s.isEmpty()?new JSONObject():new JSONObject(s);
            JSONObject data=root.optJSONObject("data");if(data==null){data=new JSONObject();root.put("data",data);}
            JSONArray items=data.optJSONArray("items");if(items==null)items=new JSONArray();
            String type=item.a==0?"word":item.a==1?"command":"id";boolean exists=false;
            JSONArray out=new JSONArray();
            for(int i=0;i<items.length();i++){
                Object old=items.opt(i); JSONObject obj=old instanceof JSONObject?(JSONObject)old:null;
                if(obj!=null&&type.equalsIgnoreCase(obj.optString("type"))){
                    h0 decoded=new h0(new String[]{type,obj.optString("source"),"0"});
                    if(item.b.equals(decoded.b)){exists=true;if(!add)continue;}
                }
                out.put(old);
            }
            if(add==exists)return;
            if(add)out.put(new JSONObject().put("type",type).put("source",escape(item.b)));
            data.put("items",out);
            p.edit().putString(KEY,root.toString()).apply();
        }catch(JSONException e){ /* Do not overwrite malformed stored data. */ }
    }
    private static String escape(String s){return s.replace("&","&amp;");}
}
