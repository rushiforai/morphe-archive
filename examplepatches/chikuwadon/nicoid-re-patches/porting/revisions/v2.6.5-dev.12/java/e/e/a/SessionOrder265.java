package e.e.a;

import java.util.ArrayList;
import java.util.List;

/** The order shown to the user is the same order claimed by the player. No Views or owners retained. */
final class SessionOrder265 {
    static final class Item {
        final long occurrence;
        final Object row; // immutable reference; never mutate the source row or list
        final String video;
        final boolean manual;
        Item(long key, Object object, String id, boolean inserted) {
            occurrence=key; row=object; video=id; manual=inserted;
        }
    }
    private final ArrayList<Item> order=new ArrayList<Item>();
    private long serial, revision, generation, playEpoch, orderVersion;
    long playEpoch(){return playEpoch;}
    private Item current, pending;
    private int gap, sourceRead, currentIndex=-1;
    long orderVersion(){return orderVersion;}
    private boolean randomOrder;
    long generation(){ return generation; }
    long revision(){ return revision; }
    long current(){ return current==null ? 0 : current.occurrence; }
    String currentVideo(){ return current==null ? null : current.video; }
    int size(){ return order.size(); }
    int sourceRead(){ return sourceRead; }
    Item item(int i){ return order.get(i); }
    boolean randomOrder(){ return randomOrder; }
    int find(long key){ for(int i=0;i<order.size();i++) if(order.get(i).occurrence==key)return i; return -1; }
    int currentPosition(){ return currentIndex; }
    int cursorBoundary(){ int pos=currentPosition();return pos<0?gap:pos; }
    private Item fresh(Object row,String id,boolean manual){ return new Item(++serial,row,id,manual); }

    // source order and shuffle order have already been chosen by the source. Reading the queue never shuffles.
    void start(List<?> rows, List<String> ids, int at, boolean shuffled) {
        if(rows.size()!=ids.size() || at<0 || at>=rows.size() || ids.get(at)==null || ids.get(at).isEmpty()) throw new IllegalArgumentException("queue source");
        ArrayList<Item> retained=new ArrayList<Item>();
        int start=currentPosition(); if(start<0)start=gap-1;
        for(int i=Math.max(0,start+1);i<order.size();i++) if(order.get(i).manual)retained.add(order.get(i));
        order.clear(); current=pending=null; currentIndex=-1;orderVersion++;gap=0; sourceRead=rows.size(); randomOrder=shuffled; generation++; playEpoch++; revision++;
        for(int i=0;i<rows.size();i++) {
            String id=ids.get(i);
            if(id==null || id.length()==0)continue;
            Item item=fresh(rows.get(i),id,false); order.add(item);
            if(i==at){current=item;currentIndex=order.size()-1;gap=order.size();order.addAll(retained);}
        }
    }
    // Exact consumed source watermark. Overlapping pages/sort refreshes are never used to replace order.
    boolean appendSource(long gen,int offset,List<?> rows,List<String> ids){
        if(gen!=generation||offset!=sourceRead || rows.size()!=ids.size())return false;
        for(int i=0;i<rows.size();i++){String id=ids.get(i);if(id!=null&&!id.isEmpty())order.add(fresh(rows.get(i),id,false));}
        sourceRead+=rows.size(); if(!rows.isEmpty()){revision++;orderVersion++;}return true;
    }
    Item add(Object row,String id,boolean next){
        if(id==null||id.length()==0)return null;
        int anchor=currentPosition(); int insertion=anchor<0?gap:anchor+1;
        // "later" manual additions follow the pending manual prefix, before native continuation.
        if(!next)while(insertion<order.size() && order.get(insertion).manual)insertion++;
        Item item=fresh(row,id,true);order.add(insertion,item);revision++;orderVersion++;return item;
    }
    boolean move(long key,long to){
        int a=find(key),b=find(to);if(a<0||b<0||a==b)return false;
        // A removed currently-playing item maintains a gap where playback must resume.
        if(currentPosition()<0 && a<gap)gap--;
        Item moved=order.remove(a); order.add(b,moved);
        if(a==currentIndex)currentIndex=b;else if(a<currentIndex&&b>=currentIndex)currentIndex--;else if(a>currentIndex&&b<=currentIndex)currentIndex++;orderVersion++;
        if(currentPosition()<0&&b<gap)gap++;
        revision++;return true;
    }
    boolean remove(long key){
        int i=find(key);if(i<0 || (pending!=null && pending.occurrence==key))return false;
        if(order.get(i)==current)gap=i;else if(currentPosition()<0&&i<gap)gap--;
        if(i==currentIndex)currentIndex=-1;else if(i<currentIndex)currentIndex--;order.remove(i);revision++;orderVersion++;return true;
    }
    // A claim is NOT the playing state. Only accepted launch/owner attach commits it.
    Item select(long gen,long key){ if(gen!=generation || pending!=null)return null; int i=find(key); if(i<0)return null; return reserve(order.get(i)); }
    private Item reserve(Item i){ return pending=new Item(i.occurrence,i.row,i.video,i.manual); }
    Item claim(long gen,long expectedPlay,long from,boolean forward,boolean wrap){
        if(expectedPlay!=playEpoch)return null;
        if(gen!=generation || from!=current() || pending!=null || order.isEmpty())return null;
        int i=currentPosition(); int dest=i<0?(forward?gap:gap-1):(forward?i+1:i-1);
        if(dest<0||dest>=order.size()){if(!wrap)return null;dest=forward?0:order.size()-1;}
        return reserve(order.get(dest));
    }
    Item pending(){return pending;}
    boolean accept(long gen,Item claim){ if(gen!=generation||claim==null||claim!=pending)return false;int i=find(claim.occurrence);if(i<0)return false;current=order.get(i);currentIndex=i;pending=null;gap=i+1;playEpoch++;revision++;return true;}
    void reject(long gen,Item claim){if(gen==generation&&claim==pending)pending=null;}
}
