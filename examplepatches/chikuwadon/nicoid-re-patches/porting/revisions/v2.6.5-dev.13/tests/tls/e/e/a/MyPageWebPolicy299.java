package e.e.a;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
// Host adapter, exact strict + host logic transcribed from effective dev12 Smali.
// The real APK's MyPageWebPolicy299 methods must remain unchanged in applied-APK QA.
final class MyPageWebPolicy299 {
 static String host(URI u){String h=u==null?null:u.getHost();return h==null?null:h.toLowerCase(Locale.ROOT);}
 static URI strict(String s) {
  if(s==null||s.isEmpty()||s.length()>4096||s.indexOf('\\')>=0)return null;
  try {
   URI u=new URI(s);if(!"https".equals(u.getScheme())||u.isOpaque()||u.getUserInfo()!=null)return null;
   String h=host(u);if(h==null||(u.getPort()!=-1&&u.getPort()!=443))return null;
   String a=u.getRawAuthority();return a!=null&&(a.equalsIgnoreCase(h)||a.equalsIgnoreCase(h+":443"))?u:null;
  }catch(URISyntaxException e){return null;}
 }
}
