package okhttp3;
import java.io.IOException;
public interface Interceptor {
  interface Chain { Request request(); Response proceed(Request r) throws IOException; }
  Response intercept(Chain chain) throws IOException;
}
