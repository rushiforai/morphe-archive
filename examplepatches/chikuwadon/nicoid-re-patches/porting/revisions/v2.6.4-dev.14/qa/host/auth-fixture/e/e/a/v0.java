package e.e.a;
import org.apache.http.client.CookieStore;
public class v0 {
    public static volatile CookieStore b;
    public record S(String header) implements CookieStore {}
    public static int serialized,restore;
    public static String a(CookieStore s){ serialized++;return s instanceof S ? ((S)s).header() : ""; }
    public static CookieStore b(String value){restore++; return new S(value);}
}
