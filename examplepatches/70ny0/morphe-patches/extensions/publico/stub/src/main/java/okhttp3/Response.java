package okhttp3;
public class Response {
  public int code() { return 0; }
  public ResponseBody body() { return null; }
  public Builder newBuilder() { return new Builder(); }
  public void close() {}
  public static class Builder {
    public Builder request(Request r) { return this; }
    public Builder protocol(Protocol p) { return this; }
    public Builder code(int c) { return this; }
    public Builder message(String m) { return this; }
    public Builder header(String n, String v) { return this; }
    public Builder removeHeader(String n) { return this; }
    public Builder body(ResponseBody b) { return this; }
    public Response build() { return null; }
  }
}
