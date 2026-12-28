"""Audit actual Smali entry paths and preserved API hooks for video-info social controls."""
from pathlib import Path
import argparse,re
S='Le/e/a/SocialActions265;'
G='Le/e/a/SocialGlyph265;'
def method(p,o,sig):
    s=(p/(o+'.smali')).read_text()
    m=re.findall(r'^\.method (?:[^\n]* )?'+re.escape(sig)+r'\n[\s\S]*?^\.end method$',s,re.M)
    assert len(m)==1,(o,sig,len(m));return m[0]
def calls(s):
    return re.findall(r'^    invoke-\S+ \{[^}]*\}, (\S+)',s,re.M)
def ordered(s,*parts):
    n=-1
    for p in parts:n=s.index(p,n+1)
def test(before,after):
    b=lambda o,s:method(before,o,s)
    a=lambda o,s:method(after,o,s)
    f='VideoDetails';e='VideoExtras'
    t='toggle(Landroid/widget/Button;Landroid/os/Bundle;Landroid/view/View;Ljava/lang/String;)V'
    q='followButton(Landroid/widget/Button;Ljava/lang/String;Lorg/json/JSONObject;Z)V'
    assert calls(a(e,t))==[S+'->like(Landroid/widget/Button;Landroid/os/Bundle;Landroid/view/View;Ljava/lang/String;)V']
    assert calls(a(f,q))==[S+'->follow(Landroid/widget/Button;Ljava/lang/String;Lorg/json/JSONObject;ZLjava/util/concurrent/ExecutorService;)V']
    ls='addLike(Landroid/widget/LinearLayout;Lorg/json/JSONObject;)V';l=a(f,ls)
    ordered(l,'->addView(Landroid/view/View;Landroid/view/ViewGroup$LayoutParams;)V','->attach(Landroid/view/View;Ljava/lang/String;)V',S+'->bindLike(')
    assert 'addOnPreDrawListener' not in l
    assert S+'->bindLike' in a(e,'bind(Ljava/lang/Object;Landroid/view/View;)V')
    stats=a(f,'addMetadata(Landroid/widget/LinearLayout;Lorg/json/JSONObject;I)V')
    ordered(stats,'VideoCounts;->render(', '->addView(Landroid/view/View;)V',S+'->attachStatistics(')
    for o,sig in [(f,'request(Ljava/lang/String;Ljava/lang/String;ZLe/e/a/NetworkTask;Ljava/lang/String;)Lorg/json/JSONObject;'),
                  ('ModernPosting','jsonPost(Ljava/lang/String;Lorg/json/JSONObject;Le/e/a/NetworkTask;)Lorg/json/JSONObject;')]:
        prior=b(o,sig);new=a(o,sig)
        assert [i for i in calls(new) if S not in i]==calls(prior),(o,'wider HTTP contract changed')
        assert sum(S+'->requireEpoch' in i for i in calls(new))==1
        ordered(new,'const-string','"Cookie"','->cookie()Ljava/lang/String;',S+'->requireEpoch(', '->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V')
    req='request(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Lorg/json/JSONObject;'
    # Existing like endpoint, status checks, error handling remain exact in invocation sequence.
    assert calls(b(e,req))==calls(a(e,req))
    for o,m in [('VideoDetails$LikeIcon','detailHeart'),('VideoDetails$FollowIcon','follow'),('Ui110$Heart','heart')]:
        d=a(o,'draw(Landroid/graphics/Canvas;)V' if o=='Ui110$Heart' else 'onDraw(Landroid/graphics/Canvas;)V')
        assert G+'->'+m+'(' in d
    like=a('Ui110','like(Landroid/widget/Button;Z)V')
    assert 'Ui110$Heart;->motionOwner265(' in like
    # No changes to size, background/label ownership, like/Statistics existing API calls
    # except removal of the obsolete per-frame observer and addition of targeted hooks.
    def layout(s):return [x for x in calls(s) if any(v in x for v in ('->addView','->setLayoutParams','->setMargins','->setPadding','->setMinimum','->setGravity','->setTextSize'))]
    for o,sig in [(f,ls),(f,'addMetadata(Landroid/widget/LinearLayout;Lorg/json/JSONObject;I)V'),
                   (e,'bind(Ljava/lang/Object;Landroid/view/View;)V'),
                   ('Ui110','like(Landroid/widget/Button;Z)V')]:
        assert layout(b(o,sig))==layout(a(o,sig)),(o,'layout')
    print('PASS: custom/native like and person follow real entries, new account guard before cookie attachment, untouched HTTP invoke sequence, layout API equality, no persistent like pre-draw')
if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('old',type=Path);p.add_argument('new',type=Path);args=p.parse_args();test(args.old,args.new)
