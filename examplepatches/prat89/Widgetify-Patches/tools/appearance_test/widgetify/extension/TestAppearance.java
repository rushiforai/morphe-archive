package widgetify.extension;
import java.io.*;
import android.widget.RemoteViews;
import android.view.*;
import static widgetify.extension.AppearanceOptions.*;
import static widgetify.extension.AppearanceRenderer.*;
public final class TestAppearance {
 static int checks=0;
 static void check(boolean ok,String desc){if(!ok)throw new AssertionError(desc);checks++;System.out.println("PASS "+desc);}
 static byte[] bytes(AppearanceOptions o)throws Exception{ByteArrayOutputStream b=new ByteArrayOutputStream();o.write(new DataOutputStream(b));return b.toByteArray();}
 static AppearanceOptions read(byte[] b)throws Exception{return AppearanceOptions.read(new DataInputStream(new ByteArrayInputStream(b)));}
 static boolean rejected(byte[] b){try{read(b);return false;}catch(Exception e){return true;}}
 static AppearanceOptions option(int mode,int align,int bg,int radius,boolean border){return new AppearanceOptions(true,mode,align,bg,14,radius,border);}
 public static void main(String[] args)throws Exception{
   AppearanceOptions def=defaults();check(!def.enabled&&def.mode==NATIVE&&def.radius==-1&&!def.border,"runtime opt-in disabled");
   check(!read(bytes(def)).enabled,"native default round trip");
   AppearanceOptions custom=option(LABEL,CENTER,GLASS,16,true), loaded=read(bytes(custom));
   check(loaded.enabled&&loaded.mode==LABEL&&loaded.alignment==CENTER&&loaded.background==GLASS&&loaded.size==14&&loaded.radius==16&&loaded.border,"all fields survive round trip");
   byte[] b=bytes(custom);byte[] broken=b.clone();broken[0]=0;check(rejected(broken),"unknown version rejected");
   check(rejected(java.util.Arrays.copyOf(b,b.length-1)),"truncated record rejected");
   check(rejected(java.util.Arrays.copyOf(b,b.length+1)),"extra data rejected");
   broken=b.clone();broken[5]=99;check(rejected(broken),"invalid content enum rejected");
   broken=b.clone();broken[9]=15;check(rejected(broken),"invalid radius rejected");
   check("Last update: 07:02".equals(custom.subtitle("07:02")),"label with original clock");
   check("Last update: 07:02".equals(custom.subtitle("16.12.2026 07:02")),"label extracts clock from native numeric date");
   check("Updating...".equals(custom.subtitle("Updating...")),"native updating preserved");
   check("Error: 07:02".equals(custom.subtitle("Error: 07:02")),"non-clock message preserved");
   check("7:02 AM".equals(option(SHORT,LEFT,CLEAR,-1,false).subtitle("7:02 AM")),"short preserves AM/PM");
   check(option(HIDDEN,RIGHT,SOLID,0,false).subtitle("Updating")==null,"hidden also hides updating by explicit choice");
   check(custom.subtitle(null)==null,"no synthetic timestamp for null native value");
   check("16.12.2026 07:02".equals(option(NATIVE,RIGHT,GLASS,-1,false).subtitle("16.12.2026 07:02")),"native format unchanged");
   RemoteViews v=new RemoteViews();AppearanceRenderer.apply(v,def,"07:02",55);
   check(v.actions.size()==3&&v.get(STOCK_SUBTITLE,"visibility")==null,"disabled sends only custom-view reset, never hides native text");
   check(Boolean.FALSE.equals(v.get(WRAPPER,"setClipToOutline")),"reset disables additional clipping");
   check(Integer.valueOf(8).equals(v.get(SUBTITLE,"visibility"))&&Integer.valueOf(8).equals(v.get(BORDER,"visibility")),"reset hides custom overlay and border");
   v=new RemoteViews();AppearanceRenderer.apply(v,custom,"07:02",55);
   check(Float.valueOf(16).equals(v.get(WRAPPER,"radius"))&&Boolean.TRUE.equals(v.get(WRAPPER,"setClipToOutline")),"additional clip set using native radius");
   check(Integer.valueOf(55).equals(v.get(BORDER,"setBackgroundResource"))&&Integer.valueOf(0).equals(v.get(BORDER,"visibility")),"existing border resource published");
   check("Last update: 07:02".equals(v.get(SUBTITLE,"text")),"formatted subtitle published");
   check(Float.valueOf(14).equals(v.get(SUBTITLE,"size"))&&Integer.valueOf(2).equals(v.get(SUBTITLE,"sizeUnit")),"font uses sp");
   check(Float.valueOf(-1).equals(v.get(SUBTITLE,"width"))&&Integer.valueOf(gravity(CENTER)).equals(v.get(SUBTITLE,"setGravity")),"center alignment full width");
   check(Integer.valueOf(0xaa201c27).equals(v.get(SUBTITLE,"setBackgroundColor")),"translucent glass color");
   check(Integer.valueOf(8).equals(v.get(STOCK_SUBTITLE,"visibility"))&&v.order.get(v.order.size()-1).equals(STOCK_SUBTITLE+":visibility"),"native subtitle hidden only after custom is configured");
   v=new RemoteViews();AppearanceRenderer.apply(v,option(NATIVE,RIGHT,CLEAR,-1,true),"Updating",0);
   check(Float.valueOf(-2).equals(v.get(SUBTITLE,"width")),"right-aligned compact chip");
   check(Integer.valueOf(0).equals(v.get(SUBTITLE,"setBackgroundColor")),"transparent background");
   check(Integer.valueOf(8).equals(v.get(BORDER,"visibility"))&&v.get(BORDER,"setBackgroundResource")==null,"missing resource skips border");
   check(Boolean.FALSE.equals(v.get(WRAPPER,"setClipToOutline"))&&v.get(WRAPPER,"radius")==null,"native clipping remains in control when additional radius not selected");
   v=new RemoteViews();AppearanceRenderer.apply(v,option(HIDDEN,LEFT,SOLID,0,false),"07:02",0);
   check(Integer.valueOf(8).equals(v.get(SUBTITLE,"visibility"))&&Integer.valueOf(8).equals(v.get(STOCK_SUBTITLE,"visibility")),"hidden mode suppresses both subtitles");
   v=new RemoteViews();AppearanceRenderer.apply(v,option(SHORT,LEFT,SOLID,-1,false),null,0);
   check(v.get(SUBTITLE,"text")==null&&Integer.valueOf(8).equals(v.get(SUBTITLE,"visibility")),"null native content remains hidden");
   check(option(NATIVE,RIGHT,GLASS,-1,true).borderRadius()==12,"native radius border uses documented 12dp approximation");
   System.out.println("TOTAL "+checks);
 }
}
