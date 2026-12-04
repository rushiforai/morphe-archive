package app.nicoid.patches;
import java.io.File;
import java.util.Map;
import java.util.List;
final class LegacyOkHttpPrune262 {
 private static boolean supportedModernPatcher(String version){
  // Version is diagnostic only; probe the actual compiler ABI before mutation.
  try{
   ClassLoader loader=LegacyOkHttpPrune262.class.getClassLoader();
   Class<?> ctx=Class.forName("app.morphe.patcher.patch.BytecodePatchContext",false,loader);
   Class<?> cfg=Class.forName("app.morphe.patcher.PatcherConfig",false,loader);
   Class<?> pc=Class.forName("app.morphe.patcher.util.PatchClasses",false,loader);
   Class<?> wrapper=Class.forName("app.morphe.patcher.util.PatchClasses$ClassDefWrapper",false,loader);
   Class<?> read=Class.forName("app.morphe.patcher.dex.MultidexReadResult",false,loader);
   Class<?> memory=Class.forName("app.morphe.patcher.dex.MemoryDexFile",false,loader);
   Class<?> def=Class.forName("com.android.tools.smali.dexlib2.iface.ClassDef",false,loader);
   Class<?> dex=Class.forName("com.android.tools.smali.dexlib2.iface.DexFile",false,loader);
   Class<?> op=Class.forName("com.android.tools.smali.dexlib2.Opcodes",false,loader);
   Class<?> backed=Class.forName("com.android.tools.smali.dexlib2.dexbacked.DexBackedDexFile",false,loader);
   if(ctx.getDeclaredField("config").getType()!=cfg||
      !Map.class.isAssignableFrom(ctx.getDeclaredField("originalDexMappings").getType())||
      ctx.getDeclaredField("readResult").getType()!=read||
      ctx.getDeclaredField("originalClassCount").getType()!=int.class||
      !List.class.isAssignableFrom(ctx.getDeclaredField("extensionDexFiles").getType())||
      ctx.getDeclaredField("dexWorkingDir").getType()!=File.class||
      ctx.getDeclaredField("dexOutputDir").getType()!=File.class) return false;
   for(String n:new String[]{"originalDexMappings","readResult","originalClassCount"}){
    int modifiers=ctx.getDeclaredField(n).getModifiers();
    if(java.lang.reflect.Modifier.isFinal(modifiers)||java.lang.reflect.Modifier.isStatic(modifiers))return false;
   }
   if(ctx.getMethod("getPatchClasses$morphe_patcher").getReturnType()!=pc||
      ctx.getMethod("getDexFilesComplete$morphe_patcher").getReturnType()!=boolean.class||
      ctx.getMethod("setDexFilesComplete$morphe_patcher",boolean.class).getReturnType()!=void.class||
      cfg.getMethod("getApkFile$morphe_patcher").getReturnType()!=File.class||
      cfg.getMethod("getBytecodeEnabled$morphe_patcher").getReturnType()!=boolean.class||
      !Map.class.isAssignableFrom(pc.getMethod("getClassMap$morphe_patcher").getReturnType())||
      wrapper.getMethod("getOrdinal$morphe_patcher").getReturnType()!=int.class||
      !def.isAssignableFrom(wrapper.getMethod("getClassDef").getReturnType())||
      wrapper.getMethod("setClassDef",def).getReturnType()!=void.class||
      !List.class.isAssignableFrom(read.getMethod("getMappedFiles").getReturnType())||
      !Map.class.isAssignableFrom(read.getMethod("getEntryClassCounts").getReturnType())||
      memory.getMethod("getOriginalFile").getReturnType()!=File.class||
      memory.getMethod("getBytes").getReturnType()!=byte[].class)return false;
   ctx.getMethod("getProfileEntries$morphe_patcher");
   pc.getMethod("cancelBuildingIndexes$morphe_patcher");
   pc.getMethod("addClass$morphe_patcher",def);
   read.getConstructor(dex,Map.class,List.class);
   read.getMethod("releaseClasses");
   backed.getConstructor(op,java.nio.ByteBuffer.class);
   // Existing prepare270/commit270 checks live ownership, DEX, compiler state and rollback.
   try{cfg.getMethod("getBytecodeMode$morphe_patcher");return false;}catch(NoSuchMethodException expected){}
   return true;
  }catch(Exception|LinkageError incompatible){return false;}
 }
}
