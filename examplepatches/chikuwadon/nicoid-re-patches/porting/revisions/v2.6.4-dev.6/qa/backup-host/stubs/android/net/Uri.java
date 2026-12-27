package android.net;
public final class Uri{private final String text;private Uri(String t){text=t;}public static Uri parse(String s){return new Uri(s);}public String getScheme(){int i=text.indexOf(':');return i<0?null:text.substring(0,i);}@Override public String toString(){return text;}}
