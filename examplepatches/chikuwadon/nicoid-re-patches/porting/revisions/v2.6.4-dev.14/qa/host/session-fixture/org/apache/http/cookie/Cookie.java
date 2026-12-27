package org.apache.http.cookie;
public interface Cookie{
 String getName();String getValue();boolean isExpired(java.util.Date date);
}
