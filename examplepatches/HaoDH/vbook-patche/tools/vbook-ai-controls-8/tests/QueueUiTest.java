import haodh.*;
public final class QueueUiTest {
 public static final class State implements x2c { Object value=0; public Object getValue(){return value;}public void setValue(Object v){value=v;} }
 static int n;static void check(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 public static void main(String[] args){State s=new State();
  check(QueueUi.checked(1)==Boolean.FALSE);check(QueueUi.checked(3)==Boolean.TRUE);check(QueueUi.checked(5)==Boolean.FALSE);check(QueueUi.checked(6)==Boolean.TRUE);
  QueueUi.perform(s,0);check(((Integer)s.value)>0);check(!NativeAiQueue.enabled);
  QueueUi.perform(s,5);check(NativeAiQueue.count==5&&!NativeAiQueue.enabled&&NativeAiQueue.wifi);
  QueueUi.perform(s,6);check(!NativeAiQueue.wifi&&NativeAiQueue.count==5&&!NativeAiQueue.enabled);
  QueueUi.perform(s,1);check(NativeAiQueue.enabled&&NativeAiQueue.count==5&&!NativeAiQueue.wifi);
  QueueUi.perform(s,7);check(NativeAiQueue.paused);check(QueueUi.title(7).equals("Tiếp tục"));
  QueueUi.perform(s,7);check(!NativeAiQueue.paused);check(QueueUi.title(7).equals("Tạm dừng"));
  QueueUi.perform(s,8);check(NativeAiQueue.cancelled==1&&NativeAiQueue.enabled);
  QueueUi.perform(s,-1);check(((Integer)s.value)==0);check(NativeAiQueue.enabled);
  QueueUi.perform(s,0);int before=(Integer)s.value;QueueUi.perform(s,9);check((Integer)s.value>before&&NativeAiQueue.count==5);
  QueueUi.perform(s,1);check(!NativeAiQueue.enabled&&NativeAiQueue.count==5&&!NativeAiQueue.wifi);
  check(QueueUi.checked(8)==null);check(QueueUi.subtitle(0)==null);check(QueueUi.subtitle(9).startsWith("Đã tắt"));
  System.out.println(n+" queue UI action checks passed");
 }
}