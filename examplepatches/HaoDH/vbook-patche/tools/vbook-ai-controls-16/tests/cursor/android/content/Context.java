package android.content;
public class Context {public static final int MODE_PRIVATE=0;public static final String CONNECTIVITY_SERVICE="connectivity";public static SharedPreferences prefs;public SharedPreferences getSharedPreferences(String n,int m){return prefs;}public Object getSystemService(String s){return null;}}
