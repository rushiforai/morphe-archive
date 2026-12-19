package widgetify.extension;
import java.util.*;
public final class TestAppearanceBackup {
    private static int n;
    private static void check(boolean condition){if(!condition)throw new AssertionError("check "+n);n++;}
    private static void reject(String s){try{AppearanceBackup.decode(s);throw new AssertionError("accepted: "+s);}catch(IllegalArgumentException expected){n++;}}
    public static void main(String[] args){
        AppearanceOptions stock=AppearanceOptions.defaults();
        AppearanceOptions custom=new AppearanceOptions(true,2,0,2,18,28,true);
        Map<Integer,AppearanceOptions> map=new HashMap<>();map.put(44,custom);map.put(40,stock);
        String code=AppearanceBackup.encode(map);
        check(code.equals("WAB1\n40:"+stock.portable()+"\n44:"+custom.portable()));
        SortedMap<Integer,AppearanceOptions> parsed=AppearanceBackup.decode(code);
        check(parsed.size()==2);check(parsed.get(40).portable().equals(stock.portable()));check(parsed.get(44).portable().equals(custom.portable()));
        check(AppearanceBackup.encode(parsed).equals(code));check(AppearanceBackup.encode(AppearanceBackup.decode(" \n"+code.replace("\n","\r\n")+"\n ")).equals(code));
        Map<Integer,AppearanceOptions> max=new TreeMap<>();for(int i=0;i<64;i++)max.put(Integer.MAX_VALUE-i,i%2==0?custom:stock);
        String maxCode=AppearanceBackup.encode(max);check(maxCode.length()<AppearanceBackup.MAX_LENGTH);check(AppearanceBackup.decode(maxCode).size()==64);check(AppearanceBackup.encode(AppearanceBackup.decode(maxCode)).equals(maxCode));
        for(int id:max.keySet())check(AppearanceBackup.decode(maxCode).get(id).portable().equals(max.get(id).portable()));
        for(String bad:new String[]{null,"", "WAB1", "WAB2\n40:"+stock.portable(), "WAB1\n0:"+stock.portable(),"WAB1\n-1:"+stock.portable(),"WAB1\n01:"+stock.portable(),"WAB1\n2147483648:"+stock.portable(),"WAB1\n40:"+stock.portable()+"\n40:"+custom.portable(),"WAB1\n40:bad","WAB1\n40:"+stock.portable()+"\n\n44:"+custom.portable(),"WAB1\n40:"+stock.portable()+"\nnot-record","x".repeat(4097),maxCode+"\n1:"+custom.portable(),"WAB1\n40:"+stock.portable()+",0",stock.portable()})reject(bad);
        max.put(1,custom);try{AppearanceBackup.encode(max);throw new AssertionError("too many records");}catch(IllegalArgumentException expected){n++;}
        try{AppearanceBackup.encode(Collections.emptyMap());throw new AssertionError("empty records");}catch(IllegalArgumentException expected){n++;}
        try{AppearanceBackup.encode(Collections.singletonMap(0,custom));throw new AssertionError("bad slot");}catch(IllegalArgumentException expected){n++;}
        try{AppearanceBackup.encode(Collections.singletonMap(1,null));throw new AssertionError("null record");}catch(IllegalArgumentException expected){n++;}
        System.out.println("PASS appearance collections: "+n+" checks");
    }
}
