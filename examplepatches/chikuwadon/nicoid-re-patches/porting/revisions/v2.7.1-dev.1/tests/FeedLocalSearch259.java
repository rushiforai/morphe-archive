package e.e.a;

import java.text.Normalizer;
import java.util.Locale;

/** Host reference for the three existing pure methods in the v2.7.0 payload.
 * Effective-DEX suite uses those original methods, not this source. */
final class FeedLocalSearch259 {
    static String foldSettings(String input) {
        if(input==null)return "";
        StringBuilder w=new StringBuilder();
        for(char c:input.toCharArray()){
            if(c=='\u309b'||c=='\u309c')w.append((char)(c-2));
            else if(c=='\u3000')w.append(' ');
            else if(c>='\uff01'&&c<='\uff5e')w.append((char)(c-0xfee0));
            else if(c>='\uff61'&&c<='\uffdc'||c>='\uffe0'&&c<='\uffee')
                w.append(Normalizer.normalize(String.valueOf(c),Normalizer.Form.NFKC));
            else w.append(c);
        }
        String s=Normalizer.normalize(w,Normalizer.Form.NFC).toLowerCase(Locale.ROOT).trim();
        StringBuilder out=new StringBuilder();
        for(char c:s.toCharArray()){
            if(c>=0x30a1&&c<=0x30f6||c==0x30fd||c==0x30fe)out.append((char)(c-0x60));
            else if(c>=0x30f7&&c<=0x30fa)out.append((char)(0x308f+c-0x30f7)).append('\u3099');
            else out.append(c);
        }
        return out.toString();
    }
}
