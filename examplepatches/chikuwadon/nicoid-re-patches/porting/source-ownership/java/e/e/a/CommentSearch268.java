package e.e.a;

import android.icu.text.Normalizer2;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Local search over acquired comments; offsets are UTF-16 indices for Android spans. */
final class CommentSearch268 {
    interface TextOf<T> { String text(T row); }

    // Skip whole code points when looking for the next match, as in the original scan.
    private static int next(String text,String query,int start) {
        if(text!=null) {
            int last=text.length()-query.length();
            for(int i=start;i<=last;i+=Character.charCount(text.codePointAt(i))) {
                if(text.regionMatches(true,i,query,0,query.length()))return i;
            }
        }
        return -1;
    }
    /** Only bound rows need every highlight range. */
    static List<Integer> ranges(String text,String query) {
        if(query==null||query.isEmpty())return Collections.emptyList();
        int at=next(text,query,0);
        if(at<0)return Collections.emptyList();
        ArrayList<Integer> result=new ArrayList<>();
        while(at>=0){
            result.add(at);at+=query.length();result.add(at);
            at=next(text,query,at);
        }
        return result;
    }
    // These stable one-unit forms can be compared without constructing per-row
    // keys. If any other unit occurs, use the existing settings search itself.
    // One-to-one subset of the existing settings width table. The voicing
    // marks immediately after this range are deliberately excluded (NFC).
    private static final String HALF="。「」、・をぁぃぅぇぉゃゅょっーあいうえおかきくけこさしすせそたちつてとなにぬねのはひふへほまみむめもやゆよらりるれろわん";
    private static boolean simple(char c) {
        return c < 128 || (c >= 0x4e00 && c <= 0x9fff)
            || (c >= 0x3041 && c <= 0x3096) || (c >= 0x30a1 && c <= 0x30f6)
            // CJK punctuation/brackets and the middle dot are stable single units in
            // the existing settings fold; voiced/combining marks still take its full path.
            || (c >= 0x30fb && c <= 0x30fc) || (c >= 0x3000 && c <= 0x301f) || (c >= 0xff01 && c <= 0xff5e)
            || (c >= 0xff61 && c <= 0xff9d);
    }
    private static boolean simple(String s) {
        for(int i=0;i<s.length();i++)if(!simple(s.charAt(i))){
            // Common emoji are unchanged under NFC, ROOT lowercasing and kana
            // folding. Treat only valid pairs as direct, never half a pair.
            int cp=s.codePointAt(i);
            if(cp<0x1f000||cp>0x1faff)return false;
            i++;
        }
        return true;
    }
    private static char unit(char c) {
        if(c>=0xff61&&c<=0xff9d)return HALF.charAt(c-0xff61);
        if(c>=0xff01&&c<=0xff5e)c-=0xfee0;
        if(c>='A'&&c<='Z')return (char)(c+32);
        if(c>=0x30a1&&c<=0x30f6)return (char)(c-0x60);
        return c==0x3000?' ':c;
    }
    private static int simpleNext(String text,String key,int from) {
        char first=key.charAt(0);int last=text.length()-key.length();
        for(int i=from;i<=last;i++){
            if(unit(text.charAt(i))!=first)continue;
            int k=1;while(k<key.length()&&unit(text.charAt(i+k))==key.charAt(k))k++;
            if(k==key.length()&&boundary(text,i)&&boundary(text,i+k))return i;
        }
        return -1;
    }
    private static boolean boundary(String s,int i) {
        return i==0||i==s.length()||!Character.isHighSurrogate(s.charAt(i-1))
            ||!Character.isLowSurrogate(s.charAt(i));
    }
    private static int foldedNext(String s,String key,int from) {
        int i=from;
        while((i=s.indexOf(key,i))>=0){
            if(boundary(s,i)&&boundary(s,i+key.length()))return i;
            i++;
        }
        return -1;
    }
    /** Membership needs only the first hit, no visible-span or per-row index. */
    static <T> ArrayList<T> filter(List<T> source,String query,TextOf<T> textOf) {
        String key=FeedLocalSearch259.foldSettings(query);
        if(key.isEmpty())return new ArrayList<>(source);
        ArrayList<T> found=new ArrayList<>();
        for(T row:source){
            String t=textOf.text(row);
            if(t!=null&&(simple(t)?simpleNext(t,key,0):foldedNext(FeedLocalSearch259.foldSettings(t),key,0))>=0)
                found.add(row);
        }
        return found;
    }

    // Normalization islands must use the input to *NFC*, after the settings
    // width/spacing-mark substitutions. This covers voiced half-width kana,
    // combining accents and Hangul Jamo without splitting UTF-16 code points.
    private static boolean boundaryBefore(int cp) {
        if(cp==0x309b||cp==0xff9e)cp=0x3099;
        else if(cp==0x309c||cp==0xff9f)cp=0x309a;
        else if((cp>=0xff61&&cp<=0xffdc)||(cp>=0xffe0&&cp<=0xffee))
            cp=Normalizer.normalize(String.valueOf((char)cp),Normalizer.Form.NFKC).codePointAt(0);
        else if(cp==0x3000)cp=32;
        else if(cp>=0xff01&&cp<=0xff5e)cp-=0xfee0;
        return Normalizer2.getNFCInstance().hasBoundaryBefore(cp);
    }
    private static int islandLength(String s,int a,int b) {
        if(b==a+1&&simple(s.charAt(a)))return 1;
        // Barriers preserve internal spaces which foldSettings would trim if
        // this island were passed alone. Only length is used: the *whole* key
        // determines membership (including contextual lowercasing).
        return FeedLocalSearch259.foldSettings("|"+s.substring(a,b)+"|").length()-2;
    }
    private static void append(ArrayList<Integer> spans,int a,int b) {
        int n=spans.size();
        // Two folded matches can describe the same original glyph.
        if(n>0&&a<spans.get(n-1)){if(b>spans.get(n-1))spans.set(n-1,b);}
        else {spans.add(a);spans.add(b);}
    }
    /** The row stays in its original form; only matching display rows are mapped. */
    static List<Integer> commentRanges(String text,String query) {
        if(text==null||text.isEmpty())return Collections.emptyList();
        String key=FeedLocalSearch259.foldSettings(query);
        if(key.isEmpty())return Collections.emptyList();
        boolean direct=simple(text);
        String folded=direct?text:FeedLocalSearch259.foldSettings(text);
        int hit=direct?simpleNext(text,key,0):foldedNext(folded,key,0);
        if(hit<0)return Collections.emptyList();
        ArrayList<Integer> result=new ArrayList<>();
        if(direct||folded.equals(text)){
            while(hit>=0){
                int end=hit+key.length();result.add(hit);result.add(end);
                hit=direct?simpleNext(text,key,end):foldedNext(folded,key,end);
            }
            return result;
        }
        // Skip leading units removed by foldSettings' trim, but preserve their
        // offset in the original comment. Scan the islands once, not once per
        // match, and allocate no full-length start/end maps.
        int a=0;while(a<text.length()&&(text.charAt(a)<=32||text.charAt(a)==0x3000))a++;
        int pos=0,start=-1;
        while(a<text.length()&&hit>=0){
            int b=a+Character.charCount(text.codePointAt(a));
            while(b<text.length()&&!boundaryBefore(text.codePointAt(b)))
                b+=Character.charCount(text.codePointAt(b));
            int end=pos+islandLength(text,a,b);
            while(hit>=0&&hit<end){
                if(start<0)start=a;
                int finish=hit+key.length();
                if(finish>end)break;
                append(result,start,b);start=-1;hit=foldedNext(folded,key,finish);
            }
            a=b;pos=end;
        }
        return result;
    }
}
