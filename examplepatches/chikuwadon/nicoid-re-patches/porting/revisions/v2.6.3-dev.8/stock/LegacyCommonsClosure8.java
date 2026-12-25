package app.nicoid.patches;
import java.util.*;import java.util.logging.Logger;import com.android.tools.smali.dexlib2.iface.*;import com.android.tools.smali.dexlib2.iface.instruction.*;import com.android.tools.smali.dexlib2.iface.reference.*;import com.android.tools.smali.dexlib2.iface.value.*;import com.android.tools.smali.dexlib2.formatter.DexFormatter;import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef;
/** Remove only the obsolete, proven unreachable original Commons Lang implementation.
 * Its one active ABI already delegates to the recovered official 3.22.0 vendor closure; preserve that method exactly.
 * The hook runs after normal app patching/pruning and Cast installation, never rewrites a live text implementation. */
public final class LegacyCommonsClosure8 {
 private static final String ROOT="Lorg/apache/commons/lang3/StringEscapeUtils;",VENDOR="Le/e/a/vendor/lang3/StringEscapeUtils;";
 private static final String SIG="unescapeHtml4(Ljava/lang/String;)Ljava/lang/String;",PREFIX="Lorg/apache/commons/lang3/",DOT="org.apache.commons.lang3.";
 private static final Set<String> OLD=set("Lorg/apache/commons/lang3/ArrayUtils;",
  "Lorg/apache/commons/lang3/CharSequenceUtils;",
  "Lorg/apache/commons/lang3/CharUtils;",
  "Lorg/apache/commons/lang3/ClassUtils;",
  "Lorg/apache/commons/lang3/JavaVersion;",
  "Lorg/apache/commons/lang3/ObjectUtils$Null;",
  "Lorg/apache/commons/lang3/ObjectUtils;",
  "Lorg/apache/commons/lang3/SerializationException;",
  "Lorg/apache/commons/lang3/SerializationUtils$ClassLoaderAwareObjectInputStream;",
  "Lorg/apache/commons/lang3/SerializationUtils;",
  "Lorg/apache/commons/lang3/StringEscapeUtils$CsvEscaper;",
  "Lorg/apache/commons/lang3/StringEscapeUtils$CsvUnescaper;",
  "Lorg/apache/commons/lang3/StringEscapeUtils;",
  "Lorg/apache/commons/lang3/StringUtils$InitStripAccents;",
  "Lorg/apache/commons/lang3/StringUtils;",
  "Lorg/apache/commons/lang3/SystemUtils;",
  "Lorg/apache/commons/lang3/Validate;",
  "Lorg/apache/commons/lang3/builder/Builder;",
  "Lorg/apache/commons/lang3/builder/CompareToBuilder;",
  "Lorg/apache/commons/lang3/builder/EqualsBuilder;",
  "Lorg/apache/commons/lang3/builder/HashCodeBuilder;",
  "Lorg/apache/commons/lang3/builder/IDKey;",
  "Lorg/apache/commons/lang3/builder/ReflectionToStringBuilder;",
  "Lorg/apache/commons/lang3/builder/ToStringBuilder;",
  "Lorg/apache/commons/lang3/builder/ToStringStyle$DefaultToStringStyle;",
  "Lorg/apache/commons/lang3/builder/ToStringStyle$MultiLineToStringStyle;",
  "Lorg/apache/commons/lang3/builder/ToStringStyle$NoFieldNameToStringStyle;",
  "Lorg/apache/commons/lang3/builder/ToStringStyle$ShortPrefixToStringStyle;",
  "Lorg/apache/commons/lang3/builder/ToStringStyle$SimpleToStringStyle;",
  "Lorg/apache/commons/lang3/builder/ToStringStyle;",
  "Lorg/apache/commons/lang3/exception/CloneFailedException;",
  "Lorg/apache/commons/lang3/mutable/Mutable;",
  "Lorg/apache/commons/lang3/mutable/MutableInt;",
  "Lorg/apache/commons/lang3/text/translate/AggregateTranslator;",
  "Lorg/apache/commons/lang3/text/translate/CharSequenceTranslator;",
  "Lorg/apache/commons/lang3/text/translate/CodePointTranslator;",
  "Lorg/apache/commons/lang3/text/translate/EntityArrays;",
  "Lorg/apache/commons/lang3/text/translate/LookupTranslator;",
  "Lorg/apache/commons/lang3/text/translate/NumericEntityUnescaper$OPTION;",
  "Lorg/apache/commons/lang3/text/translate/NumericEntityUnescaper;",
  "Lorg/apache/commons/lang3/text/translate/OctalUnescaper;",
  "Lorg/apache/commons/lang3/text/translate/UnicodeEscaper;",
  "Lorg/apache/commons/lang3/text/translate/UnicodeUnescaper;",
  "Lorg/apache/commons/lang3/tuple/ImmutablePair;",
  "Lorg/apache/commons/lang3/tuple/Pair;");
 private static final Set<String> VEND=set("Le/e/a/vendor/lang3/CharSequenceUtils;",
  "Le/e/a/vendor/lang3/CharUtils$0;",
  "Le/e/a/vendor/lang3/CharUtils;",
  "Le/e/a/vendor/lang3/ClassUtils$0;",
  "Le/e/a/vendor/lang3/ClassUtils$3;",
  "Le/e/a/vendor/lang3/ClassUtils;",
  "Le/e/a/vendor/lang3/StringEscapeUtils$CsvEscaper;",
  "Le/e/a/vendor/lang3/StringEscapeUtils$CsvUnescaper;",
  "Le/e/a/vendor/lang3/StringEscapeUtils;",
  "Le/e/a/vendor/lang3/StringUtils;",
  "Le/e/a/vendor/lang3/Strings$CsStrings;",
  "Le/e/a/vendor/lang3/text/translate/AggregateTranslator;",
  "Le/e/a/vendor/lang3/text/translate/CharSequenceTranslator;",
  "Le/e/a/vendor/lang3/text/translate/CodePointTranslator;",
  "Le/e/a/vendor/lang3/text/translate/EntityArrays;",
  "Le/e/a/vendor/lang3/text/translate/JavaUnicodeEscaper;",
  "Le/e/a/vendor/lang3/text/translate/LookupTranslator;",
  "Le/e/a/vendor/lang3/text/translate/NumericEntityEscaper;",
  "Le/e/a/vendor/lang3/text/translate/NumericEntityUnescaper$OPTION;",
  "Le/e/a/vendor/lang3/text/translate/OctalUnescaper;");
 private static final Set<String> CALLS=set("Lcom/sauzask/nicoid/NicoidDownloadCache$e;->a(Landroid/os/Bundle;)V",
  "Lcom/sauzask/nicoid/NicoidPopupViewService$g;->a(Landroid/os/Bundle;)V",
  "Lcom/sauzask/nicoid/NicoidUserVideoListFragment;->b(Ljava/lang/String;)V",
  "Lcom/sauzask/nicoid/NicoidVideoFragment;->a(Landroid/os/Bundle;)V",
  "Lcom/sauzask/nicoid/NicoidVideoListFragment$d;->a(Ljava/util/HashMap;)V",
  "Le/e/a/LocalReload244;->history(Landroid/content/Context;Z)Ljava/util/ArrayList;",
  "Le/e/a/ModernSearch;->load(Le/e/a/e0;)V",
  "Le/e/a/ModernSearch;->loadAttempt(Le/e/a/e0;Z)Z",
  "Le/e/a/TabMotion241;->compactPage251([B)[B",
  "Le/e/a/a3;->a(Landroid/os/Bundle;)V",
  "Le/e/a/d0;->a(Ljava/lang/String;)V",
  "Le/e/a/d0;->f(Ljava/lang/String;)Landroid/os/Bundle;",
  "Le/e/a/d0;->g(Ljava/lang/String;)Ljava/lang/String;",
  "Le/e/a/d0;->h(Ljava/lang/String;)Landroid/os/Bundle;",
  "Le/e/a/e0;->a(I)V",
  "Le/e/a/e0;->b(I)V",
  "Le/e/a/h0;-><init>([Ljava/lang/String;)V",
  "Le/e/a/p;->a(Landroid/os/Bundle;)V",
  "Le/e/a/y1;->run()V");
 private static final DexFormatter FMT=DexFormatter.INSTANCE;
 private static Set<String> set(String... v){return Collections.unmodifiableSet(new TreeSet<String>(Arrays.asList(v)));}
 private static void require(boolean c,String why){if(!c)throw new IllegalStateException(why);}
 private static boolean mentions(String s){return s!=null&&(s.contains(PREFIX)||s.contains(DOT)||s.contains("org/apache/commons/lang3/"));}
 private static void forbid(String s,String who){require(!mentions(s),"external legacy Commons reference "+who);}
 private static void checkAnnotations(Collection<? extends Annotation> annotations,String who){for(Annotation a:annotations){forbid(a.getType(),who);for(AnnotationElement e:a.getElements())checkEncoded(e.getValue(),who);}}
 private static void checkEncoded(EncodedValue v,String who){
  if(v==null)return;
  if(v instanceof StringEncodedValue)forbid(((StringEncodedValue)v).getValue(),who);
  else if(v instanceof TypeEncodedValue)forbid(((TypeEncodedValue)v).getValue(),who);
  else if(v instanceof FieldEncodedValue)forbid(FMT.getFieldDescriptor(((FieldEncodedValue)v).getValue()),who);
  else if(v instanceof EnumEncodedValue)forbid(FMT.getFieldDescriptor(((EnumEncodedValue)v).getValue()),who);
  else if(v instanceof MethodEncodedValue)forbid(FMT.getMethodDescriptor(((MethodEncodedValue)v).getValue()),who);
  else if(v instanceof ArrayEncodedValue)for(EncodedValue e:((ArrayEncodedValue)v).getValue())checkEncoded(e,who);
  else if(v instanceof AnnotationEncodedValue){AnnotationEncodedValue a=(AnnotationEncodedValue)v;forbid(a.getType(),who);for(AnnotationElement e:a.getElements())checkEncoded(e.getValue(),who);}
  else if(v instanceof MethodTypeEncodedValue||v instanceof MethodHandleEncodedValue)forbid(v.toString(),who);
 }
 private static void reference(Reference r,String caller,String opcode,Set<String> hits){
  if(r instanceof MethodReference){String s=FMT.getMethodDescriptor((MethodReference)r);if(s.equals(ROOT+"->"+SIG)){require(opcode.startsWith("invoke-static"),"legacy Commons unexpected dispatch "+caller);hits.add(caller);return;}forbid(s,caller);}
  else if(r instanceof FieldReference)forbid(FMT.getFieldDescriptor((FieldReference)r),caller);
  else if(r instanceof TypeReference)forbid(((TypeReference)r).getType(),caller);
  else if(r instanceof StringReference)forbid(((StringReference)r).getString(),caller);
  else if(r!=null)forbid(r.toString(),caller);
 }
 private static void outside(ClassDef c,Set<String> hits){
  String t=c.getType();forbid(c.getSuperclass(),t);for(String p:c.getInterfaces())forbid(p,t);checkAnnotations(c.getAnnotations(),t);
  for(Field f:c.getFields()){forbid(f.getType(),t);checkAnnotations(f.getAnnotations(),t);checkEncoded(f.getInitialValue(),t);}
  for(com.android.tools.smali.dexlib2.iface.Method m:c.getMethods()){
   String caller=FMT.getMethodDescriptor(m);forbid(m.getReturnType(),caller);for(CharSequence p:m.getParameterTypes())forbid(p.toString(),caller);checkAnnotations(m.getAnnotations(),caller);for(MethodParameter p:m.getParameters())checkAnnotations(p.getAnnotations(),caller);
   MethodImplementation body=m.getImplementation();if(body==null)continue;
   for(TryBlock<? extends ExceptionHandler> tb:body.getTryBlocks())for(ExceptionHandler h:tb.getExceptionHandlers())forbid(h.getExceptionType(),caller);
   for(Instruction op:body.getInstructions())if(op instanceof ReferenceInstruction){reference(((ReferenceInstruction)op).getReference(),caller,op.getOpcode().name,hits);if(op instanceof DualReferenceInstruction)reference(((DualReferenceInstruction)op).getReference2(),caller,op.getOpcode().name,hits);}
  }
 }
 @SuppressWarnings("unchecked") public static void apply(Object context){
  Map<String,Object> map=null,backup=null;Object wrapper=null;ClassDef origin=null;java.lang.reflect.Method setDef=null;boolean mutating=false;
  try{
   Object pc=LegacyOkHttpPrune262.patcherMethod(context.getClass(),"getPatchClasses$morphe_patcher").invoke(context);
   map=(Map<String,Object>)LegacyOkHttpPrune262.patcherMethod(pc.getClass(),"getClassMap$morphe_patcher").invoke(pc);
   Set<String> old=new TreeSet<>(),vend=new TreeSet<>();for(String n:map.keySet()){if(n.startsWith(PREFIX))old.add(n);if(n.startsWith("Le/e/a/vendor/lang3/"))vend.add(n);}
   require(old.equals(OLD)&&vend.equals(VEND),"unexpected original/vendor Commons inventory");
   wrapper=map.get(ROOT);java.lang.reflect.Method getter=wrapper.getClass().getMethod("getClassDef");setDef=wrapper.getClass().getMethod("setClassDef",ClassDef.class);
   origin=(ClassDef)getter.invoke(wrapper);require("Ljava/lang/Object;".equals(origin.getSuperclass())&&origin.getInterfaces().isEmpty(),"unexpected Commons entry hierarchy");
   com.android.tools.smali.dexlib2.iface.Method keep=null;for(com.android.tools.smali.dexlib2.iface.Method m:origin.getMethods())if(FMT.getMethodDescriptor(m).equals(ROOT+"->"+SIG)){require(keep==null,"duplicate Commons ABI");keep=m;}
   require(keep!=null&&(keep.getAccessFlags()&9)==9&&keep.getImplementation()!=null,"missing public static Commons entry");
   List<Instruction> ins=new ArrayList<>();for(Instruction x:keep.getImplementation().getInstructions())ins.add(x);
   require(ins.size()==3&&ins.get(0).getOpcode().name.startsWith("invoke-static")&&ins.get(0) instanceof ReferenceInstruction&&FMT.getMethodDescriptor((MethodReference)((ReferenceInstruction)ins.get(0)).getReference()).equals(VENDOR+"->"+SIG)&&ins.get(1).getOpcode().name.equals("move-result-object")&&ins.get(2).getOpcode().name.equals("return-object"),"Commons entry is not exact existing vendor delegation");
   ClassDef current=(ClassDef)getter.invoke(map.get(VENDOR));boolean vendorPresent=false;for(com.android.tools.smali.dexlib2.iface.Method m:current.getMethods())if(FMT.getMethodDescriptor(m).equals(VENDOR+"->"+SIG)&&(m.getAccessFlags()&9)==9)vendorPresent=true;require(vendorPresent,"missing vendor active entry");
   Set<String> external=new TreeSet<>();for(Map.Entry<String,Object> e:map.entrySet())if(!old.contains(e.getKey()))outside((ClassDef)getter.invoke(e.getValue()),external);
   require(external.equals(CALLS),"unexpected external Commons caller inventory "+external.size());
   // No old fields/clinit or unrelated methods survive. Keep the one actual delegation body verbatim.
   // The original root declares the two deleted nested CSV classes in MemberClasses.
   // Validate this system annotation exactly, and remove only the now-obsolete metadata.
   List<Annotation> retainedAnnotations=new ArrayList<>();boolean seenMembers=false;
   for(Annotation ann:origin.getAnnotations()){
    if(!"Ldalvik/annotation/MemberClasses;".equals(ann.getType())){retainedAnnotations.add(ann);continue;}
    require(!seenMembers&&ann.getVisibility()==2&&ann.getElements().size()==1,"unexpected Commons member metadata");
    seenMembers=true;AnnotationElement elem=ann.getElements().iterator().next();
    require("value".equals(elem.getName())&&elem.getValue() instanceof ArrayEncodedValue,"unexpected Commons member value");
    Set<String> members=new TreeSet<>();for(EncodedValue value:((ArrayEncodedValue)elem.getValue()).getValue()){
     require(value instanceof TypeEncodedValue,"unexpected non-class Commons member");
     require(members.add(((TypeEncodedValue)value).getValue()),"duplicate Commons member");
    }
    require(members.equals(set(ROOT.substring(0,ROOT.length()-1)+"$CsvUnescaper;",ROOT.substring(0,ROOT.length()-1)+"$CsvEscaper;")),"unexpected Commons member inventory");
   }
   require(seenMembers,"missing original Commons member metadata");
   ClassDef rep=new ImmutableClassDef(origin.getType(),origin.getAccessFlags(),origin.getSuperclass(),origin.getInterfaces(),origin.getSourceFile(),retainedAnnotations,Collections.<Field>emptyList(),Collections.singletonList(keep));
   // Audit the root as well after reducing it; never ship dangling annotations or ABI types.
   outside(rep,new TreeSet<String>());
   backup=new LinkedHashMap<>();for(String n:old)if(!n.equals(ROOT))backup.put(n,map.get(n));int before=map.size();mutating=true;setDef.invoke(wrapper,rep);require(getter.invoke(wrapper)==rep,"Commons entry replacement failed");for(String n:backup.keySet())require(map.remove(n)==backup.get(n),"Commons retirement failed "+n);require(map.size()==before-44,"Commons retirement count");
   Logger.getLogger("nicoid.LegacyCommonsClosure8").info("Removed 44 obsolete Commons classes; retained exactly one existing 3.22.0 vendor ABI delegation (19 external callers).");
  }catch(Exception|LinkageError error){
   if(mutating)try{map.putAll(backup);setDef.invoke(wrapper,origin);}catch(Exception|LinkageError restore){throw new IllegalStateException("Commons rollback failed",restore);}
   Logger.getLogger("nicoid.LegacyCommonsClosure8").warning("Retained old Commons compatibility closure: "+error.getMessage());
  }
 }
}
