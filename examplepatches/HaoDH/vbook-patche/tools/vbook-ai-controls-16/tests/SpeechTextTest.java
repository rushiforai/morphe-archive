import haodh.SpeechText;
public class SpeechTextTest {
 static void eq(String want,String got){if(!want.equals(got))throw new AssertionError("expected=["+want+"] actual=["+got+"]");}
 public static void main(String[]args){
  String t="Chương 241: Đột phá!";
  eq(t+"\nNội dung.",SpeechText.join(t,"\n",t+"\n\nNội dung."));
  eq(t+"\nNội dung.",SpeechText.join(t,"\n","  CHƯƠNG 241:  Đột phá!  \r\n\r\n"+t+"\nNội dung."));
  eq(t+"\nNội dung.",SpeechText.join(t,"\n","Nội dung."));
  eq(t+"\nChương 242: Khác\nNội dung.",SpeechText.join(t,"\n","Chương 242: Khác\nNội dung."));
  eq(t+"\n"+t+" là điều hắn nghĩ.",SpeechText.join(t,"\n",t+" là điều hắn nghĩ."));
  eq(t+"\nNội dung.\n"+t,SpeechText.join(t,"\n","Nội dung.\n"+t));
  eq(t,SpeechText.join(t,"\n",t));
  eq("\nNội dung.",SpeechText.join("","\n","Nội dung."));
  System.out.println("PASS TTS leading duplicate headings only; prose and different chapters preserved");
 }
}
