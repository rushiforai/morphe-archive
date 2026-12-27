package e.e.a;
import java.util.*;
public class ModelQA{
 static int n;
 static void ok(boolean p,String why){n++;if(!p)throw new AssertionError(n+": "+why);}
 static SavedTabs227$Tab made(String video,int page,int i){
   SavedTabs227$Tab v=VideoTabPersistence248.create(video,"Video "+i,page);
   ok(v!=null&&VideoTabPersistence248.valid(v),"valid");
   v.position=1000+i;
   v.top=-i;return v;
 }
 static void measure(int count){
  SavedTabs227 s=new SavedTabs227("");SavedTabs227$Tab[] tabs=new SavedTabs227$Tab[count];
  for(int i=0;i<count;i++){
   // three *different* logical tab identities for each video ID; do not confuse slot with page
   SavedTabs227$Tab t=made("sm"+(100+i/3),i%3,i);
   s.add(t);tabs[i]=t;ok(s.find(t.id)==t,"found exact model");
  }
  s.selected=tabs[0].id;
  String buf=s.save();SavedTabs227 r=new SavedTabs227(buf);
  ok(r.tabs.size()==count&&r.selected.equals(tabs[0].id),"round trip count + selection");
  for(int i=0;i<count;i++){
   SavedTabs227$Tab t=tabs[i], restored=r.find(t.id);
   ok(restored!=null&&restored!=t&&restored.item.equals(t.item),"original id and video retained");
   ok(VideoTabPersistence248.valid(restored)&&restored.videoHistory248.current().page==i%3,"page type retained");
   ok(restored.videoHistory248.positionAt(restored.videoHistory248.cursor())==1000+i&&restored.top==-i,"play position and scroll retained");
  }
  if(count==64){
    String snapshot=s.save();
    SavedTabs227$Tab t=made("sm8000",0,72);try {s.add(t);throw new AssertionError("capacity not enforced");}catch(IllegalStateException e){ok("Tab limit".equals(e.getMessage()),"capacity exception");}
    ok(s.find(t.id)==null&&s.tabs.size()==64&&s.save().equals(snapshot),"65th rejected without replacing earlier tabs, selection or position");
  }
  if(count>1){
   String removed=tabs[count/2].id;r.remove(removed);
   ok(r.tabs.size()==count-1&&r.find(removed)==null,"removed only selected target");
   ok(r.find(tabs[0].id)!=null&&r.selected.equals(tabs[0].id),"discarding other tab keeps selected");
  }
 }
 public static void main(String[] args){
  for(int count:new int[]{1,11,12,13,31,63,64})measure(count);
  System.out.println("PASS: "+n+" actual logical model checks; 1/11/12/13/31/63/64, 65th unchanged, JSON round-trip, ID/page/position/negative scroll, delete. No View/Surface or network.");
 }
}
