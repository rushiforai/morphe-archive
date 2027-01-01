"""Run the prior approved regression against the new integrated DEX, not a prior MPP."""
from pathlib import Path
import importlib.util,sys
REV=Path(__file__).resolve().parent.parent
owner=REV/'v2.7.1-dev.1'
sys.path.insert(0,str(owner))
spec=importlib.util.spec_from_file_location('comment_verify',REV.parent/'canonical/2.7.1-dev.1/verify.py')
mod=importlib.util.module_from_spec(spec);spec.loader.exec_module(mod)
candidate,cache,work,tree=map(Path,sys.argv[1:])
cp=mod.prior.ensure(cache,full=False)
mod.actual_comment_tests(candidate,cache,work,tree,cp)
# Additional fast-path punctuation cases run against the same actual class
# and original settings normalizer extracted above.
import subprocess,os
actual=work/'actual';tests=work/'test-classes'
cp=os.pathsep.join(map(str,[actual,tests,cache/'deps/api28.jar']))
subprocess.run(['java','-jar',str(cache/'deps/ecj.jar'),'-8','-nowarn','-proc:none','-cp',cp,'-d',str(tests),str(Path(__file__).resolve().parent/'tests/PunctuationParity272.java')],check=True)
subprocess.run(['java','-Xverify:all','-cp',cp,'e.e.a.PunctuationParity272'],check=True)
