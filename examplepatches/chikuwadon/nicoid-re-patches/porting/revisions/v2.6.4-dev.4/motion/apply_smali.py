"""Overlay exactly the immutable dev.3 helper classes, not a historical Java snapshot."""
from pathlib import Path
import sys, re, shutil, hashlib
H=Path(__file__).resolve().parent
R=Path(sys.argv[1])
D=R/'e/e/a'
P={'FabMenuMotionD4':'a6d5e10fbecc4a6991c297b99081207afb9c646edadba8726a4ea0959b39d184','FlatUi191':'90992cc914aa3358504e00d2d84865760647e65d2fcf9cb0da4a259e44635867','PlaylistMenu262':'778c2b4bcad3b2209880a82d25c9ba64aec71cc3e079f540fbe8cf0cecc4a487','PlaylistMenu262$Fab':'a4700b21c715c581de574f51d271e66ae3edc2d585cf96d42a2b9427acc6b7b9','TabMotion241':'ac5460c8e641c3453079cc2f4ebf566cb5bd8b8292bb7c9eadaab1ed3c09f3e5'}
def once(t,a,b):
    if t.count(a)!=1:raise ValueError(f'unexpected anchor {a[:100]} count={t.count(a)}')
    return t.replace(a,b)
def method(t,sig,fn):
    i=re.search(r'^\.method (?:[^\n]* )?'+re.escape(sig)+r'\n',t,re.M)
    if not i:raise ValueError(sig)
    e=t.index('.end method',i.end())+11
    return t[:i.start()]+fn(t[i.start():e])+t[e:]
def body(src,code):
    return src.split('\n',1)[0]+'\n'+code.strip('\n')+'\n.end method'
def put(n,f):
    path=D/(n+'.smali')
    if hashlib.sha256(path.read_bytes()).hexdigest()!=P[n]:raise ValueError('incorrect dev.3 class '+n)
    path.write_text(f(path.read_text()))
F='Le/e/a/FabMenuMotionD4;'; S='Le/e/a/ExpressiveMotion264;'; T='Le/e/a/ExpressiveMotion264$Track;'; A='Landroid/animation/ValueAnimator;'; V='Landroid/view/View;'; B='Le/e/a/PlaylistMenu262$Fab;'
def fab(t):
    t=once(t,'.field closing:Z','.field closing:Z\n\n.field claimed264:Z\n\n.field final track264:'+T)
    t=method(t,'<init>(Landroid/view/View;ILandroid/view/View;)V',lambda m:once(m,'    .line 12',f'''    new-instance v0, {T}
    invoke-direct {{v0}}, {T}-><init>()V
    iput-object v0, p0, {F}->track264:{T}

    .line 12'''))
    t=method(t,'enabled()Z',lambda m:body(m,f'''    .locals 1
    iget-object v0, p0, {F}->anchor:{V}
    invoke-static {{v0}}, {S}->enabled({V})Z
    move-result v0
    return v0'''))
    t=method(t,'claim()Z',lambda m:once(m,'    invoke-virtual {p0}, '+F+'->dismiss()V','    const/4 v0, 0x1\n    iput-boolean v0, p0, '+F+'->claimed264:Z\n    invoke-virtual {p0}, '+F+'->dismiss()V'))
    t=method(t,'dismiss()V',lambda m:once(m,'    :cond_1b\n    const/4 v0, 0x0','    :cond_1b\n    const/4 v0, 0x0\n    invoke-virtual {p0,v0},Landroid/widget/PopupWindow;->setTouchable(Z)V\n    invoke-virtual {p0,v0},Landroid/widget/PopupWindow;->setFocusable(Z)V\n    invoke-virtual {p0},Landroid/widget/PopupWindow;->update()V'))
    t=method(t,'animateTo(F)V',lambda m:body(m,f'''    .locals 4
    invoke-virtual {{p0}}, {F}->stop()V
    invoke-virtual {{p0}}, {F}->enabled()Z
    move-result v0
    if-eqz v0, :immediate
    iget-object v0, p0, {F}->track264:{T}
    invoke-virtual {{v0,p1}}, {T}->to(F)V
    const/4 v1, 0x2
    new-array v0, v1, [F
    const/4 v1, 0x1
    const/high16 v2, 0x3f800000
    aput v2, v0, v1
    invoke-static {{v0}}, {A}->ofFloat([F){A}
    move-result-object v0
    iput-object v0, p0, {F}->animation:{A}
    const-wide/16 v1, 360
    invoke-virtual {{v0,v1,v2}}, {A}->setDuration(J){A}
    const/4 v1, 0x0
    invoke-virtual {{v0,v1}}, {A}->setInterpolator(Landroid/animation/TimeInterpolator;)V
    invoke-virtual {{v0,p0}}, {A}->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V
    new-instance v1, Le/e/a/FabMenuMotionD4$1;
    invoke-direct {{v1,p0,p1}}, Le/e/a/FabMenuMotionD4$1;-><init>({F}F)V
    invoke-virtual {{v0,v1}}, {A}->addListener(Landroid/animation/Animator$AnimatorListener;)V
    invoke-virtual {{v0}}, {A}->start()V
    return-void
    :immediate
    invoke-virtual {{p0,p1}}, {F}->frame(F)V
    const/4 v0, 0
    cmpl-float v0,p1,v0
    if-nez v0,:return
    invoke-virtual {{p0}}, {F}->finish()V
    :return
    return-void'''))
    old=re.search(r'^\.method frame\(F\)V.*?^\.end method',t,re.M|re.S)[0]
    render=old.replace(' frame(F)V',' render264(FF)V').replace('.registers 5','.locals 3').replace('{v0, p1}, Landroid/view/View;->setAlpha','{v0, p2}, Landroid/view/View;->setAlpha').replace('iput p1, v0, Le/e/a/PlaylistMenu262$Fab;->reveal:F','invoke-virtual {v0, p1}, Le/e/a/PlaylistMenu262$Fab;->morph264(F)V')
    t=once(t,old,body(old,f'''    .locals 1
    iget-object v0,p0,{F}->track264:{T}
    invoke-virtual {{v0,p1}},{T}->snap(F)V
    invoke-virtual {{p0,p1,p1}},{F}->render264(FF)V
    return-void''')+'\n\n'+render)
    t=method(t,'onAnimationUpdate(Landroid/animation/ValueAnimator;)V',lambda m:body(m,f'''    .locals 3
    iget-object v0,p0,{F}->animation:{A}
    if-ne v0,p1,:return
    iget-object v0,p0,{F}->anchor:{V}
    invoke-static {{v0}},{S}->visible({V})Z
    move-result v0
    if-nez v0,:shown
    invoke-virtual {{p0}},{F}->finish()V
    return-void
    :shown
    invoke-virtual {{p1}},{A}->getAnimatedFraction()F
    move-result v1
    iget-object v0,p0,{F}->track264:{T}
    invoke-virtual {{v0,v1}},{T}->step(F)V
    iget v1,v0,{T}->x:F
    iget v2,v0,{T}->opacity:F
    invoke-virtual {{p0,v1,v2}},{F}->render264(FF)V
    :return
    return-void'''))
    return t+f'''
.method static toggle264(Landroid/widget/PopupWindow;)V
    .locals 2
    instance-of v0, p0, {F}
    if-eqz v0,:dismiss
    move-object v1,p0
    check-cast v1,{F}
    iget-boolean v0,v1,{F}->closing:Z
    if-eqz v0,:dismiss
    iget-boolean v0,v1,{F}->done:Z
    if-nez v0,:done
    iget-boolean v0,v1,{F}->claimed264:Z
    if-nez v0,:done
    const/4 v0,0
    iput-boolean v0,v1,{F}->closing:Z
    const/4 v0,1
    invoke-virtual {{v1,v0}},Landroid/widget/PopupWindow;->setTouchable(Z)V
    invoke-virtual {{v1,v0}},Landroid/widget/PopupWindow;->setFocusable(Z)V
    invoke-virtual {{v1}},Landroid/widget/PopupWindow;->update()V
    invoke-virtual {{v1}},{F}->enter()V
    return-void
    :dismiss
    invoke-virtual {{p0}},Landroid/widget/PopupWindow;->dismiss()V
    :done
    return-void
.end method
'''
put('FabMenuMotionD4',fab)
put('PlaylistMenu262',lambda t:method(t,'show(Le/e/a/LocalPlaylists$Page;Landroid/view/View;)V',lambda m:once(m,'invoke-virtual {v0}, Landroid/widget/PopupWindow;->dismiss()V','invoke-static {v0}, '+F+'->toggle264(Landroid/widget/PopupWindow;)V')))
def shape(t):
    t=once(t,'.field expanded:Z','.field expanded:Z\n\n.field face264:Landroid/graphics/drawable/GradientDrawable;\n\n.field base264:F\n\n.field travel264:F\n\n.field radius264:F')
    sig='<init>(Landroid/content/Context;)V'
    def ctor(m):
        a='    move-result-object p1\n\n    invoke-virtual {p0, p1}, '+B+'->setBackground'
        # Capture the FAB's own single solid RippleDrawable content, never an arbitrary replacement.
        return once(m,a,f'''    move-result-object p1
    instance-of v2,p1,Landroid/graphics/drawable/RippleDrawable;
    if-eqz v2,:shape_ready
    move-object v2,p1
    check-cast v2,Landroid/graphics/drawable/RippleDrawable;
    const/4 v3,0
    invoke-virtual {{v2,v3}},Landroid/graphics/drawable/RippleDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;
    move-result-object v2
    instance-of v3,v2,Landroid/graphics/drawable/GradientDrawable;
    if-eqz v3,:shape_ready
    check-cast v2,Landroid/graphics/drawable/GradientDrawable;
    iput-object v2,p0,{B}->face264:Landroid/graphics/drawable/GradientDrawable;
    invoke-virtual {{p0}},{V}->getContext()Landroid/content/Context;
    move-result-object v2
    const/16 v3,16
    invoke-static {{v2,v3}},Le/e/a/PlaylistMenu262;->dp(Landroid/content/Context;I)I
    move-result v3
    int-to-float v3,v3
    iput v3,p0,{B}->base264:F
    iput v3,p0,{B}->radius264:F
    const/16 v3,8
    invoke-static {{v2,v3}},Le/e/a/PlaylistMenu262;->dp(Landroid/content/Context;I)I
    move-result v3
    int-to-float v3,v3
    iput v3,p0,{B}->travel264:F
    :shape_ready
    invoke-virtual {{p0, p1}}, {B}->setBackground''')
    return method(t,sig,ctor)+f'''
.method morph264(F)V
    .locals 4
    iput p1,p0,{B}->reveal:F
    iget-object v0,p0,{B}->face264:Landroid/graphics/drawable/GradientDrawable;
    if-eqz v0,:done
    iget v1,p0,{B}->base264:F
    iget v2,p0,{B}->travel264:F
    mul-float/2addr p1,v2
    add-float/2addr v1,p1
    iget v2,p0,{B}->radius264:F
    cmpl-float v3,v1,v2
    if-eqz v3,:done
    iput v1,p0,{B}->radius264:F
    invoke-virtual {{v0,v1}},Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V
    :done
    return-void
.end method
'''
put('PlaylistMenu262$Fab',shape)
def dialog(t):
    win='window(Landroid/app/Dialog;)V'
    t=method(t,win,lambda m:body(m,'''    .locals 1
    invoke-static {p0}, Le/e/a/FlatUi191;->window233Base(Landroid/app/Dialog;)V
    invoke-static {p0}, Le/e/a/UiDialogs;->glassManagesAnimation18(Landroid/app/Dialog;)Z
    move-result v0
    invoke-static {p0,v0},Le/e/a/DialogEntrance264;->start(Landroid/app/Dialog;Z)V
    return-void'''))
    def entry(m):
        m=once(m,'const/16 v2, 0xb4','const/16 v2, 420')
        m=once(m,'const/4 v3, 0x1','const/4 v3, 0x0')
        for v,ty,role in [('v3','AlphaAnimation','effects'),('v6','ScaleAnimation','spatial')]:
            a=f'    invoke-virtual {{v2, {v}}}, Landroid/view/animation/AnimationSet;->addAnimation'
            m=once(m,a,f'''    invoke-static {{}}, {S}->{role}()Landroid/view/animation/Interpolator;
    move-result-object v4
    invoke-virtual {{{v},v4}},Landroid/view/animation/{ty};->setInterpolator(Landroid/view/animation/Interpolator;)V
'''+a)
        a=m.index('    new-instance v1, Landroid/view/animation/DecelerateInterpolator;'); b=m.index('    const/4 v1, 0x0',a)
        return m[:a]+m[b:]
    t=method(t,'dialog233(Landroid/app/Dialog;)V',entry)
    for sig in ['scale233(Landroid/content/Context;)F','dialogExit240(Landroid/app/Dialog;)V']:
        t=method(t,sig,lambda m:once(m,'Landroid/animation/ValueAnimator;->areAnimatorsEnabled()Z',S+'->systemEnabled()Z'))
    return t
put('FlatUi191',dialog)
def tab(t):
    t=method(t,'enabled()Z',lambda m:once(m,'Landroid/animation/ValueAnimator;->areAnimatorsEnabled()Z',S+'->systemEnabled()Z'))
    def indicator(m):
        m=once(m,'const-wide/16 v2, 0xb4','const-wide/16 v2, 420')
        a=m.index('    new-instance v2, Landroid/view/animation/DecelerateInterpolator;');b=m.index('    invoke-virtual {v1, v2}, Landroid/animation/ValueAnimator;->setInterpolator',a)
        m=m[:a]+f'    invoke-static {{}}, {S}->indicator()Landroid/view/animation/Interpolator;\n    move-result-object v2\n\n'+m[b:]
        return once(m,'    invoke-static {}, Le/e/a/TabMotion241;->enabled()Z',f'    iget-object v1,p0,Le/e/a/TabMotion241;->bar:Landroid/view/ViewGroup;\n    invoke-static {{v1}},{S}->enabled({V})Z')
    t=method(t,'onPreDraw()Z',indicator)
    def update(m):
        m=once(m,'    iget-boolean v0, p0, Le/e/a/TabMotion241;->finished:Z','    iget-object v0,p0,Le/e/a/TabMotion241;->animator:Landroid/animation/ValueAnimator;\n    if-ne p1,v0,:cond_92\n\n    iget-boolean v0, p0, Le/e/a/TabMotion241;->finished:Z')
        m=once(m,'invoke-virtual {v0}, Landroid/view/ViewGroup;->isAttachedToWindow()Z',f'invoke-static {{v0}},{S}->visible({V})Z')
        m=once(m,'invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedValue()Ljava/lang/Object;\n\n    move-result-object p1\n\n    check-cast p1, Ljava/lang/Float;\n\n    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F','invoke-virtual {p1}, Landroid/animation/ValueAnimator;->getAnimatedFraction()F')
        return once(m,'iget-object p0, p0, Le/e/a/TabMotion241;->bar:Landroid/view/ViewGroup;\n\n    invoke-virtual {p0}, Landroid/view/ViewGroup;->invalidate()V','invoke-virtual {v3}, Landroid/graphics/drawable/Drawable;->invalidateSelf()V')
    return method(t,'onAnimationUpdate(Landroid/animation/ValueAnimator;)V',update)
put('TabMotion241',tab)
for name in (H/'additions.txt').read_text().splitlines():
    p=Path(name[1:-1]+'.smali')
    if (R/p).exists():raise ValueError('new type already exists: '+name)
    shutil.copyfile(H/'smali'/p,R/p)
