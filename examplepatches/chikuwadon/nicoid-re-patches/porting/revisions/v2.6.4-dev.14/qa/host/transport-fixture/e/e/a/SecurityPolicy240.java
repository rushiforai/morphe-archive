package e.e.a;
public class SecurityPolicy240{
 public static void requireApi(String url){try{java.net.URI u=java.net.URI.create(url);if("https".equals(u.getScheme())&&"www.nicovideo.jp".equals(u.getHost())&&(u.getPort()==-1||u.getPort()==443)&&u.getUserInfo()==null)return;}catch(RuntimeException ignored){}throw new SecurityException("fixture noncanonical origin");}
}
