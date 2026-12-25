import os,sys, pathlib as P, zipfile as Z, subprocess as S, json, re, hashlib
D=P.Path(sys.argv[1]);tools=P.Path(sys.argv[2]);sdk=P.Path(sys.argv[3]);fs=sys.argv[4:] or ['linear','progress','switch','checkbox']
R8=tools/'deps/r8.jar';ECJ=tools/'deps/ecj.jar'
# Recovered dev22/dev23 rules plus minimal actual direct API for independent dev44 roots.
KEEP={
'linear':'''-keep class com.google.android.material.progressindicator.LinearProgressIndicator {
public <init>(android.content.Context);
public void setIndicatorDirection(int);
public void setTrackStopIndicatorSize(int);
}
-keep class com.google.android.material.progressindicator.BaseProgressIndicator {
public void setIndicatorColor(int[]);
public void setTrackColor(int);
public void setTrackThickness(int);
public void setProgressCompat(int,boolean);
}''',
'progress':'''-keep class com.google.android.material.progressindicator.CircularProgressIndicator {
    public <init>(android.content.Context);
    public void setIndicatorSize(int);
    public void setIndicatorInset(int);
    public void setTrackThickness(int);
}
-keep class com.google.android.material.progressindicator.BaseProgressIndicator {
    public void setIndicatorColor(int[]);
    public void setTrackColor(int);
    public void setTrackThickness(int);
}''',
'switch':'''-keep class com.google.android.material.materialswitch.MaterialSwitch {
    public <init>(android.content.Context);
    public void setThumbTintList(android.content.res.ColorStateList);
    public void setTrackTintList(android.content.res.ColorStateList);
    public void setTrackDecorationTintList(android.content.res.ColorStateList);
}
-keepclassmembers,allowoptimization class androidx.appcompat.widget.SwitchCompat {
    public android.graphics.drawable.Drawable getThumbDrawable();
    public android.graphics.drawable.Drawable getTrackDrawable();
}''',
'checkbox':'''-keep class com.google.android.material.checkbox.MaterialCheckBox {
    public <init>(android.content.Context);
    public android.graphics.drawable.Drawable getButtonIconDrawable();
    public void setButtonIconTintList(android.content.res.ColorStateList);
    public void setButtonTintList(android.content.res.ColorStateList);
}''',
'probe-pure':'''-keep class androidx.core.graphics.ColorUtils {
 public static int XYZToColor(double,double,double);
 public static int compositeColors(int,int);
 public static int setAlphaComponent(int,int);
}
-keep class androidx.collection.internal.ContainerHelpersKt {
 public static final int[] EMPTY_INTS;
 public static final java.lang.Object[] EMPTY_OBJECTS;
 public static int binarySearch(int[],int,int);
 public static int binarySearch(long[],int,long);
}'''
}
if not (D/'linked-r.jar').exists():
 classes=D/'r-classes';classes.mkdir(exist_ok=True)
 params=['java','-XX:ActiveProcessorCount=2','-Xmx350m','-jar',str(ECJ),'-1.8','-proc:none','-nowarn','-classpath',str(sdk),'-d',str(classes)]+[str(f) for f in sorted((D/'r-src').rglob('*.java'))]
 S.run(params,check=True)
 with Z.ZipFile(D/'linked-r.jar','w',Z.ZIP_DEFLATED)as z:
  for f in sorted(classes.rglob('*.class')):
   x=Z.ZipInfo(f.relative_to(classes).as_posix(),(2026,12,24,0,0,0));x.compress_type=Z.ZIP_DEFLATED;z.writestr(x,f.read_bytes())
cp=str(tools/'new'/'*')
for fam in fs:
 o=D.parent/fam;o.mkdir(exist_ok=True);dex=o/'dex';dex.mkdir(exist_ok=True)
 k=o/'keep.pg';k.write_text(KEEP[fam]+'\n-dontobfuscate\n-printmapping '+str(o.resolve()/'mapping.txt')+'\n-printusage '+str(o.resolve()/'usage.txt')+'\n')
 thin=(o/'thin.jar').exists() and os.environ.get('MATERIAL_THIN')=='1'
 cmd=['java','-XX:ActiveProcessorCount=1' if thin else '-XX:ActiveProcessorCount=2','-XX:+UseSerialGC','-Xmx'+os.environ.get('MATERIAL_HEAP','420m') if thin else '-Xmx640m','-cp',str(R8),'com.android.tools.r8.R8','--release','--no-data-resources','--thread-count','1' if thin else '2','--min-api','24','--lib',str(sdk),'--pg-conf',str(k),'--output',str(dex)]+([str(o/'thin.jar')] if thin else [str(D/'linked-r.jar'),str(D/'program.jar')])
 with (o/'r8.log').open('w') as f:r=S.run(cmd,stdout=f,stderr=S.STDOUT)
 if r.returncode:
  print('FAIL R8',fam,r.returncode,flush=True);continue
 for x in sorted(dex.glob('classes*.dex')):
  S.run(['java','-XX:ActiveProcessorCount=2','-Xmx240m','-cp',cp,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--sequential-labels',str(x),'-o',str(o/'unrelocated')],check=True)
 print('R8 PASS',fam,len(list((o/'unrelocated').rglob('*.smali'))),'classes',flush=True)
