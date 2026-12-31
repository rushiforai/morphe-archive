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
        List<LocalNgRules268.Rule> tokens=Arrays.asList(
            r("gR",COMMAND,EXACT,"red","",true,0),r("gB",COMMAND,EXACT,"blue","",true,100),
            r("lR",COMMAND,EXACT,"red","sm1",true,0),r("lB",COMMAND,EXACT,"blue","sm1",false,0));
        LocalNgRules268 ordered=new LocalNgRules268(true,tokens);
        String[] inputs={null,"","red","blue","red red","red2"," blue red  red","blue\tred","red\u000Bblue","\u0000red\u001f","blue\f red","red\u00A0blue","red\u0085blue","red\u2003blue","😀 red","red|blue","BLUE","blue\u001fred"};
        for(String mail:inputs)for(String video:new String[]{"sm1","sm2"})for(long now:new long[]{99,100}){
            LinkedHashSet<String> expected=new LinkedHashSet<>();
            String[] legacy=mail==null||mail.isEmpty()?new String[0]:mail.trim().split("\\s+");
            for(String t:legacy){if(t.equals("red"))expected.add("gR");if(t.equals("blue")&&now<100)expected.add("gB");}
            for(String t:legacy)if(t.equals("red")&&video.equals("sm1"))expected.add("lR");
            check(new ArrayList<>(ordered.matches(video,"","",mail,now)).equals(new ArrayList<>(expected)),"platform token parity/order");
        }
        System.out.println("PASS local NG matching, expiry, exact token, scope, duplicate and pathological regex tests");
    }
}
