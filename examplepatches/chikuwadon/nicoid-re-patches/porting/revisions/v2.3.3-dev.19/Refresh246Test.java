package e.e.a;
import java.util.ArrayList;
import java.util.Arrays;
public final class Refresh246Test {
    static void expect(int want,int got){if(want!=got)throw new AssertionError(want+" != "+got);}
    static ArrayList<String> rows(String... ids){return new ArrayList<>(Arrays.asList(ids));}
    public static void main(String[] args){
        expect(-1,TabMotion241.findRow246(rows(),"x",2));
        expect(-1,TabMotion241.findRow246(null,"x",2));
        ListActions.reads=0;
        expect(1,TabMotion241.findRow246(rows("a","b","c"),null,1));
        expect(2,TabMotion241.findRow246(rows("a","b","c"),"",9));
        expect(0,ListActions.reads);
        expect(0,TabMotion241.findRow246(rows("a","b"),"missing",-9));
        expect(1,TabMotion241.findRow246(rows("a","b"),"missing",99));
        expect(4,TabMotion241.findRow246(rows("x","b","c","d","x","f"),"x",4));
        expect(4,TabMotion241.findRow246(rows("x","b","c","d","x","f"),"x",5));
        expect(1,TabMotion241.findRow246(rows("a","x","b","x","c"),"x",2));
        expect(1,TabMotion241.findRow246(rows(null,"x","a"),"x",0));
        expect(2,TabMotion241.findRow246(rows("a","b","x"),"x",0));
        expect(0,TabMotion241.findRow246(rows("x","b","a"),"x",2));
        expect(0,TabMotion241.boundedRow246(1,Integer.MIN_VALUE));
        expect(2,TabMotion241.boundedRow246(3,Integer.MAX_VALUE));
        System.out.println("PASS refresh identity, duplicate, empty and boundary checks");
    }
}
