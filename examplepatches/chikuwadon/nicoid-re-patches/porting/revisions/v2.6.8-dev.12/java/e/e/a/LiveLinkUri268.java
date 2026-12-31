package e.e.a;

import java.net.URI;
import java.net.URISyntaxException;

/** Validate at the boundary; only a program ID is ever passed to the native player. */
public final class LiveLinkUri268 {
    private LiveLinkUri268() {}
    static boolean id(String s) {
        if (s == null || !s.startsWith("lv") || s.length() < 3 || s.length() > 17) return false;
        for (int i=2;i<s.length();i++) if (s.charAt(i)<'0' || s.charAt(i)>'9') return false;
        return true;
    }
    public static String uri(String value) { return parse(value,false); }
    private static String parse(String value,boolean legacyInput) {
        if (value==null || value.length()>8192) return null;
        try {
            URI u=new URI(value);
            String host=u.getHost(), scheme=u.getScheme(), path=u.getRawPath();
            if (host==null || path==null || u.getRawUserInfo()!=null || path.indexOf('%')>=0) return null;
            boolean https="https".equalsIgnoreCase(scheme), http="http".equalsIgnoreCase(scheme);
            boolean own="nicoid-re".equalsIgnoreCase(scheme) && "live".equalsIgnoreCase(host);
            if (!(own || https || http)) return null;
            // Reject authority ambiguities (empty, disguised or non-standard ports).
            String authority=u.getRawAuthority();
            if (!(host.equalsIgnoreCase(authority) ||
                 (https && (host+":443").equalsIgnoreCase(authority)) ||
                 (http && (host+":80").equalsIgnoreCase(authority)))) return null;
            if (path.endsWith("/") && path.length()>1) path=path.substring(0,path.length()-1);
            final String candidate;
            if (own) {
                if (!path.startsWith("/")) return null;
                candidate=path.substring(1);
            } else {
                if (!("nico.ms".equalsIgnoreCase(host) || "live.nicovideo.jp".equalsIgnoreCase(host) || "live2.nicovideo.jp".equalsIgnoreCase(host) ||
                        "sp.live.nicovideo.jp".equalsIgnoreCase(host))) return null;
                if (path.startsWith("/watch/") && (legacyInput || !"nico.ms".equalsIgnoreCase(host))) candidate=path.substring(7);
                else if (path.startsWith("/gate/") && (legacyInput || !"nico.ms".equalsIgnoreCase(host))) candidate=path.substring(6);
                else if ((legacyInput || "nico.ms".equalsIgnoreCase(host)) && path.startsWith("/")) candidate=path.substring(1);
                else return null;
            }
            // Retain the existing native NicoLive service's 1..15 digit ID contract.
            return id(candidate) ? candidate : null;
        } catch (URISyntaxException ignored) { return null; }
    }
    static String text(String text,boolean allowBare) {
        if (text==null || text.length()>32768) return null;
        String s=text.trim();
        if (allowBare && id(s)) return s;
        String exact=parse(s,allowBare);
        if (exact!=null || allowBare) return exact;
        // A share may have a title before the URL. Do not extract an embedded
        // substring from another origin's path/query, or choose between two links.
        String found=null;
        for(int i=0;i<s.length();) {
            while(i<s.length() && Character.isWhitespace(s.charAt(i))) i++;
            int from=i;
            while(i<s.length() && !Character.isWhitespace(s.charAt(i))) i++;
            if(from<i) {
                String word=s.substring(from,i);
                if (!word.contains("://")) continue;
                String candidate=uri(word);
                if(candidate==null || (found!=null && !found.equals(candidate))) return null;
                found=candidate;
            }
        }
        return found;
    }
}
