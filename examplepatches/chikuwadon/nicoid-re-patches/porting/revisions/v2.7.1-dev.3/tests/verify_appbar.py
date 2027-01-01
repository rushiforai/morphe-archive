"""Verify actual emitted native donor ownership and operation dispatch order."""
from pathlib import Path
import json,re,sys
HERE=Path(__file__).resolve().parents[1]
parent,candidate,cache,helper,material,native=map(Path,sys.argv[1:])
plan=json.loads((HERE/'native-plan.json').read_text())
def need(ok,message):
    if not ok:raise AssertionError(message)
def methods(text):return {m.splitlines()[0]:m for m in re.findall(r'(?ms)^\.method [^\n]+\n.*?^\.end method',text)}
def ordered(body,*needles):
    pos=0
    for n in needles:
        p=body.find(n,pos);need(p>=0,'missing or reordered native call '+n);pos=p+len(n)
def get(typ,member=native):return (member/(typ[1:-1]+'.smali')).read_text()
for row in plan['owners']:
    typ=row['owner'];body=get(typ);changes=methods(body)
    need(set(changes)==set(row['methods']),'unexpected donor method set '+typ)
    stock=(HERE/'native'/(typ[1:-1]+'.smali')).read_text()
    need(re.findall(r'(?m)^\.field[^\n]*',stock)==re.findall(r'(?m)^\.field[^\n]*',body),'native fields changed '+typ)
    for tag in ('class','super','implements'):
        need(re.findall(r'(?m)^\.'+tag+'[^\n]*',stock)==re.findall(r'(?m)^\.'+tag+'[^\n]*',body),'native hierarchy/flags changed '+typ)
    need(not any(s in body for s in ('->setOnClickListener(', '->setOnTouchListener(', '->setOnLongClickListener(', '->postDelayed(')),'unexpected extra dispatch/timeout')
search=methods(get('Landroidx/appcompat/view/menu/ActionMenuItemView;'))
ordered(search['.method public setIcon(Landroid/graphics/drawable/Drawable;)V'],'->e:Ld/b/p/i/j;','->getItemId()I','AppBarMotion273;->searchIcon(','->g:Landroid/graphics/drawable/Drawable;','->getIntrinsicWidth()I','->setBounds(IIII)V','->setCompoundDrawables(')
ordered(search['.method public onClick(Landroid/view/View;)V'],'AppBarMotion273;->searchClick(','Ld/b/p/i/g$b;->a(Ld/b/p/i/j;)Z')
over=methods(get('Landroidx/appcompat/widget/ActionMenuPresenter$d;'))
ordered(over['.method public setFrame(IIII)Z'],'AppBarMotion273;->overflowBind(','Landroid/widget/ImageView;->setFrame(IIII)Z')
ordered(over['.method public performClick()Z'],'AppBarMotion273;->overflowClick(','Landroid/widget/ImageView;->performClick()Z')
forward=methods(get('Landroidx/appcompat/widget/ActionMenuPresenter$d$a;'))
ordered(forward['.method public c()Z'],'AppBarMotion273;->overflowClick(','Landroidx/appcompat/widget/ActionMenuPresenter;->f()Z')
all_donor='\n'.join(get(x['owner']) for x in plan['owners'])
need(all_donor.count('AppBarMotion273;->')==5,'duplicate/absent native hook')
h=get('Le/e/a/AppBarMotion273;',helper);g=methods(h)
gate='\n'.join(m for name,m in g.items() if ' search(' in name)
need(all(k in gate for k in ('0x7f0f0118','0x7f0f0119','com.sauzask.nicoid.NicoidTopActivity','Landroid/content/ContextWrapper;->getBaseContext()')),'native search role matching')
for method,parts in [('searchIcon',('IconMotion265;->adopt(', 'Drawable;->getConstantState(', 'Drawable;->setBounds(', 'Drawable;->setLayoutDirection(')),('searchClick',('->getCompoundDrawables()', 'IconMotion265;->pulse(')),('overflowBind',('ControlChrome270;->bindImage(',)),('overflowClick',('AppBarMotion273;->overflowBind(', 'IconMotion265;->pulse('))]:
    found='\n'.join(v for k,v in g.items() if ' '+method+'(' in k)
    need(all(x in found for x in parts),'actual helper role/ownership '+method)
print('PASS actual native search/overflow 3 owners, exactly 5 dispatch hooks, fields/flags/hierarchy, scope and role gates')
