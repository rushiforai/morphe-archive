"""Assert the actual stage's live branch jumps past bitmap creation and registration."""
from pathlib import Path
import re,sys
src=Path(sys.argv[1]).read_text()
stage=re.search(r'^\.method static stage\(.*?^\.end method',src,re.S|re.M)[0]
v=stage.index('->canLive('); pat=r'move-result (\w+)\s+if-eqz \1, (:\w+)\s+goto(?:/\w+)? (:\w+)\s+\2'
m=re.search(pat,stage[v:]);assert m
cold=stage.index('\n    '+m[2]+'\n',v);join=stage.index('\n    '+m[3]+'\n',cold)
assert '->capture(' in stage[cold:join] and '->remember(' in stage[cold:join]
for part in [stage[:cold],stage[join:]]:
 assert not any(k in part for k in ['->snapshot(','->capture(','->remember(', '->rememberInfo310(','PixelCopy','->getBitmap('])
assert '->begin(' in stage[join:]
print('Final live-stage control path: no preview capture/registration before commit, including cancel/reversal.')
