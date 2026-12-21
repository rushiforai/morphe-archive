import haodh.ReaderAnchor;
public class AnchorTest {
 static int n; static void check(boolean b) {n++;if(!b)throw new AssertionError("check "+n);}
 public static void main(String[]args){
  String a="First unchanged sentence is here.\nSecond original sentence stays here.\nLast stable sentence finishes here.";
  String b="New introduction. First unchanged sentence is here. Second original\n sentence stays here. Last stable sentence finishes here.";
  int p=a.indexOf("original"); int mapped=ReaderAnchor.align(a,b,p,0);check(mapped==b.indexOf("original"));
  String c="This is a stable opening sentence. Original middle wording. This is a stable closing sentence.";
  String d="Preface. This is a stable opening sentence. Entirely rewritten with much more expansive new wording. This is a stable closing sentence.";
  p=c.indexOf("middle");mapped=ReaderAnchor.align(c,d,p,0);check(mapped>d.indexOf("opening"));check(mapped<d.indexOf("This is a stable closing"));
  check(ReaderAnchor.align("abcdefghij","completely changed",5,7)==7);
  check(ReaderAnchor.align(a,a,15,0)==15);
  String repeats="Repeated sentence remains here. Repeated sentence remains here.";check(ReaderAnchor.align(repeats,"Nothing survives the full paraphrase.",10,8)==8);
  check(ReaderAnchor.align("Original ending.","Longer rewritten ending.",16,3)==24);
  check(ReaderAnchor.align("Original beginning.","Rewritten beginning.",0,7)==0);
  Object r=new Object();haodh.ReaderCold.arm(r,2,null,0.5);check(haodh.ReaderCold.position(r,1,100)==-1);check(haodh.ReaderCold.position(r,2,100)==50);check(haodh.ReaderCold.position(r,2,100)==-1);check(haodh.ReaderCold.shown(r));
  System.out.println(n+" anchor/cold checks passed");
 }
}