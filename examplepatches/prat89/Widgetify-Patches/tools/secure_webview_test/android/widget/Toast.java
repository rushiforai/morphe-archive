package android.widget;
public class Toast { public static final int LENGTH_SHORT=0; public static int shown; public static String text; public static Toast makeText(android.content.Context c,CharSequence s,int n){text=s.toString();return new Toast();} public void show(){shown++;} }
