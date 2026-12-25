package android.graphics;
public final class Color {
 public static int alpha(int v){return v>>>24;}
 public static int red(int v){return (v>>16)&255;}
 public static int green(int v){return (v>>8)&255;}
 public static int blue(int v){return v&255;}
 public static int argb(int a,int r,int g,int b){return (a<<24)|(r<<16)|(g<<8)|b;}
 public static int rgb(int r,int g,int b){return argb(255,r,g,b);}
}
