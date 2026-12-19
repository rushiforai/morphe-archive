package android.appwidget; public class AppWidgetManager { public int notices; public int slot,view; public void notifyAppWidgetViewDataChanged(int s,int v){notices++;slot=s;view=v;} }
