package app.nity.companion;
import java.util.Locale;
final class InAppPolicy {
 static boolean needsAttention(String page){
  String p=page.toLowerCase(Locale.ROOT);
  for(String marker:new String[]{"log in to shopee","login to claim","enter otp","captcha","verify your identity","verification","slide to verify","slide to complete the puzzle"})if(p.contains(marker))return true;
  return false;
 }
}
