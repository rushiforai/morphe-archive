"""dev.15 actual UI entry points and account checks for info-page like/follow.
Do not change shared HTTP routes for any unregistered (non-social) task."""
import re
OWNED=('VideoExtras','VideoDetails','VideoDetails$LikeIcon','VideoDetails$FollowIcon','Ui110','Ui110$Heart','ModernPosting')
S='Le/e/a/SocialActions265;'
G='Le/e/a/SocialGlyph265;'
def once(s,a,b):
    if s.count(a)!=1:raise ValueError(f'anchor {a[:100]!r}: {s.count(a)}')
    return s.replace(a,b)
def edit(root,owner,sig,f):
    p=root/(owner+'.smali');s=p.read_text();m=list(re.finditer(r'^\.method (?:[^\n]* )?'+re.escape(sig)+r'\n[\s\S]*?^\.end method$',s,re.M))
    if len(m)!=1:raise ValueError((owner,sig,len(m)))
    n=m[0];p.write_text(s[:n.start()]+f(n.group())+s[n.end():])
def body(s,new):
    return s.splitlines()[0]+'\n'+new.strip('\n')+'\n.end method'
def change(root):
    E=lambda o,s,f:edit(root,o,s,f)
    E('VideoExtras','toggle(Landroid/widget/Button;Landroid/os/Bundle;Landroid/view/View;Ljava/lang/String;)V',lambda s:body(s,'''    .registers 4
    invoke-static {p0,p1,p2,p3}, '''+S+'''->like(Landroid/widget/Button;Landroid/os/Bundle;Landroid/view/View;Ljava/lang/String;)V
    return-void'''))
    E('VideoExtras','bind(Ljava/lang/Object;Landroid/view/View;)V',lambda s:once(s,'    invoke-virtual {v5, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V','''    invoke-virtual {v5, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V
    invoke-static {v5,v1,p1,v3}, '''+S+'''->bindLike(Landroid/widget/Button;Landroid/os/Bundle;Landroid/view/View;Ljava/lang/String;)V'''))
    # Do not restyle/re-layout custom LikeIcon as an ordinary native Button after every success.
    E('VideoExtras','style(Landroid/widget/Button;Z)V',lambda s:body(s,'''    .registers 3
    instance-of v0, p0, Le/e/a/VideoDetails$LikeIcon;
    if-eqz v0, :ordinary
    check-cast p0, Le/e/a/VideoDetails$LikeIcon;
    invoke-virtual {p0}, Le/e/a/VideoDetails$LikeIcon;->state()V
    return-void
    :ordinary
    invoke-static {p0,p1}, Le/e/a/Ui110;->like(Landroid/widget/Button;Z)V
    return-void'''))
    E('VideoDetails','followButton(Landroid/widget/Button;Ljava/lang/String;Lorg/json/JSONObject;Z)V',lambda s:body(s,'''    .registers 5
    sget-object v0, Le/e/a/VideoDetails;->WORK:Ljava/util/concurrent/ExecutorService;
    invoke-static {p0,p1,p2,p3,v0}, '''+S+'''->follow(Landroid/widget/Button;Ljava/lang/String;Lorg/json/JSONObject;ZLjava/util/concurrent/ExecutorService;)V
    return-void'''))
    def addlike(s):
        anchor='''    invoke-direct/range {v2 .. v7}, Le/e/a/VideoDetails$$ExternalSyntheticLambda6;-><init>(Ljava/lang/reflect/Method;Le/e/a/VideoDetails$LikeIcon;Landroid/os/Bundle;Landroid/widget/LinearLayout;Lorg/json/JSONObject;)V'''
        # v5 is Bundle before constructor; save it in v9 not possible as v9 listener.
        # After row creation it is available as LikeIcon.data. v0 holds video ID.
        old='''    invoke-virtual {p0}, Landroid/widget/LinearLayout;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    move-result-object p0

    new-instance v0, Le/e/a/VideoDetails$$ExternalSyntheticLambda7;

    invoke-direct {v0, p1}, Le/e/a/VideoDetails$$ExternalSyntheticLambda7;-><init>(Le/e/a/VideoDetails$LikeIcon;)V

    invoke-virtual {p0, v0}, Landroid/view/ViewTreeObserver;->addOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V'''
        assert anchor in s
        return once(s,old,'''    iget-object v1, p1, Le/e/a/VideoDetails$LikeIcon;->data:Landroid/os/Bundle;
    invoke-static {p1,v1,p0,v0}, '''+S+'''->bindLike(Landroid/widget/Button;Landroid/os/Bundle;Landroid/view/View;Ljava/lang/String;)V
    invoke-virtual {p1}, Le/e/a/VideoDetails$LikeIcon;->state()V''')
    E('VideoDetails','addLike(Landroid/widget/LinearLayout;Lorg/json/JSONObject;)V',addlike)
    E('VideoDetails','addMetadata(Landroid/widget/LinearLayout;Lorg/json/JSONObject;I)V',
      lambda s:once(s,'    invoke-static {p2, v2}, Le/e/a/VideoCounts;->render(Landroid/widget/TextView;[J)V\n\n    invoke-virtual {p0, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V',
                      '    invoke-static {p2, v2}, Le/e/a/VideoCounts;->render(Landroid/widget/TextView;[J)V\n\n    invoke-virtual {p0, p2}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V\n    invoke-static {p0,p2,v2}, '+S+'->attachStatistics(Landroid/view/View;Landroid/widget/TextView;[J)V'))
    # The HTTP methods still use their original cookie snapshots and security guards.
    # Additional same-account check only applies to tasks in the social lane's weak table.
    E('VideoDetails','request(Ljava/lang/String;Ljava/lang/String;ZLe/e/a/NetworkTask;Ljava/lang/String;)Lorg/json/JSONObject;',
      lambda s:once(s,'    :cond_62\n    invoke-virtual {v1, p0, p2}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V',
                        '    :cond_62\n    invoke-static {p3}, '+S+'->requireEpoch(Le/e/a/NetworkTask;)V\n    invoke-virtual {v1, p0, p2}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V'))
    E('ModernPosting','jsonPost(Ljava/lang/String;Lorg/json/JSONObject;Le/e/a/NetworkTask;)Lorg/json/JSONObject;',
      lambda s:once(s,'    invoke-virtual {p0, v1, v3}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V',
                        '    invoke-static/range {p2 .. p2}, '+S+'->requireEpoch(Le/e/a/NetworkTask;)V\n    invoke-virtual {p0, v1, v3}, Ljava/net/HttpURLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V'))
    E('VideoDetails$LikeIcon','onDraw(Landroid/graphics/Canvas;)V',lambda s:body(s,'''    .registers 5
    iget-object v0,p0,Le/e/a/VideoDetails$LikeIcon;->paint:Landroid/graphics/Paint;
    invoke-direct {p0}, Le/e/a/VideoDetails$LikeIcon;->fixedPath()Landroid/graphics/Path;
    move-result-object v1
    iget-boolean v2,p0,Le/e/a/VideoDetails$LikeIcon;->liked:Z
    invoke-static {p0,p1,v0,v1,v2}, '''+G+'''->detailHeart(Landroid/view/View;Landroid/graphics/Canvas;Landroid/graphics/Paint;Landroid/graphics/Path;Z)V
    return-void'''.replace('.registers 5','.registers 5')))
    E('VideoDetails$FollowIcon','onDraw(Landroid/graphics/Canvas;)V',lambda s:body(s,'''    .registers 5
    iget-object v0,p0,Le/e/a/VideoDetails$FollowIcon;->ink:Landroid/graphics/Paint;
    iget-boolean v1,p0,Le/e/a/VideoDetails$FollowIcon;->followed:Z
    iget-boolean v2,p0,Le/e/a/VideoDetails$FollowIcon;->shortStyle:Z
    invoke-static {p0,p1,v0,v1,v2}, '''+G+'''->follow(Landroid/view/View;Landroid/graphics/Canvas;Landroid/graphics/Paint;ZZ)V
    return-void'''))
    E('Ui110','like(Landroid/widget/Button;Z)V',lambda s:once(s,'    invoke-direct {v0, v1, p1, v2}, Le/e/a/Ui110$Heart;-><init>(Landroid/content/Context;ZZ)V',
                         '    invoke-direct {v0, v1, p1, v2}, Le/e/a/Ui110$Heart;-><init>(Landroid/content/Context;ZZ)V\n    invoke-virtual {v0,p0}, Le/e/a/Ui110$Heart;->motionOwner265(Landroid/view/View;)V'))
    p=root/'Ui110$Heart.smali';s=p.read_text()
    s=once(s,'# instance fields','# instance fields\n.field private motionOwner265:Ljava/lang/ref/WeakReference;')
    s+='''\n.method motionOwner265(Landroid/view/View;)V
    .registers 3
    new-instance v0, Ljava/lang/ref/WeakReference;
    invoke-direct {v0,p1}, Ljava/lang/ref/WeakReference;-><init>(Ljava/lang/Object;)V
    iput-object v0,p0,Le/e/a/Ui110$Heart;->motionOwner265:Ljava/lang/ref/WeakReference;
    return-void
.end method
.method private motionView265()Landroid/view/View;
    .registers 2
    iget-object v0,p0,Le/e/a/Ui110$Heart;->motionOwner265:Ljava/lang/ref/WeakReference;
    if-eqz v0,:none
    invoke-virtual {v0}, Ljava/lang/ref/WeakReference;->get()Ljava/lang/Object;
    move-result-object v0
    check-cast v0,Landroid/view/View;
    return-object v0
    :none
    const/4 v0,0x0
    return-object v0
.end method
'''
    p.write_text(s)
    def heart(s):
        # Keep actual backing, transforms, and pre-existing Path geometry exactly.
        a=s.index('    iget-object v2, v0, Le/e/a/Ui110$Heart;->p:Landroid/graphics/Paint;')
        b=s.index('    iget-object v2, v0, Le/e/a/Ui110$Heart;->path:Landroid/graphics/Path;',a)
        s=s[:a]+s[b:]
        old='''    iget-object v2, v0, Le/e/a/Ui110$Heart;->path:Landroid/graphics/Path;

    iget-object v3, v0, Le/e/a/Ui110$Heart;->p:Landroid/graphics/Paint;

    invoke-virtual {v1, v2, v3}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V'''
        return once(s,old,'''    invoke-direct {v0}, Le/e/a/Ui110$Heart;->motionView265()Landroid/view/View;
    move-result-object v4
    iget-object v5,v0,Le/e/a/Ui110$Heart;->c:Landroid/content/Context;
    move-object v6,v1
    iget-object v7,v0,Le/e/a/Ui110$Heart;->p:Landroid/graphics/Paint;
    iget-object v8,v0,Le/e/a/Ui110$Heart;->path:Landroid/graphics/Path;
    iget-boolean v9,v0,Le/e/a/Ui110$Heart;->filled:Z
    const/16 v10,0x18
    const/4 v11,0x0
    invoke-static/range {v4 .. v11}, '''+G+'''->heart(Landroid/view/View;Landroid/content/Context;Landroid/graphics/Canvas;Landroid/graphics/Paint;Landroid/graphics/Path;ZIZ)V''')
    E('Ui110$Heart','draw(Landroid/graphics/Canvas;)V',heart)
