package e.e.a;
import java.net.URI;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
/** Focused fixture adapters:
 * publicWeb faithfully transcribed from effective dev13 DEX.
 * service/navigation use explicit representative route fixtures; we audit real native original
 * decisions separately, not claiming Android WebView or all historical navigation paths.
 */
final class MyPageBrowse266 {
 private static final Set<String> blocked=new HashSet<>(Arrays.asList("local","localhost","localdomain","internal","lan","corp","home","arpa","onion","test","invalid","example"));
 static boolean publicWeb(URI u){
  if(u==null||!"https".equals(u.getScheme())||u.isOpaque()||u.getUserInfo()!=null||!(u.getPort()==-1||u.getPort()==443))return false;
  String h=MyPageWebPolicy299.host(u);
  if(h==null||h.length()>253||h.endsWith(".")||h.indexOf(':')>=0)return false;
  int dot=h.lastIndexOf('.');
  if(dot<=0||h.startsWith(".")||h.contains("..")||dot+2>=h.length())return false;
  String t=h.substring(dot+1);
  if(blocked.contains(t))return false;
  if(t.startsWith("xn--"))return true;
  for(int i=0;i<t.length();i++)if(t.charAt(i)<'a'||t.charAt(i)>'z')return false;
  return true;
 }
 static boolean service(URI u){
  String host=MyPageWebPolicy299.host(u);
  return u!=null&&u.getRawPath()!=null&&host!=null&&host.matches("(blog|koken|inform|sp[.]ch|sp[.]live|creator-support|www[.]beta[.]hiroba)[.]nicovideo[.]jp");
 }
 private static boolean exact(URI initial,URI target){
  if(initial==null||target==null||!java.util.Objects.equals(MyPageWebPolicy299.host(initial),MyPageWebPolicy299.host(target))||target.getRawPath()==null)return false;
  if("account.nicovideo.jp".equals(MyPageWebPolicy299.host(initial)))return MyPageWebPolicy299.profile(initial)&&target.getRawPath().matches("/my/profile/?");
  return service(initial);
 }
 static boolean navigation(URI initial,URI target){
  if(exact(initial,target))return true;
  if(!service(initial)||!publicWeb(target))return false;
  String host=MyPageWebPolicy299.host(target);
  if("account.nicovideo.jp".equals(host))return false;
  return host.equals("nicovideo.jp")||host.endsWith(".nicovideo.jp");
 }
}