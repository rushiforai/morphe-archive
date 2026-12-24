package okhttp3;
public abstract class ResponseBody {
  public String string() { return ""; }
  public static ResponseBody create(String s, MediaType m) { return null; }
  public static ResponseBody create(MediaType m, String s) { return null; }
}
