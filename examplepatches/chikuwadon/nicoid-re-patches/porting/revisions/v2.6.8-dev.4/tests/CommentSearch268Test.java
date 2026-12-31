package e.e.a;
import java.util.*;
final class CommentSearch268Test {
    static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
    public static void main(String[] args){
        List<String> rows=new ArrayList<>(Arrays.asList("w猫w猫","not found","猫","AbC","😀猫"));
        List<CommentSearch268.Match<String>> result=CommentSearch268.filter(rows,"猫",s->s);
        check(result.size()==3,"matching rows");
        check(result.get(0).ranges.equals(Arrays.asList(1,2,3,4)),"multiple highlights");
        check(result.get(2).ranges.equals(Arrays.asList(2,3)),"UTF-16 offsets");
        check(CommentSearch268.filter(rows,"abc",s->s).get(0).row.equals("AbC"),"case-insensitive");
        check(CommentSearch268.filter(rows,"",s->s).size()==rows.size(),"clear");
        check(rows.size()==5&&rows.get(1).equals("not found"),"source unchanged");
        System.out.println("PASS acquired-comment search, UTF-16 highlights, clear and source preservation tests");
    }
}
