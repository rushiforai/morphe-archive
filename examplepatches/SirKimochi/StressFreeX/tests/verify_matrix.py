from pathlib import Path
from zipfile import ZipFile
import subprocess, re, json, concurrent.futures, argparse
parser=argparse.ArgumentParser()
parser.add_argument("jadx",type=Path,help="JADX 1.5.7 all-in-one jar")
parser.add_argument("output",type=Path,help="Private output directory from test_matrix.py")
a=parser.parse_args()
root=Path(__file__).resolve().parents[1]
jar=a.jadx.resolve()
tests=a.output.resolve()
names=['Hide own follower count','Hide own following count','Hide Follows you indicator']
def method(s,name):
 match=re.search(r'(?ms)^\.method [^\n]*\b'+re.escape(name)+r'\([^\n]*\n.*?^\.end method$',s)
 assert match, name
 return match.group()
def verify(mask):
 base=tests/str(mask)
 result=json.loads((base/'result.json').read_text())
 expected={n for i,n in enumerate(names) if mask & 1<<i}
 assert result['success'] and set(result['appliedPatches'])==expected and not result['failedPatches']
 with ZipFile(base/'out.apk') as z:
  dex=max((n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)),key=lambda n:int(re.search(r'\d+',n).group()) if re.search(r'\d+',n) else 1)
  (base/'modified.dex').write_bytes(z.read(dex))
 subprocess.run(['java','-cp',str(jar),'com.android.tools.smali.baksmali.Main','disassemble','--jobs','2','-o',str(base/'smali'),str(base/'modified.dex')],check=True,stdout=subprocess.DEVNULL)
 sm=base/'smali'
 header=(sm/'com/x/profile/header/e8.smali').read_text()
 badge=method(header,'n')
 assert ('iget-boolean v7, v7, Lcom/x/models/j3;->b:Z' not in badge)==bool(mask&4)
 if mask&4:assert 'const/4 v7, 0x0' in badge
 row=sm/'com/x/urt/items/user/j.smali'
 assert row.exists()==bool(mask&4)
 if mask&4:
  rtext=row.read_text()
  presenter=method(rtext,'a')
  filt=method(rtext,'stressFreeXFilterFollowContext')
  assert 'iget-boolean v5, v5, Lcom/x/models/j3;->b:Z' not in presenter
  assert '->stressFreeXFilterFollowContext(' in presenter
  assert 'Lcom/x/urt/items/user/l;-><init>' in presenter
  assert 'check-cast v11, Lcom/x/models/sc;' in presenter
  assert 'Lcom/x/models/xa;' in filt and 'const-string v1, "Follows you"' in filt and '0x7f133bd7' in filt
  assert 'return-object p0' in filt and 'return-object v0' in filt
 chat=sm/'com/x/dm/ui/chat/y.smali'
 spaces=sm/'com/google/android/gms/internal/mlkit_vision_text_common/yb.smali'
 assert chat.exists()==bool(mask&4) and spaces.exists()==bool(mask&4)
 if mask&4:
  c=chat.read_text()
  mapper=method(c,'X')
  label=method(c,'stressFreeXChatLabel')
  assert mapper.count('->stressFreeXChatLabel(')==1
  assert '0x7f133bd7' in mapper and '0x7f133bd0' in mapper
  assert 'Lads_mobile_sdk/cj;->b(' not in mapper
  assert 'invoke-static {p0, p1, p2, p3, p4}, Lads_mobile_sdk/cj;->b(' in label
  assert 'move-result-object v0' in label and 'const v1, 0x7f133bd7' in label
  assert 'if-ne p1, v1,' in label and 'const-string v0, ""' in label
  assert 'return-object v0' in label
  space=spaces.read_text()
  profile=method(space,'d')
  assert 'Lcom/x/spaces/ui/profile/a;->f:Z' not in profile
  assert re.search(r'const/4 v2, 0x0\s+if-eqz v2, :cond_',profile)
  assert '->a(Landroidx/compose/ui/Modifier;Landroidx/compose/runtime/Composer;I)V' in profile
  assert '0x7f133bd7' in method(space,'a')
 # The unrelated payment recipient picker and relationship data are not patched.
 assert not (sm/'ai/x/grok/bots/calls/impl/y.smali').exists()
 assert not (sm/'com/x/models/j3.smali').exists()
 render=sm/'com/x/ui/common/user/e0.smali'
 drawer=sm/'com/arkivanov/decompose/router/pages/e.smali'
 if mask&3:
  r=render.read_text(); d=drawer.read_text()
  assert r.count('.method public static stressFreeXFormatExact(')==1 and r.count('.method public static stressFreeXFormatCompact(')==1
  count=method(header,'k')
  for bit,suffix,field in [(1,'Followers','b'),(2,'Following','a')]:
   exists=bool(mask&bit)
   for content,needle in [(r,'.method public static stressFreeXHide'+suffix+'('),(r,'.method public static stressFreeXOwn'+suffix+'('),(d,'->stressFreeXHide'+suffix+'('),(count,'->stressFreeXOwn'+suffix+'(')]:
    assert (needle in content)==exists,(mask,needle)
   if exists:
    wrapper=method(r,'stressFreeXOwn'+suffix); clone=method(r,'stressFreeXHide'+suffix)
    assert 'Lcom/x/profile/header/b7;->M:Z' in wrapper and 'if-eqz v0, :cond_' in wrapper
    assert 'const-wide v'+('3' if bit==1 else '1')+', -0x8000000000000000L' in clone
    assert '->'+('a' if bit==1 else 'b')+':J' in clone and '->'+field+':J' not in clone
 else:
  assert render.exists()==bool(mask&4) and not drawer.exists()
 if mask&4:
  card=method(render.read_text(),'p')
  assert 'iget-boolean v2, v1, Lcom/x/models/j3;->b:Z' not in card
  assert 'const/4 v2, 0x0' in card
  assert '0x7f133bd6' in card  # Following label remains
 else:
  card=method(render.read_text(),'p')
  assert 'iget-boolean v2, v1, Lcom/x/models/j3;->b:Z' in card
 return {'mask':mask,'patches':sorted(expected),'build':'PASS','bytecode':'PASS'}
with concurrent.futures.ThreadPoolExecutor(max_workers=2) as ex:
 rows=list(ex.map(verify,range(1,8)))
print(json.dumps(rows,indent=2))
(tests/'validation.json').write_text(json.dumps({'input':'NewX 12.53.0-prod.01, already Piko-patched','tool':'Morphe Desktop 2.8.0 / Patcher 2.9.1','phone_tested':False,'fresh_stock_plus_piko_tested':False,'results':rows},indent=2)+'\n')
