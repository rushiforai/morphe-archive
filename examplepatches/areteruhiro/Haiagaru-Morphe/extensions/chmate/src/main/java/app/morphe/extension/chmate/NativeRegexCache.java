package app.morphe.extension.chmate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;

/** Bounded immutable Pattern reuse; Matchers and mutable input are never shared. */
public final class NativeRegexCache {
    private static final Map<Key, Pattern> CACHE = new LinkedHashMap<>(64, .75f, true);
    private static final class Key {
        final String source; final int flags;
        Key(String source, int flags) { this.source=source;this.flags=flags; }
        public int hashCode() { return 31*source.hashCode()+flags; }
        public boolean equals(Object value) {
            if (!(value instanceof Key)) return false;
            Key other=(Key)value;return flags==other.flags&&source.equals(other.source);
        }
    }
    public static Pattern compile(String source) { return compile(source, 0); }
    public static Pattern compile(String source, int flags) {
        Objects.requireNonNull(source);
        // Large one-off expressions must not occupy the retained cache.
        if(source.length()>4096)return Pattern.compile(source,flags);
        Key key=new Key(source,flags);
        synchronized(CACHE) { Pattern found=CACHE.get(key);if(found!=null)return found; }
        Pattern built=Pattern.compile(source,flags);
        synchronized(CACHE) {
            Pattern found=CACHE.get(key);if(found!=null)return found;
            CACHE.put(key,built);
            while(CACHE.size()>128)CACHE.remove(CACHE.keySet().iterator().next());
        }
        return built;
    }
    private NativeRegexCache() { }
}
