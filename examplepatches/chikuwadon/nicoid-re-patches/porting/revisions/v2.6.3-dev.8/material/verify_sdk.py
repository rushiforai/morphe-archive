"""Review new framework API callsites against their actual prior/new DEX,
including minor SDK_INT_FULL thresholds. No runtime-device claim."""
import pathlib as P,xml.etree.ElementTree as E,re,collections as C,sys
base,new,xml,out=map(P.Path,sys.argv[1:5]);db={c.get('name'):c for c in E.parse(xml).getroot().findall('class')}
def need(c,m):
 if not c:raise ValueError(m)
def resolve(c,r,k):
 q=[c];s=set()
 while q:
  n=q.pop()
  if n in s:continue
  s.add(n);x=db.get(n)
  if x is None:continue
  for e in x.findall(k):
   if e.get('name')==r:return e.get('since',x.get('since','1'))
  q += [e.get('name') for e in x.findall('extends')+x.findall('implements')]
 return None
outrows=[]
known={
'29':{'Landroid/graphics/Typeface$CustomFallbackBuilder;->setSystemFallback(Ljava/lang/String;)Landroid/graphics/Typeface$CustomFallbackBuilder;'},
'26':{'Landroid/widget/TextView;->getFontVariationSettings()Ljava/lang/String;'},
'30':{'Landroid/os/ext/SdkExtensions;->getExtensionVersion(I)I'},
'31':{'Landroid/graphics/fonts/Font$Builder;-><init>(Landroid/graphics/fonts/Font;)V','Landroid/graphics/text/PositionedGlyphs;->getFont(I)Landroid/graphics/fonts/Font;','Landroid/graphics/text/PositionedGlyphs;->glyphCount()I','Landroid/graphics/text/TextRunShaper;->shapeTextRun(Ljava/lang/CharSequence;IIIIFFZLandroid/graphics/Paint;)Landroid/graphics/text/PositionedGlyphs;'},
'36':{'Landroid/os/Build$VERSION;->SDK_INT_FULL:I','Landroid/view/View;->getSupplementalDescription()Ljava/lang/CharSequence;','Landroid/view/accessibility/AccessibilityNodeInfo;->getChecked()I','Landroid/view/accessibility/AccessibilityNodeInfo;->getExpandedState()I','Landroid/view/accessibility/AccessibilityNodeInfo;->getSupplementalDescription()Ljava/lang/CharSequence;','Landroid/view/accessibility/AccessibilityNodeInfo;->isFieldRequired()Z','Landroid/view/accessibility/AccessibilityNodeInfo;->setSupplementalDescription(Ljava/lang/CharSequence;)V'},
'36.1':{'Landroid/view/accessibility/AccessibilityNodeInfo$AccessibilityAction;->ACTION_SET_EXTENDED_SELECTION:Landroid/view/accessibility/AccessibilityNodeInfo$AccessibilityAction;'}}
def calls(d):
 r=C.defaultdict(set)
 for f in d.rglob('*.smali'):
  for c,s in re.findall(r'\b(Landroid/[^;]+;)->([^\s,{}]+)',f.read_text()):r[c,s].add(f.relative_to(d).as_posix())
 return r
for fam in ('linear','progress','switch','checkbox'):
 p=P.Path('nicoid/re/material'+fam+'/isolated');o,n=calls(base/p),calls(new/p);delta=set(n)-set(o);high=[]
 for c,s in sorted(delta):
  v=resolve(c[1:-1],s.split(':')[0]if ':'in s else s,'method'if '('in s else 'field')
  if not v or int(v.split('.')[0])<=24:continue
  target=c+'->'+s;need(target in known.get(v,set()),'unreviewed new high API '+fam+' '+v+' '+target)
  high.append((v,target));outrows.append([fam,v,target,';'.join(sorted(n[c,s]))])
 print(fam,'new framework members',len(delta),'new API>24 members',len(high))
 if fam in ('linear','progress'):need(not high,'unexpected high API '+fam)
 else:
  d=new/p;tf=(d/'androidx/core/graphics/TypefaceCompat.smali').read_text()
  # Selection of official 31 implementation and explicit 31 branch of
  # createFromResourcesFamilyXml (font builder/shaper code); only 31 impl
  # or that branch calls the new shapeTextRun helper.
  need(re.search(r'(?s)sget (v\d+), Landroid/os/Build\$VERSION;->SDK_INT:I.*?const/16 (v\d+), 0x1f\s+.*?if-lt \1, \2, :cond_\w+.*?new-instance .*TypefaceCompatApi31Impl;',tf),'Typeface SDK31 dispatch')
  need(re.search(r'(?s)\.method public static createFromResourcesFamilyXml.*?sget (v\d+), Landroid/os/Build\$VERSION;->SDK_INT:I\s+const/16 (v\d+), 0x1f\s+if-lt \1, \2, :cond_\w+.*?TypefaceCompat\$0;->m\(Landroid/graphics/fonts/Font;\)',tf),'Typeface font builder 31 branch')
  need(tf.count('->guessPrimaryFont(')==1 and 'if-lt' in tf,'unreviewed Typeface caller')
  th=(d/'androidx/appcompat/widget/AppCompatTextHelper.smali').read_text();need(re.search(r'(?s)sget (v\d+), Landroid/os/Build\$VERSION;->SDK_INT:I.*?const/16 (v\d+), 0x1a.*?if-lt \1, \2, :cond_\w+.*?Api26Impl;->getFontVariationSettings',th),'TextView SDK26 guard')
  if fam=='switch':
   ac=(d/'androidx/core/view/accessibility/AccessibilityNodeInfoCompat$AccessibilityActionCompat.smali').read_text()
   need(re.search(r'(?s)const/16 v1, 0x24\s+if-lt v3, v1, :cond_f.*?AccessibilityActionCompat\$4;->m\(\)I.*?const v1, 0x36ee81\s+if-lt v3, v1, :cond_f.*?AccessibilityActionCompat\$5;->m\(',ac),'SDK_FULL36.1 guard')
   bc=(d/'androidx/core/os/BuildCompat.smali').read_text();need(re.search(r'(?s)sget v0, Landroid/os/Build\$VERSION;->SDK_INT:I.*?const/16 v1, 0x1e.*?if-lt v0, v1, :cond_0.*?Api30Impl;->getExtensionVersion',bc),'SDK30 guard')
   for f in ['androidx/core/view/AccessibilityDelegateCompat$AccessibilityDelegateAdapter.smali','androidx/collection/internal/LruHashMap.smali']:
    s=(d/f).read_text();need('0x24'in s and 'SDK_INT:I'in s and 'ViewCompat$Api36Impl;->'in s and re.search(r'(?s)const/16 v\d+, 0x24.*?if-lt v\d+, v\d+, :cond_\w+.*?ViewCompat\$Api36Impl;->',s),'API36 accessibility guard '+f)
out.write_text('family\tsince\ttarget\tactual owner\n'+''.join('\t'.join(r)+'\n'for r in outrows));print('PASS reviewed guarded high-API delta',len(outrows))
