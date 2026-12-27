"""Execute the selected native disk-decode basic blocks on a JVM, not a device.

Usage: PYTHONPATH=<enjarify> python3 cache_stream.py <MPP> <tool-cache> before|after
Uses the actual post-open instructions/exception table, not a Java rewrite.
The outer cache-open/dispatch is excluded; decode/close success, null and
exceptions are injected. New registers, branches or unrecognised shape fail.
"""
import os, re, subprocess, sys, tempfile, zipfile
from pathlib import Path
from enjarify.parsedex import DexFile
from enjarify.jvm import writeclass
from enjarify.jvm.optimization import options
bundle,cache=map(Path,sys.argv[1:3]);stage=sys.argv[3];assert stage in ("before","after")
cls="com/sauzask/nicoid/NicoidVideoInfoFragment"
vm=["java","-XX:-UsePerfData","-XX:ActiveProcessorCount=1","-Xmx350m"]
cp=os.pathsep.join(str(f) for f in sorted((cache/"new").glob("*.jar")))
def run(*args):subprocess.run(list(args),check=True)
with tempfile.TemporaryDirectory() as t:
 w=Path(t);dis=w/"dis";data=w/"native.dex"
 with zipfile.ZipFile(bundle) as z:data.write_bytes(z.read("nicoid/method-delta.dex"))
 run(*vm,"-cp",cp,"com.android.tools.smali.baksmali.Main","d","-a","28","-j","1","--classes","L"+cls+";",str(data),"-o",str(dis))
 src=(dis/(cls+".smali")).read_text(); method=src.split(".method public final a(Landroid/widget/ImageView;)V")[1].split(".end method")[0]
 marker="invoke-direct {v0, v2}, Le/e/a/CacheInputStream;-><init>(Ljava/io/File;)V"
 assert method.count(marker)==1
 lines=method.split(marker)[1].splitlines()
 cutoff=next(i for i,l in enumerate(lines) if re.search(r'if-eqz v1, :cond_',l))
 body="\n".join(lines[:cutoff])+"\n"
 # First catch starts in the stock setup code preceding the constructed stream.
 first=re.search(r'\.catch Ljava/lang/Exception; \{(:try_start_\w+) \.\. :try_end_\w+\}',body).group(1)
 assert not re.search('^\\s*'+re.escape(first)+'$',body,re.M),first
 srcdir=w/"asm";srcdir.mkdir()
 (srcdir/"LocalDecode.smali").write_text(".class public LLocalDecode;\n.super Ljava/lang/Object;\n.method public static read(Ljava/io/InputStream;)Landroid/graphics/Bitmap;\n.registers 6\nmove-object v0, p0\nconst/4 v1, 0x0\n"+ first+"\n nop\n"+body+" return-object v1\n.end method\n")
 dex=w/"one.dex";run(*vm,"-cp",cp,"com.android.tools.smali.smali.Main","a","-a","28",str(srcdir),"-o",str(dex))
 target=w/"classes";target.mkdir()
 cs=DexFile(dex.read_bytes()).classes; assert len(cs)==1
 (target/"LocalDecode.class").write_bytes(writeclass.toClassFile(cs[0],options.ALL))
 js=w/"src";a=js/"android/graphics";a.mkdir(parents=True)
 (a/"Bitmap.java").write_text("package android.graphics; public class Bitmap {}")
 (a/"BitmapFactory.java").write_text("""package android.graphics;
 public class BitmapFactory{ public static Throwable error;public static Bitmap output;
 public static Bitmap decodeStream(java.io.InputStream in) throws Throwable {if(error!=null)throw error;return output;}}""")
 java=Path(__file__).with_name("StreamProbe.java")
 run(*vm,"-jar",str(cache/"deps/ecj.jar"),"-17","-nowarn","-proc:none","-cp",str(target),"-d",str(target),str(a/"Bitmap.java"),str(a/"BitmapFactory.java"),str(java))
 run(*vm,"-Xverify:all","-cp",str(target),"StreamProbe",stage)
