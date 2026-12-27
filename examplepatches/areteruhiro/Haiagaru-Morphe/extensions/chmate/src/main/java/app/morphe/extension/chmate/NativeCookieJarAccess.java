package app.morphe.extension.chmate;

/** The native cookie jar is initialized once under its own lock. */
public final class NativeCookieJarAccess {
    private static volatile Object ready;
    public static Object get(){return ready;}
    public static void publish(Object jar){if(jar!=null)ready=jar;}
    private NativeCookieJarAccess(){}
}
