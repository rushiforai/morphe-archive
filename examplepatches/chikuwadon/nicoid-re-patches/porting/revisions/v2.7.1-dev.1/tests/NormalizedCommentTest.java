package e.e.a;

import java.util.*;

public final class NormalizedCommentTest {
    static int checks;
    static void ok(boolean b,String msg){checks++;if(!b)throw new AssertionError(msg);}
    static void hit(String row,String q,Integer... indices){
        List<Integer> actual=CommentSearch268.commentRanges(row,q);
        ok(actual.equals(Arrays.asList(indices)),"spans: "+row+" / "+q+" => "+actual+" expected "+Arrays.toString(indices));
        boolean all=FeedLocalSearch259.foldSettings(q).isEmpty();
        List<String> got=CommentSearch268.filter(Collections.singletonList(row),q,s->{if(all)throw new AssertionError("empty query read body");return s;});
        ok(got.isEmpty()==(!all&&indices.length==0),"filter: "+row+" / "+q);
    }
    static boolean boundary(String s,int i){return i==0||i==s.length()||!(Character.isHighSurrogate(s.charAt(i-1))&&Character.isLowSurrogate(s.charAt(i)));}
    static boolean contains(String s,String q){
        for(int n=0;(n=s.indexOf(q,n))>=0;n++)if(boundary(s,n)&&boundary(s,n+q.length()))return true;
        return false;
    }
    public static void main(String[] args){
        for(String s:new String[]{"ニコニコ","にこにこ","ﾆｺﾆｺ"})for(String q:new String[]{"にこ","ニコ","ﾆｺ"})hit(s,q,0,2,2,4);
        hit("ＡｂＣ abc","AbＣ",0,3,4,7);
        hit("翌日　Ａ１","a1",3,5);hit("ｶﾞｯｺｳ","がっこう",0,5);hit("がっこう","ｶﾞｯｺｳ",0,4);
        hit("😀ｶﾞﾊﾟ😀ガ","が",2,4,8,9);hit("ｶﾞﾊﾟ","ぱ",2,4);hit("ｶﾞｶﾞ","がが",0,4);
        hit("ABC\u309b/カ゛","か\u3099",5,7);
        hit("か\u3099ｷﾞ","ガギ",0,4);hit(" ｳﾞｧ","ヴぁ",1,4);
        hit("前ヷ終","わ",1,2);hit("前ヷ終","わ\u3099",1,2);hit("前ヷ終","終",2,3);
        hit("ヾヽ","ゞゝ",0,2);hit("a\u0301後","Á",0,2);hit("ｲ e\u0301😀","é",2,4);
        hit("İz","i",0,1);hit("İz","z",1,2);hit("한가끝","가",1,3);
        hit("😀ｶﾞＡ①","😀",0,2);hit("①","１");hit("ﬁ","fi");hit("Ａ","ａ",0,1);
        hit("a\uD83D\uDE00b","\uD83D");hit("a\uD83D\uDE00b","\uDE00");
        hit("a\uD83Db","\uD83D",1,2);hit("　 aＡ　 ", "a",2,3,3,4);
        hit("x  y","x y");hit("x　y","X y",0,3);hit("ぱ","は");hit("aé","e");
        hit("ｶﾞＡ","");hit("　","　");hit(null,"が");hit(null,null);
        // Verify every direct half-width entry and a sample of the bounded
        // supplementary fast path against the same settings function.
        for(int cp=0xff61;cp<=0xff9d;cp++){
            String raw=String.valueOf((char)cp),k=FeedLocalSearch259.foldSettings(raw);
            hit("😀"+raw+"!",k,2,3);hit("😀"+k+"!",raw,2,3);
        }
        for(int cp=0x1f000;cp<=0x1faff;cp+=13){String e=new String(Character.toChars(cp));hit("A"+e+"Ａ","a",0,1,3,4);hit(e,e,0,2);}
        String[] atoms={"A","ａ","b","B","1","①","あ","ア","ｶ","ﾞ","゛","゜","\u3099","\u309a","ぱ","ﾊﾟ","ヷ","ヽ","ヶ","😀","中","丽","é","e\u0301","İ","Σ","ς","ı","\uD800","\uDC00"," ","　","\n","ᄀ","ᅡ","ￂ","ﾡ","️","\u0301","\u0327"};
        ArrayList<String> rows=new ArrayList<>();rows.add(null);
        Random rand=new Random(27101L);for(int i=0;i<550;i++){
            StringBuilder row=new StringBuilder();
            for(int n=rand.nextInt(14);n>0;n--)row.append(atoms[rand.nextInt(atoms.length)]);
            rows.add(row.toString());
        }
        rows.add(rows.get(5));List<String> before=new ArrayList<>(rows);
        for(String q:atoms){
            String query=FeedLocalSearch259.foldSettings(q);List<String> actual=CommentSearch268.filter(rows,q,s->s);
            int order=0;
            for(String row:rows){
                String k=FeedLocalSearch259.foldSettings(row);boolean match=query.isEmpty()||contains(k,query);
                if(match)ok(actual.get(order++)==row,"row identity/order");
                List<Integer> spans=CommentSearch268.commentRanges(row,q);
                ok(!spans.isEmpty()==(match&&!query.isEmpty()),"count/highlight agreement "+row+"/"+q);
                int end=0;
                for(int n=0;n<spans.size();n+=2){int l=spans.get(n),r=spans.get(n+1);
                    ok(l>=end&&l<r&&r<=row.length()&&boundary(row,l)&&boundary(row,r),"original UTF-16 bounds "+row+"/"+q);end=r;}
            }
            ok(order==actual.size(),"no extra rows");
            actual.clear();ok(before.equals(rows),"source projection isolation");
        }
        ok(CommentSearch268.ranges("aＡ が","A").equals(Arrays.asList(0,1)),"management search unchanged");
        ok(CommentSearch268.ranges("ﾊﾟ","ぱ").isEmpty(),"NG management unchanged");
        System.out.println("PASS "+checks+" checks: settings-fold membership, source identity, UTF-16 spans, control cases");
    }
}
