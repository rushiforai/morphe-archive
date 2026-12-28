import java.io.*;import java.util.*;import java.util.zip.*;
import com.android.tools.smali.dexlib2.Opcodes;
import com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile;
import com.android.tools.smali.dexlib2.iface.*;
import com.android.tools.smali.dexlib2.iface.instruction.*;
import com.android.tools.smali.dexlib2.iface.reference.*;
import com.android.tools.smali.dexlib2.iface.value.IntEncodedValue;
public final class UiAppliedGate265 {
 static final String BASE="Le/e/a/";
 static Map<String,ClassDef> read(String path)throws Exception{
  Map<String,ClassDef> classes=new HashMap<>();try(ZipFile z=new ZipFile(path)){Enumeration<? extends ZipEntry> es=z.entries();while(es.hasMoreElements()){ZipEntry e=es.nextElement();if(!e.getName().matches("classes[0-9]*\\.dex"))continue;for(ClassDef c:DexBackedDexFile.fromInputStream(Opcodes.forApi(28),new BufferedInputStream(z.getInputStream(e))).getClasses())if(classes.put(c.getType(),c)!=null)throw new AssertionError(c.getType());}}return classes;
 }
 static List<Instruction> code(Map<String,ClassDef> all,String cls,String method){
  ClassDef c=all.get(BASE+cls+";");if(c==null)throw new AssertionError("missing "+cls);for(Method m:c.getMethods())if(m.getName().equals(method)&&m.getImplementation()!=null){List<Instruction> list=new ArrayList<>();for(Instruction i:m.getImplementation().getInstructions())list.add(i);return list;}throw new AssertionError("missing "+cls+"."+method);
 }
 static Set<String> refs(List<Instruction> code){Set<String> s=new HashSet<>();for(Instruction i:code){if(i instanceof ReferenceInstruction){Reference r=((ReferenceInstruction)i).getReference();if(r instanceof MethodReference)s.add(r.toString());}}return s;}
 static void checkRef(List<Instruction> code,String suffix){if(refs(code).stream().noneMatch(s->s.contains(suffix)))throw new AssertionError("missing "+suffix+" "+refs(code));}
 static void checkConst(List<Instruction> code,int n){if(code.stream().noneMatch(i->i instanceof NarrowLiteralInstruction&&((NarrowLiteralInstruction)i).getNarrowLiteral()==n))throw new AssertionError("missing literal "+n);}
 static void checkCapsule(Map<String,ClassDef> c,String cls,String method,String... refs){List<Instruction> body=code(c,cls,method);for(String r:refs)checkRef(body,r);}
 public static void main(String[] args)throws Exception{
  Map<String,ClassDef> c=read(args[0]);
  List<Instruction> marker=code(c,"PlayingRows265$Mark","size");checkRef(marker,"View;->getWidth()");checkRef(marker,"View;->getHeight()");checkRef(marker,"->setBounds(");checkConst(marker,Float.floatToIntBits(19f));checkConst(marker,Float.floatToIntBits(4f));
  checkCapsule(c,"PlayingRows265$Mark","exposed","getGlobalVisibleRect");
  checkCapsule(c,"PlayingRows265$Mark","remove","removeOnScrollChangedListener","ViewOverlay;->remove");
  checkCapsule(c,"PlayingRows265$Mark","draw","->exposed(","Canvas;->drawRoundRect","->scheduleSelf(");
  checkCapsule(c,"PlayingRows265$Mark","run","->exposed(");
  checkCapsule(c,"PlayingRows265$Mark","<init>","addOnScrollChangedListener","ViewOverlay;->add");
  checkCapsule(c,"QueueDialog265","show","->setOnDismissListener","UiDialogs;->show");
  checkCapsule(c,"QueueDialog265","drag","ReorderMotion98;->videoDropPosition","QueueSession265;->reorder");
  checkCapsule(c,"QueueDialog265","<init>","ReorderMotion98;->installVideo","UiDialogs;->insetContent");
  checkCapsule(c,"QueueDialog265","getView","PlayingRows265;->bind");
  checkCapsule(c,"QueueDialog265$QueueList","setBackgroundColor","ListView;->setBackgroundColor");
  checkCapsule(c,"Registration265","fieldShape","UiDialogs;->glassTabSelection36","PlaylistVisualD2;->shape");
  checkCapsule(c,"Registration265$Adapter","getView","->setChecked(","->setActivated(");
  List<Instruction> tile=code(c,"Registration265$Tile","<init>");
  // ECJ compile-ABI stubs intentionally don't inline fields. Verify the actual
  // encoded production constants and ordered constructor assignments.
  Map<String,Integer> constants=new HashMap<>();
  for(Field f:c.get(BASE+"PlaylistVisualD2;").getFields())if(f.getInitialValue() instanceof IntEncodedValue)constants.put(f.getName(),((IntEncodedValue)f.getInitialValue()).getValue());
  if(!Integer.valueOf(10).equals(constants.get("FOLDER"))||!Integer.valueOf(9).equals(constants.get("LIST")))throw new AssertionError("wrong glyph meanings "+constants);
  List<String> wiring=new ArrayList<>();
  for(Instruction i:tile)if(i instanceof ReferenceInstruction){Reference r=((ReferenceInstruction)i).getReference();if(r instanceof FieldReference){String t=r.toString();if(t.endsWith("->FOLDER:I"))wiring.add("FOLDER");if(t.endsWith("->LIST:I"))wiring.add("LIST");if(t.endsWith("->folderGlyph:Landroid/graphics/drawable/Drawable;"))wiring.add("folderGlyph");if(t.endsWith("->playlistGlyph:Landroid/graphics/drawable/Drawable;"))wiring.add("playlistGlyph");}}
  if(!wiring.equals(Arrays.asList("FOLDER","folderGlyph","LIST","playlistGlyph")))throw new AssertionError("wrong glyph assignment "+wiring);
  checkRef(tile,"PlaylistVisualD2$Glyph;-><init>");
  checkCapsule(c,"Registration265","input","->setSingleLine(","->setInputType(","->setImeOptions(");
  for(String owner:new String[]{"VideoMarks119","VideoDetails","FollowFeed$Rows","ShortsBrowser$Card"}) {
    ClassDef q=c.get(BASE+owner+";");boolean linked=false;
    for(Method m:q.getMethods())if(m.getImplementation()!=null)for(Instruction i:m.getImplementation().getInstructions())if(i instanceof ReferenceInstruction){Reference r=((ReferenceInstruction)i).getReference();if(r instanceof MethodReference&&r.toString().startsWith(BASE+"PlayingRows265;->"))linked=true;}
    if(!linked)throw new AssertionError("omitted row route "+owner);
  }
  System.out.println("PASS effective marker geometry/clip/lifecycle, five row routes, queue/shared drag, registration icons/input/state, scoped Glass hooks");
 }
}
