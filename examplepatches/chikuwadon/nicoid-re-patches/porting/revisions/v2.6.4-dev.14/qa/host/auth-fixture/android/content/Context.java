package android.content;
public class Context {
    public final SharedPreferences prefs;
    public Context(SharedPreferences prefs){this.prefs=prefs;}
    public Context getApplicationContext(){return this;}
}
