from pathlib import Path
import re

def once(s,a,b):
    if s.count(a)!=1: raise ValueError('anchor mismatch: '+a)
    return s.replace(a,b,1)

def method(s,name,fn):
    m=re.search(r'(?ms)^\.method [^\n]*'+re.escape(name)+r'\n.*?^\.end method$',s)
    if not m:raise ValueError('method anchor '+name)
    return s[:m.start()]+fn(m.group())+s[m.end():]

def change(root):
    p=root/'SettingsDisplay216$Listener.smali'
    s=p.read_text()
    s=once(s,'.field private deferredForLayout:Z','.field private deferredForLayout:Z\n\n.field private refreshPending:Z\n\n.field private closed:Z')
    owner='Le/e/a/SettingsDisplay216$Listener;'
    s=method(s,'close(Landroid/content/SharedPreferences;)V',lambda b:once(b,'    .registers 3','''    .registers 3

    const/4 v0, 0x1
    iput-boolean v0, p0, '''+owner+'''->closed:Z
    const/4 v0, 0x0
    iput-boolean v0, p0, '''+owner+'''->refreshPending:Z'''))
    def run(b):
        b=once(b,'    .registers 4','''    .registers 4

    const/4 v0, 0x0
    iput-boolean v0, p0, '''+owner+'''->refreshPending:Z
    iget-boolean v0, p0, '''+owner+'''->closed:Z
    if-nez v0, :goto_15''')
        return b
    s=method(s,'lambda$onSharedPreferenceChanged$0$e-e-a-SettingsDisplay216$Listener(Landroid/content/SharedPreferences;)V',run)
    s=method(s,'onPreDraw()Z',lambda b:once(b,'    .registers 8','''    .registers 8

    iget-boolean v0, p0, '''+owner+'''->closed:Z
    if-eqz v0, :active
    const/4 v0, 0x1
    return v0
    :active'''))
    def notify(b):
        b=once(b,'    .registers 4','''    .registers 4

    iget-boolean v0, p0, '''+owner+'''->closed:Z
    if-nez v0, :done
    iget-boolean v0, p0, '''+owner+'''->refreshPending:Z
    if-nez v0, :done
    const/4 v0, 0x1
    iput-boolean v0, p0, '''+owner+'''->refreshPending:Z''')
        return once(b,'    invoke-virtual {p2, v0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z','''    invoke-virtual {p2, v0}, Landroid/os/Handler;->post(Ljava/lang/Runnable;)Z
    move-result v0
    if-nez v0, :done
    iput-boolean v0, p0, '''+owner+'''->refreshPending:Z
    :done''')
    s=method(s,'onSharedPreferenceChanged(Landroid/content/SharedPreferences;Ljava/lang/String;)V',notify)
    p.write_text(s)
    p=root/'PageGlass257.smali';s=p.read_text()
    s=method(s,'allowed(Landroid/view/View;)Z',lambda b:once(b,'    invoke-virtual {p0}, Landroid/view/View;->isHardwareAccelerated()Z','''    invoke-virtual {p0}, Landroid/view/View;->isShown()Z

    move-result v1

    if-eqz v1, :cond_41

    invoke-virtual {p0}, Landroid/view/View;->isHardwareAccelerated()Z'''))
    # A cached source can be reparented after a tab/window change. Never draw
    # a frame from a different root; invalidate the cached band to re-resolve.
    s=method(s,'band(Landroid/view/View;Landroid/graphics/Canvas;Landroid/graphics/RectF;FI)V',lambda b:once(b,'    if-eqz v9, :cond_200\n\n    invoke-virtual {v11, v8}, Landroid/view/View;->getTag(I)Ljava/lang/Object;','''    if-eqz v9, :cond_200

    invoke-virtual {v0}, Landroid/view/View;->getRootView()Landroid/view/View;
    move-result-object v9
    invoke-virtual {v11}, Landroid/view/View;->getRootView()Landroid/view/View;
    move-result-object v10
    if-eq v9, v10, :same_root
    invoke-virtual {v5}, Le/e/a/PageGlass257$Band;->releaseBand()V
    const-wide/16 v9, 0x0
    iput-wide v9, v5, Le/e/a/PageGlass257$Band;->lastDraw:J
    return-void
    :same_root
    invoke-virtual {v11, v8}, Landroid/view/View;->getTag(I)Ljava/lang/Object;'''))
    def frame(b):
        return once(b,'    :cond_8\n    const v0, 0x7e025762','''    :cond_8
    if-eqz p1, :wrong_root
    invoke-virtual {p0}, Landroid/view/View;->getRootView()Landroid/view/View;
    move-result-object v2
    invoke-virtual {p1}, Landroid/view/View;->getRootView()Landroid/view/View;
    move-result-object v3
    if-eq v2, v3, :root_ok
    :wrong_root
    return-object v1
    :root_ok
    const v0, 0x7e025762''')
    s=method(s,'frame(Landroid/view/View;Landroid/view/View;JZ)Le/e/a/PageGlass257$Frame;',frame)
    p.write_text(s)
    p=root/'InfoSplitGlass265.smali';s=p.read_text()
    s=once(s,'    invoke-static {v1, v4}, Le/e/a/InfoSplitLayout265$Chevron;->state(Landroid/view/View;Landroid/widget/PopupWindow;)V','''    invoke-static {v1, v4}, Le/e/a/InfoSplitLayout265$Chevron;->state(Landroid/view/View;Landroid/widget/PopupWindow;)V

    invoke-static {v15}, Le/e/a/InfoSplitGlass265;->revealRows(Landroid/view/View;)V''')
    s+='''
.method private static revealRows(Landroid/view/View;)V
    .registers 4
    invoke-static {p0}, Le/e/a/ExpressiveMotion264;->startEnabled(Landroid/view/View;)Z
    move-result v0
    if-eqz v0, :done
    invoke-virtual {p0}, Landroid/view/View;->animate()Landroid/view/ViewPropertyAnimator;
    move-result-object v0
    invoke-virtual {v0}, Landroid/view/ViewPropertyAnimator;->cancel()V
    const v1, 0x3f6147ae    # 0.88f
    invoke-virtual {p0, v1}, Landroid/view/View;->setAlpha(F)V
    const/high16 v1, 0x3f800000    # 1.0f
    invoke-virtual {v0, v1}, Landroid/view/ViewPropertyAnimator;->alpha(F)Landroid/view/ViewPropertyAnimator;
    const-wide/16 v1, 0xa0
    invoke-virtual {v0, v1, v2}, Landroid/view/ViewPropertyAnimator;->setDuration(J)Landroid/view/ViewPropertyAnimator;
    invoke-static {}, Le/e/a/ExpressiveMotion264;->fastEffects()Landroid/view/animation/Interpolator;
    move-result-object v1
    invoke-virtual {v0, v1}, Landroid/view/ViewPropertyAnimator;->setInterpolator(Landroid/animation/TimeInterpolator;)Landroid/view/ViewPropertyAnimator;
    invoke-virtual {v0}, Landroid/view/ViewPropertyAnimator;->start()V
    :done
    return-void
.end method
'''
    p.write_text(s)
    p=root/'PatchVersion237.smali';p.write_text(once(p.read_text(),'const-string v0, "2.6.5-dev.3"','const-string v0, "2.6.5-dev.4"'))

def root_change(p):
    s=p.read_text()
    def attach(b):
        b=once(b,'    .registers 2','    .registers 4')
        return once(b,'    return-void','''    new-instance v0, Lapp/nicoid/patches/NicoidModPatchKt$nicoidModPatch$lambda$0$$inlined$extendWith$2;
    const-class v1, Lapp/nicoid/patches/MaterialPilotExtension;
    invoke-virtual {v1}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;
    move-result-object v1
    const-string v2, "nicoid/helpers-stable.mpe"
    invoke-direct {v0, v1, v2}, Lapp/nicoid/patches/NicoidModPatchKt$nicoidModPatch$lambda$0$$inlined$extendWith$2;-><init>(Ljava/lang/ClassLoader;Ljava/lang/String;)V
    invoke-virtual {p0, v0}, Lapp/morphe/patcher/patch/BytecodePatchBuilder;->extendWith(Ljava/util/function/Supplier;)Lapp/morphe/patcher/patch/BytecodePatchBuilder;
    return-void''')
    p.write_text(method(s,'attach(Lapp/morphe/patcher/patch/BytecodePatchBuilder;)V',attach))
