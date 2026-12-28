package e.e.a;
import java.util.*;
class SessionOrder265Test {
 static int checks;
 static void ok(boolean b){checks++;if(!b)throw new AssertionError("queue "+checks);}
 static List<String> l(String... a){return Arrays.asList(a);}
 public static void main(String[] args){
   for(boolean shuffle:new boolean[]{false,true}){
     SessionOrder265 s=new SessionOrder265();List<String> src=l("a","b","c","d");
     s.start(src,src,1,shuffle);long g=s.generation(), b=s.current();long c=s.item(2).occurrence, d=s.item(3).occurrence;
     ok(s.move(c,d));ok(src.equals(l("a","b","c","d")));ok(s.item(2).occurrence==d);
     SessionOrder265.Item next=s.claim(g,s.playEpoch(),b,true,false); ok(next.occurrence==d);ok(s.claim(g,s.playEpoch(),b,true,false)==null);ok(s.accept(g,next));ok(!s.accept(g,next));
     next=s.claim(g,s.playEpoch(),d,true,false);ok(next.occurrence==c);ok(s.accept(g,next));ok(s.claim(g,s.playEpoch(),c,true,false)==null);
     SessionOrder265.Item m=s.add("DUP","c",false), m2=s.add("DUP2","c",false), m0=s.add("FIRST","x",true);
     ok(m.occurrence!=m2.occurrence);ok(s.remove(m.occurrence));ok(s.item(4)==m0&&s.item(5)==m2);
     next=s.select(g,m2.occurrence);ok(next.occurrence==m2.occurrence);s.reject(g,next);ok(s.current()==c);ok(s.remove(c));ok(s.current()==c);
     next=s.claim(g,s.playEpoch(),c,true,false);ok(next.occurrence==m0.occurrence);ok(s.accept(g,next));
     ok(s.appendSource(g,4,l("e","d"),l("e","d")));ok(!s.appendSource(g,4,l("e"),l("e")));ok(s.find(c)<0);
     next=s.claim(g,s.playEpoch(),s.current(),false,false);ok(next.occurrence==d);s.start(l("new"),l("new"),0,false);
     ok(!s.accept(g,next));ok(s.claim(g,s.playEpoch(),s.current(),true,true)==null);ok(s.currentVideo().equals("new"));
   }
   SessionOrder265 s=new SessionOrder265();s.start(l("only"),l("only"),0,false);long g=s.generation(),k=s.current();
   ok(s.claim(g,s.playEpoch(),k,true,false)==null);SessionOrder265.Item repeat=s.claim(g,s.playEpoch(),k,true,true);ok(repeat.occurrence==k);ok(!s.remove(k));s.reject(g,repeat);ok(s.remove(k));ok(s.size()==0);ok(s.claim(g,s.playEpoch(),k,true,true)==null);s.add("z","z",false);ok(s.claim(g,s.playEpoch(),k,true,false).video.equals("z"));
   System.out.println("SessionOrder265: "+checks+" assertions passed");
 }
}
