package e.e.a;
import java.util.*;
final class CommentSearch268Test {
    static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    // Independent oracle matching the dev.14 span and membership contract.
    static List<Integer> reference(String text,String q){
        ArrayList<Integer> r=new ArrayList<>();
        if(text==null||q==null||q.isEmpty())return r;
        for(int i=0;i<=text.length()-q.length();){
            if(text.regionMatches(true,i,q,0,q.length())){
                r.add(i);i+=q.length();r.add(i);
            }else i+=Character.charCount(text.codePointAt(i));
        }return r;
    }
    public static void main(String[] args){
        List<String> rows=new ArrayList<>(Arrays.asList("w猫w猫","not found","猫","AbC","😀猫"));
        List<String> result=CommentSearch268.filter(rows,"猫",s->s);
        check(result.equals(Arrays.asList(rows.get(0),rows.get(2),rows.get(4))),"matching rows and order");
        check(CommentSearch268.ranges(result.get(0),"猫").equals(Arrays.asList(1,2,3,4)),"multiple highlights");
        check(CommentSearch268.ranges(result.get(2),"猫").equals(Arrays.asList(2,3)),"UTF-16 offsets");
        check(CommentSearch268.filter(rows,"abc",s->s).get(0)==rows.get(3),"case insensitive and row identity");
        CommentSearch268.filter(rows,"",s->{throw new AssertionError("read empty query");}).clear();
        check(rows.size()==5&&rows.get(1).equals("not found"),"clear independent of original");
        String[] terms={null,"","aaaa","aa","ABC","アイ","あい","\uD800","\uDC00","😀","😀😀","\uD801\uDC00","\uD801\uDC28","I","ı","ς","Σ","ß","SS","Ａ","ｱ","x\n\t","é","é","猫","a","A"};
        Random rnd=new Random(26815);
        ArrayList<String> data=new ArrayList<>(Arrays.asList(terms));
        for(int n=0;n<250;n++){StringBuilder s=new StringBuilder();for(int k=rnd.nextInt(9);k>0;k--)s.append(terms[1+rnd.nextInt(terms.length-1)]);data.add(s.toString());}
        data.add(data.get(15));data.add(null);
        for(String q:terms){ArrayList<String> wanted=new ArrayList<>();
            for(String t:data){List<Integer> r=reference(t,q);check(r.equals(CommentSearch268.ranges(t,q)),"all spans");if(q==null||q.isEmpty()||!r.isEmpty())wanted.add(t);}
            ArrayList<String> actual=CommentSearch268.filter(data,q,s->s);
            check(actual.size()==wanted.size(),"size");for(int i=0;i<wanted.size();i++)check(actual.get(i)==wanted.get(i),"row identity/order");
        }System.out.println("PASS comment search: rows, UTF-16 highlights, clear/source isolation, "+(terms.length*data.size())+" differential cases");
    }
}
