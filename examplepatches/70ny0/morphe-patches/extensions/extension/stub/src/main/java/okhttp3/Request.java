package okhttp3;
public class Request {
  public HttpUrl url() { return null; }
  public Builder newBuilder() { return new Builder(); }
  public static class Builder {
    public Builder header(String n, String v) { return this; }
    public Request build() { return null; }
  }
}
