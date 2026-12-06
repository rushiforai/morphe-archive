package app.morphe.extension.chmate;
import java.net.URI;
/** Navigation policy for the user-operated additional-board authentication dialog. */
final class SiteAuthenticationPolicy {
 static final String BAKUSAI_LOGIN="https://bakusai.com/auth/login/";
 static boolean allow(String boardHost,String address,boolean mainFrame){
  try{
   URI uri=URI.create(address);
   if(!"https".equalsIgnoreCase(uri.getScheme())||uri.getUserInfo()!=null||uri.getPort()!=-1&&uri.getPort()!=443)return false;
   String host=uri.getHost();
   return boardHost.equalsIgnoreCase(host)
       ||"bakusai.com".equals(boardHost)&&bakusaiLoginHost(host)
       ||!mainFrame&&"challenges.cloudflare.com".equalsIgnoreCase(host);
  }catch(RuntimeException invalid){return false;}
 }
 private static boolean bakusaiLoginHost(String host){
  return "zauth.net".equalsIgnoreCase(host)
      ||"access.line.me".equalsIgnoreCase(host)
      ||"api.twitter.com".equalsIgnoreCase(host)
      ||"api.x.com".equalsIgnoreCase(host)
      ||"twitter.com".equalsIgnoreCase(host)
      ||"x.com".equalsIgnoreCase(host);
 }
 static boolean bakusaiReturn(String address){
  try{return "bakusai.com".equalsIgnoreCase(URI.create(address).getHost())
      &&allow("bakusai.com",address,true);}
  catch(RuntimeException invalid){return false;}
 }
 // A browser identity belongs to an opted-in authentication session. Bakusai's
 // public reader uses its own client identity instead of another site's WebView UA.
 static String userAgent(String host,boolean authenticated,String browserAgent){
  return "bakusai.com".equals(host)&&!authenticated?"Haiagaru":browserAgent;
 }
 static boolean blockCookies(String host,boolean blockBakusaiCookies){
  return blockBakusaiCookies&&("bakusai.com".equals(host)||"img2.bakusai.com".equals(host));
 }
 private SiteAuthenticationPolicy(){}
}
