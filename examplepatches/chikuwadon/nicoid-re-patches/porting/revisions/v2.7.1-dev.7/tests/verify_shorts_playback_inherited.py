"""Keep the entire accepted Shorts playback gate, advancing only the three
intentionally corrected scoped social and icon-factory owners to their locked post-review hashes."""
from pathlib import Path
import hashlib,json,sys,tempfile,runpy
HERE=Path(__file__).resolve().parent
old=HERE.parents[1]/'v2.7.1-dev.6/tests/verify_shorts_playback.py'
assert hashlib.sha256(old.read_bytes()).hexdigest()=='2ea9dc50493199a178ed255be56e85475760af7c6b0d3e17968af0bdb0202757'
lock=json.loads((HERE.parent/'candidate.json').read_text())['owners']['helper']
text=old.read_text()
for owner,digest in {
 'PlayerIcons':'5ff41a0c49524bf6a2de08491e0d0da8547529a7f7300a06190f180f3705d737',
 'VideoDetails$LikeIcon':'2b24f65dc37a95bd38dfd2b9a2828d0538cd2f5d200351a4f487cf526659762f',
 'VideoDetails$FollowIcon':'29647afb28565eca152a622211ca8aef4aee37a9549a47bffbe1ea2b88f55828',
}.items():
    target='Le/e/a/'+owner+';'
    assert target in lock and lock[target]['before']==digest and text.count(digest)==1
    text=text.replace(digest,lock[target]['after'])
text=text.replace('unchanged 28 reference owners, 10 normal methods','25 unchanged reference owners, three corrected scoped social and icon-factory owners, and 10 unchanged normal methods')
with tempfile.TemporaryDirectory() as d:
    f=Path(d)/'accepted-playback.py';f.write_text(text)
    runpy.run_path(str(f),run_name='__main__')
