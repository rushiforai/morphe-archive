package widgetify.extension;
public final class TestPortableAppearance {
 public static void main(String[] args){
  int count=0;
  for(boolean enabled:new boolean[]{false,true})for(int mode=0;mode<4;mode++)for(int align=0;align<3;align++)for(int bg=0;bg<3;bg++)for(int size=8;size<=18;size++)for(int radius:new int[]{-1,0,4,8,12,16,20,24,28})for(boolean border:new boolean[]{false,true}){
   AppearanceOptions x=new AppearanceOptions(enabled,mode,align,bg,size,radius,border);String code=x.portable();AppearanceOptions y=AppearanceOptions.fromPortable(code);
   if(x.enabled!=y.enabled||x.mode!=y.mode||x.alignment!=y.alignment||x.background!=y.background||x.size!=y.size||x.radius!=y.radius||x.border!=y.border||!code.equals(y.portable()))throw new AssertionError(code);count++;
  }
  String good=AppearanceOptions.defaults().portable();if(!good.equals(AppearanceOptions.fromPortable("  "+good+"\n").portable()))throw new AssertionError("trim");count++;
  String[] bad={null,"", "WAP2:0,0,2,1,11,-1,0", "WAP1:2,0,2,1,11,-1,0", "WAP1:0,4,2,1,11,-1,0", "WAP1:0,0,3,1,11,-1,0", "WAP1:0,0,2,3,11,-1,0", "WAP1:0,0,2,1,7,-1,0", "WAP1:0,0,2,1,19,-1,0", "WAP1:0,0,2,1,11,2,0", "WAP1:0,0,2,1,11,32,0", "WAP1:0,0,2,1,11,-2,0", "WAP1:0,0,2,1,11,-1,2", good+",0",good+"\nWAP1:","x".repeat(81),good.replace("11","011"),good.replace("-1","+0"),good.replace(",2,",", 2,")};
  for(String s:bad){try{AppearanceOptions.fromPortable(s);throw new AssertionError("Accepted "+s);}catch(IllegalArgumentException expected){count++;}}
  System.out.println("PASS portable appearance: "+count+" checks (all valid combinations, malformed inputs)");
 }
}
