package e.e.a;
import java.util.*;
import static e.e.a.LocalNgRules268.Kind.*;
import static e.e.a.LocalNgRules268.Mode.*;
final class LocalNgRules268Test {
    static LocalNgRules268.Rule r(String id, LocalNgRules268.Kind kind, LocalNgRules268.Mode mode, String value, String video, boolean enabled, long expiry) {
        return new LocalNgRules268.Rule(id, kind, mode, value, video, enabled, expiry);
    }
    static void check(boolean b, String what) { if (!b) throw new AssertionError(what); }
    static void rejected(Runnable r) { try { r.run(); } catch (IllegalArgumentException expected) { return; } throw new AssertionError("invalid rule accepted"); }
    public static void main(String[] args) {
        List<LocalNgRules268.Rule> rules = Arrays.asList(r("w",WORD,CONTAINS,"猫","",true,0), r("e",WORD,EXACT,"犬","",true,0),r("u",USER,EXACT,"12","",true,0),r("c",COMMAND,EXACT,"red","",true,0),r("v",WORD,REGEX,"a+b$","sm1",true,100),r("d",WORD,EXACT,"disable","",false,0));
        LocalNgRules268 ng = new LocalNgRules268(true,rules);
        check(ng.matches("sm1","子猫 aaab","12","ue red red",99).equals(new HashSet<>(Arrays.asList("w","u","c","v"))),"OR/dedup");
        check(ng.matches("sm2","aaab","123","red2",99).isEmpty(),"scope and exact user/command");
        check(ng.matches("sm1","aaab",null,null,100).isEmpty(),"expiry boundary");
        check(ng.matches("sm1","子犬",null,null,10).isEmpty(),"exact word");
        check(ng.matches("sm1","犬",null,null,10).contains("e"),"exact Japanese");
        check(ng.matches("sm1","disable",null,null,10).isEmpty(),"disabled rule");
        check(new LocalNgRules268(false,rules).matches("sm1","猫","12","red",1).isEmpty(),"master disabled");
        rejected(() -> r("bad",USER,CONTAINS,"12","",true,0));
        rejected(() -> r("bad",COMMAND,EXACT,"red ue","",true,0));
        rejected(() -> r("bad",WORD,REGEX,"(a)\\1","",true,0));
        rejected(() -> new LocalNgRules268(true, Arrays.asList(rules.get(0),rules.get(0))));
        char[] values = new char[100000]; Arrays.fill(values,'a');
        check(new LocalNgRules268(true,Collections.singletonList(r("re",WORD,REGEX,"(a+)+b","",true,0))).matches("sm1",new String(values),null,null,1).isEmpty(),"linear regex adversarial input");
        System.out.println("PASS local NG matching, expiry, exact token, scope, duplicate and pathological regex tests");
    }
}
