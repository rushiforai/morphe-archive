package android.net.http;
public class SslError { public final int code; public final String url; public SslError(int c,String u){code=c;url=u;} public int getPrimaryError(){return code;} public String getUrl(){return url;} }
