"""Check exact applied method definitions, including stock native fields and callbacks.
Input is baksmali of the final APK and of reviewed payload-after, not a full-APK copy."""
import pathlib,re,sys
d=pathlib.Path(sys.argv[1]);expected=pathlib.Path(sys.argv[2])
def canon(s):
    # baksmali branch names are instruction offsets; compare in first-encounter order.
    labels={}
    def label(m):
        old=m.group();return labels.setdefault(old,':L'+str(len(labels)))
    lines=[]
    for l in s.splitlines():
        t=l.strip()
        if not t or t.startswith(('.line','.prologue','.local','.end local','.restart local','#')):continue
        t=re.sub(r'(?<=[\s{,]):[A-Za-z][A-Za-z0-9_]*\b',label,' '+t)[1:]
        t=re.sub(r'const-string/jumbo','const-string',t)
        t=re.sub(r',\s*',',',t)
        lines.append(t)
    return '\n'.join(lines)
def m(p,signature):
    s=p.read_text()
    x=re.search(r'^\.method[^\n]* '+re.escape(signature)+r'\n.*?^\.end method$',s,re.M|re.S)
    assert x,(p,signature)
    return canon(x.group())
methods={'com/sauzask/nicoid/NicoidVideoInfoFragment':['a(Landroid/widget/ImageView;)V'],
 'com/sauzask/nicoid/NicoidVideoInfoFragment$k':['<init>(Lcom/sauzask/nicoid/NicoidVideoInfoFragment;Landroid/graphics/Bitmap;Landroid/widget/ImageView;)V','run()V'],
 'e/e/a/VideoTabInlineController248':['queueRequest248(Le/e/a/SavedTabs227$Tab;Ljava/lang/String;Ljava/lang/String;IILe/e/a/VideoTabMenu248;ZZ)Z','cancel()V','thumbnailOwner319(Landroid/app/Activity;Ljava/lang/Object;Ljava/lang/String;ILandroid/view/View;)Z']}
n=0
for typ,sigs in methods.items():
    x=d/(typ+'.smali');y=expected/(typ+'.smali')
    for sig in sigs:
        a,b=m(x,sig),m(y,sig)
        if a!=b:
            import difflib
            print('\n'.join(difflib.unified_diff(b.splitlines(),a.splitlines(),n=2)))
            raise AssertionError((typ,sig))
        n+=1
k=d/'com/sauzask/nicoid/NicoidVideoInfoFragment$k.smali'
fields=set(re.findall(r'(?m)^\.field public ([^\n]+)',k.read_text()))
assert fields=={'a:Landroid/graphics/Bitmap;','b:Landroid/widget/ImageView;','imageKey319:Ljava/lang/String;','owner319:Ljava/lang/ref/WeakReference;'},fields
print("Actual native stock field inventory and changed method bodies verified:",n)
