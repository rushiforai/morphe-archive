"""Check baseline/candidate Google-smali without host-UI assumptions. Input dir is e/e/a/."""
from argparse import ArgumentParser
from collections import Counter
from pathlib import Path
import re

bnd = {'VideoMarks119': 'bind', 'FollowFeed$Rows':'getView','VideoDetails':'videoRow','ShortsBrowser$Card':'bind'}
tool = {'CompactFeed257':'iconButton','ModernShorts':'icon','BulkVideoActions215':'installSort'}
def method(src,owner,name):
    text=(src/(owner+'.smali')).read_text()
    rr=re.findall(r'^\.method (?:[^\n]* )?'+re.escape(name)+r'\([^\n]*\n[\s\S]*?^\.end method$',text,re.M)
    if owner=="VideoDetails" and name=="videoRow": rr=[x for x in rr if "Ljava/lang/Runnable;" in x.splitlines()[0]]
    assert len(rr)==1,(owner,name,len(rr))
    return rr[0]
def invokes(s):
    return re.findall(r'^    invoke-\S+ \{.*?\}, (\S+)',s,re.M)
def keep_shape(s):
    return [x for x in invokes(s) if any(k in x for k in ('->setLayoutParams(', '->setPadding', ';->addView(', '->setMinimum', '->setTextSize(', '->setMaxLines(', '->setSingleLine(', '->setLines(', '->inflate(', '->setMargins(', '->setImage', '->setTranslation', '->setEllipsize(', '->setOnClickListener(', '->setOnLongClickListener(', '->setContentDescription(', '->setTooltipText(', '->setOnTouchListener('))]
def hooks(base,actual):
    for o,fn in {**bnd,**tool}.items():
        x=method(base,o,fn);y=method(actual,o,fn)
        assert keep_shape(x)==keep_shape(y),(o,'layout/input/semantic contract changed')
        expected=('PlayingRows265;->nativeRow(' if o=='VideoMarks119' else 'PlayingRows265;->bind(') if o in bnd else 'ExpressiveControl264;->toolbarCommand265('
        assert sum(expected in i for i in invokes(x))==0,(o,'baseline is not dev.11')
        assert sum(expected in i for i in invokes(y))==1,(o,'missing or duplicate hook')
        if o in bnd:
            assert Counter(invokes(x))<=Counter(invokes(y)),o
    x=method(base,'DrawerGlassD4','onPreDraw');y=method(actual,'DrawerGlassD4','onPreDraw')
    assert invokes(x)==[i for i in invokes(y) if not i.startswith('Le/e/a/ExpressiveMotion264;->visible(')]
    y=y[y.index('->visible('):]
    goto_label=re.search(r'if-eqz v2, (:\w+)',y)[1]
    assert y.index('->glassMaySample24(')<y.index('->capture()V')
    shared=y.split('\n    '+goto_label+'\n',1)[1]
    assert shared.index('->release()V')<shared.index('return v1')
    c=method(actual,'ExpressiveControl264','toolbarCommand265')
    assert len(invokes(c))==3 and '->action(Landroid/content/Context;II)' in c and '->setBackground(' in c
    for n in ('safe','dispose','source','onViewDetachedFromWindow'):
        assert method(base,'DrawerGlassD4',n)==method(actual,'DrawerGlassD4',n),n
    print('PASS: 4 bind routes + 3 icon routes, equal layout/input API sequences, optional shared Glass visibility/release; safe/source/dispose/detach unchanged')
if __name__=='__main__':
    ap=ArgumentParser();ap.add_argument('baseline',type=Path);ap.add_argument('candidate',type=Path)
    a=ap.parse_args();hooks(a.baseline,a.candidate)
