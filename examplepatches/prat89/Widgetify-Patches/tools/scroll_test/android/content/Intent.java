package android.content; public class Intent { final int source; public Intent(int n){source=n;} public int getIntExtra(String k,int d){return "EXTRA_WIDGET_ID".equals(k)?source:d;} }
