"""Check actual post-patch (or MPP) DEX entry points and MDC implementations, not just source references."""
from pathlib import Path
import argparse,zipfile,tempfile,re,subprocess
TYPES=('e/e/a/'+s for s in [
    'SelectionD4','SelectionD4$Header','PlaylistVisualD2','AmbientSettings$Editor','InfoSplitGlass265','InfoSplitLayout265','InfoSplitLayout265$Select','PlaylistSplitD6','InfoSplitLayout265$Open',
    'FeedMaterialButtons276','RankingMaterialCheck44','RankingMaterialCheck44$Api','RankingCheck44','M3Close43','ExpressiveMotion264','ExpressiveControl264','MorphCommand264'])
TYPES=list(TYPES)+['com/google/android/material/button/MaterialButton','nicoid/re/materialcheckbox/isolated/com/google/android/material/checkbox/MaterialCheckBox']
def method(s,n):
    m=[m.group() for m in re.finditer(r'^\.method [^\n]+\n.*?^\.end method$',s,re.M|re.S) if ' '+n+'(' in m.group().splitlines()[0]]
    assert len(m)==1,n;return m[0]
def main():
    p=argparse.ArgumentParser();p.add_argument('subject',type=Path);p.add_argument('baksmali_classpath');a=p.parse_args()
    with tempfile.TemporaryDirectory() as tmp, zipfile.ZipFile(a.subject) as z:
        w=Path(tmp); keys=['nicoid/helpers.mpe','nicoid/material-slider.mpe'] if 'nicoid/helpers.mpe' in z.namelist() else [n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)]
        entries={}
        for i,k in enumerate(keys):
            src=w/(str(i)+'.dex');src.write_bytes(z.read(k))
            root=w/('s'+str(i))
            subprocess.run(['java','-cp',a.baksmali_classpath,'com.android.tools.smali.baksmali.Main','d','-a','28','-j','1','--classes',','.join('L'+n+';' for n in TYPES),str(src),'-o',str(root)],check=True)
            for f in root.rglob('*.smali'):
                name=f.relative_to(root).as_posix()[:-6];assert name not in entries,name;entries[name]=f.read_text()
        assert set(TYPES)==set(entries),set(TYPES)-set(entries)
        get=lambda n:entries['e/e/a/'+n]
        def need(s,*terms):
            for t in terms:assert t in s,t
        def in_order(s,*terms):
            for t in terms:
                k=s.index(t);s=s[k+len(t):]
        # Click behavior remains with the owner; no replacement listener or extra command dispatch.
        m=method(get('InfoSplitGlass265'),'choose');in_order(m,'ExpressiveControl264;->choice','0x800013','setGravity','setMinHeight','setPaddingRelative','setCompoundDrawablesRelative','setFocusable','->enabled(I)','setEnabled','setOnClickListener','->addView');need(m,'48.0f')
        m=method(get('InfoSplitGlass265'),'lambda$0');in_order(m,'->dismiss','->isAttachedToWindow','->isShown','->isEnabled','->enabled(I)','->mode(I)');assert m.count('->mode(I)')==1
        need(get('PlaylistSplitD6'),'InfoSplitLayout265;->add(');need(get('InfoSplitLayout265'),'InfoSplitLayout265;->install(');need(get('InfoSplitLayout265$Open'),'InfoSplitGlass265;->choose(')
        for n,x in [('SelectionD4',1),('SelectionD4$Header',2),('PlaylistVisualD2',1)]:
            assert get(n).count('ExpressiveControl264;->action(')==x
        m=method(get('AmbientSettings$Editor'),'check');in_order(m,'ExpressiveControl264;->check','->setText(','->setChecked(','->addView(')
        m=method(get('ExpressiveControl264'),'choice');need(m,'ExpressiveMotion264;->systemEnabled()','FeedMaterialButtons276;->createClear(','Landroid/widget/Button;-><init>','.catch Ljava/lang/LinkageError;','.catch Ljava/lang/RuntimeException;')
        m=method(get('ExpressiveControl264'),'check');need(m,'RankingMaterialCheck44;->create(','RankingCheck44;->create(','->setMinHeight','->setMinWidth')
        assert get('FeedMaterialButtons276').count('Lcom/google/android/material/button/MaterialButton;-><init>')>=1
        need(method(get('FeedMaterialButtons276'),'create'),'->resolveAttribute(', '0x7f100569')
        need(method(get('RankingMaterialCheck44'),'create'),'->getResourceEntryName(', 'Widget.Material3.CompoundButton.CheckBox','->resolveAttribute(', '->getButtonDrawable()', 'Ljava/lang/reflect/Constructor;->newInstance','RankingCheck44;->create(','Ljava/lang/LinkageError;')
        need(get('RankingMaterialCheck44$Api'),'nicoid.re.materialcheckbox.isolated.com.google.android.material.checkbox.MaterialCheckBox')
        need(get('M3Close43'),'0x10100a0','-0x101009e') # checked/disabled tint
        need(method(get('ExpressiveMotion264'),'systemEnabled'),'SDK_INT','0x1a','->areAnimatorsEnabled()')
        m=method(get('MorphCommand264'),'onAnimationUpdate');need(m,'ExpressiveMotion264;->enabled(','ExpressiveMotion264;->spatial()','ExpressiveMotion264;->effects()')
        for n in ['onAnimationUpdate','draw']:
            m=method(get('MorphCommand264'),n);assert not re.search(r'^\s*(new-instance|new-array|filled-new-array)',m,re.M),n
        assert 'setOnTouchListener' not in get('ExpressiveControl264')+get('MorphCommand264')
        print(f'control routes: {len(TYPES)} exact definitions, MDC button/check + action/selection/menu/shape routes passed ({len(keys)} DEX members)')
if __name__=='__main__':main()
