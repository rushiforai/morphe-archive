package e.e.a;

import java.util.Arrays;
import java.util.List;

/** Exercise the actual settings search oracle, raw span boundaries and source identity. */
public final class PunctuationParity272 {
    static int checks;
    static void verify(char raw) {
        String p=String.valueOf(raw);
        String text="Ａ"+p+"カ"+p+"😀";
        for(String q:new String[]{p,"a"+p,p+"か","か"+p,p+"😀","😀","ｶ","は",""}) {
            String key=FeedLocalSearch259.foldSettings(q), fold=FeedLocalSearch259.foldSettings(text);
            boolean match=key.isEmpty()||fold.contains(key);
            List<?> rows=CommentSearch268.filter(Arrays.asList(text),q,x->(String)x);
            if(rows.size()!=(match?1:0)||(match&&rows.get(0)!=text))throw new AssertionError("row "+(int)raw+" / "+q);
            java.util.ArrayList<Integer> expected=new java.util.ArrayList<>();
            if(!key.isEmpty())for(int i=0;(i=fold.indexOf(key,i))>=0;i+=key.length()){expected.add(i);expected.add(i+key.length());}
            if(!CommentSearch268.commentRanges(text,q).equals(expected))throw new AssertionError("span "+(int)raw+" / "+q);
            checks++;
        }
        for(String marked:new String[]{"ｶﾞ", "か\u3099", "e\u0301","İ"}){
            String t=p+marked+"😀",q=FeedLocalSearch259.foldSettings(marked); List<Integer> rr=CommentSearch268.commentRanges(t,q);
            if(!rr.equals(Arrays.asList(1,marked.length()+1)))throw new AssertionError("composite "+(int)raw+" / "+marked+" "+rr);
            checks++;
        }
    }
    public static void main(String[] a){for(char c=0x3000;c<=0x301f;c++)verify(c);verify('・');verify('ー');System.out.println("PASS "+checks+" punctuation membership, unchanged rows and original UTF-16 spans");}
}
