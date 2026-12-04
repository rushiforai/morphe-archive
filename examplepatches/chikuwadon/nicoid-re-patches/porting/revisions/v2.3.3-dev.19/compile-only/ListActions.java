package e.e.a;
/** ABI-only test double; never included in the delivered donor DEX. */
public final class ListActions {
    static int reads;
    public static String value(Object row,String key) {
        reads++;
        if(!"videourl".equals(key))throw new AssertionError("Unexpected key");
        return row instanceof String?(String)row:"";
    }
}
