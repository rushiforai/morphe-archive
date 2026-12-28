package e.e.a;
import java.util.*;
/** Black-box QA; runnable against the production session class, no duplicate model or Android mocks. */
class IndependentSession265 {
 static int n; static void ck(boolean ok,String m){n++;if(!ok)throw new AssertionError(m);}
 static List<String> rows(String...x){return Arrays.asList(x);}
 public static void main(String[] args){
  SessionOrder265 s=new SessionOrder265();List<String> src=rows("A","B","C","C","D");s.start(src,src,1,true);long gen=s.generation(),b=s.current(),c1=s.item(2).occurrence,c2=s.item(3).occurrence,d=s.item(4).occurrence;
  ck(c1!=c2,"duplicates lack separate occurrence");ck(s.move(d,c1),"move");ck(src.equals(rows("A","B","C","C","D")),"source mutated");
  SessionOrder265.Item x=s.claim(gen,s.playEpoch(),b,true,false);ck(x.occurrence==d,"next not moved D");ck(s.claim(gen,s.playEpoch(),b,true,false)==null,"double pending");ck(s.accept(gen,x),"accept");ck(s.claim(gen,s.playEpoch(),b,true,false)==null,"stale completion");
  ck(s.remove(c1),"remove duplicate");ck(s.find(c2)>=0,"unintended duplicate deletion");ck(!s.appendSource(gen,4,rows("C","E"),rows("C","E")),"overlap resurrects");ck(s.appendSource(gen,5,rows("E"),rows("E")),"legitimate page refused");
  x=s.claim(gen,s.playEpoch(),d,true,false);ck(x.occurrence==c2,"duplicate skip");s.reject(gen,x);
  SessionOrder265.Item retry=s.claim(gen,s.playEpoch(),d,true,false);ck(retry!=null,"retry unavailable");
  s.reject(gen,x);ck(s.pending()==retry,"old failure cancelled retry");boolean expiredAck=s.accept(gen,x);ck(!expiredAck,"stale accept");System.out.println("old asynchronous success from rejected transaction accepted on retry: "+expiredAck);
  if(!expiredAck)ck(s.accept(gen,retry),"current claim");
  // Guarding only by occurrence cannot tell two successive completions in repeat-one apart.
  List<String> one=rows("A");s.start(one,one,0,false);gen=s.generation();long a=s.current();
  long oldEpoch=s.playEpoch();x=s.claim(gen,oldEpoch,a,true,true);ck(s.accept(gen,x),"valid loop");ck(s.claim(gen,oldEpoch,a,true,true)==null,"late duplicate");ck(s.claim(gen,s.playEpoch(),a,true,true)!=null,"legitimate next loop unavailable");
  // Failed source resolution must not drop valid cached/manual entries as a side effect.
  s.start(src,src,1,false);s.add("M","M",true);long old=s.generation();List<String> bad=rows("A",null,"C");
  try{s.start(bad,bad,1,false);}catch(IllegalArgumentException ignored){}
  ck(s.generation()==old && s.size()==6 && "M".equals(s.item(2).video),"invalid source overwrote session");
  System.out.println("core valid scenario assertions passed="+n);
 }
}
