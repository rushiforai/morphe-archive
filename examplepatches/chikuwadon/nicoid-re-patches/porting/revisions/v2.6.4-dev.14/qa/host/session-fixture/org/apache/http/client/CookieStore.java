package org.apache.http.client;
import org.apache.http.cookie.Cookie;import java.util.*;
public interface CookieStore{
 List<Cookie> getCookies();void clear();boolean clearExpired(Date d);void addCookie(Cookie c);
}
